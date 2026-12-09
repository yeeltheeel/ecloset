package org.example.ecloset.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.ResponseBody;
import org.example.ecloset.entity.WeatherCacheEntry;
import org.example.ecloset.config.WeatherProperties;
import org.example.ecloset.entity.User;
import org.example.ecloset.exception.CoordinatesNotSetException;
import org.example.ecloset.exception.UserNotFoundException;
import org.example.ecloset.exception.WeatherException;
import org.example.ecloset.remote.WttrApi;
import org.example.ecloset.repository.UserRepository;
import org.springframework.stereotype.Service;
import retrofit2.Response;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final WttrApi wttrApi;
    private final UserRepository userRepository;
    private final WeatherProperties props;
    private final WeatherCacheService cacheService;

    private static final Pattern TEMPERATURE_RANGE =
            Pattern.compile("([+-]?\\d+)\\s*(?:\\.\\.|…|–|—|-)\\s*([+-]?\\d+)");
    private static final Pattern TEMPERATURE_SINGLE =
            Pattern.compile("[+-]?\\d+");
    // Паттерн для извлечения температуры из JSON формата j2: {"current_condition": [{"temp_C": "15", ...}]}
    private static final Pattern JSON_TEMP_PATTERN =
            Pattern.compile("\"temp_C\"\\s*:\\s*\"(-?\\d+)\"");

    public String getCurrentWeatherForUser(Integer userId) {
        User user = getUserOrThrow(userId);
        BigDecimal lat = user.getLatitude();
        BigDecimal lon = user.getLongitude();

        if (lat == null || lon == null) {
            throw new CoordinatesNotSetException("Координаты пользователя не установлены. Обновите профиль.");
        }

        // 1. Проверяем кэш
        Optional<WeatherCacheEntry> cached = cacheService.findValidCachedWeather(lat, lon);
        if (cached.isPresent() && cached.get().rawJson() != null) {
            log.info("Погода (JSON) взята из кэша для пользователя {}", userId);
            return cached.get().rawJson();
        }

        // 2. Cache miss: запрашиваем API
        String locationParam = lat + "," + lon;
        String rawJson = fetchWeatherFromApi(locationParam, props.getDefaultFormat());

        // 3. Пытаемся распарсить температуру из ответа (работает и для j2, и для plain text)
        Integer parsedTemp = parseTemperature(rawJson);

        // 4. Сохраняем в кэш и JSON, и температуру сразу
        cacheService.addWeather(lat, lon, parsedTemp, rawJson);

        return rawJson;
    }

    public Integer getCurrentTemperatureForUser(Integer userId) {
        User user = getUserOrThrow(userId);
        BigDecimal lat = user.getLatitude();
        BigDecimal lon = user.getLongitude();

        if (lat == null || lon == null) {
            throw new CoordinatesNotSetException("Координаты пользователя не установлены. Обновите профиль.");
        }

        // 1. Проверяем кэш (температура могла быть сохранена при запросе полного JSON)
        Optional<WeatherCacheEntry> cached = cacheService.findValidCachedWeather(lat, lon);
        if (cached.isPresent() && cached.get().temperature() != null) {
            log.info("Температура взята из кэша для пользователя {}", userId);
            return cached.get().temperature();
        }

        // 2. Cache miss: запрашиваем только температуру (%t)
        String locationParam = lat + "," + lon;
        String rawTemp = fetchWeatherFromApi(locationParam, "%t");
        Integer parsedTemp = parseTemperature(rawTemp);

        // 3. Сохраняем в кэш (rawJson оставляем null, так как мы его не запрашивали)
        cacheService.addWeather(lat, lon, parsedTemp, null);

        return parsedTemp;
    }

    private User getUserOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Текущий пользователь не найден в БД"));
    }

    private String fetchWeatherFromApi(String locationParam, String format) {
        try {
            Response<ResponseBody> response = wttrApi.getCurrentWeather(locationParam, format).execute();

            if (response.isSuccessful() && response.body() != null) {
                return response.body().string();
            }

            String errorBody = response.errorBody() != null ? response.errorBody().string() : "Неизвестная ошибка";
            log.error("Ошибка при получении погоды от wttr.in. Код: {}, Тело: {}", response.code(), errorBody);
            throw new WeatherException("Не удалось получить данные о погоде (код: " + response.code() + ")");

        } catch (IOException e) {
            log.error("Сетевая ошибка при обращении к wttr.in", e);
            throw new WeatherException("Сетевая ошибка при получении погоды");
        }
    }

    private Integer parseTemperature(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new WeatherException("Пустой ответ от погодного сервиса");
        }

        // 1. Сначала пробуем найти температуру в JSON (если пришел формат j2)
        Matcher jsonMatcher = JSON_TEMP_PATTERN.matcher(raw);
        if (jsonMatcher.find()) {
            return Integer.parseInt(jsonMatcher.group(1));
        }

        // 2. Если это plain text (формат %t), используем классическую логику
        String normalized = raw.replace('−', '-').trim();

        Matcher rangeMatcher = TEMPERATURE_RANGE.matcher(normalized);
        if (rangeMatcher.find()) {
            int low = Integer.parseInt(rangeMatcher.group(1));
            int high = Integer.parseInt(rangeMatcher.group(2));
            return (int) Math.round((low + high) / 2.0);
        }

        Matcher singleMatcher = TEMPERATURE_SINGLE.matcher(normalized);
        if (singleMatcher.find()) {
            return Integer.parseInt(singleMatcher.group());
        }

        log.warn("Не удалось распарсить температуру из ответа wttr.in: '{}'", raw);
        throw new WeatherException("Не удалось определить температуру по ответу погодного сервиса");
    }
}
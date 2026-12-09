package org.example.ecloset.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ecloset.config.WeatherProperties;
import org.example.ecloset.entity.WeatherCacheEntry;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherCacheService {

    private final WeatherProperties props;
    private final List<WeatherCacheEntry> cache = new CopyOnWriteArrayList<>();

     // Ищет валидную запись кэша в заданном радиусе.
     // Если найдено несколько подходящих точек, возвращает самую свежую.
    public Optional<WeatherCacheEntry> findValidCachedWeather(BigDecimal lat, BigDecimal lon) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(props.getCacheTtlMinutes());

        return cache.stream()
                .filter(entry -> entry.timestamp().isAfter(cutoff))
                .filter(entry -> calculateDistanceKm(lat, lon, entry.latitude(), entry.longitude()) <= props.getCacheRadiusKm())
                .max(Comparator.comparing(WeatherCacheEntry::timestamp));
    }

    public void addWeather(BigDecimal lat, BigDecimal lon, Integer temperature, String rawJson) {
        cache.add(new WeatherCacheEntry(lat, lon, temperature, rawJson, LocalDateTime.now()));
        cleanupExpired();
    }

    private void cleanupExpired() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(props.getCacheTtlMinutes());
        int before = cache.size();
        cache.removeIf(entry -> entry.timestamp().isBefore(cutoff));
        int removed = before - cache.size();
        if (removed > 0) {
            log.debug("Очищено {} устаревших записей кэша погоды", removed);
        }
    }

     // Формула Haversine (гаверсинусов) для точного расчета расстояния
    private double calculateDistanceKm(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue())) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return 6371.0 * c; // Средний радиус Земли в км
    }
}
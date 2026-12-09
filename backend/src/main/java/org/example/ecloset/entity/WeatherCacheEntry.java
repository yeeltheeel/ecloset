package org.example.ecloset.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WeatherCacheEntry(
        BigDecimal latitude,
        BigDecimal longitude,
        Integer temperature, // Может быть null, если запрашивали только rawJson
        String rawJson,      // Может быть null, если запрашивали только температуру (%t)
        LocalDateTime timestamp
) {}
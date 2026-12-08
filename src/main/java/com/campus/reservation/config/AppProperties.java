package com.campus.reservation.config;

import java.time.LocalTime;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.booking")
public record AppProperties(LocalTime openTime, LocalTime closeTime, int minMinutes, int maxHours) {
    public AppProperties {
        if (openTime == null || closeTime == null || !openTime.isBefore(closeTime)
                || minMinutes <= 0 || maxHours <= 0 || minMinutes > maxHours * 60L) {
            throw new IllegalArgumentException("Invalid campus booking hours or duration limits.");
        }
    }
}

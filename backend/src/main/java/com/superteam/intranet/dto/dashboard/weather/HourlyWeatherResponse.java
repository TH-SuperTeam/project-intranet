package com.superteam.intranet.dto.dashboard.weather;

import java.time.Instant;

public record HourlyWeatherResponse(
        Instant time,
        double temperature,
        int weatherCode
) {
}


package com.superteam.intranet.controller.dashboard.weather;

import com.superteam.intranet.dto.dashboard.weather.WeatherResponse;
import com.superteam.intranet.service.dashboard.weather.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }
    // Hämtar aktuell väderprognos för skolan.
    @GetMapping
    public WeatherResponse getCurrentWeather() {
        return weatherService.getCurrentWeather();
    }
}


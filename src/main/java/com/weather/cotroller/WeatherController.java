package com.weather.cotroller;

import com.weather.model.WeatherData;
import com.weather.service.WeatherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("weatherData", null);
        return "index";
    }


    @PostMapping("/weather")
    public String getWeather(@RequestParam String zipCode, Model model) {
        boolean isCached = weatherService.isCached(zipCode);
        WeatherData originalWeatherData = weatherService.getWeatherData(zipCode);

        // Use copy constructor to create new instance with cache status
        WeatherData weatherData = new WeatherData(originalWeatherData, isCached);

        model.addAttribute("weatherData", weatherData);
        return "index";
    }
}
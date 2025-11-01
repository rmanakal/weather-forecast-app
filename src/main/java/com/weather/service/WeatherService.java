package com.weather.service;

import com.weather.model.WeatherData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.ResponseEntity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;

@Service
public class WeatherService {

    @Value("${weather.api.key:default}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final WebClient webClient;
    private final CacheService cacheService;
    private final ObjectMapper objectMapper;

    // Mock data for fallback
    private final List<String> descriptions = Arrays.asList(
            "Clear sky", "Partly cloudy", "Cloudy", "Light rain", "Heavy snow", "Windy",
            "Thunderstorm", "Foggy morning", "Sunny", "Overcast"
    );

    private final Random random = new Random();

    // ZIP code to location mapping for fallback
    private final Map<String, LocationInfo> zipCodeLocationMap = createLocationMap();

    public WeatherService(RestTemplate restTemplate, WebClient webClient, CacheService cacheService, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.webClient = webClient;
        this.cacheService = cacheService;
        this.objectMapper = objectMapper;
    }

    @Cacheable(value = "weather", key = "#zipCode")
    public WeatherData getWeatherData(String zipCode) {
        // Use enhanced mock data with real location information
        return getEnhancedMockWeatherData(zipCode);
    }

    private WeatherData getEnhancedMockWeatherData(String zipCode) {
        // Simulate API delay
        try {
            Thread.sleep(800);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Get real location data
        LocationInfo locationInfo = getLocationFromZipCode(zipCode);
        String location = locationInfo.getCity() + ", " + locationInfo.getState();

        // Generate realistic weather based on location
        String description = getRealisticWeatherDescription(locationInfo);
        WeatherData.WeatherCondition condition = WeatherData.WeatherCondition.fromDescription(description);

        // Generate realistic temperature ranges based on location and season
        double baseTemp = getSeasonalBaseTemp(locationInfo.getLatitude());
        double temp = Math.round((baseTemp + (random.nextDouble() * 15 - 7.5)) * 10.0) / 10.0;
        double high = Math.round((temp + random.nextDouble() * 12) * 10.0) / 10.0;
        double low = Math.round((temp - random.nextDouble() * 15) * 10.0) / 10.0;

        // Realistic weather parameters
        double humidity = getRealisticHumidity(description, locationInfo);
        double windSpeed = getRealisticWindSpeed(description);
        double pressure = getRealisticPressure(locationInfo.getLatitude(), description);

        WeatherData weatherData = WeatherData.builder(zipCode)
                .location(location)
                .temperature(temp)
                .high(high)
                .low(low)
                .description(description)
                .humidity(Math.round(humidity * 10.0) / 10.0)
                .windSpeed(Math.round(windSpeed * 10.0) / 10.0)
                .pressure(Math.round(pressure * 10.0) / 10.0)
                .fromCache(false)
                .condition(condition)
                .extendedForecast(generateRealisticExtendedForecast(locationInfo))
                .build();

        return weatherData;
    }

    // Location data class
    private static class LocationInfo {
        private String city;
        private String state;
        private double latitude;
        private double longitude;

        public LocationInfo(String city, String state, double latitude, double longitude) {
            this.city = city;
            this.state = state;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public String getCity() { return city; }
        public String getState() { return state; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
    }

    // Get location from free Zippopotam API
    private LocationInfo getLocationFromZipCode(String zipCode) {
        try {
            String apiUrl = "https://api.zippopotam.us/us/" + zipCode;

            ResponseEntity<String> response = restTemplate.getForEntity(apiUrl, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode places = root.path("places");
                if (places.isArray() && places.size() > 0) {
                    JsonNode place = places.get(0);
                    String city = place.path("place name").asText();
                    String state = place.path("state").asText();
                    double latitude = place.path("latitude").asDouble();
                    double longitude = place.path("longitude").asDouble();

                    return new LocationInfo(city, state, latitude, longitude);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching location from API for ZIP " + zipCode + ": " + e.getMessage());
        }

        // Fallback to hardcoded mapping
        return getFallbackLocation(zipCode);
    }

    private Map<String, LocationInfo> createLocationMap() {
        Map<String, LocationInfo> map = new HashMap<>();
        map.put("10001", new LocationInfo("New York", "NY", 40.7505, -73.9964));
        map.put("90210", new LocationInfo("Beverly Hills", "CA", 34.0901, -118.4065));
        map.put("33101", new LocationInfo("Miami", "FL", 25.7617, -80.1918));
        map.put("60601", new LocationInfo("Chicago", "IL", 41.8781, -87.6298));
        map.put("75201", new LocationInfo("Dallas", "TX", 32.7791, -96.8089));
        map.put("98101", new LocationInfo("Seattle", "WA", 47.6062, -122.3321));
        map.put("30301", new LocationInfo("Atlanta", "GA", 33.7490, -84.3880));
        map.put("19101", new LocationInfo("Philadelphia", "PA", 39.9526, -75.1652));
        map.put("85001", new LocationInfo("Phoenix", "AZ", 33.4484, -112.0740));
        map.put("78201", new LocationInfo("San Antonio", "TX", 29.4241, -98.4936));
        map.put("92101", new LocationInfo("San Diego", "CA", 32.7157, -117.1611));
        return map;
    }

    private LocationInfo getFallbackLocation(String zipCode) {
        return zipCodeLocationMap.getOrDefault(zipCode,
                new LocationInfo("Unknown", "State", 39.8283, -98.5795)); // Geographic center of US
    }

    // Realistic weather generation methods
    private double getSeasonalBaseTemp(double latitude) {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH);

        double latFactor = Math.abs(latitude);
        double seasonalAdjustment = getSeasonalAdjustment(month);

        // Base temperature formula considering latitude and season
        return 50 + (40 - latFactor * 0.8) + seasonalAdjustment;
    }

    private double getSeasonalAdjustment(int month) {
        // Northern hemisphere seasonal adjustments
        switch (month) {
            case 11: case 0: case 1: return -20;  // Winter
            case 2: case 3: case 4: return 0;     // Spring
            case 5: case 6: case 7: return 20;    // Summer
            case 8: case 9: case 10: return 5;    // Fall
            default: return 0;
        }
    }

    private String getRealisticWeatherDescription(LocationInfo location) {
        List<String> possibleDescriptions;

        // Regional weather patterns
        String state = location.getState();
        if (state.equals("CA") || state.equals("FL") || state.equals("AZ")) {
            possibleDescriptions = Arrays.asList("Sunny", "Clear sky", "Partly cloudy", "Mostly Sunny");
        } else if (state.equals("WA") || state.equals("OR")) {
            possibleDescriptions = Arrays.asList("Cloudy", "Light rain", "Overcast", "Drizzle");
        } else if (state.equals("CO") || state.equals("UT") || state.equals("WY")) {
            possibleDescriptions = Arrays.asList("Sunny", "Clear", "Partly cloudy", "Snow");
        } else if (state.equals("FL") || state.equals("LA") || state.equals("AL")) {
            possibleDescriptions = Arrays.asList("Partly cloudy", "Humid", "Light rain", "Thunderstorm");
        } else {
            possibleDescriptions = Arrays.asList("Partly Cloudy", "Mostly Cloudy", "Clear", "Sunny");
        }

        return possibleDescriptions.get(random.nextInt(possibleDescriptions.size()));
    }

    private double getRealisticHumidity(String description, LocationInfo location) {
        double baseHumidity;

        if (description.toLowerCase().contains("rain") || description.toLowerCase().contains("storm")) {
            baseHumidity = 80 + random.nextDouble() * 20;
        } else if (description.toLowerCase().contains("cloud") || description.toLowerCase().contains("fog")) {
            baseHumidity = 60 + random.nextDouble() * 30;
        } else {
            baseHumidity = 30 + random.nextDouble() * 40;
        }

        // Coastal areas tend to be more humid
        if (isCoastalState(location.getState())) {
            baseHumidity += 15;
        }

        return Math.min(baseHumidity, 100);
    }

    private double getRealisticWindSpeed(String description) {
        if (description.toLowerCase().contains("storm") || description.toLowerCase().contains("windy")) {
            return 15 + random.nextDouble() * 25;
        } else {
            return 5 + random.nextDouble() * 15;
        }
    }

    private double getRealisticPressure(double latitude, String description) {
        double basePressure = 1013.25; // Standard sea level pressure

        // Adjust for altitude/latitude roughly
        basePressure -= (Math.abs(latitude) * 0.1);

        // Adjust for weather conditions
        if (description.toLowerCase().contains("rain") || description.toLowerCase().contains("storm")) {
            basePressure -= 10 + random.nextDouble() * 20;
        } else if (description.toLowerCase().contains("clear") || description.toLowerCase().contains("sunny")) {
            basePressure += 5 + random.nextDouble() * 10;
        }

        return basePressure + (random.nextDouble() * 30 - 15);
    }

    private boolean isCoastalState(String state) {
        return Arrays.asList("CA", "FL", "NY", "TX", "WA", "OR", "MA", "NC", "SC", "GA", "VA", "MD").contains(state);
    }

    private List<WeatherData.DailyForecast> generateRealisticExtendedForecast(LocationInfo locationInfo) {
        double currentBaseTemp = getSeasonalBaseTemp(locationInfo.getLatitude());
        String[] days = {"Tomorrow", "Day 2", "Day 3"};

        return Arrays.asList(
                createDailyForecast(days[0], currentBaseTemp, locationInfo),
                createDailyForecast(days[1], currentBaseTemp + random.nextDouble() * 4 - 2, locationInfo),
                createDailyForecast(days[2], currentBaseTemp + random.nextDouble() * 6 - 3, locationInfo)
        );
    }

    private WeatherData.DailyForecast createDailyForecast(String day, double baseTemp, LocationInfo locationInfo) {
        double high = Math.round((baseTemp + random.nextDouble() * 8) * 10.0) / 10.0;
        double low = Math.round((baseTemp - random.nextDouble() * 12) * 10.0) / 10.0;
        String description = getRealisticWeatherDescription(locationInfo);
        WeatherData.WeatherCondition condition = WeatherData.WeatherCondition.fromDescription(description);

        return new WeatherData.DailyForecast(day, high, low, description, condition);
    }

    public boolean isCached(String zipCode) {
        return cacheService.isCached("weather", zipCode);
    }
}
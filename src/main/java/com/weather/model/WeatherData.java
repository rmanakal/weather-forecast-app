package com.weather.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherData {
    private final String zipCode;
    private final String location;
    private final double temperature;
    private final double high;
    private final double low;
    private final String description;
    private final double humidity;
    private final double windSpeed;
    private final double pressure;
    private final LocalDateTime timestamp;
    private final boolean fromCache;
    private final List<DailyForecast> extendedForecast;
    private final WeatherCondition condition; // Added this field

    // Copy constructor
    public WeatherData(WeatherData original, boolean fromCache) {
        this.zipCode = original.zipCode;
        this.location = original.location;
        this.temperature = original.temperature;
        this.high = original.high;
        this.low = original.low;
        this.description = original.description;
        this.humidity = original.humidity;
        this.windSpeed = original.windSpeed;
        this.pressure = original.pressure;
        this.timestamp = original.timestamp;
        this.fromCache = fromCache; // Only this field changes
        this.extendedForecast = original.extendedForecast;
        this.condition = original.condition;
    }
    private WeatherData(Builder builder) {
        this.zipCode = builder.zipCode;
        this.location = builder.location;
        this.temperature = builder.temperature;
        this.high = builder.high;
        this.low = builder.low;
        this.description = builder.description;
        this.humidity = builder.humidity;
        this.windSpeed = builder.windSpeed;
        this.pressure = builder.pressure;
        this.timestamp = builder.timestamp;
        this.fromCache = builder.fromCache;
        this.extendedForecast = builder.extendedForecast;
        this.condition = builder.condition; // Added this line
    }

    public static Builder builder(String zipCode) {
        return new Builder(zipCode);
    }

    // Getters
    public String getZipCode() { return zipCode; }
    public String getLocation() { return location; }
    public double getTemperature() { return temperature; }
    public double getHigh() { return high; }
    public double getLow() { return low; }
    public String getDescription() { return description; }
    public double getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }
    public double getPressure() { return pressure; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isFromCache() { return fromCache; }
    public List<DailyForecast> getExtendedForecast() { return extendedForecast; }
    public WeatherCondition getCondition() { return condition; } // Added getter

    // Builder Class
    public static class Builder {
        private final String zipCode;
        private String location;
        private double temperature;
        private double high;
        private double low;
        private String description;
        private double humidity;
        private double windSpeed;
        private double pressure;
        private LocalDateTime timestamp = LocalDateTime.now();
        private boolean fromCache;
        private List<DailyForecast> extendedForecast;
        private WeatherCondition condition = WeatherCondition.CLEAR; // Added with default value

        public Builder(String zipCode) {
            this.zipCode = zipCode;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder temperature(double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder high(double high) {
            this.high = high;
            return this;
        }

        public Builder low(double low) {
            this.low = low;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder humidity(double humidity) {
            this.humidity = humidity;
            return this;
        }

        public Builder windSpeed(double windSpeed) {
            this.windSpeed = windSpeed;
            return this;
        }

        public Builder pressure(double pressure) {
            this.pressure = pressure;
            return this;
        }

        public Builder fromCache(boolean fromCache) {
            this.fromCache = fromCache;
            return this;
        }

        public Builder extendedForecast(List<DailyForecast> extendedForecast) {
            this.extendedForecast = extendedForecast;
            return this;
        }

        public Builder condition(WeatherCondition condition) { // Added condition setter
            this.condition = condition;
            return this;
        }

        public WeatherData build() {
            return new WeatherData(this);
        }
    }

    // Daily Forecast class
    public static class DailyForecast {
        private final String day;
        private final double high;
        private final double low;
        private final String description;
        private final WeatherCondition condition; // Added condition to DailyForecast

        public DailyForecast(String day, double high, double low, String description, WeatherCondition condition) {
            this.day = day;
            this.high = high;
            this.low = low;
            this.description = description;
            this.condition = condition;
        }

        public String getDay() { return day; }
        public double getHigh() { return high; }
        public double getLow() { return low; }
        public String getDescription() { return description; }
        public WeatherCondition getCondition() { return condition; } // Added getter
    }

    // Weather Condition Enum
    public enum WeatherCondition {
        CLEAR("Clear", "fas fa-sun", "text-warning"),
        CLOUDY("Cloudy", "fas fa-cloud", "text-secondary"),
        PARTLY_CLOUDY("Partly Cloudy", "fas fa-cloud-sun", "text-warning"),
        RAIN("Rain", "fas fa-cloud-rain", "text-primary"),
        SNOW("Snow", "fas fa-snowflake", "text-info"),
        THUNDERSTORM("Thunderstorm", "fas fa-bolt", "text-warning"),
        FOG("Fog", "fas fa-smog", "text-secondary"),
        WINDY("Windy", "fas fa-wind", "text-info");

        private final String displayName;
        private final String icon;
        private final String textColor;

        WeatherCondition(String displayName, String icon, String textColor) {
            this.displayName = displayName;
            this.icon = icon;
            this.textColor = textColor;
        }

        public String getDisplayName() { return displayName; }
        public String getIcon() { return icon; }
        public String getTextColor() { return textColor; }

        public static WeatherCondition fromDescription(String description) {
            if (description == null) return CLEAR;

            String desc = description.toLowerCase();
            if (desc.contains("clear") || desc.contains("sunny")) return CLEAR;
            if (desc.contains("partly cloudy")) return PARTLY_CLOUDY;
            if (desc.contains("cloudy")) return CLOUDY;
            if (desc.contains("rain") || desc.contains("drizzle")) return RAIN;
            if (desc.contains("snow") || desc.contains("sleet")) return SNOW;
            if (desc.contains("thunder") || desc.contains("storm")) return THUNDERSTORM;
            if (desc.contains("fog") || desc.contains("mist")) return FOG;
            if (desc.contains("wind")) return WINDY;
            return CLEAR;
        }
    }
}
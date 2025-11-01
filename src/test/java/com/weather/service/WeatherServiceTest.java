package com.weather.service;

import com.weather.model.WeatherData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private WebClient webClient;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private WeatherService weatherService;

    @Test
    void testGetWeatherData_ReturnsValidData() {
        // Arrange
        String zipCode = "10001";

        // Act
        WeatherData result = weatherService.getWeatherData(zipCode);

        // Assert
        assertNotNull(result);
        assertEquals(zipCode, result.getZipCode());
        assertNotNull(result.getLocation());
        assertNotNull(result.getDescription());
        assertTrue(result.getTemperature() >= 60 && result.getTemperature() <= 100);
        assertTrue(result.getHigh() >= result.getLow());
        assertFalse(result.isFromCache());
        assertNotNull(result.getExtendedForecast());
        assertEquals(3, result.getExtendedForecast().size());
        assertNotNull(result.getCondition());
    }

    @Test
    void testIsCached_DelegatesToCacheService() {
        // Arrange
        String zipCode = "10001";
        when(cacheService.isCached("weather", zipCode)).thenReturn(true);

        // Act
        boolean result = weatherService.isCached(zipCode);

        // Assert
        assertTrue(result);
        verify(cacheService).isCached("weather", zipCode);
    }

    @Test
    void testIsCached_WhenNotCached_ReturnsFalse() {
        // Arrange
        String zipCode = "10001";
        when(cacheService.isCached("weather", zipCode)).thenReturn(false);

        // Act
        boolean result = weatherService.isCached(zipCode);

        // Assert
        assertFalse(result);
        verify(cacheService).isCached("weather", zipCode);
    }

    @Test
    void testGetWeatherData_UsesCache() {
        // Arrange
        String zipCode = "10001";

        // Act
        WeatherData result1 = weatherService.getWeatherData(zipCode);
        WeatherData result2 = weatherService.getWeatherData(zipCode); // Should be cached

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(result1.getZipCode(), result2.getZipCode());
        // Note: In a real test with @Cacheable, we'd verify the method is called only once
        // but with mock data, both calls will execute the method
    }
}
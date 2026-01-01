package com.mycompany.weather.app;

import java.util.List;

/**
 * ============================================================================
 * STRUCTURAL PATTERN: ADAPTER - TARGET INTERFACE
 * ============================================================================
 * 
 * Purpose: This interface defines what our application EXPECTS from a weather
 * provider. It's the TARGET interface in the Adapter pattern.
 * 
 * Why this interface?
 * - Our application wants to work with simple ForecastData objects
 * - We don't want to deal with complex JSON or external API specifics
 * - The Adapter will implement this interface and handle the translation
 * 
 * Adapter Pattern Components:
 * - TARGET (this interface): What the client expects
 * - ADAPTEE: The incompatible class (OpenWeatherMapMock)
 * - ADAPTER: Translates between Target and Adaptee (OpenWeatherAdapter)
 * ============================================================================
 */
public interface IWeatherProvider {

    /**
     * Get 5-day weather forecast for the specified city
     * 
     * @param city The city name to get forecast for
     * @return List of ForecastData objects (one per day)
     */
    List<ForecastData> getForecast(String city);
}

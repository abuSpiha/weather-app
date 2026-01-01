package com.mycompany.weather.app;

import java.util.List;

/**
 * ============================================================================
 * BEHAVIORAL PATTERN: OBSERVER - OBSERVER INTERFACE
 * ============================================================================
 * 
 * Purpose: Defines the contract for all objects that want to be notified
 * when the WeatherStation's data changes.
 * 
 * Why Observer pattern here?
 * - Multiple displays need to update when weather data changes
 * - We want loose coupling between the data source and displays
 * - New displays can be added without modifying WeatherStation
 * 
 * Observer Pattern Components:
 * - SUBJECT: Holds state and notifies observers (WeatherStation)
 * - OBSERVER (this interface): Contract for notification receivers
 * - CONCRETE OBSERVERS: Actual displays (ForecastPanel, StatisticsPanel)
 * ============================================================================
 */
public interface IObserver {

    /**
     * Called by the Subject when its state changes
     * 
     * @param forecasts The updated 5-day forecast data
     */
    void update(List<ForecastData> forecasts);
}

package com.mycompany.weather.app;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * BEHAVIORAL PATTERN: OBSERVER - CONCRETE SUBJECT
 * ============================================================================
 * 
 * Purpose: WeatherStation is the SUBJECT that holds the weather data state.
 * When the weather data changes, it automatically notifies all registered
 * observers (displays/panels).
 * 
 * This class demonstrates:
 * 1. Maintaining a list of observers
 * 2. Providing registration/removal methods
 * 3. Notifying all observers when setWeatherData() is called
 * 
 * The "push" model is used: Subject pushes all data to observers
 * (alternatively, "pull" model would let observers pull what they need)
 * ============================================================================
 */
public class WeatherStation implements ISubject {

    // List of observers (displays) registered to receive updates
    private final List<IObserver> observers;

    // Current weather data state
    private List<ForecastData> currentForecast;

    /**
     * Constructor - initializes the observer list
     */
    public WeatherStation() {
        this.observers = new ArrayList<>();
        this.currentForecast = new ArrayList<>();
        System.out.println("[SUBJECT] WeatherStation created. Ready to accept observers.");
    }

    /**
     * Register a new observer to receive weather updates
     * Part of the ISubject interface implementation
     */
    @Override
    public void registerObserver(IObserver observer) {
        observers.add(observer);
        System.out.println("[SUBJECT] Observer registered. Total observers: " + observers.size());
    }

    /**
     * Remove an observer from the notification list
     * Part of the ISubject interface implementation
     */
    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("[SUBJECT] Observer removed. Total observers: " + observers.size());
    }

    /**
     * Notify all registered observers of the state change
     * This is called automatically when weather data changes
     * Part of the ISubject interface implementation
     */
    @Override
    public void notifyObservers() {
        System.out.println("[SUBJECT] Notifying " + observers.size() + " observer(s) of data change...");
        for (IObserver observer : observers) {
            observer.update(currentForecast);
        }
    }

    /**
     * Update the weather data and notify all observers
     * This is the main method that triggers the Observer pattern
     * 
     * @param forecasts The new 5-day forecast data
     */
    public void setWeatherData(List<ForecastData> forecasts) {
        System.out.println("[SUBJECT] Weather data updated with " + forecasts.size() + " forecast entries.");
        this.currentForecast = forecasts;

        // Automatically notify observers when data changes
        // This is the core of the Observer pattern
        notifyObservers();
    }

    /**
     * Get the current forecast data
     * 
     * @return The current 5-day forecast
     */
    public List<ForecastData> getCurrentForecast() {
        return currentForecast;
    }
}

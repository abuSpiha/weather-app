package com.mycompany.weather.app;

/**
 * ============================================================================
 * CREATIONAL PATTERN: SINGLETON
 * ============================================================================
 * 
 * Purpose: Ensures only ONE instance of WeatherConfig exists throughout the
 * application lifecycle. This pattern is used for managing configuration
 * settings that should be globally accessible and consistent.
 * 
 * Why Singleton here?
 * - Configuration settings (API key, default city) should be centralized
 * - Prevents inconsistent configuration across different parts of the app
 * - Lazy initialization saves resources if config is not needed
 * 
 * Key Implementation Points:
 * 1. Private static instance variable
 * 2. Private constructor (prevents external instantiation)
 * 3. Public static getInstance() method (global access point)
 * ============================================================================
 */
public class WeatherConfig {

    // The single instance of this class (Singleton)
    private static WeatherConfig instance;

    // Configuration properties
    private String apiKey;
    private String defaultCity;
    private String units;

    /**
     * Private constructor - prevents instantiation from outside
     * This is a KEY requirement of the Singleton pattern
     */
    private WeatherConfig() {
        // Initialize with default configuration values
        this.apiKey = "4f08a11328d25b635eea3ce79139e3bb";
        this.defaultCity = "Tripoli";
        this.units = "metric"; // Celsius

        System.out.println("[SINGLETON] WeatherConfig instance created with default settings.");
    }

    /**
     * Public static method to get the single instance (Lazy Initialization)
     * This is the ONLY way to access the WeatherConfig object
     * 
     * @return The single WeatherConfig instance
     */
    public static WeatherConfig getInstance() {
        if (instance == null) {
            // Create instance only when first requested (lazy initialization)
            instance = new WeatherConfig();
        }
        return instance;
    }

    // Getters and Setters for configuration properties

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getDefaultCity() {
        return defaultCity;
    }

    public void setDefaultCity(String defaultCity) {
        this.defaultCity = defaultCity;
    }

    public String getUnits() {
        return units;
    }

    public void setUnits(String units) {
        this.units = units;
    }

    /**
     * Display current configuration (useful for debugging)
     */
    public void displayConfig() {
        System.out.println("=== Weather Configuration ===");
        System.out.println("API Key: " + apiKey);
        System.out.println("Default City: " + defaultCity);
        System.out.println("Units: " + units);
        System.out.println("=============================");
    }
}

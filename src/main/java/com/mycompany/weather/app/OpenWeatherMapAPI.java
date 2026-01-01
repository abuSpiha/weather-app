package com.mycompany.weather.app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * ============================================================================
 * STRUCTURAL PATTERN: ADAPTER - ADAPTEE CLASS (REAL API VERSION)
 * ============================================================================
 * 
 * Purpose: This class makes REAL HTTP requests to the OpenWeatherMap API.
 * It replaces the mock version and returns actual JSON data.
 * 
 * The Adapter pattern still applies:
 * - This class returns raw JSON (incompatible with our app's format)
 * - The OpenWeatherAdapter will still convert it to ForecastData objects
 * 
 * API Reference: https://openweathermap.org/forecast5
 * ============================================================================
 */
public class OpenWeatherMapAPI {

    private static final String API_BASE_URL = "https://api.openweathermap.org/data/2.5/forecast";

    private final String apiKey;
    private final String units;

    /**
     * Constructor - uses configuration from Singleton
     */
    public OpenWeatherMapAPI() {
        WeatherConfig config = WeatherConfig.getInstance();
        this.apiKey = config.getApiKey();
        this.units = config.getUnits();
        System.out.println("[ADAPTEE] OpenWeatherMapAPI initialized with real API connection.");
    }

    /**
     * Makes a real HTTP request to OpenWeatherMap API
     * Returns the raw JSON response
     * 
     * @param city The city to get forecast for
     * @return JSON string from the API, or error JSON on failure
     */
    public String getForecastJson(String city) {
        System.out.println("[ADAPTEE] OpenWeatherMapAPI.getForecastJson() - Fetching REAL data for: " + city);

        try {
            // Build the API URL with query parameters
            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
            String urlString = String.format("%s?q=%s&appid=%s&units=%s&cnt=40",
                    API_BASE_URL, encodedCity, apiKey, units);

            URL url = URI.create(urlString).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read the response
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                System.out.println("[ADAPTEE] Successfully received data from OpenWeatherMap API.");
                return response.toString();

            } else {
                // Read error response
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                StringBuilder errorResponse = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    errorResponse.append(line);
                }
                reader.close();

                System.err.println("[ADAPTEE] API Error " + responseCode + ": " + errorResponse);
                return createErrorJson("API Error: " + responseCode);
            }

        } catch (Exception e) {
            System.err.println("[ADAPTEE] Connection Error: " + e.getMessage());
            return createErrorJson("Connection Error: " + e.getMessage());
        }
    }

    /**
     * Creates a minimal error JSON that the adapter can handle gracefully
     */
    private String createErrorJson(String errorMessage) {
        return "{\"cod\":\"error\",\"message\":\"" + errorMessage + "\",\"list\":[]}";
    }
}

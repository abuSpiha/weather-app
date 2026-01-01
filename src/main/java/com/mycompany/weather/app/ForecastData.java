package com.mycompany.weather.app;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * ============================================================================
 * DATA TRANSFER OBJECT for the Adapter Pattern (COMPLETE DATA VERSION)
 * ============================================================================
 * 
 * Contains ALL available fields from the OpenWeatherMap 5-Day Forecast API.
 * ============================================================================
 */
public class ForecastData {

    // Date/Time
    private String dateTime; // Formatted date/time string
    private long timestamp; // Unix timestamp

    // Temperature
    private double temperature; // Current temperature
    private double tempMin; // Minimum temperature
    private double tempMax; // Maximum temperature
    private double feelsLike; // "Feels like" temperature

    // Atmosphere
    private int humidity; // Humidity percentage
    private int pressure; // Atmospheric pressure (hPa)
    private int visibility; // Visibility in meters
    private int cloudiness; // Cloudiness percentage

    // Wind
    private double windSpeed; // Wind speed (m/s)
    private int windDegree; // Wind direction (degrees)
    private double windGust; // Wind gust speed (m/s)

    // Precipitation
    private double pop; // Probability of precipitation (0-1)
    private double rainVolume; // Rain volume for 3 hours (mm)
    private double snowVolume; // Snow volume for 3 hours (mm)

    // Weather condition
    private String description; // Weather description
    private String icon; // Weather icon/emoji
    private int weatherId; // Weather condition ID

    /**
     * Full constructor with all fields
     */
    public ForecastData(long timestamp, double temperature, double tempMin, double tempMax,
            double feelsLike, int humidity, int pressure, int visibility,
            int cloudiness, double windSpeed, int windDegree, double windGust,
            double pop, double rainVolume, double snowVolume,
            String description, int weatherId) {
        this.timestamp = timestamp;
        this.dateTime = formatDateTime(timestamp);
        this.temperature = temperature;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.pressure = pressure;
        this.visibility = visibility;
        this.cloudiness = cloudiness;
        this.windSpeed = windSpeed;
        this.windDegree = windDegree;
        this.windGust = windGust;
        this.pop = pop;
        this.rainVolume = rainVolume;
        this.snowVolume = snowVolume;
        this.description = description;
        this.weatherId = weatherId;
        this.icon = determineIcon(description, weatherId);
    }

    /**
     * Formats Unix timestamp to readable date/time
     */
    private String formatDateTime(long timestamp) {
        Instant instant = Instant.ofEpochSecond(timestamp);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d HH:mm")
                .withZone(ZoneId.systemDefault());
        return formatter.format(instant);
    }

    /**
     * Determines the appropriate weather icon based on description and ID
     */
    private String determineIcon(String description, int weatherId) {
        // Weather condition codes: https://openweathermap.org/weather-conditions
        if (weatherId >= 200 && weatherId < 300)
            return "⛈️"; // Thunderstorm
        if (weatherId >= 300 && weatherId < 400)
            return "🌧️"; // Drizzle
        if (weatherId >= 500 && weatherId < 600)
            return "🌧️"; // Rain
        if (weatherId >= 600 && weatherId < 700)
            return "❄️"; // Snow
        if (weatherId >= 700 && weatherId < 800)
            return "🌫️"; // Atmosphere (fog, mist)
        if (weatherId == 800)
            return "☀️"; // Clear
        if (weatherId == 801)
            return "🌤️"; // Few clouds
        if (weatherId == 802)
            return "⛅"; // Scattered clouds
        if (weatherId >= 803)
            return "☁️"; // Cloudy

        return "🌡️";
    }

    /**
     * Converts wind degrees to compass direction
     */
    public String getWindDirection() {
        String[] directions = { "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE",
                "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW" };
        int index = (int) Math.round(windDegree / 22.5) % 16;
        return directions[index];
    }

    /**
     * Returns precipitation probability as percentage
     */
    public int getPopPercent() {
        return (int) Math.round(pop * 100);
    }

    // Getters
    public String getDateTime() {
        return dateTime;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getTempMin() {
        return tempMin;
    }

    public double getTempMax() {
        return tempMax;
    }

    public double getFeelsLike() {
        return feelsLike;
    }

    public int getHumidity() {
        return humidity;
    }

    public int getPressure() {
        return pressure;
    }

    public int getVisibility() {
        return visibility;
    }

    public int getCloudiness() {
        return cloudiness;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public int getWindDegree() {
        return windDegree;
    }

    public double getWindGust() {
        return windGust;
    }

    public double getPop() {
        return pop;
    }

    public double getRainVolume() {
        return rainVolume;
    }

    public double getSnowVolume() {
        return snowVolume;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }

    public int getWeatherId() {
        return weatherId;
    }

    @Override
    public String toString() {
        return String.format("%s: %s %.1f°C (Feels: %.1f°C) | 💧%d%% | 💨%.1fm/s %s | ☔%d%%",
                dateTime, icon, temperature, feelsLike, humidity, windSpeed, getWindDirection(), getPopPercent());
    }
}

package com.mycompany.weather.app;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * STRUCTURAL PATTERN: ADAPTER - ADAPTER CLASS
 * ============================================================================
 * 
 * Parses 40 forecast entries and aggregates into 5 daily summaries with
 * calculated min/max temperatures from all 8 entries per day.
 * ============================================================================
 */
public class OpenWeatherAdapter implements IWeatherProvider {

    private final OpenWeatherMapAPI adaptee;

    public OpenWeatherAdapter() {
        this.adaptee = new OpenWeatherMapAPI();
        System.out.println("[ADAPTER] OpenWeatherAdapter created, wrapping OpenWeatherMapAPI (REAL).");
    }

    @Override
    public List<ForecastData> getForecast(String city) {
        System.out.println("[ADAPTER] Translating request for city: " + city);

        String json = adaptee.getForecastJson(city);
        List<ForecastData> forecasts = parseJsonToForecastList(json);

        System.out.println("[ADAPTER] Successfully converted JSON to " + forecasts.size() + " daily forecasts.");
        return forecasts;
    }

    /**
     * Parses all 40 entries and aggregates into 5 daily summaries
     */
    private List<ForecastData> parseJsonToForecastList(String json) {
        List<ForecastData> allEntries = new ArrayList<>();
        List<ForecastData> dailyForecasts = new ArrayList<>();

        int listStart = json.indexOf("\"list\":");
        if (listStart == -1) {
            return dailyForecasts;
        }

        // Parse all entries
        String remaining = json.substring(listStart);
        int searchStart = 0;

        while (true) {
            int dtStart = remaining.indexOf("\"dt\":", searchStart);
            if (dtStart == -1) break;

            int nextEntry = remaining.indexOf("{\"dt\":", dtStart + 5);
            String entryJson = (nextEntry != -1) 
                ? remaining.substring(dtStart, nextEntry) 
                : remaining.substring(dtStart);

            try {
                ForecastData entry = parseEntry(entryJson);
                if (entry != null) {
                    allEntries.add(entry);
                }
            } catch (Exception e) {
                // Skip invalid entries
            }

            if (nextEntry == -1) break;
            searchStart = nextEntry - dtStart;
            remaining = remaining.substring(nextEntry - dtStart);
            searchStart = 0;
        }

        // Aggregate into 5 daily summaries (8 entries per day)
        int entriesPerDay = 8;
        for (int day = 0; day < 5; day++) {
            int startIdx = day * entriesPerDay;
            int endIdx = Math.min(startIdx + entriesPerDay, allEntries.size());
            
            if (startIdx >= allEntries.size()) break;
            
            // Calculate min/max across all entries for this day
            double dayMin = Double.MAX_VALUE;
            double dayMax = Double.MIN_VALUE;
            double totalTemp = 0;
            double totalHumidity = 0;
            double totalWind = 0;
            double totalPressure = 0;
            double maxPop = 0;
            double totalRain = 0;
            double totalSnow = 0;
            int count = 0;
            
            ForecastData midday = allEntries.get(Math.min(startIdx + 4, endIdx - 1));
            
            for (int i = startIdx; i < endIdx; i++) {
                ForecastData entry = allEntries.get(i);
                double temp = entry.getTemperature();
                
                if (temp < dayMin) dayMin = temp;
                if (temp > dayMax) dayMax = temp;
                totalTemp += temp;
                totalHumidity += entry.getHumidity();
                totalWind += entry.getWindSpeed();
                totalPressure += entry.getPressure();
                if (entry.getPop() > maxPop) maxPop = entry.getPop();
                totalRain += entry.getRainVolume();
                totalSnow += entry.getSnowVolume();
                count++;
            }
            
            ForecastData dailySummary = new ForecastData(
                midday.getTimestamp(),
                totalTemp / count,
                dayMin,
                dayMax,
                midday.getFeelsLike(),
                (int)(totalHumidity / count),
                (int)(totalPressure / count),
                midday.getVisibility(),
                midday.getCloudiness(),
                totalWind / count,
                midday.getWindDegree(),
                midday.getWindGust(),
                maxPop,
                totalRain,
                totalSnow,
                midday.getDescription(),
                midday.getWeatherId()
            );
            
            dailyForecasts.add(dailySummary);
        }

        return dailyForecasts;
    }

    private ForecastData parseEntry(String entryJson) {
        long timestamp = (long) extractDoubleValue(entryJson, "\"dt\":", 0);
        double temp = extractDoubleValue(entryJson, "\"temp\":", 0);
        double tempMin = extractDoubleValue(entryJson, "\"temp_min\":", 0);
        double tempMax = extractDoubleValue(entryJson, "\"temp_max\":", 0);
        double feelsLike = extractDoubleValue(entryJson, "\"feels_like\":", 0);
        int humidity = (int) extractDoubleValue(entryJson, "\"humidity\":", 0);
        int pressure = (int) extractDoubleValue(entryJson, "\"pressure\":", 0);
        int visibility = (int) extractDoubleValue(entryJson, "\"visibility\":", 0);
        
        int cloudsStart = entryJson.indexOf("\"clouds\"");
        int cloudiness = (cloudsStart != -1) ? (int) extractDoubleValue(entryJson, "\"all\":", cloudsStart) : 0;
        
        double windSpeed = extractDoubleValue(entryJson, "\"speed\":", 0);
        int windDegree = (int) extractDoubleValue(entryJson, "\"deg\":", 0);
        double windGust = extractDoubleValue(entryJson, "\"gust\":", 0);
        double pop = extractDoubleValue(entryJson, "\"pop\":", 0);
        
        double rainVolume = 0;
        if (entryJson.contains("\"rain\"")) {
            rainVolume = extractDoubleValue(entryJson, "\"3h\":", entryJson.indexOf("\"rain\""));
        }
        
        double snowVolume = 0;
        if (entryJson.contains("\"snow\"")) {
            snowVolume = extractDoubleValue(entryJson, "\"3h\":", entryJson.indexOf("\"snow\""));
        }
        
        String description = extractStringValue(entryJson, "\"description\":", 0);
        int weatherStart = entryJson.indexOf("\"weather\"");
        int weatherId = (weatherStart != -1) ? (int) extractDoubleValue(entryJson, "\"id\":", weatherStart) : 0;

        return new ForecastData(
            timestamp, temp, tempMin, tempMax, feelsLike,
            humidity, pressure, visibility, cloudiness,
            windSpeed, windDegree, windGust,
            pop, rainVolume, snowVolume,
            description, weatherId
        );
    }

    private double extractDoubleValue(String json, String key, int startPos) {
        int keyStart = json.indexOf(key, startPos);
        if (keyStart == -1) return 0.0;

        int valueStart = keyStart + key.length();
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }

        int valueEnd = valueStart;
        while (valueEnd < json.length()) {
            char c = json.charAt(valueEnd);
            if (c == ',' || c == '\n' || c == '}' || c == ']') break;
            valueEnd++;
        }

        try {
            return Double.parseDouble(json.substring(valueStart, valueEnd).trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String extractStringValue(String json, String key, int startPos) {
        int keyStart = json.indexOf(key, startPos);
        if (keyStart == -1) return "Unknown";

        int valueStart = json.indexOf("\"", keyStart + key.length());
        if (valueStart == -1) return "Unknown";
        valueStart++;

        int valueEnd = json.indexOf("\"", valueStart);
        if (valueEnd == -1) return "Unknown";

        return json.substring(valueStart, valueEnd);
    }
}

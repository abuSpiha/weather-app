# Weather Monitoring System - Design Patterns Report

## Executive Summary

The **Weather Monitoring System** is a Java Swing desktop application that fetches real-time weather forecasts from the OpenWeatherMap API and displays 5-day weather predictions. The application demonstrates the practical implementation of **three fundamental software design patterns**:

| Pattern | Category | Purpose in Application |
|---------|----------|----------------------|
| **Singleton** | Creational | Centralized configuration management |
| **Adapter** | Structural | API integration & data transformation |
| **Observer** | Behavioral | Automatic UI updates on data changes |

---

## Application Overview

### Purpose
A weather monitoring dashboard that displays:
- 5-day weather forecast with daily cards
- Statistical summary (5-day low/high, averages)
- Real-time data from OpenWeatherMap API

### Architecture Diagram

```mermaid
graph TD
    subgraph "Creational Pattern"
        WC[WeatherConfig<br/>SINGLETON]
    end
    
    subgraph "Structural Pattern"
        API[OpenWeatherMapAPI<br/>ADAPTEE]
        IWP[IWeatherProvider<br/>TARGET INTERFACE]
        OWA[OpenWeatherAdapter<br/>ADAPTER]
        OWA --> API
        OWA -.implements.-> IWP
    end
    
    subgraph "Behavioral Pattern"
        IS[ISubject<br/>SUBJECT INTERFACE]
        IO[IObserver<br/>OBSERVER INTERFACE]
        WS[WeatherStation<br/>CONCRETE SUBJECT]
        FP[ForecastPanel<br/>CONCRETE OBSERVER]
        SP[StatisticsPanel<br/>CONCRETE OBSERVER]
        WS -.implements.-> IS
        FP -.implements.-> IO
        SP -.implements.-> IO
        WS -->|notifies| FP
        WS -->|notifies| SP
    end
    
    subgraph "Main Application"
        WA[WeatherApp]
    end
    
    WA --> WC
    WA --> OWA
    WA --> WS
    API --> WC
```

### Project Structure

```
weather-app/src/main/java/com/mycompany/weather/app/
├── WeatherApp.java          # Main application (orchestrates all patterns)
├── WeatherConfig.java       # SINGLETON - Configuration management
├── IWeatherProvider.java    # ADAPTER - Target interface
├── OpenWeatherMapAPI.java   # ADAPTER - Adaptee (API client)
├── OpenWeatherAdapter.java  # ADAPTER - Adapter class
├── ISubject.java            # OBSERVER - Subject interface
├── IObserver.java           # OBSERVER - Observer interface
├── WeatherStation.java      # OBSERVER - Concrete Subject
├── ForecastPanel.java       # OBSERVER - Concrete Observer #1
├── StatisticsPanel.java     # OBSERVER - Concrete Observer #2
└── ForecastData.java        # Data Transfer Object
```

### Complete Application Class Diagram

This diagram shows all 11 classes with their attributes, methods, and relationships:

```mermaid
classDiagram
    %% Main Application
    class WeatherApp {
        -WeatherConfig config
        -IWeatherProvider adapter
        -WeatherStation station
        -ForecastPanel forecastPanel
        -StatisticsPanel statsPanel
        -JComboBox~String~ cityComboBox
        -JButton fetchButton
        -JLabel statusLabel
        -String[] LIBYAN_CITIES$
        +WeatherApp()
        -initializeUI()
        -createHeaderPanel() JPanel
        -createControlPanel() JPanel
        -fetchWeatherData()
        +main(String[] args)$
    }

    %% Singleton Pattern
    class WeatherConfig {
        -WeatherConfig instance$
        -String apiKey
        -String defaultCity
        -String units
        -WeatherConfig()
        +getInstance()$ WeatherConfig
        +getApiKey() String
        +setApiKey(String)
        +getDefaultCity() String
        +setDefaultCity(String)
        +getUnits() String
        +setUnits(String)
        +displayConfig()
    }

    %% Adapter Pattern - Target Interface
    class IWeatherProvider {
        <<interface>>
        +getForecast(String city) List~ForecastData~
    }

    %% Adapter Pattern - Adaptee
    class OpenWeatherMapAPI {
        -String apiKey
        -String units
        +OpenWeatherMapAPI()
        +getForecastJson(String city) String
        -createErrorJson(String) String
    }

    %% Adapter Pattern - Adapter
    class OpenWeatherAdapter {
        -OpenWeatherMapAPI adaptee
        +OpenWeatherAdapter()
        +getForecast(String city) List~ForecastData~
        -parseJsonToForecastList(String) List~ForecastData~
        -parseEntry(String) ForecastData
        -extractDoubleValue(String, String, int) double
        -extractStringValue(String, String, int) String
    }

    %% Observer Pattern - Subject Interface
    class ISubject {
        <<interface>>
        +registerObserver(IObserver)
        +removeObserver(IObserver)
        +notifyObservers()
    }

    %% Observer Pattern - Observer Interface
    class IObserver {
        <<interface>>
        +update(List~ForecastData~)
    }

    %% Observer Pattern - Concrete Subject
    class WeatherStation {
        -List~IObserver~ observers
        -List~ForecastData~ currentForecast
        +WeatherStation()
        +registerObserver(IObserver)
        +removeObserver(IObserver)
        +notifyObservers()
        +setWeatherData(List~ForecastData~)
        +getCurrentForecast() List~ForecastData~
    }

    %% Observer Pattern - Concrete Observer 1
    class ForecastPanel {
        -JPanel cardsPanel
        -JPanel[] dayCards
        -JLabel[] dateLabels
        -JLabel[] iconLabels
        -JLabel[] tempLabels
        -JLabel[] minMaxLabels
        +ForecastPanel()
        -createWeatherCard(int) JPanel
        +update(List~ForecastData~)
    }

    %% Observer Pattern - Concrete Observer 2
    class StatisticsPanel {
        -JLabel lowTempLabel
        -JLabel highTempLabel
        -JLabel avgTempLabel
        -JLabel avgHumidityLabel
        -JLabel avgWindLabel
        -JLabel avgPressureLabel
        +StatisticsPanel()
        -createStatBox(String, String) JPanel
        +update(List~ForecastData~)
    }

    %% Data Transfer Object
    class ForecastData {
        -String dateTime
        -long timestamp
        -double temperature
        -double tempMin
        -double tempMax
        -double feelsLike
        -int humidity
        -int pressure
        -int visibility
        -int cloudiness
        -double windSpeed
        -int windDegree
        -double windGust
        -double pop
        -double rainVolume
        -double snowVolume
        -String description
        -String icon
        -int weatherId
        +ForecastData(...)
        +getDateTime() String
        +getTemperature() double
        +getTempMin() double
        +getTempMax() double
        +getWindDirection() String
        +getPopPercent() int
        +toString() String
    }

    %% Relationships
    WeatherApp --> WeatherConfig : uses
    WeatherApp --> IWeatherProvider : uses
    WeatherApp --> WeatherStation : uses
    WeatherApp --> ForecastPanel : creates
    WeatherApp --> StatisticsPanel : creates

    OpenWeatherAdapter ..|> IWeatherProvider : implements
    OpenWeatherAdapter --> OpenWeatherMapAPI : adapts
    OpenWeatherAdapter ..> ForecastData : creates

    OpenWeatherMapAPI --> WeatherConfig : uses

    WeatherStation ..|> ISubject : implements
    WeatherStation --> IObserver : notifies
    WeatherStation ..> ForecastData : stores

    ForecastPanel ..|> IObserver : implements
    ForecastPanel ..> ForecastData : displays

    StatisticsPanel ..|> IObserver : implements
    StatisticsPanel ..> ForecastData : displays
```

---

## Pattern 1: Singleton (Creational)

### Intent
> **Ensure a class has only one instance and provide a global point of access to it.**

### Problem Solved
The application needs centralized configuration (API key, default city, units) that:
- Must be consistent across all components
- Should be accessible from anywhere without passing references
- Should only be initialized once

### Implementation

```mermaid
classDiagram
    class WeatherConfig {
        -WeatherConfig instance$
        -String apiKey
        -String defaultCity
        -String units
        -WeatherConfig()
        +getInstance()$ WeatherConfig
        +getApiKey() String
        +setApiKey(String)
        +getDefaultCity() String
        +getUnits() String
        +displayConfig()
    }
    
    WeatherConfig --> WeatherConfig : instance
    
    note for WeatherConfig "Private constructor prevents\nexternal instantiation.\ngetInstance() is the only\naccess point."
```

#### Class: [WeatherConfig.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/WeatherConfig.java)

```java
public class WeatherConfig {
    
    // 1. Private static instance variable
    private static WeatherConfig instance;
    
    // Configuration properties
    private String apiKey;
    private String defaultCity;
    private String units;
    
    // 2. Private constructor - prevents external instantiation
    private WeatherConfig() {
        this.apiKey = "4f08a11328d25b635eea3ce79139e3bb";
        this.defaultCity = "Tripoli";
        this.units = "metric";
    }
    
    // 3. Public static accessor - global access point
    public static WeatherConfig getInstance() {
        if (instance == null) {
            instance = new WeatherConfig();  // Lazy initialization
        }
        return instance;
    }
    
    // Getters and setters...
}
```

### Key Characteristics

| Characteristic | Implementation |
|---------------|----------------|
| **Private constructor** | Prevents `new WeatherConfig()` from outside |
| **Static instance** | Single shared instance across application |
| **Lazy initialization** | Created only when first requested |
| **Global access** | `WeatherConfig.getInstance()` from anywhere |

### Usage in Application

```java
// In WeatherApp.java - initialization
config = WeatherConfig.getInstance();
config.displayConfig();

// In OpenWeatherMapAPI.java - accessing configuration
WeatherConfig config = WeatherConfig.getInstance();
this.apiKey = config.getApiKey();
this.units = config.getUnits();
```

### Benefits Demonstrated
1. **Single source of truth** - API key stored in one place
2. **Easy access** - No need to pass config object through constructors
3. **Memory efficient** - Only one instance exists

---

## Pattern 2: Adapter (Structural)

### Intent
> **Convert the interface of a class into another interface clients expect. Adapter lets classes work together that couldn't otherwise because of incompatible interfaces.**

### Problem Solved
- OpenWeatherMap API returns complex JSON data
- Our application expects simple `List<ForecastData>` objects
- We need to translate between incompatible data formats

### Implementation

The Adapter pattern involves three components:

```mermaid
classDiagram
    class IWeatherProvider {
        <<interface>>
        +getForecast(city) List~ForecastData~
    }
    
    class OpenWeatherMapAPI {
        +getForecastJson(city) String
    }
    
    class OpenWeatherAdapter {
        -adaptee: OpenWeatherMapAPI
        +getForecast(city) List~ForecastData~
        -parseJsonToForecastList(json) List~ForecastData~
    }
    
    IWeatherProvider <|.. OpenWeatherAdapter : implements
    OpenWeatherAdapter --> OpenWeatherMapAPI : uses
```

#### 1. Target Interface: [IWeatherProvider.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/IWeatherProvider.java)

```java
public interface IWeatherProvider {
    /**
     * Get 5-day weather forecast for the specified city
     * @param city The city name to get forecast for
     * @return List of ForecastData objects (one per day)
     */
    List<ForecastData> getForecast(String city);
}
```

#### 2. Adaptee: [OpenWeatherMapAPI.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/OpenWeatherMapAPI.java)

```java
public class OpenWeatherMapAPI {
    
    private final String apiKey;
    private final String units;
    
    public OpenWeatherMapAPI() {
        WeatherConfig config = WeatherConfig.getInstance();
        this.apiKey = config.getApiKey();
        this.units = config.getUnits();
    }
    
    // Returns RAW JSON - incompatible with what our app expects
    public String getForecastJson(String city) {
        URL url = URI.create(urlString).toURL();
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        // ... HTTP request logic ...
        return response.toString();  // Returns JSON string
    }
}
```

#### 3. Adapter: [OpenWeatherAdapter.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/OpenWeatherAdapter.java)

```java
public class OpenWeatherAdapter implements IWeatherProvider {
    
    private final OpenWeatherMapAPI adaptee;  // Holds reference to incompatible class
    
    public OpenWeatherAdapter() {
        this.adaptee = new OpenWeatherMapAPI();
    }
    
    @Override
    public List<ForecastData> getForecast(String city) {
        // 1. Call adaptee's incompatible method
        String json = adaptee.getForecastJson(city);
        
        // 2. ADAPT the response to expected format
        List<ForecastData> forecasts = parseJsonToForecastList(json);
        
        return forecasts;
    }
    
    // Translation logic: JSON → ForecastData objects
    private List<ForecastData> parseJsonToForecastList(String json) {
        // Parses 40 entries from API
        // Aggregates into 5 daily summaries
        // Calculates min/max temperatures per day
        // Returns List<ForecastData>
    }
}
```

### Data Flow

```
┌─────────────────┐    getForecast()    ┌──────────────────┐
│   WeatherApp    │ ─────────────────► │ OpenWeatherAdapter│
└─────────────────┘                     └────────┬─────────┘
                                                 │
                              getForecastJson()  │
                                                 ▼
                                        ┌──────────────────┐
                                        │ OpenWeatherMapAPI │
                                        └────────┬─────────┘
                                                 │
                                                 ▼
                                        ┌──────────────────┐
                                        │ OpenWeatherMap   │
                                        │   Cloud API      │
                                        └────────┬─────────┘
                                                 │
                    JSON String                  │
          ◄──────────────────────────────────────┘
                                                 
          ┌──────────────────────────────────────┐
          │    Adapter translates JSON to        │
          │    List<ForecastData> objects        │
          └──────────────────────────────────────┘
```

### Benefits Demonstrated
1. **Decoupling** - Application doesn't depend on API specifics
2. **Single Responsibility** - Adapter handles all translation
3. **Extensibility** - Easy to switch to different weather APIs

---

## Pattern 3: Observer (Behavioral)

### Intent
> **Define a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically.**

### Problem Solved
- Multiple UI panels need to display weather data
- All panels should update simultaneously when new data arrives
- Adding/removing panels shouldn't require code changes

### Implementation

```mermaid
classDiagram
    class ISubject {
        <<interface>>
        +registerObserver(observer)
        +removeObserver(observer)
        +notifyObservers()
    }
    
    class IObserver {
        <<interface>>
        +update(forecasts)
    }
    
    class WeatherStation {
        -observers: List~IObserver~
        -currentForecast: List~ForecastData~
        +registerObserver(observer)
        +removeObserver(observer)
        +notifyObservers()
        +setWeatherData(forecasts)
    }
    
    class ForecastPanel {
        +update(forecasts)
    }
    
    class StatisticsPanel {
        +update(forecasts)
    }
    
    ISubject <|.. WeatherStation : implements
    IObserver <|.. ForecastPanel : implements
    IObserver <|.. StatisticsPanel : implements
    WeatherStation --> IObserver : notifies
```

#### 1. Subject Interface: [ISubject.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/ISubject.java)

```java
public interface ISubject {
    void registerObserver(IObserver observer);
    void removeObserver(IObserver observer);
    void notifyObservers();
}
```

#### 2. Observer Interface: [IObserver.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/IObserver.java)

```java
public interface IObserver {
    void update(List<ForecastData> forecasts);
}
```

#### 3. Concrete Subject: [WeatherStation.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/WeatherStation.java)

```java
public class WeatherStation implements ISubject {
    
    private final List<IObserver> observers;
    private List<ForecastData> currentForecast;
    
    public WeatherStation() {
        this.observers = new ArrayList<>();
        this.currentForecast = new ArrayList<>();
    }
    
    @Override
    public void registerObserver(IObserver observer) {
        observers.add(observer);
    }
    
    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers() {
        for (IObserver observer : observers) {
            observer.update(currentForecast);  // Push data to all observers
        }
    }
    
    // When data changes, automatically notify all observers
    public void setWeatherData(List<ForecastData> forecasts) {
        this.currentForecast = forecasts;
        notifyObservers();  // Automatic notification
    }
}
```

#### 4. Concrete Observers

**[ForecastPanel.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/ForecastPanel.java)** - Displays 5-day forecast cards:

```java
public class ForecastPanel extends JPanel implements IObserver {
    
    @Override
    public void update(List<ForecastData> forecasts) {
        // Update 5 forecast cards with new data
        for (int i = 0; i < Math.min(5, forecasts.size()); i++) {
            ForecastData data = forecasts.get(i);
            dateLabels[i].setText(data.getDateTime());
            iconLabels[i].setText(data.getIcon());
            tempLabels[i].setText(String.format("%.0f°C", data.getTemperature()));
            // ... update other labels
        }
    }
}
```

**[StatisticsPanel.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/StatisticsPanel.java)** - Displays 5-day summary statistics:

```java
public class StatisticsPanel extends JPanel implements IObserver {
    
    @Override
    public void update(List<ForecastData> forecasts) {
        // Calculate 5-day statistics
        double fiveDayLow = Double.MAX_VALUE;
        double fiveDayHigh = Double.MIN_VALUE;
        
        for (ForecastData data : forecasts) {
            if (data.getTempMin() < fiveDayLow) fiveDayLow = data.getTempMin();
            if (data.getTempMax() > fiveDayHigh) fiveDayHigh = data.getTempMax();
        }
        
        // Update UI labels
        lowTempLabel.setText(String.format("%.0f°C", fiveDayLow));
        highTempLabel.setText(String.format("%.0f°C", fiveDayHigh));
    }
}
```

### Observer Pattern Flow

```
┌─────────────┐     setWeatherData()     ┌────────────────┐
│ WeatherApp  │ ───────────────────────► │ WeatherStation │
└─────────────┘                          │   (Subject)    │
                                         └───────┬────────┘
                                                 │
                              notifyObservers()  │
                                                 │
                    ┌────────────────────────────┼────────────────────────┐
                    │                            │                        │
                    ▼                            ▼                        ▼
           ┌──────────────┐             ┌──────────────┐         ┌───────────────┐
           │ ForecastPanel│             │StatisticsPanel│         │ Future Panel? │
           │  (Observer)  │             │  (Observer)   │         │  (Observer)   │
           └──────────────┘             └───────────────┘         └───────────────┘
                    │                            │
                    ▼                            ▼
           ┌──────────────┐             ┌───────────────┐
           │ Updates 5-day│             │ Calculates    │
           │ forecast cards│            │ 5-day summary │
           └──────────────┘             └───────────────┘
```

### Benefits Demonstrated
1. **Loose coupling** - Subject doesn't know observer types
2. **Automatic updates** - All displays refresh simultaneously  
3. **Easy extensibility** - Add new displays without modifying Subject
4. **Push model** - Data pushed to observers (vs pull model)

---

## How Patterns Work Together

The three patterns collaborate in the [WeatherApp.java](file:///Users/abdulrhman/Desktop/it/patterns/weather-app/src/main/java/com/mycompany/weather/app/WeatherApp.java) main class:

### Initialization Sequence

```java
public WeatherApp() {
    // STEP 1: SINGLETON - Get configuration
    config = WeatherConfig.getInstance();
    
    // STEP 2: ADAPTER - Create weather provider
    adapter = new OpenWeatherAdapter();
    
    // STEP 3: OBSERVER - Set up Subject and Observers
    station = new WeatherStation();           // Subject
    forecastPanel = new ForecastPanel();      // Observer 1
    statsPanel = new StatisticsPanel();       // Observer 2
    
    station.registerObserver(forecastPanel);  // Register observers
    station.registerObserver(statsPanel);
}
```

### Data Flow Sequence

```java
private void fetchWeatherData() {
    String city = (String) cityComboBox.getSelectedItem();
    
    // ADAPTER converts API JSON → ForecastData objects
    List<ForecastData> forecasts = adapter.getForecast(city);
    
    // OBSERVER automatically notifies all panels
    station.setWeatherData(forecasts);
    // ↳ Triggers notifyObservers()
    //   ↳ ForecastPanel.update() called
    //   ↳ StatisticsPanel.update() called
}
```

> [!NOTE]
> The combo box includes 15 major Libyan cities (Tripoli, Benghazi, Misrata, etc.) and has an ActionListener that automatically calls `fetchWeatherData()` when the selection changes.

### Complete Pattern Interaction

```mermaid
sequenceDiagram
    participant User
    participant WeatherApp
    participant WeatherConfig
    participant OpenWeatherAdapter
    participant OpenWeatherMapAPI
    participant WeatherStation
    participant ForecastPanel
    participant StatisticsPanel
    
    User->>WeatherApp: Select city from dropdown
    
    Note over WeatherConfig: SINGLETON
    WeatherApp->>WeatherConfig: getInstance()
    WeatherConfig-->>WeatherApp: config (API key, city)
    
    Note over OpenWeatherAdapter,OpenWeatherMapAPI: ADAPTER
    WeatherApp->>OpenWeatherAdapter: getForecast(city)
    OpenWeatherAdapter->>OpenWeatherMapAPI: getForecastJson(city)
    OpenWeatherMapAPI-->>OpenWeatherAdapter: JSON string
    OpenWeatherAdapter-->>WeatherApp: List<ForecastData>
    
    Note over WeatherStation,StatisticsPanel: OBSERVER
    WeatherApp->>WeatherStation: setWeatherData(forecasts)
    WeatherStation->>ForecastPanel: update(forecasts)
    WeatherStation->>StatisticsPanel: update(forecasts)
    
    ForecastPanel-->>User: Display 5-day cards
    StatisticsPanel-->>User: Display statistics
```

---

## Pattern Summary Table

| Aspect | Singleton | Adapter | Observer |
|--------|-----------|---------|----------|
| **Category** | Creational | Structural | Behavioral |
| **Purpose** | One instance, global access | Interface translation | Automatic notification |
| **Key Class** | `WeatherConfig` | `OpenWeatherAdapter` | `WeatherStation` |
| **Interface** | N/A | `IWeatherProvider` | `ISubject`, `IObserver` |
| **Problem Solved** | Centralized config | API integration | UI synchronization |
| **Console Output** | `[SINGLETON]` | `[ADAPTER]`, `[ADAPTEE]` | `[SUBJECT]`, `[OBSERVER]` |

---

## Console Output Example

When the application runs, you can trace each pattern in action:

```
========================================
  WEATHER MONITORING SYSTEM STARTING
========================================

>>> INITIALIZING SINGLETON PATTERN <<<
[SINGLETON] WeatherConfig instance created with default settings.
=== Weather Configuration ===
API Key: 4f08a11328d25b635eea3ce79139e3bb
Default City: Tripoli
Units: metric
=============================

>>> INITIALIZING ADAPTER PATTERN <<<
[ADAPTEE] OpenWeatherMapAPI initialized with real API connection.
[ADAPTER] OpenWeatherAdapter created, wrapping OpenWeatherMapAPI (REAL).

>>> INITIALIZING OBSERVER PATTERN <<<
[SUBJECT] WeatherStation created. Ready to accept observers.
[OBSERVER] ForecastPanel created with 5 daily cards.
[OBSERVER] StatisticsPanel created.
[SUBJECT] Observer registered. Total observers: 1
[SUBJECT] Observer registered. Total observers: 2

========================================
  APPLICATION READY
========================================

--- WEATHER UPDATE #1 ---
[ADAPTER] Translating request for city: Tripoli
[ADAPTEE] OpenWeatherMapAPI.getForecastJson() - Fetching REAL data for: Tripoli
[ADAPTEE] Successfully received data from OpenWeatherMap API.
[ADAPTER] Successfully converted JSON to 5 daily forecasts.
[SUBJECT] Weather data updated with 5 forecast entries.
[SUBJECT] Notifying 2 observer(s) of data change...
[OBSERVER] ForecastPanel received 5 daily forecasts.
[OBSERVER] StatisticsPanel calculating 5-day summary.
[OBSERVER] 5-Day: Low=12°C, High=22°C, Avg=17.4°C
```

---

## Conclusion

The Weather Monitoring System effectively demonstrates how design patterns solve real software engineering problems:

1. **Singleton** ensures configuration consistency and easy access
2. **Adapter** cleanly separates external API complexity from application logic
3. **Observer** enables automatic UI updates with loose coupling

These patterns make the codebase:
- **Maintainable** - Clear separation of concerns
- **Extensible** - Easy to add new features (observers, APIs)
- **Testable** - Components can be tested independently
- **Understandable** - Well-documented pattern implementations

---

*Report generated for the Weather Monitoring System application.*

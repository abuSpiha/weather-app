package com.mycompany.weather.app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * ============================================================================
 * MAIN APPLICATION - WEATHER MONITORING SYSTEM
 * ============================================================================
 * 
 * This application demonstrates three Design Patterns:
 * 
 * 1. SINGLETON PATTERN (Creational)
 * - WeatherConfig: Single instance for configuration management
 * - See: WeatherConfig.getInstance()
 * 
 * 2. ADAPTER PATTERN (Structural)
 * - OpenWeatherMapAPI: Adaptee (real API client)
 * - IWeatherProvider: Target interface
 * - OpenWeatherAdapter: Adapter that translates between them
 * - See: adapter.getForecast(city)
 * 
 * 3. OBSERVER PATTERN (Behavioral)
 * - WeatherStation: Subject (holds weather data)
 * - ForecastPanel & StatisticsPanel: Observers (auto-update on change)
 * - See: station.registerObserver() and station.setWeatherData()
 * 
 * ============================================================================
 */
public class WeatherApp extends JFrame {

    // Design Pattern Components
    private WeatherConfig config; // SINGLETON
    private IWeatherProvider adapter; // ADAPTER
    private WeatherStation station; // OBSERVER (Subject)
    private ForecastPanel forecastPanel; // OBSERVER (Concrete Observer)
    private StatisticsPanel statsPanel; // OBSERVER (Concrete Observer)

    // GUI Components
    private JComboBox<String> cityComboBox;
    private JButton fetchButton;

    // Main cities in Libya
    private static final String[] LIBYAN_CITIES = {
            "Tripoli", "Benghazi", "Misrata", "Zawiya", "Zliten",
            "Bayda", "Ajdabiya", "Khoms", "Tobruk", "Sabha",
            "Sirte", "Derna", "Gharyan", "Sabratha", "Zintan"
    };
    private JLabel statusLabel;
    private int updateCount = 0;

    /**
     * Constructor - initializes all design patterns and builds the GUI
     */
    public WeatherApp() {
        System.out.println("\n========================================");
        System.out.println("  WEATHER MONITORING SYSTEM STARTING");
        System.out.println("========================================\n");

        // =====================================================================
        // STEP 1: Initialize SINGLETON (Creational Pattern)
        // =====================================================================
        System.out.println(">>> INITIALIZING SINGLETON PATTERN <<<");
        config = WeatherConfig.getInstance();
        config.displayConfig();
        System.out.println();

        // =====================================================================
        // STEP 2: Initialize ADAPTER (Structural Pattern)
        // =====================================================================
        System.out.println(">>> INITIALIZING ADAPTER PATTERN <<<");
        adapter = new OpenWeatherAdapter();
        System.out.println();

        // =====================================================================
        // STEP 3: Initialize OBSERVER (Behavioral Pattern)
        // =====================================================================
        System.out.println(">>> INITIALIZING OBSERVER PATTERN <<<");

        // Create the Subject
        station = new WeatherStation();

        // Create Observer panels (they will be registered below)
        forecastPanel = new ForecastPanel();
        statsPanel = new StatisticsPanel();

        // Register Observers with the Subject
        station.registerObserver(forecastPanel);
        station.registerObserver(statsPanel);
        System.out.println();

        // Build the GUI
        initializeUI();

        System.out.println("========================================");
        System.out.println("  APPLICATION READY");
        System.out.println("========================================\n");

        // Automatically fetch weather data on startup
        // This demonstrates the Adapter and Observer patterns working immediately
        SwingUtilities.invokeLater(() -> fetchWeatherData());
    }

    /**
     * Initialize the Swing GUI
     */
    private void initializeUI() {
        setTitle("🌤️ Weather Monitoring System - Design Patterns Demo");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with dark theme
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(new Color(30, 35, 45));

        // Header panel
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center panel with forecast cards
        mainPanel.add(forecastPanel, BorderLayout.CENTER);

        // Bottom panel with statistics and controls
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(statsPanel, BorderLayout.NORTH);
        bottomPanel.add(createControlPanel(), BorderLayout.SOUTH);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    /**
     * Creates the header panel with title and city input
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(new Color(25, 30, 40));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Title
        JLabel title = new JLabel("🌤️ Weather Monitoring System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // City input panel
        JPanel cityPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        cityPanel.setOpaque(false);

        JLabel cityLabel = new JLabel("City:");
        cityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cityLabel.setForeground(new Color(180, 190, 200));

        cityComboBox = new JComboBox<>(LIBYAN_CITIES);
        cityComboBox.setSelectedItem(config.getDefaultCity());
        cityComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cityComboBox.setBackground(new Color(50, 55, 65));
        cityComboBox.setForeground(Color.WHITE);
        cityComboBox.setPreferredSize(new Dimension(150, 30));
        cityComboBox.setBorder(BorderFactory.createLineBorder(new Color(70, 80, 90)));

        // Style the combo box popup
        cityComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(70, 100, 140) : new Color(50, 55, 65));
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        });

        // Auto-update weather when city selection changes
        cityComboBox.addActionListener(e -> fetchWeatherData());

        cityPanel.add(cityLabel);
        cityPanel.add(cityComboBox);

        header.add(cityPanel, BorderLayout.EAST);

        return header;
    }

    /**
     * Creates the control panel with buttons
     */
    private JPanel createControlPanel() {
        JPanel controls = new JPanel(new BorderLayout(20, 0));
        controls.setBackground(new Color(25, 30, 40));
        controls.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        // Status label
        statusLabel = new JLabel("Ready to fetch weather data");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(120, 140, 160));
        controls.add(statusLabel, BorderLayout.WEST);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        // Fetch button
        fetchButton = createStyledButton("🔄 Refresh Forecast", new Color(50, 120, 200));
        fetchButton.addActionListener(e -> fetchWeatherData());

        buttonsPanel.add(fetchButton);

        controls.add(buttonsPanel, BorderLayout.EAST);

        return controls;
    }

    /**
     * Creates a styled button
     */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    /**
     * =========================================================================
     * CORE WORKFLOW: Fetches data using ADAPTER and updates OBSERVER
     * =========================================================================
     * This method demonstrates how the patterns work together:
     * 1. ADAPTER converts external API data to our format
     * 2. SUBJECT (WeatherStation) receives the data
     * 3. OBSERVERS (panels) are automatically notified and updated
     */
    private void fetchWeatherData() {
        String city = (String) cityComboBox.getSelectedItem();
        if (city == null || city.isEmpty()) {
            city = config.getDefaultCity();
            cityComboBox.setSelectedItem(city);
        }

        updateCount++;
        statusLabel.setText("Fetching weather for " + city + "... (Update #" + updateCount + ")");

        System.out.println("\n--- WEATHER UPDATE #" + updateCount + " ---");

        // =====================================================================
        // ADAPTER PATTERN IN ACTION
        // The adapter translates OpenWeatherMapMock's JSON to ForecastData
        // =====================================================================
        List<ForecastData> forecasts = adapter.getForecast(city);

        // =====================================================================
        // OBSERVER PATTERN IN ACTION
        // Setting data on the Subject automatically notifies all Observers
        // =====================================================================
        station.setWeatherData(forecasts);

        statusLabel.setText("✅ Updated at " + java.time.LocalTime.now().withNano(0) + " (Update #" + updateCount + ")");
    }

    /**
     * Main entry point
     */
    public static void main(String[] args) {
        // Use system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to default look and feel
        }

        // Start application on Event Dispatch Thread (Swing best practice)
        SwingUtilities.invokeLater(() -> {
            WeatherApp app = new WeatherApp();
            app.setVisible(true);
        });
    }
}

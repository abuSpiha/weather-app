package com.mycompany.weather.app;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * ============================================================================
 * BEHAVIORAL PATTERN: OBSERVER - CONCRETE OBSERVER #2
 * ============================================================================
 * 
 * Displays 5-day forecast summary statistics.
 * Shows the range (low/high) and averages across all 5 days.
 * ============================================================================
 */
public class StatisticsPanel extends JPanel implements IObserver {

    // Forecast range stats
    private final JLabel lowTempLabel;
    private final JLabel highTempLabel;
    private final JLabel avgTempLabel;

    // Forecast averages
    private final JLabel avgHumidityLabel;
    private final JLabel avgWindLabel;
    private final JLabel avgPressureLabel;

    public StatisticsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(35, 42, 55));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        // Title
        JLabel title = new JLabel("📊 5-Day Summary", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(new Color(180, 190, 210));
        add(title, BorderLayout.WEST);

        // Stats panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        statsPanel.setOpaque(false);

        // Temperature range
        JPanel lowPanel = createStatBox("🔽 5-DAY LOW", "--°C");
        lowTempLabel = (JLabel) ((JPanel) lowPanel.getComponent(0)).getComponent(1);
        statsPanel.add(lowPanel);

        JPanel highPanel = createStatBox("🔼 5-DAY HIGH", "--°C");
        highTempLabel = (JLabel) ((JPanel) highPanel.getComponent(0)).getComponent(1);
        statsPanel.add(highPanel);

        JPanel avgPanel = createStatBox("📈 AVG TEMP", "--°C");
        avgTempLabel = (JLabel) ((JPanel) avgPanel.getComponent(0)).getComponent(1);
        statsPanel.add(avgPanel);

        // Forecast averages
        JPanel humidityPanel = createStatBox("💧 AVG HUMIDITY", "--%");
        avgHumidityLabel = (JLabel) ((JPanel) humidityPanel.getComponent(0)).getComponent(1);
        statsPanel.add(humidityPanel);

        JPanel windPanel = createStatBox("💨 AVG WIND", "-- m/s");
        avgWindLabel = (JLabel) ((JPanel) windPanel.getComponent(0)).getComponent(1);
        statsPanel.add(windPanel);

        JPanel pressurePanel = createStatBox("🔽 AVG PRESSURE", "-- hPa");
        avgPressureLabel = (JLabel) ((JPanel) pressurePanel.getComponent(0)).getComponent(1);
        statsPanel.add(pressurePanel);

        add(statsPanel, BorderLayout.CENTER);

        System.out.println("[OBSERVER] StatisticsPanel created.");
    }

    private JPanel createStatBox(String labelText, String valueText) {
        JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        container.setOpaque(false);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        JLabel label = new JLabel(labelText, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        label.setForeground(new Color(120, 140, 160));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel value = new JLabel(valueText, SwingConstants.CENTER);
        value.setFont(new Font("Segoe UI", Font.BOLD, 14));
        value.setForeground(Color.WHITE);
        value.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(label);
        box.add(value);

        container.add(box);
        return container;
    }

    /**
     * OBSERVER PATTERN: update() method
     * Calculates statistics across the entire 5-day forecast
     */
    @Override
    public void update(List<ForecastData> forecasts) {
        System.out.println("[OBSERVER] StatisticsPanel calculating 5-day summary.");

        if (forecasts.isEmpty())
            return;

        // Find the TRUE 5-day low (minimum of all daily minimums)
        double fiveDayLow = Double.MAX_VALUE;
        // Find the TRUE 5-day high (maximum of all daily maximums)
        double fiveDayHigh = Double.MIN_VALUE;

        double totalTemp = 0;
        double totalHumidity = 0;
        double totalWind = 0;
        double totalPressure = 0;

        for (ForecastData data : forecasts) {
            // Use the daily min/max which are already calculated from 8 entries
            if (data.getTempMin() < fiveDayLow)
                fiveDayLow = data.getTempMin();
            if (data.getTempMax() > fiveDayHigh)
                fiveDayHigh = data.getTempMax();

            totalTemp += data.getTemperature();
            totalHumidity += data.getHumidity();
            totalWind += data.getWindSpeed();
            totalPressure += data.getPressure();
        }

        int count = forecasts.size();
        double avgTemp = totalTemp / count;
        double avgHumidity = totalHumidity / count;
        double avgWind = totalWind / count;
        double avgPressure = totalPressure / count;

        // Final copies for lambda
        final double lowTemp = fiveDayLow;
        final double highTemp = fiveDayHigh;

        // Update UI
        SwingUtilities.invokeLater(() -> {
            lowTempLabel.setText(String.format("%.0f°C", lowTemp));
            highTempLabel.setText(String.format("%.0f°C", highTemp));
            avgTempLabel.setText(String.format("%.1f°C", avgTemp));
            avgHumidityLabel.setText(String.format("%.0f%%", avgHumidity));
            avgWindLabel.setText(String.format("%.1f m/s", avgWind));
            avgPressureLabel.setText(String.format("%.0f hPa", avgPressure));
        });

        System.out.println(String.format("[OBSERVER] 5-Day: Low=%.0f°C, High=%.0f°C, Avg=%.1f°C",
                fiveDayLow, fiveDayHigh, avgTemp));
    }
}

package com.mycompany.weather.app;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * ============================================================================
 * BEHAVIORAL PATTERN: OBSERVER - CONCRETE OBSERVER #1
 * ============================================================================
 * 
 * Displays 5-day weather forecast cards in a horizontal row.
 * Each card shows calculated daily min/max temperatures.
 * ============================================================================
 */
public class ForecastPanel extends JPanel implements IObserver {

    private final JPanel cardsPanel;

    // Card components
    private JPanel[] dayCards;
    private JLabel[] dateLabels;
    private JLabel[] iconLabels;
    private JLabel[] tempLabels;
    private JLabel[] minMaxLabels;
    private JLabel[] feelsLikeLabels;
    private JLabel[] humidityLabels;
    private JLabel[] windLabels;
    private JLabel[] precipLabels;
    private JLabel[] descLabels;

    public ForecastPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(45, 52, 70));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel title = new JLabel("📅 5-Day Forecast", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        // Cards panel - horizontal layout
        cardsPanel = new JPanel(new GridLayout(1, 5, 10, 0));
        cardsPanel.setOpaque(false);

        // Initialize arrays
        dayCards = new JPanel[5];
        dateLabels = new JLabel[5];
        iconLabels = new JLabel[5];
        tempLabels = new JLabel[5];
        minMaxLabels = new JLabel[5];
        feelsLikeLabels = new JLabel[5];
        humidityLabels = new JLabel[5];
        windLabels = new JLabel[5];
        precipLabels = new JLabel[5];
        descLabels = new JLabel[5];

        for (int i = 0; i < 5; i++) {
            dayCards[i] = createWeatherCard(i);
            cardsPanel.add(dayCards[i]);
        }

        add(cardsPanel, BorderLayout.CENTER);

        System.out.println("[OBSERVER] ForecastPanel created with 5 daily cards.");
    }

    private JPanel createWeatherCard(int index) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(55, 65, 85));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 85, 105), 1),
                BorderFactory.createEmptyBorder(12, 10, 12, 10)));

        // Date label
        dateLabels[index] = createLabel("Day " + (index + 1), Font.BOLD, 12, new Color(150, 180, 220));

        // Weather icon
        iconLabels[index] = createLabel("⏳", Font.PLAIN, 36, Color.WHITE);

        // Average temperature
        tempLabels[index] = createLabel("--°C", Font.BOLD, 22, Color.WHITE);

        // Min/Max temperatures - NEW!
        minMaxLabels[index] = createLabel("↓--° ↑--°", Font.BOLD, 13, new Color(100, 180, 255));

        // Feels like
        feelsLikeLabels[index] = createLabel("Feels: --°C", Font.PLAIN, 11, new Color(180, 180, 180));

        // Description
        descLabels[index] = createLabel("Loading...", Font.ITALIC, 11, new Color(200, 200, 200));

        // Humidity
        humidityLabels[index] = createLabel("💧 --%", Font.PLAIN, 11, new Color(100, 180, 230));

        // Wind
        windLabels[index] = createLabel("💨 -- m/s", Font.PLAIN, 11, new Color(150, 200, 180));

        // Precipitation
        precipLabels[index] = createLabel("☔ --%", Font.PLAIN, 11, new Color(100, 150, 220));

        // Add components
        card.add(dateLabels[index]);
        card.add(Box.createVerticalStrut(6));
        card.add(iconLabels[index]);
        card.add(Box.createVerticalStrut(4));
        card.add(tempLabels[index]);
        card.add(minMaxLabels[index]); // Min/Max right below avg temp
        card.add(Box.createVerticalStrut(4));
        card.add(feelsLikeLabels[index]);
        card.add(descLabels[index]);
        card.add(Box.createVerticalStrut(6));
        card.add(createSeparator());
        card.add(Box.createVerticalStrut(6));
        card.add(humidityLabels[index]);
        card.add(windLabels[index]);
        card.add(precipLabels[index]);

        return card;
    }

    private JLabel createLabel(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(80, 90, 110));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    /**
     * OBSERVER PATTERN: update() method
     */
    @Override
    public void update(List<ForecastData> forecasts) {
        System.out.println("[OBSERVER] ForecastPanel received " + forecasts.size() + " daily forecasts.");

        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < Math.min(5, forecasts.size()); i++) {
                ForecastData data = forecasts.get(i);

                // Show full date: "Thu, Dec 12"
                String dateTime = data.getDateTime();
                String displayDate = dateTime;

                // Extract "EEE, MMM d" part (e.g., "Thu, Dec 12")
                if (dateTime.contains(" ")) {
                    // Remove the time portion, keep just date
                    int spaceBeforeTime = dateTime.lastIndexOf(" ");
                    displayDate = dateTime.substring(0, spaceBeforeTime);
                }

                dateLabels[i].setText(displayDate);
                iconLabels[i].setText(data.getIcon());
                tempLabels[i].setText(String.format("%.0f°C", data.getTemperature()));

                // Display TRUE min/max temperatures
                minMaxLabels[i].setText(String.format("↓%.0f° ↑%.0f°",
                        data.getTempMin(), data.getTempMax()));

                feelsLikeLabels[i].setText(String.format("Feels: %.0f°C", data.getFeelsLike()));
                descLabels[i].setText(capitalizeFirst(data.getDescription()));
                humidityLabels[i].setText(String.format("💧 %d%%", data.getHumidity()));
                windLabels[i].setText(String.format("💨 %.1f m/s %s",
                        data.getWindSpeed(), data.getWindDirection()));
                precipLabels[i].setText(String.format("☔ %d%%", data.getPopPercent()));

                animateCard(dayCards[i]);
            }
        });
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty())
            return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private void animateCard(JPanel card) {
        Color originalBg = new Color(55, 65, 85);
        Color highlightBg = new Color(75, 95, 125);
        card.setBackground(highlightBg);
        Timer timer = new Timer(200, e -> card.setBackground(originalBg));
        timer.setRepeats(false);
        timer.start();
    }
}

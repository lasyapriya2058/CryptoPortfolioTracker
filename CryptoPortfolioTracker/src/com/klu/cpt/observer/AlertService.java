package com.klu.cpt.observer;

import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class AlertService implements PriceObserver {
    // Simple rule: alert if price above or below thresholds set per symbol.
    // We'll store thresholds in memory. Alerts will be appended to alerts.txt

    private final Map<String, Threshold> thresholds = new HashMap<>();
    private final Path alertFile = Paths.get("alerts.txt");

    public AlertService() {
        // ensure file exists
        try {
            if (!Files.exists(alertFile)) Files.createFile(alertFile);
        } catch (IOException e) {
            System.err.println("Cannot create alerts file: " + e.getMessage());
        }
    }

    public void setThreshold(String symbol, double lower, double upper) {
        thresholds.put(symbol.toUpperCase(), new Threshold(lower, upper));
    }

    @Override
    public void notifyPriceChange(String symbol, double price) {
        Threshold t = thresholds.get(symbol.toUpperCase());
        if (t == null) return;
        List<String> lines = new ArrayList<>();
        if (t.lower >= 0 && price <= t.lower) {
            lines.add(formatAlert(symbol, price, "BELOW_LOWER", t.lower));
        }
        if (t.upper >= 0 && price >= t.upper) {
            lines.add(formatAlert(symbol, price, "ABOVE_UPPER", t.upper));
        }
        if (!lines.isEmpty()) {
            try {
                Files.write(alertFile, lines, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            } catch (IOException e) {
                System.err.println("Failed to write alert: " + e.getMessage());
            }
        }
    }

    private String formatAlert(String symbol, double price, String type, double threshold) {
        return String.format("%s | %s | price=%.8f threshold=%.8f | %s",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                type,
                price,
                threshold,
                symbol);
    }

    private static class Threshold {
        double lower;
        double upper;
        Threshold(double lower, double upper) {
            this.lower = lower;
            this.upper = upper;
        }
    }
}

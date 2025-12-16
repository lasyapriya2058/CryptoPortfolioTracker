package com.klu.cpt.service;

import com.klu.cpt.io.CSVUtils;

import java.io.IOException;
import java.util.Map;

public class PriceService {
    private Map<String, Double> prices;

    public PriceService(String pricesCsvPath) {
        loadPrices(pricesCsvPath);
    }

    public void loadPrices(String path) {
        try {
            prices = CSVUtils.readPrices(path);
        } catch (IOException e) {
            System.err.println("Failed to load prices from " + path + ": " + e.getMessage());
            prices = Map.of();
        }
    }

    public Map<String, Double> getPrices() {
        return prices;
    }

    public double getPrice(String symbol) {
        return prices.getOrDefault(symbol.toUpperCase(), 0.0);
    }
}

package com.klu.cpt.io;

import com.klu.cpt.exception.InvalidTradeException;
import com.klu.cpt.model.Trade;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CSVUtils {

    public static List<Trade> readTrades(String filePath) throws IOException, InvalidTradeException {
        Path p = Paths.get(filePath);
        if (!Files.exists(p)) return new ArrayList<>();
        List<Trade> trades = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            boolean headerConsumed = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (!headerConsumed) {
                    headerConsumed = true;
                    if (line.toLowerCase().startsWith("symbol")) continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 4) continue; // minimal
                String symbol = parts[0].trim();
                String type = parts[1].trim().toUpperCase();
                double qty;
                double price;
                try {
                    qty = Double.parseDouble(parts[2].trim());
                    price = Double.parseDouble(parts[3].trim());
                } catch (NumberFormatException e) {
                    throw new InvalidTradeException("Invalid number in trades csv: " + line);
                }
                Trade.TradeType tt;
                if (type.equals("BUY")) tt = Trade.TradeType.BUY;
                else if (type.equals("SELL")) tt = Trade.TradeType.SELL;
                else throw new InvalidTradeException("Invalid trade type: " + type);

                LocalDateTime ts = LocalDateTime.now();
                if (parts.length >= 5) {
                    // optional timestamp
                    try {
                        ts = LocalDateTime.parse(parts[4].trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    } catch (Exception ignored) {}
                }
                trades.add(new Trade(symbol, qty, price, tt, ts));
            }
        }
        return trades;
    }

    public static Map<String, Double> readPrices(String filePath) throws IOException {
        Path p = Paths.get(filePath);
        Map<String, Double> prices = new HashMap<>();
        if (!Files.exists(p)) return prices;
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            boolean headerConsumed = false;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (!headerConsumed) {
                    headerConsumed = true;
                    if (line.toLowerCase().startsWith("symbol")) continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                try {
                    String symbol = parts[0].trim().toUpperCase();
                    double price = Double.parseDouble(parts[1].trim());
                    prices.put(symbol, price);
                } catch (NumberFormatException ignored) {}
            }
        }
        return prices;
    }

    public static void appendTrade(String filePath, Trade trade) throws IOException {
        Path p = Paths.get(filePath);
        if (!Files.exists(p)) {
            Files.createFile(p);
            // write header
            Files.write(p, Collections.singletonList("symbol,type,qty,price,timestamp"), StandardOpenOption.WRITE);
        }
        String line = String.format("%s,%s,%.8f,%.8f,%s",
                trade.getSymbol(),
                trade.getType().name(),
                trade.getQuantity(),
                trade.getPrice(),
                trade.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        Files.write(p, Collections.singletonList(line), StandardOpenOption.APPEND);
    }
}

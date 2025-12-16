package com.klu.cpt.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Trade {
    private String symbol;
    private double quantity;
    private double price;
    private TradeType type;
    private LocalDateTime timestamp;

    public enum TradeType { BUY, SELL }

    public Trade(String symbol, double quantity, double price, TradeType type, LocalDateTime timestamp) {
        this.symbol = symbol.toUpperCase();
        this.quantity = quantity;
        this.price = price;
        this.type = type;
        this.timestamp = timestamp;
    }

    public String getSymbol() { return symbol; }
    public double getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public TradeType getType() { return type; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("%s %s %.6f @ %.4f on %s", type, symbol, quantity, price,
                timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
}

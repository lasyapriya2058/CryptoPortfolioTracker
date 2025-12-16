package com.klu.cpt.service;

import com.klu.cpt.exception.SymbolNotFoundException;
import com.klu.cpt.model.Trade;
import com.klu.cpt.strategy.ValuationService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PortfolioManager {
    private final List<Trade> trades;
    private final Map<String, Double> currentPrices;
    private ValuationService valuationService;

    public PortfolioManager(List<Trade> trades, Map<String, Double> currentPrices, ValuationService valuationService) {
        this.trades = new ArrayList<>(trades);
        this.currentPrices = currentPrices;
        this.valuationService = valuationService;
    }

    public void setValuationService(ValuationService vs) {
        this.valuationService = vs;
    }

    public void addTrade(Trade t) {
        trades.add(t);
    }

    /**
     * Returns map symbol -> holding summary
     */
    public Map<String, Holding> computeHoldings() {
        Map<String, List<Trade>> bySymbol = trades.stream()
                .collect(Collectors.groupingBy(t -> t.getSymbol().toUpperCase()));

        Map<String, Holding> result = new HashMap<>();
        for (Map.Entry<String, List<Trade>> e : bySymbol.entrySet()) {
            String sym = e.getKey();
            double totalBuyQty = e.getValue().stream()
                    .filter(t -> t.getType() == Trade.TradeType.BUY)
                    .mapToDouble(Trade::getQuantity).sum();
            double totalSellQty = e.getValue().stream()
                    .filter(t -> t.getType() == Trade.TradeType.SELL)
                    .mapToDouble(Trade::getQuantity).sum();
            double netQty = totalBuyQty - totalSellQty;
            double invested = 0.0;
            double currentPrice = currentPrices.getOrDefault(sym, 0.0);
            try {
                invested = valuationService.investedAmount(sym, e.getValue(), currentPrice);
            } catch (SymbolNotFoundException ex) {
                invested = 0.0;
            }
            double currentValue = currentPrice * netQty;
            double pnl = currentValue - invested;
            result.put(sym, new Holding(sym, netQty, invested, currentPrice, currentValue, pnl));
        }
        return result;
    }

    public List<Holding> sortedHoldingsByProfitDesc() {
        return computeHoldings().values().stream()
                .sorted(Comparator.comparingDouble(Holding::getPnl).reversed())
                .collect(Collectors.toList());
    }

    public static class Holding {
        private final String symbol;
        private final double qty;
        private final double investedAmount;
        private final double currentPrice;
        private final double currentValue;
        private final double pnl;

        public Holding(String symbol, double qty, double investedAmount, double currentPrice, double currentValue, double pnl) {
            this.symbol = symbol;
            this.qty = qty;
            this.investedAmount = investedAmount;
            this.currentPrice = currentPrice;
            this.currentValue = currentValue;
            this.pnl = pnl;
        }

        public String getSymbol() { return symbol; }
        public double getQty() { return qty; }
        public double getInvestedAmount() { return investedAmount; }
        public double getCurrentPrice() { return currentPrice; }
        public double getCurrentValue() { return currentValue; }
        public double getPnl() { return pnl; }

        @Override
        public String toString() {
            return String.format("%s | qty=%.6f | price=%.8f | invested=%.8f | value=%.8f | pnl=%.8f",
                    symbol, qty, currentPrice, investedAmount, currentValue, pnl);
        }
    }
}

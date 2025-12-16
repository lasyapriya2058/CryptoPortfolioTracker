package com.klu.cpt;

import com.klu.cpt.exception.InvalidTradeException;
import com.klu.cpt.io.CSVUtils;
import com.klu.cpt.io.ReportWriter;
import com.klu.cpt.model.Trade;
import com.klu.cpt.observer.AlertService;
import com.klu.cpt.observer.PricePublisher;
import com.klu.cpt.service.PortfolioManager;
import com.klu.cpt.service.PriceService;
import com.klu.cpt.strategy.AverageCostValuation;
import com.klu.cpt.strategy.FIFOValuation;
import com.klu.cpt.strategy.ValuationService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

public class MainApp {

    private static final String TRADES_FILE = "trades.csv";
    private static final String PRICES_FILE = "prices.csv";

    public static void main(String[] args) throws InvalidTradeException {
        Scanner sc = new Scanner(System.in);
        try {
            List<Trade> trades = CSVUtils.readTrades(TRADES_FILE);
            PriceService priceService = new PriceService(PRICES_FILE);
            Map<String, Double> prices = priceService.getPrices();

            // default valuation strategy
            ValuationService valuation = new AverageCostValuation();
            PortfolioManager pm = new PortfolioManager(trades, prices, valuation);

            // Observer setup
            PricePublisher publisher = new PricePublisher();
            AlertService alertService = new AlertService();
            publisher.register(alertService);

            // Sample: set a threshold for demonstration (user can change)
            // For real app: we could allow user to input thresholds via menu
            alertService.setThreshold("BTC", 10000, 70000); // example

            boolean running = true;
            while (running) {
                showMenu();
                String opt = sc.nextLine().trim();
                switch (opt) {
                    case "1":
                        addTradeFlow(sc, pm);
                        break;
                    case "2":
                        showHoldings(pm);
                        break;
                    case "3":
                        exportPnl(pm, publisher);
                        break;
                    case "4":
                        System.out.println("Exiting. Goodbye!");
                        running = false;
                        break;
                    case "5":
                        // switch strategy
                        valuation = chooseStrategy(sc);
                        pm.setValuationService(valuation);
                        break;
                    case "6":
                        // reload prices and publish price updates (simulate)
                        priceService.loadPrices(PRICES_FILE);
                        pm = new PortfolioManager(pm.sortedHoldingsByProfitDesc().stream()
                                .map(h -> new Trade(h.getSymbol(), h.getQty(), h.getCurrentPrice(), Trade.TradeType.BUY, LocalDateTime.now()))
                                .toList(), priceService.getPrices(), pm == null ? valuation : pm.getClass() == null ? valuation : valuation); // quick rebuild; not ideal
                        // publish each price to observers
                        for (var e : priceService.getPrices().entrySet()) {
                            publisher.publish(e.getKey(), e.getValue());
                        }
                        System.out.println("Prices reloaded and published to observers.");
                        break;
                    default:
                        System.out.println("Invalid option. Try again.");
                }
            }

        } catch (IOException e) {
            System.err.println("IO error: " + e.getMessage());
        }
    }

    private static void showMenu() {
        System.out.println("\n===== CRYPTO PORTFOLIO TRACKER =====");
        System.out.println("1. Add Trade");
        System.out.println("2. Show Holdings");
        System.out.println("3. Export P&L Report");
        System.out.println("4. Exit");
        System.out.println("5. Change Valuation Strategy (FIFO / AVERAGE)");
        System.out.println("6. Reload Prices & Publish Price Updates (for alerts)");
        System.out.print("Choose option: ");
    }

    private static void addTradeFlow(Scanner sc, PortfolioManager pm) {
        try {
            System.out.print("Symbol: ");
            String symbol = sc.nextLine().trim().toUpperCase();
            System.out.print("Type (BUY/SELL): ");
            String type = sc.nextLine().trim().toUpperCase();
            System.out.print("Quantity: ");
            double qty = Double.parseDouble(sc.nextLine().trim());
            System.out.print("Price: ");
            double price = Double.parseDouble(sc.nextLine().trim());
            Trade.TradeType tt = type.equals("BUY") ? Trade.TradeType.BUY : Trade.TradeType.SELL;
            Trade t = new Trade(symbol, qty, price, tt, LocalDateTime.now());
            pm.addTrade(t);
            CSVUtils.appendTrade(TRADES_FILE, t);
            System.out.println("Trade added: " + t);
        } catch (NumberFormatException nfe) {
            System.err.println("Invalid number input.");
        } catch (IOException ioe) {
            System.err.println("Failed to write trade: " + ioe.getMessage());
        }
    }

    private static void showHoldings(PortfolioManager pm) {
        var map = pm.computeHoldings();
        if (map.isEmpty()) {
            System.out.println("No holdings found.");
            return;
        }
        System.out.println("Holdings:");
        map.values().forEach(h -> System.out.println(h));
    }

    private static void exportPnl(PortfolioManager pm, PricePublisher publisher) {
        try {
            List<PortfolioManager.Holding> sorted = pm.sortedHoldingsByProfitDesc();
            if (sorted.isEmpty()) {
                System.out.println("No holdings to export.");
                return;
            }
            ReportWriter writer = new ReportWriter();
            writer.writePnlReport(sorted);
            System.out.println("P&L report written to pnl_report.csv");

            // also publish prices so observers can generate alerts
            for (PortfolioManager.Holding h : sorted) {
                publisher.publish(h.getSymbol(), h.getCurrentPrice());
            }
            System.out.println("Published price updates for alerts.");
        } catch (Exception e) {
            System.err.println("Failed to export P&L: " + e.getMessage());
        }
    }

    private static ValuationService chooseStrategy(Scanner sc) {
        System.out.println("Choose strategy: 1. Average Cost  2. FIFO");
        String s = sc.nextLine().trim();
        if ("2".equals(s)) {
            System.out.println("Switched to FIFOValuation");
            return new FIFOValuation();
        } else {
            System.out.println("Switched to AverageCostValuation");
            return new AverageCostValuation();
        }
    }
}

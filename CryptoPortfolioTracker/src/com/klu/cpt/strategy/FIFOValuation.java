package com.klu.cpt.strategy;

import com.klu.cpt.exception.SymbolNotFoundException;
import com.klu.cpt.model.Trade;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class FIFOValuation implements ValuationService {

    @Override
    public double investedAmount(String symbol, List<Trade> trades, double currentPrice) throws SymbolNotFoundException {
        // We apply BUY lots in chronological order, then subtract SELLs.
        Deque<double[]> buyQueue = new ArrayDeque<>(); // each element: [qty, price]
        double totalSellQty = 0.0;

        for (Trade t : trades) {
            if (!t.getSymbol().equalsIgnoreCase(symbol)) continue;
            if (t.getType() == Trade.TradeType.BUY) {
                buyQueue.addLast(new double[]{t.getQuantity(), t.getPrice()});
            } else {
                double sellQty = t.getQuantity();
                totalSellQty += sellQty;
                // remove from queue
                while (sellQty > 0 && !buyQueue.isEmpty()) {
                    double[] lot = buyQueue.peekFirst();
                    if (lot[0] <= sellQty + 1e-12) {
                        sellQty -= lot[0];
                        buyQueue.removeFirst();
                    } else {
                        lot[0] -= sellQty;
                        sellQty = 0;
                    }
                }
                // if sells exceed buys, we'll just allow negative holdings lead to zero invested
            }
        }

        // compute net holdings and invested amount from remaining buyQueue
        double invested = 0.0;
        double netQty = 0.0;
        for (double[] lot : buyQueue) {
            netQty += lot[0];
            invested += lot[0] * lot[1];
        }

        if (netQty <= 0) return 0.0;
        return invested;
    }
}

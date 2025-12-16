package com.klu.cpt.strategy;

import com.klu.cpt.exception.SymbolNotFoundException;
import com.klu.cpt.model.Trade;

import java.util.List;

public class AverageCostValuation implements ValuationService {

    @Override
    public double investedAmount(String symbol, List<Trade> trades, double currentPrice) throws SymbolNotFoundException {
        double totalBuyQty = 0.0;
        double totalBuyValue = 0.0;
        double totalSellQty = 0.0;

        for (Trade t : trades) {
            if (!t.getSymbol().equalsIgnoreCase(symbol)) continue;
            if (t.getType() == Trade.TradeType.BUY) {
                totalBuyQty += t.getQuantity();
                totalBuyValue += t.getQuantity() * t.getPrice();
            } else {
                totalSellQty += t.getQuantity();
            }
        }

        double netQty = totalBuyQty - totalSellQty;
        if (netQty <= 0) {
            // no holdings -> invested amount 0
            return 0.0;
        }

        if (totalBuyQty <= 0.0) {
            throw new SymbolNotFoundException("No BUY trades for symbol " + symbol);
        }

        double avgCost = totalBuyValue / totalBuyQty;
        return avgCost * netQty; // invested amount for current holdings at average buy cost
    }
}

package com.klu.cpt.strategy;

import com.klu.cpt.exception.SymbolNotFoundException;
import com.klu.cpt.model.Trade;

import java.util.List;

public interface ValuationService {
    /**
     * Evaluate invested amount (cost basis) for the net holdings and return PnL or return invested amount.
     * Contract for evaluate: return investedAmount (total cost for current netQty) or throw if insufficient data.
     *
     * We'll return invested amount (double). PortfolioManager will compute P&L using current price and invested amount.
     */
    double investedAmount(String symbol, List<Trade> trades, double currentPrice) throws SymbolNotFoundException;
}

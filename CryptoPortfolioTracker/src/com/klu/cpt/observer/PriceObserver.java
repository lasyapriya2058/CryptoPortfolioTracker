package com.klu.cpt.observer;

public interface PriceObserver {
    void notifyPriceChange(String symbol, double price);
}

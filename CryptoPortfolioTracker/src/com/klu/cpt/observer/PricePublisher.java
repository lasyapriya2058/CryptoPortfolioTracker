package com.klu.cpt.observer;

import java.util.ArrayList;
import java.util.List;

public class PricePublisher {
    private final List<PriceObserver> observers = new ArrayList<>();

    public void register(PriceObserver obs) {
        if (!observers.contains(obs)) observers.add(obs);
    }

    public void unregister(PriceObserver obs) {
        observers.remove(obs);
    }

    public void publish(String symbol, double price) {
        for (PriceObserver o : observers) {
            o.notifyPriceChange(symbol, price);
        }
    }
}

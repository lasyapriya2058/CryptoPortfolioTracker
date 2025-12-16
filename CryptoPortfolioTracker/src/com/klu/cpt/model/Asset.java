package com.klu.cpt.model;

public abstract class Asset {
    protected String symbol;
    protected String name;

    public Asset(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return symbol + " (" + name + ")";
    }
}

package com.klu.cpt.model;

public class Crypto extends Asset {
    private String blockchain; // optional extra field

    public Crypto(String symbol, String name, String blockchain) {
        super(symbol, name);
        this.blockchain = blockchain;
    }

    public String getBlockchain() { return blockchain; }

    @Override
    public String toString() {
        return super.toString() + " on " + blockchain;
    }
}

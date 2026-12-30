package com.betoch.model;

public enum PriceCategory {
    BELOW_MARKET("Below Market"), FAIR_PRICE("Fair Price"),
    ABOVE_AVERAGE("Above Average"), NOT_ENOUGH_DATA("Not enough data");

    private final String label;
    PriceCategory(String label) { this.label = label; }
    @Override public String toString() { return label; }
}

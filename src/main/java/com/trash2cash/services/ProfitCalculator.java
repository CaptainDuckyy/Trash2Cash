package com.trash2cash.services;

import com.trash2cash.model.ProfitResult;

/**
 * The profit calculator for things you make from waste (upcycled products).
 * If the user does not give a selling price, we suggest one: cost plus 50 percent.
 */
public class ProfitCalculator {

    private static final double MARKUP = 0.5;   // 0.5 = 50 percent, change it if you want

    public ProfitResult calculate(double costEach, int made, double priceEach) {
        if (costEach < 0 || priceEach < 0) {
            throw new IllegalArgumentException("Cost and price cannot be negative");
        }
        if (made < 1) {
            throw new IllegalArgumentException("You must make at least 1");
        }
        double suggested = costEach * (1 + MARKUP);
        boolean useSuggested = priceEach <= 0;
        double priceUsed = useSuggested ? suggested : priceEach;
        return new ProfitResult(costEach, made, suggested, priceUsed, useSuggested);
    }
}

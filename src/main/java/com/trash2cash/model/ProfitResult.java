package com.trash2cash.model;

/** The answer of the profit calculator. */
public class ProfitResult {

    private final double costEach;
    private final int made;
    private final double suggestedPrice;
    private final double priceUsed;
    private final boolean usedSuggestedPrice;
    private final double totalCost;
    private final double totalSales;
    private final double profit;

    public ProfitResult(double costEach, int made, double suggestedPrice, double priceUsed,
                        boolean usedSuggestedPrice) {
        this.costEach = costEach;
        this.made = made;
        this.suggestedPrice = suggestedPrice;
        this.priceUsed = priceUsed;
        this.usedSuggestedPrice = usedSuggestedPrice;
        this.totalCost = costEach * made;
        this.totalSales = priceUsed * made;
        this.profit = totalSales - totalCost;
    }

    public double getCostEach() { return costEach; }
    public int getMade() { return made; }
    public double getSuggestedPrice() { return suggestedPrice; }
    public double getPriceUsed() { return priceUsed; }
    public boolean isUsedSuggestedPrice() { return usedSuggestedPrice; }
    public double getTotalCost() { return totalCost; }
    public double getTotalSales() { return totalSales; }
    public double getProfit() { return profit; }
}

package com.trash2cash.model;

/** How good the item's condition is. Each condition keeps part of the item's value. */
public enum ItemCondition {
    GOOD(1.0),
    FAIR(0.6),
    DAMAGED(0.3),
    BROKEN(0.0);

    private final double valueFactor;

    ItemCondition(double valueFactor) {
        this.valueFactor = valueFactor;
    }

    public double getValueFactor() {
        return valueFactor;
    }

    /** True if someone could still use the item as it is. */
    public boolean isUsable() {
        return this == GOOD || this == FAIR;
    }

    /** Nicer text for the web pages, for example "Good". */
    public String getLabel() {
        String lower = name().toLowerCase();
        return lower.substring(0, 1).toUpperCase() + lower.substring(1);
    }
}

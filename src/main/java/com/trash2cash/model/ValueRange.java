package com.trash2cash.model;

/** A smallest and a biggest estimated value. It cannot be changed after it is created. */
public class ValueRange {

    private final double min;
    private final double max;

    public ValueRange(double min, double max) {
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Value range must be 0 <= min <= max");
        }
        this.min = min;
        this.max = max;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    /** Gives back a NEW range multiplied by the number. */
    public ValueRange times(double number) {
        return new ValueRange(min * number, max * number);
    }

    public boolean isZero() {
        return max <= 0;
    }

    @Override
    public String toString() {
        return String.format("%.2f to %.2f", min, max);
    }
}

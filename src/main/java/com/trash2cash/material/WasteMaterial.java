package com.trash2cash.material;

import com.trash2cash.model.ItemCondition;
import com.trash2cash.model.ValueRange;

/**
 * ABSTRACT class: it says what every material must be able to tell us,
 * but each material (plastic, paper...) fills in its own answers.
 *
 * IMPORTANT: the guidance text must come from reliable sources
 * (your local waste office, EPA...), not from the AI. Replace the .
 */
public abstract class WasteMaterial {

    private final String name;

    protected WasteMaterial(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // --- every material MUST answer these ---
    public abstract boolean isGenerallyRecyclable();
    public abstract String getRecyclingInstructions();
    public abstract String getDisposalGuidance();
    protected abstract ValueRange getValuePerKg();
    protected abstract ValueRange getValuePerItem();

    // --- materials CAN change these answers (the default answers are below) ---
    public boolean canUpcycle() { return false; }
    public boolean isRepairable() { return false; }
    public boolean isDonatable() { return true; }
    public String getUpcycleIdeas() { return ""; }
    public String getUpcycleIdeas(String itemDescription) { return getUpcycleIdeas(); }
    public String getUpcycleSearchWords() { return ""; }

    public String getSource() {
        return "TODO: replace with your local waste authority's guidelines";
    }

    /**
     * Estimated value. If the user gave a weight we use the price per kg,
     * if not we use the price per piece times the quantity.
     * Then we keep only part of it when the item is not in good condition.
     */
    public ValueRange estimateValue(ItemCondition condition, double weightKg, int quantity) {
        ValueRange base;
        if (weightKg > 0) {
            base = getValuePerKg().times(weightKg);
        } else {
            base = getValuePerItem().times(quantity);
        }
        return base.times(condition.getValueFactor());
    }
}

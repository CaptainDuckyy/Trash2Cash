package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.ValueRange;
import com.trash2cash.model.WasteItem;

public class SellRule implements ActionRule {

    private ValueRange valueOf(WasteItem item, WasteMaterial material) {
        return material.estimateValue(item.getCondition(), item.getWeightKg(), item.getQuantity());
    }

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return item.getCondition().isUsable() && !valueOf(item, material).isZero();
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Sell",
                "The item is in " + item.getCondition().getLabel().toLowerCase()
                        + " condition and may still have value.",
                "Estimated value: " + valueOf(item, material) + ". This is only an estimate.");
    }
}

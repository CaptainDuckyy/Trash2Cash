package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

public class ReuseRule implements ActionRule {

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return item.getCondition().isUsable();
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Reuse",
                "The item is in " + item.getCondition().getLabel().toLowerCase() + " condition.",
                "Before you throw it away, ask if you, your family or your friends can still use it.");
    }
}

package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

public class DisposeRule implements ActionRule {

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return !item.getCondition().isUsable() || !material.isGenerallyRecyclable();
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Dispose properly",
                "Use this when the item cannot be reused, sold or recycled where you live.",
                material.getDisposalGuidance());
    }
}

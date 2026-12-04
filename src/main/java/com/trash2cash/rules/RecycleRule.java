package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

public class RecycleRule implements ActionRule {

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return material.isGenerallyRecyclable();
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Recycle",
                material.getName() + " is generally recyclable.",
                material.getRecyclingInstructions());
    }
}

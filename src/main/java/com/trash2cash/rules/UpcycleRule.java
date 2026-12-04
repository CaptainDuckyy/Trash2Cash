package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.ItemCondition;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

public class UpcycleRule implements ActionRule {

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return material.canUpcycle() && item.getCondition() != ItemCondition.BROKEN;
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Upcycle",
                material.getName() + " can be turned into something new and useful.",
                "Ideas: " + material.getUpcycleIdeas(item.getDescription()));
    }
}

package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.ItemCondition;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

public class DonateRule implements ActionRule {

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return item.getCondition() == ItemCondition.GOOD && material.isDonatable();
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Donate",
                "The item is in good condition, so someone else can use it.",
                "Clean it first, then give it to a charity, a school or a community group.");
    }
}

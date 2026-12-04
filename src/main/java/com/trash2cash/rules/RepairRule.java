package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.ItemCondition;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

public class RepairRule implements ActionRule {

    @Override
    public boolean isApplicable(WasteItem item, WasteMaterial material) {
        return item.getCondition() == ItemCondition.DAMAGED && material.isRepairable();
    }

    @Override
    public Recommendation recommend(WasteItem item, WasteMaterial material) {
        return new Recommendation(
                "Repair",
                "The item is damaged, but " + material.getName().toLowerCase() + " items can often be fixed.",
                "Ask a repair shop for a price. If the repair costs more than the item is worth, recycle it instead.");
    }
}

package com.trash2cash.rules;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

/**
 * POLYMORPHISM: every action (sell, donate, repair...) is a rule.
 * AnalysisService asks each rule the same two questions and does not care which rule it is.
 */
public interface ActionRule {

    boolean isApplicable(WasteItem item, WasteMaterial material);

    Recommendation recommend(WasteItem item, WasteMaterial material);
}

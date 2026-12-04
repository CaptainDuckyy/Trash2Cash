package com.trash2cash.services;

import java.io.IOException;
import java.util.List;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.WasteItem;

/** Optionally personalizes rule-approved recommendations for an item. */
public interface RecommendationEnhancer {

    List<Recommendation> enhance(WasteItem item, WasteMaterial material, List<Recommendation> recommendations)
            throws IOException, InterruptedException, ClassificationException;
}

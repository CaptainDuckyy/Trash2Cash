package com.trash2cash.services;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

import com.trash2cash.material.MaterialFactory;
import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.ValueRange;
import com.trash2cash.model.WasteItem;
import com.trash2cash.rules.ActionRule;

/**
 * The steps for one item: find the material, ask every rule, estimate the value, find pictures.
 * Each item is checked on its own (no grouping, no totals).
 */
public class AnalysisService {

    private final ItemClassifier classifier;
    private final List<ActionRule> rules;
    private final ImageSearchService imageSearch;
    private final RecommendationEnhancer recommendationEnhancer;

    public AnalysisService(ItemClassifier classifier, List<ActionRule> rules, ImageSearchService imageSearch) {
        this(classifier, rules, imageSearch, null);
    }

    public AnalysisService(ItemClassifier classifier, List<ActionRule> rules, ImageSearchService imageSearch,
                           RecommendationEnhancer recommendationEnhancer) {
        this.classifier = classifier;
        this.rules = new ArrayList<>(rules);
        this.imageSearch = imageSearch;
        this.recommendationEnhancer = recommendationEnhancer;
    }

    public ItemAnalysis analyze(WasteItem item) {
        // 1. what is it?
        String category;
        try {
            category = classifier.classify(item);
        } catch (ClassificationException e) {
            return ItemAnalysis.failed(item, e.getMessage());
        }
        item.setIdentifiedCategory(category);
        WasteMaterial material = MaterialFactory.create(category);

        // 2. ask every rule
        List<Recommendation> recommendations = new ArrayList<>();
        for (ActionRule rule : rules) {
            if (rule.isApplicable(item, material)) {
                recommendations.add(rule.recommend(item, material));
            }
        }
        if (recommendationEnhancer != null && !recommendations.isEmpty()) {
            try {
                recommendations = recommendationEnhancer.enhance(item, material, recommendations);
            } catch (IOException | InterruptedException | ClassificationException e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                e.printStackTrace(System.err);
                System.out.println("Gemini recommendations did not work (" + e.getMessage()
                        + "). Using rule-based advice.");
            }
        }

        // 3. value
        ValueRange value = material.estimateValue(item.getCondition(), item.getWeightKg(), item.getQuantity());
        String basis;
        if (item.getWeightKg() > 0) {
            basis = "based on " + item.getWeightKg() + " kg";
        } else {
            basis = "based on " + item.getQuantity() + " piece(s)";
        }

        // 4. note when the user's choice and the material do not match
        String note = null;
        if (item.isMarkedRecyclable() != material.isGenerallyRecyclable()) {
            note = "You marked this item as " + (item.isMarkedRecyclable() ? "recyclable" : "non-recyclable")
                    + ", but " + material.getName().toLowerCase() + " is generally "
                    + (material.isGenerallyRecyclable() ? "recyclable" : "not recyclable")
                    + (material.isGenerallyRecyclable() ? " (it may need a special drop-off)" : "")
                    + ". Please double-check.";
        }

        // 5. example pictures for upcycling
        List<String> images = new ArrayList<>();
        if (material.canUpcycle()) {
            try {
                images = imageSearch.findImages(material.getUpcycleSearchWords());
            } catch (RuntimeException e) {
                images = new ArrayList<>();   // pictures are nice to have, not needed
            }
        }

        return ItemAnalysis.success(item, material, recommendations, note, value, basis, images);
    }
}

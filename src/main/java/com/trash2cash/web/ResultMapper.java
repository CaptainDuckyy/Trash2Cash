package com.trash2cash.web;

import java.util.ArrayList;
import java.util.List;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.AnalysisResult;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.RecommendationInfo;
import com.trash2cash.model.ValueRange;
import com.trash2cash.model.WasteItem;
import com.trash2cash.services.ItemAnalysis;

/**
 * Turns the answer of our analysis (ItemAnalysis) into the AnalysisResult class
 * that the website (app.js) reads.
 */
public class ResultMapper {

    // The first action in this list that applies becomes the "primary action".
    private static final String[] ACTION_ORDER =
            {"Repair", "Sell", "Donate", "Reuse", "Upcycle", "Recycle", "Dispose properly"};

    private ResultMapper() { }

    public static AnalysisResult toDto(ItemAnalysis analysis, int rowNumber) {
        WasteItem item = analysis.getItem();

        AnalysisResult dto = new AnalysisResult();
        dto.setRowNumber(rowNumber);
        dto.setItemName(item.getDescription());
        dto.setCondition(item.getCondition().name());
        dto.setUserMarkedRecyclable(item.isMarkedRecyclable());
        dto.setWeightKg(item.getWeightKg());
        dto.setQuantity(item.getQuantity());

        // we could not tell what it is
        if (!analysis.isIdentified()) {
            dto.setAnalysisFailed(true);
            dto.setErrorMessage(analysis.getFailureMessage());
            return dto;
        }

        WasteMaterial material = analysis.getMaterial();
        dto.setMaterialCategory(material.getName());
        dto.setCanUpcycle(material.canUpcycle());
        dto.setDataSourceNote(material.getSource());
        dto.setRecyclingSteps(material.getRecyclingInstructions());
        dto.setDisposalGuidance(material.getDisposalGuidance());
        if (material.canUpcycle()) {
            dto.setDiyUpcycleIdea(material.getUpcycleIdeas(item.getDescription()));
        }

        // warning when the user's recyclable choice does not match the material
        if (analysis.getNote() != null) {
            dto.setShowRecyclableWarning(true);
            dto.setWarningMessage(analysis.getNote());
        }

        // all the recommendations, and the most important one
        List<RecommendationInfo> infos = new ArrayList<>();
        for (Recommendation rec : analysis.getRecommendations()) {
            infos.add(new RecommendationInfo(rec.getAction(), rec.getReason(), rec.getDetails()));
        }
        dto.setRecommendations(infos);
        dto.setPrimaryAction(pickPrimaryAction(infos));

        // estimated value (only when it is above zero)
        ValueRange value = analysis.getValue();
        if (value != null && !value.isZero()) {
            dto.setEstimatedMinValue(round(value.getMin()));
            dto.setEstimatedMaxValue(round(value.getMax()));
        }
        dto.setValueBasis(analysis.getValueBasis());

        dto.setUpcycleGalleryUrls(analysis.getImageLinks());
        return dto;
    }

    private static String pickPrimaryAction(List<RecommendationInfo> infos) {
        for (String wanted : ACTION_ORDER) {
            for (RecommendationInfo info : infos) {
                if (info.getAction().equals(wanted)) {
                    return wanted;
                }
            }
        }
        return null;
    }

    private static double round(double number) {
        return Math.round(number * 100.0) / 100.0;
    }
}

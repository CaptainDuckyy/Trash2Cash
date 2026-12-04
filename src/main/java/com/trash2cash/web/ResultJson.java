package com.trash2cash.web;

import java.util.List;

import com.trash2cash.model.AnalysisResult;
import com.trash2cash.model.RecommendationInfo;

/**
 * Writes JSON text by hand, so we need no JSON library.
 * The field names here must be the same ones app.js reads.
 */
public class ResultJson {

    private ResultJson() { }

    /** A list of results, for example [ {...}, {...} ] */
    public static String toJson(List<AnalysisResult> results) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < results.size(); i++) {
            if (i > 0) json.append(",");
            writeResult(json, results.get(i));
        }
        return json.append("]").toString();
    }

    /** An error answer: {"error":"..."} */
    public static String errorJson(String message) {
        return "{\"error\":" + quote(message) + "}";
    }

    private static void writeResult(StringBuilder json, AnalysisResult r) {
        json.append("{");
        json.append("\"rowNumber\":").append(r.getRowNumber());
        json.append(",\"analysisFailed\":").append(r.isAnalysisFailed());
        json.append(",\"errorMessage\":").append(quote(r.getErrorMessage()));
        json.append(",\"itemName\":").append(quote(r.getItemName()));
        json.append(",\"materialCategory\":").append(quote(r.getMaterialCategory()));
        json.append(",\"condition\":").append(quote(r.getCondition()));
        json.append(",\"userMarkedRecyclable\":").append(r.isUserMarkedRecyclable());
        json.append(",\"weightKg\":").append(number(r.getWeightKg()));
        json.append(",\"quantity\":").append(r.getQuantity());
        json.append(",\"showRecyclableWarning\":").append(r.isShowRecyclableWarning());
        json.append(",\"warningMessage\":").append(quote(r.getWarningMessage()));
        json.append(",\"primaryAction\":").append(quote(r.getPrimaryAction()));
        json.append(",\"recyclingSteps\":").append(quote(r.getRecyclingSteps()));
        json.append(",\"diyUpcycleIdea\":").append(quote(r.getDiyUpcycleIdea()));
        json.append(",\"disposalGuidance\":").append(quote(r.getDisposalGuidance()));
        json.append(",\"dataSourceNote\":").append(quote(r.getDataSourceNote()));
        json.append(",\"estimatedMinValue\":").append(number(r.getEstimatedMinValue()));
        json.append(",\"estimatedMaxValue\":").append(number(r.getEstimatedMaxValue()));
        json.append(",\"suggestedMaterialCost\":").append(number(r.getSuggestedMaterialCost()));
        json.append(",\"suggestedSellingPrice\":").append(number(r.getSuggestedSellingPrice()));
        json.append(",\"canUpcycle\":").append(r.isCanUpcycle());
        json.append(",\"valueBasis\":").append(quote(r.getValueBasis()));

        json.append(",\"upcycleGalleryUrls\":[");
        List<String> urls = r.getUpcycleGalleryUrls();
        for (int i = 0; i < urls.size(); i++) {
            if (i > 0) json.append(",");
            json.append(quote(urls.get(i)));
        }
        json.append("]");

        json.append(",\"recommendations\":[");
        List<RecommendationInfo> recs = r.getRecommendations();
        for (int i = 0; i < recs.size(); i++) {
            if (i > 0) json.append(",");
            json.append("{\"action\":").append(quote(recs.get(i).getAction()))
                .append(",\"reason\":").append(quote(recs.get(i).getReason()))
                .append(",\"details\":").append(quote(recs.get(i).getDetails())).append("}");
        }
        json.append("]");
        json.append("}");
    }

    /** Numbers always use a dot, and never NaN or Infinity. */
    private static String number(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0";
        }
        return String.valueOf(value);
    }

    /** Puts quotes around text and escapes the special letters. null becomes null. */
    public static String quote(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':  out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\r': out.append("\\r"); break;
                case '\t': out.append("\\t"); break;
                default:
                    // control letters and a few risky ones are written with a backslash, the letter u and 4 digits
                    if (c < 0x20 || c == '<' || c == '>' || c == '&' || c == '\u2028' || c == '\u2029') {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        return out.append("\"").toString();
    }
}

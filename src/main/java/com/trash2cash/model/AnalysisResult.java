package com.trash2cash.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The answer for ONE item. The website (app.js) reads these fields, so the names must stay the same.
 */
public class AnalysisResult {
    private int rowNumber;
    private boolean analysisFailed;
    private String errorMessage;

    private String itemName;
    private String materialCategory;
    private String condition;
    private String photoDataUri;

    // what the user typed (app.js shows these, so the server should send them back)
    private boolean userMarkedRecyclable;
    private double weightKg;
    private int quantity = 1;

    private boolean showRecyclableWarning;
    private String warningMessage;

    private String primaryAction;
    private String recyclingSteps;
    private String diyUpcycleIdea;
    private String disposalGuidance;
    private String dataSourceNote;

    private double estimatedMinValue;
    private double estimatedMaxValue;
    private double suggestedMaterialCost;
    private double suggestedSellingPrice;

    private List<String> upcycleGalleryUrls = new ArrayList<>();   // never null, so the website never crashes

    // extra fields for the website
    private List<RecommendationInfo> recommendations = new ArrayList<>();   // every suggested action
    private boolean canUpcycle;                                             // false = hide the calculator and pictures
    private String valueBasis = "";                                         // for example "based on 1.5 kg"

    public AnalysisResult() {}

    public String getFormattedValueRange(String currencySymbol) {
        String symbol = currencySymbol != null ? currencySymbol : "";
        if (estimatedMaxValue <= 0) {
            return symbol + "0.00";
        }
        // Locale.US = always a dot for decimals (a computer set to German would print 1,50)
        // \u2013 is the long dash. Writing it like this works even if the file encoding is wrong.
        return String.format(Locale.US, "%s%.2f \u2013 %s%.2f", symbol, estimatedMinValue, symbol, estimatedMaxValue);
    }

    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }

    public boolean isAnalysisFailed() { return analysisFailed; }
    public void setAnalysisFailed(boolean analysisFailed) { this.analysisFailed = analysisFailed; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getMaterialCategory() { return materialCategory; }
    public void setMaterialCategory(String materialCategory) { this.materialCategory = materialCategory; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getPhotoDataUri() { return photoDataUri; }
    public void setPhotoDataUri(String photoDataUri) { this.photoDataUri = photoDataUri; }

    public boolean isUserMarkedRecyclable() { return userMarkedRecyclable; }
    public void setUserMarkedRecyclable(boolean userMarkedRecyclable) { this.userMarkedRecyclable = userMarkedRecyclable; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = Math.max(0.0, weightKg); }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    public boolean isShowRecyclableWarning() { return showRecyclableWarning; }
    public void setShowRecyclableWarning(boolean showRecyclableWarning) { this.showRecyclableWarning = showRecyclableWarning; }

    public String getWarningMessage() { return warningMessage; }
    public void setWarningMessage(String warningMessage) { this.warningMessage = warningMessage; }

    public String getPrimaryAction() { return primaryAction; }
    public void setPrimaryAction(String primaryAction) { this.primaryAction = primaryAction; }

    public String getRecyclingSteps() { return recyclingSteps; }
    public void setRecyclingSteps(String recyclingSteps) { this.recyclingSteps = recyclingSteps; }

    public String getDiyUpcycleIdea() { return diyUpcycleIdea; }
    public void setDiyUpcycleIdea(String diyUpcycleIdea) { this.diyUpcycleIdea = diyUpcycleIdea; }

    public String getDisposalGuidance() { return disposalGuidance; }
    public void setDisposalGuidance(String disposalGuidance) { this.disposalGuidance = disposalGuidance; }

    public String getDataSourceNote() { return dataSourceNote; }
    public void setDataSourceNote(String dataSourceNote) { this.dataSourceNote = dataSourceNote; }

    public double getEstimatedMinValue() { return estimatedMinValue; }
    public void setEstimatedMinValue(double estimatedMinValue) { this.estimatedMinValue = estimatedMinValue; }

    public double getEstimatedMaxValue() { return estimatedMaxValue; }
    public void setEstimatedMaxValue(double estimatedMaxValue) { this.estimatedMaxValue = estimatedMaxValue; }

    public double getSuggestedMaterialCost() { return suggestedMaterialCost; }
    public void setSuggestedMaterialCost(double suggestedMaterialCost) { this.suggestedMaterialCost = suggestedMaterialCost; }

    public double getSuggestedSellingPrice() { return suggestedSellingPrice; }
    public void setSuggestedSellingPrice(double suggestedSellingPrice) { this.suggestedSellingPrice = suggestedSellingPrice; }

    public List<String> getUpcycleGalleryUrls() { return upcycleGalleryUrls; }

    public void setUpcycleGalleryUrls(List<String> upcycleGalleryUrls) {
        if (upcycleGalleryUrls == null) {
            this.upcycleGalleryUrls = new ArrayList<>();
        } else {
            this.upcycleGalleryUrls = new ArrayList<>(upcycleGalleryUrls);
        }
    }

    public List<RecommendationInfo> getRecommendations() { return recommendations; }

    public void setRecommendations(List<RecommendationInfo> recommendations) {
        if (recommendations == null) {
            this.recommendations = new ArrayList<>();
        } else {
            this.recommendations = new ArrayList<>(recommendations);
        }
    }

    public boolean isCanUpcycle() { return canUpcycle; }
    public void setCanUpcycle(boolean canUpcycle) { this.canUpcycle = canUpcycle; }

    public String getValueBasis() { return valueBasis; }
    public void setValueBasis(String valueBasis) { this.valueBasis = valueBasis == null ? "" : valueBasis; }
}

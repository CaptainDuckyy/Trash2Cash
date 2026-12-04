package com.trash2cash.services;

import java.util.ArrayList;
import java.util.List;

import com.trash2cash.material.WasteMaterial;
import com.trash2cash.model.ProfitResult;
import com.trash2cash.model.Recommendation;
import com.trash2cash.model.ValueRange;
import com.trash2cash.model.WasteItem;

/** Everything we learned about one item, or the reason we could not identify it. */
public class ItemAnalysis {

    private final WasteItem item;
    private final WasteMaterial material;            // null when the item was not identified
    private final List<Recommendation> recommendations;
    private final String note;                       // can be null
    private final ValueRange value;                  // can be null
    private final String valueBasis;
    private final List<String> imageLinks;
    private final String failureMessage;             // only used when not identified
    private ProfitResult profit;                     // set after the user uses the calculator

    private ItemAnalysis(WasteItem item, WasteMaterial material, List<Recommendation> recommendations,
                           String note, ValueRange value, String valueBasis, List<String> imageLinks,
                           String failureMessage) {
        this.item = item;
        this.material = material;
        this.recommendations = new ArrayList<>(recommendations);
        this.note = note;
        this.value = value;
        this.valueBasis = valueBasis;
        this.imageLinks = new ArrayList<>(imageLinks);
        this.failureMessage = failureMessage;
    }

    public static ItemAnalysis success(WasteItem item, WasteMaterial material,
                                         List<Recommendation> recommendations, String note,
                                         ValueRange value, String valueBasis, List<String> imageLinks) {
        return new ItemAnalysis(item, material, recommendations, note, value, valueBasis, imageLinks, null);
    }

    public static ItemAnalysis failed(WasteItem item, String message) {
        return new ItemAnalysis(item, null, new ArrayList<Recommendation>(), null, null, "",
                new ArrayList<String>(), message);
    }

    public boolean isIdentified() { return material != null; }
    public WasteItem getItem() { return item; }
    public WasteMaterial getMaterial() { return material; }
    public List<Recommendation> getRecommendations() { return new ArrayList<>(recommendations); }
    public String getNote() { return note; }
    public ValueRange getValue() { return value; }
    public String getValueBasis() { return valueBasis; }
    public List<String> getImageLinks() { return new ArrayList<>(imageLinks); }
    public String getFailureMessage() { return failureMessage; }
    public ProfitResult getProfit() { return profit; }
    public void setProfit(ProfitResult profit) { this.profit = profit; }
}

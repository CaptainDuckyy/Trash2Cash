package com.trash2cash.model;

/** One suggested action as the website shows it (for example Sell, with the reason and the details). */
public class RecommendationInfo {

    private final String action;
    private final String reason;
    private final String details;

    public RecommendationInfo(String action, String reason, String details) {
        this.action = action;
        this.reason = reason;
        this.details = details;
    }

    public String getAction() { return action; }
    public String getReason() { return reason; }
    public String getDetails() { return details; }
}

package com.trash2cash.model;

/** One suggested action, for example "Sell", with the reason and the details. */
public class Recommendation {

    private final String action;
    private final String reason;
    private final String details;

    public Recommendation(String action, String reason, String details) {
        this.action = action;
        this.reason = reason;
        this.details = details;
    }

    public String getAction() {
        return action;
    }

    public String getReason() {
        return reason;
    }

    public String getDetails() {
        return details;
    }
}

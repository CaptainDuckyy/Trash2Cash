package com.trash2cash.model;

import java.util.Base64;

/**
 * One item row from the upload form, before it is analyzed.
 */
public class WasteItemInput {

    private static final int MAX_DESCRIPTION_LENGTH = 120;
    private static final int MAX_PHOTO_BYTES = 4 * 1024 * 1024;   // 4 MB

    private int rowNumber;
    private byte[] photoBytes;
    private String mimeType;
    private String description = "";
    private String condition = "GOOD";
    private boolean userMarkedRecyclable;
    private double weightKg;
    private int quantity;

    public WasteItemInput() {
        this.quantity = 1;
    }

    public WasteItemInput(int rowNumber, byte[] photoBytes, String mimeType, String description,
                          String condition, boolean userMarkedRecyclable, double weightKg, int quantity) {
        this.rowNumber = rowNumber;
        this.photoBytes = photoBytes;
        this.mimeType = mimeType;
        this.description = description == null ? "" : description.trim();
        this.condition = (condition == null || condition.trim().isEmpty())
                ? "GOOD" : condition.trim().toUpperCase();
        this.userMarkedRecyclable = userMarkedRecyclable;
        this.weightKg = Math.max(0.0, weightKg);
        this.quantity = Math.max(1, quantity);
    }

    public boolean isEmpty() {
        boolean hasPhoto = photoBytes != null && photoBytes.length > 0;
        boolean hasDescription = !description.isEmpty();
        return !hasPhoto && !hasDescription;
    }

    /**
     * Checks the row. Returns null when everything is fine,
     * or a message the user can read. Call it before analyzing.
     */
    public String getProblem() {
        boolean hasPhoto = photoBytes != null && photoBytes.length > 0;

        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            return "The description is too long (120 letters at most).";
        }

        if (description.isEmpty() && !hasPhoto) {
            return "Please upload a photo or write a short description.";
        }

        if (!condition.equals("GOOD") && !condition.equals("FAIR")
                && !condition.equals("DAMAGED") && !condition.equals("BROKEN")) {
            return "Please pick a condition.";
        }

        if (hasPhoto) {
            if (photoBytes.length > MAX_PHOTO_BYTES) {
                return "The photo is bigger than 4 MB.";
            }

            boolean goodType = "image/jpeg".equals(mimeType)
                    || "image/png".equals(mimeType)
                    || "image/webp".equals(mimeType);

            if (!goodType) {
                return "The photo must be a JPEG, PNG or WebP picture.";
            }
        }

        return null;
    }

    public String getPhotoBase64() {
        if (photoBytes == null || photoBytes.length == 0) {
            return "";
        }
        return Base64.getEncoder().encodeToString(photoBytes);
    }

    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }

    public byte[] getPhotoBytes() { return photoBytes; }
    public void setPhotoBytes(byte[] photoBytes) { this.photoBytes = photoBytes; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public String getDescription() { return description; }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public String getCondition() { return condition; }

    public void setCondition(String condition) {
        // the form sends GOOD, FAIR, DAMAGED or BROKEN. An empty value means GOOD.
        this.condition = (condition == null || condition.trim().isEmpty()) ? "GOOD" : condition.trim().toUpperCase();
    }

    public boolean isUserMarkedRecyclable() { return userMarkedRecyclable; }
    public void setUserMarkedRecyclable(boolean userMarkedRecyclable) { this.userMarkedRecyclable = userMarkedRecyclable; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = Math.max(0.0, weightKg); }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }
}

package com.trash2cash.model;

/**
 * One unwanted item sent by the user.
 * The fields are private, so other classes must use the getters and setters.
 * The setters check the data so a bad value can never get in.
 */
public class WasteItem {

    private final String description;
    private final ItemCondition condition;
    private final boolean markedRecyclable;   // what the USER picked
    private double weightKg = 0;              // 0 means "not given"
    private int quantity = 1;
    private byte[] photoBytes;                // can be null (no photo)
    private String photoType;                 // for example "image/jpeg"
    private String identifiedCategory;        // filled in by the classifier

    public WasteItem(String description, ItemCondition condition, boolean markedRecyclable) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition must not be null");
        }

        // An empty description is allowed because the photo can identify the item.
        this.description = description == null ? "" : description.trim();
        this.condition = condition;
        this.markedRecyclable = markedRecyclable;
    }

    public String getDescription() {
        return description;
    }

    public ItemCondition getCondition() {
        return condition;
    }

    public boolean isMarkedRecyclable() {
        return markedRecyclable;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        if (weightKg < 0) {
            throw new IllegalArgumentException("Weight cannot be negative");
        }
        this.weightKg = weightKg;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.quantity = quantity;
    }

    public void setPhoto(byte[] photoBytes, String photoType) {
        this.photoBytes = photoBytes;
        this.photoType = photoType;
    }

    public boolean hasPhoto() {
        return photoBytes != null && photoBytes.length > 0;
    }

    public byte[] getPhotoBytes() {
        return photoBytes;
    }

    public String getPhotoType() {
        return photoType;
    }

    public String getIdentifiedCategory() {
        return identifiedCategory;
    }

    public void setIdentifiedCategory(String identifiedCategory) {
        this.identifiedCategory = identifiedCategory;
    }
}

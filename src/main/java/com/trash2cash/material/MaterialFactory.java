package com.trash2cash.material;

/**
 * Turns a category name like "PLASTIC" into the right material object.
 * When you add a new material class, add one more case here.
 */
public class MaterialFactory {

    public static final String[] CATEGORIES =
            {"PLASTIC", "PAPER", "GLASS", "METAL", "ELECTRONIC", "OTHER"};

    private MaterialFactory() { }

    public static WasteMaterial create(String category) {
        if (category == null) {
            return new OtherWaste();
        }
        switch (category.trim().toUpperCase()) {
            case "PLASTIC":
                return new PlasticMaterial();
            case "PAPER":
                return new PaperMaterial();
            case "GLASS":
                return new GlassMaterial();
            case "METAL":
                return new MetalMaterial();
            case "ELECTRONIC":
                return new ElectronicWaste();
            default:
                return new OtherWaste();
        }
    }
}

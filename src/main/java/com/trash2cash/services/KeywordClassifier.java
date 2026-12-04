package com.trash2cash.services;

import com.trash2cash.model.WasteItem;

/**
 * Guesses the material from the words in the description.
 * It needs no internet and no API key, so it is the "fake AI" for testing,
 * and the backup when the real AI does not work.
 */
public class KeywordClassifier implements ItemClassifier {

    private static final String[] ELECTRONIC_WORDS = {"phone", "smartphone", "laptop", "computer",
            "tablet", "battery", "charger", "cable", "television", "tv", "radio", "keyboard",
            "mouse", "remote", "headphone", "earphone", "speaker", "printer", "appliance"};

    private static final String[] GLASS_WORDS = {"glass", "jar", "mirror", "vase"};

    private static final String[] METAL_WORDS = {"can", "tin", "aluminum", "aluminium", "steel",
            "iron", "metal", "copper", "wire", "foil"};

    private static final String[] PAPER_WORDS = {"paper", "cardboard", "carton", "newspaper",
            "magazine", "book", "box", "envelope"};

    private static final String[] PLASTIC_WORDS = {"plastic", "bottle", "container", "bag",
            "packaging", "cup", "straw", "bucket"};

    @Override
    public String classify(WasteItem item) throws ClassificationException {
        String[] words = item.getDescription().toLowerCase().split("[^a-z]+");

        // the order matters: "glass bottle" must be GLASS, not PLASTIC
        if (containsAny(words, ELECTRONIC_WORDS)) return "ELECTRONIC";
        if (containsAny(words, GLASS_WORDS)) return "GLASS";
        if (containsAny(words, METAL_WORDS)) return "METAL";
        if (containsAny(words, PAPER_WORDS)) return "PAPER";
        if (containsAny(words, PLASTIC_WORDS)) return "PLASTIC";

        throw new ClassificationException("We could not tell what this item is from its description.");
    }

    private boolean containsAny(String[] words, String[] keywords) {
        for (String word : words) {
            // "bottles" -> "bottle"
            String single = word;
            if (word.length() > 3 && word.endsWith("s")) {
                single = word.substring(0, word.length() - 1);
            }
            for (String keyword : keywords) {
                if (word.equals(keyword) || single.equals(keyword)) {
                    return true;
                }
            }
        }
        return false;
    }
}

package com.trash2cash.services;

import java.util.Base64;

import com.trash2cash.material.MaterialFactory;
import com.trash2cash.model.WasteItem;

/**
 * Asks the Google Gemini AI what material is in the photo.
 * The AI only answers with ONE word from our list. All the advice comes from our own classes.
 *
 * The API key is sent in a header and is never written in a web page or in the code.
 * If something goes wrong (no internet, limit reached...) we use the backup classifier.
 *
 * NOTE: this class was not tested against the real Gemini service yet.
 * Try it with one photo and your own key, and check the model name in Google AI Studio.
 */
public class GeminiClassifier implements ItemClassifier {

    private final ItemClassifier backup;
    private final GeminiApiClient gemini;

    public GeminiClassifier(String apiKey, String model, ItemClassifier backup) {
        this(new GeminiApiClient(apiKey, model), backup);
    }

    public GeminiClassifier(GeminiApiClient gemini, ItemClassifier backup) {
        this.gemini = gemini;
        this.backup = backup;
    }

    @Override
    public String classify(WasteItem item) throws ClassificationException {
        // no photo means nothing to show the AI
        if (!item.hasPhoto()) {
            return backup.classify(item);
        }
        try {
            return askGemini(item);
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            // we do NOT print the key, only the problem
            System.out.println("Gemini did not work (" + e.getMessage() + "). Using the description instead.");
            return backup.classify(item);
        }
    }

    private String askGemini(WasteItem item) throws Exception {
        String prompt = "Look at this photo of a waste item. Answer with exactly one word "
                + "from this list: PLASTIC, PAPER, GLASS, METAL, ELECTRONIC, OTHER.";
        return parseCategoryText(gemini.generateText(prompt, item));
    }

    /** Builds the text we send to Gemini: a question, the photo, and temperature 0 so answers stay the same. */
    public static String buildRequestJson(byte[] photo, String mimeType) {
        String prompt = "Look at this photo of a waste item. Answer with exactly one word "
                + "from this list: PLASTIC, PAPER, GLASS, METAL, ELECTRONIC, OTHER.";
        String base64 = Base64.getEncoder().encodeToString(photo);
        return "{\"contents\":[{\"parts\":["
                + "{\"text\":\"" + prompt + "\"},"
                + "{\"inline_data\":{\"mime_type\":\"" + mimeType + "\",\"data\":\"" + base64 + "\"}}"
                + "]}],\"generationConfig\":{\"temperature\":0}}";
    }

    /** Reads Gemini's answer and returns one of our categories. */
    public static String parseCategory(String responseJson) throws ClassificationException {
        return parseCategoryText(GeminiApiClient.extractText(responseJson));
    }

    private static String parseCategoryText(String responseText) throws ClassificationException {
        String text = responseText.toUpperCase();
        for (String category : MaterialFactory.CATEGORIES) {
            if (text.contains(category)) {
                return category;
            }
        }
        throw new ClassificationException("The AI gave an answer we did not understand.");
    }

}

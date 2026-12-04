package com.trash2cash.services;

import com.trash2cash.model.WasteItem;

/**
 * Anything that can decide what material an item is.
 * KeywordClassifier reads the description. GeminiClassifier asks the AI about the photo.
 * AnalysisService only knows this interface, so we can swap one for the other.
 */
public interface ItemClassifier {

    /** Returns PLASTIC, PAPER, GLASS, METAL, ELECTRONIC or OTHER. */
    String classify(WasteItem item) throws ClassificationException;
}

package com.trash2cash.services;

import java.util.ArrayList;
import java.util.List;

/** Keeps the optional example-image list empty when no image provider is configured. */
public class NoImageSearch implements ImageSearchService {

    @Override
    public List<String> findImages(String searchWords) {
        return new ArrayList<>();
    }
}

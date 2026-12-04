package com.trash2cash.services;

import java.util.List;

/** Anything that can find example pictures (for the upcycling ideas). */
public interface ImageSearchService {

    /** Returns up to 3 picture links. An empty list means "no pictures". */
    List<String> findImages(String searchWords);
}

package com.trash2cash.services;

/** Thrown when we cannot tell what an item is. */
public class ClassificationException extends Exception {

    private static final long serialVersionUID = 1L;

    public ClassificationException(String message) {
        super(message);
    }
}

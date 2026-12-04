package com.trash2cash.web;

import java.nio.charset.StandardCharsets;

/** One piece of an uploaded form: a text field or a file. */
public class MultipartPart {

    private final String name;
    private final String fileName;      // null for text fields
    private final byte[] bytes;

    public MultipartPart(String name, String fileName, byte[] bytes) {
        this.name = name;
        this.fileName = fileName;
        this.bytes = bytes;
    }

    public String getName() { return name; }
    public String getFileName() { return fileName; }
    public byte[] getBytes() { return bytes; }

    public String getText() {
        return new String(bytes, StandardCharsets.UTF_8);
    }
}

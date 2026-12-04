package com.trash2cash.web;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a form that has files in it (enctype="multipart/form-data").
 * The browser sends it like this:
 *
 *   --BOUNDARY
 *   Content-Disposition: form-data; name="photo1"; filename="a.jpg"
 *   Content-Type: image/jpeg
 *
 *   (the file bytes)
 *   --BOUNDARY
 *   ...
 *   --BOUNDARY--
 *
 * Java's built-in server has no helper for this, so we split it by hand.
 */
public class MultipartParser {

    private MultipartParser() { }

    public static List<MultipartPart> parse(byte[] body, String contentType) {
        List<MultipartPart> parts = new ArrayList<>();
        String boundary = findBoundary(contentType);
        if (boundary == null) {
            return parts;
        }
        byte[] delimiter = ("--" + boundary).getBytes(StandardCharsets.ISO_8859_1);
        byte[] blankLine = "\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1);

        int position = indexOf(body, delimiter, 0);
        while (position != -1) {
            int partStart = position + delimiter.length;

            // "--" after the boundary means the form is finished
            if (partStart + 1 < body.length && body[partStart] == '-' && body[partStart + 1] == '-') {
                break;
            }
            // skip the line break after the boundary
            if (partStart + 1 < body.length && body[partStart] == '\r' && body[partStart + 1] == '\n') {
                partStart += 2;
            }

            int next = indexOf(body, delimiter, partStart);
            if (next == -1) {
                break;
            }
            int partEnd = next - 2;                       // the line break before the next boundary

            int headersEnd = indexOf(body, blankLine, partStart);
            if (headersEnd != -1 && headersEnd + 4 <= partEnd + 2 && partEnd >= partStart) {
                String headers = new String(body, partStart, headersEnd - partStart, StandardCharsets.UTF_8);
                int dataStart = headersEnd + 4;
                int dataLength = Math.max(0, partEnd - dataStart);
                byte[] data = new byte[dataLength];
                System.arraycopy(body, dataStart, data, 0, dataLength);

                String name = findValue(headers, "name");
                String fileName = findValue(headers, "filename");
                if (name != null) {
                    parts.add(new MultipartPart(name, fileName, data));
                }
            }
            position = next;
        }
        return parts;
    }

    private static String findBoundary(String contentType) {
        if (contentType == null) {
            return null;
        }
        Matcher matcher = Pattern.compile("boundary=\"?([^\";]+)\"?").matcher(contentType);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /** Finds  key="value"  in the header text (name="x" or filename="y"). */
    private static String findValue(String headers, String key) {
        Matcher matcher = Pattern.compile("[; ]" + key + "=\"([^\"]*)\"").matcher(headers);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private static int indexOf(byte[] data, byte[] pattern, int from) {
        for (int i = from; i <= data.length - pattern.length; i++) {
            boolean same = true;
            for (int j = 0; j < pattern.length; j++) {
                if (data[i + j] != pattern[j]) {
                    same = false;
                    break;
                }
            }
            if (same) {
                return i;
            }
        }
        return -1;
    }
}

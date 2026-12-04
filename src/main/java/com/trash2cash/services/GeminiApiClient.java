package com.trash2cash.services;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.ThreadLocalRandom;

import com.trash2cash.model.WasteItem;

/** Sends prompts to the configured Gemini model and extracts its text response. */
public class GeminiApiClient {

    private final String apiKey;
    private final String model;
    private final HttpClient client;

    public GeminiApiClient(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String generateText(String prompt, WasteItem item)
            throws IOException, InterruptedException, ClassificationException {
        return sendRequest(buildRequestJson(prompt, item), false);
    }

    public String generateText(String prompt, WasteItem item, int maxOutputTokens)
            throws IOException, InterruptedException, ClassificationException {
        return sendRequest(buildRequestJson(prompt, item, maxOutputTokens), true);
    }

    private String sendRequest(String json, boolean logRecommendationMetadata)
            throws IOException, InterruptedException, ClassificationException {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        for (int retry = 0; retry < 3 && isRetryableStatus(response.statusCode()); retry++) {
            long backoffMillis = (1000L << retry) + ThreadLocalRandom.current().nextLong(250);
            Thread.sleep(backoffMillis);
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }
        if (response.statusCode() != 200) {
            String errorBody = response.body();
            if (errorBody.length() > 2000) {
                errorBody = errorBody.substring(0, 2000) + "...[truncated]";
            }
            throw new IOException("Gemini answered with status " + response.statusCode()
                    + ", content-type "
                    + response.headers().firstValue("Content-Type").orElse("missing")
                    + ", response body: " + errorBody);
        }
        if (logRecommendationMetadata) {
            String finishReason = readStringField(response.body(), "finishReason");
            String candidateTokens = readNumberField(response.body(), "candidatesTokenCount");
            System.err.println("Gemini recommendation response metadata: finishReason="
                    + (finishReason == null ? "unknown" : finishReason)
                    + ", candidatesTokenCount=" + (candidateTokens == null ? "unknown" : candidateTokens));
        }
        String contentType = response.headers().firstValue("Content-Type").orElse("missing");
        return extractText(response.body(), contentType);
    }

    private static boolean isRetryableStatus(int status) {
        return status == 408 || status == 429 || (status >= 500 && status <= 599);
    }

    public static String buildRequestJson(String prompt, WasteItem item) {
        return buildRequestJson(prompt, item, 0);
    }

    public static String buildRequestJson(String prompt, WasteItem item, int maxOutputTokens) {
        if (maxOutputTokens < 0) {
            throw new IllegalArgumentException("Maximum output tokens cannot be negative");
        }
        StringBuilder parts = new StringBuilder("{\"text\":").append(quote(prompt));
        if (item != null && item.hasPhoto()) {
            parts.append("},{\"inline_data\":{\"mime_type\":")
                    .append(quote(item.getPhotoType()))
                    .append(",\"data\":")
                    .append(quote(Base64.getEncoder().encodeToString(item.getPhotoBytes())))
                    .append("}}");
        }
        String generationConfig = maxOutputTokens == 0
                ? "{\"temperature\":0}"
                : "{\"temperature\":0,\"maxOutputTokens\":" + maxOutputTokens + "}";
        return "{\"contents\":[{\"parts\":[" + parts
                + "]}],\"generationConfig\":" + generationConfig + "}";
    }

    static String extractText(String json) throws ClassificationException {
        return extractText(json, "unknown");
    }

    private static String extractText(String json, String contentType) throws ClassificationException {
        int key = json.indexOf("\"text\"");
        if (key == -1) {
            throw new ClassificationException(
                    "The AI answer had no text" + responseReason(json, contentType) + ".");
        }
        int colon = json.indexOf(':', key + 6);
        int open = colon == -1 ? -1 : json.indexOf('"', colon + 1);
        if (open == -1) {
            throw new ClassificationException(
                    "The AI answer had no text" + responseReason(json, contentType) + ".");
        }

        StringBuilder text = new StringBuilder();
        for (int i = open + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"') {
                return text.toString();
            }
            if (c != '\\') {
                text.append(c);
                continue;
            }
            if (++i >= json.length()) {
                break;
            }
            char escaped = json.charAt(i);
            switch (escaped) {
                case '"': text.append('"'); break;
                case '\\': text.append('\\'); break;
                case '/': text.append('/'); break;
                case 'b': text.append('\b'); break;
                case 'f': text.append('\f'); break;
                case 'n': text.append('\n'); break;
                case 'r': text.append('\r'); break;
                case 't': text.append('\t'); break;
                case 'u':
                    if (i + 4 >= json.length()) {
                        throw new ClassificationException("The AI answer had invalid text.");
                    }
                    try {
                        text.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                    } catch (NumberFormatException e) {
                        throw new ClassificationException("The AI answer had invalid text.");
                    }
                    i += 4;
                    break;
                default:
                    throw new ClassificationException("The AI answer had invalid text.");
            }
        }
        throw new ClassificationException("The AI answer had incomplete text.");
    }

    private static String responseReason(String json, String contentType) {
        String blockReason = readStringField(json, "blockReason");
        if (blockReason != null) {
            return " (block reason: " + blockReason + ")";
        }
        String finishReason = readStringField(json, "finishReason");
        if (finishReason != null) {
            return " (finish reason: " + finishReason + ")";
        }
        String apiMessage = readStringField(json, "message");
        if (json.contains("\"error\"") && apiMessage != null) {
            return " (API message: " + apiMessage + ")";
        }
        return " (response: content-type=" + contentType
                + ", body-length=" + json.length()
                + ", candidates=" + json.contains("\"candidates\"")
                + ", parts=" + json.contains("\"parts\"")
                + ", error=" + json.contains("\"error\"") + ")";
    }

    private static String readStringField(String json, String field) {
        int key = json.indexOf("\"" + field + "\"");
        if (key == -1) {
            return null;
        }
        int colon = json.indexOf(':', key + field.length() + 2);
        int open = colon == -1 ? -1 : json.indexOf('"', colon + 1);
        int close = open == -1 ? -1 : json.indexOf('"', open + 1);
        if (close == -1) {
            return null;
        }
        return json.substring(open + 1, close);
    }

    private static String readNumberField(String json, String field) {
        int key = json.indexOf("\"" + field + "\"");
        if (key == -1) {
            return null;
        }
        int colon = json.indexOf(':', key + field.length() + 2);
        if (colon == -1) {
            return null;
        }
        int start = colon + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return end == start ? null : json.substring(start, end);
    }

    private static String quote(String value) {
        StringBuilder quoted = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"': quoted.append("\\\""); break;
                case '\\': quoted.append("\\\\"); break;
                case '\b': quoted.append("\\b"); break;
                case '\f': quoted.append("\\f"); break;
                case '\n': quoted.append("\\n"); break;
                case '\r': quoted.append("\\r"); break;
                case '\t': quoted.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        quoted.append(String.format("\\u%04x", (int) c));
                    } else {
                        quoted.append(c);
                    }
            }
        }
        return quoted.append('"').toString();
    }
}

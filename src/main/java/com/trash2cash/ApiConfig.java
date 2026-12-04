package com.trash2cash;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads the settings from environment variables.
 * The keys are NEVER written in the code and never sent to the web pages.
 *
 *   GEMINI_API_KEY   key for the AI that looks at the photos (optional)
 *   GEMINI_MODEL     the Gemini model name (optional)
 *   PORT             the port the website runs on (optional)
 *
 * With no keys the app still works: it guesses from the description and shows empty picture boxes.
 */
public class ApiConfig {

    private static final Map<String, String> ENV_FILE = readEnvFile();

    private ApiConfig() { }

    public static String geminiKey() {
        return read("GEMINI_API_KEY", "");
    }

    /** check the current model name in Google AI Studio, names change over time. */
    public static String geminiModel() {
        return read("GEMINI_MODEL", "gemini-3.5-flash-lite");
    }

    public static int port() {
        try {
            return Integer.parseInt(read("PORT", "8080"));
        } catch (NumberFormatException e) {
            return 8080;
        }
    }

    private static String read(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = ENV_FILE.get(name);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }

    private static Map<String, String> readEnvFile() {
        Map<String, String> values = new HashMap<>();
        Path envPath = Path.of(".env");
        if (!Files.isRegularFile(envPath)) {
            return values;
        }

        try {
            for (String line : Files.readAllLines(envPath, StandardCharsets.UTF_8)) {
                String entry = line.trim();
                if (entry.isEmpty() || entry.startsWith("#")) {
                    continue;
                }
                if (entry.startsWith("export ")) {
                    entry = entry.substring("export ".length()).trim();
                }

                int separator = entry.indexOf('=');
                if (separator <= 0) {
                    continue;
                }

                String name = entry.substring(0, separator).trim();
                String value = entry.substring(separator + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                if (!name.isEmpty()) {
                    values.put(name, value);
                }
            }
        } catch (IOException ignored) {
            // The app can continue with environment variables or defaults.
        }
        return values;
    }
}

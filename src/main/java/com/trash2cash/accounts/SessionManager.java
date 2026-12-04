package com.trash2cash.accounts;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers who is signed in. After login the browser gets a long random code (a cookie),
 * and we keep "code -> email" here. Sessions live in memory, so they are gone when the server restarts.
 */
public class SessionManager {

    private static final long LIFETIME_MS = 2L * 60 * 60 * 1000;   // 2 hours

    private final SecureRandom random = new SecureRandom();
    private final Map<String, String> emails = new ConcurrentHashMap<>();
    private final Map<String, Long> startTimes = new ConcurrentHashMap<>();

    public String createSession(String email) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        StringBuilder token = new StringBuilder();
        for (byte b : bytes) {
            token.append(String.format("%02x", b));
        }
        emails.put(token.toString(), email);
        startTimes.put(token.toString(), System.currentTimeMillis());
        return token.toString();
    }

    /** Returns the email, or null if the code is unknown or too old. */
    public String getEmail(String token) {
        if (token == null) return null;
        Long started = startTimes.get(token);
        if (started == null) return null;
        if (System.currentTimeMillis() - started > LIFETIME_MS) {
            remove(token);
            return null;
        }
        return emails.get(token);
    }

    public void remove(String token) {
        if (token == null) return;
        emails.remove(token);
        startTimes.remove(token);
    }
}

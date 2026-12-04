package com.trash2cash.accounts;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.trash2cash.model.User;

/**
 * Keeps the users in a simple text file, one line per user:
 * email|name|salt|hash
 * (No database, as the project rules say.)
 */
public class UserStore {

    private final Path file;
    private final Map<String, User> users = new HashMap<>();
    private final PasswordHasher hasher = new PasswordHasher();
    private final String dummySalt = hasher.newSalt();

    public UserStore(String filePath) {
        this.file = Paths.get(filePath);
        load();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] parts = line.split("\\|");
                if (parts.length == 4) {
                    users.put(parts[0], new User(parts[1], parts[0], parts[2], parts[3]));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the users file", e);
        }
    }

    /** Returns null when it worked, or a short code: name, email, password, confirm, exists or save. */
    public synchronized String register(String name, String email, String password, String confirm) {
        String cleanName = cleanText(name);
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();

        if (cleanName.isEmpty() || cleanName.length() > 50) {
            return "name";
        }
        if (!looksLikeEmail(cleanEmail)) {
            return "email";
        }
        if (password == null || password.length() < 8 || password.length() > 100) {
            return "password";
        }
        if (!password.equals(confirm)) {
            return "confirm";
        }
        if (users.containsKey(cleanEmail)) {
            return "exists";
        }

        String salt = hasher.newSalt();
        String hash = hasher.hash(password, salt);
        users.put(cleanEmail, new User(cleanName, cleanEmail, salt, hash));
        try {
            save();
        } catch (IOException e) {
            users.remove(cleanEmail);
            return "save";
        }
        return null;
    }

    /** Returns the user when the email and password are right, or null when they are not. */
    public synchronized User login(String email, String password) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        User user = users.get(cleanEmail);
        if (password == null) {
            return null;
        }
        if (user == null) {
            // do the same slow work anyway, so nobody can tell if an email exists by the time it takes
            hasher.hash(password, dummySalt);
            return null;
        }
        if (hasher.matches(password, user.getSaltBase64(), user.getHashBase64())) {
            return user;
        }
        return null;
    }

    private boolean looksLikeEmail(String email) {
        if (email.length() < 5 || email.length() > 100) return false;
        if (email.contains(" ") || email.contains("|")) return false;
        int at = email.indexOf('@');
        if (at < 1 || at != email.lastIndexOf('@')) return false;
        int dot = email.indexOf('.', at);
        return dot > at + 1 && dot < email.length() - 1;
    }

    /** Removes line breaks and the | sign, because we use them in the file. */
    private String cleanText(String text) {
        if (text == null) return "";
        return text.replace("|", " ").replaceAll("[\\p{Cntrl}]", " ").trim();
    }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (User user : users.values()) {
            lines.add(user.getEmail() + "|" + user.getName() + "|"
                    + user.getSaltBase64() + "|" + user.getHashBase64());
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        // write to a temporary file first, so a crash cannot destroy the real file
        Path temp = Paths.get(file.toString() + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    /** The sentence that belongs to an error code (login.js has the same sentences for the login page). */
    public static String messageFor(String code) {
        switch (code) {
            case "name":     return "Please enter your name (up to 50 letters).";
            case "email":    return "Please enter a valid email address.";
            case "password": return "Your password must be 8 to 100 characters long.";
            case "confirm":  return "The two passwords are not the same.";
            case "exists":   return "That email is already registered.";
            case "save":     return "Sorry, we could not save your account. Please try again.";
            default:         return "Something went wrong. Please try again.";
        }
    }
}

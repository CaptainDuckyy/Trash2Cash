package com.trash2cash.accounts;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Turns a password into a "hash" that cannot be turned back into the password.
 * We use a random "salt" for every user, so two people with the same password get different hashes.
 * PBKDF2 is built into Java and is made to be slow on purpose, which makes guessing hard.
 */
public class PasswordHasher {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH_BITS = 256;

    private final SecureRandom random = new SecureRandom();

    public String newSalt() {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public String hash(String password, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not hash the password", e);
        }
    }

    public boolean matches(String password, String saltBase64, String expectedHashBase64) {
        String actual = hash(password, saltBase64);
        // isEqual takes the same time even when the first letters match (safer than equals)
        return MessageDigest.isEqual(actual.getBytes(StandardCharsets.UTF_8),
                expectedHashBase64.getBytes(StandardCharsets.UTF_8));
    }
}

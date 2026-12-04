package com.trash2cash.model;

/** A registered user. We only keep the salt and the hash of the password, never the password. */
public class User {

    private final String name;
    private final String email;
    private final String saltBase64;
    private final String hashBase64;

    public User(String name, String email, String saltBase64, String hashBase64) {
        this.name = name;
        this.email = email;
        this.saltBase64 = saltBase64;
        this.hashBase64 = hashBase64;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getSaltBase64() { return saltBase64; }
    public String getHashBase64() { return hashBase64; }
}

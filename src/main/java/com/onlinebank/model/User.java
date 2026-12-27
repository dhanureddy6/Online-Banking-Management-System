package com.onlinebank.model;

public class User {
    private final long id;
    private final String fullName;
    private final String username;
    private final String email;

    public User(long id, String fullName, String username, String email) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
    }

    public long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
}

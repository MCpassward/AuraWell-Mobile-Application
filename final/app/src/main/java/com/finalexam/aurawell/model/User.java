package com.finalexam.aurawell.model;

/**
 * User model for local authentication
 * Represents a Community Health Worker user account
 */
public class User {

    private int id;
    private String username;
    private String email;
    private String password; // Hashed in production
    private String fullName;
    private String phone;
    private String chwId; // Links to FHIR Practitioner ID
    private long createdAt;

    // Default Constructor
    public User() {}

    // Full Constructor (existing)
    public User(int id, String username, String email, String fullName, String phone, String chwId) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.chwId = chwId;
        this.createdAt = System.currentTimeMillis();
    }


    // 🆕 NEW CONSTRUCTOR - This is what SignupActivity needs!
    // Constructor for signup: fullName, username, email, password
    public User(String fullName, String username, String email, String password) {
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.password = password;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getChwId() {
        return chwId;
    }

    public void setChwId(String chwId) {
        this.chwId = chwId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
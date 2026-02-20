package com.warranty.entity.dto;

import com.warranty.entity.model.UserRole;

import java.time.LocalDateTime;
import java.util.Map;

public class LoginResponse {
    
    private String token;
    private String userId;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private boolean isPremium;
    private int maxEntries;
    private boolean hasOcrAccess;
    private String message;
    private LocalDateTime loginTime;
    private Map<String, Object> features;

    // Default constructor
    public LoginResponse() {
        this.loginTime = LocalDateTime.now();
    }

    // Constructor with all fields
    public LoginResponse(String token, String userId, String email, String firstName, String lastName,
                        String role, boolean isPremium, int maxEntries, boolean hasOcrAccess, 
                        String message, Map<String, Object> features) {
        this();
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.isPremium = isPremium;
        this.maxEntries = maxEntries;
        this.hasOcrAccess = hasOcrAccess;
        this.message = message;
        this.features = features;
    }

    // Static factory method for creating response from User entity
    public static LoginResponse fromUser(String token, com.warranty.entity.model.User user, String message) {
        Map<String, Object> features = Map.of(
            "ocrEnabled", user.hasOcrAccess(),
            "unlimitedEntries", user.isPremiumUser(),
            "entryLimit", user.getMaxEntries(),
            "canCreateEntries", true,
            "premiumFeatures", user.isPremiumUser()
        );

        return new LoginResponse(
            token,
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getUserRole().getRoleName(),
            user.isPremiumUser(),
            user.getMaxEntries(),
            user.hasOcrAccess(),
            message,
            features
        );
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isPremium() {
        return isPremium;
    }

    public void setPremium(boolean premium) {
        isPremium = premium;
    }

    public int getMaxEntries() {
        return maxEntries;
    }

    public void setMaxEntries(int maxEntries) {
        this.maxEntries = maxEntries;
    }

    public boolean isHasOcrAccess() {
        return hasOcrAccess;
    }

    public void setHasOcrAccess(boolean hasOcrAccess) {
        this.hasOcrAccess = hasOcrAccess;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public Map<String, Object> getFeatures() {
        return features;
    }

    public void setFeatures(Map<String, Object> features) {
        this.features = features;
    }
}

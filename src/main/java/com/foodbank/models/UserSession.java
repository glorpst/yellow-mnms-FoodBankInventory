package com.foodbank.models;

public class UserSession {
    private final String userName;
    private final UserRole role;

    public UserSession(String userName, UserRole role) {
        this.userName = userName;
        this.role = role;
    }

    public static UserSession signedOut() {
        return new UserSession(null, null);
    }

    public String getUserName() {
        return userName;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isSignedIn() {
        return userName != null && !userName.isBlank() && role != null;
    }

    public String getDisplayText() {
        if (!isSignedIn()) {
            return "Not Signed In";
        }
        return userName + " (" + role.name().charAt(0) + role.name().substring(1).toLowerCase() + ")";
    }
}

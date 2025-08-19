package com.harissaricipia.example.models;

public class User {
    private String userId;
    private String username;
    private String password;
    private String email;
    private UserRole role;
    private boolean active;
    
    public enum UserRole {
        SUPER_ADMIN, ADMIN, MANAGER, EMPLOYEE
    }
    
    public User() {
        this.active = true; // Default to active
    }
    
    public User(String userId, String username, String password, String email, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.active = true;
    }
    
    public User(String username, String password, String email, UserRole role) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.active = true;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public void setRole(UserRole role) {
        this.role = role;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public boolean hasPermission(String action) {
        switch (this.role) {
            case SUPER_ADMIN:
                return true;
            case ADMIN:
                return !action.equals("DELETE_SYSTEM_DATA");
            case MANAGER:
                return action.equals("READ") || action.equals("UPDATE") || action.equals("CREATE");
            case EMPLOYEE:
                return action.equals("READ");
            default:
                return false;
        }
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", active=" + active +
                '}';
    }
}
package com.harissaricipia.example.controllers;

import com.harissaricipia.example.models.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    
    private SessionManager() {
    }
    
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void logout() {
        currentUser = null;
    }
    
    public boolean isSuperAdmin() {
        return currentUser != null && currentUser.getRole() == User.UserRole.SUPER_ADMIN;
    }
    
    public boolean isAdmin() {
        return currentUser != null && 
               (currentUser.getRole() == User.UserRole.ADMIN || 
                currentUser.getRole() == User.UserRole.SUPER_ADMIN);
    }
    
    public boolean isManager() {
        return currentUser != null && 
               (currentUser.getRole() == User.UserRole.MANAGER || 
                currentUser.getRole() == User.UserRole.ADMIN || 
                currentUser.getRole() == User.UserRole.SUPER_ADMIN);
    }
    
    public boolean isEmployee() {
        return currentUser != null && currentUser.getRole() == User.UserRole.EMPLOYEE;
    }
}
package com.harissaricipia.example;

import com.harissaricipia.example.database.DatabaseConnection;
import com.harissaricipia.example.gui.LoginForm;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            testDatabaseConnection();
            new LoginForm();
        });
    }
    
    private static void testDatabaseConnection() {
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        if (dbConnection.testConnection()) {
            System.out.println("Database connection successful!");
        } else {
            System.err.println("Database connection failed!");
            JOptionPane.showMessageDialog(null, 
                "Warning: Could not connect to MongoDB database.\n" +
                "Please make sure MongoDB is running on localhost:27017", 
                "Database Connection Warning", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
}
package com.harissaricipia.example.gui;

import com.harissaricipia.example.controllers.SessionManager;
import com.harissaricipia.example.services.EmployeeService;
import com.harissaricipia.example.services.UserService;
import com.harissaricipia.example.models.Employee;
import com.harissaricipia.example.models.User;

import javax.swing.*;
import java.awt.*;

public class MyProfileForm extends JFrame {
    private JPanel mainPanel;
    private JPanel profilePanel;
    private JPanel buttonPanel;
    private JLabel titleLabel;
    
    // User Info Fields
    private JLabel usernameLabel;
    private JTextField usernameField;
    private JLabel emailLabel;
    private JTextField emailField;
    private JLabel roleLabel;
    private JTextField roleField;
    
    // Employee Info Fields
    private JLabel employeeIdLabel;
    private JTextField employeeIdField;
    private JLabel firstNameLabel;
    private JTextField firstNameField;
    private JLabel lastNameLabel;
    private JTextField lastNameField;
    private JLabel phoneLabel;
    private JTextField phoneField;
    private JLabel departmentLabel;
    private JTextField departmentField;
    private JLabel positionLabel;
    private JTextField positionField;
    private JLabel hireDateLabel;
    private JTextField hireDateField;
    private JLabel salaryLabel;
    private JTextField salaryField;
    
    private JButton editButton;
    private JButton saveButton;
    private JButton cancelButton;
    
    private SessionManager sessionManager;
    private UserService userService;
    private EmployeeService employeeService;
    private User currentUser;
    private Employee currentEmployee;
    private boolean editMode = false;
    
    public MyProfileForm() {
        this.sessionManager = SessionManager.getInstance();
        this.userService = new UserService();
        this.employeeService = new EmployeeService();
        this.currentUser = sessionManager.getCurrentUser();

        createUIComponents();
        initializeComponents();
        loadProfileData();
        setupEventHandlers();
        setupWindow();
        setEditMode(false);
    }
    
    private void createUIComponents() {
        mainPanel = new JPanel(new BorderLayout());
        
        // Title
        titleLabel = new JLabel("My Profile", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        // Profile panel with form layout
        profilePanel = new JPanel(new GridBagLayout());
        profilePanel.setBorder(BorderFactory.createTitledBorder("Profile Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // User Information Section
        JLabel userInfoLabel = new JLabel("User Account Information:");
        userInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        profilePanel.add(userInfoLabel, gbc);
        
        gbc.gridwidth = 1;
        
        // Username
        usernameLabel = new JLabel("Username:");
        gbc.gridx = 0; gbc.gridy = 1;
        profilePanel.add(usernameLabel, gbc);
        usernameField = new JTextField(20);
        usernameField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(usernameField, gbc);
        
        // Email
        emailLabel = new JLabel("Email:");
        gbc.gridx = 0; gbc.gridy = 2;
        profilePanel.add(emailLabel, gbc);
        emailField = new JTextField(20);
        gbc.gridx = 1;
        profilePanel.add(emailField, gbc);
        
        // Role
        roleLabel = new JLabel("Role:");
        gbc.gridx = 0; gbc.gridy = 3;
        profilePanel.add(roleLabel, gbc);
        roleField = new JTextField(20);
        roleField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(roleField, gbc);
        
        // Employee Information Section
        JLabel empInfoLabel = new JLabel("Employee Information:");
        empInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        profilePanel.add(empInfoLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Employee ID
        employeeIdLabel = new JLabel("Employee ID:");
        gbc.gridx = 0; gbc.gridy = 5;
        profilePanel.add(employeeIdLabel, gbc);
        employeeIdField = new JTextField(20);
        employeeIdField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(employeeIdField, gbc);
        
        // First Name
        firstNameLabel = new JLabel("First Name:");
        gbc.gridx = 0; gbc.gridy = 6;
        profilePanel.add(firstNameLabel, gbc);
        firstNameField = new JTextField(20);
        gbc.gridx = 1;
        profilePanel.add(firstNameField, gbc);
        
        // Last Name
        lastNameLabel = new JLabel("Last Name:");
        gbc.gridx = 0; gbc.gridy = 7;
        profilePanel.add(lastNameLabel, gbc);
        lastNameField = new JTextField(20);
        gbc.gridx = 1;
        profilePanel.add(lastNameField, gbc);
        
        // Phone
        phoneLabel = new JLabel("Phone:");
        gbc.gridx = 0; gbc.gridy = 8;
        profilePanel.add(phoneLabel, gbc);
        phoneField = new JTextField(20);
        gbc.gridx = 1;
        profilePanel.add(phoneField, gbc);
        
        // Department
        departmentLabel = new JLabel("Department:");
        gbc.gridx = 0; gbc.gridy = 9;
        profilePanel.add(departmentLabel, gbc);
        departmentField = new JTextField(20);
        departmentField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(departmentField, gbc);
        
        // Position
        positionLabel = new JLabel("Position:");
        gbc.gridx = 0; gbc.gridy = 10;
        profilePanel.add(positionLabel, gbc);
        positionField = new JTextField(20);
        positionField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(positionField, gbc);
        
        // Hire Date
        hireDateLabel = new JLabel("Hire Date:");
        gbc.gridx = 0; gbc.gridy = 11;
        profilePanel.add(hireDateLabel, gbc);
        hireDateField = new JTextField(20);
        hireDateField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(hireDateField, gbc);
        
        // Salary
        salaryLabel = new JLabel("Salary:");
        gbc.gridx = 0; gbc.gridy = 12;
        profilePanel.add(salaryLabel, gbc);
        salaryField = new JTextField(20);
        salaryField.setEditable(false);
        gbc.gridx = 1;
        profilePanel.add(salaryField, gbc);
        
        // Button Panel
        buttonPanel = new JPanel(new FlowLayout());
        editButton = new JButton("Edit Profile");
        saveButton = new JButton("Save Changes");
        cancelButton = new JButton("Cancel");
        
        buttonPanel.add(editButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        // Add to main panel
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(profilePanel), BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void initializeComponents() {
        setContentPane(mainPanel);
    }
    
    private void loadProfileData() {
        if (currentUser != null) {
            usernameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
            roleField.setText(currentUser.getRole().toString());
            
            // Try to find corresponding employee record
            try {
                // Find employee by username or email
                currentEmployee = employeeService.findByEmail(currentUser.getEmail());
                if (currentEmployee == null && currentUser.getEmail() != null) {
                    // Try to find by username if email search fails
                    currentEmployee = employeeService.findByEmail(currentUser.getUsername() + "@company.com");
                }
                
                if (currentEmployee != null) {
                    employeeIdField.setText(currentEmployee.getEmployeeId());
                    firstNameField.setText(currentEmployee.getFirstName());
                    lastNameField.setText(currentEmployee.getLastName());
                    phoneField.setText(currentEmployee.getPhoneNumber() != null ? currentEmployee.getPhoneNumber() : "");
                    departmentField.setText(currentEmployee.getDepartment());
                    positionField.setText(currentEmployee.getPosition());
                    hireDateField.setText(currentEmployee.getHireDate() != null ? currentEmployee.getHireDate().toString() : "");
                    salaryField.setText(String.format("$%.2f", currentEmployee.getSalary()));
                } else {
                    // No employee record found
                    employeeIdField.setText("N/A");
                    firstNameField.setText("");
                    lastNameField.setText("");
                    phoneField.setText("");
                    departmentField.setText("N/A");
                    positionField.setText("N/A");
                    hireDateField.setText("N/A");
                    salaryField.setText("N/A");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error loading employee data: " + e.getMessage());
            }
        }
    }
    
    private void setupEventHandlers() {
        editButton.addActionListener(e -> setEditMode(true));
        
        saveButton.addActionListener(e -> saveChanges());
        
        cancelButton.addActionListener(e -> {
            loadProfileData(); // Reload original data
            setEditMode(false);
        });
    }
    
    private void setEditMode(boolean edit) {
        editMode = edit;
        
        // User fields that can be edited
        emailField.setEditable(edit);
        
        // Employee fields that can be edited
        firstNameField.setEditable(edit && currentEmployee != null);
        lastNameField.setEditable(edit && currentEmployee != null);
        phoneField.setEditable(edit && currentEmployee != null);
        
        // Button visibility
        editButton.setVisible(!edit);
        saveButton.setVisible(edit);
        cancelButton.setVisible(edit);
        
        // Change field background colors
        Color editColor = edit ? Color.WHITE : new Color(240, 240, 240);
        emailField.setBackground(editColor);
        if (currentEmployee != null) {
            firstNameField.setBackground(editColor);
            lastNameField.setBackground(editColor);
            phoneField.setBackground(editColor);
        }
    }
    
    private void saveChanges() {
        try {
            // Validate input
            if (emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email cannot be empty.");
                emailField.requestFocus();
                return;
            }
            if (!emailField.getText().contains("@")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
                emailField.requestFocus();
                return;
            }
            
            // Update user information
            currentUser.setEmail(emailField.getText().trim());
            userService.updateUser(currentUser);
            
            // Update employee information if exists
            if (currentEmployee != null) {
                currentEmployee.setFirstName(firstNameField.getText().trim());
                currentEmployee.setLastName(lastNameField.getText().trim());
                currentEmployee.setPhoneNumber(phoneField.getText().trim());
                
                employeeService.updateEmployee(currentEmployee);
            }
            
            JOptionPane.showMessageDialog(this, "Profile updated successfully!");
            setEditMode(false);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving changes: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setupWindow() {
        setTitle("My Profile");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);
    }
    
    // This method would be generated by IntelliJ from the .form file
    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }
    
    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {

    }
}
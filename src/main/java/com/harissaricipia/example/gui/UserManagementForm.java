package com.harissaricipia.example.gui;

import com.harissaricipia.example.services.UserService;
import com.harissaricipia.example.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementForm extends JFrame {
    private JPanel mainPanel;
    private JTable userTable;
    private JScrollPane scrollPane;
    private JPanel buttonPanel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    
    private DefaultTableModel tableModel;
    private UserService userService;
    
    public UserManagementForm() {
        this.userService = new UserService();
        createUIComponents();
        initializeComponents();
        setupEventHandlers();
        loadUserData();
        setupWindow();
    }
    
    private void createUIComponents() {
        mainPanel = new JPanel(new BorderLayout());
        
        userTable = new JTable();
        scrollPane = new JScrollPane(userTable);
        
        buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add User");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        refreshButton = new JButton("Refresh");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void initializeComponents() {
        setContentPane(mainPanel);
        
        String[] columns = {"ID", "Username", "Email", "Role", "Active"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        userTable.setModel(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
    
    private void setupEventHandlers() {
        addButton.addActionListener(e -> showAddUserDialog());
        editButton.addActionListener(e -> editSelectedUser());
        deleteButton.addActionListener(e -> deleteSelectedUser());
        refreshButton.addActionListener(e -> loadUserData());
        
        userTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = userTable.getSelectedRow() >= 0;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
    }
    
    private void loadUserData() {
        tableModel.setRowCount(0);
        try {
            List<User> users = userService.findAll();
            
            for (User user : users) {
                Object[] row = {
                    user.getUserId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole(),
                    user.isActive() ? "Active" : "Inactive"
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading user data: " + e.getMessage());
        }
    }
    
    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add User", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField usernameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JComboBox<User.UserRole> roleCombo = new JComboBox<>(User.UserRole.values());
        JCheckBox activeCheckBox = new JCheckBox("Active", true);
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        dialog.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        dialog.add(passwordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(roleCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        dialog.add(activeCheckBox, gbc);
        
        JPanel buttonPanelDialog = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                String username = usernameField.getText().trim();
                String email = emailField.getText().trim();
                char[] passwordChars = passwordField.getPassword();
                String password = new String(passwordChars).trim();
                
                // Clear password from memory for security
                java.util.Arrays.fill(passwordChars, ' ');
                
                // Validate input
                if (username.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Username cannot be empty.");
                    usernameField.requestFocus();
                    return;
                }
                if (email.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Email cannot be empty.");
                    emailField.requestFocus();
                    return;
                }
                if (!email.contains("@")) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid email address.");
                    emailField.requestFocus();
                    return;
                }
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Password cannot be empty.");
                    passwordField.requestFocus();
                    return;
                }
                if (password.length() < 6) {
                    JOptionPane.showMessageDialog(dialog, "Password must be at least 6 characters long.");
                    passwordField.requestFocus();
                    return;
                }
                if (roleCombo.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(dialog, "Please select a role.");
                    roleCombo.requestFocus();
                    return;
                }
                
                User user = new User();
                user.setUsername(username);
                user.setEmail(email);
                user.setRole((User.UserRole) roleCombo.getSelectedItem());
                user.setActive(activeCheckBox.isSelected());
                user.setPassword(password);
                
                String userId = userService.createUser(user);
                dialog.dispose();
                loadUserData();
                JOptionPane.showMessageDialog(this, "User created successfully with ID: " + userId);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error creating user: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanelDialog.add(saveButton);
        buttonPanelDialog.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        dialog.add(buttonPanelDialog, gbc);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void editSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String userId = (String) tableModel.getValueAt(selectedRow, 0);
        User user = userService.findById(userId);
        
        if (user != null) {
            showEditUserDialog(user);
        }
    }
    
    private void showEditUserDialog(User user) {
        JDialog dialog = new JDialog(this, "Edit User", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField usernameField = new JTextField(user.getUsername(), 15);
        JTextField emailField = new JTextField(user.getEmail(), 15);
        JComboBox<User.UserRole> roleCombo = new JComboBox<>(User.UserRole.values());
        roleCombo.setSelectedItem(user.getRole());
        JCheckBox activeCheckBox = new JCheckBox("Active", user.isActive());
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        dialog.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        dialog.add(roleCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        dialog.add(activeCheckBox, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                user.setUsername(usernameField.getText().trim());
                user.setEmail(emailField.getText().trim());
                user.setRole((User.UserRole) roleCombo.getSelectedItem());
                user.setActive(activeCheckBox.isSelected());
                
                userService.updateUser(user);
                dialog.dispose();
                loadUserData();
                JOptionPane.showMessageDialog(this, "User updated successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error updating user: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String userId = (String) tableModel.getValueAt(selectedRow, 0);
        
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this user?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            try {
                userService.deleteUser(userId);
                loadUserData();
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + e.getMessage());
            }
        }
    }
    
    private void setupWindow() {
        setTitle("User Management");
        setSize(700, 500);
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
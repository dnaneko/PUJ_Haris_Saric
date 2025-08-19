package com.harissaricipia.example.gui;

import com.harissaricipia.example.controllers.SessionManager;
import com.harissaricipia.example.models.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainDashboard extends JFrame {
    private JPanel mainPanel;
    private JMenuBar menuBar;
    private JPanel contentPanel;
    private JLabel welcomeLabel;
    private JPanel buttonPanel;
    private JButton employeeManagementButton;
    private JButton attendanceManagementButton;
    private JButton userManagementButton;
    private JButton myAttendanceButton;
    private JButton myProfileButton;

    private SessionManager sessionManager;
    
    public MainDashboard() {
        this.sessionManager = SessionManager.getInstance();
        initializeComponents();
        setupMenu();
        setupEventHandlers();
        setupWindow();
        updateUIBasedOnRole();
    }
    
    private void createUIComponents() {
        // Create main panel with BorderLayout
        mainPanel = new JPanel(new BorderLayout());
        
        // Create welcome label
        String welcomeText = "Welcome to Employee Attendance Management System";
        if (sessionManager != null && sessionManager.getCurrentUser() != null) {
            User currentUser = sessionManager.getCurrentUser();
            welcomeText = "Welcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ")";
        }
        welcomeLabel = new JLabel(welcomeText, SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Create content panel
        contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        
        // Create button panel
        buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("System Functions"));
        
        // Create buttons
        employeeManagementButton = new JButton("Employee Management");
        employeeManagementButton.setPreferredSize(new Dimension(200, 50));
        
        attendanceManagementButton = new JButton("Attendance Management");
        attendanceManagementButton.setPreferredSize(new Dimension(200, 50));

        userManagementButton = new JButton("User Management");
        userManagementButton.setPreferredSize(new Dimension(200, 50));

        myAttendanceButton = new JButton("My Attendance");
        myAttendanceButton.setPreferredSize(new Dimension(200, 50));
        
        myProfileButton = new JButton("My Profile");
        myProfileButton.setPreferredSize(new Dimension(200, 50));
        
        // Add buttons to panel
        buttonPanel.add(employeeManagementButton);
        buttonPanel.add(attendanceManagementButton);
        buttonPanel.add(userManagementButton);
        
        // Add button panel to content panel
        contentPanel.add(buttonPanel, gbc);
        
        // Add components to main panel
        mainPanel.add(welcomeLabel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
    }
    
    private void initializeComponents() {
        setContentPane(mainPanel);
    }
    
    private void setupMenu() {
        menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void setupEventHandlers() {
        employeeManagementButton.addActionListener(e -> new EmployeeManagementForm());
        attendanceManagementButton.addActionListener(e -> new AttendanceManagementForm());
        userManagementButton.addActionListener(e -> new UserManagementForm());
        myAttendanceButton.addActionListener(e -> new MyAttendanceForm());
        myProfileButton.addActionListener(e -> new MyProfileForm());
        
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });
    }
    
    private void updateUIBasedOnRole() {
        // Update welcome label with current user info
        if (sessionManager != null && sessionManager.getCurrentUser() != null) {
            User currentUser = sessionManager.getCurrentUser();
            welcomeLabel.setText("Welcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        }
        
        // Clear button panel first
        buttonPanel.removeAll();
        
        if (sessionManager.isAdmin() || sessionManager.isSuperAdmin()) {
            buttonPanel.add(employeeManagementButton);
            buttonPanel.add(attendanceManagementButton);
            buttonPanel.add(userManagementButton);
        } else if (sessionManager.isManager()) {
            buttonPanel.add(employeeManagementButton);
            buttonPanel.add(attendanceManagementButton);
        } else if (sessionManager.isEmployee()) {
            buttonPanel.add(myAttendanceButton);
            buttonPanel.add(myProfileButton);
        }
        
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }
    
    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            sessionManager.logout();
            dispose();
            new LoginForm();
        }
    }
    
    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Employee Attendance Management System\n" +
            "Version 1.0\n" +
            "University Java Project",
            "About EMS",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    private void setupWindow() {
        setTitle("Employee Attendance Management System - Dashboard");
        setSize(600, 450);
        setLocationRelativeTo(null);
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
        createUIComponents();
    }
}
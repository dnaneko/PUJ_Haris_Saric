package com.harissaricipia.example.gui;

import com.harissaricipia.example.services.UserService;
import com.harissaricipia.example.models.User;
import com.harissaricipia.example.controllers.SessionManager;
import com.harissaricipia.example.utils.DataInitializer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginForm extends JFrame {
    private JPanel mainPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private JButton initDataButton;
    private JLabel titleLabel;
    private JLabel usernameLabel;
    private JLabel passwordLabel;

    private UserService userService;

    public LoginForm() {
        this.userService = new UserService();
        createUIComponents();
        initializeComponents();
        setupEventHandlers();
        setupWindow();
    }

    private void createUIComponents() {
        // Create main panel
        mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        titleLabel = new JLabel("Employee Attendance Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Username
        usernameLabel = new JLabel("Username:");
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(usernameLabel, gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(usernameField, gbc);

        // Password
        passwordLabel = new JLabel("Password:");
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(passwordField, gbc);

        // Buttons
        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(120, 30));
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(loginButton, gbc);

        exitButton = new JButton("Exit");
        exitButton.setPreferredSize(new Dimension(100, 30));
        gbc.gridx = 1;
        mainPanel.add(exitButton, gbc);

        // Initialize data button
        initDataButton = new JButton("Initialize Sample Data");
        initDataButton.setPreferredSize(new Dimension(180, 25));
        initDataButton.setFont(new Font("Arial", Font.PLAIN, 11));
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        mainPanel.add(initDataButton, gbc);
    }

    private void initializeComponents() {
        setContentPane(mainPanel);
    }

    private void setupEventHandlers() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });

        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        initDataButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                initializeData();
            }
        });

        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password.",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User user = userService.authenticate(username, password);

            if (user != null) {
                SessionManager.getInstance().setCurrentUser(user);
                JOptionPane.showMessageDialog(this,
                    "Welcome, " + user.getUsername() + " (" + user.getRole() + ")!",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);

                dispose();
                new MainDashboard();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error connecting to database: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void initializeData() {
        int result = JOptionPane.showConfirmDialog(this,
            "This will create sample data (users, employees, projects, attendance).\n" +
            "This operation may take a few moments. Continue?",
            "Initialize Sample Data",
            JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    initDataButton.setEnabled(false);
                    initDataButton.setText("Initializing...");

                    DataInitializer initializer = new DataInitializer();
                    initializer.initializeData();

                    return null;
                }

                @Override
                protected void done() {
                    initDataButton.setEnabled(true);
                    initDataButton.setText("Initialize Sample Data");
                    JOptionPane.showMessageDialog(LoginForm.this,
                        "Sample data initialized successfully!\n" +
                        "You can now login with:\n" +
                        "Username: admin | Password: admin123",
                        "Data Initialization Complete",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            };
            worker.execute();
        }
    }

    private void setupWindow() {
        setTitle("EMS - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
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
    private void $$$setupUI$$$() {}
}
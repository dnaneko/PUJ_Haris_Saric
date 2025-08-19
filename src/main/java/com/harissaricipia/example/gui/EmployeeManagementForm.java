package com.harissaricipia.example.gui;

import com.harissaricipia.example.services.EmployeeService;
import com.harissaricipia.example.models.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class EmployeeManagementForm extends JFrame {
    private JPanel mainPanel;
    private JTable employeeTable;
    private JScrollPane scrollPane;
    private JPanel buttonPanel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton viewArchivedButton;
    
    private DefaultTableModel tableModel;
    private EmployeeService employeeService;
    
    public EmployeeManagementForm() {
        this.employeeService = new EmployeeService();
        createUIComponents();
        initializeComponents();
        setupEventHandlers();
        loadEmployeeData();
        setupWindow();
    }
    
    private void createUIComponents() {
        // Create main panel
        mainPanel = new JPanel(new BorderLayout());
        
        // Create table
        employeeTable = new JTable();
        scrollPane = new JScrollPane(employeeTable);
        
        // Create button panel
        buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add Employee");
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        refreshButton = new JButton("Refresh");
        viewArchivedButton = new JButton("View Archived");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(viewArchivedButton);
        
        // Add to main panel
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void initializeComponents() {
        setContentPane(mainPanel);
        
        String[] columns = {"ID", "Name", "Email", "Department", "Position", "Hire Date", "Salary", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        employeeTable.setModel(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
    
    private void setupEventHandlers() {
        addButton.addActionListener(e -> showAddEmployeeDialog());
        editButton.addActionListener(e -> editSelectedEmployee());
        deleteButton.addActionListener(e -> deleteSelectedEmployee());
        refreshButton.addActionListener(e -> loadEmployeeData());
        viewArchivedButton.addActionListener(e -> loadArchivedEmployeeData());
        
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = employeeTable.getSelectedRow() >= 0;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
    }
    
    private void loadEmployeeData() {
        tableModel.setRowCount(0);
        try {
            List<Employee> employees = employeeService.findAll();
            
            for (Employee employee : employees) {
                Object[] row = {
                    employee.getEmployeeId(),
                    employee.getFullName(),
                    employee.getEmail(),
                    employee.getDepartment(),
                    employee.getPosition(),
                    employee.getHireDate(),
                    String.format("$%.2f", employee.getSalary()),
                    employee.isActive() ? "Active" : "Inactive"
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading employee data: " + e.getMessage(),
                "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadArchivedEmployeeData() {
        tableModel.setRowCount(0);
        try {
            List<Employee> employees = employeeService.findAllInactive();
            
            for (Employee employee : employees) {
                Object[] row = {
                    employee.getEmployeeId(),
                    employee.getFullName(),
                    employee.getEmail(),
                    employee.getDepartment(),
                    employee.getPosition(),
                    employee.getHireDate(),
                    String.format("$%.2f", employee.getSalary()),
                    employee.isActive() ? "Active" : "Inactive"
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading archived employee data: " + e.getMessage(),
                "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog(this, "Add Employee", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField firstNameField = new JTextField(15);
        JTextField lastNameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JTextField departmentField = new JTextField(15);
        JTextField positionField = new JTextField(15);
        JTextField salaryField = new JTextField(15);
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(firstNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(lastNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        dialog.add(phoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        dialog.add(departmentField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(new JLabel("Position:"), gbc);
        gbc.gridx = 1;
        dialog.add(positionField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        dialog.add(new JLabel("Salary:"), gbc);
        gbc.gridx = 1;
        dialog.add(salaryField, gbc);
        
        JPanel buttonPanelDialog = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                Employee employee = new Employee();
                employee.setFirstName(firstNameField.getText().trim());
                employee.setLastName(lastNameField.getText().trim());
                employee.setEmail(emailField.getText().trim());
                employee.setPhoneNumber(phoneField.getText().trim());
                employee.setDepartment(departmentField.getText().trim());
                employee.setPosition(positionField.getText().trim());
                employee.setSalary(Double.parseDouble(salaryField.getText().trim()));
                employee.setHireDate(LocalDate.now());
                employee.setActive(true);
                
                employeeService.createEmployee(employee);
                dialog.dispose();
                loadEmployeeData();
                JOptionPane.showMessageDialog(this, "Employee added successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error adding employee: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanelDialog.add(saveButton);
        buttonPanelDialog.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        dialog.add(buttonPanelDialog, gbc);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void editSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String employeeId = (String) tableModel.getValueAt(selectedRow, 0);
        Employee employee = employeeService.findById(employeeId);
        
        if (employee != null) {
            showEditEmployeeDialog(employee);
        }
    }
    
    private void showEditEmployeeDialog(Employee employee) {
        JDialog dialog = new JDialog(this, "Edit Employee", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField firstNameField = new JTextField(employee.getFirstName(), 15);
        JTextField lastNameField = new JTextField(employee.getLastName(), 15);
        JTextField emailField = new JTextField(employee.getEmail(), 15);
        JTextField phoneField = new JTextField(employee.getPhoneNumber(), 15);
        JTextField departmentField = new JTextField(employee.getDepartment(), 15);
        JTextField positionField = new JTextField(employee.getPosition(), 15);
        JTextField salaryField = new JTextField(String.valueOf(employee.getSalary()), 15);
        JCheckBox activeCheckBox = new JCheckBox("Active", employee.isActive());
        
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(firstNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1;
        dialog.add(lastNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        dialog.add(phoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        dialog.add(departmentField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(new JLabel("Position:"), gbc);
        gbc.gridx = 1;
        dialog.add(positionField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        dialog.add(new JLabel("Salary:"), gbc);
        gbc.gridx = 1;
        dialog.add(salaryField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        dialog.add(activeCheckBox, gbc);
        
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                employee.setFirstName(firstNameField.getText().trim());
                employee.setLastName(lastNameField.getText().trim());
                employee.setEmail(emailField.getText().trim());
                employee.setPhoneNumber(phoneField.getText().trim());
                employee.setDepartment(departmentField.getText().trim());
                employee.setPosition(positionField.getText().trim());
                employee.setSalary(Double.parseDouble(salaryField.getText().trim()));
                employee.setActive(activeCheckBox.isSelected());
                
                employeeService.updateEmployee(employee);
                dialog.dispose();
                loadEmployeeData();
                JOptionPane.showMessageDialog(this, "Employee updated successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error updating employee: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void deleteSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow < 0) return;
        
        String employeeId = (String) tableModel.getValueAt(selectedRow, 0);
        
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this employee?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (result == JOptionPane.YES_OPTION) {
            try {
                employeeService.permanentlyDeleteEmployee(employeeId);
                loadEmployeeData();
                JOptionPane.showMessageDialog(this, "Employee deleted successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting employee: " + e.getMessage());
            }
        }
    }
    
    private void setupWindow() {
        setTitle("Employee Management");
        setSize(800, 600);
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
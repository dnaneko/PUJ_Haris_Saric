package com.harissaricipia.example.gui;

import com.harissaricipia.example.services.AttendanceService;
import com.harissaricipia.example.services.EmployeeService;
import com.harissaricipia.example.models.Attendance;
import com.harissaricipia.example.models.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceManagementForm extends JFrame {
    private JPanel mainPanel;
    private JPanel topPanel;
    private JTable attendanceTable;
    private JScrollPane scrollPane;
    private JPanel controlPanel;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton checkInButton;
    private JButton checkOutButton;
    private JComboBox<Employee> employeeComboBox;
    private JTextField dateField;
    private JComboBox<Attendance.AttendanceStatus> statusComboBox;
    private JButton searchButton;
    private JButton viewArchivedButton;

    private DefaultTableModel tableModel;
    private AttendanceService attendanceService;
    private EmployeeService employeeService;

    // Time formatter for HH:mm format
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public AttendanceManagementForm() {
        this.attendanceService = new AttendanceService();
        this.employeeService = new EmployeeService();
        createUIComponents();
        initializeComponents();
        setupEventHandlers();
        loadEmployees();
        ensureTodayAttendanceRecords();
        loadAttendanceData();
        setupWindow();
    }

    private void createUIComponents() {
        mainPanel = new JPanel(new BorderLayout());

        // Top filter panel
        topPanel = new JPanel(new FlowLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Filters"));
        topPanel.add(new JLabel("Employee:"));
        employeeComboBox = new JComboBox<>();
        topPanel.add(employeeComboBox);
        topPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        dateField = new JTextField(10);
        topPanel.add(dateField);
        topPanel.add(new JLabel("Status:"));
        statusComboBox = new JComboBox<>();
        topPanel.add(statusComboBox);
        searchButton = new JButton("Search");
        topPanel.add(searchButton);

        // Table and scroll pane
        attendanceTable = new JTable();
        scrollPane = new JScrollPane(attendanceTable);

        // Control buttons panel
        controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        editButton = new JButton("Edit");
        deleteButton = new JButton("Delete");
        refreshButton = new JButton("Refresh");
        checkInButton = new JButton("Check In");
        checkOutButton = new JButton("Check Out");
        controlPanel.add(editButton);
        controlPanel.add(deleteButton);
        controlPanel.add(refreshButton);
        controlPanel.add(checkInButton);
        controlPanel.add(checkOutButton);

        // Assemble main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
    }

    private void initializeComponents() {
        setContentPane(mainPanel);

        // Initialize table model
        String[] columns = {"ID", "Employee", "Date", "Check In", "Check Out", "Status", "Hours", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable.setModel(tableModel);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Set current date
        dateField.setText(LocalDate.now().toString());

        // Initialize status combo box with an "All Statuses" option
        statusComboBox.removeAllItems();
        statusComboBox.addItem(null); // Add a null item to represent "All"
        for (Attendance.AttendanceStatus status : Attendance.AttendanceStatus.values()) {
            statusComboBox.addItem(status);
        }

        // Add a renderer to display "All Statuses" for the null item
        statusComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("All Statuses");
                }
                return this;
            }
        });
        
        // Initialize viewArchivedButton
        viewArchivedButton = new JButton("View Archived");
        
        // Add viewArchivedButton to control panel if it exists
        if (controlPanel != null) {
            controlPanel.add(viewArchivedButton);
        }
    }

    private void setupEventHandlers() {
        editButton.addActionListener(e -> editSelectedAttendance());
        deleteButton.addActionListener(e -> deleteSelectedAttendance());
        refreshButton.addActionListener(e -> loadAttendanceData());
        checkInButton.addActionListener(e -> performCheckIn());
        checkOutButton.addActionListener(e -> performCheckOut());
        searchButton.addActionListener(e -> searchAttendance());
        viewArchivedButton.addActionListener(e -> loadArchivedAttendanceData());

        attendanceTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = attendanceTable.getSelectedRow() >= 0;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
            checkInButton.setEnabled(hasSelection);
            checkOutButton.setEnabled(hasSelection);
        });

        // Initially disable buttons until selection
        checkInButton.setEnabled(false);
        checkOutButton.setEnabled(false);
    }

    private void loadEmployees() {
        employeeComboBox.removeAllItems();
        employeeComboBox.addItem(null);

        List<Employee> employees = employeeService.findAllActive();
        for (Employee employee : employees) {
            employeeComboBox.addItem(employee);
        }

        employeeComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Employee) {
                    Employee emp = (Employee) value;
                    setText(emp.getFullName() + " (" + emp.getDepartment() + ")");
                } else if (value == null) {
                    setText("All Employees");
                }
                return this;
            }
        });
    }

    private void loadAttendanceData() {
        tableModel.setRowCount(0);
        try {
            List<Attendance> attendanceList = attendanceService.findAll();

            for (Attendance attendance : attendanceList) {
                Employee employee = employeeService.findById(attendance.getEmployeeId());
                String employeeName = employee != null ? employee.getFullName() : "Unknown";

                Object[] row = {
                    attendance.getAttendanceId(),
                    employeeName,
                    attendance.getDate().toString(),
                    attendance.getCheckInTime() != null ? attendance.getCheckInTime().format(TIME_FORMATTER) : "",
                    attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().format(TIME_FORMATTER) : "",
                    attendance.getStatus(),
                    String.format("%.2f", attendance.getHoursWorked()),
                    attendance.getNotes() != null ? attendance.getNotes() : ""
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading attendance data: " + e.getMessage(),
                "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadArchivedAttendanceData() {
        tableModel.setRowCount(0);
        try {
            List<Attendance> attendanceList = attendanceService.findArchivedAttendance();
            
            for (Attendance attendance : attendanceList) {
                Employee employee = employeeService.findById(attendance.getEmployeeId());
                String employeeName = employee != null ? employee.getFullName() : "Unknown";
                
                Object[] row = {
                    attendance.getAttendanceId(),
                    employeeName,
                    attendance.getDate().toString(),
                    attendance.getCheckInTime() != null ? attendance.getCheckInTime().format(TIME_FORMATTER) : "",
                    attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().format(TIME_FORMATTER) : "",
                    attendance.getStatus(),
                    String.format("%.2f", attendance.getHoursWorked()),
                    attendance.getNotes() != null ? attendance.getNotes() : ""
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading archived attendance data: " + e.getMessage(),
                "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchAttendance() {
        tableModel.setRowCount(0);
        List<Attendance> initialResults;

        Employee selectedEmployee = (Employee) employeeComboBox.getSelectedItem();
        String dateText = dateField.getText().trim();
        Attendance.AttendanceStatus selectedStatus = (Attendance.AttendanceStatus) statusComboBox.getSelectedItem();

        try {
            // Step 1: Fetch initial list based on Employee and Date
            if (selectedEmployee != null && !dateText.isEmpty()) {
                LocalDate date = LocalDate.parse(dateText);
                if (!date.isAfter(LocalDate.now())) {
                    ensureAttendanceRecordsForDate(date);
                }
                Attendance attendance = attendanceService.findByEmployeeAndDate(selectedEmployee.getEmployeeId(), date);
                initialResults = (attendance != null) ? List.of(attendance) : List.of();
            } else if (selectedEmployee != null) {
                initialResults = attendanceService.findByEmployeeId(selectedEmployee.getEmployeeId());
            } else if (!dateText.isEmpty()) {
                LocalDate date = LocalDate.parse(dateText);
                if (!date.isAfter(LocalDate.now())) {
                    ensureAttendanceRecordsForDate(date);
                }
                initialResults = attendanceService.findByDate(date);
            } else {
                ensureTodayAttendanceRecords();
                initialResults = attendanceService.findAll();
            }

            // Step 2: Filter the results by status if a specific status is selected
            List<Attendance> finalResults;
            if (selectedStatus != null) {
                finalResults = new ArrayList<>();
                for (Attendance attendance : initialResults) {
                    if (attendance.getStatus() == selectedStatus) {
                        finalResults.add(attendance);
                    }
                }
            } else {
                finalResults = initialResults; // No status filter needed
            }

            // Step 3: Populate the table with the final filtered list
            for (Attendance attendance : finalResults) {
                Employee employee = employeeService.findById(attendance.getEmployeeId());
                String employeeName = (employee != null) ? employee.getFullName() : "Unknown";

                Object[] row = {
                        attendance.getAttendanceId(),
                        employeeName,
                        attendance.getDate().toString(),
                        attendance.getCheckInTime() != null ? attendance.getCheckInTime().format(TIME_FORMATTER) : "",
                        attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().format(TIME_FORMATTER) : "",
                        attendance.getStatus(),
                        String.format("%.2f", attendance.getHoursWorked()),
                        attendance.getNotes() != null ? attendance.getNotes() : ""
                };
                tableModel.addRow(row);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.",
                    "Search Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error searching attendance: " + e.getMessage(),
                    "Search Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performCheckIn() {
        int selectedRow = attendanceTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an attendance record from the table.");
            return;
        }

        try {
            String attendanceId = (String) tableModel.getValueAt(selectedRow, 0);
            Attendance attendance = attendanceService.findById(attendanceId);

            if (attendance == null) {
                JOptionPane.showMessageDialog(this, "Attendance record not found.");
                return;
            }

            if (attendance.getCheckInTime() != null) {
                int result = JOptionPane.showConfirmDialog(this,
                    "This employee has already checked in at " + attendance.getCheckInTime().format(TIME_FORMATTER) +
                    ". Do you want to update the check-in time?",
                    "Update Check-In", JOptionPane.YES_NO_OPTION);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            attendance.markCheckIn();
            attendanceService.updateAttendance(attendance);

            loadAttendanceData();
            String employeeName = (String) tableModel.getValueAt(selectedRow, 1);
            JOptionPane.showMessageDialog(this, employeeName + " checked in successfully at " +
                LocalTime.now().format(TIME_FORMATTER));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error during check-in: " + e.getMessage());
        }
    }

    private void performCheckOut() {
        int selectedRow = attendanceTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an attendance record from the table.");
            return;
        }

        try {
            String attendanceId = (String) tableModel.getValueAt(selectedRow, 0);
            Attendance attendance = attendanceService.findById(attendanceId);

            if (attendance == null) {
                JOptionPane.showMessageDialog(this, "Attendance record not found.");
                return;
            }

            if (attendance.getCheckInTime() == null) {
                JOptionPane.showMessageDialog(this, "This employee must check in first before checking out.");
                return;
            }

            if (attendance.getCheckOutTime() != null) {
                int result = JOptionPane.showConfirmDialog(this,
                    "This employee has already checked out at " + attendance.getCheckOutTime().format(TIME_FORMATTER) +
                    ". Do you want to update the check-out time?",
                    "Update Check-Out", JOptionPane.YES_NO_OPTION);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            attendance.markCheckOut();
            attendanceService.updateAttendance(attendance);

            loadAttendanceData();
            String employeeName = (String) tableModel.getValueAt(selectedRow, 1);
            JOptionPane.showMessageDialog(this, employeeName + " checked out successfully at " +
                LocalTime.now().format(TIME_FORMATTER) + "\nHours worked: " +
                String.format("%.2f", attendance.getHoursWorked()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error during check-out: " + e.getMessage());
        }
    }

    private void editSelectedAttendance() {
        int selectedRow = attendanceTable.getSelectedRow();
        if (selectedRow < 0) return;

        String attendanceId = (String) tableModel.getValueAt(selectedRow, 0);
        Attendance attendance = attendanceService.findById(attendanceId);

        if (attendance != null) {
            showEditAttendanceDialog(attendance);
        }
    }

    private void showEditAttendanceDialog(Attendance attendance) {
        JDialog dialog = new JDialog(this, "Edit Attendance", true);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        Employee employee = employeeService.findById(attendance.getEmployeeId());
        JLabel employeeLabel = new JLabel(employee != null ? employee.getFullName() : "Unknown");

        JTextField dateField = new JTextField(attendance.getDate().toString(), 15);
        JTextField checkInField = new JTextField(
            attendance.getCheckInTime() != null ? attendance.getCheckInTime().format(TIME_FORMATTER) : "", 10);
        JTextField checkOutField = new JTextField(
            attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().format(TIME_FORMATTER) : "", 10);
        JComboBox<Attendance.AttendanceStatus> statusField = new JComboBox<>(Attendance.AttendanceStatus.values());
        statusField.setSelectedItem(attendance.getStatus());
        JTextField notesField = new JTextField(attendance.getNotes() != null ? attendance.getNotes() : "", 20);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Employee:"), gbc);
        gbc.gridx = 1;
        dialog.add(employeeLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Date:"), gbc);
        gbc.gridx = 1;
        dialog.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(new JLabel("Check In:"), gbc);
        gbc.gridx = 1;
        dialog.add(checkInField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Check Out:"), gbc);
        gbc.gridx = 1;
        dialog.add(checkOutField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        dialog.add(statusField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        dialog.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        dialog.add(notesField, gbc);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            try {
                attendance.setDate(LocalDate.parse(dateField.getText()));

                if (!checkInField.getText().trim().isEmpty()) {
                    attendance.setCheckInTime(LocalTime.parse(checkInField.getText()));
                }
                if (!checkOutField.getText().trim().isEmpty()) {
                    attendance.setCheckOutTime(LocalTime.parse(checkOutField.getText()));
                }

                attendance.setStatus((Attendance.AttendanceStatus) statusField.getSelectedItem());
                attendance.setNotes(notesField.getText());

                attendanceService.updateAttendance(attendance);
                dialog.dispose();
                loadAttendanceData();
                JOptionPane.showMessageDialog(this, "Attendance record updated successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error updating attendance: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        dialog.add(buttonPanel, gbc);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteSelectedAttendance() {
        int selectedRow = attendanceTable.getSelectedRow();
        if (selectedRow < 0) return;

        String attendanceId = (String) tableModel.getValueAt(selectedRow, 0);

        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this attendance record?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            try {
                attendanceService.deleteAttendance(attendanceId);
                loadAttendanceData();
                JOptionPane.showMessageDialog(this, "Attendance record deleted successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error deleting attendance: " + e.getMessage());
            }
        }
    }

    private void ensureTodayAttendanceRecords() {
        ensureAttendanceRecordsForDate(LocalDate.now());
    }

    private void ensureAttendanceRecordsForDate(LocalDate date) {
        try {
            List<Employee> allEmployees = employeeService.findAllActive();

            for (Employee employee : allEmployees) {
                Attendance existing = attendanceService.findByEmployeeAndDate(
                    employee.getEmployeeId(), date);

                if (existing == null) {
                    // Create a new attendance record with ABSENT status
                    Attendance attendance = new Attendance();
                    attendance.setEmployeeId(employee.getEmployeeId());
                    attendance.setDate(date);
                    attendance.setStatus(Attendance.AttendanceStatus.ABSENT);
                    attendance.setNotes("Auto-generated for " + date);
                    attendanceService.createAttendance(attendance);
                }
            }
        } catch (Exception e) {
            System.err.println("Error creating attendance records for " + date + ": " + e.getMessage());
        }
    }

    private void setupWindow() {
        setTitle("Attendance Management");
        setSize(900, 600);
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
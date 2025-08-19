package com.harissaricipia.example.gui;

import com.harissaricipia.example.controllers.SessionManager;
import com.harissaricipia.example.services.AttendanceService;
import com.harissaricipia.example.services.EmployeeService;
import com.harissaricipia.example.models.Attendance;
import com.harissaricipia.example.models.Employee;
import com.harissaricipia.example.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyAttendanceForm extends JFrame {
    private JPanel mainPanel;
    private JPanel topPanel;
    private JPanel summaryPanel;
    private JTable attendanceTable;
    private JScrollPane scrollPane;
    private JPanel buttonPanel;
    
    // Filter controls
    private JComboBox<String> monthComboBox;
    private JComboBox<Integer> yearComboBox;
    private JButton filterButton;
    private JButton todayButton;
    private JButton checkInButton;
    private JButton checkOutButton;
    private JButton refreshButton;
    
    // Summary labels
    private JLabel totalDaysLabel;
    private JLabel presentDaysLabel;
    private JLabel absentDaysLabel;
    private JLabel totalHoursLabel;
    private JLabel avgHoursLabel;
    
    private DefaultTableModel tableModel;
    private SessionManager sessionManager;
    private AttendanceService attendanceService;
    private EmployeeService employeeService;
    private User currentUser;
    private Employee currentEmployee;
    
    // Time formatter for HH:mm format
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    public MyAttendanceForm() {
        this.sessionManager = SessionManager.getInstance();
        this.attendanceService = new AttendanceService();
        this.employeeService = new EmployeeService();
        this.currentUser = sessionManager.getCurrentUser();

        createUIComponents();
        initializeComponents();
        findCurrentEmployee();
        setupEventHandlers();
        loadCurrentMonthAttendance();
        setupWindow();
    }
    
    private void createUIComponents() {
        mainPanel = new JPanel(new BorderLayout());
        
        topPanel = new JPanel(new FlowLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Attendance Control"));
        
        topPanel.add(new JLabel("Month:"));
        monthComboBox = new JComboBox<>(new String[]{
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        });
        monthComboBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        topPanel.add(monthComboBox);
        
        topPanel.add(new JLabel("Year:"));
        yearComboBox = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int year = currentYear - 2; year <= currentYear + 1; year++) {
            yearComboBox.addItem(year);
        }
        yearComboBox.setSelectedItem(currentYear);
        topPanel.add(yearComboBox);
        
        filterButton = new JButton("Filter");
        topPanel.add(filterButton);
        
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        
        todayButton = new JButton("Today's Status");
        checkInButton = new JButton("Check In");
        checkOutButton = new JButton("Check Out");
        refreshButton = new JButton("Refresh");
        
        topPanel.add(todayButton);
        topPanel.add(checkInButton);
        topPanel.add(checkOutButton);
        topPanel.add(refreshButton);
        
        summaryPanel = new JPanel(new GridLayout(1, 5, 10, 5));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Monthly Summary"));
        
        totalDaysLabel = new JLabel("Total Days: 0", SwingConstants.CENTER);
        presentDaysLabel = new JLabel("Present: 0", SwingConstants.CENTER);
        absentDaysLabel = new JLabel("Absent: 0", SwingConstants.CENTER);
        totalHoursLabel = new JLabel("Total Hours: 0.0", SwingConstants.CENTER);
        avgHoursLabel = new JLabel("Avg Hours: 0.0", SwingConstants.CENTER);
        
        summaryPanel.add(totalDaysLabel);
        summaryPanel.add(presentDaysLabel);
        summaryPanel.add(absentDaysLabel);
        summaryPanel.add(totalHoursLabel);
        summaryPanel.add(avgHoursLabel);
        
        attendanceTable = new JTable();
        scrollPane = new JScrollPane(attendanceTable);
        
        buttonPanel = new JPanel(new FlowLayout());
        
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(topPanel, BorderLayout.NORTH);
        topContainer.add(summaryPanel, BorderLayout.SOUTH);
        
        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
    }
    
    private void initializeComponents() {
        setContentPane(mainPanel);
        
        String[] columns = {"Date", "Day", "Check In", "Check Out", "Hours", "Status", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        attendanceTable.setModel(tableModel);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths
        attendanceTable.getColumnModel().getColumn(0).setPreferredWidth(100);  // Date
        attendanceTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // Day
        attendanceTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // Check In
        attendanceTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // Check Out
        attendanceTable.getColumnModel().getColumn(4).setPreferredWidth(60);   // Hours
        attendanceTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // Status
        attendanceTable.getColumnModel().getColumn(6).setPreferredWidth(150);  // Notes
    }
    
    private void findCurrentEmployee() {
        try {
            if (currentUser != null && currentUser.getEmail() != null) {
                currentEmployee = employeeService.findByEmail(currentUser.getEmail());
                if (currentEmployee == null) {
                    // Try with auto-generated email
                    currentEmployee = employeeService.findByEmail(currentUser.getUsername() + "@company.com");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error finding employee record: " + e.getMessage());
        }
    }
    
    private void setupEventHandlers() {
        filterButton.addActionListener(e -> loadAttendanceByMonth());
        
        todayButton.addActionListener(e -> showTodayStatus());
        
        checkInButton.addActionListener(e -> performCheckIn());
        
        checkOutButton.addActionListener(e -> performCheckOut());
        
        refreshButton.addActionListener(e -> loadAttendanceByMonth());
    }
    
    private void loadCurrentMonthAttendance() {
        loadAttendanceByMonth();
    }
    
    private void loadAttendanceByMonth() {
        if (currentEmployee == null) {
            JOptionPane.showMessageDialog(this, "Employee record not found. Cannot load attendance data.");
            return;
        }
        
        tableModel.setRowCount(0);
        
        try {
            int selectedMonth = monthComboBox.getSelectedIndex() + 1;
            int selectedYear = (Integer) yearComboBox.getSelectedItem();
            
            YearMonth yearMonth = YearMonth.of(selectedYear, selectedMonth);
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            
            // Get all attendance for the employee and filter by date range
            List<Attendance> allAttendance = attendanceService.findByEmployeeId(currentEmployee.getEmployeeId());
            List<Attendance> attendanceList = new java.util.ArrayList<>();
            
            for (Attendance att : allAttendance) {
                if ((att.getDate().isEqual(startDate) || att.getDate().isAfter(startDate)) &&
                    (att.getDate().isEqual(endDate) || att.getDate().isBefore(endDate))) {
                    attendanceList.add(att);
                }
            }
            
            // Calculate summary
            int totalDays = yearMonth.lengthOfMonth();
            int presentDays = 0;
            double totalHours = 0.0;
            
            for (Attendance attendance : attendanceList) {
                LocalDate date = attendance.getDate();
                String dayOfWeek = date.getDayOfWeek().toString();
                String checkIn = attendance.getCheckInTime() != null ? 
                    attendance.getCheckInTime().format(TIME_FORMATTER) : "";
                String checkOut = attendance.getCheckOutTime() != null ? 
                    attendance.getCheckOutTime().format(TIME_FORMATTER) : "";
                double hours = attendance.getHoursWorked();
                String status = attendance.getStatus().toString();
                String notes = attendance.getNotes() != null ? attendance.getNotes() : "";
                
                Object[] row = {
                    date.toString(),
                    dayOfWeek.substring(0, 3), // First 3 letters
                    checkIn,
                    checkOut,
                    String.format("%.2f", hours),
                    status,
                    notes
                };
                tableModel.addRow(row);
                
                if (attendance.getStatus() == Attendance.AttendanceStatus.PRESENT || 
                    attendance.getStatus() == Attendance.AttendanceStatus.LATE) {
                    presentDays++;
                }
                totalHours += hours;
            }
            
            // Update summary
            int absentDays = totalDays - presentDays;
            double avgHours = presentDays > 0 ? totalHours / presentDays : 0.0;
            
            totalDaysLabel.setText("Total Days: " + totalDays);
            presentDaysLabel.setText("Present: " + presentDays);
            absentDaysLabel.setText("Absent: " + absentDays);
            totalHoursLabel.setText("Total Hours: " + String.format("%.1f", totalHours));
            avgHoursLabel.setText("Avg Hours: " + String.format("%.1f", avgHours));
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading attendance data: " + e.getMessage());
        }
    }
    
    private void showTodayStatus() {
        if (currentEmployee == null) {
            JOptionPane.showMessageDialog(this, "Employee record not found.");
            return;
        }
        
        try {
            LocalDate today = LocalDate.now();
            Attendance todayAttendance = attendanceService.findByEmployeeAndDate(
                currentEmployee.getEmployeeId(), today);
            
            if (todayAttendance != null) {
                StringBuilder status = new StringBuilder();
                status.append("Today's Status (").append(today).append("):\n\n");
                status.append("Status: ").append(todayAttendance.getStatus()).append("\n");
                
                if (todayAttendance.getCheckInTime() != null) {
                    status.append("Check In: ").append(todayAttendance.getCheckInTime().format(TIME_FORMATTER)).append("\n");
                }
                if (todayAttendance.getCheckOutTime() != null) {
                    status.append("Check Out: ").append(todayAttendance.getCheckOutTime().format(TIME_FORMATTER)).append("\n");
                    status.append("Hours Worked: ").append(String.format("%.2f", todayAttendance.getHoursWorked()));
                } else if (todayAttendance.getCheckInTime() != null) {
                    status.append("Currently checked in - no check out yet");
                }
                
                if (todayAttendance.getNotes() != null && !todayAttendance.getNotes().trim().isEmpty()) {
                    status.append("\nNotes: ").append(todayAttendance.getNotes());
                }
                
                JOptionPane.showMessageDialog(this, status.toString(), "Today's Status", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No attendance record found for today (" + today + ")", 
                    "Today's Status", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error retrieving today's status: " + e.getMessage());
        }
    }
    
    private void performCheckIn() {
        if (currentEmployee == null) {
            JOptionPane.showMessageDialog(this, "Employee record not found.");
            return;
        }
        
        try {
            LocalDate today = LocalDate.now();
            Attendance existing = attendanceService.findByEmployeeAndDate(currentEmployee.getEmployeeId(), today);
            
            if (existing != null && existing.getCheckInTime() != null) {
                JOptionPane.showMessageDialog(this, "You have already checked in today at " + 
                    existing.getCheckInTime().format(TIME_FORMATTER));
                return;
            }
            
            if (existing != null) {
                existing.markCheckIn();
                attendanceService.updateAttendance(existing);
            } else {
                Attendance attendance = new Attendance();
                attendance.setEmployeeId(currentEmployee.getEmployeeId());
                attendance.setDate(today);
                attendance.markCheckIn();
                attendanceService.createAttendance(attendance);
            }
            
            JOptionPane.showMessageDialog(this, "Checked in successfully at " + LocalTime.now().format(TIME_FORMATTER));
            loadAttendanceByMonth();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error performing check-in: " + e.getMessage());
        }
    }
    
    private void performCheckOut() {
        if (currentEmployee == null) {
            JOptionPane.showMessageDialog(this, "Employee record not found.");
            return;
        }
        
        try {
            LocalDate today = LocalDate.now();
            Attendance existing = attendanceService.findByEmployeeAndDate(currentEmployee.getEmployeeId(), today);
            
            if (existing == null || existing.getCheckInTime() == null) {
                JOptionPane.showMessageDialog(this, "You must check in first before checking out.");
                return;
            }
            
            if (existing.getCheckOutTime() != null) {
                JOptionPane.showMessageDialog(this, "You have already checked out today at " + 
                    existing.getCheckOutTime().format(TIME_FORMATTER));
                return;
            }
            
            existing.markCheckOut();
            attendanceService.updateAttendance(existing);
            
            JOptionPane.showMessageDialog(this, "Checked out successfully at " + LocalTime.now().format(TIME_FORMATTER) + 
                "\nHours worked: " + String.format("%.2f", existing.getHoursWorked()));
            loadAttendanceByMonth();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error performing check-out: " + e.getMessage());
        }
    }
    
    private void setupWindow() {
        setTitle("My Attendance - " + (currentUser != null ? currentUser.getUsername() : "Unknown"));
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
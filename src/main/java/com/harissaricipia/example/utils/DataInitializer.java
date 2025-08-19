package com.harissaricipia.example.utils;

import com.harissaricipia.example.models.*;
import com.harissaricipia.example.services.AttendanceService;
import com.harissaricipia.example.services.EmployeeService;
import com.harissaricipia.example.services.ProjectService;
import com.harissaricipia.example.services.UserService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataInitializer {
    private EmployeeService employeeService;
    private UserService userService;
    private AttendanceService attendanceService;
    private ProjectService projectService;
    private Random random;
    
    public DataInitializer() {
        this.employeeService = new EmployeeService();
        this.userService = new UserService();
        this.attendanceService = new AttendanceService();
        this.projectService = new ProjectService();
        this.random = new Random();
    }
    
    public void initializeData() throws Exception {
        System.out.println("Starting data initialization...");
        
        createDefaultUsers();
        List<String> employeeIds = createEmployees();
        createProjects(employeeIds);
        createAttendanceRecords(employeeIds);
        
        System.out.println("Data initialization completed!");
    }
    
    private void createDefaultUsers() throws Exception {
        User superAdmin = new User("superadmin", "admin123", "superadmin@company.com", User.UserRole.SUPER_ADMIN);
        User admin = new User("admin", "admin123", "admin@company.com", User.UserRole.ADMIN);
        User manager = new User("manager", "manager123", "manager@company.com", User.UserRole.MANAGER);
        User employee = new User("employee", "emp123", "employee@company.com", User.UserRole.EMPLOYEE);
        
        userService.createUser(superAdmin);
        userService.createUser(admin);
        userService.createUser(manager);
        userService.createUser(employee);
        
        System.out.println("Default users created");
    }
    
    private List<String> createEmployees() throws Exception {
        List<String> employeeIds = new ArrayList<>();
        String[] departments = {"IT", "HR", "Finance", "Marketing", "Operations"};
        String[] positions = {"Developer", "Analyst", "Manager", "Specialist", "Coordinator"};
        String[] firstNames = {"John", "Jane", "Michael", "Sarah", "David", "Lisa", "Robert", "Emily", "James", "Maria", 
                              "William", "Jennifer", "Richard", "Amanda", "Thomas", "Jessica", "Daniel", "Ashley", "Mark", "Melissa"};
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Rodriguez", "Martinez",
                             "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson", "Thomas", "Taylor", "Moore", "Jackson", "Martin"};
        
        for (int i = 0; i < 20; i++) {
            Employee employee = new Employee();
            employee.setFirstName(firstNames[i]);
            employee.setLastName(lastNames[i]);
            employee.setEmail(firstNames[i].toLowerCase() + "." + lastNames[i].toLowerCase() + "@company.com");
            employee.setPhoneNumber("555-" + String.format("%04d", 1000 + i));
            employee.setDepartment(departments[random.nextInt(departments.length)]);
            employee.setPosition(positions[random.nextInt(positions.length)]);
            employee.setHireDate(LocalDate.now().minusDays(random.nextInt(1000)));
            employee.setSalary(40000 + random.nextInt(60000));
            employee.setActive(true);
            
            String employeeId = employeeService.createEmployee(employee);
            if (employeeId != null) {
                employeeIds.add(employeeId);
            }
        }
        
        System.out.println("Created " + employeeIds.size() + " employees");
        return employeeIds;
    }
    
    private void createProjects(List<String> employeeIds) throws Exception {
        String[] projectNames = {
            "Website Redesign", "Mobile App Development", "Database Migration",
            "Cloud Infrastructure Setup", "Security Audit", "Customer Portal",
            "API Integration", "Data Analytics Platform", "E-commerce Enhancement",
            "Internal Communication Tool", "Performance Optimization", "Backup System"
        };
        
        String[] descriptions = {
            "Complete redesign of company website with modern UI/UX",
            "Development of cross-platform mobile application",
            "Migration from legacy database to modern solution",
            "Setup of cloud infrastructure for scalability",
            "Comprehensive security audit and vulnerability assessment",
            "Development of customer self-service portal",
            "Integration of third-party APIs for enhanced functionality",
            "Implementation of data analytics and reporting platform",
            "Enhancement of existing e-commerce capabilities",
            "Development of internal team communication tool",
            "Optimization of application performance and response times",
            "Implementation of robust backup and disaster recovery system"
        };
        
        String[] statuses = {"PLANNING", "ACTIVE", "COMPLETED", "CANCELLED"};
        double[] budgets = {50000, 75000, 100000, 125000, 150000, 200000};
        
        int projectsCreated = 0;
        
        for (int i = 0; i < 12 && i < projectNames.length; i++) {
            Project project = new Project();
            project.setProjectName(projectNames[i]);
            project.setDescription(descriptions[i]);
            project.setStartDate(LocalDate.now().minusDays(random.nextInt(180)));
            project.setEndDate(LocalDate.now().plusDays(90 + random.nextInt(180)));
            project.setBudget(budgets[random.nextInt(budgets.length)]);
            project.setStatus(statuses[random.nextInt(statuses.length)]);
            project.setActive(true);
            
            // Assign random employees to each project (1-5 employees)
            int numEmployees = 1 + random.nextInt(5);
            for (int j = 0; j < numEmployees; j++) {
                if (!employeeIds.isEmpty()) {
                    String employeeId = employeeIds.get(random.nextInt(employeeIds.size()));
                    project.addEmployee(employeeId);
                }
            }
            
            if (projectService.createProject(project) != null) {
                projectsCreated++;
            }
        }
        
        System.out.println("Created " + projectsCreated + " projects");
    }

    private void createAttendanceRecords(List<String> employeeIds) throws Exception {
        int recordsCreated = 0;
        LocalDate startDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now();
        
        for (String employeeId : employeeIds) {
            LocalDate currentDate = startDate;
            while (!currentDate.isAfter(endDate)) {
                if (currentDate.getDayOfWeek().getValue() <= 5) {
                    Attendance attendance = new Attendance();
                    attendance.setEmployeeId(employeeId);
                    attendance.setDate(currentDate);
                    
                    if (random.nextDouble() < 0.9) {
                        attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
                        attendance.setCheckInTime(LocalTime.of(8 + random.nextInt(2), random.nextInt(60)));
                        attendance.setCheckOutTime(LocalTime.of(16 + random.nextInt(3), random.nextInt(60)));
                    } else {
                        Attendance.AttendanceStatus[] statuses = {
                            Attendance.AttendanceStatus.ABSENT,
                            Attendance.AttendanceStatus.SICK_LEAVE,
                            Attendance.AttendanceStatus.VACATION
                        };
                        attendance.setStatus(statuses[random.nextInt(statuses.length)]);
                    }
                    
                    if (attendanceService.createAttendance(attendance) != null) {
                        recordsCreated++;
                    }
                }
                currentDate = currentDate.plusDays(1);
            }
        }
        
        System.out.println("Created " + recordsCreated + " attendance records");
    }
}
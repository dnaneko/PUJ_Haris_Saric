package com.harissaricipia.example.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Project {
    private String projectId;
    private String projectName;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status; // e.g., "PLANNING", "ACTIVE", "COMPLETED", "CANCELLED"
    private List<String> assignedEmployees; // List of employee IDs
    private double budget;
    private boolean isActive;
    
    public Project() {
        this.assignedEmployees = new ArrayList<>();
        this.isActive = true;
    }
    
    public Project(String projectName, String description, LocalDate startDate, LocalDate endDate, double budget) {
        this.projectName = projectName;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.status = "PLANNING";
        this.assignedEmployees = new ArrayList<>();
        this.isActive = true;
    }
    
    // Getters and Setters
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<String> getAssignedEmployees() {
        return assignedEmployees;
    }
    
    public void setAssignedEmployees(List<String> assignedEmployees) {
        this.assignedEmployees = assignedEmployees;
    }
    
    public void addEmployee(String employeeId) {
        if (!this.assignedEmployees.contains(employeeId)) {
            this.assignedEmployees.add(employeeId);
        }
    }
    
    public void removeEmployee(String employeeId) {
        this.assignedEmployees.remove(employeeId);
    }
    
    public double getBudget() {
        return budget;
    }
    
    public void setBudget(double budget) {
        this.budget = budget;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    @Override
    public String toString() {
        return "Project{" +
                "projectId='" + projectId + '\'' +
                ", projectName='" + projectName + '\'' +
                ", description='" + description + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status='" + status + '\'' +
                ", assignedEmployees=" + assignedEmployees +
                ", budget=" + budget +
                ", isActive=" + isActive +
                '}';
    }
}
package com.harissaricipia.example.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Attendance {
    private String attendanceId;
    private String employeeId;
    private LocalDate date;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private AttendanceStatus status;
    private String notes;
    private double hoursWorked;
    
    public enum AttendanceStatus {
        PRESENT, ABSENT, LATE, HALF_DAY, SICK_LEAVE, VACATION
    }
    
    public Attendance() {
        this.date = LocalDate.now();
        this.status = AttendanceStatus.PRESENT;
    }
    
    public Attendance(String attendanceId, String employeeId, LocalDate date, 
                     LocalTime checkInTime, LocalTime checkOutTime, AttendanceStatus status) {
        this.attendanceId = attendanceId;
        this.employeeId = employeeId;
        this.date = date;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.status = status;
        calculateHoursWorked();
    }
    
    public Attendance(String employeeId, LocalDate date, AttendanceStatus status) {
        this.employeeId = employeeId;
        this.date = date;
        this.status = status;
    }
    
    public String getAttendanceId() {
        return attendanceId;
    }
    
    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }
    
    public String getEmployeeId() {
        return employeeId;
    }
    
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public LocalTime getCheckInTime() {
        return checkInTime;
    }
    
    public void setCheckInTime(LocalTime checkInTime) {
        this.checkInTime = checkInTime;
        calculateHoursWorked();
    }
    
    public LocalTime getCheckOutTime() {
        return checkOutTime;
    }
    
    public void setCheckOutTime(LocalTime checkOutTime) {
        this.checkOutTime = checkOutTime;
        calculateHoursWorked();
    }
    
    public AttendanceStatus getStatus() {
        return status;
    }
    
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public double getHoursWorked() {
        return hoursWorked;
    }
    
    public void setHoursWorked(double hoursWorked) {
        this.hoursWorked = hoursWorked;
    }
    
    private void calculateHoursWorked() {
        if (checkInTime != null && checkOutTime != null) {
            long minutes = java.time.Duration.between(checkInTime, checkOutTime).toMinutes();
            this.hoursWorked = minutes / 60.0;
        }
    }
    
    public void markCheckIn() {
        this.checkInTime = LocalTime.now();
        this.status = AttendanceStatus.PRESENT;
    }
    
    public void markCheckOut() {
        this.checkOutTime = LocalTime.now();
        calculateHoursWorked();
    }
    
    public boolean isLate(LocalTime standardStartTime) {
        if (checkInTime == null) return false;
        return checkInTime.isAfter(standardStartTime);
    }
    
    @Override
    public String toString() {
        return "Attendance{" +
                "attendanceId='" + attendanceId + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", date=" + date +
                ", checkInTime=" + checkInTime +
                ", checkOutTime=" + checkOutTime +
                ", status=" + status +
                ", hoursWorked=" + hoursWorked +
                '}';
    }
}
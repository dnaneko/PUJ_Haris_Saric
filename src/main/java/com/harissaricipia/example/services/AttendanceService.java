package com.harissaricipia.example.services;

import com.harissaricipia.example.database.DatabaseConnection;
import com.harissaricipia.example.models.Attendance;
import com.harissaricipia.example.models.Attendance.AttendanceStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for Attendance CRUD operations with MongoDB
 * Handles attendance tracking, reporting, and analytics
 */
public class AttendanceService {
    private final MongoCollection<Document> attendanceCollection;
    
    public AttendanceService() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        this.attendanceCollection = database.getCollection("attendance");
    }
    
    // CREATE Operation
    
    /**
     * Creates a new attendance record
     */
    public String createAttendance(Attendance attendance) throws Exception {
        try {
            // Check if attendance already exists for employee on this date
            if (findByEmployeeAndDate(attendance.getEmployeeId(), attendance.getDate()) != null) {
                throw new IllegalArgumentException("Attendance already exists for employee " + 
                    attendance.getEmployeeId() + " on " + attendance.getDate());
            }
            
            Document attendanceDoc = attendanceToDocument(attendance);
            attendanceDoc.remove("attendanceId"); // Remove to let MongoDB generate _id
            
            InsertOneResult result = attendanceCollection.insertOne(attendanceDoc);
            ObjectId objectId = result.getInsertedId().asObjectId().getValue();
            
            // Update the attendance with the generated ID
            attendanceCollection.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("attendanceId", objectId.toString())
            );
            
            return objectId.toString();
        } catch (Exception e) {
            throw new Exception("Error creating attendance: " + e.getMessage(), e);
        }
    }

    // READ Operations
    
    /**
     * Finds attendance by ID
     */
    public Attendance findById(String attendanceId) {
        try {
            ObjectId objectId = new ObjectId(attendanceId);
            Document doc = attendanceCollection.find(Filters.eq("_id", objectId)).first();
            return doc != null ? documentToAttendance(doc) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * Finds attendance by employee and date
     */
    public Attendance findByEmployeeAndDate(String employeeId, LocalDate date) {
        Bson filter = Filters.and(
            Filters.eq("employeeId", employeeId),
            Filters.eq("date", date.toString())
        );
        Document doc = attendanceCollection.find(filter).first();
        return doc != null ? documentToAttendance(doc) : null;
    }
    
    /**
     * Gets all attendance records
     */
    public List<Attendance> findAll() {
        List<Attendance> attendanceList = new ArrayList<>();
        for (Document doc : attendanceCollection.find().sort(Sorts.descending("date"))) {
            attendanceList.add(documentToAttendance(doc));
        }
        return attendanceList;
    }
    
    /**
     * Gets attendance records by employee ID
     */
    public List<Attendance> findByEmployeeId(String employeeId) {
        List<Attendance> attendanceList = new ArrayList<>();
        for (Document doc : attendanceCollection.find(Filters.eq("employeeId", employeeId))
                .sort(Sorts.descending("date"))) {
            attendanceList.add(documentToAttendance(doc));
        }
        return attendanceList;
    }
    
    /**
     * Gets attendance records by date
     */
    public List<Attendance> findByDate(LocalDate date) {
        List<Attendance> attendanceList = new ArrayList<>();
        for (Document doc : attendanceCollection.find(Filters.eq("date", date.toString()))) {
            attendanceList.add(documentToAttendance(doc));
        }
        return attendanceList;
    }

    /**
     * Gets attendance records by employee and date range
     */
    public List<Attendance> findByEmployeeAndDateRange(String employeeId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendanceList = new ArrayList<>();
        Bson filter = Filters.and(
            Filters.eq("employeeId", employeeId),
            Filters.gte("date", startDate.toString()),
            Filters.lte("date", endDate.toString())
        );
        
        for (Document doc : attendanceCollection.find(filter).sort(Sorts.descending("date"))) {
            attendanceList.add(documentToAttendance(doc));
        }
        return attendanceList;
    }
    
    /**
     * Gets archived attendance records (older than 30 days)
     */
    public List<Attendance> findArchivedAttendance() {
        LocalDate archiveDate = LocalDate.now().minusDays(30);
        List<Attendance> attendanceList = new ArrayList<>();
        Bson filter = Filters.lt("date", archiveDate.toString());
        
        for (Document doc : attendanceCollection.find(filter).sort(Sorts.descending("date"))) {
            attendanceList.add(documentToAttendance(doc));
        }
        return attendanceList;
    }
    
    /**
     * Gets archived attendance records for a specific employee (older than 30 days)
     */
    public List<Attendance> findArchivedAttendanceByEmployee(String employeeId) {
        LocalDate archiveDate = LocalDate.now().minusDays(30);
        List<Attendance> attendanceList = new ArrayList<>();
        Bson filter = Filters.and(
            Filters.eq("employeeId", employeeId),
            Filters.lt("date", archiveDate.toString())
        );
        
        for (Document doc : attendanceCollection.find(filter).sort(Sorts.descending("date"))) {
            attendanceList.add(documentToAttendance(doc));
        }
        return attendanceList;
    }
    
    // UPDATE Operation
    
    /**
     * Updates an existing attendance record
     */
    public boolean updateAttendance(Attendance attendance) throws Exception {
        try {
            if (attendance.getAttendanceId() == null) {
                throw new IllegalArgumentException("Attendance ID cannot be null for update operation");
            }
            
            ObjectId objectId = new ObjectId(attendance.getAttendanceId());
            Document updateDoc = attendanceToDocument(attendance);
            updateDoc.remove("_id");
            updateDoc.remove("attendanceId");
            
            Document result = attendanceCollection.findOneAndUpdate(
                Filters.eq("_id", objectId),
                new Document("$set", updateDoc),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
            );
            
            return result != null;
        } catch (Exception e) {
            throw new Exception("Error updating attendance: " + e.getMessage(), e);
        }
    }
    
    // DELETE Operation
    
    /**
     * Deletes an attendance record by ID
     */
    public boolean deleteAttendance(String attendanceId) throws Exception {
        try {
            ObjectId objectId = new ObjectId(attendanceId);
            DeleteResult result = attendanceCollection.deleteOne(Filters.eq("_id", objectId));
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            throw new Exception("Error deleting attendance: " + e.getMessage(), e);
        }
    }

    // UTILITY Methods
    
    /**
     * Converts Attendance object to MongoDB Document
     */
    private Document attendanceToDocument(Attendance attendance) {
        Document doc = new Document();
        
        if (attendance.getAttendanceId() != null) {
            doc.append("attendanceId", attendance.getAttendanceId());
        }
        doc.append("employeeId", attendance.getEmployeeId())
           .append("date", attendance.getDate() != null ? attendance.getDate().toString() : null)
           .append("checkInTime", attendance.getCheckInTime() != null ? attendance.getCheckInTime().toString() : null)
           .append("checkOutTime", attendance.getCheckOutTime() != null ? attendance.getCheckOutTime().toString() : null)
           .append("status", attendance.getStatus() != null ? attendance.getStatus().toString() : null)
           .append("notes", attendance.getNotes())
           .append("hoursWorked", attendance.getHoursWorked());
        
        return doc;
    }
    
    /**
     * Converts MongoDB Document to Attendance object
     */
    private Attendance documentToAttendance(Document doc) {
        Attendance attendance = new Attendance();
        
        attendance.setAttendanceId(doc.getObjectId("_id").toString());
        attendance.setEmployeeId(doc.getString("employeeId"));
        attendance.setNotes(doc.getString("notes"));
        attendance.setHoursWorked(doc.getDouble("hoursWorked") != null ? doc.getDouble("hoursWorked") : 0.0);
        
        // Parse date
        String dateStr = doc.getString("date");
        if (dateStr != null) {
            try {
                attendance.setDate(LocalDate.parse(dateStr));
            } catch (DateTimeParseException e) {
                attendance.setDate(LocalDate.now());
            }
        }
        
        // Parse check-in time
        String checkInStr = doc.getString("checkInTime");
        if (checkInStr != null) {
            try {
                attendance.setCheckInTime(LocalTime.parse(checkInStr));
            } catch (DateTimeParseException e) {
                // Ignore invalid time format
            }
        }
        
        // Parse check-out time
        String checkOutStr = doc.getString("checkOutTime");
        if (checkOutStr != null) {
            try {
                attendance.setCheckOutTime(LocalTime.parse(checkOutStr));
            } catch (DateTimeParseException e) {
                // Ignore invalid time format
            }
        }
        
        // Parse status
        String statusStr = doc.getString("status");
        if (statusStr != null) {
            try {
                attendance.setStatus(AttendanceStatus.valueOf(statusStr));
            } catch (IllegalArgumentException e) {
                attendance.setStatus(AttendanceStatus.PRESENT);
            }
        }
        
        return attendance;
    }
}
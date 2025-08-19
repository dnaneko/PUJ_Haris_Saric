package com.harissaricipia.example.services;

import com.harissaricipia.example.database.DatabaseConnection;
import com.harissaricipia.example.models.Employee;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service class for Employee CRUD operations with MongoDB
 * Handles employee management, search, and filtering operations
 */
public class EmployeeService {
    private final MongoCollection<Document> employeeCollection;
    
    public EmployeeService() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        this.employeeCollection = database.getCollection("employees");
    }
    
    // CREATE Operation
    
    /**
     * Creates a new employee
     */
    public String createEmployee(Employee employee) throws Exception {
        try {
            // Check if email already exists
            if (findByEmail(employee.getEmail()) != null) {
                throw new IllegalArgumentException("Email already exists: " + employee.getEmail());
            }
            
            Document employeeDoc = employeeToDocument(employee);
            employeeDoc.remove("employeeId"); // Remove to let MongoDB generate _id
            
            InsertOneResult result = employeeCollection.insertOne(employeeDoc);
            ObjectId objectId = result.getInsertedId().asObjectId().getValue();
            
            // Update the employee with the generated ID
            employeeCollection.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("employeeId", objectId.toString())
            );
            
            return objectId.toString();
        } catch (Exception e) {
            throw new Exception("Error creating employee: " + e.getMessage(), e);
        }
    }
    
    // READ Operations
    
    /**
     * Finds employee by ID
     */
    public Employee findById(String employeeId) {
        try {
            ObjectId objectId = new ObjectId(employeeId);
            Document doc = employeeCollection.find(Filters.eq("_id", objectId)).first();
            return doc != null ? documentToEmployee(doc) : null;
        } catch (IllegalArgumentException e) {
            // Invalid ObjectId format
            return null;
        }
    }
    
    /**
     * Finds employee by email
     */
    public Employee findByEmail(String email) {
        Document doc = employeeCollection.find(Filters.eq("email", email)).first();
        return doc != null ? documentToEmployee(doc) : null;
    }
    
    /**
     * Gets all employees
     */
    public List<Employee> findAll() {
        List<Employee> employees = new ArrayList<>();
        for (Document doc : employeeCollection.find()) {
            employees.add(documentToEmployee(doc));
        }
        return employees;
    }
    
    /**
     * Gets all active employees
     */
    public List<Employee> findAllActive() {
        List<Employee> employees = new ArrayList<>();
        for (Document doc : employeeCollection.find(Filters.eq("isActive", true))) {
            employees.add(documentToEmployee(doc));
        }
        return employees;
    }
    
    /**
     * Gets all inactive employees
     */
    public List<Employee> findAllInactive() {
        List<Employee> employees = new ArrayList<>();
        for (Document doc : employeeCollection.find(Filters.eq("isActive", false))) {
            employees.add(documentToEmployee(doc));
        }
        return employees;
    }
    
    // UPDATE Operation
    
    /**
     * Updates an existing employee
     */
    public boolean updateEmployee(Employee employee) throws Exception {
        try {
            if (employee.getEmployeeId() == null) {
                throw new IllegalArgumentException("Employee ID cannot be null for update operation");
            }
            
            // Check if email is being changed and if it conflicts with another employee
            Employee existingEmployee = findById(employee.getEmployeeId());
            if (existingEmployee != null && !existingEmployee.getEmail().equals(employee.getEmail())) {
                Employee emailCheck = findByEmail(employee.getEmail());
                if (emailCheck != null && !emailCheck.getEmployeeId().equals(employee.getEmployeeId())) {
                    throw new IllegalArgumentException("Email already exists: " + employee.getEmail());
                }
            }
            
            ObjectId objectId = new ObjectId(employee.getEmployeeId());
            Document updateDoc = employeeToDocument(employee);
            updateDoc.remove("_id");
            updateDoc.remove("employeeId");
            
            Document result = employeeCollection.findOneAndUpdate(
                Filters.eq("_id", objectId),
                new Document("$set", updateDoc),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
            );
            
            return result != null;
        } catch (Exception e) {
            throw new Exception("Error updating employee: " + e.getMessage(), e);
        }
    }

    // DELETE Operation

    /**
     * Permanently deletes an employee by ID
     */
    public boolean permanentlyDeleteEmployee(String employeeId) throws Exception {
        try {
            ObjectId objectId = new ObjectId(employeeId);
            DeleteResult result = employeeCollection.deleteOne(Filters.eq("_id", objectId));
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            throw new Exception("Error permanently deleting employee: " + e.getMessage(), e);
        }
    }
    
    // UTILITY Methods
    
    /**
     * Converts Employee object to MongoDB Document
     */
    private Document employeeToDocument(Employee employee) {
        Document doc = new Document();
        
        if (employee.getEmployeeId() != null) {
            doc.append("employeeId", employee.getEmployeeId());
        }
        doc.append("firstName", employee.getFirstName())
           .append("lastName", employee.getLastName())
           .append("email", employee.getEmail())
           .append("phoneNumber", employee.getPhoneNumber())
           .append("department", employee.getDepartment())
           .append("position", employee.getPosition())
           .append("hireDate", employee.getHireDate() != null ? employee.getHireDate().toString() : null)
           .append("salary", employee.getSalary())
           .append("isActive", employee.isActive());
        return doc;
    }
    
    /**
     * Converts MongoDB Document to Employee object
     */
    private Employee documentToEmployee(Document doc) {
        Employee employee = new Employee();
        
        employee.setEmployeeId(doc.getObjectId("_id").toString());
        employee.setFirstName(doc.getString("firstName"));
        employee.setLastName(doc.getString("lastName"));
        employee.setEmail(doc.getString("email"));
        employee.setPhoneNumber(doc.getString("phoneNumber"));
        employee.setDepartment(doc.getString("department"));
        employee.setPosition(doc.getString("position"));
        employee.setSalary(doc.getDouble("salary") != null ? doc.getDouble("salary") : 0.0);
        employee.setActive(doc.getBoolean("isActive") != null ? doc.getBoolean("isActive") : true);
        
        // Parse hire date
        String hireDateStr = doc.getString("hireDate");
        if (hireDateStr != null) {
            try {
                employee.setHireDate(LocalDate.parse(hireDateStr));
            } catch (DateTimeParseException e) {
                employee.setHireDate(LocalDate.now());
            }
        }
        
        return employee;
    }
}
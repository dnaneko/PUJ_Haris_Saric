package com.harissaricipia.example.services;

import com.harissaricipia.example.database.DatabaseConnection;
import com.harissaricipia.example.models.Project;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for Project CRUD operations with MongoDB
 * Handles project management and related operations
 */
public class ProjectService {
    private final MongoCollection<Document> projectCollection;
    
    public ProjectService() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        this.projectCollection = database.getCollection("projects");
    }
    
    // CREATE Operation
    
    /**
     * Creates a new project
     */
    public String createProject(Project project) throws Exception {
        try {
            Document projectDoc = projectToDocument(project);
            projectDoc.remove("projectId"); // Remove to let MongoDB generate _id
            
            InsertOneResult result = projectCollection.insertOne(projectDoc);
            ObjectId objectId = result.getInsertedId().asObjectId().getValue();
            
            // Update the project with the generated ID
            projectCollection.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("projectId", objectId.toString())
            );
            
            return objectId.toString();
        } catch (Exception e) {
            throw new Exception("Error creating project: " + e.getMessage(), e);
        }
    }
    
    // READ Operations
    
    /**
     * Finds project by ID
     */
    public Project findById(String projectId) {
        try {
            ObjectId objectId = new ObjectId(projectId);
            Document doc = projectCollection.find(Filters.eq("_id", objectId)).first();
            return doc != null ? documentToProject(doc) : null;
        } catch (IllegalArgumentException e) {
            // Invalid ObjectId format
            return null;
        }
    }
    
    /**
     * Gets all projects
     */
    public List<Project> findAll() {
        List<Project> projects = new ArrayList<>();
        for (Document doc : projectCollection.find()) {
            projects.add(documentToProject(doc));
        }
        return projects;
    }
    
    /**
     * Gets all active projects
     */
    public List<Project> findAllActive() {
        List<Project> projects = new ArrayList<>();
        for (Document doc : projectCollection.find(Filters.eq("isActive", true))) {
            projects.add(documentToProject(doc));
        }
        return projects;
    }
    
    /**
     * Gets all inactive projects
     */
    public List<Project> findAllInactive() {
        List<Project> projects = new ArrayList<>();
        for (Document doc : projectCollection.find(Filters.eq("isActive", false))) {
            projects.add(documentToProject(doc));
        }
        return projects;
    }
    
    // UPDATE Operation
    
    /**
     * Updates an existing project
     */
    public boolean updateProject(Project project) throws Exception {
        try {
            if (project.getProjectId() == null) {
                throw new IllegalArgumentException("Project ID cannot be null for update operation");
            }
            
            ObjectId objectId = new ObjectId(project.getProjectId());
            Document updateDoc = projectToDocument(project);
            updateDoc.remove("_id");
            updateDoc.remove("projectId");
            
            Document result = projectCollection.findOneAndUpdate(
                Filters.eq("_id", objectId),
                new Document("$set", updateDoc),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
            );
            
            return result != null;
        } catch (Exception e) {
            throw new Exception("Error updating project: " + e.getMessage(), e);
        }
    }
    
    // DELETE Operation
    
    /**
     * Permanently deletes a project by ID
     */
    public boolean permanentlyDeleteProject(String projectId) throws Exception {
        try {
            ObjectId objectId = new ObjectId(projectId);
            DeleteResult result = projectCollection.deleteOne(Filters.eq("_id", objectId));
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            throw new Exception("Error permanently deleting project: " + e.getMessage(), e);
        }
    }
    
    // UTILITY Methods
    
    /**
     * Converts Project object to MongoDB Document
     */
    private Document projectToDocument(Project project) {
        Document doc = new Document();
        
        if (project.getProjectId() != null) {
            doc.append("projectId", project.getProjectId());
        }
        doc.append("projectName", project.getProjectName())
           .append("description", project.getDescription())
           .append("startDate", project.getStartDate() != null ? project.getStartDate().toString() : null)
           .append("endDate", project.getEndDate() != null ? project.getEndDate().toString() : null)
           .append("status", project.getStatus())
           .append("assignedEmployees", project.getAssignedEmployees())
           .append("budget", project.getBudget())
           .append("isActive", project.isActive());
        return doc;
    }
    
    /**
     * Converts MongoDB Document to Project object
     */
    private Project documentToProject(Document doc) {
        Project project = new Project();
        
        project.setProjectId(doc.getObjectId("_id").toString());
        project.setProjectName(doc.getString("projectName"));
        project.setDescription(doc.getString("description"));
        project.setStatus(doc.getString("status"));
        project.setBudget(doc.getDouble("budget") != null ? doc.getDouble("budget") : 0.0);
        project.setActive(doc.getBoolean("isActive") != null ? doc.getBoolean("isActive") : true);
        
        // Parse start date
        String startDateStr = doc.getString("startDate");
        if (startDateStr != null) {
            try {
                project.setStartDate(LocalDate.parse(startDateStr));
            } catch (DateTimeParseException e) {
                project.setStartDate(LocalDate.now());
            }
        }
        
        // Parse end date
        String endDateStr = doc.getString("endDate");
        if (endDateStr != null) {
            try {
                project.setEndDate(LocalDate.parse(endDateStr));
            } catch (DateTimeParseException e) {
                project.setEndDate(LocalDate.now().plusMonths(1)); // Default to 1 month from now
            }
        }
        
        // Parse assigned employees
        List<String> assignedEmployees = doc.get("assignedEmployees", List.class);
        if (assignedEmployees != null) {
            project.setAssignedEmployees(assignedEmployees);
        }
        
        return project;
    }
}
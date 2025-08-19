package com.harissaricipia.example.services;

import com.harissaricipia.example.database.DatabaseConnection;
import com.harissaricipia.example.models.User;
import com.harissaricipia.example.models.User.UserRole;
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

import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Service class for User CRUD operations with MongoDB
 * Handles user authentication, password hashing, and user management
 */
public class UserService {
    private final MongoCollection<Document> userCollection;
    private final SecureRandom secureRandom;
    
    public UserService() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        this.userCollection = database.getCollection("users");
        this.secureRandom = new SecureRandom();
    }
    
    // CREATE Operation
    
    /**
     * Creates a new user with hashed password
     */
    public String createUser(User user) throws Exception {
        try {
            // Validate input
            if (user == null) {
                throw new IllegalArgumentException("User cannot be null");
            }
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                throw new IllegalArgumentException("Username cannot be empty");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                throw new IllegalArgumentException("Password cannot be empty");
            }
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("Email cannot be empty");
            }
            if (!user.getEmail().contains("@")) {
                throw new IllegalArgumentException("Invalid email format");
            }
            if (user.getRole() == null) {
                throw new IllegalArgumentException("Role cannot be null");
            }
            
            User existingUser = findByUsername(user.getUsername());
            if (existingUser != null) {
                throw new IllegalArgumentException("Username already exists: " + user.getUsername());
            }
            
            // Hash the password before storing
            String hashedPassword = hashPassword(user.getPassword());
            
            Document userDoc = new Document()
                    .append("username", user.getUsername())
                    .append("password", hashedPassword)
                    .append("email", user.getEmail())
                    .append("role", user.getRole().toString())
                    .append("active", user.isActive());
            
            InsertOneResult result = userCollection.insertOne(userDoc);
            ObjectId objectId = result.getInsertedId().asObjectId().getValue();
            
            // Update the user with the generated ID
            userCollection.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("userId", objectId.toString())
            );
            
            return objectId.toString();
        } catch (Exception e) {
            throw new Exception("Error creating user: " + e.getMessage(), e);
        }
    }

    
    // READ Operations
    
    /**
     * Finds user by ID
     */
    public User findById(String userId) {
        try {
            ObjectId objectId = new ObjectId(userId);
            Document doc = userCollection.find(Filters.eq("_id", objectId)).first();
            return doc != null ? documentToUser(doc) : null;
        } catch (IllegalArgumentException e) {
            // Invalid ObjectId format
            return null;
        }
    }
    
    /**
     * Finds user by username
     */
    public User findByUsername(String username) {
        Document doc = userCollection.find(Filters.eq("username", username)).first();
        return doc != null ? documentToUser(doc) : null;
    }
    
    /**
     * Gets all users
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (Document doc : userCollection.find()) {
            users.add(documentToUser(doc));
        }
        return users;
    }

    // UPDATE Operation
    
    /**
     * Updates an existing user
     */
    public boolean updateUser(User user) throws Exception {
        try {
            if (user.getUserId() == null) {
                throw new IllegalArgumentException("User ID cannot be null for update operation");
            }
            
            ObjectId objectId = new ObjectId(user.getUserId());
            
            Document updateDoc = new Document()
                    .append("username", user.getUsername())
                    .append("email", user.getEmail())
                    .append("role", user.getRole().toString())
                    .append("active", user.isActive());
            
            // Only update password if it's provided and different
            if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
                User existingUser = findById(user.getUserId());
                if (existingUser != null && !existingUser.getPassword().equals(user.getPassword())) {
                    updateDoc.append("password", hashPassword(user.getPassword()));
                }
            }
            
            Document result = userCollection.findOneAndUpdate(
                Filters.eq("_id", objectId),
                new Document("$set", updateDoc),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
            );
            
            return result != null;
        } catch (Exception e) {
            throw new Exception("Error updating user: " + e.getMessage(), e);
        }
    }
    
    // DELETE Operation
    
    /**
     * Deletes a user by ID
     */
    public boolean deleteUser(String userId) throws Exception {
        try {
            ObjectId objectId = new ObjectId(userId);
            DeleteResult result = userCollection.deleteOne(Filters.eq("_id", objectId));
            return result.getDeletedCount() > 0;
        } catch (Exception e) {
            throw new Exception("Error deleting user: " + e.getMessage(), e);
        }
    }
    
    // AUTHENTICATION Operation
    
    /**
     * Authenticates a user with username and password
     */
    public User authenticate(String username, String password) {
        try {
            User user = findByUsername(username);
            if (user != null && verifyPassword(password, user.getPassword())) {
                return user;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            return null;
        }
    }
    
    // UTILITY Methods
    
    /**
     * Converts MongoDB Document to User object
     */
    private User documentToUser(Document doc) {
        User user = new User();
        user.setUserId(doc.getObjectId("_id").toString());
        user.setUsername(doc.getString("username"));
        user.setPassword(doc.getString("password"));
        user.setEmail(doc.getString("email"));
        user.setActive(doc.getBoolean("active", true)); // Default to true if not set
        
        String roleStr = doc.getString("role");
        if (roleStr != null) {
            user.setRole(UserRole.valueOf(roleStr));
        }
        
        return user;
    }
    
    /**
     * Hashes password using SHA-256 with salt
     */
    private String hashPassword(String password) throws NoSuchAlgorithmException {
        // Generate salt
        byte[] salt = new byte[16];
        secureRandom.nextBytes(salt);
        
        // Hash password with salt
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        byte[] hashedPassword = md.digest(password.getBytes());
        
        // Combine salt and hash
        byte[] combined = new byte[salt.length + hashedPassword.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(hashedPassword, 0, combined, salt.length, hashedPassword.length);
        
        return Base64.getEncoder().encodeToString(combined);
    }
    
    /**
     * Verifies password against stored hash
     */
    private boolean verifyPassword(String password, String storedHash) {
        try {
            byte[] combined = Base64.getDecoder().decode(storedHash);
            
            // Extract salt
            byte[] salt = new byte[16];
            System.arraycopy(combined, 0, salt, 0, salt.length);
            
            // Extract stored hash
            byte[] storedHashBytes = new byte[combined.length - salt.length];
            System.arraycopy(combined, salt.length, storedHashBytes, 0, storedHashBytes.length);
            
            // Hash provided password with extracted salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // Compare hashes
            return MessageDigest.isEqual(storedHashBytes, hashedPassword);
        } catch (Exception e) {
            return false;
        }
    }

}
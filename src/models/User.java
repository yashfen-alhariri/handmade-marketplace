package models;

/**
 * User model class
 * Represents users in the marketplace (customers, creators, admins)
 */
public class User {
    private int id;
    private String username;
    private String email;
    private String password;
    private String role; // customer, creator, or admin
    
    /**
     * Constructor for creating a new user (before database insertion)
     */
    public User(String username, String email, String password, String role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    
    /**
     * Constructor for existing user (loaded from database)
     */
    public User(int id, String username, String email, String password, String role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    
    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    
    // Setters (needed for database operations)
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    
    /**
     * Check if user has admin role
     */
    public boolean isAdmin() {
        return "admin".equals(role);
    }
    
    /**
     * Check if user is a creator
     */
    public boolean isCreator() {
        return "creator".equals(role);
    }
    
    /**
     * Check if user is a customer
     */
    public boolean isCustomer() {
        return "customer".equals(role);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
    
    /**
     * File format for backward compatibility with text files
     */
    public String toFileFormat() {
        return id + ";" + username + ";" + email + ";" + password + ";" + role;
    }
}

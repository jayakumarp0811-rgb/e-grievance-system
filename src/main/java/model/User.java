package model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int userId;
    private String name;
    private String email;
    private String password;
    private String role;
    private String status;
    private Date createdAt;
    private Date lastLogin;
    private String phoneNumber;
    private String department;
    
    // Role constants
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_OFFICER = "OFFICER";
    public static final String ROLE_USER = "USER";
    
    // Status constants
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_SUSPENDED = "SUSPENDED";
    public static final String STATUS_PENDING = "PENDING";
    
    public User() {
        // Default values
        this.status = STATUS_ACTIVE;
        this.createdAt = new Date();
        this.role = ROLE_USER;
    }
    
    public User(int userId, String name, String email, String password, String role) {
        this();
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }
    
    public User(String name, String email, String password, String role) {
        this();
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters and Setters with validation
    public int getUserId() { 
        return userId; 
    }
    
    public void setUserId(int userId) { 
        this.userId = userId; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name != null ? name.trim() : null;
    }
    
    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email != null ? email.toLowerCase().trim() : null;
    }
    
    public String getPassword() { 
        return password; 
    }
    
    public void setPassword(String password) { 
        this.password = password; 
    }
    
    public String getRole() { 
        return role; 
    }
    
    public void setRole(String role) { 
        this.role = role != null ? role.toUpperCase() : ROLE_USER;
    }
    
    public String getStatus() { 
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status != null ? status.toUpperCase() : STATUS_ACTIVE;
    }
    
    public Date getCreatedAt() { 
        return createdAt; 
    }
    
    public void setCreatedAt(Date createdAt) { 
        this.createdAt = createdAt; 
    }
    
    public Date getLastLogin() { 
        return lastLogin; 
    }
    
    public void setLastLogin(Date lastLogin) { 
        this.lastLogin = lastLogin; 
    }
    
    public String getPhoneNumber() { 
        return phoneNumber; 
    }
    
    public void setPhoneNumber(String phoneNumber) { 
        this.phoneNumber = phoneNumber != null ? phoneNumber.trim() : null;
    }
    
    public String getDepartment() { 
        return department; 
    }
    
    public void setDepartment(String department) { 
        this.department = department != null ? department.trim() : null;
    }
    
    // Business logic methods
    
    /**
     * Check if user is an admin
     */
    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }
    
    /**
     * Check if user is an officer
     */
    public boolean isOfficer() {
        return ROLE_OFFICER.equalsIgnoreCase(role) || isAdmin();
    }
    
    /**
     * Check if user is a regular user
     */
    public boolean isRegularUser() {
        return ROLE_USER.equalsIgnoreCase(role);
    }
    
    /**
     * Check if user is active
     */
    public boolean isActive() {
        return STATUS_ACTIVE.equalsIgnoreCase(status);
    }
    
    /**
     * Check if user can access admin features
     */
    public boolean canAccessAdmin() {
        return isActive() && isAdmin();
    }
    
    /**
     * Check if user can access officer features
     */
    public boolean canAccessOfficer() {
        return isActive() && isOfficer();
    }
    
    /**
     * Check if user can be assigned complaints
     */
    public boolean canBeAssignedComplaints() {
        return isActive() && isOfficer();
    }
    
    /**
     * Get role display name for UI
     */
    public String getRoleDisplayName() {
        if (role == null) return "User";
        
        switch (role.toUpperCase()) {
            case ROLE_ADMIN: return "Administrator";
            case ROLE_OFFICER: return "Officer";
            case ROLE_USER: return "User";
            default: return role;
        }
    }
    
    /**
     * Get role color for UI display
     */
    public String getRoleColor() {
        if (role == null) return "secondary";
        
        switch (role.toUpperCase()) {
            case ROLE_ADMIN: return "danger";
            case ROLE_OFFICER: return "warning";
            case ROLE_USER: return "info";
            default: return "secondary";
        }
    }
    
    /**
     * Get status color for UI display
     */
    public String getStatusColor() {
        if (status == null) return "secondary";
        
        switch (status.toUpperCase()) {
            case STATUS_ACTIVE: return "success";
            case STATUS_INACTIVE: return "secondary";
            case STATUS_SUSPENDED: return "danger";
            case STATUS_PENDING: return "warning";
            default: return "secondary";
        }
    }
    
    /**
     * Get formatted creation date
     */
    public String getFormattedCreatedAt() {
        if (createdAt == null) return "N/A";
        return String.format("%1$tY-%1$tm-%1$td", createdAt);
    }
    
    /**
     * Get formatted last login date
     */
    public String getFormattedLastLogin() {
        if (lastLogin == null) return "Never";
        return String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM", lastLogin);
    }
    
    /**
     * Get initials for avatar display
     */
    public String getInitials() {
        if (name == null || name.trim().isEmpty()) {
            return "U";
        }
        
        String[] names = name.trim().split("\\s+");
        if (names.length == 1) {
            return names[0].substring(0, 1).toUpperCase();
        } else {
            return (names[0].substring(0, 1) + names[names.length - 1].substring(0, 1)).toUpperCase();
        }
    }
    
    /**
     * Validate user data
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               email != null && isValidEmail(email) &&
               password != null && password.length() >= 6 &&
               role != null && isValidRole(role);
    }
    
    /**
     * Get validation errors
     */
    public String getValidationErrors() {
        if (name == null || name.trim().isEmpty()) return "Name is required";
        if (email == null || email.trim().isEmpty()) return "Email is required";
        if (!isValidEmail(email)) return "Invalid email format";
        if (password == null || password.isEmpty()) return "Password is required";
        if (password.length() < 6) return "Password must be at least 6 characters";
        if (role == null || role.trim().isEmpty()) return "Role is required";
        if (!isValidRole(role)) return "Invalid role";
        return null;
    }
    
    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        if (email == null) return false;
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
    
    /**
     * Validate role
     */
    private boolean isValidRole(String role) {
        if (role == null) return false;
        String normalizedRole = role.toUpperCase();
        return ROLE_ADMIN.equals(normalizedRole) || 
               ROLE_OFFICER.equals(normalizedRole) || 
               ROLE_USER.equals(normalizedRole);
    }
    
    /**
     * Create a copy of the user without sensitive information
     */
    public User createSafeCopy() {
        User safeUser = new User();
        safeUser.setUserId(this.userId);
        safeUser.setName(this.name);
        safeUser.setEmail(this.email);
        safeUser.setRole(this.role);
        safeUser.setStatus(this.status);
        safeUser.setCreatedAt(this.createdAt);
        safeUser.setLastLogin(this.lastLogin);
        safeUser.setPhoneNumber(this.phoneNumber);
        safeUser.setDepartment(this.department);
        // Password is not copied for safety
        return safeUser;
    }
    
    // Utility methods
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return userId == user.userId &&
               Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(userId, email);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
    
    /**
     * Builder pattern for fluent object creation
     */
    public static class Builder {
        private final User user;
        
        public Builder() {
            user = new User();
        }
        
        public Builder userId(int userId) {
            user.setUserId(userId);
            return this;
        }
        
        public Builder name(String name) {
            user.setName(name);
            return this;
        }
        
        public Builder email(String email) {
            user.setEmail(email);
            return this;
        }
        
        public Builder password(String password) {
            user.setPassword(password);
            return this;
        }
        
        public Builder role(String role) {
            user.setRole(role);
            return this;
        }
        
        public Builder status(String status) {
            user.setStatus(status);
            return this;
        }
        
        public Builder phoneNumber(String phoneNumber) {
            user.setPhoneNumber(phoneNumber);
            return this;
        }
        
        public Builder department(String department) {
            user.setDepartment(department);
            return this;
        }
        
        public User build() {
            return user;
        }
    }
}
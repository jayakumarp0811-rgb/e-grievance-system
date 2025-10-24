package model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Complaint implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int complaintId;
    private int userId;
    private String category;
    private String description;
    private String status;
    private String priority;
    private Date dateFiled;
    private Date dateAssigned;
    private Date dateResolved;
    private Integer assignedToId;
    private String remarks;
    private String userName;
    private String assignedOfficerName;
    
    // Status constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_CLOSED = "CLOSED";
    public static final String STATUS_REOPENED = "REOPENED";
    
    // Priority constants
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_URGENT = "URGENT";
    
    // Category constants
    public static final String CATEGORY_ELECTRICAL = "ELECTRICAL";
    public static final String CATEGORY_PLUMBING = "PLUMBING";
    public static final String CATEGORY_CLEANING = "CLEANING";
    public static final String CATEGORY_SECURITY = "SECURITY";
    public static final String CATEGORY_INFRASTRUCTURE = "INFRASTRUCTURE";
    public static final String CATEGORY_OTHER = "OTHER";
    
    public Complaint() {
        // Default values
        this.status = STATUS_PENDING;
        this.priority = PRIORITY_MEDIUM;
        this.dateFiled = new Date();
    }
    
    public Complaint(int userId, String category, String description) {
        this();
        this.userId = userId;
        this.category = category;
        this.description = description;
    }
    
    public Complaint(int userId, String category, String description, String priority) {
        this(userId, category, description);
        this.priority = priority;
    }

    // Getters and Setters
    public int getComplaintId() { 
        return complaintId; 
    }
    
    public void setComplaintId(int complaintId) { 
        this.complaintId = complaintId; 
    }
    
    public int getUserId() { 
        return userId; 
    }
    
    public void setUserId(int userId) { 
        this.userId = userId; 
    }
    
    public String getCategory() { 
        return category; 
    }
    
    public void setCategory(String category) { 
        this.category = category != null ? category.trim().toUpperCase() : null;
    }
    
    public String getDescription() { 
        return description; 
    }
    
    public void setDescription(String description) { 
        this.description = description != null ? description.trim() : null;
    }
    
    public String getStatus() { 
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status != null ? status.trim().toUpperCase() : STATUS_PENDING;
    }
    
    public String getPriority() { 
        return priority; 
    }
    
    public void setPriority(String priority) { 
        this.priority = priority != null ? priority.trim().toUpperCase() : PRIORITY_MEDIUM;
    }
    
    public Date getDateFiled() { 
        return dateFiled; 
    }
    
    public void setDateFiled(Date dateFiled) { 
        this.dateFiled = dateFiled; 
    }
    
    public Date getDateAssigned() { 
        return dateAssigned; 
    }
    
    public void setDateAssigned(Date dateAssigned) { 
        this.dateAssigned = dateAssigned; 
    }
    
    public Date getDateResolved() { 
        return dateResolved; 
    }
    
    public void setDateResolved(Date dateResolved) { 
        this.dateResolved = dateResolved; 
    }
    
    public Integer getAssignedToId() { 
        return assignedToId; 
    }
    
    public void setAssignedToId(Integer assignedToId) { 
        this.assignedToId = assignedToId; 
    }
    
    public String getRemarks() { 
        return remarks; 
    }
    
    public void setRemarks(String remarks) { 
        this.remarks = remarks != null ? remarks.trim() : null;
    }
    
    public String getUserName() { 
        return userName; 
    }
    
    public void setUserName(String userName) { 
        this.userName = userName != null ? userName.trim() : null;
    }
    
    public String getAssignedOfficerName() { 
        return assignedOfficerName; 
    }
    
    public void setAssignedOfficerName(String assignedOfficerName) { 
        this.assignedOfficerName = assignedOfficerName != null ? assignedOfficerName.trim() : null;
    }
    
    // Business logic methods
    
    /**
     * Check if complaint is pending
     */
    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(status);
    }
    
    /**
     * Check if complaint is in progress
     */
    public boolean isInProgress() {
        return STATUS_IN_PROGRESS.equalsIgnoreCase(status);
    }
    
    /**
     * Check if complaint is resolved
     */
    public boolean isResolved() {
        return STATUS_RESOLVED.equalsIgnoreCase(status);
    }
    
    /**
     * Check if complaint is assigned to an officer
     */
    public boolean isAssigned() {
        return assignedToId != null && assignedToId > 0;
    }
    
    /**
     * Check if complaint can be assigned (must be pending)
     */
    public boolean canBeAssigned() {
        return isPending() && !isAssigned();
    }
    
    /**
     * Check if complaint can be resolved (must be in progress and assigned)
     */
    public boolean canBeResolved() {
        return isInProgress() && isAssigned();
    }
    
    /**
     * Check if complaint can be reopened (must be resolved or closed)
     */
    public boolean canBeReopened() {
        return STATUS_RESOLVED.equalsIgnoreCase(status) || STATUS_CLOSED.equalsIgnoreCase(status);
    }
    
    /**
     * Get status color for UI display
     */
    public String getStatusColor() {
        if (status == null) return "secondary";
        
        switch (status.toUpperCase()) {
            case STATUS_PENDING: return "warning";
            case STATUS_IN_PROGRESS: return "info";
            case STATUS_RESOLVED: return "success";
            case STATUS_CLOSED: return "secondary";
            case STATUS_REOPENED: return "primary";
            default: return "secondary";
        }
    }
    
    /**
     * Get priority color for UI display
     */
    public String getPriorityColor() {
        if (priority == null) return "secondary";
        
        switch (priority.toUpperCase()) {
            case PRIORITY_LOW: return "success";
            case PRIORITY_MEDIUM: return "warning";
            case PRIORITY_HIGH: return "danger";
            case PRIORITY_URGENT: return "dark";
            default: return "secondary";
        }
    }
    
    /**
     * Get priority badge text for UI
     */
    public String getPriorityBadge() {
        if (priority == null) return "Medium";
        
        switch (priority.toUpperCase()) {
            case PRIORITY_LOW: return "Low";
            case PRIORITY_MEDIUM: return "Medium";
            case PRIORITY_HIGH: return "High";
            case PRIORITY_URGENT: return "Urgent";
            default: return "Medium";
        }
    }
    
    /**
     * Get formatted date filed
     */
    public String getFormattedDateFiled() {
        if (dateFiled == null) return "N/A";
        return String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM", dateFiled);
    }
    
    /**
     * Get formatted date assigned
     */
    public String getFormattedDateAssigned() {
        if (dateAssigned == null) return "Not assigned";
        return String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM", dateAssigned);
    }
    
    /**
     * Get formatted date resolved
     */
    public String getFormattedDateResolved() {
        if (dateResolved == null) return "Not resolved";
        return String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM", dateResolved);
    }
    
    /**
     * Get days since filed
     */
    public long getDaysSinceFiled() {
        if (dateFiled == null) return 0;
        long diff = System.currentTimeMillis() - dateFiled.getTime();
        return diff / (24 * 60 * 60 * 1000);
    }
    
    /**
     * Validate complaint data
     */
    public boolean isValid() {
        return userId > 0 &&
               category != null && !category.trim().isEmpty() &&
               description != null && !description.trim().isEmpty() &&
               description.length() >= 10 &&
               description.length() <= 1000;
    }
    
    /**
     * Get validation errors
     */
    public String getValidationErrors() {
        if (userId <= 0) return "Invalid user ID";
        if (category == null || category.trim().isEmpty()) return "Category is required";
        if (description == null || description.trim().isEmpty()) return "Description is required";
        if (description.length() < 10) return "Description must be at least 10 characters";
        if (description.length() > 1000) return "Description must not exceed 1000 characters";
        return null;
    }
    
    // Utility methods
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Complaint complaint = (Complaint) o;
        return complaintId == complaint.complaintId &&
               userId == complaint.userId &&
               Objects.equals(category, complaint.category) &&
               Objects.equals(description, complaint.description) &&
               Objects.equals(status, complaint.status);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(complaintId, userId, category, description, status);
    }
    
    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId=" + complaintId +
                ", userId=" + userId +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                ", priority='" + priority + '\'' +
                ", dateFiled=" + dateFiled +
                ", assignedToId=" + assignedToId +
                '}';
    }
    
    /**
     * Builder pattern for fluent object creation
     */
    public static class Builder {
        private final Complaint complaint;
        
        public Builder() {
            complaint = new Complaint();
        }
        
        public Builder userId(int userId) {
            complaint.setUserId(userId);
            return this;
        }
        
        public Builder category(String category) {
            complaint.setCategory(category);
            return this;
        }
        
        public Builder description(String description) {
            complaint.setDescription(description);
            return this;
        }
        
        public Builder priority(String priority) {
            complaint.setPriority(priority);
            return this;
        }
        
        public Builder status(String status) {
            complaint.setStatus(status);
            return this;
        }
        
        public Builder assignedToId(Integer assignedToId) {
            complaint.setAssignedToId(assignedToId);
            return this;
        }
        
        public Builder remarks(String remarks) {
            complaint.setRemarks(remarks);
            return this;
        }
        
        public Complaint build() {
            return complaint;
        }
    }
}
package dao;

import model.Complaint;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class ComplaintDAO {
    private static final Logger logger = Logger.getLogger(ComplaintDAO.class.getName());
    
    public boolean createComplaint(Complaint complaint) {
        String sql = "INSERT INTO Complaints (user_id, category, description, priority) VALUES (?, ?, ?, ?)";
        
        logger.info("Creating complaint for user ID: " + complaint.getUserId() + 
                   ", Category: " + complaint.getCategory());
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, complaint.getUserId());
            stmt.setString(2, complaint.getCategory());
            stmt.setString(3, complaint.getDescription());
            stmt.setString(4, complaint.getPriority() != null ? complaint.getPriority() : "MEDIUM");
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Retrieve the generated complaint ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        complaint.setComplaintId(generatedKeys.getInt(1));
                        logger.info("Complaint created successfully with ID: " + complaint.getComplaintId());
                    }
                }
                return true;
            } else {
                logger.warning("No rows affected - complaint not created for user: " + complaint.getUserId());
                return false;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to create complaint for user: " + complaint.getUserId(), e);
            return false;
        }
    }
    
    public List<Complaint> getComplaintsByUser(int userId) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT c.*, u.name as user_name, o.name as officer_name " +
                    "FROM Complaints c " +
                    "JOIN Users u ON c.user_id = u.user_id " +
                    "LEFT JOIN Users o ON c.assigned_to_id = o.user_id " +
                    "WHERE c.user_id = ? ORDER BY c.date_filed DESC";
        
        logger.info("Fetching complaints for user ID: " + userId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Complaint complaint = extractComplaintFromResultSet(rs);
                    complaints.add(complaint);
                }
            }
            
            logger.info("Found " + complaints.size() + " complaints for user: " + userId);
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch complaints for user: " + userId, e);
        }
        return complaints;
    }
    
    public List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT c.*, u.name as user_name, o.name as officer_name " +
                    "FROM Complaints c " +
                    "JOIN Users u ON c.user_id = u.user_id " +
                    "LEFT JOIN Users o ON c.assigned_to_id = o.user_id " +
                    "ORDER BY c.date_filed DESC";
        
        logger.info("Fetching all complaints");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Complaint complaint = extractComplaintFromResultSet(rs);
                complaints.add(complaint);
            }
            
            logger.info("Total complaints in system: " + complaints.size());
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch all complaints", e);
        }
        return complaints;
    }
    
    public List<Complaint> getPendingComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT c.*, u.name as user_name, o.name as officer_name " +
                    "FROM Complaints c " +
                    "JOIN Users u ON c.user_id = u.user_id " +
                    "LEFT JOIN Users o ON c.assigned_to_id = o.user_id " +
                    "WHERE c.status = 'PENDING' ORDER BY c.priority DESC, c.date_filed DESC";
        
        logger.info("Fetching pending complaints");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Complaint complaint = extractComplaintFromResultSet(rs);
                complaints.add(complaint);
            }
            
            logger.info("Total pending complaints: " + complaints.size());
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch pending complaints", e);
        }
        return complaints;
    }
    
    public List<Complaint> getComplaintsByOfficer(int officerId) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT c.*, u.name as user_name, o.name as officer_name " +
                    "FROM Complaints c " +
                    "JOIN Users u ON c.user_id = u.user_id " +
                    "LEFT JOIN Users o ON c.assigned_to_id = o.user_id " +
                    "WHERE c.assigned_to_id = ? AND c.status != 'RESOLVED' " +
                    "ORDER BY c.priority DESC, c.date_filed DESC";
        
        logger.info("Fetching complaints assigned to officer ID: " + officerId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, officerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Complaint complaint = extractComplaintFromResultSet(rs);
                    complaints.add(complaint);
                }
            }
            
            logger.info("Found " + complaints.size() + " complaints assigned to officer: " + officerId);
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch complaints for officer: " + officerId, e);
        }
        return complaints;
    }
    
    public boolean assignComplaint(int complaintId, int officerId) {
        String sql = "UPDATE Complaints SET assigned_to_id = ?, status = 'IN_PROGRESS', date_assigned = CURRENT_TIMESTAMP WHERE complaint_id = ? AND status = 'PENDING'";
        
        logger.info("Assigning complaint " + complaintId + " to officer " + officerId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, officerId);
            stmt.setInt(2, complaintId);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("Successfully assigned complaint " + complaintId + " to officer " + officerId);
            } else {
                logger.warning("Failed to assign complaint " + complaintId + " - may not exist or already assigned");
            }
            
            return success;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to assign complaint " + complaintId + " to officer " + officerId, e);
            return false;
        }
    }
    
    public boolean resolveComplaint(int complaintId, String remarks) {
        String sql = "UPDATE Complaints SET status = 'RESOLVED', remarks = ?, date_resolved = CURRENT_TIMESTAMP WHERE complaint_id = ? AND status = 'IN_PROGRESS'";
        
        logger.info("Resolving complaint " + complaintId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, remarks);
            stmt.setInt(2, complaintId);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("Successfully resolved complaint " + complaintId);
            } else {
                logger.warning("Failed to resolve complaint " + complaintId + " - may not exist or not in progress");
            }
            
            return success;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to resolve complaint " + complaintId, e);
            return false;
        }
    }
    
    public Complaint getComplaintById(int complaintId) {
        String sql = "SELECT c.*, u.name as user_name, o.name as officer_name FROM Complaints c " +
                    "JOIN Users u ON c.user_id = u.user_id " +
                    "LEFT JOIN Users o ON c.assigned_to_id = o.user_id " +
                    "WHERE c.complaint_id = ?";
        
        logger.info("Fetching complaint by ID: " + complaintId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, complaintId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Complaint complaint = extractComplaintFromResultSet(rs);
                    logger.info("Found complaint: " + complaintId);
                    return complaint;
                } else {
                    logger.warning("Complaint not found: " + complaintId);
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch complaint by ID: " + complaintId, e);
            return null;
        }
    }
    
    public boolean updateComplaintStatus(int complaintId, String status) {
        String sql = "UPDATE Complaints SET status = ? WHERE complaint_id = ?";
        
        logger.info("Updating complaint " + complaintId + " status to: " + status);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, complaintId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update complaint status: " + complaintId, e);
            return false;
        }
    }
    
    public List<Complaint> getComplaintsByStatus(String status) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT c.*, u.name as user_name, o.name as officer_name " +
                    "FROM Complaints c " +
                    "JOIN Users u ON c.user_id = u.user_id " +
                    "LEFT JOIN Users o ON c.assigned_to_id = o.user_id " +
                    "WHERE c.status = ? ORDER BY c.date_filed DESC";
        
        logger.info("Fetching complaints with status: " + status);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Complaint complaint = extractComplaintFromResultSet(rs);
                    complaints.add(complaint);
                }
            }
            
            logger.info("Found " + complaints.size() + " complaints with status: " + status);
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch complaints with status: " + status, e);
        }
        return complaints;
    }
    
    // Helper method to extract complaint from ResultSet
    private Complaint extractComplaintFromResultSet(ResultSet rs) throws SQLException {
        Complaint complaint = new Complaint();
        complaint.setComplaintId(rs.getInt("complaint_id"));
        complaint.setUserId(rs.getInt("user_id"));
        complaint.setCategory(rs.getString("category"));
        complaint.setDescription(rs.getString("description"));
        complaint.setStatus(rs.getString("status"));
        complaint.setPriority(rs.getString("priority"));
        complaint.setDateFiled(rs.getTimestamp("date_filed"));
        
        // Handle nullable fields
        if (rs.getObject("assigned_to_id") != null) {
            complaint.setAssignedToId(rs.getInt("assigned_to_id"));
        }
        if (rs.getObject("date_assigned") != null) {
            complaint.setDateAssigned(rs.getTimestamp("date_assigned"));
        }
        if (rs.getObject("date_resolved") != null) {
            complaint.setDateResolved(rs.getTimestamp("date_resolved"));
        }
        
        complaint.setRemarks(rs.getString("remarks"));
        complaint.setUserName(rs.getString("user_name"));
        complaint.setAssignedOfficerName(rs.getString("officer_name"));
        
        return complaint;
    }
    
    // Database status check method
    public void checkDatabaseStatus() {
        logger.info("Checking database status...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            logger.info("Database connection successful");
            
            // Check complaints count
            String checkSql = "SELECT COUNT(*) as total FROM Complaints";
            try (PreparedStatement stmt = conn.prepareStatement(checkSql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    logger.info("Total complaints in database: " + rs.getInt("total"));
                }
            }
            
            // Check complaints by status
            String statusSql = "SELECT status, COUNT(*) as count FROM Complaints GROUP BY status";
            try (PreparedStatement stmt = conn.prepareStatement(statusSql);
                 ResultSet rs = stmt.executeQuery()) {
                logger.info("Complaints by status:");
                while (rs.next()) {
                    logger.info("  - " + rs.getString("status") + ": " + rs.getInt("count"));
                }
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database connection failed", e);
        }
    }
}
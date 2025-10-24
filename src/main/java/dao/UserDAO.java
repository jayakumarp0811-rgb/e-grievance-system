package dao;

import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class UserDAO {
    private static final Logger logger = Logger.getLogger(UserDAO.class.getName());
    
    /**
     * Authenticate user with email and password
     */
    public User authenticate(String email, String password) {
        String sql = "SELECT user_id, name, email, password, role, created_at, last_login FROM Users WHERE email = ? AND password = ? AND status = 'ACTIVE'";
        
        logger.info("Authenticating user: " + email);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email.toLowerCase().trim());
            stmt.setString(2, password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = extractUserFromResultSet(rs);
                    
                    // Update last login timestamp
                    updateLastLogin(user.getUserId());
                    
                    logger.info("User authenticated successfully: " + email + " (Role: " + user.getRole() + ")");
                    return user;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Authentication failed for user: " + email, e);
        }
        
        logger.warning("Authentication failed for user: " + email);
        return null;
    }
    
    /**
     * Register a new user
     */
    public boolean register(User user) {
        String sql = "INSERT INTO Users (name, email, password, role, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
        
        logger.info("Registering new user: " + user.getEmail() + " (Role: " + user.getRole() + ")");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getName().trim());
            stmt.setString(2, user.getEmail().toLowerCase().trim());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getRole().toUpperCase());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Retrieve the generated user ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getInt(1));
                    }
                }
                logger.info("User registered successfully with ID: " + user.getUserId());
                return true;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Registration failed for user: " + user.getEmail(), e);
        }
        
        logger.warning("User registration failed: " + user.getEmail());
        return false;
    }
    
    /**
     * Get all officers (OFFICER role users)
     */
    public List<User> getAllOfficers() {
        List<User> officers = new ArrayList<>();
        String sql = "SELECT user_id, name, email, password, role, created_at, last_login FROM Users WHERE role = 'OFFICER' AND status = 'ACTIVE' ORDER BY name";
        
        logger.info("Fetching all active officers");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                officers.add(extractUserFromResultSet(rs));
            }
            
            logger.info("Found " + officers.size() + " active officers");
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch officers", e);
        }
        return officers;
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        String sql = "SELECT user_id, name, email, password, role, created_at, last_login FROM Users WHERE user_id = ? AND status = 'ACTIVE'";
        
        logger.info("Fetching user by ID: " + userId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = extractUserFromResultSet(rs);
                    logger.info("User found: " + user.getEmail() + " (ID: " + userId + ")");
                    return user;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch user by ID: " + userId, e);
        }
        
        logger.warning("User not found with ID: " + userId);
        return null;
    }
    
    /**
     * Check if email already exists
     */
    public boolean checkEmailExists(String email) {
        String sql = "SELECT user_id FROM Users WHERE email = ? AND status = 'ACTIVE'";
        
        logger.info("Checking email existence: " + email);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email.toLowerCase().trim());
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                logger.info("Email " + email + " exists: " + exists);
                return exists;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to check email existence: " + email, e);
        }
        return false;
    }
    
    /**
     * Update user profile
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE Users SET name = ?, email = ?, role = ? WHERE user_id = ? AND status = 'ACTIVE'";
        
        logger.info("Updating user profile: " + user.getUserId());
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getName().trim());
            stmt.setString(2, user.getEmail().toLowerCase().trim());
            stmt.setString(3, user.getRole().toUpperCase());
            stmt.setInt(4, user.getUserId());
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("User profile updated successfully: " + user.getUserId());
            } else {
                logger.warning("User profile update failed: " + user.getUserId());
            }
            
            return success;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update user profile: " + user.getUserId(), e);
            return false;
        }
    }
    
    /**
     * Change user password
     */
    public boolean changePassword(int userId, String newPassword) {
        String sql = "UPDATE Users SET password = ? WHERE user_id = ? AND status = 'ACTIVE'";
        
        logger.info("Changing password for user: " + userId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newPassword);
            stmt.setInt(2, userId);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("Password changed successfully for user: " + userId);
            } else {
                logger.warning("Password change failed for user: " + userId);
            }
            
            return success;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to change password for user: " + userId, e);
            return false;
        }
    }
    
    /**
     * Get all users (for admin purposes)
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, name, email, password, role, created_at, last_login FROM Users WHERE status = 'ACTIVE' ORDER BY role, name";
        
        logger.info("Fetching all active users");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            
            logger.info("Found " + users.size() + " active users");
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch all users", e);
        }
        return users;
    }
    
    /**
     * Deactivate user (soft delete)
     */
    public boolean deactivateUser(int userId) {
        String sql = "UPDATE Users SET status = 'INACTIVE' WHERE user_id = ?";
        
        logger.info("Deactivating user: " + userId);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("User deactivated successfully: " + userId);
            } else {
                logger.warning("User deactivation failed: " + userId);
            }
            
            return success;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to deactivate user: " + userId, e);
            return false;
        }
    }
    
    /**
     * Update last login timestamp
     */
    private void updateLastLogin(int userId) {
        String sql = "UPDATE Users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            
            logger.fine("Last login updated for user: " + userId);
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Failed to update last login for user: " + userId, e);
        }
    }
    
    /**
     * Helper method to extract User from ResultSet
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        
        // Handle additional fields if they exist
        try {
            if (rs.getTimestamp("created_at") != null) {
                user.setCreatedAt(rs.getTimestamp("created_at"));
            }
            if (rs.getTimestamp("last_login") != null) {
                user.setLastLogin(rs.getTimestamp("last_login"));
            }
        } catch (SQLException e) {
            // These fields might not exist in all database schemas
            logger.fine("Optional user fields not available in ResultSet");
        }
        
        return user;
    }
    
    /**
     * Search users by name or email
     */
    public List<User> searchUsers(String searchTerm) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, name, email, password, role, created_at, last_login " +
                    "FROM Users WHERE status = 'ACTIVE' AND (name LIKE ? OR email LIKE ?) " +
                    "ORDER BY name";
        
        logger.info("Searching users with term: " + searchTerm);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUserFromResultSet(rs));
                }
            }
            
            logger.info("Found " + users.size() + " users matching: " + searchTerm);
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to search users with term: " + searchTerm, e);
        }
        return users;
    }
    
    /**
     * Get users by role
     */
    public List<User> getUsersByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, name, email, password, role, created_at, last_login " +
                    "FROM Users WHERE role = ? AND status = 'ACTIVE' ORDER BY name";
        
        logger.info("Fetching users with role: " + role);
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role.toUpperCase());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUserFromResultSet(rs));
                }
            }
            
            logger.info("Found " + users.size() + " users with role: " + role);
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch users by role: " + role, e);
        }
        return users;
    }
}
package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.util.logging.Logger;
import java.util.logging.Level;

public class DatabaseConnection {
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());
    
    // Database configuration constants
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/grievance_system";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "081105";
    
    // Connection pool settings
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 1000;
    
    // Use DataSource for connection pooling in production
    private static DataSource dataSource = null;
    private static boolean useConnectionPool = false;
    
    static {
        initializeDataSource();
    }
    
    /**
     * Initialize DataSource for connection pooling if available
     */
    private static void initializeDataSource() {
        try {
            // Try to get DataSource from JNDI (for application servers)
            InitialContext context = new InitialContext();
            dataSource = (DataSource) context.lookup("java:comp/env/jdbc/grievanceDB");
            useConnectionPool = true;
            logger.info("✅ Connection pool initialized successfully via JNDI");
        } catch (NamingException e) {
            logger.info("ℹ️  JNDI DataSource not found, using direct connection mode");
            useConnectionPool = false;
        }
    }
    
    /**
     * Get database connection with retry mechanism
     */
    public static Connection getConnection() throws SQLException {
        Connection connection = null;
        SQLException lastException = null;
        
        for (int attempt = 1; attempt <= MAX_RETRY_ATTEMPTS; attempt++) {
            try {
                if (useConnectionPool && dataSource != null) {
                    connection = getConnectionFromPool();
                } else {
                    connection = createDirectConnection();
                }
                
                // Test the connection
                if (connection != null && connection.isValid(2)) {
                    logger.fine("✅ Database connection established successfully (Attempt: " + attempt + ")");
                    return connection;
                }
                
            } catch (SQLException e) {
                lastException = e;
                logger.warning("⚠️  Connection attempt " + attempt + " failed: " + e.getMessage());
                
                if (attempt < MAX_RETRY_ATTEMPTS) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new SQLException("Connection interrupted during retry", ie);
                    }
                }
            }
        }
        
        logger.severe("❌ Failed to establish database connection after " + MAX_RETRY_ATTEMPTS + " attempts");
        throw lastException != null ? lastException : new SQLException("Unable to establish database connection");
    }
    
    /**
     * Get connection from connection pool
     */
    private static Connection getConnectionFromPool() throws SQLException {
        try {
            Connection connection = dataSource.getConnection();
            logger.fine("🔗 Connection obtained from connection pool");
            return connection;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get connection from pool", e);
            throw e;
        }
    }
    
    /**
     * Create direct database connection
     */
    private static Connection createDirectConnection() throws SQLException {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Create connection with additional parameters for better performance
            String connectionUrl = DEFAULT_URL + 
                "?useSSL=false" +
                "&allowPublicKeyRetrieval=true" +
                "&useUnicode=true" +
                "&characterEncoding=UTF-8" +
                "&serverTimezone=UTC" +
                "&autoReconnect=true";
            
            Connection connection = DriverManager.getConnection(connectionUrl, DEFAULT_USERNAME, DEFAULT_PASSWORD);
            
            // Set reasonable timeout and other settings
            connection.setNetworkTimeout(java.util.concurrent.Executors.newSingleThreadExecutor(), 5000);
            
            logger.fine("🔗 Direct database connection established");
            return connection;
            
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Please ensure mysql-connector-java is in the classpath.", e);
        }
    }
    
    /**
     * Close connection quietly without throwing exceptions
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    logger.fine("🔌 Database connection closed successfully");
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Error closing database connection", e);
            }
        }
    }
    
    /**
     * Rollback transaction quietly
     */
    public static void rollbackTransaction(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed() && !connection.getAutoCommit()) {
                    connection.rollback();
                    logger.fine("↩️  Transaction rolled back successfully");
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Error rolling back transaction", e);
            }
        }
    }
    
    /**
     * Test database connectivity
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(2);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database connection test failed", e);
            return false;
        }
    }
    
    /**
     * Get database connection info (for debugging)
     */
    public static String getConnectionInfo() {
        StringBuilder info = new StringBuilder();
        info.append("Database Connection Info:\n");
        info.append("• URL: ").append(DEFAULT_URL).append("\n");
        info.append("• Username: ").append(DEFAULT_USERNAME).append("\n");
        info.append("• Connection Pool: ").append(useConnectionPool ? "Enabled" : "Disabled").append("\n");
        info.append("• Driver: MySQL Connector/J").append("\n");
        info.append("• Test Status: ").append(testConnection() ? "Connected" : "Disconnected");
        return info.toString();
    }
    
    /**
     * Set connection to auto-commit mode
     */
    public static void setAutoCommit(Connection connection, boolean autoCommit) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.setAutoCommit(autoCommit);
            logger.fine("Auto-commit set to: " + autoCommit);
        }
    }
}
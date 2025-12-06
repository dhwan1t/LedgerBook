package com.udhaar.persistence;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Singleton database manager for SQLite connections.
 * Handles database initialization and connection lifecycle.
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private static final String DEFAULT_DB_PATH = "data/udhaar.db";
    private String dbPath;
    private Connection connection;

    // Load SQLite JDBC driver
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        }
    }

    private DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
    }

    /**
     * Get the singleton instance with default database path.
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager(DEFAULT_DB_PATH);
        }
        return instance;
    }

    /**
     * Get the singleton instance with custom database path.
     * Useful for testing with in-memory databases.
     */
    public static synchronized DatabaseManager getInstance(String dbPath) {
        if (instance == null) {
            instance = new DatabaseManager(dbPath);
        }
        return instance;
    }

    /**
     * Reset the singleton instance (useful for testing).
     */
    public static synchronized void resetInstance() {
        if (instance != null && instance.connection != null) {
            try {
                instance.connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection during reset: " + e.getMessage());
            }
        }
        instance = null;
    }

    /**
     * Get a database connection, creating it if necessary.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            // Create data directory if it doesn't exist
            if (!dbPath.equals(":memory:")) {
                java.io.File dbFile = new java.io.File(dbPath);
                java.io.File parentDir = dbFile.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
            }

            // Establish connection
            String url = "jdbc:sqlite:" + dbPath;
            connection = DriverManager.getConnection(url);

            // Enable foreign keys
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }
        return connection;
    }

    /**
     * Initialize the database schema.
     */
    public void initializeSchema() throws SQLException {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {

            // Read schema from resources
            String schema = loadSchemaFromResources();

            // Execute schema statements
            String[] statements = schema.split(";");
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }

            System.out.println("Database schema initialized successfully at: " + dbPath);

        } catch (Exception e) {
            throw new SQLException("Failed to initialize database schema", e);
        }
    }

    /**
     * Load schema SQL from resources.
     */
    private String loadSchemaFromResources() throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            if (is == null) {
                throw new Exception("schema.sql not found in resources");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * Close the database connection.
     */
    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Get the current database path.
     */
    public String getDbPath() {
        return dbPath;
    }
}

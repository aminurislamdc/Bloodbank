package com.bubt.bloodbank.database;

import com.bubt.bloodbank.model.BloodStock;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private static volatile boolean initialized = false;

    private DatabaseInitializer() {
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static synchronized void initializeDatabase() throws SQLException {
        if (initialized) {
            return;
        }

        String dbName = DBConnection.getDatabaseName();

        // Step 1: Connect to MySQL server (without selecting a database)
        // and create the database if it does not already exist.
        try (Connection serverConn = DBConnection.getServerConnection()) {
            if (!databaseExists(serverConn, dbName)) {
                System.out.println("Database '" + dbName + "' not found. Creating database...");
                try (Statement stmt = serverConn.createStatement()) {
                    stmt.executeUpdate(
                            "CREATE DATABASE IF NOT EXISTS `" + dbName + "` "
                                    + "CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
                    );
                }
                System.out.println("Database '" + dbName + "' created successfully.");
            }
        }

        // Step 2: Connect to the database and ensure all required tables and initial rows exist.
        try (Connection conn = DBConnection.getDirectConnection()) {
            createTablesIfNotExist(conn);
            seedBloodStockIfMissing(conn);
            seedDefaultAdminIfEmpty(conn);
        }

        initialized = true;
    }

    private static boolean databaseExists(Connection serverConn, String dbName) throws SQLException {
        String sql = "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = ?";
        try (PreparedStatement ps = serverConn.prepareStatement(sql)) {
            ps.setString(1, dbName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void createTablesIfNotExist(Connection conn) throws SQLException {
        String createAdminTable = "CREATE TABLE IF NOT EXISTS Admin ("
                + "admin_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(50) NOT NULL UNIQUE, "
                + "password VARCHAR(100) NOT NULL"
                + ") ENGINE=InnoDB";

        String createDonorTable = "CREATE TABLE IF NOT EXISTS Donor ("
                + "donor_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "age INT NOT NULL, "
                + "gender VARCHAR(20) NOT NULL, "
                + "blood_group VARCHAR(5) NOT NULL, "
                + "phone VARCHAR(20) NOT NULL, "
                + "address VARCHAR(255) NOT NULL, "
                + "last_donation_date DATE NULL"
                + ") ENGINE=InnoDB";

        String createBloodStockTable = "CREATE TABLE IF NOT EXISTS Blood_Stock ("
                + "stock_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "blood_group VARCHAR(5) NOT NULL UNIQUE, "
                + "quantity INT NOT NULL DEFAULT 0"
                + ") ENGINE=InnoDB";

        String createBloodRequestTable = "CREATE TABLE IF NOT EXISTS Blood_Request ("
                + "request_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "patient_name VARCHAR(100) NOT NULL, "
                + "blood_group VARCHAR(5) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "hospital_name VARCHAR(150) NOT NULL, "
                + "contact_number VARCHAR(20) NOT NULL, "
                + "status VARCHAR(20) NOT NULL DEFAULT 'Pending'"
                + ") ENGINE=InnoDB";

        String createDonationTable = "CREATE TABLE IF NOT EXISTS Donation ("
                + "donation_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "donor_id INT NOT NULL, "
                + "donation_date DATE NOT NULL, "
                + "blood_group VARCHAR(5) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "CONSTRAINT fk_donation_donor "
                + "FOREIGN KEY (donor_id) REFERENCES Donor(donor_id) "
                + "ON DELETE CASCADE"
                + ") ENGINE=InnoDB";

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createAdminTable);
            stmt.executeUpdate(createDonorTable);
            stmt.executeUpdate(createBloodStockTable);
            stmt.executeUpdate(createBloodRequestTable);
            stmt.executeUpdate(createDonationTable);
        }
    }

    private static void seedBloodStockIfMissing(Connection conn) throws SQLException {
        String checkSql = "SELECT 1 FROM Blood_Stock WHERE blood_group = ?";
        String insertSql = "INSERT INTO Blood_Stock (blood_group, quantity) VALUES (?, 0)";

        try (PreparedStatement checkPs = conn.prepareStatement(checkSql);
             PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
            for (String bloodGroup : BloodStock.VALID_GROUPS) {
                checkPs.setString(1, bloodGroup);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        insertPs.setString(1, bloodGroup);
                        insertPs.executeUpdate();
                    }
                }
            }
        }
    }

    private static void seedDefaultAdminIfEmpty(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM Admin";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertSql = "INSERT INTO Admin (username, password) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, DEFAULT_ADMIN_USERNAME);
                    ps.setString(2, DEFAULT_ADMIN_PASSWORD);
                    ps.executeUpdate();
                }
                System.out.println("Default admin account created (Username: "
                        + DEFAULT_ADMIN_USERNAME + ", Password: " + DEFAULT_ADMIN_PASSWORD + ").");
            }
        }
    }
}

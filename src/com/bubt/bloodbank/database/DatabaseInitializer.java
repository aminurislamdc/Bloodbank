package com.bubt.bloodbank.database;

import com.bubt.bloodbank.service.PasswordHasher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        try {
            // ১. ডাটাবেস না থাকলে তৈরি করা
            try (Connection serverConn = DBConnection.getServerConnection();
                 Statement stmt = serverConn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DBConnection.DB_NAME);
            } catch (Exception ignored) {
                // ক্লাউড DB-তে আগে থেকেই ডাটাবেস তৈরি থাকলে সরাসরি পরের ধাপে যাবে
            }

            // ২. সবগুলো প্রয়োজনীয় টেবিল অটোমেটিক তৈরি করা
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement()) {

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        user_id INT AUTO_INCREMENT PRIMARY KEY,
                        username VARCHAR(50) UNIQUE NOT NULL,
                        password VARCHAR(255) NOT NULL,
                        full_name VARCHAR(100) NOT NULL,
                        student_id VARCHAR(30),
                        role ENUM('SYS_ADMIN', 'MANAGER', 'MEMBER') NOT NULL DEFAULT 'MEMBER',
                        blood_group VARCHAR(5),
                        age INT DEFAULT 20,
                        weight_kg DOUBLE DEFAULT 55.0,
                        phone VARCHAR(25),
                        address VARCHAR(200),
                        medical_notes VARCHAR(255),
                        last_donation_date DATE NULL,
                        is_available BOOLEAN DEFAULT TRUE,
                        status ENUM('PENDING', 'ACTIVE', 'REJECTED') NOT NULL DEFAULT 'PENDING',
                        must_change_password BOOLEAN DEFAULT FALSE,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS blood_stock (
                        blood_group VARCHAR(5) PRIMARY KEY,
                        units_available INT NOT NULL DEFAULT 0,
                        last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                    )
                """);

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS blood_requests (
                        request_id INT AUTO_INCREMENT PRIMARY KEY,
                        patient_name VARCHAR(100) NOT NULL,
                        blood_group VARCHAR(5) NOT NULL,
                        units_needed INT NOT NULL DEFAULT 1,
                        hospital_name VARCHAR(150) NOT NULL,
                        contact_phone VARCHAR(25) NOT NULL,
                        urgency ENUM('NORMAL', 'URGENT', 'CRITICAL') DEFAULT 'URGENT',
                        status ENUM('PENDING', 'APPROVED', 'FULFILLED', 'REJECTED') DEFAULT 'PENDING',
                        requested_by VARCHAR(50) DEFAULT 'PUBLIC',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS donation_history (
                        donation_id INT AUTO_INCREMENT PRIMARY KEY,
                        donor_username VARCHAR(50),
                        donor_name VARCHAR(100) NOT NULL,
                        blood_group VARCHAR(5) NOT NULL,
                        units_donated INT NOT NULL DEFAULT 1,
                        recipient_info VARCHAR(150),
                        donation_date DATE NOT NULL,
                        verified_by VARCHAR(50) NOT NULL
                    )
                """);

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS audit_logs (
                        log_id INT AUTO_INCREMENT PRIMARY KEY,
                        actor_username VARCHAR(50) NOT NULL,
                        actor_role VARCHAR(30) NOT NULL,
                        action_type VARCHAR(50) NOT NULL,
                        target_entity VARCHAR(100) NOT NULL,
                        description TEXT NOT NULL,
                        action_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                seedDefaultData(conn);
            }
        } catch (Exception e) {
            System.err.println("Database Initialization Warning: " + e.getMessage());
        }
    }

    private static void seedDefaultData(Connection conn) throws Exception {
        // ৮টি ব্লাড গ্রুপ ইনিশিয়ালাইজ করা
        String[] groups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        String stockSql = "INSERT IGNORE INTO blood_stock (blood_group, units_available) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(stockSql)) {
            for (String g : groups) {
                ps.setString(1, g);
                ps.setInt(2, 5); // ডিফল্ট ৫ ব্যাগ স্টক
                ps.executeUpdate();
            }
        }

        // ডিফল্ট SYS_ADMIN ও MANAGER তৈরি করা (যদি না থাকে)
        String checkAdmin = "SELECT COUNT(*) FROM users WHERE role = 'SYS_ADMIN'";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(checkAdmin)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String userSql = """
                    INSERT INTO users (username, password, full_name, student_id, role, blood_group, phone, address, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')
                """;
                try (PreparedStatement ps = conn.prepareStatement(userSql)) {
                    // System Administrator (Login: admin / admin123)
                    ps.setString(1, "admin");
                    ps.setString(2, PasswordHasher.hashPassword("admin123"));
                    ps.setString(3, "Md Aminur Islam");
                    ps.setString(4, "BUBT-ADMIN-01");
                    ps.setString(5, "SYS_ADMIN");
                    ps.setString(6, "O+");
                    ps.setString(7, "01700000000");
                    ps.setString(8, "Mirpur, Dhaka");
                    ps.executeUpdate();

                    // Blood Bank Manager (Login: manager / manager123)
                    ps.setString(1, "manager");
                    ps.setString(2, PasswordHasher.hashPassword("manager123"));
                    ps.setString(3, "Operations Manager");
                    ps.setString(4, "BUBT-MGR-01");
                    ps.setString(5, "MANAGER");
                    ps.setString(6, "A+");
                    ps.setString(7, "01800000000");
                    ps.setString(8, "BUBT Campus, Rupnagar");
                    ps.executeUpdate();
                }
            }
        }
    }
}
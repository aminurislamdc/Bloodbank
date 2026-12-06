package com.bubt.bloodbank.service;

import com.bubt.bloodbank.database.DBConnection;
import com.bubt.bloodbank.model.Admin;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminService {

    public boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        String sql = "SELECT admin_id FROM Admin WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            ps.setString(1, username.trim());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error during login: " + e.getMessage());
            return false;
        }
    }

    public boolean registerAdmin(Admin admin) {
        if (admin == null
                || admin.getUsername() == null || admin.getUsername().trim().isEmpty()
                || admin.getPassword() == null || admin.getPassword().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO Admin (username, password) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            ps.setString(1, admin.getUsername().trim());
            ps.setString(2, admin.getPassword());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Admin registration failed: " + e.getMessage());
            return false;
        }
    }
}
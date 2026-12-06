package com.bubt.bloodbank.service;

import com.bubt.bloodbank.database.DBConnection;
import com.bubt.bloodbank.model.BloodStock;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BloodStockService {

    public void viewAllStock() {
        String sql = "SELECT stock_id, blood_group, quantity FROM Blood_Stock "
                + "ORDER BY stock_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-10s %-15s %-15s %-15s%n",
                    "Stock ID", "Blood Group", "Units (Bags)", "Availability");
            System.out.println("--------------------------------------------------------");
            int totalUnits = 0;
            boolean found = false;
            while (rs.next()) {
                found = true;
                int qty = rs.getInt("quantity");
                totalUnits += qty;
                String status = qty > 0 ? "Available" : "Out of Stock";
                System.out.printf("%-10d %-15s %-15d %-15s%n",
                        rs.getInt("stock_id"),
                        rs.getString("blood_group"),
                        qty,
                        status);
            }
            if (!found) {
                System.out.println("No blood stock records found in database.");
            }
            System.out.println("--------------------------------------------------------");
            System.out.println("Total Blood Units in Stock: " + totalUnits);
        } catch (SQLException e) {
            System.out.println("Error loading blood stock: " + e.getMessage());
        }
    }

    public void viewStockByGroup(String bloodGroup) {
        if (!BloodStock.isValidBloodGroup(bloodGroup)) {
            System.out.println("Invalid blood group: " + bloodGroup);
            return;
        }
        String normalizedGroup = bloodGroup.trim().toUpperCase();
        String sql = "SELECT stock_id, blood_group, quantity FROM Blood_Stock "
                + "WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, normalizedGroup);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("%-10s %-15s %-15s %-15s%n",
                        "Stock ID", "Blood Group", "Units (Bags)", "Availability");
                System.out.println("--------------------------------------------------------");
                if (rs.next()) {
                    int qty = rs.getInt("quantity");
                    String status = qty > 0 ? "Available" : "Out of Stock";
                    System.out.printf("%-10d %-15s %-15d %-15s%n",
                            rs.getInt("stock_id"),
                            rs.getString("blood_group"),
                            qty,
                            status);
                } else {
                    System.out.println("No stock record found for blood group: " + normalizedGroup);
                }
                System.out.println("--------------------------------------------------------");
            }
        } catch (SQLException e) {
            System.out.println("Error checking blood stock: " + e.getMessage());
        }
    }

    public boolean addStock(String bloodGroup, int units) {
        if (!BloodStock.isValidBloodGroup(bloodGroup)) {
            System.out.println("Invalid blood group: " + bloodGroup);
            return false;
        }
        if (units <= 0) {
            System.out.println("Units to add must be greater than zero.");
            return false;
        }
        String sql = "UPDATE Blood_Stock SET quantity = quantity + ? "
                + "WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, units);
            ps.setString(2, bloodGroup.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Failed to add blood stock: " + e.getMessage());
            return false;
        }
    }

    public boolean deductStock(String bloodGroup, int units) {
        if (!BloodStock.isValidBloodGroup(bloodGroup)) {
            System.out.println("Invalid blood group: " + bloodGroup);
            return false;
        }
        if (units <= 0) {
            System.out.println("Units to deduct must be greater than zero.");
            return false;
        }
        String sql = "UPDATE Blood_Stock SET quantity = quantity - ? "
                + "WHERE blood_group = ? AND quantity >= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String normalizedGroup = bloodGroup.trim().toUpperCase();
            ps.setInt(1, units);
            ps.setString(2, normalizedGroup);
            ps.setInt(3, units);

            if (ps.executeUpdate() > 0) {
                return true;
            } else {
                System.out.println("Insufficient stock for blood group " + normalizedGroup + ".");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to deduct blood stock: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStock(String bloodGroup, int units) {
        if (!BloodStock.isValidBloodGroup(bloodGroup)) {
            System.out.println("Invalid blood group: " + bloodGroup);
            return false;
        }
        if (units < 0) {
            System.out.println("Stock quantity cannot be negative.");
            return false;
        }
        String sql = "UPDATE Blood_Stock SET quantity = ? WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, units);
            ps.setString(2, bloodGroup.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Failed to update blood stock: " + e.getMessage());
            return false;
        }
    }

    public int getAvailableUnits(String bloodGroup) {
        if (!BloodStock.isValidBloodGroup(bloodGroup)) {
            return 0;
        }
        String sql = "SELECT quantity FROM Blood_Stock WHERE blood_group = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bloodGroup.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking stock quantity: " + e.getMessage());
        }
        return 0;
    }
    public List<BloodStock> getAllStockList() {
        List<BloodStock> list = new ArrayList<>();
        String sql = "SELECT stock_id, blood_group, quantity FROM Blood_Stock ORDER BY stock_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new BloodStock(
                        rs.getInt("stock_id"),
                        rs.getString("blood_group"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error loading stock list: " + e.getMessage());
        }
        return list;
    }
}
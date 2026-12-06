package com.bubt.bloodbank.service;

import com.bubt.bloodbank.database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DonationService {

    public boolean recordDonation(int donorId, String donationDate, int quantity) {
        if (donorId <= 0) {
            System.out.println("Donor ID must be a positive number.");
            return false;
        }
        if (quantity <= 0) {
            System.out.println("Donated quantity must be greater than zero.");
            return false;
        }

        Date sqlDate;
        try {
            sqlDate = Date.valueOf(donationDate.trim());
        } catch (NullPointerException | IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            return false;
        }

        String fetchDonorSql = "SELECT blood_group FROM Donor WHERE donor_id = ?";
        String insertDonationSql = "INSERT INTO Donation "
                + "(donor_id, donation_date, blood_group, quantity) VALUES (?, ?, ?, ?)";
        String updateDonorSql = "UPDATE Donor SET last_donation_date = "
                + "CASE WHEN last_donation_date IS NULL OR last_donation_date < ? THEN ? ELSE last_donation_date END "
                + "WHERE donor_id = ?";
        String updateStockSql = "UPDATE Blood_Stock SET quantity = quantity + ? "
                + "WHERE blood_group = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }
            conn.setAutoCommit(false);

            String bloodGroup;
            try (PreparedStatement ps = conn.prepareStatement(fetchDonorSql)) {
                ps.setInt(1, donorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        System.out.println("Donor ID not found.");
                        return false;
                    }
                    bloodGroup = rs.getString("blood_group");
                }
            }

            // 1. Insert donation record
            try (PreparedStatement ps = conn.prepareStatement(insertDonationSql)) {
                ps.setInt(1, donorId);
                ps.setDate(2, sqlDate);
                ps.setString(3, bloodGroup);
                ps.setInt(4, quantity);
                ps.executeUpdate();
            }

            // 2. Update donor's last_donation_date if this donation is more recent
            try (PreparedStatement ps = conn.prepareStatement(updateDonorSql)) {
                ps.setDate(1, sqlDate);
                ps.setDate(2, sqlDate);
                ps.setInt(3, donorId);
                ps.executeUpdate();
            }

            // 3. Increment Blood_Stock quantity
            try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                ps.setInt(1, quantity);
                ps.setString(2, bloodGroup);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Blood group not found in stock table: " + bloodGroup);
                    return false;
                }
            }

            conn.commit();
            System.out.println("Donation recorded successfully (" + quantity + " unit(s) of " + bloodGroup + ").");
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.out.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            System.out.println("Failed to record donation: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    System.out.println("Failed to close connection: " + closeEx.getMessage());
                }
            }
        }
    }

    public void viewDonationHistory() {
        String sql = "SELECT d.donation_id, d.donor_id, dn.name, d.blood_group, "
                + "d.quantity, d.donation_date "
                + "FROM Donation d "
                + "JOIN Donor dn ON d.donor_id = dn.donor_id "
                + "ORDER BY d.donation_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            displayDonationTable(rs);
        } catch (SQLException e) {
            System.out.println("Error fetching donations: " + e.getMessage());
        }
    }

    public void viewAllDonations() {
        viewDonationHistory();
    }

    public void viewDonationHistoryByDonor(int donorId) {
        String sql = "SELECT d.donation_id, d.donor_id, dn.name, d.blood_group, "
                + "d.quantity, d.donation_date "
                + "FROM Donation d "
                + "JOIN Donor dn ON d.donor_id = dn.donor_id "
                + "WHERE d.donor_id = ? "
                + "ORDER BY d.donation_date DESC, d.donation_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                displayDonationTable(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error fetching donations for Donor #" + donorId + ": " + e.getMessage());
        }
    }

    public void viewSummaryReport() {
        String groupSql = "SELECT blood_group, COUNT(*) AS donation_count, "
                + "COALESCE(SUM(quantity), 0) AS total_units "
                + "FROM Donation "
                + "GROUP BY blood_group "
                + "ORDER BY blood_group ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(groupSql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n=== DONATION SUMMARY REPORT ===");
            System.out.println("------------------------------------------------------");
            System.out.printf("%-15s | %-18s | %-15s%n",
                    "Blood Group", "Total Donations", "Total Units");
            System.out.println("------------------------------------------------------");

            int grandDonations = 0;
            int grandUnits = 0;
            boolean found = false;

            while (rs.next()) {
                found = true;
                int count = rs.getInt("donation_count");
                int units = rs.getInt("total_units");
                grandDonations += count;
                grandUnits += units;
                System.out.printf("%-15s | %-18d | %-15d%n",
                        rs.getString("blood_group"),
                        count,
                        units);
            }

            if (!found) {
                System.out.println("No donation records available for summary.");
            }
            System.out.println("------------------------------------------------------");
            System.out.printf("%-15s | %-18d | %-15d%n", "TOTAL", grandDonations, grandUnits);
            System.out.println("------------------------------------------------------");
        } catch (SQLException e) {
            System.out.println("Error generating donation summary report: " + e.getMessage());
        }
    }

    private void displayDonationTable(ResultSet rs) throws SQLException {
        String border = "-----------------------------------------------------------------------------------------";
        System.out.println(border);
        System.out.printf("%-12s | %-10s | %-20s | %-8s | %-8s | %-12s%n",
                "Donation ID", "Donor ID", "Donor Name", "Group", "Units", "Date");
        System.out.println(border);

        boolean found = false;
        while (rs.next()) {
            found = true;
            Date donationDate = rs.getDate("donation_date");
            String dateStr = (donationDate != null) ? donationDate.toString() : "N/A";
            String donorName = rs.getString("name");
            String bloodGroup = rs.getString("blood_group");

            System.out.printf("%-12d | %-10d | %-20s | %-8s | %-8d | %-12s%n",
                    rs.getInt("donation_id"),
                    rs.getInt("donor_id"),
                    donorName != null ? donorName : "N/A",
                    bloodGroup != null ? bloodGroup : "N/A",
                    rs.getInt("quantity"),
                    dateStr);
        }

        if (!found) {
            System.out.println("No donation records found.");
        }
        System.out.println(border);
    }
    public List<Object[]> getDonationRows(Integer donorIdFilter) {
        List<Object[]> rows = new ArrayList<>();
        String sql = (donorIdFilter == null)
                ? "SELECT d.donation_id, d.donor_id, dn.name, d.blood_group, d.quantity, d.donation_date "
                + "FROM Donation d JOIN Donor dn ON d.donor_id = dn.donor_id ORDER BY d.donation_id DESC"
                : "SELECT d.donation_id, d.donor_id, dn.name, d.blood_group, d.quantity, d.donation_date "
                + "FROM Donation d JOIN Donor dn ON d.donor_id = dn.donor_id WHERE d.donor_id = ? ORDER BY d.donation_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (donorIdFilter != null) {
                ps.setInt(1, donorIdFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date dt = rs.getDate("donation_date");
                    rows.add(new Object[]{
                            rs.getInt("donation_id"),
                            rs.getInt("donor_id"),
                            rs.getString("name"),
                            rs.getString("blood_group"),
                            rs.getInt("quantity"),
                            dt != null ? dt.toString() : "N/A"
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading donation rows: " + e.getMessage());
        }
        return rows;
    }

    public List<Object[]> getSummaryRows() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT blood_group, COUNT(*) AS donation_count, COALESCE(SUM(quantity), 0) AS total_units "
                + "FROM Donation GROUP BY blood_group ORDER BY blood_group ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                        rs.getString("blood_group"),
                        rs.getInt("donation_count"),
                        rs.getInt("total_units")
                });
            }
        } catch (SQLException e) {
            System.out.println("Error loading summary rows: " + e.getMessage());
        }
        return rows;
    }
}
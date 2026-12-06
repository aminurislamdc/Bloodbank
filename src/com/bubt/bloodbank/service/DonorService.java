package com.bubt.bloodbank.service;

import com.bubt.bloodbank.database.DBConnection;
import com.bubt.bloodbank.model.BloodStock;
import com.bubt.bloodbank.model.Donor;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class DonorService {

    public boolean addDonor(Donor donor) {
        if (donor == null || !BloodStock.isValidBloodGroup(donor.getBloodGroup())) {
            System.out.println("Invalid donor details or blood group.");
            return false;
        }

        String sql = "INSERT INTO Donor "
                + "(name, age, gender, blood_group, phone, address, last_donation_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, donor.getName().trim());
            ps.setInt(2, donor.getAge());
            ps.setString(3, donor.getGender().trim());
            ps.setString(4, donor.getBloodGroup().trim().toUpperCase());
            ps.setString(5, donor.getPhone().trim());
            ps.setString(6, donor.getAddress().trim());

            if (donor.getLastDonationDate() == null
                    || donor.getLastDonationDate().trim().isEmpty()) {
                ps.setNull(7, Types.DATE);
            } else {
                ps.setDate(7, Date.valueOf(donor.getLastDonationDate().trim()));
            }
            return ps.executeUpdate() > 0;
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            return false;
        } catch (SQLException e) {
            System.out.println("Failed to add donor: " + e.getMessage());
            return false;
        }
    }

    public void viewAllDonors() {
        String sql = "SELECT * FROM Donor ORDER BY donor_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            displayDonorTable(rs);
        } catch (SQLException e) {
            System.out.println("Error fetching donors: " + e.getMessage());
        }
    }

    public void searchDonorById(int donorId) {
        String sql = "SELECT * FROM Donor WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                displayDonorTable(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error searching donor by ID: " + e.getMessage());
        }
    }

    public void searchDonorByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Donor name cannot be empty.");
            return;
        }
        String sql = "SELECT * FROM Donor WHERE name LIKE ? ORDER BY donor_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                displayDonorTable(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error searching donor by name: " + e.getMessage());
        }
    }

    public void searchDonorByBloodGroup(String bloodGroup) {
        if (bloodGroup == null || !BloodStock.isValidBloodGroup(bloodGroup)) {
            System.out.println("Invalid blood group.");
            return;
        }
        String sql = "SELECT * FROM Donor WHERE blood_group = ? ORDER BY donor_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bloodGroup.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                displayDonorTable(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error searching donors by blood group: " + e.getMessage());
        }
    }

    public void searchDonorsByBloodGroup(String bloodGroup) {
        searchDonorByBloodGroup(bloodGroup);
    }

    public void searchDonorByGroupAndLocation(String bloodGroup, String location) {
        if (bloodGroup == null || !BloodStock.isValidBloodGroup(bloodGroup)) {
            System.out.println("Invalid blood group.");
            return;
        }
        if (location == null || location.trim().isEmpty()) {
            System.out.println("Location cannot be empty.");
            return;
        }
        String sql = "SELECT * FROM Donor WHERE blood_group = ? AND address LIKE ? ORDER BY donor_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bloodGroup.trim().toUpperCase());
            ps.setString(2, "%" + location.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                displayDonorTable(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error searching donors by blood group and location: " + e.getMessage());
        }
    }

    public boolean updateDonor(Donor donor) {
        if (donor == null || !BloodStock.isValidBloodGroup(donor.getBloodGroup())) {
            System.out.println("Invalid donor details or blood group.");
            return false;
        }

        String sql = "UPDATE Donor SET name = ?, age = ?, gender = ?, blood_group = ?, "
                + "phone = ?, address = ?, last_donation_date = ? WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, donor.getName().trim());
            ps.setInt(2, donor.getAge());
            ps.setString(3, donor.getGender().trim());
            ps.setString(4, donor.getBloodGroup().trim().toUpperCase());
            ps.setString(5, donor.getPhone().trim());
            ps.setString(6, donor.getAddress().trim());

            if (donor.getLastDonationDate() == null
                    || donor.getLastDonationDate().trim().isEmpty()) {
                ps.setNull(7, Types.DATE);
            } else {
                ps.setDate(7, Date.valueOf(donor.getLastDonationDate().trim()));
            }
            ps.setInt(8, donor.getDonorId());

            return ps.executeUpdate() > 0;
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            return false;
        } catch (SQLException e) {
            System.out.println("Failed to update donor: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteDonor(int donorId) {
        String sql = "DELETE FROM Donor WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Failed to delete donor: " + e.getMessage());
            return false;
        }
    }

    private void displayDonorTable(ResultSet rs) throws SQLException {
        boolean found = false;
        String border = "---------------------------------------------------------------------------------------------------------------";
        System.out.println(border);
        System.out.printf("%-5s | %-20s | %-4s | %-8s | %-6s | %-15s | %-20s | %-12s%n",
                "ID", "Name", "Age", "Gender", "Group", "Phone", "Address", "Last Donated");
        System.out.println(border);

        while (rs.next()) {
            found = true;
            Date lastDate = rs.getDate("last_donation_date");
            String dateStr = (lastDate != null) ? lastDate.toString() : "N/A";
            String name = rs.getString("name");
            String gender = rs.getString("gender");
            String group = rs.getString("blood_group");
            String phone = rs.getString("phone");
            String address = rs.getString("address");

            System.out.printf("%-5d | %-20s | %-4d | %-8s | %-6s | %-15s | %-20s | %-12s%n",
                    rs.getInt("donor_id"),
                    name != null ? name : "N/A",
                    rs.getInt("age"),
                    gender != null ? gender : "N/A",
                    group != null ? group : "N/A",
                    phone != null ? phone : "N/A",
                    address != null ? address : "N/A",
                    dateStr);
        }

        if (!found) {
            System.out.println("No donor records found.");
        }
        System.out.println(border);
    }
    public List<Donor> getAllDonorsList() {
        return fetchDonors("SELECT * FROM Donor ORDER BY donor_id ASC");
    }

    public List<Donor> searchDonorsList(String bloodGroup, String location, String keyword) {
        List<Donor> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Donor WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (bloodGroup != null && !bloodGroup.equalsIgnoreCase("ALL") && BloodStock.isValidBloodGroup(bloodGroup)) {
            sql.append(" AND blood_group = ?");
            params.add(bloodGroup.trim().toUpperCase());
        }
        if (location != null && !location.trim().isEmpty()) {
            sql.append(" AND address LIKE ?");
            params.add("%" + location.trim() + "%");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR CAST(donor_id AS CHAR) = ?)");
            params.add("%" + keyword.trim() + "%");
            params.add(keyword.trim());
        }
        sql.append(" ORDER BY donor_id ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("last_donation_date");
                    list.add(new Donor(
                            rs.getInt("donor_id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("blood_group"),
                            rs.getString("phone"),
                            rs.getString("address"),
                            d != null ? d.toString() : ""
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading donor list: " + e.getMessage());
        }
        return list;
    }

    private List<Donor> fetchDonors(String sql) {
        List<Donor> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date d = rs.getDate("last_donation_date");
                list.add(new Donor(
                        rs.getInt("donor_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("blood_group"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        d != null ? d.toString() : ""
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching donors: " + e.getMessage());
        }
        return list;
    }
}
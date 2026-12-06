package com.bubt.bloodbank.service;

import com.bubt.bloodbank.database.DBConnection;
import com.bubt.bloodbank.model.BloodRequest;
import com.bubt.bloodbank.model.BloodStock;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BloodRequestService {

    public boolean submitRequest(BloodRequest request) {
        if (request == null || !BloodStock.isValidBloodGroup(request.getBloodGroup())) {
            System.out.println("Invalid blood group.");
            return false;
        }
        if (request.getPatientName() == null || request.getPatientName().trim().isEmpty()
                || request.getHospitalName() == null || request.getHospitalName().trim().isEmpty()
                || request.getContactNumber() == null || request.getContactNumber().trim().isEmpty()) {
            System.out.println("Patient name, hospital name, and contact number are required.");
            return false;
        }
        if (request.getQuantity() <= 0) {
            System.out.println("Requested quantity must be greater than zero.");
            return false;
        }

        String sql = "INSERT INTO Blood_Request "
                + "(patient_name, blood_group, quantity, hospital_name, "
                + "contact_number, status) VALUES (?, ?, ?, ?, ?, 'Pending')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, request.getPatientName().trim());
            ps.setString(2, request.getBloodGroup().trim().toUpperCase());
            ps.setInt(3, request.getQuantity());
            ps.setString(4, request.getHospitalName().trim());
            ps.setString(5, request.getContactNumber().trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Failed to submit request: " + e.getMessage());
            return false;
        }
    }

    public void viewAllRequests() {
        String sql = "SELECT * FROM Blood_Request ORDER BY request_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            displayRequestTable(rs);
        } catch (SQLException e) {
            System.out.println("Error fetching blood requests: " + e.getMessage());
        }
    }

    public void viewPendingRequests() {
        String sql = "SELECT * FROM Blood_Request WHERE status = 'Pending' "
                + "ORDER BY request_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            displayRequestTable(rs);
        } catch (SQLException e) {
            System.out.println("Error fetching pending requests: " + e.getMessage());
        }
    }

    public boolean approveRequest(int requestId) {
        String fetchRequestSql = "SELECT blood_group, quantity, status FROM Blood_Request "
                + "WHERE request_id = ? FOR UPDATE";
        String deductStockSql = "UPDATE Blood_Stock SET quantity = quantity - ? "
                + "WHERE blood_group = ? AND quantity >= ?";
        String updateStatusSql = "UPDATE Blood_Request SET status = 'Approved' "
                + "WHERE request_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }
            conn.setAutoCommit(false);

            String bloodGroup;
            int requestedQty;
            try (PreparedStatement ps = conn.prepareStatement(fetchRequestSql)) {
                ps.setInt(1, requestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        System.out.println("Request ID not found.");
                        return false;
                    }
                    String status = rs.getString("status");
                    if (!"Pending".equalsIgnoreCase(status)) {
                        conn.rollback();
                        System.out.println("Request is already " + status + ".");
                        return false;
                    }
                    bloodGroup = rs.getString("blood_group");
                    requestedQty = rs.getInt("quantity");
                }
            }

            // 1. Deduct stock only if sufficient units exist
            try (PreparedStatement ps = conn.prepareStatement(deductStockSql)) {
                ps.setInt(1, requestedQty);
                ps.setString(2, bloodGroup);
                ps.setInt(3, requestedQty);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    System.out.println("Insufficient blood stock for " + bloodGroup + ".");
                    return false;
                }
            }

            // 2. Mark request as Approved
            try (PreparedStatement ps = conn.prepareStatement(updateStatusSql)) {
                ps.setInt(1, requestId);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Request #" + requestId + " approved (" + requestedQty + " unit(s) of " + bloodGroup + " deducted).");
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.out.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            System.out.println("Failed to approve request: " + e.getMessage());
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

    public boolean rejectRequest(int requestId) {
        String sql = "UPDATE Blood_Request SET status = 'Rejected' "
                + "WHERE request_id = ? AND status = 'Pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            if (ps.executeUpdate() > 0) {
                System.out.println("Request #" + requestId + " rejected.");
                return true;
            } else {
                System.out.println("Request not found or already processed.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Failed to reject request: " + e.getMessage());
            return false;
        }
    }

    private void displayRequestTable(ResultSet rs) throws SQLException {
        boolean found = false;
        String border = "----------------------------------------------------------------------------------------------------";
        System.out.println(border);
        System.out.printf("%-6s | %-20s | %-6s | %-5s | %-22s | %-15s | %-10s%n",
                "ID", "Patient Name", "Group", "Units", "Hospital", "Contact", "Status");
        System.out.println(border);

        while (rs.next()) {
            found = true;
            String patient = rs.getString("patient_name");
            String group = rs.getString("blood_group");
            String hospital = rs.getString("hospital_name");
            String contact = rs.getString("contact_number");
            String status = rs.getString("status");

            System.out.printf("%-6d | %-20s | %-6s | %-5d | %-22s | %-15s | %-10s%n",
                    rs.getInt("request_id"),
                    patient != null ? patient : "N/A",
                    group != null ? group : "N/A",
                    rs.getInt("quantity"),
                    hospital != null ? hospital : "N/A",
                    contact != null ? contact : "N/A",
                    status != null ? status : "N/A");
        }

        if (!found) {
            System.out.println("No blood request records found.");
        }
        System.out.println(border);
    }
    public List<BloodRequest> getRequestsList(boolean pendingOnly) {
        List<BloodRequest> list = new ArrayList<>();
        String sql = pendingOnly
                ? "SELECT * FROM Blood_Request WHERE status = 'Pending' ORDER BY request_id ASC"
                : "SELECT * FROM Blood_Request ORDER BY request_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BloodRequest req = new BloodRequest(
                        rs.getString("patient_name"),
                        rs.getString("blood_group"),
                        rs.getInt("quantity"),
                        rs.getString("hospital_name"),
                        rs.getString("contact_number")
                );
                req.setRequestId(rs.getInt("request_id"));
                req.setStatus(rs.getString("status"));
                list.add(req);
            }
        } catch (SQLException e) {
            System.out.println("Error loading request list: " + e.getMessage());
        }
        return list;
    }
}
package com.bubt.bloodbank.service;

import com.bubt.bloodbank.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AuditLogger {

    public static void logCurrent(String actionType, String targetEntity, String description) {
        log(SessionManager.getUsername(), SessionManager.getRole(), actionType, targetEntity, description);
    }

    public static void log(String actorUsername, String actorRole, String actionType, String targetEntity, String description) {
        Thread silentThread = new Thread(() -> {
            String sql = "INSERT INTO audit_logs (actor_username, actor_role, action_type, target_entity, description) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, actorUsername != null ? actorUsername : "guest");
                ps.setString(2, actorRole != null ? actorRole : "PUBLIC_GUEST");
                ps.setString(3, actionType);
                ps.setString(4, targetEntity);
                ps.setString(5, description);
                ps.executeUpdate();
            } catch (Exception ignored) {
                // Silent failure: ইউজার বা ম্যানেজারের স্ক্রিনে কখনোই এরর বা পপ-আপ দেখাবে না
            }
        });
        silentThread.setDaemon(true);
        silentThread.start();
    }
}
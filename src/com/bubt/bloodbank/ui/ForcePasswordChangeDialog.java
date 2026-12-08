package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.database.DBConnection;
import com.bubt.bloodbank.service.AuditLogger;
import com.bubt.bloodbank.service.PasswordHasher;
import com.bubt.bloodbank.service.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ForcePasswordChangeDialog extends JDialog {
    private JPasswordField newPassField;
    private JPasswordField confirmPassField;

    public ForcePasswordChangeDialog(Frame parent) {
        super(parent, "Security Update Required", true);
        setSize(400, 290);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Set Your New Password");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.BRAND_RED);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setBackground(Color.WHITE);
        newPassField = ModernComponents.createPasswordField();
        confirmPassField = ModernComponents.createPasswordField();

        form.add(new JLabel("New Password (min 6 characters):"));
        form.add(newPassField);
        form.add(new JLabel("Confirm New Password:"));
        form.add(confirmPassField);
        root.add(form, BorderLayout.CENTER);

        JButton saveBtn = ModernComponents.createButton("Update Password & Continue", UITheme.SUCCESS_GREEN, Color.WHITE);
        saveBtn.addActionListener(e -> updatePassword());
        root.add(saveBtn, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void updatePassword() {
        String p1 = new String(newPassField.getPassword());
        String p2 = new String(confirmPassField.getPassword());

        if (p1.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.", "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "UPDATE users SET password = ?, must_change_password = FALSE WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordHasher.hashPassword(p1));
            ps.setInt(2, SessionManager.getUserId());
            ps.executeUpdate();

            SessionManager.setMustChangePassword(false);
            AuditLogger.logCurrent("PASSWORD_CHANGED", "USER:" + SessionManager.getUsername(), "User updated temporary password");
            JOptionPane.showMessageDialog(this, "Password updated successfully!", "Security Updated", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update password: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
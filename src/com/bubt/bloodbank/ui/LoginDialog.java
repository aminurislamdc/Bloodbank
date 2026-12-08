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
import java.sql.ResultSet;

public class LoginDialog extends JDialog {
    private JComboBox<String> roleCombo;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private boolean loginSuccess = false;

    public LoginDialog(Frame parent) {
        super(parent, "Portal Authentication", true);
        setSize(420, 410);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel("Sign In to Blood Bank Portal");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Select your assigned portal role to continue");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        header.add(title);
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 0, 14, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0;
        form.add(createLabel("Portal Role"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 12, 0);
        roleCombo = new JComboBox<>(new String[]{
                "Donor / Recipient (Member)",
                "Blood Bank Manager",
                "System Administrator"
        });
        roleCombo.setFont(UITheme.FONT_BODY);
        roleCombo.setBackground(Color.WHITE);
        form.add(roleCombo, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(createLabel("Username"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 12, 0);
        usernameField = ModernComponents.createTextField();
        form.add(usernameField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(createLabel("Password"), gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 6, 0);
        passwordField = ModernComponents.createPasswordField();
        form.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        JCheckBox showPass = new JCheckBox("Show Password");
        showPass.setFont(UITheme.FONT_SMALL);
        showPass.setBackground(Color.WHITE);
        showPass.setForeground(UITheme.TEXT_MUTED);
        char defaultEcho = passwordField.getEchoChar();
        showPass.addActionListener(e -> passwordField.setEchoChar(showPass.isSelected() ? (char) 0 : defaultEcho));
        form.add(showPass, gbc);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton cancelBtn = ModernComponents.createOutlineButton("Cancel", UITheme.TEXT_MUTED);
        JButton loginBtn = ModernComponents.createButton("Sign In", UITheme.PRIMARY_BLUE, Color.WHITE);

        cancelBtn.addActionListener(e -> dispose());
        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        actions.add(cancelBtn);
        actions.add(loginBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        return lbl;
    }

    private String getSelectedDbRole() {
        return switch (roleCombo.getSelectedIndex()) {
            case 1 -> SessionManager.ROLE_MANAGER;
            case 2 -> SessionManager.ROLE_SYS_ADMIN;
            default -> SessionManager.ROLE_MEMBER;
        };
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String selectedRole = getSelectedDbRole();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT user_id, username, password, full_name, role, blood_group, status, must_change_password FROM users WHERE username = ? AND role = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, selectedRole);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    String status = rs.getString("status");

                    if (!PasswordHasher.verifyPassword(password, storedHash)) {
                        AuditLogger.log(username, selectedRole, "FAILED_LOGIN", "AUTH_PORTAL", "Invalid password attempt");
                        JOptionPane.showMessageDialog(this, "Invalid credentials. Please try again.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if ("PENDING".equalsIgnoreCase(status)) {
                        JOptionPane.showMessageDialog(this,
                                "Your registration is currently PENDING verification by Blood Bank Management.\nPlease check back after approval.",
                                "Account Pending Approval", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    if ("REJECTED".equalsIgnoreCase(status)) {
                        JOptionPane.showMessageDialog(this,
                                "Your account application was declined by Management. Contact BUBT Blood Bank desk.",
                                "Access Denied", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    int id = rs.getInt("user_id");
                    String fullName = rs.getString("full_name");
                    String bg = rs.getString("blood_group");
                    boolean mustChange = rs.getBoolean("must_change_password");

                    SessionManager.login(id, username, fullName, selectedRole, bg, mustChange);
                    AuditLogger.logCurrent("LOGIN", "AUTH_PORTAL", "Successful login as " + selectedRole);

                    loginSuccess = true;
                    dispose();
                } else {
                    AuditLogger.log(username, selectedRole, "FAILED_LOGIN", "AUTH_PORTAL", "Username or role mismatch");
                    JOptionPane.showMessageDialog(this, "Account not found for the selected portal role.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database connection error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isLoginSuccess() {
        return loginSuccess;
    }
}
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
import java.sql.SQLIntegrityConstraintViolationException;

public class MemberRegistrationDialog extends JDialog {
    private final boolean directApprove;
    private JTextField fullNameField, studentIdField, ageField, weightField, phoneField, addressField, medicalField, usernameField;
    private JComboBox<String> bloodGroupCombo;
    private JPasswordField passwordField;

    public MemberRegistrationDialog(Frame parent) {
        this(parent, false);
    }

    public MemberRegistrationDialog(Frame parent, boolean directApprove) {
        super(parent, directApprove ? "Register & Approve New Member" : "Donor / Member Registration", true);
        this.directApprove = directApprove;
        setSize(520, 620);
        setLocationRelativeTo(parent);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 3));
        header.setBackground(Color.WHITE);
        JLabel title = new JLabel(directApprove ? "Create Pre-Approved Member Account" : "Register as Donor / Community Member");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel(directApprove
                ? "Direct Staff Entry — Member account will be activated immediately."
                : "Your details will be verified by Blood Bank Management before activation.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        header.add(title);
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(10, 2, 12, 10));
        grid.setBackground(Color.WHITE);

        fullNameField = ModernComponents.createTextField();
        studentIdField = ModernComponents.createTextField();
        bloodGroupCombo = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        bloodGroupCombo.setBackground(Color.WHITE);
        ageField = ModernComponents.createTextField();
        weightField = ModernComponents.createTextField();
        phoneField = ModernComponents.createTextField();
        addressField = ModernComponents.createTextField();
        medicalField = ModernComponents.createTextField();
        usernameField = ModernComponents.createTextField();
        passwordField = ModernComponents.createPasswordField();

        grid.add(createLabel("Full Name *"));
        grid.add(fullNameField);

        grid.add(createLabel("Student ID / NID *"));
        grid.add(studentIdField);

        grid.add(createLabel("Blood Group *"));
        grid.add(bloodGroupCombo);

        grid.add(createLabel("Age (Years) *"));
        grid.add(ageField);

        grid.add(createLabel("Weight (kg) *"));
        grid.add(weightField);

        grid.add(createLabel("Contact Phone *"));
        grid.add(phoneField);

        grid.add(createLabel("Present Address *"));
        grid.add(addressField);

        grid.add(createLabel("Medical Notes (Optional)"));
        grid.add(medicalField);

        grid.add(createLabel("Username *"));
        grid.add(usernameField);

        grid.add(createLabel("Password *"));
        grid.add(passwordField);

        root.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new GridLayout(1, 2, 12, 0));
        footer.setBackground(Color.WHITE);
        JButton cancelBtn = ModernComponents.createOutlineButton("Cancel", UITheme.TEXT_MUTED);
        JButton submitBtn = ModernComponents.createButton(
                directApprove ? "Create & Activate" : "Submit Application",
                directApprove ? UITheme.SUCCESS_GREEN : UITheme.BRAND_RED,
                Color.WHITE);

        cancelBtn.addActionListener(e -> dispose());
        submitBtn.addActionListener(e -> submitRegistration());

        footer.add(cancelBtn);
        footer.add(submitBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        return lbl;
    }

    private void submitRegistration() {
        String fullName = fullNameField.getText().trim();
        String studentId = studentIdField.getText().trim();
        String bloodGroup = (String) bloodGroupCombo.getSelectedItem();
        String ageStr = ageField.getText().trim();
        String weightStr = weightField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String medical = medicalField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (fullName.isEmpty() || studentId.isEmpty() || ageStr.isEmpty() || weightStr.isEmpty()
                || phone.isEmpty() || address.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required (*) fields.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int age;
        double weight;
        try {
            age = Integer.parseInt(ageStr);
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age and Weight must be valid numbers.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (age < 18 || weight < 45) {
            JOptionPane.showMessageDialog(this, "Minimum age 18 and weight 45 kg required for blood donation eligibility.", "Eligibility Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String initialStatus = directApprove ? "ACTIVE" : "PENDING";
        String sql = """
            INSERT INTO users (username, password, full_name, student_id, role, blood_group, age, weight_kg, phone, address, medical_notes, status)
            VALUES (?, ?, ?, ?, 'MEMBER', ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, PasswordHasher.hashPassword(password));
            ps.setString(3, fullName);
            ps.setString(4, studentId);
            ps.setString(5, bloodGroup);
            ps.setInt(6, age);
            ps.setDouble(7, weight);
            ps.setString(8, phone);
            ps.setString(9, address);
            ps.setString(10, medical.isEmpty() ? "None" : medical);
            ps.setString(11, initialStatus);

            ps.executeUpdate();

            if (directApprove) {
                AuditLogger.logCurrent("MEMBER_DIRECT_CREATED", "USER:" + username,
                        "Staff directly created & approved member (" + fullName + ", " + bloodGroup + ")");
                JOptionPane.showMessageDialog(this,
                        "Member account '" + username + "' created and activated immediately!",
                        "Member Activated", JOptionPane.INFORMATION_MESSAGE);
            } else {
                AuditLogger.log(username, "PUBLIC_GUEST", "MEMBER_REGISTERED", "USER:" + username,
                        "New member application submitted (" + fullName + ", " + bloodGroup + ")");
                JOptionPane.showMessageDialog(this,
                        "Application submitted successfully!\nYour status is PENDING until Blood Bank Management verifies and approves your profile.",
                        "Registration Submitted", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();

        } catch (SQLIntegrityConstraintViolationException dup) {
            JOptionPane.showMessageDialog(this, "Username '" + username + "' is already taken. Choose another.", "Duplicate Username", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving registration: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
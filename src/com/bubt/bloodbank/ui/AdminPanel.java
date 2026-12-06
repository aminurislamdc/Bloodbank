package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.model.Admin;
import com.bubt.bloodbank.service.AdminService;
import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class AdminPanel extends JPanel {
    private final AdminService adminService = new AdminService();
    private final MainDashboardFrame parentFrame;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);

    private final JTextField loginUserField = new JTextField(16);
    private final JPasswordField loginPassField = new JPasswordField(16);

    private final JTextField newAdminUserField = new JTextField(16);
    private final JPasswordField newAdminPassField = new JPasswordField(16);
    private final JLabel loggedAdminLabel = new JLabel("Logged in as: Admin");

    public AdminPanel(MainDashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new GridBagLayout());
        setBackground(UITheme.BG_LIGHT);

        cardContainer.add(createLoginView(), "LOGIN");
        cardContainer.add(createGovernanceView(), "GOVERNANCE");

        add(cardContainer, new GridBagConstraints());
        cardLayout.show(cardContainer, "LOGIN");
    }

    private JPanel createLoginView() {
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(UITheme.CARD_WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Admin Authentication"),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel header = new JLabel("Admin Login");
        header.setFont(UITheme.TITLE_FONT);
        header.setForeground(UITheme.PRIMARY_RED);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        box.add(header, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        box.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        box.add(loginUserField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        box.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        box.add(loginPassField, gbc);

        JButton loginBtn = UITheme.createActionButton("Login as Admin", UITheme.PRIMARY_RED);
        loginBtn.addActionListener(e -> handleLogin());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        box.add(loginBtn, gbc);

        return box;
    }

    private JPanel createGovernanceView() {
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(UITheme.CARD_WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Admin Governance & Account Management"),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        loggedAdminLabel.setFont(UITheme.TITLE_FONT);
        loggedAdminLabel.setForeground(UITheme.ACCENT_GREEN);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        box.add(loggedAdminLabel, gbc);

        JLabel info = new JLabel("Admin privileges unlocked across Stock, Donors, Requests & Donations tabs.");
        info.setFont(UITheme.REGULAR_FONT);
        gbc.gridy = 1;
        box.add(info, gbc);

        JLabel regTitle = new JLabel("Register New Admin Account");
        regTitle.setFont(UITheme.SUBTITLE_FONT);
        gbc.gridy = 2;
        box.add(regTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 3;
        box.add(new JLabel("New Username:"), gbc);
        gbc.gridx = 1;
        box.add(newAdminUserField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        box.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        box.add(newAdminPassField, gbc);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setBackground(UITheme.CARD_WHITE);

        JButton regBtn = UITheme.createActionButton("Register Admin", UITheme.ACCENT_BLUE);
        JButton logoutBtn = UITheme.createActionButton("Logout", UITheme.PRIMARY_RED);

        regBtn.addActionListener(e -> handleRegisterAdmin());
        logoutBtn.addActionListener(e -> handleLogout());

        btnRow.add(regBtn);
        btnRow.add(logoutBtn);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        box.add(btnRow, gbc);

        return box;
    }

    private void handleLogin() {
        String user = loginUserField.getText().trim();
        String pass = new String(loginPassField.getPassword());

        if (adminService.login(user, pass)) {
            loggedAdminLabel.setText("Logged in as: " + user);
            loginUserField.setText("");
            loginPassField.setText("");
            parentFrame.setAdminLoggedIn(true, user);
            cardLayout.show(cardContainer, "GOVERNANCE");
            JOptionPane.showMessageDialog(this, "Welcome, " + user + "! Admin controls are now active.");
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegisterAdmin() {
        String user = newAdminUserField.getText().trim();
        String pass = new String(newAdminPassField.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password cannot be empty.");
            return;
        }
        if (adminService.registerAdmin(new Admin(user, pass))) {
            JOptionPane.showMessageDialog(this, "New admin '" + user + "' registered successfully!");
            newAdminUserField.setText("");
            newAdminPassField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed (username may already exist).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        parentFrame.setAdminLoggedIn(false, null);
        cardLayout.show(cardContainer, "LOGIN");
        JOptionPane.showMessageDialog(this, "Logged out from Admin mode.");
    }
}
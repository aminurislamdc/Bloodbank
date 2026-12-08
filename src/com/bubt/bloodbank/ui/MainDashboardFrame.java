package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.database.DBConnection;
import com.bubt.bloodbank.service.AuditLogger;
import com.bubt.bloodbank.service.PasswordHasher;
import com.bubt.bloodbank.service.SessionManager;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class MainDashboardFrame extends JFrame {
    private JPanel sidebarMenuPanel;
    private JPanel contentCards;
    private CardLayout cardLayout;
    private JPanel topRightAuthPanel;
    private JLabel dbStatusLabel;

    // Tables & Models
    private DefaultTableModel donorsModel, requestsModel, historyModel, pendingModel, activeMembersModel, staffModel, auditModel;
    private JPanel stockGridPanel;
    private JLabel lowStockBanner;
    private JComboBox<String> donorBloodFilter;
    private JComboBox<String> auditRoleFilter;

    // Helper class for Dropdown User Selection
    private static class MemberOption {
        final int userId;
        final String username;
        final String fullName;
        final String bloodGroup;
        final String phone;
        final boolean isOther;

        MemberOption(int userId, String username, String fullName, String bloodGroup, String phone, boolean isOther) {
            this.userId = userId;
            this.username = username;
            this.fullName = fullName;
            this.bloodGroup = bloodGroup;
            this.phone = phone;
            this.isOther = isOther;
        }

        @Override
        public String toString() {
            if (isOther) {
                return "Other / Manual Entry (Type Name & Details)";
            }
            return username + " — " + fullName + " [" + bloodGroup + "]";
        }
    }

    public MainDashboardFrame() {
        setTitle("BUBT Blood Bank Management System");
        setSize(1240, 760);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initLayout();
        refreshAllData();
    }

    private void initLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.MAIN_BG);

        // ================= TOP HEADER BAR =================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JPanel brandLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandLeft.setBackground(Color.WHITE);
        JLabel logoBox = new JLabel(" + ", SwingConstants.CENTER);
        logoBox.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoBox.setOpaque(true);
        logoBox.setBackground(UITheme.BRAND_RED);
        logoBox.setForeground(Color.WHITE);
        logoBox.setPreferredSize(new Dimension(32, 32));

        JLabel brandTitle = new JLabel("Blood Bank System");
        brandTitle.setFont(UITheme.FONT_BRAND);
        brandTitle.setForeground(UITheme.TEXT_PRIMARY);

        dbStatusLabel = new JLabel(" ● Checking DB ");
        dbStatusLabel.setFont(UITheme.FONT_SMALL);
        dbStatusLabel.setOpaque(true);
        dbStatusLabel.setBorder(new EmptyBorder(4, 8, 4, 8));

        brandLeft.add(logoBox);
        brandLeft.add(brandTitle);
        brandLeft.add(dbStatusLabel);

        topRightAuthPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topRightAuthPanel.setBackground(Color.WHITE);
        rebuildTopRightControls();

        topBar.add(brandLeft, BorderLayout.WEST);
        topBar.add(topRightAuthPanel, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ================= LEFT SIDEBAR =================
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(16, 12, 16, 12));

        sidebarMenuPanel = new JPanel();
        sidebarMenuPanel.setLayout(new BoxLayout(sidebarMenuPanel, BoxLayout.Y_AXIS));
        sidebarMenuPanel.setBackground(UITheme.SIDEBAR_BG);

        JButton syncBtn = ModernComponents.createButton("Sync Live Data", UITheme.PRIMARY_BLUE, Color.WHITE);
        syncBtn.addActionListener(e -> refreshAllData());

        sidebar.add(sidebarMenuPanel, BorderLayout.NORTH);
        sidebar.add(syncBtn, BorderLayout.SOUTH);
        root.add(sidebar, BorderLayout.WEST);

        // ================= MAIN CONTENT CARDS =================
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(UITheme.MAIN_BG);
        contentCards.setBorder(new EmptyBorder(18, 20, 18, 20));

        rebuildViewsAndSidebar();
        root.add(contentCards, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void rebuildTopRightControls() {
        topRightAuthPanel.removeAll();
        if (!SessionManager.isLoggedIn()) {
            JLabel guestBadge = new JLabel(" GUEST MODE ");
            guestBadge.setFont(UITheme.FONT_BOLD);
            guestBadge.setOpaque(true);
            guestBadge.setBackground(new Color(241, 245, 249));
            guestBadge.setForeground(UITheme.TEXT_MUTED);
            guestBadge.setBorder(new CompoundBorder(
                    new LineBorder(UITheme.BORDER_COLOR, 1, true),
                    new EmptyBorder(6, 12, 6, 12)
            ));

            JButton regBtn = ModernComponents.createOutlineButton("Register as Guest / Donor", UITheme.BRAND_RED);
            regBtn.addActionListener(e -> {
                new MemberRegistrationDialog(this, false).setVisible(true);
                refreshAllData();
            });

            JButton loginBtn = ModernComponents.createButton("Login", UITheme.PRIMARY_BLUE, Color.WHITE);
            loginBtn.addActionListener(e -> {
                LoginDialog dlg = new LoginDialog(this);
                dlg.setVisible(true);
                if (dlg.isLoginSuccess()) {
                    if (SessionManager.isMustChangePassword()) {
                        new ForcePasswordChangeDialog(this).setVisible(true);
                    }
                    rebuildTopRightControls();
                    rebuildViewsAndSidebar();
                    refreshAllData();
                }
            });

            topRightAuthPanel.add(guestBadge);
            topRightAuthPanel.add(regBtn);
            topRightAuthPanel.add(loginBtn);
        } else {
            JLabel roleBadge = new JLabel(" " + SessionManager.getRoleDisplayBadge() + " ");
            roleBadge.setFont(UITheme.FONT_BOLD);
            roleBadge.setOpaque(true);
            roleBadge.setBackground(SessionManager.isSysAdmin() ? new Color(254, 226, 226) : UITheme.SUCCESS_BG);
            roleBadge.setForeground(SessionManager.isSysAdmin() ? UITheme.BRAND_RED : UITheme.SUCCESS_GREEN);
            roleBadge.setBorder(new EmptyBorder(7, 12, 7, 12));

            JButton logoutBtn = ModernComponents.createButton("Logout", UITheme.BRAND_RED, Color.WHITE);
            logoutBtn.addActionListener(e -> {
                AuditLogger.logCurrent("LOGOUT", "AUTH_PORTAL", "User logged out");
                SessionManager.logout();
                rebuildTopRightControls();
                rebuildViewsAndSidebar();
                refreshAllData();
            });

            topRightAuthPanel.add(roleBadge);
            topRightAuthPanel.add(logoutBtn);
        }
        topRightAuthPanel.revalidate();
        topRightAuthPanel.repaint();
    }

    private void rebuildViewsAndSidebar() {
        sidebarMenuPanel.removeAll();
        contentCards.removeAll();

        addNavItem("Dashboard & Stock", "STOCK", buildDashboardStockPanel());
        addNavItem("Donors Directory", "DONORS", buildDonorsDirectoryPanel());
        addNavItem("Blood Requests", "REQUESTS", buildBloodRequestsPanel());
        addNavItem("Donation History", "HISTORY", buildDonationHistoryPanel());

        if (SessionManager.isLoggedIn()) {
            addNavItem("My Profile", "MY_PROFILE", buildMemberProfilePanel());
        }

        if (SessionManager.isStaff()) {
            addNavItem("Approvals & Members", "APPROVALS", buildApprovalsAndMembersPanel());
        }

        if (SessionManager.isSysAdmin()) {
            addNavItem("System Governance", "GOVERNANCE", buildSystemGovernancePanel());
            addNavItem("System Audit Logs", "AUDIT_LOGS", buildAuditLogsPanel());
        }

        cardLayout.show(contentCards, "STOCK");
        sidebarMenuPanel.revalidate();
        sidebarMenuPanel.repaint();
    }

    private void addNavItem(String label, String cardKey, JPanel panel) {
        contentCards.add(panel, cardKey);

        JButton btn = new JButton(label);
        btn.setFont(UITheme.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(216, 42));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));

        btn.addActionListener(e -> {
            for (Component c : sidebarMenuPanel.getComponents()) {
                if (c instanceof JButton b) b.setBackground(UITheme.SIDEBAR_BG);
            }
            btn.setBackground(UITheme.BRAND_RED);
            cardLayout.show(contentCards, cardKey);
            refreshAllData();
        });

        sidebarMenuPanel.add(btn);
        sidebarMenuPanel.add(Box.createVerticalStrut(6));
    }

    // =========================================================================
    // 1. DASHBOARD & STOCK PANEL (Add Units + Set Exact Units)
    // =========================================================================
    private JPanel buildDashboardStockPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.MAIN_BG);

        JPanel topArea = new JPanel(new BorderLayout(0, 8));
        topArea.setBackground(UITheme.MAIN_BG);
        JLabel title = new JLabel("Live Blood Inventory & Emergency Availability");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        topArea.add(title, BorderLayout.NORTH);

        lowStockBanner = new JLabel();
        lowStockBanner.setFont(UITheme.FONT_BOLD);
        lowStockBanner.setOpaque(true);
        lowStockBanner.setBackground(UITheme.WARNING_BG);
        lowStockBanner.setForeground(UITheme.WARNING_AMBER);
        lowStockBanner.setBorder(new EmptyBorder(8, 12, 8, 12));
        lowStockBanner.setVisible(false);
        topArea.add(lowStockBanner, BorderLayout.SOUTH);
        panel.add(topArea, BorderLayout.NORTH);

        stockGridPanel = new JPanel(new GridLayout(2, 4, 14, 14));
        stockGridPanel.setBackground(UITheme.MAIN_BG);
        panel.add(stockGridPanel, BorderLayout.CENTER);

        if (SessionManager.isStaff()) {
            JPanel controlCard = ModernComponents.createCard();
            controlCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
            JLabel lbl = new JLabel("Stock Management:");
            lbl.setFont(UITheme.FONT_BOLD);

            JComboBox<String> bgBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
            JTextField unitsField = ModernComponents.createTextField();
            unitsField.setPreferredSize(new Dimension(80, 32));

            JButton addUnitsBtn = ModernComponents.createButton("+ Add to Stock", UITheme.SUCCESS_GREEN, Color.WHITE);
            JButton setExactBtn = ModernComponents.createButton("Set Exact Stock", UITheme.PRIMARY_BLUE, Color.WHITE);

            // Option 1: Add value to existing stock
            addUnitsBtn.addActionListener(e -> {
                String bg = (String) bgBox.getSelectedItem();
                try {
                    int addVal = Integer.parseInt(unitsField.getText().trim());
                    if (addVal <= 0) throw new NumberFormatException();
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement("UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group = ?")) {
                        ps.setInt(1, addVal);
                        ps.setString(2, bg);
                        ps.executeUpdate();
                        AuditLogger.logCurrent("STOCK_ADDED", "BLOOD_GROUP:" + bg, "Added " + addVal + " bag(s) to " + bg + " stock");
                        unitsField.setText("");
                        refreshAllData();
                        JOptionPane.showMessageDialog(this, "Added " + addVal + " bag(s) to " + bg + " stock.", "Stock Added", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Enter a valid positive integer to add.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Stock add failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Option 2: Set exact value
            setExactBtn.addActionListener(e -> {
                String bg = (String) bgBox.getSelectedItem();
                try {
                    int exactUnits = Integer.parseInt(unitsField.getText().trim());
                    if (exactUnits < 0) throw new NumberFormatException();
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement("UPDATE blood_stock SET units_available = ? WHERE blood_group = ?")) {
                        ps.setInt(1, exactUnits);
                        ps.setString(2, bg);
                        ps.executeUpdate();
                        AuditLogger.logCurrent("STOCK_EXACT_SET", "BLOOD_GROUP:" + bg, "Set " + bg + " stock to exact value: " + exactUnits + " bags");
                        unitsField.setText("");
                        refreshAllData();
                        JOptionPane.showMessageDialog(this, bg + " stock set to exact " + exactUnits + " bag(s).", "Stock Updated", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Enter a valid non-negative integer for exact units.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Stock update failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            controlCard.add(lbl);
            controlCard.add(new JLabel("Blood Group:"));
            controlCard.add(bgBox);
            controlCard.add(new JLabel("Bag Count:"));
            controlCard.add(unitsField);
            controlCard.add(addUnitsBtn);
            controlCard.add(setExactBtn);
            panel.add(controlCard, BorderLayout.SOUTH);
        }

        return panel;
    }

    // =========================================================================
    // 2. DONORS DIRECTORY PANEL
    // =========================================================================
    private JPanel buildDonorsDirectoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.MAIN_BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.MAIN_BG);
        JLabel title = new JLabel("Verified Donors Directory");
        title.setFont(UITheme.FONT_TITLE);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setBackground(UITheme.MAIN_BG);
        donorBloodFilter = new JComboBox<>(new String[]{"ALL", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        donorBloodFilter.addActionListener(e -> loadDonorsData());
        filterBar.add(new JLabel("Filter Blood Group:"));
        filterBar.add(donorBloodFilter);

        top.add(title, BorderLayout.WEST);
        top.add(filterBar, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = SessionManager.isStaff()
                ? new String[]{"ID", "Full Name", "Student ID", "Blood Group", "Phone", "Address", "90-Day Eligibility", "Status"}
                : new String[]{"ID", "Full Name", "Blood Group", "Area", "Contact", "90-Day Eligibility", "Availability"};

        donorsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(donorsModel);
        ModernComponents.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // 3. BLOOD REQUESTS PANEL
    // =========================================================================
    private JPanel buildBloodRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.MAIN_BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.MAIN_BG);
        JLabel title = new JLabel("Emergency Blood Requests");
        title.setFont(UITheme.FONT_TITLE);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(UITheme.MAIN_BG);
        JButton newReqBtn = ModernComponents.createButton("+ Submit Blood Request", UITheme.BRAND_RED, Color.WHITE);
        newReqBtn.addActionListener(e -> openNewBloodRequestDialog());
        btns.add(newReqBtn);

        top.add(title, BorderLayout.WEST);
        top.add(btns, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        requestsModel = new DefaultTableModel(
                new String[]{"Req ID", "Patient Name", "Blood Group", "Units", "Hospital", "Contact Phone", "Urgency", "Status", "Requested By"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(requestsModel);
        ModernComponents.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        if (SessionManager.isStaff()) {
            JPanel staffBar = ModernComponents.createCard();
            staffBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));
            JButton approveBtn = ModernComponents.createButton("Approve", UITheme.PRIMARY_BLUE, Color.WHITE);
            JButton fulfillBtn = ModernComponents.createButton("Mark Fulfilled", UITheme.SUCCESS_GREEN, Color.WHITE);
            JButton rejectBtn = ModernComponents.createButton("Reject Request", UITheme.BRAND_RED, Color.WHITE);

            approveBtn.addActionListener(e -> updateRequestStatus(table, "APPROVED"));
            fulfillBtn.addActionListener(e -> updateRequestStatus(table, "FULFILLED"));
            rejectBtn.addActionListener(e -> updateRequestStatus(table, "REJECTED"));

            staffBar.add(new JLabel("Manage Selected Request:"));
            staffBar.add(approveBtn);
            staffBar.add(fulfillBtn);
            staffBar.add(rejectBtn);
            panel.add(staffBar, BorderLayout.SOUTH);
        }

        return panel;
    }

    private List<MemberOption> fetchActiveMemberOptions(boolean includeOtherOption) {
        List<MemberOption> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT user_id, username, full_name, blood_group, phone FROM users WHERE status = 'ACTIVE' ORDER BY user_id")) {
            while (rs.next()) {
                list.add(new MemberOption(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("blood_group") != null ? rs.getString("blood_group") : "O+",
                        rs.getString("phone") != null ? rs.getString("phone") : "",
                        false
                ));
            }
        } catch (Exception ignored) {}

        if (includeOtherOption) {
            list.add(new MemberOption(0, "OTHER", "", "O+", "", true));
        }
        return list;
    }

    private void openNewBloodRequestDialog() {
        List<MemberOption> options = fetchActiveMemberOptions(true);
        JComboBox<MemberOption> idSelector = new JComboBox<>(options.toArray(new MemberOption[0]));
        idSelector.setBackground(Color.WHITE);

        JTextField patientField = ModernComponents.createTextField();
        JComboBox<String> bgBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        bgBox.setBackground(Color.WHITE);
        JTextField unitsField = ModernComponents.createTextField();
        unitsField.setText("1");
        JTextField hospitalField = ModernComponents.createTextField();
        hospitalField.setText("BUBT Medical Center / Mirpur");
        JTextField phoneField = ModernComponents.createTextField();
        JComboBox<String> urgencyBox = new JComboBox<>(new String[]{"URGENT", "CRITICAL", "NORMAL"});
        urgencyBox.setBackground(Color.WHITE);

        Runnable applySelection = () -> {
            MemberOption sel = (MemberOption) idSelector.getSelectedItem();
            if (sel == null || sel.isOther) {
                patientField.setText("");
                patientField.setEditable(true);
                phoneField.setText("");
                phoneField.setEditable(true);
                bgBox.setEnabled(true);
            } else {
                patientField.setText(sel.fullName);
                patientField.setEditable(false);
                bgBox.setSelectedItem(sel.bloodGroup);
                bgBox.setEnabled(false);
                phoneField.setText(sel.phone);
                phoneField.setEditable(true);
            }
        };

        idSelector.addActionListener(e -> applySelection.run());

        int defaultIndex = options.size() - 1;
        if (SessionManager.isLoggedIn()) {
            for (int i = 0; i < options.size(); i++) {
                if (!options.get(i).isOther && options.get(i).userId == SessionManager.getUserId()) {
                    defaultIndex = i;
                    break;
                }
            }
        }
        if (defaultIndex >= 0) {
            idSelector.setSelectedIndex(defaultIndex);
            applySelection.run();
        }

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 8));
        form.setPreferredSize(new Dimension(480, 270));
        form.add(new JLabel("Select Account (or Other):")); form.add(idSelector);
        form.add(new JLabel("Patient / Requester Name *:")); form.add(patientField);
        form.add(new JLabel("Blood Group Needed *:")); form.add(bgBox);
        form.add(new JLabel("Units (Bags) Needed *:")); form.add(unitsField);
        form.add(new JLabel("Hospital / Location *:")); form.add(hospitalField);
        form.add(new JLabel("Contact Phone *:")); form.add(phoneField);
        form.add(new JLabel("Urgency Level:")); form.add(urgencyBox);

        int res = JOptionPane.showConfirmDialog(this, form, "Submit Emergency Blood Request", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String pName = patientField.getText().trim();
            String bg = (String) bgBox.getSelectedItem();
            String hosp = hospitalField.getText().trim();
            String phone = phoneField.getText().trim();

            if (pName.isEmpty() || hosp.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Patient Name, Hospital, and Contact Phone are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int units = Integer.parseInt(unitsField.getText().trim());
                if (units <= 0) throw new NumberFormatException();

                MemberOption chosen = (MemberOption) idSelector.getSelectedItem();
                String requestedByUsername = (chosen != null && !chosen.isOther)
                        ? chosen.username
                        : (SessionManager.isLoggedIn() ? SessionManager.getUsername() : "PUBLIC");

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement("""
                         INSERT INTO blood_requests (patient_name, blood_group, units_needed, hospital_name, contact_phone, urgency, requested_by)
                         VALUES (?, ?, ?, ?, ?, ?, ?)
                     """)) {
                    ps.setString(1, pName);
                    ps.setString(2, bg);
                    ps.setInt(3, units);
                    ps.setString(4, hosp);
                    ps.setString(5, phone);
                    ps.setString(6, (String) urgencyBox.getSelectedItem());
                    ps.setString(7, requestedByUsername);
                    ps.executeUpdate();

                    AuditLogger.logCurrent("BLOOD_REQUEST_CREATED", "BLOOD:" + bg,
                            "Request for " + pName + " (" + units + " bag) by " + requestedByUsername);
                    refreshAllData();
                    JOptionPane.showMessageDialog(this, "Blood request submitted for " + pName + "!", "Request Submitted", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Units needed must be a valid positive number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not submit request: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateRequestStatus(JTable table, String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a blood request row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int reqId = (int) requestsModel.getValueAt(row, 0);
        String patient = (String) requestsModel.getValueAt(row, 1);
        String bloodGroup = (String) requestsModel.getValueAt(row, 2);
        int unitsNeeded = (int) requestsModel.getValueAt(row, 3);
        String currentStatus = (String) requestsModel.getValueAt(row, 7);

        if (currentStatus.equalsIgnoreCase(newStatus)) {
            JOptionPane.showMessageDialog(this, "This request is already marked as " + newStatus + ".", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // ব্যাকগ্রাউন্ডে স্টক চেক ও অটো-ডিডাকশন
                if ("APPROVED".equalsIgnoreCase(newStatus) && "PENDING".equalsIgnoreCase(currentStatus)) {
                    int availableUnits = 0;
                    try (PreparedStatement checkPs = conn.prepareStatement("SELECT units_available FROM blood_stock WHERE blood_group = ? FOR UPDATE")) {
                        checkPs.setString(1, bloodGroup);
                        try (ResultSet rs = checkPs.executeQuery()) {
                            if (rs.next()) {
                                availableUnits = rs.getInt("units_available");
                            }
                        }
                    }

                    if (availableUnits < unitsNeeded) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this,
                                "Insufficient stock for " + bloodGroup + "!\nAvailable: " + availableUnits + " bag(s), Needed: " + unitsNeeded + " bag(s).",
                                "Insufficient Blood Stock", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    try (PreparedStatement deductPs = conn.prepareStatement(
                            "UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group = ?")) {
                        deductPs.setInt(1, unitsNeeded);
                        deductPs.setString(2, bloodGroup);
                        deductPs.executeUpdate();
                    }
                }

                // অ্যাপ্রুভ করা রিকোয়েস্ট পরে রিজেক্ট করলে স্টক ফেরত দেওয়া
                if ("REJECTED".equalsIgnoreCase(newStatus) && "APPROVED".equalsIgnoreCase(currentStatus)) {
                    try (PreparedStatement restorePs = conn.prepareStatement(
                            "UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group = ?")) {
                        restorePs.setInt(1, unitsNeeded);
                        restorePs.setString(2, bloodGroup);
                        restorePs.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE blood_requests SET status = ? WHERE request_id = ?")) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, reqId);
                    ps.executeUpdate();
                }

                conn.commit();
                AuditLogger.logCurrent("REQUEST_" + newStatus, "REQUEST_ID:#" + reqId,
                        "Changed request for " + patient + " (" + bloodGroup + ", " + unitsNeeded + " bags) to " + newStatus);
                refreshAllData();

                if ("APPROVED".equalsIgnoreCase(newStatus)) {
                    JOptionPane.showMessageDialog(this,
                            "Blood request for " + patient + " has been approved.",
                            "Approved", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception inner) {
                conn.rollback();
                throw inner;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to update status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 4. DONATION HISTORY PANEL (Verified By = Full Name, Donor = Exact Username)
    // =========================================================================
    private JPanel buildDonationHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.MAIN_BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.MAIN_BG);
        JLabel title = new JLabel("Verified Blood Donation History");
        title.setFont(UITheme.FONT_TITLE);
        top.add(title, BorderLayout.WEST);

        if (SessionManager.isStaff()) {
            JButton recordBtn = ModernComponents.createButton("+ Record Blood Donation", UITheme.SUCCESS_GREEN, Color.WHITE);
            recordBtn.addActionListener(e -> openRecordDonationDialog());
            top.add(recordBtn, BorderLayout.EAST);
        }
        panel.add(top, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(
                new String[]{"Donation ID", "Donor Username", "Donor Name", "Blood Group", "Units", "Recipient / Hospital", "Donation Date", "Verified By"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(historyModel);
        ModernComponents.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void openRecordDonationDialog() {
        List<MemberOption> options = fetchActiveMemberOptions(true);
        JComboBox<MemberOption> donorSelector = new JComboBox<>(options.toArray(new MemberOption[0]));
        donorSelector.setBackground(Color.WHITE);

        JTextField donorNameField = ModernComponents.createTextField();
        JComboBox<String> bgBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        bgBox.setBackground(Color.WHITE);
        JTextField unitsField = ModernComponents.createTextField();
        unitsField.setText("1");
        JTextField recipientField = ModernComponents.createTextField();
        recipientField.setText("BUBT Blood Bank Reserve");

        Runnable onDonorSelect = () -> {
            MemberOption sel = (MemberOption) donorSelector.getSelectedItem();
            if (sel == null || sel.isOther) {
                donorNameField.setText("");
                donorNameField.setEditable(true);
                bgBox.setEnabled(true);
            } else {
                donorNameField.setText(sel.fullName);
                donorNameField.setEditable(false);
                bgBox.setSelectedItem(sel.bloodGroup);
                bgBox.setEnabled(false);
            }
        };

        donorSelector.addActionListener(e -> onDonorSelect.run());
        if (!options.isEmpty()) {
            donorSelector.setSelectedIndex(0);
            onDonorSelect.run();
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.setPreferredSize(new Dimension(470, 210));
        form.add(new JLabel("Select Donor Account:")); form.add(donorSelector);
        form.add(new JLabel("Donor Full Name *:")); form.add(donorNameField);
        form.add(new JLabel("Blood Group *:")); form.add(bgBox);
        form.add(new JLabel("Units Donated *:")); form.add(unitsField);
        form.add(new JLabel("Recipient / Hospital Info:")); form.add(recipientField);

        int res = JOptionPane.showConfirmDialog(this, form, "Record Verified Blood Donation", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            MemberOption chosen = (MemberOption) donorSelector.getSelectedItem();
            String dUser = (chosen != null && !chosen.isOther) ? chosen.username : "WALK_IN";
            String dName = donorNameField.getText().trim();
            String bg = (String) bgBox.getSelectedItem();
            String rec = recipientField.getText().trim();

            if (dName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donor full name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int units = Integer.parseInt(unitsField.getText().trim());
                if (units <= 0) throw new NumberFormatException();

                try (Connection conn = DBConnection.getConnection()) {
                    conn.setAutoCommit(false);
                    try {
                        // Verified By = Staff's Full Name
                        try (PreparedStatement ps = conn.prepareStatement("""
                            INSERT INTO donation_history (donor_username, donor_name, blood_group, units_donated, recipient_info, donation_date, verified_by)
                            VALUES (?, ?, ?, ?, ?, CURDATE(), ?)
                        """)) {
                            ps.setString(1, dUser);
                            ps.setString(2, dName);
                            ps.setString(3, bg);
                            ps.setInt(4, units);
                            ps.setString(5, rec.isEmpty() ? "Blood Bank Stock" : rec);
                            ps.setString(6, SessionManager.getFullName());
                            ps.executeUpdate();
                        }

                        // ব্লাড স্টকে অটোমেটিক নতুন ব্যাগ যোগ করা
                        try (PreparedStatement stockPs = conn.prepareStatement(
                                "UPDATE blood_stock SET units_available = units_available + ? WHERE blood_group = ?")) {
                            stockPs.setInt(1, units);
                            stockPs.setString(2, bg);
                            stockPs.executeUpdate();
                        }

                        // রেজিস্টার্ড ইউজার হলে ৯০-দিনের কুলডাউন চালু করা
                        if (!"WALK_IN".equals(dUser)) {
                            try (PreparedStatement ps2 = conn.prepareStatement(
                                    "UPDATE users SET last_donation_date = CURDATE(), is_available = FALSE WHERE username = ?")) {
                                ps2.setString(1, dUser);
                                ps2.executeUpdate();
                            }
                        }

                        conn.commit();
                        AuditLogger.logCurrent("DONATION_RECORDED", "DONOR:" + dName,
                                "Recorded " + units + " bag(s) of " + bg + " verified by " + SessionManager.getFullName());
                        refreshAllData();
                        JOptionPane.showMessageDialog(this,
                                "Donation recorded! " + units + " bag(s) of " + bg + " added to Blood Stock.",
                                "Donation Recorded", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception inner) {
                        conn.rollback();
                        throw inner;
                    } finally {
                        conn.setAutoCommit(true);
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Units donated must be a valid positive number.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error recording donation: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // 5. MY PROFILE PANEL (Visible to ALL Logged-In Users including Admin & Manager)
    // =========================================================================
    private JPanel buildMemberProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.MAIN_BG);

        JLabel title = new JLabel("My Personal Donor & Account Profile");
        title.setFont(UITheme.FONT_TITLE);
        panel.add(title, BorderLayout.NORTH);

        JPanel card = ModernComponents.createCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> bgEdit = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        bgEdit.setBackground(Color.WHITE);
        JTextField phoneEdit = ModernComponents.createTextField();
        JTextField addressEdit = ModernComponents.createTextField();
        JCheckBox availCheck = new JCheckBox("Available for Emergency Blood Donation");
        availCheck.setBackground(Color.WHITE);
        availCheck.setFont(UITheme.FONT_BOLD);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE user_id = ?")) {
            ps.setInt(1, SessionManager.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    addProfileRow(card, gbc, 0, "Account ID:", "ID #" + rs.getInt("user_id"));
                    addProfileRow(card, gbc, 1, "Full Name:", rs.getString("full_name"));
                    addProfileRow(card, gbc, 2, "Username:", rs.getString("username"));
                    addProfileRow(card, gbc, 3, "Student ID / NID:", rs.getString("student_id"));
                    addProfileRow(card, gbc, 4, "Age & Weight:", rs.getInt("age") + " yrs / " + rs.getDouble("weight_kg") + " kg");
                    addProfileRow(card, gbc, 5, "Medical Notes:", rs.getString("medical_notes"));

                    Date lastDate = rs.getDate("last_donation_date");
                    addProfileRow(card, gbc, 6, "Last Donation Date:", lastDate != null ? lastDate.toString() : "No previous record");

                    String currentBg = rs.getString("blood_group");
                    if (currentBg != null) bgEdit.setSelectedItem(currentBg);
                    phoneEdit.setText(rs.getString("phone"));
                    addressEdit.setText(rs.getString("address"));
                    availCheck.setSelected(rs.getBoolean("is_available"));
                }
            }
        } catch (Exception ignored) {}

        gbc.gridy = 7; gbc.gridx = 0; card.add(new JLabel("Blood Group:"), gbc);
        gbc.gridx = 1; card.add(bgEdit, gbc);

        gbc.gridy = 8; gbc.gridx = 0; card.add(new JLabel("Phone Number:"), gbc);
        gbc.gridx = 1; card.add(phoneEdit, gbc);

        gbc.gridy = 9; gbc.gridx = 0; card.add(new JLabel("Present Address:"), gbc);
        gbc.gridx = 1; card.add(addressEdit, gbc);

        gbc.gridy = 10; gbc.gridx = 1; card.add(availCheck, gbc);

        JButton saveBtn = ModernComponents.createButton("Update My Profile", UITheme.PRIMARY_BLUE, Color.WHITE);
        saveBtn.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE users SET blood_group = ?, phone = ?, address = ?, is_available = ? WHERE user_id = ?")) {
                ps.setString(1, (String) bgEdit.getSelectedItem());
                ps.setString(2, phoneEdit.getText().trim());
                ps.setString(3, addressEdit.getText().trim());
                ps.setBoolean(4, availCheck.isSelected());
                ps.setInt(5, SessionManager.getUserId());
                ps.executeUpdate();

                AuditLogger.logCurrent("PROFILE_UPDATED", "USER:" + SessionManager.getUsername(), "Updated profile & donor availability");
                JOptionPane.showMessageDialog(this, "Your profile has been updated.", "Saved", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridy = 11; gbc.gridx = 1; card.add(saveBtn, gbc);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void addProfileRow(JPanel card, GridBagConstraints gbc, int row, String label, String val) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.25;
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_BOLD);
        l.setForeground(UITheme.TEXT_MUTED);
        card.add(l, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.75;
        JLabel v = new JLabel(val != null ? val : "-");
        v.setFont(UITheme.FONT_BODY);
        v.setForeground(UITheme.TEXT_PRIMARY);
        card.add(v, gbc);
    }

    // =========================================================================
    // 6. APPROVALS & MEMBER MANAGEMENT (Manager can directly register & approve)
    // =========================================================================
    private JPanel buildApprovalsAndMembersPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 14));
        panel.setBackground(UITheme.MAIN_BG);

        // Top: Pending Registrations
        JPanel topCard = ModernComponents.createCard();
        topCard.setLayout(new BorderLayout(0, 8));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        JLabel pTitle = new JLabel("Pending Member / Donor Registrations");
        pTitle.setFont(UITheme.FONT_SUBTITLE);
        pTitle.setForeground(UITheme.BRAND_RED);

        JButton directAddMemberBtn = ModernComponents.createButton("+ Register & Approve Member", UITheme.SUCCESS_GREEN, Color.WHITE);
        directAddMemberBtn.addActionListener(e -> {
            new MemberRegistrationDialog(this, true).setVisible(true);
            refreshAllData();
        });

        topHeader.add(pTitle, BorderLayout.WEST);
        topHeader.add(directAddMemberBtn, BorderLayout.EAST);
        topCard.add(topHeader, BorderLayout.NORTH);

        pendingModel = new DefaultTableModel(
                new String[]{"ID", "Username", "Full Name", "Student ID", "Blood", "Age/Wt", "Phone", "Address", "Medical Notes"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable pendingTable = new JTable(pendingModel);
        ModernComponents.styleTable(pendingTable);
        topCard.add(new JScrollPane(pendingTable), BorderLayout.CENTER);

        JPanel pActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pActions.setBackground(Color.WHITE);
        JButton appBtn = ModernComponents.createButton("Approve Selected", UITheme.SUCCESS_GREEN, Color.WHITE);
        JButton rejBtn = ModernComponents.createButton("Decline Application", UITheme.BRAND_RED, Color.WHITE);

        appBtn.addActionListener(e -> handleMemberApproval(pendingTable, "ACTIVE"));
        rejBtn.addActionListener(e -> handleMemberApproval(pendingTable, "REJECTED"));
        pActions.add(appBtn);
        pActions.add(rejBtn);
        topCard.add(pActions, BorderLayout.SOUTH);

        // Bottom: Active Members & Password Reset
        JPanel botCard = ModernComponents.createCard();
        botCard.setLayout(new BorderLayout(0, 8));
        JLabel mTitle = new JLabel("Active Members Directory & Password Recovery");
        mTitle.setFont(UITheme.FONT_SUBTITLE);
        botCard.add(mTitle, BorderLayout.NORTH);

        activeMembersModel = new DefaultTableModel(
                new String[]{"ID", "Username", "Full Name", "Student ID", "Blood Group", "Phone", "Address"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable activeTable = new JTable(activeMembersModel);
        ModernComponents.styleTable(activeTable);
        botCard.add(new JScrollPane(activeTable), BorderLayout.CENTER);

        JPanel mActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        mActions.setBackground(Color.WHITE);
        JButton resetMemberPassBtn = ModernComponents.createButton("Reset Selected Member Password", UITheme.PRIMARY_BLUE, Color.WHITE);
        resetMemberPassBtn.addActionListener(e -> resetTargetUserPassword(activeTable, activeMembersModel, "MEMBER"));
        mActions.add(resetMemberPassBtn);
        botCard.add(mActions, BorderLayout.SOUTH);

        panel.add(topCard);
        panel.add(botCard);
        return panel;
    }

    private void handleMemberApproval(JTable table, String status) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a pending registration first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) pendingModel.getValueAt(row, 0);
        String uname = (String) pendingModel.getValueAt(row, 1);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET status = ? WHERE user_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();

            AuditLogger.logCurrent("MEMBER_" + status, "USER:" + uname, "Set member account status to " + status);
            refreshAllData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Operation failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetTargetUserPassword(JTable table, DefaultTableModel model, String expectedRole) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an account row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int targetId = (int) model.getValueAt(row, 0);
        String targetUser = (String) model.getValueAt(row, 1);

        String tempPass = JOptionPane.showInputDialog(this,
                "Enter a temporary password for '" + targetUser + "':\n(User will be forced to change it on next login)",
                "Reset Password", JOptionPane.PLAIN_MESSAGE);

        if (tempPass != null && tempPass.trim().length() >= 4) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE users SET password = ?, must_change_password = TRUE WHERE user_id = ? AND role = ?")) {
                ps.setString(1, PasswordHasher.hashPassword(tempPass.trim()));
                ps.setInt(2, targetId);
                ps.setString(3, expectedRole);
                ps.executeUpdate();

                AuditLogger.logCurrent("PASSWORD_RESET", "USER:" + targetUser, "Reset password for " + expectedRole + ": " + targetUser);
                JOptionPane.showMessageDialog(this, "Password reset successfully for " + targetUser + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Reset failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // 7. SYSTEM GOVERNANCE PANEL (Visible ONLY to SYS_ADMIN)
    // =========================================================================
    private JPanel buildSystemGovernancePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.MAIN_BG);

        JLabel title = new JLabel("Administrator Governance & Manager Control");
        title.setFont(UITheme.FONT_TITLE);
        panel.add(title, BorderLayout.NORTH);

        JPanel createCard = ModernComponents.createCard();
        createCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JTextField nameTf = ModernComponents.createTextField(); nameTf.setPreferredSize(new Dimension(150, 32));
        JTextField userTf = ModernComponents.createTextField(); userTf.setPreferredSize(new Dimension(120, 32));
        JPasswordField passPf = ModernComponents.createPasswordField(); passPf.setPreferredSize(new Dimension(120, 32));
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"MANAGER", "SYS_ADMIN"});
        JButton addStaffBtn = ModernComponents.createButton("Create Staff Account", UITheme.SUCCESS_GREEN, Color.WHITE);

        addStaffBtn.addActionListener(e -> {
            String fn = nameTf.getText().trim();
            String un = userTf.getText().trim();
            String pw = new String(passPf.getPassword());
            String rl = (String) roleBox.getSelectedItem();

            if (fn.isEmpty() || un.isEmpty() || pw.length() < 4) {
                JOptionPane.showMessageDialog(this, "Provide Full Name, Username and Password (min 4 chars).", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("""
                     INSERT INTO users (username, password, full_name, role, status) VALUES (?, ?, ?, ?, 'ACTIVE')
                 """)) {
                ps.setString(1, un);
                ps.setString(2, PasswordHasher.hashPassword(pw));
                ps.setString(3, fn);
                ps.setString(4, rl);
                ps.executeUpdate();

                AuditLogger.logCurrent("STAFF_CREATED", "USER:" + un, "Created new " + rl + " account: " + fn);
                nameTf.setText(""); userTf.setText(""); passPf.setText("");
                refreshAllData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error creating staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        createCard.add(new JLabel("Full Name:")); createCard.add(nameTf);
        createCard.add(new JLabel("Username:")); createCard.add(userTf);
        createCard.add(new JLabel("Password:")); createCard.add(passPf);
        createCard.add(new JLabel("Role:")); createCard.add(roleBox);
        createCard.add(addStaffBtn);

        staffModel = new DefaultTableModel(new String[]{"ID", "Username", "Full Name", "Role", "Status", "Created At"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable staffTable = new JTable(staffModel);
        ModernComponents.styleTable(staffTable);

        JPanel centerWrap = new JPanel(new BorderLayout(0, 12));
        centerWrap.setBackground(UITheme.MAIN_BG);
        centerWrap.add(createCard, BorderLayout.NORTH);
        centerWrap.add(new JScrollPane(staffTable), BorderLayout.CENTER);
        panel.add(centerWrap, BorderLayout.CENTER);

        JPanel bottomActions = ModernComponents.createCard();
        bottomActions.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        JButton resetMgrBtn = ModernComponents.createButton("Reset Selected Manager Password", UITheme.PRIMARY_BLUE, Color.WHITE);
        resetMgrBtn.addActionListener(e -> resetTargetUserPassword(staffTable, staffModel, "MANAGER"));
        bottomActions.add(resetMgrBtn);
        panel.add(bottomActions, BorderLayout.SOUTH);

        return panel;
    }

    // =========================================================================
    // 8. SILENT SYSTEM AUDIT LOGS PANEL (Visible ONLY to SYS_ADMIN)
    // =========================================================================
    private JPanel buildAuditLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.MAIN_BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UITheme.MAIN_BG);
        JLabel title = new JLabel("System Audit Logs (Confidential — Read-Only Trail)");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.BRAND_RED);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setBackground(UITheme.MAIN_BG);
        auditRoleFilter = new JComboBox<>(new String[]{"ALL", "MANAGER", "MEMBER", "SYS_ADMIN", "PUBLIC_GUEST"});
        auditRoleFilter.addActionListener(e -> loadAuditLogs());
        JButton refreshLogBtn = ModernComponents.createOutlineButton("Refresh Trail", UITheme.PRIMARY_BLUE);
        refreshLogBtn.addActionListener(e -> loadAuditLogs());

        filterPanel.add(new JLabel("Filter Actor Role:"));
        filterPanel.add(auditRoleFilter);
        filterPanel.add(refreshLogBtn);

        top.add(title, BorderLayout.WEST);
        top.add(filterPanel, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        auditModel = new DefaultTableModel(
                new String[]{"Log ID", "Timestamp", "Actor Username", "Actor Role", "Action Type", "Target Entity", "Activity Details"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(auditModel);
        ModernComponents.styleTable(table);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // DATA LOADING & BACKWARD COMPATIBILITY HELPERS
    // =========================================================================
    public boolean isAdminLoggedIn() {
        return SessionManager.isStaff();
    }

    public void refreshAll() {
        refreshAllData();
    }

    public void refreshAllPanels() {
        refreshAllData();
    }

    private void refreshAllData() {
        boolean connected = DBConnection.isDatabaseConnected();
        if (connected) {
            dbStatusLabel.setText(" ● Live Database Connected ");
            dbStatusLabel.setBackground(UITheme.SUCCESS_BG);
            dbStatusLabel.setForeground(UITheme.SUCCESS_GREEN);
        } else {
            dbStatusLabel.setText(" ● Database Offline ");
            dbStatusLabel.setBackground(new Color(254, 226, 226));
            dbStatusLabel.setForeground(UITheme.BRAND_RED);
            return;
        }

        loadStockData();
        loadDonorsData();
        loadRequestsData();
        loadHistoryData();
        if (SessionManager.isStaff()) loadStaffApprovalData();
        if (SessionManager.isSysAdmin()) {
            loadGovernanceData();
            loadAuditLogs();
        }
    }

    private void loadStockData() {
        if (stockGridPanel == null) return;
        stockGridPanel.removeAll();
        StringBuilder lowGroups = new StringBuilder();

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT blood_group, units_available FROM blood_stock ORDER BY blood_group")) {

            while (rs.next()) {
                String bg = rs.getString("blood_group");
                int units = rs.getInt("units_available");

                if (units < 3) {
                    if (!lowGroups.isEmpty()) lowGroups.append(", ");
                    lowGroups.append(bg).append(" (").append(units).append(")");
                }

                JPanel card = ModernComponents.createCard();
                card.setLayout(new BorderLayout(0, 6));

                JLabel grpLbl = new JLabel(bg);
                grpLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
                grpLbl.setForeground(UITheme.BRAND_RED);

                JLabel unitLbl = new JLabel(units + " Bags Available");
                unitLbl.setFont(UITheme.FONT_SUBTITLE);
                unitLbl.setForeground(units < 3 ? UITheme.BRAND_RED : UITheme.TEXT_PRIMARY);

                JLabel statusLbl = new JLabel(units == 0 ? "OUT OF STOCK" : (units < 3 ? "CRITICAL LOW" : "ADEQUATE STOCK"));
                statusLbl.setFont(UITheme.FONT_SMALL);
                statusLbl.setForeground(units < 3 ? UITheme.WARNING_AMBER : UITheme.SUCCESS_GREEN);

                card.add(grpLbl, BorderLayout.NORTH);
                card.add(unitLbl, BorderLayout.CENTER);
                card.add(statusLbl, BorderLayout.SOUTH);
                stockGridPanel.add(card);
            }
        } catch (Exception ignored) {}

        if (!lowGroups.isEmpty()) {
            lowStockBanner.setText(" ⚠ CRITICAL STOCK ALERT: Low blood reserves for " + lowGroups + " — Donors urgently needed!");
            lowStockBanner.setVisible(true);
        } else {
            lowStockBanner.setVisible(false);
        }

        stockGridPanel.revalidate();
        stockGridPanel.repaint();
    }

    private void loadDonorsData() {
        if (donorsModel == null) return;
        donorsModel.setRowCount(0);
        String filter = donorBloodFilter != null ? (String) donorBloodFilter.getSelectedItem() : "ALL";

        String sql = "SELECT user_id, full_name, student_id, blood_group, phone, address, last_donation_date, is_available FROM users WHERE status = 'ACTIVE' AND blood_group IS NOT NULL";
        if (!"ALL".equals(filter)) {
            sql += " AND blood_group = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!"ALL".equals(filter)) ps.setString(1, filter);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date lastDate = rs.getDate("last_donation_date");
                    boolean avail = rs.getBoolean("is_available");
                    String eligibility = calculateCooldownText(lastDate);

                    if (SessionManager.isStaff()) {
                        donorsModel.addRow(new Object[]{
                                rs.getInt("user_id"),
                                rs.getString("full_name"),
                                rs.getString("student_id"),
                                rs.getString("blood_group"),
                                rs.getString("phone"),
                                rs.getString("address"),
                                eligibility,
                                avail ? "Available" : "Unavailable"
                        });
                    } else {
                        String rawPhone = rs.getString("phone");
                        String maskedPhone = (rawPhone != null && rawPhone.length() >= 7)
                                ? rawPhone.substring(0, 3) + "****" + rawPhone.substring(rawPhone.length() - 3)
                                : "Hidden (Staff Only)";
                        donorsModel.addRow(new Object[]{
                                rs.getInt("user_id"),
                                rs.getString("full_name"),
                                rs.getString("blood_group"),
                                rs.getString("address"),
                                maskedPhone,
                                eligibility,
                                avail ? "Available" : "Unavailable"
                        });
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private String calculateCooldownText(Date lastDonationDate) {
        if (lastDonationDate == null) return "Eligible to Donate";
        long daysPassed = ChronoUnit.DAYS.between(lastDonationDate.toLocalDate(), LocalDate.now());
        if (daysPassed < 90) {
            return "Recovering (" + (90 - daysPassed) + "d left)";
        }
        return "Eligible to Donate";
    }

    private void loadRequestsData() {
        if (requestsModel == null) return;
        requestsModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM blood_requests ORDER BY request_id DESC")) {
            while (rs.next()) {
                requestsModel.addRow(new Object[]{
                        rs.getInt("request_id"),
                        rs.getString("patient_name"),
                        rs.getString("blood_group"),
                        rs.getInt("units_needed"),
                        rs.getString("hospital_name"),
                        rs.getString("contact_phone"),
                        rs.getString("urgency"),
                        rs.getString("status"),
                        rs.getString("requested_by")
                });
            }
        } catch (Exception ignored) {}
    }

    private void loadHistoryData() {
        if (historyModel == null) return;
        historyModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM donation_history ORDER BY donation_id DESC")) {
            while (rs.next()) {
                historyModel.addRow(new Object[]{
                        rs.getInt("donation_id"),
                        rs.getString("donor_username"),
                        rs.getString("donor_name"),
                        rs.getString("blood_group"),
                        rs.getInt("units_donated"),
                        rs.getString("recipient_info"),
                        rs.getDate("donation_date"),
                        rs.getString("verified_by")
                });
            }
        } catch (Exception ignored) {}
    }

    private void loadStaffApprovalData() {
        if (pendingModel == null || activeMembersModel == null) return;
        pendingModel.setRowCount(0);
        activeMembersModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM users WHERE role = 'MEMBER' ORDER BY user_id DESC")) {
            while (rs.next()) {
                String status = rs.getString("status");
                if ("PENDING".equalsIgnoreCase(status)) {
                    pendingModel.addRow(new Object[]{
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("student_id"),
                            rs.getString("blood_group"),
                            rs.getInt("age") + "y / " + rs.getDouble("weight_kg") + "kg",
                            rs.getString("phone"),
                            rs.getString("address"),
                            rs.getString("medical_notes")
                    });
                } else if ("ACTIVE".equalsIgnoreCase(status)) {
                    activeMembersModel.addRow(new Object[]{
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("student_id"),
                            rs.getString("blood_group"),
                            rs.getString("phone"),
                            rs.getString("address")
                    });
                }
            }
        } catch (Exception ignored) {}
    }

    private void loadGovernanceData() {
        if (staffModel == null) return;
        staffModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT user_id, username, full_name, role, status, created_at FROM users WHERE role IN ('SYS_ADMIN', 'MANAGER') ORDER BY user_id")) {
            while (rs.next()) {
                staffModel.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at")
                });
            }
        } catch (Exception ignored) {}
    }

    private void loadAuditLogs() {
        if (auditModel == null || !SessionManager.isSysAdmin()) return;
        auditModel.setRowCount(0);
        String roleFilter = auditRoleFilter != null ? (String) auditRoleFilter.getSelectedItem() : "ALL";
        String sql = "SELECT * FROM audit_logs";
        if (!"ALL".equals(roleFilter)) {
            sql += " WHERE actor_role = ?";
        }
        sql += " ORDER BY log_id DESC LIMIT 200";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!"ALL".equals(roleFilter)) ps.setString(1, roleFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    auditModel.addRow(new Object[]{
                            rs.getInt("log_id"),
                            rs.getTimestamp("action_timestamp"),
                            rs.getString("actor_username"),
                            rs.getString("actor_role"),
                            rs.getString("action_type"),
                            rs.getString("target_entity"),
                            rs.getString("description")
                    });
                }
            }
        } catch (Exception ignored) {}
    }
}
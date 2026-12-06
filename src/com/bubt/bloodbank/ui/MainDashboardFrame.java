package com.bubt.bloodbank.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainDashboardFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final JLabel statusBadge = new JLabel("  PUBLIC MODE  ");
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeCard = "STOCK";
    private boolean isAdminLoggedIn = false;

    private DonorPanel donorPanel;
    private SearchDonorPanel searchDonorPanel;
    private BloodStockPanel bloodStockPanel;
    private BloodRequestPanel bloodRequestPanel;
    private DonationPanel donationPanel;
    private AdminPanel adminPanel;

    public MainDashboardFrame() {
        setTitle("BUBT Blood Bank Management System");
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initPanels();
        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        showCard("STOCK");
    }

    private void initPanels() {
        bloodStockPanel = new BloodStockPanel(this);
        donorPanel = new DonorPanel(this);
        searchDonorPanel = new SearchDonorPanel();
        bloodRequestPanel = new BloodRequestPanel(this);
        donationPanel = new DonationPanel(this);
        adminPanel = new AdminPanel(this);

        contentPanel.add(bloodStockPanel, "STOCK");
        contentPanel.add(donorPanel, "DONORS");
        contentPanel.add(searchDonorPanel, "SEARCH");
        contentPanel.add(bloodRequestPanel, "REQUESTS");
        contentPanel.add(donationPanel, "DONATIONS");
        contentPanel.add(adminPanel, "ADMIN");
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);

        JLabel iconBadge = new JLabel(" + ");
        iconBadge.setOpaque(true);
        iconBadge.setBackground(UITheme.PRIMARY_RED);
        iconBadge.setForeground(Color.WHITE);
        iconBadge.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel title = new JLabel("BUBT Blood Bank System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(UITheme.TEXT_DARK);

        brandBox.add(iconBadge);
        brandBox.add(title);

        statusBadge.setOpaque(true);
        statusBadge.setBackground(new Color(226, 232, 240));
        statusBadge.setForeground(UITheme.TEXT_DARK);
        statusBadge.setFont(UITheme.BOLD_FONT);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        header.add(brandBox, BorderLayout.WEST);
        header.add(statusBadge, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebarWrapper = new JPanel(new BorderLayout());
        sidebarWrapper.setBackground(UITheme.DARK_SIDEBAR);
        sidebarWrapper.setPreferredSize(new Dimension(240, 0));
        sidebarWrapper.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JPanel menuGrid = new JPanel(new GridLayout(7, 1, 0, 8));
        menuGrid.setOpaque(false);

        menuGrid.add(createNavButton("Dashboard & Stock", "STOCK"));
        menuGrid.add(createNavButton("Donors Directory", "DONORS"));
        menuGrid.add(createNavButton("Find Blood Donor", "SEARCH"));
        menuGrid.add(createNavButton("Blood Requests", "REQUESTS"));
        menuGrid.add(createNavButton("Donation History", "DONATIONS"));
        menuGrid.add(createNavButton("Admin Governance", "ADMIN"));

        sidebarWrapper.add(menuGrid, BorderLayout.NORTH);

        JButton refreshBtn = UITheme.createActionButton("Sync Live Data", UITheme.ACCENT_BLUE);
        refreshBtn.addActionListener(e -> refreshAllPanels());
        sidebarWrapper.add(refreshBtn, BorderLayout.SOUTH);

        return sidebarWrapper;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new ModernComponents.RoundedButton(text, UITheme.DARK_SIDEBAR);
        btn.setFont(UITheme.BOLD_FONT);
        btn.setForeground(new Color(203, 213, 225));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!cardName.equals(activeCard)) {
                    btn.setBackground(UITheme.SIDEBAR_HOVER);
                    btn.setForeground(Color.WHITE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!cardName.equals(activeCard)) {
                    btn.setBackground(UITheme.DARK_SIDEBAR);
                    btn.setForeground(new Color(203, 213, 225));
                }
            }
        });

        btn.addActionListener(e -> showCard(cardName));
        navButtons.put(cardName, btn);
        return btn;
    }

    private void updateNavHighlight() {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(activeCard)) {
                btn.setBackground(UITheme.PRIMARY_RED);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(UITheme.DARK_SIDEBAR);
                btn.setForeground(new Color(203, 213, 225));
            }
        }
    }

    public void showCard(String cardName) {
        this.activeCard = cardName;
        updateNavHighlight();
        refreshAllPanels();
        cardLayout.show(contentPanel, cardName);
    }

    public void refreshAllPanels() {
        bloodStockPanel.refreshData();
        donorPanel.refreshData();
        searchDonorPanel.refreshData();
        bloodRequestPanel.refreshData();
        donationPanel.refreshData();
    }

    public boolean isAdminLoggedIn() {
        return isAdminLoggedIn;
    }

    public void setAdminLoggedIn(boolean loggedIn, String adminUsername) {
        this.isAdminLoggedIn = loggedIn;
        if (loggedIn) {
            statusBadge.setText("  ADMIN: " + adminUsername.toUpperCase() + "  ");
            statusBadge.setBackground(new Color(220, 252, 231));
            statusBadge.setForeground(UITheme.ACCENT_GREEN);
        } else {
            statusBadge.setText("  PUBLIC MODE  ");
            statusBadge.setBackground(new Color(226, 232, 240));
            statusBadge.setForeground(UITheme.TEXT_DARK);
        }
        refreshAllPanels();
    }
}
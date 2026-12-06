package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.model.BloodStock;
import com.bubt.bloodbank.service.BloodRequestService;
import com.bubt.bloodbank.service.BloodStockService;
import com.bubt.bloodbank.service.DonorService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

public class BloodStockPanel extends JPanel {
    private final BloodStockService stockService = new BloodStockService();
    private final DonorService donorService = new DonorService();
    private final BloodRequestService requestService = new BloodRequestService();
    private final MainDashboardFrame parentFrame;

    private final JLabel totalUnitsValue = new JLabel("0 Bags");
    private final JLabel totalDonorsValue = new JLabel("0 Donors");
    private final JLabel pendingReqValue = new JLabel("0 Pending");

    private final JPanel bloodCardsGrid = new JPanel(new GridLayout(2, 4, 16, 16));
    private final JPanel adminControlPanel = new ModernComponents.RoundedPanel(16, Color.WHITE);

    private final JComboBox<String> bloodGroupCombo = new JComboBox<>(
            new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"}
    );
    private final JTextField unitsField = new JTextField(8);

    public BloodStockPanel(MainDashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top KPI Summary Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(ModernComponents.createStatCard("TOTAL BLOOD INVENTORY", totalUnitsValue, UITheme.PRIMARY_RED));
        kpiRow.add(ModernComponents.createStatCard("REGISTERED DONORS", totalDonorsValue, UITheme.ACCENT_BLUE));
        kpiRow.add(ModernComponents.createStatCard("PENDING BLOOD REQUESTS", pendingReqValue, UITheme.ACCENT_AMBER));
        add(kpiRow, BorderLayout.NORTH);

        // Center: 8 Blood Group Visual Cards
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 12));
        centerWrapper.setOpaque(false);

        JLabel sectionTitle = new JLabel("Live Blood Group Availability");
        sectionTitle.setFont(UITheme.TITLE_FONT);
        sectionTitle.setForeground(UITheme.TEXT_DARK);
        centerWrapper.add(sectionTitle, BorderLayout.NORTH);

        bloodCardsGrid.setOpaque(false);
        centerWrapper.add(bloodCardsGrid, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        // Bottom: Admin Quick Stock Update
        setupAdminControls();
        add(adminControlPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private void setupAdminControls() {
        adminControlPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        adminControlPanel.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        JLabel lbl = new JLabel("Admin Quick Stock Control:");
        lbl.setFont(UITheme.BOLD_FONT);
        lbl.setForeground(UITheme.TEXT_DARK);

        JButton addBtn = UITheme.createActionButton("+ Add Bags", UITheme.ACCENT_GREEN);
        JButton deductBtn = UITheme.createActionButton("- Deduct Bags", UITheme.PRIMARY_RED);
        JButton setBtn = UITheme.createActionButton("Set Exact", UITheme.ACCENT_BLUE);

        addBtn.addActionListener(e -> handleStockAction("ADD"));
        deductBtn.addActionListener(e -> handleStockAction("DEDUCT"));
        setBtn.addActionListener(e -> handleStockAction("SET"));

        adminControlPanel.add(lbl);
        adminControlPanel.add(new JLabel("Group:"));
        adminControlPanel.add(bloodGroupCombo);
        adminControlPanel.add(new JLabel("Units:"));
        adminControlPanel.add(unitsField);
        adminControlPanel.add(addBtn);
        adminControlPanel.add(deductBtn);
        adminControlPanel.add(setBtn);
    }

    private JPanel createBloodGroupCard(BloodStock stock) {
        int qty = stock.getQuantity();
        boolean available = qty > 0;

        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(16, Color.WHITE);
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel groupLbl = new JLabel(stock.getBloodGroup());
        groupLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        groupLbl.setForeground(available ? UITheme.PRIMARY_RED : UITheme.TEXT_MUTED);

        JLabel badge = new JLabel(available ? " AVAILABLE " : " EMPTY ");
        badge.setOpaque(true);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setBackground(available ? new Color(220, 252, 231) : new Color(254, 226, 226));
        badge.setForeground(available ? UITheme.ACCENT_GREEN : UITheme.PRIMARY_RED);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        topRow.add(groupLbl, BorderLayout.WEST);
        topRow.add(badge, BorderLayout.EAST);

        JLabel qtyLbl = new JLabel(qty + " Bags in Stock");
        qtyLbl.setFont(UITheme.SUBTITLE_FONT);
        qtyLbl.setForeground(UITheme.TEXT_DARK);

        JProgressBar bar = new JProgressBar(0, 25);
        bar.setValue(Math.min(qty, 25));
        bar.setStringPainted(false);
        bar.setForeground(qty >= 5 ? UITheme.ACCENT_GREEN : (qty > 0 ? UITheme.ACCENT_AMBER : UITheme.PRIMARY_RED));
        bar.setBackground(UITheme.BG_LIGHT);
        bar.setBorderPainted(false);

        card.add(topRow, BorderLayout.NORTH);
        card.add(qtyLbl, BorderLayout.CENTER);
        card.add(bar, BorderLayout.SOUTH);
        return card;
    }

    private void handleStockAction(String action) {
        String group = (String) bloodGroupCombo.getSelectedItem();
        int units;
        try {
            units = Integer.parseInt(unitsField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid number of units.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = switch (action) {
            case "ADD" -> stockService.addStock(group, units);
            case "DEDUCT" -> stockService.deductStock(group, units);
            case "SET" -> stockService.updateStock(group, units);
            default -> false;
        };

        if (success) {
            unitsField.setText("");
            refreshData();
            JOptionPane.showMessageDialog(this, "Stock updated for " + group + "!");
        } else {
            JOptionPane.showMessageDialog(this, "Operation failed! Check unit count or available stock.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        adminControlPanel.setVisible(parentFrame != null && parentFrame.isAdminLoggedIn());
        bloodCardsGrid.removeAll();

        List<BloodStock> stocks = stockService.getAllStockList();
        int totalBags = 0;
        for (BloodStock s : stocks) {
            totalBags += s.getQuantity();
            bloodCardsGrid.add(createBloodGroupCard(s));
        }

        totalUnitsValue.setText(totalBags + " Bags");
        totalDonorsValue.setText(donorService.getAllDonorsList().size() + " Donors");
        pendingReqValue.setText(requestService.getRequestsList(true).size() + " Pending");

        bloodCardsGrid.revalidate();
        bloodCardsGrid.repaint();
    }
}
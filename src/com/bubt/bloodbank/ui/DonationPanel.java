package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.service.DonationService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class DonationPanel extends JPanel {
    private final DonationService donationService = new DonationService();
    private final MainDashboardFrame parentFrame;

    private final DefaultTableModel historyModel;
    private final DefaultTableModel summaryModel;

    private final JTextField filterDonorIdField = new JTextField(8);
    private final JTextField donorIdField = new JTextField();
    private final JTextField dateField = new JTextField(LocalDate.now().toString());
    private final JTextField qtyField = new JTextField("1");
    private final JPanel recordFormPanel = new JPanel(new BorderLayout(8, 8));

    public DonationPanel(MainDashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Blood Donation History & Reports");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // Left: Admin Record Donation Form
        setupRecordForm();
        add(recordFormPanel, BorderLayout.WEST);

        // Center: Tabs for History & Summary
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.BOLD_FONT);

        // Tab 1: Donation History
        JPanel historyTab = new JPanel(new BorderLayout(8, 8));
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton filterBtn = UITheme.createActionButton("Filter by Donor ID", UITheme.ACCENT_BLUE);
        JButton showAllBtn = UITheme.createActionButton("Show All", UITheme.DARK_SIDEBAR);

        filterBtn.addActionListener(e -> filterByDonor());
        showAllBtn.addActionListener(e -> {
            filterDonorIdField.setText("");
            loadHistory(null);
        });

        filterBar.add(new JLabel("Donor ID:"));
        filterBar.add(filterDonorIdField);
        filterBar.add(filterBtn);
        filterBar.add(showAllBtn);
        historyTab.add(filterBar, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"Donation ID", "Donor ID", "Donor Name", "Group", "Units", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable historyTable = new JTable(historyModel);
        UITheme.styleTable(historyTable);
        historyTab.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        // Tab 2: Summary Report
        summaryModel = new DefaultTableModel(new String[]{"Blood Group", "Total Donations", "Total Units Collected"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable summaryTable = new JTable(summaryModel);
        UITheme.styleTable(summaryTable);

        tabs.addTab("Donation Records", historyTab);
        tabs.addTab("Summary Report", new JScrollPane(summaryTable));
        add(tabs, BorderLayout.CENTER);

        refreshData();
    }

    private void setupRecordForm() {
        recordFormPanel.setBackground(UITheme.CARD_WHITE);
        recordFormPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Admin: Record New Donation"),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JPanel fields = new JPanel(new GridLayout(3, 2, 6, 10));
        fields.setBackground(UITheme.CARD_WHITE);

        fields.add(new JLabel("Donor ID:*"));
        fields.add(donorIdField);
        fields.add(new JLabel("Date (YYYY-MM-DD):*"));
        fields.add(dateField);
        fields.add(new JLabel("Units Donated:*"));
        fields.add(qtyField);

        JButton recordBtn = UITheme.createActionButton("Record Donation", UITheme.ACCENT_GREEN);
        recordBtn.addActionListener(e -> handleRecordDonation());

        recordFormPanel.add(fields, BorderLayout.CENTER);
        recordFormPanel.add(recordBtn, BorderLayout.SOUTH);
    }

    private void handleRecordDonation() {
        try {
            int donorId = Integer.parseInt(donorIdField.getText().trim());
            String dateStr = dateField.getText().trim();
            int qty = Integer.parseInt(qtyField.getText().trim());

            if (donationService.recordDonation(donorId, dateStr, qty)) {
                JOptionPane.showMessageDialog(this, "Donation recorded & blood stock updated!");
                donorIdField.setText("");
                dateField.setText(LocalDate.now().toString());
                qtyField.setText("1");
                if (parentFrame != null) {
                    parentFrame.refreshAllPanels();
                } else {
                    refreshData();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Failed! Check Donor ID and Date (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Donor ID and Units must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterByDonor() {
        String txt = filterDonorIdField.getText().trim();
        if (txt.isEmpty()) {
            loadHistory(null);
            return;
        }
        try {
            int id = Integer.parseInt(txt);
            loadHistory(id);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric Donor ID.");
        }
    }

    private void loadHistory(Integer donorIdFilter) {
        historyModel.setRowCount(0);
        List<Object[]> rows = donationService.getDonationRows(donorIdFilter);
        for (Object[] r : rows) {
            historyModel.addRow(r);
        }
    }

    public void refreshData() {
        recordFormPanel.setVisible(parentFrame != null && parentFrame.isAdminLoggedIn());
        loadHistory(null);

        summaryModel.setRowCount(0);
        List<Object[]> summaryRows = donationService.getSummaryRows();
        int totalDonations = 0;
        int totalUnits = 0;
        for (Object[] r : summaryRows) {
            summaryModel.addRow(r);
            totalDonations += (int) r[1];
            totalUnits += (int) r[2];
        }
        summaryModel.addRow(new Object[]{"TOTAL", totalDonations, totalUnits});
    }
}
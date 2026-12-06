package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.model.Donor;
import com.bubt.bloodbank.service.DonorService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class SearchDonorPanel extends JPanel {
    private final DonorService donorService = new DonorService();

    private final JComboBox<String> groupCombo = new JComboBox<>(
            new String[]{"ALL", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"}
    );
    private final JTextField locationField = new JTextField(14);
    private final JTextField keywordField = new JTextField(14);
    private final DefaultTableModel tableModel;

    public SearchDonorPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel topWrapper = new JPanel(new BorderLayout(8, 8));
        topWrapper.setBackground(UITheme.BG_LIGHT);

        JLabel title = new JLabel("Search Blood Donors");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_DARK);
        topWrapper.add(title, BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setBackground(UITheme.CARD_WHITE);
        filterBar.setBorder(BorderFactory.createTitledBorder("Filter Criteria"));

        JButton searchBtn = UITheme.createActionButton("Search", UITheme.PRIMARY_RED);
        JButton resetBtn = UITheme.createActionButton("Reset", UITheme.DARK_SIDEBAR);

        searchBtn.addActionListener(e -> performSearch());
        resetBtn.addActionListener(e -> {
            groupCombo.setSelectedIndex(0);
            locationField.setText("");
            keywordField.setText("");
            performSearch();
        });

        filterBar.add(new JLabel("Blood Group:"));
        filterBar.add(groupCombo);
        filterBar.add(new JLabel("Location:"));
        filterBar.add(locationField);
        filterBar.add(new JLabel("Name / ID:"));
        filterBar.add(keywordField);
        filterBar.add(searchBtn);
        filterBar.add(resetBtn);

        topWrapper.add(filterBar, BorderLayout.CENTER);
        add(topWrapper, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Age", "Gender", "Blood Group", "Phone", "Address", "Last Donated"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultTable = new JTable(tableModel);
        UITheme.styleTable(resultTable);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);

        performSearch();
    }

    private void performSearch() {
        String group = (String) groupCombo.getSelectedItem();
        String location = locationField.getText().trim();
        String keyword = keywordField.getText().trim();

        tableModel.setRowCount(0);
        List<Donor> results = donorService.searchDonorsList(group, location, keyword);
        for (Donor d : results) {
            String dt = (d.getLastDonationDate() == null || d.getLastDonationDate().isEmpty()) ? "N/A" : d.getLastDonationDate();
            tableModel.addRow(new Object[]{
                    d.getDonorId(), d.getName(), d.getAge(), d.getGender(),
                    d.getBloodGroup(), d.getPhone(), d.getAddress(), dt
            });
        }
    }

    public void refreshData() {
        performSearch();
    }
}
package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.model.Donor;
import com.bubt.bloodbank.service.DonorService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class DonorPanel extends JPanel {
    private final DonorService donorService = new DonorService();
    private final MainDashboardFrame parentFrame;

    private final DefaultTableModel tableModel;
    private final JTable donorTable;
    private final JButton editBtn = UITheme.createActionButton("Edit Selected", UITheme.ACCENT_BLUE);
    private final JButton deleteBtn = UITheme.createActionButton("Delete Selected", UITheme.PRIMARY_RED);

    public DonorPanel(MainDashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Header Bar with Action Buttons
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Registered Blood Donors");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_DARK);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionGroup.setOpaque(false);

        JButton registerBtn = UITheme.createActionButton("+ Register New Donor", UITheme.ACCENT_GREEN);
        registerBtn.addActionListener(e -> openDonorDialog(null));
        editBtn.addActionListener(e -> handleEditSelected());
        deleteBtn.addActionListener(e -> handleDeleteSelected());

        actionGroup.add(registerBtn);
        actionGroup.add(editBtn);
        actionGroup.add(deleteBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(actionGroup, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Rounded Card Table Container
        ModernComponents.RoundedPanel tableCard = new ModernComponents.RoundedPanel(16, Color.WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = {"ID", "Full Name", "Age", "Gender", "Blood Group", "Phone", "Address", "Last Donated"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        donorTable = new JTable(tableModel);
        UITheme.styleTable(donorTable);

        JScrollPane scroll = new JScrollPane(donorTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refreshData();
    }

    private void openDonorDialog(Donor existing) {
        boolean isEdit = existing != null;
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, isEdit ? "Update Donor #" + existing.getDonorId() : "Register New Donor", true);
        dialog.setSize(420, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        JTextField nameF = new JTextField(isEdit ? existing.getName() : "");
        JTextField ageF = new JTextField(isEdit ? String.valueOf(existing.getAge()) : "");
        JComboBox<String> genderC = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JComboBox<String> groupC = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        JTextField phoneF = new JTextField(isEdit ? existing.getPhone() : "");
        JTextField addressF = new JTextField(isEdit ? existing.getAddress() : "");
        JTextField dateF = new JTextField(isEdit && existing.getLastDonationDate() != null ? existing.getLastDonationDate() : "");

        if (isEdit) {
            genderC.setSelectedItem(existing.getGender());
            groupC.setSelectedItem(existing.getBloodGroup());
        }

        form.add(new JLabel("Full Name:*")); form.add(nameF);
        form.add(new JLabel("Age (18-65):*")); form.add(ageF);
        form.add(new JLabel("Gender:*")); form.add(genderC);
        form.add(new JLabel("Blood Group:*")); form.add(groupC);
        form.add(new JLabel("Phone Number:*")); form.add(phoneF);
        form.add(new JLabel("Address:*")); form.add(addressF);
        form.add(new JLabel("Last Donated (YYYY-MM-DD):")); form.add(dateF);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        JButton saveBtn = UITheme.createActionButton(isEdit ? "Save Changes" : "Register Donor", UITheme.ACCENT_GREEN);
        JButton cancelBtn = UITheme.createActionButton("Cancel", UITheme.DARK_SIDEBAR);

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                int age = Integer.parseInt(ageF.getText().trim());
                String gender = (String) genderC.getSelectedItem();
                String group = (String) groupC.getSelectedItem();
                String phone = phoneF.getText().trim();
                String addr = addressF.getText().trim();
                String dt = dateF.getText().trim();

                if (name.isEmpty() || phone.isEmpty() || addr.isEmpty() || age < 18 || age > 65) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields properly (Age 18-65).");
                    return;
                }

                boolean ok = isEdit
                        ? donorService.updateDonor(new Donor(existing.getDonorId(), name, age, gender, group, phone, addr, dt))
                        : donorService.addDonor(new Donor(name, age, gender, group, phone, addr, dt));

                if (ok) {
                    dialog.dispose();
                    if (parentFrame != null) parentFrame.refreshAllPanels();
                    else refreshData();
                    JOptionPane.showMessageDialog(this, isEdit ? "Donor updated!" : "Donor registered!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Database error or invalid date format (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Age must be a valid number.");
            }
        });

        footer.add(cancelBtn);
        footer.add(saveBtn);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleEditSelected() {
        int row = donorTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a donor row first.");
            return;
        }
        String dt = tableModel.getValueAt(row, 7).toString();
        Donor d = new Donor(
                Integer.parseInt(tableModel.getValueAt(row, 0).toString()),
                tableModel.getValueAt(row, 1).toString(),
                Integer.parseInt(tableModel.getValueAt(row, 2).toString()),
                tableModel.getValueAt(row, 3).toString(),
                tableModel.getValueAt(row, 4).toString(),
                tableModel.getValueAt(row, 5).toString(),
                tableModel.getValueAt(row, 6).toString(),
                "N/A".equals(dt) ? "" : dt
        );
        openDonorDialog(d);
    }

    private void handleDeleteSelected() {
        int row = donorTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a donor row first.");
            return;
        }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Delete Donor #" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (donorService.deleteDonor(id)) {
                if (parentFrame != null) parentFrame.refreshAllPanels();
                else refreshData();
            }
        }
    }

    public void refreshData() {
        boolean isAdmin = parentFrame != null && parentFrame.isAdminLoggedIn();
        editBtn.setVisible(isAdmin);
        deleteBtn.setVisible(isAdmin);

        tableModel.setRowCount(0);
        List<Donor> donors = donorService.getAllDonorsList();
        for (Donor d : donors) {
            String dt = (d.getLastDonationDate() == null || d.getLastDonationDate().isEmpty()) ? "N/A" : d.getLastDonationDate();
            tableModel.addRow(new Object[]{
                    d.getDonorId(), d.getName(), d.getAge(), d.getGender(),
                    d.getBloodGroup(), d.getPhone(), d.getAddress(), dt
            });
        }
    }
}
package com.bubt.bloodbank.ui;

import com.bubt.bloodbank.model.BloodRequest;
import com.bubt.bloodbank.service.BloodRequestService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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

public class BloodRequestPanel extends JPanel {
    private final BloodRequestService requestService = new BloodRequestService();
    private final MainDashboardFrame parentFrame;

    private final DefaultTableModel tableModel;
    private final JTable requestTable;
    private final JCheckBox pendingOnlyCheck = new JCheckBox("Pending Only");

    private final JButton approveBtn = UITheme.createActionButton("Approve Request", UITheme.ACCENT_GREEN);
    private final JButton rejectBtn = UITheme.createActionButton("Reject Request", UITheme.PRIMARY_RED);

    public BloodRequestPanel(MainDashboardFrame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Blood Requests & Emergency Dispatch");
        title.setFont(UITheme.TITLE_FONT);
        title.setForeground(UITheme.TEXT_DARK);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        pendingOnlyCheck.setOpaque(false);
        pendingOnlyCheck.setFont(UITheme.BOLD_FONT);
        pendingOnlyCheck.addActionListener(e -> refreshData());

        JButton newReqBtn = UITheme.createActionButton("+ Request Blood", UITheme.PRIMARY_RED);
        newReqBtn.addActionListener(e -> openRequestDialog());
        approveBtn.addActionListener(e -> processSelectedRequest(true));
        rejectBtn.addActionListener(e -> processSelectedRequest(false));

        controls.add(pendingOnlyCheck);
        controls.add(newReqBtn);
        controls.add(approveBtn);
        controls.add(rejectBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(controls, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Rounded Table Card
        ModernComponents.RoundedPanel tableCard = new ModernComponents.RoundedPanel(16, Color.WHITE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = {"Request ID", "Patient Name", "Blood Group", "Units (Bags)", "Hospital", "Contact", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestTable = new JTable(tableModel);
        UITheme.styleTable(requestTable);

        JScrollPane scroll = new JScrollPane(requestTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refreshData();
    }

    private void openRequestDialog() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Submit Emergency Blood Request", true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        JTextField patientF = new JTextField();
        JComboBox<String> groupC = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        JTextField unitsF = new JTextField("1");
        JTextField hospitalF = new JTextField();
        JTextField contactF = new JTextField();

        form.add(new JLabel("Patient Name:*")); form.add(patientF);
        form.add(new JLabel("Blood Group:*")); form.add(groupC);
        form.add(new JLabel("Units Required:*")); form.add(unitsF);
        form.add(new JLabel("Hospital Name:*")); form.add(hospitalF);
        form.add(new JLabel("Contact Phone:*")); form.add(contactF);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        JButton submitBtn = UITheme.createActionButton("Submit Request", UITheme.PRIMARY_RED);
        JButton cancelBtn = UITheme.createActionButton("Cancel", UITheme.DARK_SIDEBAR);

        cancelBtn.addActionListener(e -> dialog.dispose());
        submitBtn.addActionListener(e -> {
            try {
                String patient = patientF.getText().trim();
                String group = (String) groupC.getSelectedItem();
                int units = Integer.parseInt(unitsF.getText().trim());
                String hospital = hospitalF.getText().trim();
                String contact = contactF.getText().trim();

                if (patient.isEmpty() || hospital.isEmpty() || contact.isEmpty() || units <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields properly.");
                    return;
                }

                if (requestService.submitRequest(new BloodRequest(patient, group, units, hospital, contact))) {
                    dialog.dispose();
                    if (parentFrame != null) parentFrame.refreshAllPanels();
                    else refreshData();
                    JOptionPane.showMessageDialog(this, "Blood request submitted! Status: Pending");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Units must be a valid number.");
            }
        });

        footer.add(cancelBtn);
        footer.add(submitBtn);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void processSelectedRequest(boolean approve) {
        int row = requestTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a request from the table first.");
            return;
        }
        int requestId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String status = tableModel.getValueAt(row, 6).toString();
        if (!"Pending".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "This request is already " + status + ".");
            return;
        }

        boolean ok = approve ? requestService.approveRequest(requestId) : requestService.rejectRequest(requestId);
        if (ok) {
            JOptionPane.showMessageDialog(this, approve ? "Request Approved & Stock Deducted!" : "Request Rejected!");
            if (parentFrame != null) parentFrame.refreshAllPanels();
            else refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed! Check if sufficient blood stock is available.", "Insufficient Stock", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshData() {
        boolean isAdmin = parentFrame != null && parentFrame.isAdminLoggedIn();
        approveBtn.setVisible(isAdmin);
        rejectBtn.setVisible(isAdmin);

        tableModel.setRowCount(0);
        List<BloodRequest> list = requestService.getRequestsList(pendingOnlyCheck.isSelected());
        for (BloodRequest r : list) {
            tableModel.addRow(new Object[]{
                    r.getRequestId(), r.getPatientName(), r.getBloodGroup(),
                    r.getQuantity(), r.getHospitalName(), r.getContactNumber(), r.getStatus()
            });
        }
    }
}
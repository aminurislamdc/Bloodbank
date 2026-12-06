package com.bubt.bloodbank.main;

import com.bubt.bloodbank.database.DatabaseInitializer;
import com.bubt.bloodbank.ui.MainDashboardFrame;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try {
            DatabaseInitializer.initializeDatabase();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize MySQL database:\n" + e.getMessage()
                            + "\n\nPlease start MySQL in XAMPP and check DBConnection.",
                    "Database Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        SwingUtilities.invokeLater(() -> {
            MainDashboardFrame dashboard = new MainDashboardFrame();
            dashboard.setVisible(true);
        });
    }
}
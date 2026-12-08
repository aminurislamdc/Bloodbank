package com.bubt.bloodbank.main;

import com.bubt.bloodbank.database.DatabaseInitializer;
import com.bubt.bloodbank.ui.MainDashboardFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // অ্যাপ চালুর সাথে সাথে ডাটাবেস ও সব টেবিল অটো-চেক এবং তৈরি করবে
        DatabaseInitializer.initialize();

        SwingUtilities.invokeLater(() -> {
            MainDashboardFrame dashboard = new MainDashboardFrame();
            dashboard.setVisible(true);
        });
    }
}
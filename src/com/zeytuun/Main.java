package com.zeytuun;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Initialize Look and Feel defaults
        try {
            // Use system look and feel as baseline, but we will custom style everything
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        // Initialize Database & Tables (Auto-creates and seeds if necessary)
        System.out.println("Initializing Database...");
        DatabaseHelper.initializeDatabase();

        // Launch Login Screen on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                System.out.println("Launching Login UI...");
                LoginUI loginFrame = new LoginUI();
                loginFrame.setVisible(true);
            }
        });
    }
}

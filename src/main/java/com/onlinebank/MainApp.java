package com.onlinebank;

import com.onlinebank.ui.LoginFrame;
import com.onlinebank.util.DatabaseManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The application still works with the platform-independent fallback.
            }

            try {
                DatabaseManager.testConnection();
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Unable to connect to MySQL:\n" + e.getMessage()
                                + "\n\nCreate the database with schema.sql and update src/main/resources/db.properties.",
                        "Database Connection Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

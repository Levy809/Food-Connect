package com.foodconnect.ui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.foodconnect.util.DBConnection;

public class FoodConnect {

    public static void main(String[] args) {
        if (DBConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null, "Database Connection Failed! App cannot start.", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            JFrame mainFrame = new JFrame("Food Connect");
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainFrame.setResizable(true);

            mainFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);

            mainFrame.getContentPane().add(new LoginPage(mainFrame));

            mainFrame.setVisible(true);
        });
    }
}
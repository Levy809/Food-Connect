/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.util;

/**
 *
 * @author A S P I R E 3
 */

import com.foodconnect.dao.AdminDAO;
import com.foodconnect.model.Admin;

import javax.swing.*;
import java.awt.*;

public class AdminCreator {

    public static void main(String[] args) {
        // Create a simple dialog window
        JFrame frame = new JFrame("Create First Admin");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1080, 550);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel titleLabel = new JLabel("Create Admin Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(titleLabel, gbc);

        gbc.gridy++;
        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(15);
        panel.add(userLabel, gbc);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(15);
        panel.add(passLabel, gbc);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        JButton createBtn = new JButton("Create Admin");
        createBtn.setBackground(new Color(46, 125, 50));
        createBtn.setForeground(Color.BLACK);

        createBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Fields cannot be empty!");
                return;
            }

            // Hash the password
            String hashedPass = PasswordUtil.hashPassword(pass);

            // Create Admin Object (ID 0 is ignored by DB Auto-Increment)
            Admin admin = new Admin(0, user, hashedPass);

            AdminDAO dao = new AdminDAO();
            if (dao.insertAdmin(admin)) {
                JOptionPane.showMessageDialog(frame, "Admin created successfully!");
                System.exit(0);
            } else {
                JOptionPane.showMessageDialog(frame, "Error creating admin. Username might exist.");
            }
        });

        panel.add(createBtn, gbc);
        frame.add(panel);
        frame.setVisible(true);
    }
}
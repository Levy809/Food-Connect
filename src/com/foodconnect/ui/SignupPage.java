/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.foodconnect.ui;

/**
 *
 * @author A S P I R E 3
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.foodconnect.service.SignupService;

public class SignupPage extends JPanel {

    private JFrame mainFrame;

    // Form Components
    private JComboBox<String> roleCombo;
    private JTextField nameField;
    private JPasswordField passField;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField idField;

    // Labels for toggling visibility
    private JLabel addressIcon;
    private JLabel idIcon;
    private JLabel phoneIcon;

    private SignupService signupService = new SignupService();

    public SignupPage(JFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());

        // Add the signup UI panel
        add(createSignupPanel(), BorderLayout.CENTER);
    }

    private JPanel createSignupPanel() {
        // Main panel with gradient background (MATCHING LOGIN PAGE)
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient from deep blue to lighter blue
                Color startColor = new Color(26, 35, 126);  // Deep blue
                Color endColor = new Color(41, 128, 185);    // Lighter blue
                GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        JLabel iconLabel = new JLabel("🍲", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 36));
        JLabel title = new JLabel("FoodConnect - Sign Up", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        titlePanel.add(iconLabel);
        titlePanel.add(title);
        panel.add(titlePanel, BorderLayout.NORTH);

        // Signup form container - Matching Login Page Style
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255, 240)); // Semi-transparent white
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40),
                BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Role Selection ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        rolePanel.setOpaque(false);
        JLabel roleIcon = new JLabel("🏷️");
        roleIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        roleLabel.setForeground(new Color(26, 35, 126)); // Blue text

        roleCombo = new JComboBox<>(new String[]{"donor", "receiver"});
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        roleCombo.setBackground(Color.WHITE);
        roleCombo.setForeground(new Color(33, 37, 41));
        roleCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)), // Gray border like login
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        roleCombo.setSelectedItem("donor");

        rolePanel.add(roleIcon);
        rolePanel.add(roleLabel);
        rolePanel.add(roleCombo);
        formPanel.add(rolePanel, gbc);

        // --- Form Fields Container ---
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints fieldsGbc = new GridBagConstraints();
        fieldsGbc.insets = new Insets(10, 10, 10, 10);
        fieldsGbc.fill = GridBagConstraints.HORIZONTAL;
        fieldsGbc.gridy = 0;

        // Full Name
        fieldsGbc.gridx = 0;
        fieldsGbc.gridy = 1;
        JLabel nameLabel = new JLabel("👤 Full Name");
        styleLabel(nameLabel);
        fieldsPanel.add(nameLabel, fieldsGbc);

        fieldsGbc.gridx = 1;
        nameField = new JTextField(15);
        styleTextField(nameField);
        fieldsPanel.add(nameField, fieldsGbc);

        // --- Password Field with Toggle ---
        fieldsGbc.gridx = 0;
        fieldsGbc.gridy = 2;
        JLabel passIcon = new JLabel("🔒 Password");
        styleLabel(passIcon); // Apply Blue theme label styling
        fieldsPanel.add(passIcon, fieldsGbc);

        fieldsGbc.gridx = 1;

        // Container for Field + Button
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);

        // Password Field
        passField = new JPasswordField(15); // Empty for Signup (no remembered password)
        styleTextField(passField); // Apply Blue theme field styling

        // Toggle Button
        JButton togglePasswordBtn = new JButton("👁️");
        togglePasswordBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        togglePasswordBtn.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        togglePasswordBtn.setContentAreaFilled(false);
        togglePasswordBtn.setFocusPainted(false);
        togglePasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePasswordBtn.setToolTipText("Show password");

        // Toggle Logic
        togglePasswordBtn.addActionListener(e -> {
            if (passField.getEchoChar() != '\0') {
                // Show password
                passField.setEchoChar('\0');
                togglePasswordBtn.setText("🙈");
                togglePasswordBtn.setToolTipText("Hide password");
            } else {
                // Hide password
                passField.setEchoChar('•');
                togglePasswordBtn.setText("👁️");
                togglePasswordBtn.setToolTipText("Show password");
            }
        });

        // Add components to the panel
        passwordPanel.add(passField, BorderLayout.CENTER);
        passwordPanel.add(togglePasswordBtn, BorderLayout.EAST);

        // Add the panel to the form
        fieldsPanel.add(passwordPanel, fieldsGbc);

        // Address (Donor/Receiver)
        fieldsGbc.gridx = 0;
        fieldsGbc.gridy = 3;
        addressIcon = new JLabel("📍 Location");
        styleLabel(addressIcon);
        fieldsPanel.add(addressIcon, fieldsGbc);

        fieldsGbc.gridx = 1;
        addressField = new JTextField(15);
        styleTextField(addressField);
        fieldsPanel.add(addressField, fieldsGbc);

        // Phone (Donor/Receiver)
        fieldsGbc.gridx = 0;
        fieldsGbc.gridy = 4;
        phoneIcon = new JLabel("📱 Phone Number");
        styleLabel(phoneIcon);
        fieldsPanel.add(phoneIcon, fieldsGbc);

        fieldsGbc.gridx = 1;
        phoneField = new JTextField(15);
        styleTextField(phoneField);
        fieldsPanel.add(phoneField, fieldsGbc);

        // National ID (Donor Only)
        fieldsGbc.gridx = 0;
        fieldsGbc.gridy = 5;
        idIcon = new JLabel("🆔 National ID");
        styleLabel(idIcon);
        fieldsPanel.add(idIcon, fieldsGbc);

        fieldsGbc.gridx = 1;
        idField = new JTextField(15);
        styleTextField(idField);
        fieldsPanel.add(idField, fieldsGbc);

        // Add listener for role changes
        roleCombo.addActionListener(e -> updateFormFields());

        // Add fields panel to form
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        formPanel.add(fieldsPanel, gbc);

        // --- Buttons ---
        gbc.gridy = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false);

        // Register Button - Blue Primary Color
        JButton registerBtn = createStyledButton("Register", new Color(26, 35, 126), Color.BLACK);
        registerBtn.addActionListener(e -> handleSignup());

        // Back Button - Light Blue Secondary Color
        JButton backBtn = createStyledButton("Back to Login", new Color(135, 206, 250), Color.BLACK);
        backBtn.addActionListener(e -> navigateToLogin());

        buttonPanel.add(registerBtn);
        buttonPanel.add(backBtn);
        formPanel.add(buttonPanel, gbc);

        // Wrapper for centering
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setOpaque(false);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        formWrapper.add(formPanel, BorderLayout.CENTER);

        panel.add(formWrapper, BorderLayout.CENTER);

        // --- Footer (Matching Login) ---
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(26, 35, 126, 100));
        JLabel footer = new JLabel("© 2025 FoodConnect - Reducing Food Waste", JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        footerPanel.add(footer, BorderLayout.CENTER);
        panel.add(footerPanel, BorderLayout.SOUTH);

        // Initialize form state
        updateFormFields();

        return panel;
    }

    // --- Logic Methods ---
    private void updateFormFields() {
        String role = (String) roleCombo.getSelectedItem();

        boolean isDonor = role.equals("donor");
        boolean isReceiver = role.equals("receiver");

        // Address: Donor and Receiver
        boolean showAddress = isDonor || isReceiver;
        addressField.setVisible(showAddress);
        addressIcon.setVisible(showAddress);

        // Phone: Donor and Receiver
        boolean showPhone = isDonor || isReceiver;
        phoneField.setVisible(showPhone);
        phoneIcon.setVisible(showPhone);

        // National ID: Donor only
        idField.setVisible(isDonor);
        idIcon.setVisible(isDonor);

        // Re-validate layout
        revalidate();
        repaint();
    }

    private void handleSignup() {
        String fullName = nameField.getText().trim();
        String password = new String(passField.getPassword());
        String role = (String) roleCombo.getSelectedItem();
        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();
        String nationalId = idField.getText().trim();

        // Common Validation
        if (fullName.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, phone number and password are required!", "Signup Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Role-specific Validation
        if (role.equals("donor")) {
            if (address.isEmpty() || nationalId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Donor requires address, phone number, and national ID!", "Signup Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Check Duplicate User
        boolean success = signupService.registerUser(role, fullName, phone, password, address, nationalId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Registration successful! You can now login.");
            navigateToLogin();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Phone number might already be in use.", "Signup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void navigateToLogin() {
        mainFrame.setContentPane(new LoginPage(mainFrame));
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    // --- UI Helper Methods (Matching Login Page) ---
    private void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 20)); // Increased size to match login
        label.setForeground(new Color(26, 35, 126)); // Blue color
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(33, 37, 41));
        // Gray border like Login page
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
    }

    private JButton createStyledButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }
}
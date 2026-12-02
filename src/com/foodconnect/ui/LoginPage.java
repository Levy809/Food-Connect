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

import com.foodconnect.model.Admin;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;

import com.foodconnect.model.Donor;
import com.foodconnect.model.LoginResult;
import com.foodconnect.model.Receiver;
import com.foodconnect.service.LoginService;

public class LoginPage extends JPanel {

    private JFrame mainFrame;
    private JTextField userField;
    private JPasswordField passField;
    private JCheckBox rememberMeCheckBox;
    private JButton togglePasswordBtn;

    // Variables to store remembered credentials
    private String rememberedUsername = "";
    private String rememberedPassword = "";
    private boolean rememberMe = false;

    // Service to handle backend logic
    private LoginService loginService = new LoginService();

    public LoginPage(JFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());

        // Load remembered credentials before building UI
        loadRememberedCredentials();

        // Add the login UI panel
        add(createLoginPanel(), BorderLayout.CENTER);
    }

    private JPanel createLoginPanel() {
        // Main panel with gradient background
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Create gradient from deep blue to lighter blue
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
        JLabel title = new JLabel("FoodConnect - Login", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        titlePanel.add(iconLabel);
        titlePanel.add(title);
        panel.add(titlePanel, BorderLayout.NORTH);

        // Login form container
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255, 240));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40),
                BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel userIcon = new JLabel("👤 Phone Number");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        userIcon.setForeground(new Color(26, 35, 126));
        formPanel.add(userIcon, gbc);

        gbc.gridx = 1;
        userField = new JTextField(rememberedUsername, 15);
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        userField.setBackground(Color.WHITE);
        userField.setForeground(new Color(33, 37, 41));
        userField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        formPanel.add(userField, gbc);

        // Password with visibility toggle
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passIcon = new JLabel("🔒 Password");
        passIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        passIcon.setForeground(new Color(26, 35, 126));
        formPanel.add(passIcon, gbc);

        gbc.gridx = 1;
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);

        passField = new JPasswordField(rememberedPassword, 15);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passField.setBackground(Color.WHITE);
        passField.setForeground(new Color(33, 37, 41));
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        togglePasswordBtn = new JButton("👁️");
        togglePasswordBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        togglePasswordBtn.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        togglePasswordBtn.setContentAreaFilled(false);
        togglePasswordBtn.setFocusPainted(false);
        togglePasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePasswordBtn.setToolTipText("Show password");

        // Toggle Password Logic
        togglePasswordBtn.addActionListener(e -> {
            if (passField.getEchoChar() != '\0') {
                passField.setEchoChar('\0');
                togglePasswordBtn.setText("🙈");
                togglePasswordBtn.setToolTipText("Hide password");
            } else {
                passField.setEchoChar('•');
                togglePasswordBtn.setText("👁️");
                togglePasswordBtn.setToolTipText("Show password");
            }
        });

        passwordPanel.add(passField, BorderLayout.CENTER);
        passwordPanel.add(togglePasswordBtn, BorderLayout.EAST);
        formPanel.add(passwordPanel, gbc);

        // Remember Me Checkbox
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        rememberMeCheckBox = new JCheckBox("Remember Me", rememberMe);
        rememberMeCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rememberMeCheckBox.setForeground(new Color(33, 37, 41));
        rememberMeCheckBox.setOpaque(false);
        rememberMeCheckBox.setFocusPainted(false);
        rememberMeCheckBox.setBorderPainted(false);
        rememberMeCheckBox.setContentAreaFilled(false);
        rememberMeCheckBox.setBackground(new Color(255, 255, 255, 240));
        rememberMeCheckBox.setIconTextGap(10);

        // Custom Checkbox Icons
        rememberMeCheckBox.setIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(200, 200, 200));
                g2d.drawRect(x, y, getIconWidth(), getIconHeight());
                if (rememberMeCheckBox.isSelected()) {
                    g2d.setColor(new Color(26, 35, 126));
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawLine(x + 3, y + 7, x + 7, y + 11);
                    g2d.drawLine(x + 7, y + 11, x + 13, y + 3);
                }
                g2d.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        });

        rememberMeCheckBox.setSelectedIcon(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(26, 35, 126));
                g2d.fillRect(x, y, getIconWidth(), getIconHeight());
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(x + 3, y + 7, x + 7, y + 11);
                g2d.drawLine(x + 7, y + 11, x + 13, y + 3);
                g2d.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        });

        JPanel checkboxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        checkboxPanel.setBackground(new Color(255, 255, 255, 240));
        checkboxPanel.setOpaque(true);
        checkboxPanel.add(rememberMeCheckBox);
        formPanel.add(checkboxPanel, gbc);

        // Buttons
        gbc.gridy = 3;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false);

        JButton loginBtn = createStyledButton("Login", new Color(26, 35, 126), Color.BLACK);
        loginBtn.addActionListener(e -> handleLogin());

        JButton signupBtn = createStyledButton("Sign Up", new Color(76, 175, 80), Color.BLACK);
        signupBtn.addActionListener(e -> showSignupPage());

        buttonPanel.add(loginBtn);
        buttonPanel.add(signupBtn);
        formPanel.add(buttonPanel, gbc);


        // Form Wrapper
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setOpaque(false);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        formWrapper.add(formPanel, BorderLayout.CENTER);
        panel.add(formWrapper, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(new Color(26, 35, 126, 100));
        JLabel footer = new JLabel("© 2025 FoodConnect - Reducing Food Waste", JLabel.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(Color.WHITE);
        footer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        footerPanel.add(footer, BorderLayout.CENTER);
        panel.add(footerPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- Logic Methods ---
    private void handleLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        boolean remember = rememberMeCheckBox.isSelected();

        // Always update the state of remember me
        saveRememberedCredentials(username, password, remember);

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both phone number and password.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Call LoginService
        LoginResult result = loginService.login(username, password);
        String role = result.getRole();

        switch (role) {
            case "admin":
                // TODO: Instantiate your AdminDashboard
                Admin admin = (Admin) result.getUser();
                mainFrame.setContentPane(new AdminDashboard(mainFrame, admin));
                JOptionPane.showMessageDialog(this, "Welcome Admin!");
                break;
            case "donor":
                // TODO: Instantiate your DonorDashboard
                Donor donor = (Donor) result.getUser();
                mainFrame.setContentPane(new DonorDashboard(mainFrame, donor));
                break;
            case "receiver":
                // TODO: Instantiate your ReceiverDashboard
                System.out.print(role);
                Receiver receiver = (Receiver) result.getUser();
                mainFrame.setContentPane(new ReceiverDashboard(mainFrame, receiver));
                JOptionPane.showMessageDialog(this, "Welcome Receiver!");
                break;
            default:
                JOptionPane.showMessageDialog(this, "Invalid Phone Number or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }

        // If login was successful, refresh the frame
        if (!role.equals("invalid")) {
            mainFrame.revalidate();
            mainFrame.repaint();
        }
    }

    private void showGuestDashboard() {
        // Logic to switch to Guest View
        // mainFrame.setContentPane(new GuestDashboard(mainFrame));
        JOptionPane.showMessageDialog(this, "Viewing as Guest...");
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void showSignupPage() {
        mainFrame.setContentPane(new SignupPage(mainFrame));
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    // --- Helper Methods ---
    private void loadRememberedCredentials() {
        try {
            Properties props = new Properties();
            FileInputStream fis = new FileInputStream("foodconnect.properties");
            props.load(fis);
            fis.close();

            rememberedUsername = props.getProperty("username", "");
            rememberedPassword = props.getProperty("password", "");
            rememberMe = Boolean.parseBoolean(props.getProperty("rememberMe", "false"));
        } catch (Exception e) {
            // File doesn't exist yet, ignore
            rememberedUsername = "";
            rememberedPassword = "";
            rememberMe = false;
        }
    }

    private void saveRememberedCredentials(String username, String password, boolean remember) {
        try {
            Properties props = new Properties();

            if (remember) {
                props.setProperty("username", username);
                props.setProperty("password", password);
                props.setProperty("rememberMe", "true");
            } else {
                // Clear credentials if unchecked
                props.setProperty("username", "");
                props.setProperty("password", "");
                props.setProperty("rememberMe", "false");
            }

            FileOutputStream fos = new FileOutputStream("foodconnect.properties");
            props.store(fos, "FoodConnect Login Credentials");
            fos.close();
        } catch (Exception e) {
            System.err.println("Error saving credentials: " + e.getMessage());
        }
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
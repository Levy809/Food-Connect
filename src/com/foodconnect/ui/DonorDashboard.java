package com.foodconnect.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

import com.foodconnect.dao.DonationDAO;
import com.foodconnect.dao.DonorDAO;
import com.foodconnect.model.Donation;
import com.foodconnect.model.Donor;
import com.foodconnect.model.Item;
import com.foodconnect.service.DonationService;
import com.foodconnect.service.ItemService;
import com.foodconnect.util.PasswordUtil;

public class DonorDashboard extends JPanel {

    private JFrame mainFrame;
    private Donor donor; // The logged-in donor object
    private DonorDAO donorDAO;
    private DonationDAO donationDAO;

    private JPanel sidebar, mainPanel;
    private CardLayout cardLayout;

    private List<Donation> donations;
    private JTable donationsTable;
    private DefaultTableModel donationsTableModel;
    
    private List<DonationDisplayItem> displayItems;
    
    
    private DonationService donationService;
    private ItemService itemService;

    // Inner class to hold display data for the table
    private class DonationDisplayItem {
        int donationId;
        int itemId;
        String name;
        String itemDescription; // quantity + unit
        String expiryDate;
        
        public DonationDisplayItem(int donationId, int itemId, String name, String itemDescription, String expiryDate) {
            this.donationId = donationId;
            this.name = name;
            this.itemId = itemId;
            this.itemDescription = itemDescription;
            this.expiryDate = expiryDate;
        }
    }
    

    public DonorDashboard(JFrame mainFrame, Donor donor) {
        this.mainFrame = mainFrame;
        this.donor = donor;
        this.donorDAO = new DonorDAO();
        this.donationDAO = new DonationDAO();

        //Initialize Services
        donationService = new DonationService();
        itemService = new ItemService();
    
        // Initialize lists
        donations = new ArrayList<>();
        displayItems = new ArrayList<>();
        
        initializeData(); //First load data
 
        setLayout(new BorderLayout());
        
        if (donor == null) {
            throw new IllegalStateException("Donor is not set! Cannot initialize dashboard.");
        }
        // Sidebar with modern gradient matching admin dashboard
        sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Green gradient for donor dashboard
                Color startColor = new Color(46, 125, 50);  // Darker green
                Color endColor = new Color(76, 175, 80);    // Lighter green
                GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 15, 30, 15));

        // Logo section
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JLabel logoLabel = new JLabel("FoodConnect", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoLabel.setForeground(Color.WHITE);
        logoLabel.setIconTextGap(10);

        JLabel logoIcon = new JLabel("🍱", SwingConstants.CENTER);
        logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        logoIcon.setForeground(Color.WHITE);

        logoPanel.add(logoIcon, BorderLayout.WEST);
        logoPanel.add(logoLabel, BorderLayout.CENTER);
        sidebar.add(logoPanel);
        sidebar.add(Box.createVerticalStrut(20));

        // Navigation buttons with icons
        addSidebarButton("Dashboard", "📊", e -> showCard("Dashboard"));
        addSidebarButton("Donate Food", "🍲", e -> openDonateForm());
        addSidebarButton("My Donations", "📋", e -> showCard("MyDonations"));
        addSidebarButton("My Profile", "👤", e -> showCard("MyProfile"));

        // Logout button at bottom
        sidebar.add(Box.createVerticalGlue());
        addSidebarButton("Logout", "🚪", e -> handleLogout());

        add(sidebar, BorderLayout.WEST);

        // Main panel with card layout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 247, 250)); // Light blue-gray background

        mainPanel.add(createDashboardPanel(), "Dashboard");
        mainPanel.add(createMyDonationsPanel(), "MyDonations");
        mainPanel.add(createProfilePanel(), "MyProfile");

        add(mainPanel, BorderLayout.CENTER);

        cardLayout.show(mainPanel, "Dashboard");
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            mainFrame.setContentPane(new LoginPage(mainFrame));
            mainFrame.revalidate();
            mainFrame.repaint();
        }
    }

    private JPanel createProfilePanel() {
        // Main panel
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        headerPanel.setBackground(new Color(245, 247, 250));

        JLabel iconLabel = new JLabel("👤");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(46, 125, 50));

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Form Panel inside a boxed panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 247, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Profile Fields
        JTextField nameField = new JTextField(donor.getName());
        JTextField phoneField = new JTextField(donor.getPhone());
        JTextField addressField = new JTextField(donor.getAddress());
        JTextField idField = new JTextField(donor.getNationalId());
        idField.setEditable(false);

        JPasswordField currentPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        // Add labels and fields
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(addressField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        formPanel.add(new JLabel("National ID:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(idField, gbc);

        // Password section
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel passwordTitle = new JLabel("<html><br><b>Change Password</b></html>");
        formPanel.add(passwordTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Current Password:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(currentPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        formPanel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(newPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Confirm New Password:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(confirmPasswordField, gbc);

        // Buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonsPanel.setBackground(new Color(245, 247, 250));

        JButton updateButton = new JButton("Update Profile");
        updateButton.setOpaque(true);
        updateButton.setBackground(new Color(46, 125, 50));
        updateButton.setForeground(Color.BLACK);
        updateButton.setFocusPainted(false);
        updateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        updateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        updateButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        buttonsPanel.add(updateButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(buttonsPanel, gbc);

        // Box the form panel
        JPanel boxedPanel = new JPanel(new BorderLayout());
        boxedPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(46, 125, 50), 2),
                "Profile Information",
                TitledBorder.LEADING,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16),
                new Color(46, 125, 50)
        ));
        boxedPanel.setBackground(new Color(245, 247, 250));
        boxedPanel.add(formPanel, BorderLayout.CENTER);

        // Optional scroll
        JScrollPane scrollPane = new JScrollPane(boxedPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    private void addSidebarButton(String text, String icon, ActionListener listener) {
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setPreferredSize(new Dimension(40, 30));

        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
        btn.setHorizontalAlignment(SwingConstants.LEFT);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setContentAreaFilled(true);
                btn.setBackground(new Color(255, 255, 255, 60));
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(10, 5, 10, 10),
                        BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(255, 255, 255, 50))
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setContentAreaFilled(false);
                btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
            }
        });

        btn.addActionListener(listener);

        buttonPanel.add(iconLabel, BorderLayout.WEST);
        buttonPanel.add(btn, BorderLayout.CENTER);
        sidebar.add(buttonPanel);
        sidebar.add(Box.createVerticalStrut(5));
    }

    // Dashboard panel
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        JLabel iconLabel = new JLabel("📊", SwingConstants.LEFT);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        JLabel title = new JLabel("Dashboard", JLabel.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(46, 125, 50));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setOpaque(false);
        titlePanel.add(iconLabel);
        titlePanel.add(title);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        JLabel dateTimeLabel = new JLabel(new SimpleDateFormat("EEEE, MMMM dd, yyyy").format(new Date()), SwingConstants.RIGHT);
        dateTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateTimeLabel.setForeground(new Color(97, 97, 97));
        headerPanel.add(dateTimeLabel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
        statsPanel.setBackground(new Color(245, 247, 250));

        // Using the size of the list (loaded from DB)
        statsPanel.add(createStatCard("Total Donations", String.valueOf(donations.size()), "📦",
                new Color(46, 125, 50), new Color(76, 175, 80)));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Recent activities
        JPanel activitiesPanel = new JPanel(new BorderLayout());
        activitiesPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 30, 20, 30),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(224, 224, 224), 1),
                        "Recent Activities",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 16),
                        new Color(66, 66, 66)
                )
        ));
        activitiesPanel.setBackground(new Color(245, 247, 250));

        DefaultTableModel activitiesModel = new DefaultTableModel(new Object[]{"Activity", "Description", "Time"}, 0);

        // Null-safe check
        if (donations != null && !donations.isEmpty()) {
            Donation lastDonation = donations.get(donations.size() - 1);

            // Make sure lastDonation is not null
            if (lastDonation != null) {
                List<Item> items = itemService.getItemByDonationId(lastDonation.getId());
                String description = items != null ? items.size() + " item(s) donated" : "0 items";

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
                String timeStr = lastDonation.getDonationTime() != null ? lastDonation.getDonationTime().format(formatter) : "-";

                activitiesModel.addRow(new Object[]{"New donation", description, timeStr});
            }
        } else {
            // No donations yet
            activitiesModel.addRow(new Object[]{"Welcome", "Start donating to help!", "-"});
        }

        
        JTable activitiesTable = new JTable(activitiesModel);
        activitiesTable.setRowHeight(30);
        activitiesTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Create and set custom header (height)
        JTableHeader header = new JTableHeader(activitiesTable.getColumnModel()) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.height = 45;
                return d;
            }
        };
        activitiesTable.setTableHeader(header);

        // ✅ NOW style the header renderer
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                label.setOpaque(true); // ⭐ REQUIRED
                label.setBackground(new Color(46, 125, 50));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
                
                 // ✅ Add right border for column separation
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(224, 224, 224))); //BorderFactory.createMatteBorder(top, left, bottom, right, color)
                
                return label;
            }
        });

        activitiesTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    component.setBackground(row % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
                }
                return component;
            }
        });

        JScrollPane activitiesScrollPane = new JScrollPane(activitiesTable);
        activitiesScrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        activitiesPanel.add(activitiesScrollPane, BorderLayout.CENTER);

        panel.add(activitiesPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(String title, String value, String icon, Color startColor, Color endColor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 15, 15);
            }
        };
        card.setLayout(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(200, 120));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel iconLabel = new JLabel(icon, SwingConstants.LEFT);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLabel.setForeground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, SwingConstants.RIGHT);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);

        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(valueLabel, BorderLayout.EAST);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        titleLabel.setForeground(new Color(255, 255, 255, 200));

        card.add(topPanel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setCursor(Cursor.getDefaultCursor());
            }
        });

        return card;
    }

    private JPanel createMyDonationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        JLabel iconLabel = new JLabel("📋", SwingConstants.LEFT);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        JLabel title = new JLabel("My Donations", JLabel.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(46, 125, 50));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setOpaque(false);
        titlePanel.add(iconLabel);
        titlePanel.add(title);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        JLabel countLabel = new JLabel("Total: " + displayItems.size() + " items", SwingConstants.RIGHT);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(new Color(97, 97, 97));
        headerPanel.add(countLabel, BorderLayout.EAST);

       // panel.add(headerPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(new Color(245, 247, 250));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        JPanel searchLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchLeftPanel.setOpaque(false);

        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterDonationsTable(searchField.getText());
            }
        });

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchLabel.setForeground(new Color(97, 97, 97));

        searchLeftPanel.add(searchLabel);
        searchLeftPanel.add(Box.createHorizontalStrut(5));
        searchLeftPanel.add(searchField);

        searchPanel.add(searchLeftPanel, BorderLayout.WEST);
        //panel.add(searchPanel, BorderLayout.NORTH);
        
        //Header and serach combined looking good
        JPanel northContainer = new JPanel();
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));
        northContainer.setOpaque(false);

        northContainer.add(headerPanel);
        northContainer.add(searchPanel);

        panel.add(northContainer, BorderLayout.NORTH);


        donationsTableModel = new DefaultTableModel(new Object[]{"Donation ID","Item Name","Item Description", "Expiry Date", "Actions"}, 0);
        refreshDonationsTable();

        donationsTable = new JTable(donationsTableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };

        donationsTable.setRowHeight(35);
        
         donationsTable.setTableHeader(new JTableHeader(donationsTable.getColumnModel()) {
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.height = 45;
                return d;
            }
        });
         
        JTableHeader header = donationsTable.getTableHeader();

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                label.setOpaque(true); // ✅ must be opaque
                label.setBackground(new Color(46, 125, 50));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setHorizontalAlignment(JLabel.CENTER);

                // Vertical and horizontal lines
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(230, 230, 230)));

                return label;
            }
        });

       
        donationsTable.setSelectionBackground(new Color(46, 125, 50));
        donationsTable.setSelectionForeground(Color.WHITE);
        donationsTable.setGridColor(new Color(230, 230, 230));
        donationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        donationsTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        donationsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    component.setBackground(new Color(46, 125, 50, 150));
                    component.setForeground(Color.WHITE);
                } else {
                    component.setBackground(row % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
                    component.setForeground(Color.BLACK);
                }
                return component;
            }
        });

        donationsTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        donationsTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(donationsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // --- Database & Data Handling Methods ---
    private void initializeData() {
        if (donor == null) return; // safety check

        donations = donationService.MyDonation(donor.getId()); // fetch from DB
        if (donations == null) donations = new ArrayList<>();

        refreshDisplayItems(); // now displayItems will have actual data
    }


    private void refreshDisplayItems() {
        if (displayItems == null) {
            displayItems = new ArrayList<>();
        }
        displayItems.clear();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        if (donations == null) return; // safety check

        for (Donation donation : donations) {
            List<Item> items = itemService.getItemByDonationId(donation.getId());
            if (items == null) continue;

            for (Item item : items) {
                String name = item.getName() != null ? item.getName() : "Unnamed";
                String description = item.getQuantity() + " " + item.getUnit();
                String expiryDate = item.getExpiryDate() != null 
                    ? item.getExpiryDate().format(formatter) 
                    : "N/A";

                displayItems.add(new DonationDisplayItem(donation.getId(), item.getId(), name, description, expiryDate));
            }
        }
    }


    // --- Table Logic ---
    private void filterDonationsTable(String searchText) {
        donationsTableModel.setRowCount(0);
        String searchLower = searchText.toLowerCase();
        for (DonationDisplayItem item : displayItems) {
            if (item.itemDescription.toLowerCase().contains(searchLower)
                    || item.expiryDate.toLowerCase().contains(searchLower)) {
                donationsTableModel.addRow(new Object[]{
                    "Donation #" + item.donationId,
                    item.name,
                    item.itemDescription, 
                    item.expiryDate, 
                    "Actions"
                });
            }
        }
    }

    private void refreshDonationsTable() {
        donations = donationService.MyDonation(donor.getId());
        refreshDisplayItems();
        
        donationsTableModel.setRowCount(0);
        for (DonationDisplayItem item : displayItems) {
            donationsTableModel.addRow(new Object[]{
                "Donation #" + item.donationId,
                item.name,
                item.itemDescription,
                item.expiryDate,
                "Actions"
            });
        }
    }

    private void openEditItemForm(int itemId, int row) {
        // Find the item
        Item itemToEdit = null;
        for (Donation donation : donations) {
            List<Item> items = itemService.getItemByDonationId(donation.getId());
            for (Item item : items) {
                if (item.getId() == itemId) {
                    itemToEdit = item;
                    break;
                }
            }
            if (itemToEdit != null) break;
        }
        
        if (itemToEdit == null) {
            JOptionPane.showMessageDialog(this, "Item not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        final Item item = itemToEdit;
        
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Item", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 247, 250));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(46, 125, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel headerTitle = new JLabel("Edit Item Information");
        headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerTitle.setForeground(Color.WHITE);
        headerPanel.add(headerTitle, BorderLayout.WEST);
        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 247, 250));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameField = new JTextField(String.valueOf(item.getName()), 20);
        JTextField qtyField = new JTextField(String.valueOf(item.getQuantity()), 20);
        JTextField unitField = new JTextField(item.getUnit(), 20);
        JTextField expiryField = new JTextField(item.getExpiryDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), 20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(qtyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Unit:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(unitField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Expiry Date (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(expiryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setOpaque(false);

        JButton updateButton = createStyledButton("Update", new Color(46, 125, 50), Color.BLACK);
        updateButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int quantity = Integer.parseInt(qtyField.getText().trim());
                String unit = unitField.getText().trim();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate expiryDate = LocalDate.parse(expiryField.getText().trim(), formatter);
                
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Quantity must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (unit.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Unit cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Create updated item
                Item updatedItem = new Item(item.getId(), item.getDonationId(), name, quantity, unit, expiryDate);

                if (itemService.updateItem(updatedItem)) {
                    refreshDonationsTable();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Item Updated!");
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update item.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid number for quantity!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Please use dd/MM/yyyy", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelButton = createStyledButton("Cancel", new Color(244, 67, 54), Color.BLACK);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(updateButton);
        buttonPanel.add(cancelButton);
        formPanel.add(buttonPanel, gbc);

        panel.add(formPanel, BorderLayout.CENTER);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {

        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(Color.BLACK);
            setBackground(new Color(46, 125, 50));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(4, 8, 4, 8));
            setText("Actions");
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) { //Without clicking how it looks like
            setBackground(isSelected ? new Color(46, 125, 50, 150) : new Color(46, 125, 50));
            setText("Actions ▼");
            setForeground(Color.BLACK);
            return this;
        }
        
    }

    class ButtonEditor extends DefaultCellEditor { //This is for action

        private JButton button;
        private String label;
        private boolean isPushed;
        private JTable table;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("Segoe UI", Font.BOLD, 12));
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(46, 125, 50));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(true);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setMargin(new Insets(4, 8, 4, 8));

            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    button.setBackground(new Color(36, 95, 40));
                    button.setForeground(Color.WHITE);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    button.setBackground(new Color(46, 125, 50));
                    button.setForeground(Color.WHITE);
                }
            });
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.table = table;
            this.currentRow = row;
            label = (value == null) ? "Actions" : value.toString();
            button.setText("Actions ▼");

            if (isSelected) {
                button.setBackground(new Color(36, 95, 40)); // dark green for selection
                button.setForeground(Color.BLACK);
            } else {
                button.setBackground(new Color(46, 125, 50)); // normal green
                button.setForeground(Color.BLACK); // normal text color
            }

            isPushed = true;
            return button;
        }


        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                showActionDialog(currentRow);
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        @Override
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }

        private void showActionDialog(int row) {
            DonationDisplayItem item = displayItems.get(row);
            
            JPopupMenu popupMenu = new JPopupMenu();
            popupMenu.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

            JMenuItem editItem = new JMenuItem("✏️ Edit Item");
            editItem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            editItem.setBackground(Color.WHITE);
            editItem.setForeground(new Color(46, 125, 50));
            editItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            editItem.addActionListener(e -> {
                openEditItemForm(item.itemId, row);
            });

            JMenuItem deleteItem = new JMenuItem("🗑️ Delete Item");
            deleteItem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            deleteItem.setBackground(Color.WHITE);
            deleteItem.setForeground(new Color(244, 67, 54));
            deleteItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            deleteItem.addActionListener(e -> {
                if (itemService.canDeleteItem(item.itemId)) {
                    int confirm = JOptionPane.showConfirmDialog(DonorDashboard.this, 
                        "Are you sure you want to delete this item?", 
                        "Confirm Delete", 
                        JOptionPane.YES_NO_OPTION, 
                        JOptionPane.WARNING_MESSAGE);
                    if (confirm == JOptionPane.YES_OPTION) {
                        if (itemService.deleteItem(item.itemId)) {
                            refreshDonationsTable();
                            JOptionPane.showMessageDialog(DonorDashboard.this, "Item deleted successfully!");
                        } else {
                            JOptionPane.showMessageDialog(DonorDashboard.this, "Failed to delete item.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                  JOptionPane.showMessageDialog(DonorDashboard.this, "This item cannot be deleted as it has pending requests.", "Delete Not Allowed", JOptionPane.WARNING_MESSAGE);
                }
            });

            MouseAdapter hoverAdapter = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    JMenuItem item = (JMenuItem) e.getSource();
                    item.setBackground(item.getText().contains("Edit") ? new Color(46, 125, 50) : new Color(244, 67, 54));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    ((JMenuItem) e.getSource()).setBackground(Color.WHITE);
                }
            };

            editItem.addMouseListener(hoverAdapter);
            deleteItem.addMouseListener(hoverAdapter);

            popupMenu.add(editItem);
            popupMenu.add(deleteItem);

            Rectangle rect = table.getCellRect(row, 4, true); //Action is 4
            popupMenu.show(table, rect.x, rect.y + rect.height);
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
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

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

    private void openDonateForm() {
        JFrame form = new JFrame("Donate Food");
        form.setSize(700, 550);
        form.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField qtyField = new JTextField(20);
        JTextField unitField = new JTextField(20);
        JTextField expiryField = new JTextField(20);

        String[] columnNames = {"Item Name","Quantity", "Unit", "Expiry Date"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable itemsTable = new JTable(tableModel);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemsTable.setRowHeight(25);
        itemsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = itemsTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        editSelectedItemInForm(selectedRow, tableModel);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(itemsTable);
        scrollPane.setPreferredSize(new Dimension(500, 150));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        panel.add(qtyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Unit (kg, pieces, etc):"), gbc);
        gbc.gridx = 1;
        panel.add(unitField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Expiry Date (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1;
        panel.add(expiryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(scrollPane, gbc);

        gbc.gridy = 5;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton addItemBtn = createStyledButton("Add Item", new Color(33, 150, 243), Color.BLACK);
        addItemBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String quantity = qtyField.getText().trim();
            String unit = unitField.getText().trim();
            String expiryDate = expiryField.getText().trim();

            if (name.isEmpty() || quantity.isEmpty() || unit.isEmpty() || expiryDate.isEmpty()) {
                JOptionPane.showMessageDialog(form, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int qty = Integer.parseInt(quantity);
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(form, "Quantity must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate parsedDate = LocalDate.parse(expiryDate, formatter);
                
                
                // Expiry validation
                LocalDate today = LocalDate.now();

                if (!parsedDate.isAfter(today)) {
                    JOptionPane.showMessageDialog(
                        form,
                        "Expiry date must be a future date!",
                        "Invalid Expiry Date",
                        JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                tableModel.addRow(new Object[]{name, quantity, unit, expiryDate});
                   
                nameField.setText("");
                qtyField.setText("");
                unitField.setText("");
                expiryField.setText("");
                qtyField.requestFocus();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(form, "Please enter a valid number for quantity!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(form, "Invalid date format. Please use dd/MM/yyyy", "Date Format Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton editBtn = createStyledButton("Edit Selected", new Color(255, 193, 7), Color.BLACK);
        editBtn.addActionListener(e -> {
            int selectedRow = itemsTable.getSelectedRow();
            if (selectedRow >= 0) {
                editSelectedItemInForm(selectedRow, tableModel);
            } else {
                JOptionPane.showMessageDialog(form, "Please select an item to edit!", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton removeBtn = createStyledButton("Remove Selected", new Color(244, 67, 54), Color.BLACK);
        removeBtn.addActionListener(e -> {
            int selectedRow = itemsTable.getSelectedRow();
            if (selectedRow >= 0) {
                tableModel.removeRow(selectedRow);
            } else {
                JOptionPane.showMessageDialog(form, "Please select an item to remove!", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton submitBtn = createStyledButton("Submit All", new Color(76, 175, 80), Color.BLACK);
        submitBtn.addActionListener(e -> {

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    form,
                    "Please add at least one item!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            List<Item> itemsToAdd = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate today = LocalDate.now();

            try {
                for (int i = 0; i < tableModel.getRowCount(); i++) {

                    String name = (String) tableModel.getValueAt(i, 0);
                    int quantity = Integer.parseInt((String) tableModel.getValueAt(i, 1));
                    String unit = (String) tableModel.getValueAt(i, 2);
                    LocalDate expiryDate =
                            LocalDate.parse((String) tableModel.getValueAt(i, 3), formatter);

                    // 🔒 Final expiry validation
                    if (!expiryDate.isAfter(today)) {
                        JOptionPane.showMessageDialog(
                            form,
                            "Item \"" + name + "\" has an invalid or expired date.",
                            "Invalid Expiry Date",
                            JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    Item item = new Item(0, 0, name, quantity, unit, expiryDate);
                    itemsToAdd.add(item);
                }

                boolean success = donationService.donateFood(donor.getId(), itemsToAdd);

                if (success) {
                    refreshDonationsTable();
                    form.dispose();
                    JOptionPane.showMessageDialog(
                        this,
                        "Donations Submitted Successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Failed to submit donations.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    form,
                    "Invalid quantity detected in table.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(
                    form,
                    "Invalid date format detected in table.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(158, 158, 158), Color.BLACK);
        cancelBtn.addActionListener(e -> form.dispose());

        buttonPanel.add(addItemBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(removeBtn);
        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);
        panel.add(buttonPanel, gbc);

        form.add(panel);
        form.setVisible(true);
    }

    private void editSelectedItemInForm(int row, DefaultTableModel tableModel) {
        JFrame editForm = new JFrame("Edit Item");
        editForm.setSize(400, 250);
        editForm.setLocationRelativeTo(null);

        JPanel editPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField nameField = new JTextField(20);
        JTextField qtyField = new JTextField(20);
        JTextField unitField = new JTextField(20);
        JTextField expiryField = new JTextField(20);

        nameField.setText((String) tableModel.getValueAt(row, 0));
        qtyField.setText((String) tableModel.getValueAt(row, 1));
        unitField.setText((String) tableModel.getValueAt(row, 2));
        expiryField.setText((String) tableModel.getValueAt(row, 3));

        gbc.gridx = 0;
        gbc.gridy = 0;
        editPanel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        editPanel.add(nameField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        editPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        editPanel.add(qtyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        editPanel.add(new JLabel("Unit:"), gbc);
        gbc.gridx = 1;
        editPanel.add(unitField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        editPanel.add(new JLabel("Expiry Date:"), gbc);
        gbc.gridx = 1;
        editPanel.add(expiryField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton saveBtn = createStyledButton("Save", new Color(76, 175, 80), Color.BLACK);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String quantity = qtyField.getText().trim();
            String unit = unitField.getText().trim();
            String expiryDate = expiryField.getText().trim();

            if (!name.isEmpty() && !quantity.isEmpty() && !unit.isEmpty() && !expiryDate.isEmpty()) {
                try {
                    int qty = Integer.parseInt(quantity);
                    if (qty <= 0) {
                        JOptionPane.showMessageDialog(editForm, "Quantity must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    LocalDate.parse(expiryDate, formatter); // Validate date
                    
                    tableModel.setValueAt(name, row, 0);
                    tableModel.setValueAt(quantity, row, 1);
                    tableModel.setValueAt(unit, row, 2);
                    tableModel.setValueAt(expiryDate, row, 3);
                    editForm.dispose();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(editForm, "Please enter a valid number for quantity!", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(editForm, "Invalid date format. Please use dd/MM/yyyy", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(editForm, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(158, 158, 158), Color.BLACK);
        cancelBtn.addActionListener(e -> editForm.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        editPanel.add(buttonPanel, gbc);

        editForm.add(editPanel);
        editForm.setVisible(true);
    }

    private void showCard(String name) {
        cardLayout.show(mainPanel, name);
    }
}
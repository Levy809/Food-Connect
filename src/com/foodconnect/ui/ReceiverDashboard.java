package com.foodconnect.ui;

import com.foodconnect.model.Donation;
import com.foodconnect.model.Pickup;
import com.foodconnect.model.Receiver;
import com.foodconnect.model.Item;
import com.foodconnect.service.ReceiverService;
import com.foodconnect.service.DonorService;
import com.foodconnect.service.DonationService;
import com.foodconnect.service.ItemService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReceiverDashboard extends JPanel {

    private JFrame mainFrame;
    private Receiver receiver;  // The logged-in receiver object

    private JTable inventoryTable;
    private JTable pickupsTable;
    
    private DefaultTableModel inventoryTableModel;
    private DefaultTableModel pickupsTableModel;
    
    private List<Pickup> pickups;
    private List<Item> inventoryItems;
    private JComboBox<String> statusFilter;
    
    private JPanel sidebar, mainPanel;
    private CardLayout cardLayout;

    private ReceiverService receiverService;
    private DonationService donationService;
    private ItemService itemService;
    private DonorService donorService;

    public ReceiverDashboard(JFrame frame, Receiver receiver) {
        if (receiver == null) {
            throw new IllegalStateException("Receiver is not set! Cannot initialize dashboard.");
        }

        this.mainFrame = frame;
        this.receiver = receiver;

        // Initialize Services
        receiverService = new ReceiverService();
        donationService = new DonationService();
        itemService = new ItemService();
        donorService = new DonorService();

        // Initialize lists ONLY (no data)
        pickups = new ArrayList<>();
        inventoryItems = new ArrayList<>();


        setLayout(new BorderLayout());

        // Sidebar with enhanced gradient and shadow
            sidebar = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Enhanced gradient with more depth
                    Color startColor = new Color(156, 39, 176);  // Purple
                    Color midColor = new Color(129, 48, 170);    // Mid purple
                    Color endColor = new Color(103, 58, 183);    // Deep purple
                    GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());

                    // Add subtle vertical highlight
                    g2d.setColor(new Color(255, 255, 255, 15));
                    g2d.fillRect(getWidth() - 50, 0, 50, getHeight());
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

            // Navigation buttons with improved styling
            addSidebarNavButton("Dashboard", "📊", "Dashboard");
            addSidebarNavButton("Food Inventory", "📦", "Inventory");
            addSidebarActionButton("Schedule Pickup", "🚚", () -> openPickupForm());
            addSidebarNavButton("My Pickups", "🚚", "MyPickups");

            addSidebarNavButton("My Profile", "👤", "MyProfile");

            add(sidebar, BorderLayout.WEST);

            // Main panel with card layout
            cardLayout = new CardLayout();
            mainPanel = new JPanel(cardLayout);
            mainPanel.setBackground(new Color(245, 247, 250)); // Light blue-gray background

            mainPanel.add(createDashboardPanel(), "Dashboard");
            mainPanel.add(createInventoryPanel(), "Inventory");
            mainPanel.add(createMyPickupsPanel(), "MyPickups");
            mainPanel.add(createProfilePanel(), "MyProfile");

            add(mainPanel, BorderLayout.CENTER);
            cardLayout.show(mainPanel, "Dashboard");
        }
}
        
        private JPanel createStatCard(String title, String value, String icon, Color startColor, Color endColor) {
            JPanel card = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Create gradient background
                    GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                    // Add subtle shadow effect
                    g2d.setColor(new Color(0, 0, 0, 30));
                    g2d.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 15, 15);
                }
            };
            card.setLayout(new BorderLayout());
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Top section with icon and value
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

            // Bottom section with title
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            titleLabel.setForeground(new Color(255, 255, 255, 200)); // Semi-transparent white

            card.add(topPanel, BorderLayout.CENTER);
            card.add(titleLabel, BorderLayout.SOUTH);

            // Add hover effect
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

        class PickupsButtonRenderer extends JButton implements TableCellRenderer {

            public PickupsButtonRenderer() {
                setOpaque(true);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setForeground(Color.WHITE);
                setBackground(new Color(156, 39, 176));
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                setText("Actions");
            }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                return this;
            }
        }

        class PickupsButtonEditor extends DefaultCellEditor {

            private JButton button;
            private String label;
            private boolean isPushed;
            private JTable table;
            private int row;

            public PickupsButtonEditor(JCheckBox checkBox) {
                super(checkBox);
                button = new JButton();
                button.setOpaque(true);
                button.setFont(new Font("Segoe UI", Font.BOLD, 12));
                button.setForeground(Color.WHITE);
                button.setBackground(new Color(156, 39, 176));
                button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                button.setText("Actions");
                button.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        fireEditingStopped();
                    }
                });
            }

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                this.table = table;
                this.row = row;
                label = (value == null) ? "Actions" : value.toString();
                button.setText(label);
                isPushed = true;
                return button;
            }

            @Override
            public Object getCellEditorValue() {
                if (isPushed) {
                    // Show pickup actions dialog
                    showPickupActionDialog(row);
                }
                isPushed = false;
                return label;
            }

            private void showPickupActionDialog(int row) {
                // Create a popup menu with edit and delete options
                JPopupMenu popupMenu = new JPopupMenu();
                popupMenu.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

                JMenuItem editItem = new JMenuItem("✏️ Edit Pickup");
                editItem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                editItem.setBackground(Color.WHITE);
                editItem.setForeground(new Color(156, 39, 176));
                editItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                editItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        PickupItem pickup = pickups.get(row);
                        openEditPickupForm(pickup, row);
                    }
                });

                JMenuItem deleteItem = new JMenuItem("🗑️ Delete Pickup");
                deleteItem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                deleteItem.setBackground(Color.WHITE);
                deleteItem.setForeground(new Color(244, 67, 54));
                deleteItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                deleteItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        int confirm = JOptionPane.showConfirmDialog(
                                FoodConnectDashboard.this,
                                "Are you sure you want to delete this pickup?",
                                "Confirm Delete",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );

                        if (confirm == JOptionPane.YES_OPTION) {
                            pickups.remove(row);
                            refreshPickupsTable();
                            JOptionPane.showMessageDialog(FoodConnectDashboard.this, "Pickup deleted successfully!");
                        }
                    }
                });

                // Add hover effects for menu items
                MouseAdapter hoverAdapter = new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        JMenuItem item = (JMenuItem) e.getSource();
                        if (item.getText().contains("Edit")) {
                            item.setBackground(new Color(156, 39, 176, 30));
                        } else {
                            item.setBackground(new Color(244, 67, 54, 30));
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        JMenuItem item = (JMenuItem) e.getSource();
                        item.setBackground(Color.WHITE);
                    }
                };

                editItem.addMouseListener(hoverAdapter);
                deleteItem.addMouseListener(hoverAdapter);

                popupMenu.add(editItem);
                popupMenu.add(deleteItem);

                // Get the button location and show popup
                Rectangle rect = table.getCellRect(row, 3, true);
                Point p = table.getLocationOnScreen();
                popupMenu.show(table, rect.x, rect.y + rect.height);
            }
        }

        private JPanel createMyPickupsPanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250)); // Consistent background color

            // Header with modern design
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(245, 247, 250));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

            JLabel iconLabel = new JLabel("🚚", SwingConstants.LEFT);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

            JLabel title = new JLabel("My Pickups", JLabel.LEFT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(46, 125, 50)); // Green matching sidebar

            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setOpaque(false);
            titlePanel.add(iconLabel);
            titlePanel.add(title);

            headerPanel.add(titlePanel, BorderLayout.WEST);

            // Add pickup count
            JLabel countLabel = new JLabel("Total: " + pickups.size() + " pickups", SwingConstants.RIGHT);
            countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            countLabel.setForeground(new Color(97, 97, 97));
            headerPanel.add(countLabel, BorderLayout.EAST);

            panel.add(headerPanel, BorderLayout.NORTH);

            // Search and filter panel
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
                    filterPickupsTable(searchField.getText());
                }
            });

            JLabel searchLabel = new JLabel("Search:");
            searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            searchLabel.setForeground(new Color(97, 97, 97));

            searchLeftPanel.add(searchLabel);
            searchLeftPanel.add(Box.createHorizontalStrut(5));
            searchLeftPanel.add(searchField);

            searchPanel.add(searchLeftPanel, BorderLayout.WEST);

            panel.add(searchPanel, BorderLayout.NORTH);

            // Table model
            pickupsTableModel = new DefaultTableModel(new Object[]{"Pickup Name", "Time", "Location", "Actions"}, 0);

            // Populate table with data
            refreshPickupsTable();

            // Create table with custom renderer
            pickupsTable = new JTable(pickupsTableModel) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 3; // Only the Actions column is editable
                }
            };

            pickupsTable.setRowHeight(35);
            pickupsTable.setTableHeader(new JTableHeader(pickupsTable.getColumnModel()) {
                @Override
                public Dimension getPreferredSize() {
                    Dimension d = super.getPreferredSize();
                    d.height = 45; // Set your desired header height
                    return d;
                }
            });
            pickupsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            pickupsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            pickupsTable.getTableHeader().setBackground(new Color(156, 39, 176)); // Purple matching sidebar
            pickupsTable.getTableHeader().setForeground(Color.WHITE);
            pickupsTable.getTableHeader().setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Added padding

            // Updated selection colors to match button
            pickupsTable.setSelectionBackground(new Color(156, 39, 176, 150)); // Semi-transparent purple
            pickupsTable.setSelectionForeground(Color.WHITE); // White text for better contrast
            pickupsTable.setGridColor(new Color(230, 230, 230));

            // Set selection mode
            pickupsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            pickupsTable.setRowSelectionAllowed(true);
            pickupsTable.setColumnSelectionAllowed(false);

            // Override the cell selection behavior to prevent focus issues
            pickupsTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

            // Alternating row colors with proper selection handling
            pickupsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                    if (isSelected) {
                        // Use a semi-transparent green for selection
                        component.setBackground(new Color(156, 39, 176, 150));
                        component.setForeground(Color.WHITE); // White text for readability
                    } else {
                        // Alternating row colors for non-selected rows
                        if (row % 2 == 0) {
                            component.setBackground(new Color(250, 250, 250));
                        } else {
                            component.setBackground(Color.WHITE);
                        }
                        component.setForeground(Color.BLACK); // Black text for non-selected rows
                    }

                    // Special handling for the Actions column to maintain button appearance
                    if (column == 3) {
                        if (isSelected) {
                            component.setBackground(new Color(156, 39, 176, 150));
                        } else {
                            component.setBackground(new Color(156, 39, 176));
                        }
                        component.setForeground(Color.WHITE);
                    }

                    return component;
                }
            });

            // Custom button renderer and editor for the Actions column
            pickupsTable.getColumn("Actions").setCellRenderer(new PickupsButtonRenderer());
            pickupsTable.getColumn("Actions").setCellEditor(new PickupsButtonEditor(new JCheckBox()));

            JScrollPane scrollPane = new JScrollPane(pickupsTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            panel.add(scrollPane, BorderLayout.CENTER);

            // Add buttons panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(new Color(245, 247, 250));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));

            JButton addButton = createStyledButton("Schedule Pickup", new Color(156, 39, 176), Color.WHITE);
            addButton.addActionListener(e -> openPickupForm());

            buttonPanel.add(addButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            return panel;
        }

        private void openPickupForm() {
            JFrame form = new JFrame("Schedule Pickup");
            form.setSize(500, 400);
            form.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField nameField = new JTextField(20);
            JTextField timeField = new JTextField(20);
            JTextField locationField = new JTextField(20);

            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(new JLabel("Pickup Name:"), gbc);

            gbc.gridx = 1;
            panel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(new JLabel("Time:"), gbc);

            gbc.gridx = 1;
            panel.add(timeField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(new JLabel("Location:"), gbc);

            gbc.gridx = 1;
            panel.add(locationField, gbc);

            // Buttons
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

            JButton submitBtn = createStyledButton("Schedule", new Color(156, 39, 176), Color.WHITE);
            submitBtn.addActionListener(e -> {
                String name = nameField.getText();
                String time = timeField.getText();
                String location = locationField.getText();

                if (!name.isEmpty() && !time.isEmpty() && !location.isEmpty()) {
                    pickups.add(new PickupItem(name, time, location));
                    refreshPickupsTable();
                    form.dispose();
                    JOptionPane.showMessageDialog(this, "Pickup Scheduled!");
                } else {
                    JOptionPane.showMessageDialog(form, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton cancelBtn = createStyledButton("Cancel", new Color(244, 67, 54), Color.WHITE);
            cancelBtn.addActionListener(e -> form.dispose());

            buttonPanel.add(submitBtn);
            buttonPanel.add(cancelBtn);
            panel.add(buttonPanel, gbc);

            form.add(panel);
            form.setVisible(true);
        }

        private JPanel createProfilePanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(245, 247, 250));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

            JLabel iconLabel = new JLabel("👤", SwingConstants.LEFT);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

            JLabel title = new JLabel("My Profile", JLabel.LEFT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(156, 39, 176));

            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setOpaque(false);
            titlePanel.add(iconLabel);
            titlePanel.add(title);

            headerPanel.add(titlePanel, BorderLayout.WEST);
            panel.add(headerPanel, BorderLayout.NORTH);

            // Profile form panel
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(245, 247, 250));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;

            // Profile fields
            JTextField nameField = new JTextField(20);
            JTextField emailField = new JTextField(20);
            JTextField phoneField = new JTextField(20);
            JPasswordField currentPasswordField = new JPasswordField(20);
            JPasswordField newPasswordField = new JPasswordField(20);
            JPasswordField confirmPasswordField = new JPasswordField(20);

            // Add profile fields
            gbc.gridx = 0;
            gbc.gridy = 0;
            formPanel.add(new JLabel("Name:"), gbc);
            gbc.gridx = 1;
            formPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            formPanel.add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            formPanel.add(emailField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            formPanel.add(new JLabel("Phone:"), gbc);
            gbc.gridx = 1;
            formPanel.add(phoneField, gbc);

            // Password change section
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            formPanel.add(new JLabel("<html><br><b>Change Password</b></html>"), gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.gridwidth = 1;
            formPanel.add(new JLabel("Current Password:"), gbc);
            gbc.gridx = 1;
            formPanel.add(currentPasswordField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 5;
            formPanel.add(new JLabel("New Password:"), gbc);
            gbc.gridx = 1;
            formPanel.add(newPasswordField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 6;
            formPanel.add(new JLabel("Confirm New Password:"), gbc);
            gbc.gridx = 1;
            formPanel.add(confirmPasswordField, gbc);

            // Buttons panel
            JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonsPanel.setBackground(new Color(245, 247, 250));

            JButton updateButton = new JButton("Update Profile");
            updateButton.setOpaque(true);
            updateButton.setBackground(new Color(156, 39, 176));
            updateButton.setForeground(Color.WHITE);
            updateButton.setFocusPainted(false);
            updateButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            updateButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            updateButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

            // Add hover effect for update button
            updateButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    updateButton.setBackground(new Color(126, 19, 146)); // Darker purple on hover
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    updateButton.setBackground(new Color(156, 39, 176)); // Return to normal purple
                }
            });

            updateButton.addActionListener(e -> {
                // Validate and update profile
                String name = nameField.getText();
                String email = emailField.getText();
                String phone = phoneField.getText();

                if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "Please fill in all profile fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update password if provided
                char[] currentPassword = currentPasswordField.getPassword();
                char[] newPassword = newPasswordField.getPassword();
                char[] confirmPassword = confirmPasswordField.getPassword();

                if (newPassword.length > 0) {
                    if (currentPassword.length == 0) {
                        JOptionPane.showMessageDialog(panel, "Please enter your current password", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (!Arrays.equals(newPassword, confirmPassword)) {
                        JOptionPane.showMessageDialog(panel, "New passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Here you would validate the current password and update with the new one
                    // For this example, we'll just show a success message
                }

                // Show success message
                JOptionPane.showMessageDialog(panel, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            });

            JButton logoutButton = new JButton("Logout");
            logoutButton.setFocusPainted(false);
            logoutButton.setOpaque(true);
            logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            logoutButton.setBackground(new Color(244, 67, 54));
            logoutButton.setForeground(Color.WHITE);
            logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

            logoutButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    logoutButton.setBackground(new Color(214, 37, 44)); // Darker red on hover
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    logoutButton.setBackground(new Color(244, 67, 54)); // Return to normal red
                }
            });

            logoutButton.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                        panel,
                        "Are you sure you want to logout?",
                        "Confirm Logout",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                }
            });

            buttonsPanel.add(updateButton);
            buttonsPanel.add(Box.createHorizontalStrut(10));
            buttonsPanel.add(logoutButton);

            gbc.gridx = 0;
            gbc.gridy = 7;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.EAST;
            formPanel.add(buttonsPanel, gbc);

            panel.add(formPanel, BorderLayout.CENTER);

            // Add the profile panel to the mainPanel with card layout
            mainPanel.add(panel, "MyProfile");

            return panel;
        }

        private void addSidebarNavButton(String text, String icon, String cardName) {
            JPanel buttonPanel = new JPanel(new BorderLayout());
            buttonPanel.setOpaque(false);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

            // Icon label with better sizing
            JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
            iconLabel.setForeground(Color.WHITE);
            iconLabel.setPreferredSize(new Dimension(40, 30));

            // Button text with enhanced styling
            JButton btn = new JButton(text);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);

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

            btn.addActionListener(e -> showCard(cardName));

            // Special handling for logout button
            if (text.equals("Logout")) {
                btn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to logout?",
                            "Confirm Logout",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        dispose();
                    }
                });
            }

            buttonPanel.add(iconLabel, BorderLayout.WEST);
            buttonPanel.add(btn, BorderLayout.CENTER);
            sidebar.add(buttonPanel);
            sidebar.add(Box.createVerticalStrut(5));
        }

        private void addSidebarActionButton(String text, String icon, Runnable action) {
            JPanel buttonPanel = new JPanel(new BorderLayout());
            buttonPanel.setOpaque(false);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

            // Icon label with better sizing
            JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
            iconLabel.setForeground(Color.WHITE);
            iconLabel.setPreferredSize(new Dimension(40, 30));

            // Button text with enhanced styling
            JButton btn = new JButton(text);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);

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

            btn.addActionListener(e -> action.run());

            // Special handling for logout button
            if (text.equals("Logout")) {
                btn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Are you sure you want to logout?",
                            "Confirm Logout",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        SwingUtilities.getWindowAncestor(this).dispose();

                    }
                });
            }

            buttonPanel.add(iconLabel, BorderLayout.WEST);
            buttonPanel.add(btn, BorderLayout.CENTER);
            sidebar.add(buttonPanel);
            sidebar.add(Box.createVerticalStrut(5));
        }

        private JPanel createDashboardPanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250)); // Consistent background color

            // Header with modern design
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(245, 247, 250));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

            JLabel iconLabel = new JLabel("📊", SwingConstants.LEFT);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

            JLabel title = new JLabel("Dashboard", JLabel.LEFT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(156, 39, 176)); // Purple matching sidebar

            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setOpaque(false);
            titlePanel.add(iconLabel);
            titlePanel.add(title);

            headerPanel.add(titlePanel, BorderLayout.WEST);

            // Add date/time display
            JLabel dateTimeLabel = new JLabel(new SimpleDateFormat("EEEE, MMMM dd, yyyy").format(new Date()), SwingConstants.RIGHT);
            dateTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            dateTimeLabel.setForeground(new Color(97, 97, 97));
            headerPanel.add(dateTimeLabel, BorderLayout.EAST);

            panel.add(headerPanel, BorderLayout.NORTH);

            // Stats panel with modern cards
            JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
            statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
            statsPanel.setBackground(new Color(245, 247, 250));

            // Create stat cards with modern design
            statsPanel.add(createSummaryCard("Total Donations", "247", "📦",
                    new Color(156, 39, 176), new Color(103, 58, 183))); // Purple gradient
            // statsPanel.add(createSummaryCard("Fresh Items", "189", "✅",
            //         new Color(76, 175, 80), new Color(56, 142, 60))); // Green gradient
            // statsPanel.add(createSummaryCard("Expiring Soon", "42", "⚠️",
            //         new Color(255, 152, 0), new Color(245, 124, 0))); // Orange gradient
            // statsPanel.add(createSummaryCard("People Helped", "1,247", "👥",
            //         new Color(41, 182, 246), new Color(3, 169, 244))); // Blue gradient
            statsPanel.add(createStatCard("Total Pickups", String.valueOf(pickups.size()), "🚚",
                    new Color(41, 182, 246), new Color(3, 169, 244))); // Blue gradient
            statsPanel.add(createStatCard("Pending Pickups", String.valueOf(pickups.size()), "⏰",
                    new Color(255, 152, 0), new Color(245, 124, 0))); // Orange gradient

            panel.add(statsPanel, BorderLayout.CENTER);


            return panel;
        }

        private void filterPickupsTable(String searchText) {
            pickupsTableModel.setRowCount(0);
            String searchLower = searchText.toLowerCase();

            for (PickupItem item : pickups) {
                if (item.name.toLowerCase().contains(searchLower)
                        || item.time.toLowerCase().contains(searchLower)
                        || item.location.toLowerCase().contains(searchLower)) {
                    pickupsTableModel.addRow(new Object[]{
                        item.name, item.time, item.location, "Actions"
                    });
                }
            }
        }

        private void refreshPickupsTable() {
            pickupsTableModel.setRowCount(0);
            for (PickupItem item : pickups) {
                pickupsTableModel.addRow(new Object[]{
                    item.name, item.time, item.location, "Actions"
                });
            }
        }

        private void openEditPickupForm(PickupItem item, int row) {
            JDialog dialog = new JDialog(this, "Edit Pickup", true);
            dialog.setSize(500, 350);
            dialog.setLocationRelativeTo(this);
            dialog.setResizable(false);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250));

            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(156, 39, 176));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

            JLabel headerTitle = new JLabel("Edit Pickup Information");
            headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
            headerTitle.setForeground(Color.WHITE);

            headerPanel.add(headerTitle, BorderLayout.WEST);
            panel.add(headerPanel, BorderLayout.NORTH);

            // Form content
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(245, 247, 250));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Form fields with current values
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            JLabel nameLabel = new JLabel("Pickup Name:");
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(nameLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField nameField = new JTextField(item.name, 20);
            nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            nameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            formPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.weightx = 0;
            JLabel timeLabel = new JLabel("Time:");
            timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(timeLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField timeField = new JTextField(item.time, 20);
            timeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            timeField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            formPanel.add(timeField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.weightx = 0;
            JLabel locationLabel = new JLabel("Location:");
            locationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(locationLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField locationField = new JTextField(item.location, 20);
            locationField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            locationField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            formPanel.add(locationField, gbc);

            // Buttons
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.weightx = 0;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
            buttonPanel.setOpaque(false);

            JButton updateButton = createStyledButton("Update", new Color(156, 39, 176), Color.WHITE);
            updateButton.addActionListener(e -> {
                item.name = nameField.getText();
                item.time = timeField.getText();
                item.location = locationField.getText();

                // Update the table
                pickupsTableModel.setValueAt(item.name, row, 0);
                pickupsTableModel.setValueAt(item.time, row, 1);
                pickupsTableModel.setValueAt(item.location, row, 2);

                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Pickup Updated!");
            });

            JButton cancelButton = createStyledButton("Cancel", new Color(244, 67, 54), Color.WHITE);
            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(updateButton);
            buttonPanel.add(cancelButton);
            formPanel.add(buttonPanel, gbc);

            panel.add(formPanel, BorderLayout.CENTER);
            dialog.add(panel);
            dialog.setVisible(true);
        }

        static class PickupItem {

            String name, time, location;

            public PickupItem(String name, String time, String location) {
                this.name = name;
                this.time = time;
                this.location = location;
            }
        }

        private JPanel createSummaryCard(String title, String value, String icon, Color startColor, Color endColor) {
            JPanel card = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Create gradient background
                    GradientPaint gradient = new GradientPaint(0, 0, startColor, 0, getHeight(), endColor);
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                    // Add subtle shadow effect
                    g2d.setColor(new Color(0, 0, 0, 30));
                    g2d.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 15, 15);

                    // Add highlight at the top
                    g2d.setColor(new Color(255, 255, 255, 20));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 3, 15, 15);
                }
            };
            card.setLayout(new BorderLayout());
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Create a container for the top section with proper layout
            JPanel topContainer = new JPanel(new BorderLayout());
            topContainer.setOpaque(false);

            // Icon section with proper alignment
            JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            iconPanel.setOpaque(false);

            JLabel iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
            iconLabel.setForeground(Color.WHITE);
            iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10)); // Add space between icon and value

            iconPanel.add(iconLabel);

            // Value section with proper alignment
            JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            valuePanel.setOpaque(false);

            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
            valueLabel.setForeground(Color.WHITE);

            valuePanel.add(valueLabel);

            // Add icon and value panels to the container
            topContainer.add(iconPanel, BorderLayout.WEST);
            topContainer.add(valuePanel, BorderLayout.EAST);

            // Bottom section with title
            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            titleLabel.setForeground(new Color(255, 255, 255, 200)); // Semi-transparent white
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

            card.add(topContainer, BorderLayout.CENTER);
            card.add(titleLabel, BorderLayout.SOUTH);

            // Add hover effect with subtle glow
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    // Add a subtle glow effect
                    card.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createEmptyBorder(20, 20, 20, 20),
                            BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 2)
                    ));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.setCursor(Cursor.getDefaultCursor());
                    card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                }
            });

            // Add click action to show more details
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    JOptionPane.showMessageDialog(card,
                            "Detailed information about " + title + "\n"
                            + "This represents " + value + " in total.\n"
                            + "Click OK to continue.",
                            title + " Details",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            });

            return card;
        }

        private JPanel createInventoryPanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250)); // Consistent background color

            // Header with modern design
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(245, 247, 250));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

            JLabel iconLabel = new JLabel("📦", SwingConstants.LEFT);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

            JLabel title = new JLabel("Food Inventory", JLabel.LEFT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(156, 39, 176)); // Purple matching sidebar

            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setOpaque(false);
            titlePanel.add(iconLabel);
            titlePanel.add(title);

            headerPanel.add(titlePanel, BorderLayout.WEST);

            // Add inventory count
            JLabel countLabel = new JLabel("Total: " + inventoryItems.size() + " items", SwingConstants.RIGHT);
            countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            countLabel.setForeground(new Color(97, 97, 97));
            headerPanel.add(countLabel, BorderLayout.EAST);

            panel.add(headerPanel, BorderLayout.NORTH);

            // Search and filter panel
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
                    filterInventoryTable(searchField.getText());
                }
            });

            JLabel searchLabel = new JLabel("Search:");
            searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            searchLabel.setForeground(new Color(97, 97, 97));

            searchLeftPanel.add(searchLabel);
            searchLeftPanel.add(Box.createHorizontalStrut(5));
            searchLeftPanel.add(searchField);

            // Add status filter
            JLabel statusLabel = new JLabel("Status:");
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            statusLabel.setForeground(new Color(97, 97, 97));

            // Initialize the class member variable
            statusFilter = new JComboBox<>(new String[]{"All", "Fresh", "Expiring Soon", "Expired"});
            statusFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            statusFilter.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
            statusFilter.addActionListener(e -> filterInventoryTable(searchField.getText()));

            searchLeftPanel.add(Box.createHorizontalStrut(15));
            searchLeftPanel.add(statusLabel);
            searchLeftPanel.add(Box.createHorizontalStrut(5));
            searchLeftPanel.add(statusFilter);

            searchPanel.add(searchLeftPanel, BorderLayout.WEST);

            panel.add(searchPanel, BorderLayout.NORTH);

            // Table model
            inventoryTableModel = new DefaultTableModel(new Object[]{"Icon", "Name", "Quantity", "Donor", "Received Date", "Expiry Date", "Status", "Actions"}, 0);

            // Populate table with data
            refreshInventoryTable();

            // Create table with custom renderer
            inventoryTable = new JTable(inventoryTableModel) {
                @Override
                public Class<?> getColumnClass(int column) {
                    if (column == 0) {
                        return String.class; // Icon column
                    }
                    return super.getColumnClass(column);
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 7; // Only the Actions column is editable
                }
            };

            inventoryTable.setRowHeight(40);
            inventoryTable.setTableHeader(new JTableHeader(inventoryTable.getColumnModel()) {
                @Override
                public Dimension getPreferredSize() {
                    Dimension d = super.getPreferredSize();
                    d.height = 45; // Set your desired header height
                    return d;
                }
            });
            inventoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            inventoryTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            inventoryTable.getTableHeader().setBackground(new Color(156, 39, 176)); // Purple matching sidebar
            inventoryTable.getTableHeader().setForeground(Color.WHITE);
            inventoryTable.getTableHeader().setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20)); // Added padding

            // Updated selection colors to match button
            inventoryTable.setSelectionBackground(new Color(156, 39, 176, 150)); // Semi-transparent purple
            inventoryTable.setSelectionForeground(Color.WHITE); // White text for better contrast
            inventoryTable.setGridColor(new Color(230, 230, 230));

            // Set selection mode
            inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            inventoryTable.setRowSelectionAllowed(true);
            inventoryTable.setColumnSelectionAllowed(false);

            // Override the cell selection behavior to prevent focus issues
            inventoryTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

            // Alternating row colors with proper selection handling
            inventoryTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                    if (isSelected) {
                        // Use a semi-transparent purple for selection
                        component.setBackground(new Color(156, 39, 176, 150));
                        component.setForeground(Color.WHITE); // White text for readability
                    } else {
                        // Alternating row colors for non-selected rows
                        if (row % 2 == 0) {
                            component.setBackground(new Color(250, 250, 250));
                        } else {
                            component.setBackground(Color.WHITE);
                        }
                        component.setForeground(Color.BLACK); // Black text for non-selected rows
                    }

                    // Special handling for the Status column with color coding
                    if (column == 6) {
                        String status = (String) table.getValueAt(row, column);
                        if (!isSelected) {
                            if (status.toLowerCase().contains("expired")) {
                                component.setBackground(new Color(244, 67, 54, 30));
                                component.setForeground(new Color(244, 67, 54));
                            } else if (status.toLowerCase().contains("expiring")) {
                                component.setBackground(new Color(255, 152, 0, 30));
                                component.setForeground(new Color(255, 152, 0));
                            } else { // Fresh
                                component.setBackground(new Color(76, 175, 80, 30));
                                component.setForeground(new Color(76, 175, 80));
                            }
                        }
                    }

                    // Special handling for the Actions column to maintain button appearance
                    if (column == 7) {
                        if (isSelected) {
                            component.setBackground(new Color(156, 39, 176, 150));
                        } else {
                            component.setBackground(new Color(156, 39, 176));
                        }
                        component.setForeground(Color.WHITE);
                    }

                    return component;
                }
            });

            // Custom button renderer and editor for the Actions column
            inventoryTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
            inventoryTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox()));

            JScrollPane scrollPane = new JScrollPane(inventoryTable);
            scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            panel.add(scrollPane, BorderLayout.CENTER);

            // Add buttons panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(new Color(245, 247, 250));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));

            JButton addButton = createStyledButton("Add Item", new Color(156, 39, 176), Color.WHITE);
            addButton.addActionListener(e -> openAddItemDialog());

            JButton refreshButton = createStyledButton("Refresh", new Color(41, 182, 246), Color.WHITE);
            refreshButton.addActionListener(e -> refreshInventoryTable());

            buttonPanel.add(addButton);
            buttonPanel.add(refreshButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            return panel;
        }

        private void filterInventoryTable(String searchText) {
            inventoryTableModel.setRowCount(0);
            String searchLower = searchText.toLowerCase();

            // Get the selected status filter using the class member variable
            String selectedStatus = (String) statusFilter.getSelectedItem();

            for (FoodItem item : inventoryItems) {
                boolean matchesSearch = item.name.toLowerCase().contains(searchLower)
                        || item.quantity.toLowerCase().contains(searchLower)
                        || item.donor.toLowerCase().contains(searchLower)
                        || item.detailedStatus.toLowerCase().contains(searchLower);

                boolean matchesStatus = selectedStatus.equals("All")
                        || (selectedStatus.equals("Fresh") && !item.detailedStatus.toLowerCase().contains("expir"))
                        || (selectedStatus.equals("Expiring Soon") && item.detailedStatus.toLowerCase().contains("expiring"))
                        || (selectedStatus.equals("Expired") && item.detailedStatus.toLowerCase().contains("expired"));

                if (matchesSearch && matchesStatus) {
                    inventoryTableModel.addRow(new Object[]{
                        item.icon, item.name, item.quantity, item.donor,
                        item.receivedDate, item.expiryDate, item.detailedStatus, "Actions"
                    });
                }
            }
        }

        private void refreshInventoryTable() {
            inventoryTableModel.setRowCount(0);
            for (FoodItem item : inventoryItems) {
                inventoryTableModel.addRow(new Object[]{
                    item.icon, item.name, item.quantity, item.donor,
                    item.receivedDate, item.expiryDate, item.detailedStatus, "Actions"
                });
            }
        }

        private void openAddItemDialog() {
            JDialog dialog = new JDialog(this, "Add New Food Item", true);
            dialog.setSize(500, 550);
            dialog.setLocationRelativeTo(this);
            dialog.setResizable(true);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250));

            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(156, 39, 176));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

            JLabel headerTitle = new JLabel("Add New Food Item");
            headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
            headerTitle.setForeground(Color.WHITE);

            headerPanel.add(headerTitle, BorderLayout.WEST);
            panel.add(headerPanel, BorderLayout.NORTH);

            // Form content
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(245, 247, 250));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Form fields
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.weightx = 0;
            JLabel nameLabel = new JLabel("Name:");
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(nameLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField nameField = new JTextField(20);
            nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            nameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.weightx = 0;
            JLabel quantityLabel = new JLabel("Quantity:");
            quantityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(quantityLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField quantityField = new JTextField(20);
            quantityField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            quantityField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(quantityField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.weightx = 0;
            JLabel donorLabel = new JLabel("Donor:");
            donorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(donorLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField donorField = new JTextField(20);
            donorField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            donorField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(donorField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.weightx = 0;
            JLabel receivedDateLabel = new JLabel("Received Date (dd/MM/yyyy):");
            receivedDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(receivedDateLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField receivedDateField = new JTextField(20);
            receivedDateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            receivedDateField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(receivedDateField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.weightx = 0;
            JLabel expiryDateLabel = new JLabel("Expiry Date (dd/MM/yyyy):");
            expiryDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(expiryDateLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField expiryDateField = new JTextField(20);
            expiryDateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            expiryDateField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(expiryDateField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 5;
            gbc.weightx = 0;
            JLabel statusLabel = new JLabel("Status:");
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(statusLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Fresh", "Expiring Soon", "Expired"});
            statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            statusCombo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
            formPanel.add(statusCombo, gbc);

            gbc.gridx = 0;
            gbc.gridy = 6;
            gbc.weightx = 0;
            JLabel iconLabel = new JLabel("Icon:");
            iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(iconLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JComboBox<String> iconCombo = new JComboBox<>(new String[]{"🍚", "🍞", "🥫", "🥛", "🍎", "🥦", "🥕", "🍖"});
            iconCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            iconCombo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
            formPanel.add(iconCombo, gbc);

            // Buttons
            gbc.gridx = 0;
            gbc.gridy = 7;
            gbc.gridwidth = 2;
            gbc.weightx = 0;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
            buttonPanel.setOpaque(false);

            JButton saveButton = createStyledButton("Save", new Color(156, 39, 176), Color.WHITE);
            saveButton.addActionListener(e -> {
                // 1. Get all text and trim whitespace
                String name = nameField.getText().trim();
                String quantity = quantityField.getText().trim();
                String donor = donorField.getText().trim();
                String receivedDate = receivedDateField.getText().trim();
                String expiryDate = expiryDateField.getText().trim();
                String status = (String) statusCombo.getSelectedItem();
                String icon = (String) iconCombo.getSelectedItem();

                // 2. Validate for empty required fields
                if (name.isEmpty() || quantity.isEmpty() || receivedDate.isEmpty() || expiryDate.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all required fields (Name, Quantity, Received Date, Expiry Date).", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return; // Stop execution
                }

                // 3. Validate date format and logic
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    sdf.setLenient(false); // Enforce strict validation (e.g., 31/02/2023 is invalid)

                    Date parsedReceivedDate = sdf.parse(receivedDate);
                    Date parsedExpiryDate = sdf.parse(expiryDate);

                    // Check if expiry date is after received date
                    if (!parsedExpiryDate.after(parsedReceivedDate)) {
                        JOptionPane.showMessageDialog(dialog, "Expiry date must be after the received date.", "Date Logic Error", JOptionPane.ERROR_MESSAGE);
                        return; // Stop execution
                    }

                    // 4. If all validations pass, save the item
                    Color statusColor = status.equals("Expired") ? Color.RED
                            : status.equals("Expiring Soon") ? new Color(255, 152, 0) : Color.GREEN;
                    inventoryItems.add(new FoodItem(name, quantity, donor, receivedDate, expiryDate, status, statusColor, icon));
                    refreshInventoryTable();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Food item added successfully!");

                } catch (ParseException ex) {
                    // This block is executed if sdf.parse() fails
                    JOptionPane.showMessageDialog(dialog, "Invalid date format. Please use dd/MM/yyyy (e.g., 25/12/2023).", "Date Format Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton cancelButton = createStyledButton("Cancel", new Color(244, 67, 54), Color.WHITE);
            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            formPanel.add(buttonPanel, gbc);

            panel.add(formPanel, BorderLayout.CENTER);
            dialog.add(panel);
            dialog.setVisible(true);
        }

        private void openEditItemDialog(FoodItem item, int row) {
            JDialog dialog = new JDialog(this, "Edit Food Item", true);
            dialog.setSize(500, 550);
            dialog.setLocationRelativeTo(this);
            dialog.setResizable(true);

            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(245, 247, 250));

            // Header
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(new Color(156, 39, 176));
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

            JLabel headerTitle = new JLabel("Edit Food Item");
            headerTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
            headerTitle.setForeground(Color.WHITE);
            headerPanel.add(headerTitle, BorderLayout.WEST);
            panel.add(headerPanel, BorderLayout.NORTH);

            // Form content
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(new Color(245, 247, 250));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Form fields with current values
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.weightx = 0;
            JLabel nameLabel = new JLabel("Name:");
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(nameLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField nameField = new JTextField(item.name, 20);
            nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            nameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.weightx = 0;
            JLabel quantityLabel = new JLabel("Quantity:");
            quantityLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(quantityLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField quantityField = new JTextField(item.quantity, 20);
            quantityField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            quantityField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(quantityField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.weightx = 0;
            JLabel donorLabel = new JLabel("Donor:");
            donorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(donorLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField donorField = new JTextField(item.donor, 20);
            donorField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            donorField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(donorField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.weightx = 0;
            JLabel receivedDateLabel = new JLabel("Received Date (dd/MM/yyyy):");
            receivedDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(receivedDateLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField receivedDateField = new JTextField(item.receivedDate, 20);
            receivedDateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            receivedDateField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(receivedDateField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.weightx = 0;
            JLabel expiryDateLabel = new JLabel("Expiry Date (dd/MM/yyyy):");
            expiryDateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(expiryDateLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JTextField expiryDateField = new JTextField(item.expiryDate, 20);
            expiryDateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            expiryDateField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            formPanel.add(expiryDateField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 5;
            gbc.weightx = 0;
            JLabel statusLabel = new JLabel("Status:");
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(statusLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Fresh", "Expiring Soon", "Expired"});
            statusCombo.setSelectedItem(item.detailedStatus);
            statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            statusCombo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
            formPanel.add(statusCombo, gbc);

            gbc.gridx = 0;
            gbc.gridy = 6;
            gbc.weightx = 0;
            JLabel iconLabel = new JLabel("Icon:");
            iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            formPanel.add(iconLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            JComboBox<String> iconCombo = new JComboBox<>(new String[]{"🍚", "🍞", "🥫", "🥛", "🍎", "🥦", "🥕", "🍖"});
            iconCombo.setSelectedItem(item.icon);
            iconCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            iconCombo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
            formPanel.add(iconCombo, gbc);

            // Buttons
            gbc.gridx = 0;
            gbc.gridy = 7;
            gbc.gridwidth = 2;
            gbc.weightx = 0;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
            buttonPanel.setOpaque(false);

            JButton saveButton = createStyledButton("Save", new Color(156, 39, 176), Color.WHITE);
            saveButton.addActionListener(e -> {
                // 1. Get all text and trim whitespace
                String name = nameField.getText().trim();
                String quantity = quantityField.getText().trim();
                String donor = donorField.getText().trim();
                String receivedDate = receivedDateField.getText().trim();
                String expiryDate = expiryDateField.getText().trim();
                String status = (String) statusCombo.getSelectedItem();
                String icon = (String) iconCombo.getSelectedItem();

                // 2. Validate for empty required fields
                if (name.isEmpty() || quantity.isEmpty() || receivedDate.isEmpty() || expiryDate.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all required fields (Name, Quantity, Received Date, Expiry Date).", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return; // Stop execution
                }

                // 3. Validate date format and logic
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    sdf.setLenient(false); // Enforce strict validation

                    Date parsedReceivedDate = sdf.parse(receivedDate);
                    Date parsedExpiryDate = sdf.parse(expiryDate);

                    // Check if expiry date is after received date
                    if (!parsedExpiryDate.after(parsedReceivedDate)) {
                        JOptionPane.showMessageDialog(dialog, "Expiry date must be after the received date.", "Date Logic Error", JOptionPane.ERROR_MESSAGE);
                        return; // Stop execution
                    }

                    // 4. If all validations pass, update the item
                    item.name = name;
                    item.quantity = quantity;
                    item.donor = donor;
                    item.receivedDate = receivedDate;
                    item.expiryDate = expiryDate;
                    item.detailedStatus = status;
                    item.statusColor = status.equals("Expired") ? Color.RED
                            : status.equals("Expiring Soon") ? new Color(255, 152, 0) : Color.GREEN;
                    item.icon = icon;

                    // Update the table model
                    inventoryTableModel.setValueAt(icon, row, 0);
                    inventoryTableModel.setValueAt(name, row, 1);
                    inventoryTableModel.setValueAt(quantity, row, 2);
                    inventoryTableModel.setValueAt(donor, row, 3);
                    inventoryTableModel.setValueAt(receivedDate, row, 4);
                    inventoryTableModel.setValueAt(expiryDate, row, 5);
                    inventoryTableModel.setValueAt(status, row, 6);

                    dialog.dispose();
                    JOptionPane.showMessageDialog(this, "Food item updated successfully!");

                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Invalid date format. Please use dd/MM/yyyy (e.g., 25/12/2023).", "Date Format Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton cancelButton = createStyledButton("Cancel", new Color(244, 67, 54), Color.WHITE);
            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            formPanel.add(buttonPanel, gbc);

            panel.add(formPanel, BorderLayout.CENTER);
            dialog.add(panel);
            dialog.setVisible(true);
        }

        private JPanel createActivityPanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(240, 240, 240));

            // Title with icon
            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            titlePanel.setBackground(new Color(240, 240, 240));
            JLabel iconLabel = new JLabel("📋", SwingConstants.CENTER);
            iconLabel.setFont(new Font("Arial", Font.BOLD, 32));
            title.setFont(new Font("Arial", Font.BOLD, 24));
            titlePanel.add(iconLabel);
            titlePanel.add(title);
            panel.add(titlePanel, BorderLayout.NORTH);


            // Add button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(new Color(240, 240, 240));

            JButton addButton = createStyledButton("Add Activity", new Color(156, 39, 176), Color.WHITE);
            addButton.addActionListener(e -> openAddActivityDialog());

            buttonPanel.add(addButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            return panel;
        }

        
        private void showCard(String name) {
            cardLayout.show(mainPanel, name);
        }

        // Button renderer for the Actions column
        class ButtonRenderer extends JButton implements TableCellRenderer {

            public ButtonRenderer() {
                setOpaque(true);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setForeground(Color.WHITE);
                setBackground(new Color(156, 39, 176)); // Set the desired color here
                setFocusPainted(false); // Remove focus border
                setBorderPainted(false);
                setContentAreaFilled(true);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setMargin(new Insets(4, 8, 4, 8)); // Better padding
                setText("Actions"); // Set default text
            }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Keep the same color regardless of selection state
                if (isSelected) {
                    setBackground(new Color(156, 39, 176, 150)); // Same as table selection
                } else {
                    setBackground(new Color(156, 39, 176)); // Normal deep blue
                }
                setText("Actions");
                setForeground(Color.WHITE); // Ensure text is always white
                return this;
            }
        }

        // Button editor for the Actions column
        class ButtonEditor extends DefaultCellEditor {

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
                button.setBackground(new Color(156, 39, 176)); // Set the desired color here
                button.setFocusPainted(false); // Remove focus border
                button.setBorderPainted(false);
                button.setContentAreaFilled(true);
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                button.setMargin(new Insets(4, 8, 4, 8)); // Better padding

                // Add mouse listener to handle press/release states
                button.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        // Darker color when pressed for visual feedback
                        button.setBackground(new Color(126, 19, 146));
                        button.setForeground(Color.WHITE);
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        // Return to normal color
                        button.setBackground(new Color(156, 39, 176, 150));
                        button.setForeground(Color.WHITE);
                    }
                });

                button.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        fireEditingStopped();
                    }
                });
            }

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                this.table = table;
                this.currentRow = row;
                label = (value == null) ? "Actions" : value.toString();
                button.setText(label);

                // Keep the same color regardless of selection state
                button.setBackground(new Color(156, 39, 176));
                button.setForeground(Color.WHITE); // Ensure text is always white
                isPushed = true;
                return button;
            }

            @Override
            public Object getCellEditorValue() {
                if (isPushed) {
                    // Show action options dialog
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
                // Create a popup menu with edit and delete options
                JPopupMenu popupMenu = new JPopupMenu();
                popupMenu.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

                JMenuItem editItem = new JMenuItem("✏️ Edit Item");
                editItem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                editItem.setBackground(Color.WHITE);
                editItem.setForeground(new Color(156, 39, 176));
                editItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                editItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        FoodItem item = inventoryItems.get(row);
                        openEditItemDialog(item, row);
                    }
                });

                JMenuItem deleteItem = new JMenuItem("🗑️ Delete Item");
                deleteItem.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                deleteItem.setBackground(Color.WHITE);
                deleteItem.setForeground(new Color(244, 67, 54));
                deleteItem.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                deleteItem.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        int confirm = JOptionPane.showConfirmDialog(
                                FoodConnectDashboard.this,
                                "Are you sure you want to delete this item?",
                                "Confirm Delete",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );

                        if (confirm == JOptionPane.YES_OPTION) {
                            inventoryItems.remove(row);
                            refreshInventoryTable();
                            JOptionPane.showMessageDialog(FoodConnectDashboard.this, "Item deleted successfully!");
                        }
                    }
                });

                // Add hover effects for menu items
                MouseAdapter hoverAdapter = new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        JMenuItem item = (JMenuItem) e.getSource();
                        if (item.getText().contains("Edit")) {
                            item.setBackground(new Color(156, 39, 176, 30));
                        } else {
                            item.setBackground(new Color(244, 67, 54, 30));
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        JMenuItem item = (JMenuItem) e.getSource();
                        item.setBackground(Color.WHITE);
                    }
                };

                editItem.addMouseListener(hoverAdapter);
                deleteItem.addMouseListener(hoverAdapter);

                popupMenu.add(editItem);
                popupMenu.add(deleteItem);

                // Get the button location and show popup
                Rectangle rect = table.getCellRect(row, 7, true);
                Point p = table.getLocationOnScreen();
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

        private void handleDistribute(FoodItem item) {
            // Create a dialog for distribution
            JDialog dialog = new JDialog(this, "Distribute Food Item", true);
            dialog.setSize(400, 250);
            dialog.setLocationRelativeTo(this);

            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Item info
            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(new JLabel("Item:"), gbc);

            gbc.gridx = 1;
            JLabel itemLabel = new JLabel(item.name + " (" + item.quantity + ")");
            panel.add(itemLabel, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(new JLabel("Recipient:"), gbc);

            gbc.gridx = 1;
            JTextField recipientField = new JTextField(20);
            panel.add(recipientField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(new JLabel("Quantity to Distribute:"), gbc);

            gbc.gridx = 1;
            JTextField quantityField = new JTextField(item.quantity, 20);
            panel.add(quantityField, gbc);

            // Buttons
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

            JButton distributeButton = createStyledButton("Distribute", new Color(76, 175, 80), Color.WHITE);
            distributeButton.addActionListener(e -> {
                String recipient = recipientField.getText();
                String quantity = quantityField.getText();

                if (!recipient.isEmpty() && !quantity.isEmpty()) {
                    // Update the item quantity
                    try {
                        double originalQty = Double.parseDouble(item.quantity.replaceAll("[^0-9.]", ""));
                        double distributeQty = Double.parseDouble(quantity.replaceAll("[^0-9.]", ""));

                        if (distributeQty <= originalQty) {
                            double remainingQty = originalQty - distributeQty;
                            item.quantity = String.format("%.2f", remainingQty) + item.quantity.replaceAll("[0-9.]", "");

                            // Update the table
                            int row = inventoryItems.indexOf(item);
                            inventoryTableModel.setValueAt(item.quantity, row, 2);


                            dialog.dispose();
                            JOptionPane.showMessageDialog(this, "Food distributed successfully!");
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Cannot distribute more than available quantity!", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Invalid quantity format!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton cancelButton = createStyledButton("Cancel", new Color(244, 67, 54), Color.WHITE);
            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(distributeButton);
            buttonPanel.add(cancelButton);
            panel.add(buttonPanel, gbc);

            dialog.add(panel);
            dialog.setVisible(true);
        }

        private static class FoodItem {

            String name, quantity, donor, receivedDate, expiryDate, detailedStatus;
            Color statusColor;
            String icon;

            FoodItem(String name, String quantity, String donor, String receivedDate, String expiryDate, String detailedStatus, Color statusColor, String icon) {
                this.name = name;
                this.quantity = quantity;
                this.donor = donor;
                this.receivedDate = receivedDate;
                this.expiryDate = expiryDate;
                this.detailedStatus = detailedStatus;
                this.statusColor = statusColor;
                this.icon = icon;
            }
        }

        private static class ActivityItem {

            String title, description;
            Color color;

            ActivityItem(String title, String description, Color color) {
                this.title = title;
                this.description = description;
                this.color = color;
            }
        }
    }

    // ================= MAIN ===================
    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(createDonationPanel());
        panel.add(createPickupPanel());

        return panel;
    }

    // ================= AVAILABLE DONATIONS ===================
    private JPanel createDonationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Available Donations"));

        String[] cols = {"ID", "Food Name", "Quantity", "Donor", "Expiry", "Action"};
        donationTable = new JTable(new DefaultTableModel(cols, 0));
        donationTable.getColumn("Action").setCellRenderer(new ButtonRenderer());
        donationTable.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), "Request"));

        panel.add(new JScrollPane(donationTable), BorderLayout.CENTER);
        return panel;
    }

    // ================= PICKUP STATUS ===================
    private JPanel createPickupPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("My Pickups"));

        String[] cols = {"Pickup ID", "Food", "Quantity", "Status", "Pickup Date"};
        pickupTable = new JTable(new DefaultTableModel(cols, 0));

        panel.add(new JScrollPane(pickupTable), BorderLayout.CENTER);
        return panel;
    }

    // ================= LOAD DATA ===================
    private void loadDonations() {
        DefaultTableModel model = (DefaultTableModel) donationTable.getModel();
        model.setRowCount(0);

        List<Donation> list = donationService.getAvailableDonations();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        
        
        for(Donation d : list) {
            int donationId = d.getId();
            int donorId = d.getDonorId();
            List<Item> itemList = itemService.getItemByDonationId(donationId);
            for (Item item : itemList) {
                   model.addRow(new Object[]{
                           d.getId(),
                           item.getName(),
                           item.getQuantity(),
                           donorService.getDonorNameById(donorId),
                           item.getExpiryDate().format(formatter),   
                           "Request"
                   });
            }
        }
    }

    private void loadPickups() {
        DefaultTableModel model = (DefaultTableModel) pickupTable.getModel();
        model.setRowCount(0);

        List<Pickup> pickups = receiverService.viewMyPickups(receiver.getId());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        
        for(Pickup p : pickups) {
            Donation d = donationService.getDonationById(p.getDonationId());
            int donorId = d.getDonorId();
            List<Item> itemList = itemService.getItemByDonationId(d.getId());
            for (Item item : itemList) {
                   model.addRow(new Object[]{
                           p.getId(),
                           item.getName(),
                           item.getQuantity(),
                           donorService.getDonorNameById(donorId),
                           "status",
                           p.getPickupTime().format(formatter),
                   });
            }
        }
    }

    // ================= REQUEST FOOD ===================
    private void requestFood(int row) {
        int donationId = (int) donationTable.getValueAt(row, 0);

        boolean success = receiverService.requestDonation(receiver.getId(), donationId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Food request sent!");
            loadDonations();
            loadPickups();
        } else {
            JOptionPane.showMessageDialog(this, "Request failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= LOGOUT ===================
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                mainFrame,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            mainFrame.dispose();
            new FoodConnect(); // go back to login
        }
    }

    // ================= BUTTON RENDERER ===================
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setText("Request");
            setBackground(new Color(46, 125, 50));
            setForeground(Color.WHITE);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int col) {
            return this;
        }
    }

    // ================= BUTTON EDITOR ===================
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int row;

        public ButtonEditor(JCheckBox checkBox, String label) {
            super(checkBox);
            button = new JButton(label);
            button.setBackground(new Color(46, 125, 50));
            button.setForeground(Color.WHITE);

            button.addActionListener(e -> {
                fireEditingStopped();
                requestFood(row);
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int col) {
            this.row = row;
            return button;
        }
    }
}

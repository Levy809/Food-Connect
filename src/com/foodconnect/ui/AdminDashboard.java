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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

import com.foodconnect.model.Donation;
import com.foodconnect.model.Donor;
import com.foodconnect.model.Pickup;
import com.foodconnect.model.Receiver;
import com.foodconnect.service.AdminService;

public class AdminDashboard extends JPanel {

    private JFrame mainFrame;
    private AdminService service;

    // Helper for date formatting
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Tables references
    private DefaultTableModel donorTableModel;
    private DefaultTableModel receiverTableModel;
    private DefaultTableModel donationTableModel;
    private DefaultTableModel pickupTableModel;

    public AdminDashboard(JFrame frame) {
        this.mainFrame = frame;
        this.service = new AdminService();
        initDashboard();
    }

    AdminDashboard(JFrame mainFrame, Admin admin) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }


    private void initDashboard() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Panel
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout(0, 20));
        centerPanel.setBackground(new Color(245, 245, 245));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        // Stats
        JPanel statsPanel = createStatsPanel();
        centerPanel.add(statsPanel, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("Manage Donors", createDonorsPanel());
        tabbedPane.addTab("Manage Receivers", createReceiversPanel());
        tabbedPane.addTab("View Donations", createDonationsPanel());
        tabbedPane.addTab("View Pickups", createPickupsPanel());

        centerPanel.add(tabbedPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Admin Dashboard", JLabel.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(46, 125, 50));

        JButton logoutBtn = new JButton("Logout");
        styleButton(logoutBtn, new Color(200, 50, 50), Color.WHITE);
        logoutBtn.addActionListener(e -> logout());

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBackground(new Color(245, 245, 245));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // Stats with Icons (Unicode for portability)
        statsPanel.add(createStatCard("Total Donors", String.valueOf(service.totalDonors()),
                new Color(52, 152, 219), "👥"));
        statsPanel.add(createStatCard("Total Receivers", String.valueOf(service.totalReceivers()),
                new Color(155, 89, 182), "🙋"));
        statsPanel.add(createStatCard("Total Donations", String.valueOf(service.totalDonations()),
                new Color(46, 204, 113), "🍲"));
        statsPanel.add(createStatCard("Total Pickups", String.valueOf(service.totalPickups()),
                new Color(230, 126, 34), "🚚"));

        return statsPanel;
    }

    private JPanel createStatCard(String title, String value, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Top Panel for Title + Icon
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24)); // Large Icon
        iconLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(iconLabel, BorderLayout.EAST);

        // Value Label
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // --- Tab: Donors ---
    private JPanel createDonorsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"ID", "Username", "Contact", "Edit", "Delete"};
        donorTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex >= 3) {
                    return JButton.class;
                }
                return String.class;
            }
        };

        refreshDonorTable();

        JTable table = new JTable(donorTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(35);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 45));
        header.setBackground(new Color(240, 240, 240));

        // --- Define Actions Explicitly ---
        // 1. Delete Donor Action
        Runnable deleteDonorAction = () -> {
            int selectedRow = table.getSelectedRow();
            // Need to convert row index to model index in case of sorting/filtering
            int modelRow = table.convertRowIndexToModel(selectedRow);
            int id = (int) donorTableModel.getValueAt(modelRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this donor?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (service.deleteDonor(id)) {
                    JOptionPane.showMessageDialog(this, "Deleted successfully.");
                    refreshDonorTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete.");
                }
            }
        };

        // 2. Edit Donor Action
        Runnable editDonorAction = () -> {
            int selectedRow = table.getSelectedRow();
            int modelRow = table.convertRowIndexToModel(selectedRow);
            int id = (int) donorTableModel.getValueAt(modelRow, 0);
            JOptionPane.showMessageDialog(this, "Edit logic for ID " + id + " goes here.\n(Open a JDialog to edit data)");
        };

        // Setup Buttons
        setupButtonColumn(table, 3, editDonorAction);
        setupButtonColumn(table, 4, deleteDonorAction);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshDonorTable() {
        donorTableModel.setRowCount(0);
        List<Donor> donors = service.viewAllDonors();
        for (Donor d : donors) {
            donorTableModel.addRow(new Object[]{
                d.getId(),
                d.getName(),
                d.getPhone(),
                "Edit", // Text for button
                "Delete" // Text for button
            }
            );
        }
    }

    // Helper to configure the button columns
    private void setupButtonColumn(JTable table, int column, Runnable action) {
        table.getColumnModel().getColumn(column).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(column).setCellEditor(new ButtonEditor(table, action));
    }

    private void handleEditAction(int id) {
        // Placeholder logic for Edit
        // You can add a JDialog here to edit the donor details
        JOptionPane.showMessageDialog(this, "Edit functionality for ID " + id + " to be implemented via JDialog.");
    }

    private void handleDeleteAction(int id, TableModel model) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete ID " + id + "?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Determine which table is being used based on the model (simple check)
            if (model == donorTableModel) {
                if (service.deleteDonor(id)) {
                    refreshDonorTable();
                    JOptionPane.showMessageDialog(this, "Deleted successfully.");
                }
            } else if (model == receiverTableModel) {
                if (service.deleteReceiver(id)) {
                    refreshReceiverTable();
                    JOptionPane.showMessageDialog(this, "Deleted successfully.");
                }
            }
        }
    }

    // --- Tab: Receivers ---
    private JPanel createReceiversPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        String[] columns = {"ID", "Username", "Phone", "Edit", "Delete"};
        receiverTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex >= 3) {
                    return JButton.class;
                }
                return String.class;
            }
        };

        refreshReceiverTable();

        JTable table = new JTable(receiverTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(35);

        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 45));
        header.setBackground(new Color(240, 240, 240));

        // --- Actions ---
        Runnable deleteReceiverAction = () -> {
            int selectedRow = table.getSelectedRow();
            int modelRow = table.convertRowIndexToModel(selectedRow);
            int id = (int) receiverTableModel.getValueAt(modelRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this receiver?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (service.deleteReceiver(id)) {
                    JOptionPane.showMessageDialog(this, "Deleted successfully.");
                    refreshReceiverTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete.");
                }
            }
        };

        Runnable editReceiverAction = () -> {
            int selectedRow = table.getSelectedRow();
            int modelRow = table.convertRowIndexToModel(selectedRow);
            int id = (int) receiverTableModel.getValueAt(modelRow, 0);
            JOptionPane.showMessageDialog(this, "Edit logic for ID " + id + " goes here.");
        };

        // Note: Columns are 2 and 3 in this table
        setupButtonColumn(table, 2, editReceiverAction);
        setupButtonColumn(table, 3, deleteReceiverAction);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshReceiverTable() {
        receiverTableModel.setRowCount(0);
        List<Receiver> receivers = service.viewAllReceivers();
        for (Receiver r : receivers) {
            receiverTableModel.addRow(new Object[]{
                r.getId(),
                r.getName(),
                r.getPhone(),
                "Edit",
                "Delete"
            });
        }
    }

    // --- Tab: Donations (Updated for Model) ---
    private JPanel createDonationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Using fields from your Donation class
        String[] columns = {"ID", "Donor ID", "Receiver ID", "Donation Time"};
        donationTableModel = new DefaultTableModel(columns, 0);

        List<Donation> donations = service.viewAllDonations();
        for (Donation d : donations) {
            donationTableModel.addRow(new Object[]{
                d.getId(),
                d.getDonorId(),
                d.getReceiverId() != null ? d.getReceiverId() : "Unassigned", // Handle null Integer
                d.getDonationTime() != null ? d.getDonationTime().format(DATE_FORMATTER) : "N/A"
            });
        }

        JTable table = new JTable(donationTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // --- Tab: Pickups (Updated for Model) ---
    private JPanel createPickupsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Using fields from your Pickup class
        String[] columns = {"Pickup ID", "Donation ID", "Location", "Pickup Time"};
        pickupTableModel = new DefaultTableModel(columns, 0);

        List<Pickup> pickups = service.viewAllPickups();
        for (Pickup p : pickups) {
            pickupTableModel.addRow(new Object[]{
                p.getId(),
                p.getDonationId(), // Linking to Donation as requested
                p.getLocation(),
                p.getPickupTime() != null ? p.getPickupTime().format(DATE_FORMATTER) : "N/A"
            });
        }

        JTable table = new JTable(pickupTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // --- Helper Methods ---
    // Generic method to handle delete operations
    private void deleteSelectedEntry(JTable table, String entityName, java.util.function.Function<Integer, Boolean> deleteLogic, Runnable refreshLogic) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            int id = (int) table.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this " + entityName + "?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (deleteLogic.apply(id)) {
                    JOptionPane.showMessageDialog(this, entityName + " deleted successfully!");
                    refreshLogic.run();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete " + entityName + ".");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a " + entityName + " to delete.");
        }
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void logout() {
        mainFrame.getContentPane().removeAll();
        mainFrame.getContentPane().add(new LoginPage(mainFrame));
        mainFrame.getContentPane().revalidate();
        mainFrame.getContentPane().repaint();
    }

    // --- Inner Classes for UI Components ---
    // 1. Header Renderer for Padding and Font Size
    class HeaderRenderer extends DefaultTableCellRenderer {

        public HeaderRenderer() {
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5)); // Padding: Top, Left, Bottom, Right
            setFont(new Font("Segoe UI", Font.BOLD, 16)); // Larger Font
            setForeground(new Color(60, 60, 60));
            setBackground(new Color(240, 240, 240));
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "");
            return this;
        }
    }

    // 2. Button Renderer (Visuals)
    class ButtonRenderer extends JButton implements TableCellRenderer {

        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());

            // Simple logic to style Edit vs Delete buttons
            if (getText().contains("Edit")) {
                setBackground(new Color(52, 152, 219)); // Blue
                setForeground(Color.WHITE);
            } else if (getText().contains("Delete")) {
                setBackground(new Color(231, 76, 60)); // Red
                setForeground(Color.WHITE);
            } else {
                setBackground(Color.LIGHT_GRAY);
            }
            return this;
        }
    }

    // 3. Button Editor (Click Actions)
    class ButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {

        private JButton button;
        private String label;
        private JTable table;
        private int row;
        private Runnable clickAction; // Logic to run when clicked

        public ButtonEditor(JTable table, Runnable clickAction) {
            this.table = table;
            this.clickAction = clickAction;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(this);
        }

        @Override
        public Object getCellEditorValue() {
            return label;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);

            // Match the style of the renderer
            if (label.contains("Edit")) {
                button.setBackground(new Color(52, 152, 219));
                button.setForeground(Color.WHITE);
            } else if (label.contains("Delete")) {
                button.setBackground(new Color(231, 76, 60));
                button.setForeground(Color.WHITE);
            }

            this.row = row;
            return button;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            fireEditingStopped(); // Stop editing first so the table updates
            if (clickAction != null) {
                clickAction.run(); // Execute the specific action passed during setup
            }
        }
    }
}
package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class Transactions extends JFrame {
    // Constants for the color scheme
    private static final Color BACKGROUND_COLOR = new Color(20, 20, 20);
    private static final Color TEXT_COLOR = new Color(255, 255, 255);
    private static final Color ACCENT_COLOR = new Color(212, 175, 55); // Gold
    private static final Color SECONDARY_BG = new Color(30, 30, 30);
    private static final Color HIGHLIGHT_COLOR = new Color(50, 50, 50);
    
    // Custom Font
    private static final Font MAIN_FONT = new Font("Montserrat", Font.PLAIN, 14);
    private static final Font HEADER_FONT = new Font("Montserrat", Font.BOLD, 18);
    private static final Font TITLE_FONT = new Font("Montserrat", Font.BOLD, 24);
    
    JTable table;
    DefaultTableModel model;
    JPanel mainPanel, headerPanel, footerPanel;
    JButton saveButton, backButton, refreshButton;
    JLabel titleLabel;

    static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    static final String DB_USER = "root";
    static final String DB_PASS = ""; // Replace with your DB password

    String[] statuses = { "Paid", "Pending", "Cancelled", "Refunded", "Expired" };

    public Transactions() {
        setTitle("Uptown Tempur Cinema - Transaction History");
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Apply dark theme to JFrame
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Table.background", SECONDARY_BG);
            UIManager.put("Table.foreground", TEXT_COLOR);
            UIManager.put("Table.selectionBackground", ACCENT_COLOR);
            UIManager.put("Table.selectionForeground", Color.BLACK);
            UIManager.put("Table.gridColor", HIGHLIGHT_COLOR);
            UIManager.put("TableHeader.background", BACKGROUND_COLOR);
            UIManager.put("TableHeader.foreground", ACCENT_COLOR);
            UIManager.put("ComboBox.background", SECONDARY_BG);
            UIManager.put("ComboBox.foreground", TEXT_COLOR);
            UIManager.put("ComboBox.selectionBackground", ACCENT_COLOR);
            UIManager.put("ComboBox.selectionForeground", Color.BLACK);
            UIManager.put("Button.background", SECONDARY_BG);
            UIManager.put("Button.foreground", TEXT_COLOR);
            UIManager.put("Panel.background", BACKGROUND_COLOR);
            UIManager.put("ScrollPane.background", BACKGROUND_COLOR);
            UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create main components
        setupHeaderPanel();
        setupTablePanel();
        setupFooterPanel();
        
        loadTransactions();
        setVisible(true);
    }
    
    private void setupHeaderPanel() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        titleLabel = new JLabel("TRANSACTION HISTORY");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(ACCENT_COLOR);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        refreshButton = createStyledButton("Refresh");
        //refreshButton.setIcon(new ImageIcon(getClass().getResource("/icons/refresh.png"))); // Add your own icon
        refreshButton.addActionListener(e -> refreshData());
        
        backButton = createStyledButton("Back");
        //backButton.setIcon(new ImageIcon(getClass().getResource("/icons/back.png"))); // Add your own icon
        backButton.addActionListener(e -> goBack());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
    }
    
    private void setupTablePanel() {
        String[] columns = {
            "Payment ID", "Booking ID", "Amount", "Method",
            "Status", "Date", "Transaction ID", "Reference Number"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Allow only the 'Status' column to be editable
                return column == 4;
            }
        };

        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(MAIN_FONT);
        table.setShowGrid(true);
        table.setGridColor(HIGHLIGHT_COLOR);
        table.setFillsViewportHeight(true);
        table.setBackground(SECONDARY_BG);
        table.setForeground(TEXT_COLOR);
        table.setSelectionBackground(new Color(ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(), ACCENT_COLOR.getBlue(), 100));
        table.setSelectionForeground(TEXT_COLOR);
        table.setBorder(BorderFactory.createEmptyBorder());
        
        // Style the table header
        JTableHeader header = table.getTableHeader();
        header.setBackground(BACKGROUND_COLOR);
        header.setForeground(ACCENT_COLOR);
        header.setFont(HEADER_FONT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR));
        
        // Create custom combo box for status
        JComboBox<String> statusBox = new JComboBox<>(statuses);
        statusBox.setBackground(SECONDARY_BG);
        statusBox.setForeground(TEXT_COLOR);
        statusBox.setFont(MAIN_FONT);
        ((JLabel)statusBox.getRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        
        // Set custom renderer for status box
        statusBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) {
                    c.setBackground(ACCENT_COLOR);
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(SECONDARY_BG);
                    c.setForeground(TEXT_COLOR);
                }
                return c;
            }
        });
        
        // Apply editor to status column
        table.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(statusBox));
        
        // Custom cell renderer for status column
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (value != null) {
                    switch (value.toString()) {
                        case "Paid":
                            c.setForeground(new Color(75, 181, 67)); // Green
                            break;
                        case "Pending":
                            c.setForeground(new Color(255, 204, 0)); // Yellow
                            break;
                        case "Cancelled":
                            c.setForeground(new Color(204, 51, 51)); // Red
                            break;
                        case "Refunded":
                            c.setForeground(new Color(51, 153, 255)); // Blue
                            break;
                        case "Expired":
                            c.setForeground(new Color(153, 153, 153)); // Gray
                            break;
                        default:
                            c.setForeground(TEXT_COLOR);
                    }
                }
                
                if (isSelected) {
                    c.setBackground(new Color(ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(), ACCENT_COLOR.getBlue(), 100));
                } else {
                    c.setBackground(row % 2 == 0 ? SECONDARY_BG : HIGHLIGHT_COLOR);
                }
                
                ((JLabel)c).setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });
        
        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        
        // Adjust column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(80); // Payment ID
        table.getColumnModel().getColumn(1).setPreferredWidth(80); // Booking ID
        table.getColumnModel().getColumn(2).setPreferredWidth(100); // Amount
        table.getColumnModel().getColumn(3).setPreferredWidth(120); // Method
        table.getColumnModel().getColumn(4).setPreferredWidth(100); // Status
        table.getColumnModel().getColumn(5).setPreferredWidth(150); // Date
        table.getColumnModel().getColumn(6).setPreferredWidth(150); // Transaction ID
        table.getColumnModel().getColumn(7).setPreferredWidth(150); // Reference Number

        // Create a custom scroll pane with styled scrollbars
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        
        // Apply a border to the scroll pane
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 20, 0, 20),
            BorderFactory.createLineBorder(ACCENT_COLOR, 1)
        ));
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void setupFooterPanel() {
        footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(BACKGROUND_COLOR);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        saveButton = createStyledButton("Save Changes");
        //saveButton.setIcon(new ImageIcon(getClass().getResource("/icons/save.png"))); // Add your own icon
        saveButton.addActionListener(e -> saveChanges());
        
        footerPanel.add(saveButton);
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(MAIN_FONT);
        button.setForeground(Color.BLACK);
        button.setBackground(ACCENT_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(232, 195, 75)); // Lighter gold
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT_COLOR);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(new Color(182, 145, 25)); // Darker gold
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(new Color(232, 195, 75)); // Lighter gold
            }
        });
        
        return button;
    }

    private void loadTransactions() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
            String query = "SELECT * FROM payment_status";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            // Clear existing data
            model.setRowCount(0);
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                model.addRow(new Object[]{
                    rs.getInt("payment_id"),
                    rs.getInt("booking_id"),
                    rs.getBigDecimal("payment_amount"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status"),
                    rs.getTimestamp("payment_date"),
                    rs.getString("transaction_id"),
                    rs.getString("payment_reference_number")
                });
            }

            if (!hasData) {
                String[] emptyMessage = {"No Available Transactions", "", "", "", "", "", "", ""};
                model.addRow(emptyMessage);
                table.setEnabled(false); // disable interaction if no data
            } else {
                table.setEnabled(true);
            }

            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException e) {
            showErrorDialog("Error loading transactions", e.getMessage());
        }
    }

    private void saveChanges() {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
            String updateQuery = "UPDATE payment_status SET payment_status = ? WHERE payment_id = ?";
            PreparedStatement stmt = conn.prepareStatement(updateQuery);

            for (int i = 0; i < model.getRowCount(); i++) {
                Object paymentId = model.getValueAt(i, 0);
                Object status = model.getValueAt(i, 4);

                if (paymentId instanceof Integer || isNumeric(paymentId.toString())) {
                    stmt.setString(1, status.toString());
                    stmt.setInt(2, Integer.parseInt(paymentId.toString()));
                    stmt.executeUpdate();
                }
            }

            stmt.close();
            conn.close();
            showSuccessDialog("Success", "Changes saved successfully!");
        } catch (SQLException e) {
            showErrorDialog("Error saving changes", e.getMessage());
        }
    }
    
    private void refreshData() {
        loadTransactions();
    }
    
    private void goBack() {
        // Navigate back to previous screen - implement as needed
        // You might want to call another form or return to the main menu
        this.dispose();
        // Add code to navigate to previous screen
    }

    private boolean isNumeric(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private void showSuccessDialog(String title, String message) {
        JDialog dialog = createCustomDialog(title, message, true);
        dialog.setVisible(true);
        
        // Auto-close after 2 seconds
        Timer timer = new Timer(2000, e -> dialog.dispose());
        timer.setRepeats(false);
        timer.start();
    }
    
    private void showErrorDialog(String title, String message) {
        JDialog dialog = createCustomDialog(title, message, false);
        dialog.setVisible(true);
    }
    
    private JDialog createCustomDialog(String title, String message, boolean isSuccess) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);
        dialog.setUndecorated(true); // Remove window decorations
        
        // Create a border with gold accent
        dialog.getRootPane().setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Add icon based on success/error
        JLabel iconLabel = new JLabel();
        iconLabel.setHorizontalAlignment(JLabel.CENTER);
        iconLabel.setIcon(new ImageIcon(getClass().getResource(
            isSuccess ? "/icons/success.png" : "/icons/error.png"
        )));
        
        // Create message
        JLabel messageLabel = new JLabel(message);
        messageLabel.setForeground(isSuccess ? new Color(75, 181, 67) : new Color(204, 51, 51));
        messageLabel.setFont(HEADER_FONT);
        messageLabel.setHorizontalAlignment(JLabel.CENTER);
        
        // Create OK button
        JButton okButton = createStyledButton("OK");
        okButton.setPreferredSize(new Dimension(100, 40));
        okButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.add(okButton);
        
        // Add components to dialog
        dialog.add(iconLabel, BorderLayout.NORTH);
        dialog.add(messageLabel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        return dialog;
    }

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new Transactions());
    }
}
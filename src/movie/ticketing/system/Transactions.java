package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.*;
import java.text.SimpleDateFormat;

public class Transactions extends JFrame {
    // Color scheme
    private static final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private static final Color ACCENT_COLOR = new Color(212, 175, 55); // Gold
    private static final Color TEXT_COLOR = new Color(255, 255, 255);
    private static final Color SECONDARY_COLOR = new Color(40, 40, 40);
    private static final Color HOVER_COLOR = new Color(60, 60, 60);
    
    // Font definitions
    private static final Font TITLE_FONT = new Font("Montserrat", Font.BOLD, 20);
    private static final Font HEADER_FONT = new Font("Montserrat", Font.BOLD, 14);
    private static final Font REGULAR_FONT = new Font("Montserrat", Font.PLAIN, 12);
    
    // JTable and TableModel
    private JTable table;
    private DefaultTableModel model;
    
    // UI Components
    private JLabel titleLabel;
    private JPanel headerPanel;
    private JPanel tablePanel;
    private JPanel footerPanel;
    private JButton refreshButton;
    private JButton saveButton;
    private JButton backButton;
    
    // Status options for combobox
    private String[] statuses = { "Paid", "Pending", "Cancelled", "Refunded", "Expired" };
    
    // Database credentials
    static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    static final String DB_USER = "root";
    static final String DB_PASS = ""; // Replace with your password

    public Transactions() {
        // Setup frame
        setTitle("Uptown Tempur Cinema");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Apply dark look and feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            UIManager.put("nimbusBase", BACKGROUND_COLOR);
            UIManager.put("control", BACKGROUND_COLOR);
            UIManager.put("text", TEXT_COLOR);
            UIManager.put("Table.background", BACKGROUND_COLOR);
            UIManager.put("Table.foreground", TEXT_COLOR);
            UIManager.put("TableHeader.background", SECONDARY_COLOR);
            UIManager.put("TableHeader.foreground", ACCENT_COLOR);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initializeComponents();
        loadTransactionData();
        
        // Add window listener for custom close behavior
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    Transactions.this,
                    "Do you want to return to the main menu?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );
                
                if (option == JOptionPane.YES_OPTION) {
                    dispose();
                    // Here you would typically launch your main menu
                    // MainMenu mainMenu = new MainMenu();
                    // mainMenu.setVisible(true);
                }
            }
        });
        
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Header Panel with Title
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        titleLabel = new JLabel("TRANSACTION HISTORY");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(BACKGROUND_COLOR);
        
        JTextField searchField = new JTextField(15);
        searchField.setFont(REGULAR_FONT);
        searchField.setBackground(SECONDARY_COLOR);
        searchField.setForeground(TEXT_COLOR);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        JButton searchButton = createStyledButton("Search");
        
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        
        // Table Panel
        tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(BACKGROUND_COLOR);
        tablePanel.setBorder(new EmptyBorder(0, 30, 20, 30));
        
        // Column names matching the payment_status table
        String[] columns = {
            "Payment ID", "Booking ID", "Amount", "Method", 
            "Status", "Date", "Transaction ID", "Reference"
        };
        
        // Initialize the table model
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only allow Status column (index 4) to be editable
                return column == 4;
            }
        };
        
        table = new JTable(model);
        table.setFont(REGULAR_FONT);
        table.setBackground(BACKGROUND_COLOR);
        table.setForeground(TEXT_COLOR);
        table.setSelectionBackground(ACCENT_COLOR);
        table.setSelectionForeground(Color.BLACK);
        table.setRowHeight(35);
        table.setIntercellSpacing(new Dimension(10, 5));
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        
        // Style the table header
        JTableHeader header = table.getTableHeader();
        header.setFont(HEADER_FONT);
        header.setBackground(SECONDARY_COLOR);
        header.setForeground(ACCENT_COLOR);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR));
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        
        // Create ComboBox for status column
        JComboBox<String> statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setFont(REGULAR_FONT);
        statusComboBox.setBackground(SECONDARY_COLOR);
        statusComboBox.setForeground(TEXT_COLOR);
        
        // Set the combo box as the editor for the status column
        table.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(statusComboBox));
        
        // Custom renderer for styling cells
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BACKGROUND_COLOR : SECONDARY_COLOR);
                    c.setForeground(TEXT_COLOR);
                }
                
                // Style the Status column differently
                if (column == 4 && value != null) {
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
                
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        
        // Apply renderer to all columns
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        
        // Create a custom scroll pane
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(BACKGROUND_COLOR);
        scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
        scrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Footer Panel with buttons
        footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(BACKGROUND_COLOR);
        footerPanel.setBorder(new EmptyBorder(0, 30, 20, 30));
        
        saveButton = createStyledButton("Save Changes");
        saveButton.addActionListener(e -> saveChanges());
        
        refreshButton = createStyledButton("Refresh");
        refreshButton.addActionListener(e -> loadTransactionData());
        
        backButton = createStyledButton("Back");
        backButton.addActionListener(e -> {
            dispose();
            // Here you would typically launch your main menu
            // MainMenu mainMenu = new MainMenu();
            // mainMenu.setVisible(true);
        });
        
        footerPanel.add(saveButton);
        footerPanel.add(refreshButton);
        footerPanel.add(backButton);
        
        // Add all panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(HEADER_FONT);
        button.setBackground(SECONDARY_COLOR);
        button.setForeground(ACCENT_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(HOVER_COLOR);
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SECONDARY_COLOR);
            }
        });
        
        return button;
    }
    
    private void loadTransactionData() {
        // Clear existing data
        model.setRowCount(0);
        
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            String query = "SELECT * FROM payment_status ORDER BY payment_date DESC";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm");
            boolean hasData = false;
            
            while (rs.next()) {
                hasData = true;
                
                // Format date nicely
                String formattedDate = "";
                if (rs.getTimestamp("payment_date") != null) {
                    formattedDate = dateFormat.format(rs.getTimestamp("payment_date"));
                }
                
                // Format amount with currency symbol
                String amount = "RM " + rs.getBigDecimal("payment_amount");
                
                Object[] row = {
                    rs.getInt("payment_id"),
                    rs.getInt("booking_id"),
                    amount,
                    rs.getString("payment_method"),
                    rs.getString("payment_status"),
                    formattedDate,
                    rs.getString("transaction_id"),
                    rs.getString("payment_reference_number")
                };
                model.addRow(row);
            }
            
            if (!hasData) {
                model.addRow(new Object[] {
                    "No Available Transactions", "", "", "", "", "", "", ""
                });
                // Disable table if no data
                table.setEnabled(false);
            } else {
                table.setEnabled(true);
            }
            
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (SQLException e) {
            showErrorDialog("Database Error", "Error loading transaction data", e.getMessage());
        }
    }
    
    private void saveChanges() {
        System.out.println("Transactions.saveChanges: Attempting to save changes.");
        // Stop cell editing to ensure the latest value from ComboBox is committed to the model
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "")) {
            conn.setAutoCommit(false); // Start transaction for atomicity

            String updatePaymentQuery = "UPDATE payment_status SET payment_status = ? WHERE payment_id = ?";
            // Query to get the booking_id associated with the payment_id IF it's not directly in the row
            // String getBookingIdQuery = "SELECT booking_id FROM payment_status WHERE payment_id = ?"; (If needed)
            String updateBookingQuery = "UPDATE bookings SET booking_status = ? WHERE booking_id = ?";

            boolean changesMade = false;

            try (PreparedStatement paymentStmt = conn.prepareStatement(updatePaymentQuery);
                 PreparedStatement bookingStmt = conn.prepareStatement(updateBookingQuery)) {

                for (int i = 0; i < model.getRowCount(); i++) {
                    Object paymentIdObj = model.getValueAt(i, 0); // payment_id is at index 0
                    Object bookingIdObj = model.getValueAt(i, 1); // booking_id is at index 1
                    Object newPaymentStatusObj = model.getValueAt(i, 4); // payment_status is at index 4

                    // Basic validation for table data
                    if (!(paymentIdObj instanceof Integer) || !(bookingIdObj instanceof Integer) || newPaymentStatusObj == null) {
                        System.out.println("Transactions.saveChanges: Skipping row " + i + " due to invalid data type or null status.");
                        continue;
                    }

                    int paymentId = (Integer) paymentIdObj;
                    int bookingId = (Integer) bookingIdObj; // Directly from the table model now
                    String newPaymentStatus = newPaymentStatusObj.toString();

                    System.out.println("Transactions.saveChanges: Processing PaymentID: " + paymentId + ", BookingID: " + bookingId + ", New PaymentStatus: " + newPaymentStatus);

                    // 1. Update payment_status table
                    paymentStmt.setString(1, newPaymentStatus);
                    paymentStmt.setInt(2, paymentId);
                    paymentStmt.addBatch();
                    changesMade = true; // Assume a change is batched

                    // 2. Determine corresponding booking_status and update bookings table
                    String newBookingStatus;
                    if ("Paid".equalsIgnoreCase(newPaymentStatus)) {
                        newBookingStatus = "Confirmed"; // Or "Paid" if your bookings.booking_status enum has it
                    } else if ("Cancelled".equalsIgnoreCase(newPaymentStatus) ||
                               "Failed".equalsIgnoreCase(newPaymentStatus) ||
                               "Expired".equalsIgnoreCase(newPaymentStatus) ||
                               "Refunded".equalsIgnoreCase(newPaymentStatus)) {
                        newBookingStatus = "Cancelled";
                    } else { // e.g., "Pending"
                        newBookingStatus = "Pending";
                    }

                    if (bookingId > 0) { // Ensure we have a valid booking_id to update
                        System.out.println("Transactions.saveChanges: Updating booking_id " + bookingId + " to status '" + newBookingStatus + "'");
                        bookingStmt.setString(1, newBookingStatus);
                        bookingStmt.setInt(2, bookingId);
                        bookingStmt.addBatch();
                    } else {
                         System.out.println("Transactions.saveChanges: Invalid booking_id ("+bookingId+") for payment_id " + paymentId +". Skipping booking status update.");
                    }
                }

                System.out.println("Transactions.saveChanges: Executing batches...");
                int[] paymentResults = paymentStmt.executeBatch();
                int[] bookingResults = bookingStmt.executeBatch();
                conn.commit();
                System.out.println("Transactions.saveChanges: Batches executed and committed.");

                showSuccessDialog("Success", "Changes saved successfully!");

            } catch (SQLException ex) {
                conn.rollback(); // Rollback on any SQL error during batching or commit
                System.err.println("Transactions.saveChanges: SQL Error during batch update or commit.");
                ex.printStackTrace();
                showErrorDialog("Error Saving Changes", "Database error during update.", ex.getMessage());
                changesMade = false; // Indicate failure
            } finally {
                conn.setAutoCommit(true); // Reset auto-commit state
            }

            if (changesMade) {
                 loadTransactionData(); // Refresh table to show results
            } else {
                showInfoDialog("Information", "No changes were applied or an error occurred.");
            }

        } catch (SQLException e) {
            System.err.println("Transactions.saveChanges: Database connection error.");
            e.printStackTrace();
            showErrorDialog("Database Connection Error", "Could not connect to database.", e.getMessage());
        }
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
        JDialog dialog = createCustomDialog(title, message, 1);
        dialog.setVisible(true);
        
        // Auto-close after 2 seconds
        Timer timer = new Timer(2000, e -> dialog.dispose());
        timer.setRepeats(false);
        timer.start();
    }
    
    private void showErrorDialog(String title, String header, String message) {
        JDialog errorDialog = new JDialog(this, title, true);
        errorDialog.setSize(400, 200);
        errorDialog.setLocationRelativeTo(this);
        errorDialog.setLayout(new BorderLayout());
        errorDialog.getContentPane().setBackground(BACKGROUND_COLOR);
        
        JLabel errorLabel = new JLabel(header);
        errorLabel.setFont(HEADER_FONT);
        errorLabel.setForeground(new Color(244, 67, 54)); // Red
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        errorLabel.setBorder(new EmptyBorder(20, 20, 10, 20));
        
        JTextArea errorDetails = new JTextArea(message);
        errorDetails.setFont(REGULAR_FONT);
        errorDetails.setForeground(TEXT_COLOR);
        errorDetails.setBackground(SECONDARY_COLOR);
        errorDetails.setEditable(false);
        errorDetails.setLineWrap(true);
        errorDetails.setWrapStyleWord(true);
        errorDetails.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JButton okButton = createStyledButton("OK");
        okButton.addActionListener(event -> errorDialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 20, 0));
        buttonPanel.add(okButton);
        
        errorDialog.add(errorLabel, BorderLayout.NORTH);
        errorDialog.add(new JScrollPane(errorDetails), BorderLayout.CENTER);
        errorDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        errorDialog.setVisible(true);
    }
    
    private void showInfoDialog(String title, String message) {
        JDialog dialog = createCustomDialog(title, message, 0);
        dialog.setVisible(true);
    }
    
    private JDialog createCustomDialog(String title, String message, int dialogType) {
        // dialogType: 0 = info, 1 = success, 2 = error
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);
        
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(HEADER_FONT);
        
        switch (dialogType) {
            case 0: // Info
                messageLabel.setForeground(TEXT_COLOR);
                break;
            case 1: // Success
                messageLabel.setForeground(new Color(75, 181, 67)); // Green
                break;
            case 2: // Error
                messageLabel.setForeground(new Color(204, 51, 51)); // Red
                break;
        }
        
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JButton okButton = createStyledButton("OK");
        okButton.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        buttonPanel.add(okButton);
        
        dialog.add(messageLabel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 2));
        
        return dialog;
    }

    public static void main(String[] args) {
        // Use system look and feel before creating the frame
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new Transactions());
    }
}
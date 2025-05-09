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

public class PaymentStatus extends JFrame {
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
    private JButton backButton;
    
    // Database credentials
    static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    static final String DB_USER = "root";
    static final String DB_PASS = ""; // Replace with your password

    public PaymentStatus() {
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
        loadPaymentData();
        
        // Add window listener for custom close behavior
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    PaymentStatus.this,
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
        
        titleLabel = new JLabel("PAYMENT STATUS");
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
                return false; // Make table non-editable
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
                    if ("Completed".equals(value.toString())) {
                        c.setForeground(new Color(0, 200, 83)); // Green for completed
                    } else if ("Pending".equals(value.toString())) {
                        c.setForeground(new Color(255, 152, 0)); // Orange for pending
                    } else if ("Failed".equals(value.toString())) {
                        c.setForeground(new Color(244, 67, 54)); // Red for failed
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
        
        refreshButton = createStyledButton("Refresh");
        refreshButton.addActionListener(e -> loadPaymentData());
        
        backButton = createStyledButton("Back");
        backButton.addActionListener(e -> {
            dispose();
            // Here you would typically launch your main menu
            // MainMenu mainMenu = new MainMenu();
            // mainMenu.setVisible(true);
        });
        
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
    
    private void loadPaymentData() {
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
            }
            
            rs.close();
            stmt.close();
            conn.close();
            
        } catch (SQLException e) {
            // Create a custom error dialog
            JDialog errorDialog = new JDialog(this, "Database Error", true);
            errorDialog.setSize(400, 200);
            errorDialog.setLocationRelativeTo(this);
            errorDialog.setLayout(new BorderLayout());
            errorDialog.getContentPane().setBackground(BACKGROUND_COLOR);
            
            JLabel errorLabel = new JLabel("Error loading payment data");
            errorLabel.setFont(HEADER_FONT);
            errorLabel.setForeground(new Color(244, 67, 54)); // Red
            errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
            errorLabel.setBorder(new EmptyBorder(20, 20, 10, 20));
            
            JTextArea errorDetails = new JTextArea(e.getMessage());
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
        
        SwingUtilities.invokeLater(() -> new PaymentStatus());
    }
}
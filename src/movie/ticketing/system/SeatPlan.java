package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class SeatPlan extends JFrame {
    private int roomId;
    private String seatRow;
    private int seatNumber;
    private String seatStatus;
    // Colors - updated as requested
    private final Color availableColor = new Color(200, 200, 200); // Gray
    private final Color selectedColor = new Color(0, 120, 215); // Blue
    private final Color bookedColor = Color.BLACK; // Black for booked seats
    
    // Luxurious color scheme
    private final Color backgroundColor = new Color(25, 25, 30);
    private final Color accentColor = new Color(212, 175, 55); // Gold
    private final Color panelColor = new Color(35, 35, 40);
    private final Color textColor = new Color(240, 240, 245);
    
    private int selectedSeatCount = 0;
    private final JLabel selectedSeatsLabel = new JLabel("Selected: 0 seat(s)");
    private final JLabel totalPriceLabel = new JLabel("Total: 0 PHP");
    private final int seatPrice = 400; // 400 PHP per seat
    private final Map<String, JButton> seatMap = new HashMap<>(); // Track all seats
    private final String fontFamily = "Montserrat";

    public SeatPlan() {
        setTitle("Cinema Experience");
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(backgroundColor);
        
        // Set custom look and feel for components
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Main content panel with padding
        JPanel contentPanel = new JPanel(new BorderLayout(0, 30));
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(new EmptyBorder(20, 40, 30, 40));
        
        // Header Panel with gradient
        JPanel headerPanel = createHeaderPanel();
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Center Panel containing screen and seats
        JPanel centerPanel = new JPanel(new BorderLayout(0, 40));
        centerPanel.setBackground(backgroundColor);
        
        // Screen component with gentle glow effect
        JPanel screenPanel = createScreenPanel();
        centerPanel.add(screenPanel, BorderLayout.NORTH);
        
        // Seats area with 3 blocks
        JPanel seatsContainer = new JPanel(new BorderLayout());
        seatsContainer.setBackground(backgroundColor);
        
        JPanel seatsPanel = createSeatsPanel();
        seatsContainer.add(seatsPanel, BorderLayout.CENTER);
        
        centerPanel.add(seatsContainer, BorderLayout.CENTER);
        contentPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Right sidebar with info and actions
        JPanel sidebarPanel = createSidebarPanel();
        contentPanel.add(sidebarPanel, BorderLayout.EAST);
        
        add(contentPanel);
        
        // Add subtle shadow to the frame if supported
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
        
        // Status bar
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
        
        setVisible(true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background for luxurious feel
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(45, 45, 50),
                    getWidth(), 0, new Color(35, 35, 40)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Add subtle gold accent line at bottom
                g2d.setColor(new Color(212, 175, 55, 180));
                g2d.fillRect(40, getHeight() - 2, getWidth() - 80, 1);
            }
        };
        panel.setLayout(new BorderLayout());
        panel.setPreferredSize(new Dimension(0, 80));
        
        JLabel title = new JLabel("SELECT YOUR SEATS");
        title.setFont(new Font(fontFamily, Font.BOLD, 26));
        title.setForeground(accentColor);
        title.setBorder(new EmptyBorder(0, 40, 0, 0));
        panel.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Premium Experience");
        subtitle.setFont(new Font(fontFamily, Font.PLAIN, 16));
        subtitle.setForeground(new Color(180, 180, 180));
        subtitle.setBorder(new EmptyBorder(0, 0, 0, 40));
        panel.add(subtitle, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createScreenPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Screen with subtle gradient
                GradientPaint screenGradient = new GradientPaint(
                    0, 0, new Color(120, 120, 130),
                    0, getHeight(), new Color(170, 170, 180)
                );
                g2d.setPaint(screenGradient);
                
                // Create trapezoid shape for perspective
                int arcHeight = 15;
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() - arcHeight, 16, 16);
                
                // Add gentle glow effect
                float[] dist = {0.0f, 0.2f, 0.5f, 1.0f};
                Color[] colors = {
                    new Color(255, 255, 255, 30),
                    new Color(255, 255, 255, 15),
                    new Color(255, 255, 255, 5),
                    new Color(255, 255, 255, 0)
                };
                
                RadialGradientPaint glow = new RadialGradientPaint(
                    new Point(getWidth()/2, getHeight()/2),
                    getWidth()/2,
                    dist,
                    colors
                );
                
                g2d.setPaint(glow);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() - arcHeight, 16, 16);
                
                // Screen label
                g2d.setColor(new Color(50, 50, 55));
                g2d.setFont(new Font(fontFamily, Font.BOLD, 24));
                String screenText = "SCREEN";
                int textWidth = g2d.getFontMetrics().stringWidth(screenText);
                g2d.drawString(screenText, (getWidth()-textWidth)/2, getHeight()/2 + 8);
            }
        };
        panel.setPreferredSize(new Dimension(0, 50));
        
        return panel;
    }
    
    private JPanel createSeatsPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(backgroundColor);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Create blocks with sequential seat numbering with spacing between them
        JPanel block1 = createBlock("L", 14, 2, true);  // Left block
        JPanel block2 = createBlock("C", 14, 13, false); // Center block
        JPanel block3 = createBlock("R", 14, 2, true);  // Right block
        
        // Add left block
        gbc.gridx = 0;
        mainPanel.add(block1, gbc);
        
        // Add center block
        gbc.gridx = 1;
        mainPanel.add(block2, gbc);
        
        // Add right block
        gbc.gridx = 2;
        mainPanel.add(block3, gbc);
        
        return mainPanel;
    }
    
    private JPanel createBlock(String blockPrefix, int rows, int baseColumns, boolean hasExtendedRows) {
        JPanel block = new JPanel();
        block.setBackground(backgroundColor);
        block.setLayout(new GridLayout(rows, 1, 0, 8));
        
        // Add row identifier panel to the left
        JPanel blockPanel = new JPanel(new BorderLayout(10, 0));
        blockPanel.setBackground(backgroundColor);
        
        JPanel rowIdentifiers = new JPanel(new GridLayout(rows, 1, 0, 8));
        rowIdentifiers.setBackground(backgroundColor);
        
        for (int row = 0; row < rows; row++) {
            // Use letters for row labels
            char rowLetter = (char)('A' + row);
            JLabel rowLabel = new JLabel(String.valueOf(rowLetter));
            rowLabel.setFont(new Font(fontFamily, Font.BOLD, 12));
            rowLabel.setForeground(new Color(150, 150, 150));
            rowLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            rowIdentifiers.add(rowLabel);
        }
        
        blockPanel.add(rowIdentifiers, BorderLayout.WEST);
        blockPanel.add(block, BorderLayout.CENTER);

        for (int row = 0; row < rows; row++) {
            JPanel rowPanel = new JPanel();
            rowPanel.setBackground(backgroundColor);
            
            int columns = baseColumns;
            // Adding extra seats for M and N rows in blocks 1 and 3
            if (blockPrefix.equals("L") || blockPrefix.equals("R")) {
                // Check if it's row M or N (12th or 13th row, 0-indexed)
                if (row == 12 || row == 13) {
                    columns += 1; // Add one more seat
                }
            }
            // Original extended rows condition
            if (hasExtendedRows && (row >= rows-2)) {
                columns += 2;
            }
            
            rowPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 0));

            // Use letters for rows (A, B, C, etc.)
            char rowLetter = (char)('A' + row);
            
            int startColIndex = 0;
            // Set column start index based on block
            if (blockPrefix.equals("C")) {
                startColIndex = 5; // Center block starts from column 5
            } else if (blockPrefix.equals("R")) {
                startColIndex = 18; // Right block starts from column 18
            }

            for (int col = 0; col < columns; col++) {
                // Column is a number, Row is a letter
                int colNumber = startColIndex + col + 1;
                
                // Generate unique seat name: [Row Letter][Column Number]
                String seatName = String.format("%c%d", rowLetter, colNumber);
                JButton seat = createSeat(seatName);
                rowPanel.add(seat);
                seatMap.put(seatName, seat); // Store seat reference
                
                // All seats are available by default
                // (No pre-reserved seats as specified in the requirements)
            }
            block.add(rowPanel);
        }
        
        return blockPanel;
    }

    private JButton createSeat(String seatName) {
        JButton seat = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw seat with rounded corners
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                // Add subtle highlight for depth
                if (getBackground().equals(availableColor) || getBackground().equals(selectedColor)) {
                    GradientPaint highlight = new GradientPaint(
                        0, 0, 
                        new Color(255, 255, 255, 40),
                        0, getHeight()/2, 
                        new Color(255, 255, 255, 0)
                    );
                    g2.setPaint(highlight);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight()/2, 8, 8));
                }
                
                // Draw seat label (showing full seat ID for better identification)
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String text = seatName; // Show complete seat ID (e.g., A01, F12, S05)
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(text, x, y);
                
                g2.dispose();
            }
        };
        
        // Modern seat size
        seat.setPreferredSize(new Dimension(40, 40));
        seat.setOpaque(false);
        seat.setContentAreaFilled(false);
        seat.setBorderPainted(false);
        seat.setFont(new Font(fontFamily, Font.BOLD, 10));
        seat.setBackground(availableColor);
        seat.setForeground(Color.BLACK);
        seat.setToolTipText(seatName);

        seat.addActionListener(e -> {
            Color current = seat.getBackground();
            if (current.equals(availableColor)) {
                seat.setBackground(selectedColor);
                seat.setForeground(Color.WHITE);
                selectedSeatCount++;
            } else if (current.equals(selectedColor)) {
                seat.setBackground(availableColor);
                seat.setForeground(Color.BLACK);
                selectedSeatCount--;
            }
            updateSelectionInfo();
        });

        return seat;
    }
    
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(panelColor);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 30, 0, 0),
            BorderFactory.createCompoundBorder(
                new RoundedBorder(12, panelColor),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
            )
        ));
        sidebar.setPreferredSize(new Dimension(240, 0));
        
        // Summary Panel
        JLabel summaryTitle = new JLabel("YOUR SELECTION");
        summaryTitle.setFont(new Font(fontFamily, Font.BOLD, 16));
        summaryTitle.setForeground(accentColor);
        summaryTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(summaryTitle);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Legend
        JLabel legendTitle = new JLabel("Seat Status");
        legendTitle.setFont(new Font(fontFamily, Font.BOLD, 14));
        legendTitle.setForeground(textColor);
        legendTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(legendTitle);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Enhanced legend with actual colors and their names
        addEnhancedLegendItem(sidebar, availableColor, "Available", "Gray");
        addEnhancedLegendItem(sidebar, selectedColor, "Selected", "Blue");
        addEnhancedLegendItem(sidebar, bookedColor, "Booked", "Black");
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Price Info Panel
        JPanel pricePanel = new JPanel();
        pricePanel.setLayout(new GridLayout(2, 1, 0, 12));
        pricePanel.setBackground(panelColor);
        pricePanel.setMaximumSize(new Dimension(190, 70));
        pricePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        selectedSeatsLabel.setFont(new Font(fontFamily, Font.PLAIN, 14));
        selectedSeatsLabel.setForeground(textColor);
        pricePanel.add(selectedSeatsLabel);
        
        totalPriceLabel.setFont(new Font(fontFamily, Font.BOLD, 16));
        totalPriceLabel.setForeground(accentColor);
        pricePanel.add(totalPriceLabel);
        
        sidebar.add(pricePanel);
        
        sidebar.add(Box.createVerticalGlue());
        
        // Action Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 1, 0, 15));
        buttonPanel.setBackground(panelColor);
        buttonPanel.setMaximumSize(new Dimension(190, 100));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Proceed Button
        JButton proceedButton = createStylishButton("PROCEED TO PAYMENT", accentColor);
        proceedButton.addActionListener(e -> {
            if (selectedSeatCount == 0) {
                showCustomDialog("Please select at least one seat.", "No Seats Selected");
            } else {
                StringBuilder selectedSeats = new StringBuilder("<html><body style='width: 200px'>");
                selectedSeats.append("<h3>Selected seats:</h3>");
                selectedSeats.append("<div style='font-family:Montserrat;'>");
                
                seatMap.forEach((name, seat) -> {
                    if (seat.getBackground().equals(selectedColor)) {
                        selectedSeats.append(name).append("<br>");
                    }
                });
                
                selectedSeats.append("<br><b>Total: ")
                          .append(selectedSeatCount * seatPrice) 
                          .append(" PHP</b></div></body></html>");
                
                showCustomDialog(selectedSeats.toString(), "Booking Summary");
            }
        });
        buttonPanel.add(proceedButton);
        
        // Back Button
        JButton backButton = createStylishButton("BACK", new Color(70, 70, 75));
        backButton.addActionListener(e -> dispose());
        buttonPanel.add(backButton);
        
        sidebar.add(buttonPanel);
        
        return sidebar;
    }
    
    private JButton createStylishButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Button background with gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, color,
                    0, getHeight(), color.darker()
                );
                g2.setPaint(gradient);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                // Text
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(getText(), x, y);
                
                g2.dispose();
            }
        };
        
        button.setFont(new Font(fontFamily, Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    // Enhanced legend item method that includes color name
    private void addEnhancedLegendItem(JPanel panel, Color color, String status, String colorName) {
        JPanel itemPanel = new JPanel();
        itemPanel.setBackground(panelColor);
        itemPanel.setLayout(new BoxLayout(itemPanel, BoxLayout.X_AXIS));
        itemPanel.setMaximumSize(new Dimension(190, 25));
        itemPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Color square sample
        JLabel colorLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 16, 16, 4, 4);
            }
        };
        colorLabel.setPreferredSize(new Dimension(16, 16));

        // Status text with color name in parentheses
        JLabel textLabel = new JLabel(status + " (" + colorName + ")");
        textLabel.setFont(new Font(fontFamily, Font.PLAIN, 12));
        textLabel.setForeground(textColor);

        itemPanel.add(colorLabel);
        itemPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        itemPanel.add(textLabel);
        panel.add(itemPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
    }
    
    // Removed the old legend method as it's replaced by the enhanced one
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(30, 30, 35));
        statusBar.setPreferredSize(new Dimension(0, 30));
        
        JLabel statusLabel = new JLabel("Cinema Luxury Experience v1.0");
        statusLabel.setFont(new Font(fontFamily, Font.PLAIN, 10));
        statusLabel.setForeground(new Color(150, 150, 150));
        statusLabel.setBorder(new EmptyBorder(0, 15, 0, 0));
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        return statusBar;
    }
    
    private void updateSelectionInfo() {
        selectedSeatsLabel.setText("Selected: " + selectedSeatCount + " seat(s)");
        totalPriceLabel.setText("Total: " + (selectedSeatCount * seatPrice) + " PHP");
    }
    
    private void showCustomDialog(String message, String title) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(300, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);
        dialog.setUndecorated(true);
        dialog.setShape(new RoundRectangle2D.Double(0, 0, 300, 250, 10, 10));
        
        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(fontFamily, Font.BOLD, 16));
        titleLabel.setForeground(accentColor);
        contentPanel.add(titleLabel, BorderLayout.NORTH);
        
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font(fontFamily, Font.PLAIN, 14));
        messageLabel.setForeground(textColor);
        contentPanel.add(messageLabel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);
        
        JButton okButton = createStylishButton("OK", accentColor);
        okButton.setPreferredSize(new Dimension(100, 35));
        String transactionId = "TXN-12345";
        double amount = seatPrice;
        String seat = "";

        okButton.addActionListener(e -> {
            dialog.dispose();
            new Payment( amount, seat); // ✅ Pass required arguments
        });

        buttonPanel.add(okButton);
        
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(contentPanel);
        
        dialog.setVisible(true);
    }
    
    // Custom rounded border
    class RoundedBorder extends EmptyBorder {
        private final int radius;
        private final Color color;
        
        public RoundedBorder(int radius, Color color) {
            super(0, 0, 0, 0);
            this.radius = radius;
            this.color = color;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width-1, height-1, radius, radius);
            g2.dispose();
        }
    }
    
    public SeatPlan(int roomId, String seatRow, int seatNumber, String seatStatus) {
        this.roomId = roomId;
        this.seatRow = seatRow;
        this.seatNumber = seatNumber;
        this.seatStatus = seatStatus;
    }

    // Method to save the seat to the database
    public void saveSeat() {
        String query = "INSERT INTO seats (room_id, seat_row, seat_number, seat_status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, roomId);
            stmt.setString(2, seatRow);
            stmt.setInt(3, seatNumber);
            stmt.setString(4, seatStatus);

            stmt.executeUpdate();
            System.out.println("Seat saved successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to load seats from the database
    public static void loadSeats() {
        String query = "SELECT seat_id, room_id, seat_row, seat_number, seat_status FROM seats";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int seatId = rs.getInt("seat_id");
                int roomId = rs.getInt("room_id");
                String seatRow = rs.getString("seat_row");
                int seatNumber = rs.getInt("seat_number");
                String seatStatus = rs.getString("seat_status");
                
                // Display or process each seat (e.g., create a SeatPlan object or populate a GUI component)
                System.out.println("Seat ID: " + seatId + ", Room: " + roomId + ", Row: " + seatRow + ", Number: " + seatNumber + ", Status: " + seatStatus);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void updateSeatStatus(int seatId, String newStatus) {
        String query = "UPDATE seats SET seat_status = ? WHERE seat_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
        
            stmt.setString(1, newStatus);  // 'Available' or 'Booked'
            stmt.setInt(2, seatId);  // ID of the seat to update

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Seat status updated successfully!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                // Custom font if available
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                Font[] fonts = ge.getAllFonts();
                boolean hasPoppins = false;
                boolean hasMontserrat = false;
                
                for (Font font : fonts) {
                    if (font.getFontName().contains("Poppins")) {
                        hasPoppins = true;
                    }
                    if (font.getFontName().contains("Montserrat")) {
                        hasMontserrat = true;
                    }
                }
                
                // If neither font is available, register default fonts
                if (!hasPoppins && !hasMontserrat) {
                    System.setProperty("awt.useSystemAAFontSettings", "on");
                    System.setProperty("swing.aatext", "true");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            new SeatPlan();
        });
    }
}
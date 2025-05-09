package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class SeatPlan extends JFrame {
    private int roomId;
    private int scheduleId; // Added to store the selected schedule
    private int userId; // Added to store the current user ID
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
    private final Map<String, Integer> seatIdMap = new HashMap<>(); // Map seat name to seat_id
    private final List<Integer> selectedSeatIds = new ArrayList<>(); // Track selected seat IDs
    private final String fontFamily = "Montserrat";
    
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Default constructor - for previewing the UI
    public SeatPlan() {
        this(-1, -1); // Use invalid IDs for preview mode
        System.out.println("!!!! SEAT_PLAN DEFAULT CONSTRUCTOR (no-args) CALLED !!!!");
    }
    
        private void loadSeatIdsFromDatabase() { // <--- THE METHOD DEFINITION
        String query = "SELECT seat_id, seat_row, seat_number FROM seats WHERE room_id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, roomId); // 'roomId' is a class member, so it's accessible

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int seatId = rs.getInt("seat_id");
                    String row = rs.getString("seat_row");
                    int number = rs.getInt("seat_number");
                    String seatName = row + number;

                    seatIdMap.put(seatName, seatId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Main constructor
    public SeatPlan(int scheduleId, int userId) {
        System.out.println("!!!! SEAT_PLAN PARAMETERIZED CONSTRUCTOR CALLED !!!! With Schedule ID: " + scheduleId + ", User ID: " + userId);
        this.scheduleId = scheduleId;
        this.userId = userId;
        
        System.out.println("SeatPlan: Initialized with Schedule ID: " + this.scheduleId + ", User ID: " + this.userId); // Add log

        if (this.scheduleId > 0) { // Use this.scheduleId
            this.roomId = getRoomIdFromSchedule(this.scheduleId); // Use this.scheduleId
            System.out.println("SeatPlan: Fetched Room ID: " + this.roomId + " for Schedule ID: " + this.scheduleId);
        } else {
            System.err.println("SeatPlan: Invalid Schedule ID on initialization: " + this.scheduleId);
        }
        
        initializeUI();
        
        if (this.scheduleId > 0 && this.roomId > 0) { // Check roomId too
            loadSeatIdsFromDatabase(); // Depends on roomId
            loadBookedSeats();         // Depends on scheduleId
        } else {
             System.err.println("SeatPlan: Skipping seat data loading due to invalid schedule/room ID.");
        }
    }
    
    // Get room ID from schedule ID
    private int getRoomIdFromSchedule(int scheduleId) {
        String query = "SELECT room_id FROM schedules WHERE schedule_id = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, scheduleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("room_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Invalid room ID
    }
    
    // Load already booked seats and mark them as unavailable
    private void loadBookedSeats() {
        String query = "SELECT s.seat_row, s.seat_number FROM bookings b " +
                       "JOIN seats s ON b.seat_id = s.seat_id " +
                       "WHERE b.schedule_id = ? AND b.booking_status != 'Cancelled'";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, scheduleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String row = rs.getString("seat_row");
                    int number = rs.getInt("seat_number");
                    String seatName = row + number;
                    
                    JButton seat = seatMap.get(seatName);
                    if (seat != null) {
                        seat.setBackground(bookedColor);
                        seat.setForeground(Color.WHITE);
                        seat.setEnabled(false);
                        seat.setToolTipText("Seat " + seatName + " is already booked");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void initializeUI() {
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
        
        // Show schedule details if available
        if (scheduleId > 0) {
            String scheduleDetails = Booking.getScheduleDetails(scheduleId);
            JLabel subtitle = new JLabel(scheduleDetails);
            subtitle.setFont(new Font(fontFamily, Font.PLAIN, 14));
            subtitle.setForeground(new Color(180, 180, 180));
            subtitle.setBorder(new EmptyBorder(0, 0, 0, 40));
            panel.add(subtitle, BorderLayout.EAST);
        } else {
            JLabel subtitle = new JLabel("Premium Experience");
            subtitle.setFont(new Font(fontFamily, Font.PLAIN, 16));
            subtitle.setForeground(new Color(180, 180, 180));
            subtitle.setBorder(new EmptyBorder(0, 0, 0, 40));
            panel.add(subtitle, BorderLayout.EAST);
        }
        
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
                
                // Add to selected seats list if valid seat ID exists
                Integer seatId = seatIdMap.get(seatName);
                if (seatId != null) {
                    selectedSeatIds.add(seatId);
                }
            } else if (current.equals(selectedColor)) {
                seat.setBackground(availableColor);
                seat.setForeground(Color.BLACK);
                selectedSeatCount--;
                
                // Remove from selected seats list
                Integer seatId = seatIdMap.get(seatName);
                if (seatId != null) {
                    selectedSeatIds.remove(seatId);
                }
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
        pricePanel.setBackground(panelColor);
        pricePanel.setLayout(new GridLayout(2, 1, 0, 10));
        pricePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pricePanel.setMaximumSize(new Dimension(200, 50));
        
        selectedSeatsLabel.setFont(new Font(fontFamily, Font.PLAIN, 14));
        selectedSeatsLabel.setForeground(textColor);
        pricePanel.add(selectedSeatsLabel);
        
        totalPriceLabel.setFont(new Font(fontFamily, Font.BOLD, 16));
        totalPriceLabel.setForeground(accentColor);
        pricePanel.add(totalPriceLabel);
        
        sidebar.add(pricePanel);
        
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBackground(panelColor);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Proceed Button
        JButton proceedButton = createStyledButton("PROCEED TO PAYMENT", accentColor);
        proceedButton.addActionListener(e -> {
            if (selectedSeatCount > 0) {
                saveBookings();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Please select at least one seat to continue.", 
                    "No Seats Selected", 
                    JOptionPane.WARNING_MESSAGE);
            }
        });
        buttonPanel.add(proceedButton);
        
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Back Button
        JButton backButton = createStyledButton("BACK", new Color(70, 70, 75));
        backButton.addActionListener(e -> {
            dispose(); // Disposes the current SeatPlan
            // This line below might be the source of the SECOND MovieShowing instance with bad user ID
            // if this.userId in SeatPlan is -1 (which it is in the error scenario)
            new MovieShowing(userId).setVisible(true); // 'userId' here is SeatPlan's 'this.userId'
        });
        buttonPanel.add(backButton);
        
        sidebar.add(buttonPanel);
        
        return sidebar;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                // Add subtle gradient for depth
                GradientPaint gradient = new GradientPaint(
                    0, 0, 
                    new Color(
                        Math.min(getBackground().getRed() + 20, 255),
                        Math.min(getBackground().getGreen() + 20, 255),
                        Math.min(getBackground().getBlue() + 20, 255)
                    ),
                    0, getHeight(),
                    getBackground()
                );
                
                g2.setPaint(gradient);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font(fontFamily, Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 45));
        button.setPreferredSize(new Dimension(200, 45));
        
        return button;
    }
    
    private void addEnhancedLegendItem(JPanel panel, Color seatColor, String statusText, String colorName) {
        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.X_AXIS));
        item.setBackground(panelColor);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(200, 30));
        
        // Colored square
        JPanel colorSquare = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(seatColor);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 6, 6));
                
                g2d.dispose();
            }
        };
        colorSquare.setPreferredSize(new Dimension(20, 20));
        colorSquare.setMaximumSize(new Dimension(20, 20));
        colorSquare.setOpaque(false);
        
        // Status text
        JLabel label = new JLabel(statusText + " (" + colorName + ")");
        label.setFont(new Font(fontFamily, Font.PLAIN, 13));
        label.setForeground(textColor);
        
        item.add(colorSquare);
        item.add(Box.createRigidArea(new Dimension(10, 0)));
        item.add(label);
        
        panel.add(item);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(30, 30, 35));
        statusBar.setPreferredSize(new Dimension(0, 30));
        
        JLabel statusLabel = new JLabel("  " + (scheduleId > 0 ? "Connected to database" : "Preview Mode"));
        statusLabel.setFont(new Font(fontFamily, Font.PLAIN, 12));
        statusLabel.setForeground(new Color(150, 150, 150));
        statusBar.add(statusLabel, BorderLayout.WEST);
        
        return statusBar;
    }
    
    private void updateSelectionInfo() {
        selectedSeatsLabel.setText("Selected: " + selectedSeatCount + " seat(s)");
        int total = selectedSeatCount * seatPrice;
        totalPriceLabel.setText("Total: " + total + " PHP");
    }
    
    // Custom rounded border for panels
    private static class RoundedBorder extends EmptyBorder {
        private final int radius;
        private final Color color;
        
        public RoundedBorder(int radius, Color color) {
            super(0, 0, 0, 0);
            this.radius = radius;
            this.color = color;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }
    }
    
    // Save bookings to database
    private void saveBookings() {
        System.out.println("SeatPlan.saveBookings: Attempting to save. scheduleId=" + scheduleId + ", userId=" + userId);
        System.out.println("SeatPlan.saveBookings: Current selectedSeatIds: " + selectedSeatIds);

        if (scheduleId <= 0 || userId <= 0) {
            JOptionPane.showMessageDialog(this,
                "Invalid schedule or user information. Please try again.",
                "Booking Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedSeatIds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select at least one seat to book.",
                "No Seats Selected",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int successCount = 0;
        int failCount = 0;
        List<String> bookedSeatDisplayNames = new ArrayList<>();
        List<Integer> successfullyCreatedBookingIds = new ArrayList<>(); // To store IDs of 'Pending' bookings

        for (Integer seatIdToBook : selectedSeatIds) {
            if (seatIdToBook == null || seatIdToBook <= 0) {
                System.err.println("SeatPlan.saveBookings: Invalid seat_id found: " + seatIdToBook + ". Skipping.");
                failCount++;
                continue;
            }

            if (Booking.isSeatBooked(this.scheduleId, seatIdToBook)) {
                System.err.println("SeatPlan.saveBookings: Seat ID " + seatIdToBook + " is already booked for schedule " + this.scheduleId + ".");
                failCount++;
                continue;
            }

            Booking booking = new Booking(this.userId, this.scheduleId, seatIdToBook);
            // booking.setBookingStatus("Pending"); // Already default in Booking constructor
            System.out.println("SeatPlan.saveBookings: Attempting to save 'Pending' booking for UserID: " + this.userId + ", SchedID: " + this.scheduleId + ", SeatID: " + seatIdToBook);

            if (booking.saveBooking()) { // This creates the 'Pending' booking
                successCount++;
                successfullyCreatedBookingIds.add(booking.getBookingId()); // Store the generated booking_id
                String seatDetails = Booking.getSeatDetails(seatIdToBook);
                bookedSeatDisplayNames.add(seatDetails);
                System.out.println("SeatPlan.saveBookings: Successfully saved 'Pending' booking_id: " + booking.getBookingId() + " for seat_id: " + seatIdToBook + " (Details: " + seatDetails + ")");
            } else {
                failCount++;
                System.err.println("SeatPlan.saveBookings: Failed to save 'Pending' booking for seat_id: " + seatIdToBook);
            }
        }

        if (successCount > 0) {
            // All selected available seats are now booked with "Pending" status.
            // Now, proceed to payment.
            double totalAmountForPayment = successCount * seatPrice;
            String seatSummaryForPayment = String.join(", ", bookedSeatDisplayNames);

            // Display a pre-payment summary if desired, or go straight to Payment window
            String prePaymentMessage = "You have selected " + successCount + " seat(s):\n" +
                                       seatSummaryForPayment + "\n" +
                                       "Total Amount: " + totalAmountForPayment + " PHP\n\n" +
                                       "These seats are now temporarily reserved (Pending). Proceed to payment to confirm.";
            if (failCount > 0) {
                prePaymentMessage += "\n\n" + failCount + " initially selected seat(s) could not be reserved (e.g., booked by someone else).";
            }

            int proceed = JOptionPane.showConfirmDialog(this,
                                         prePaymentMessage,
                                         "Confirm Reservation & Proceed to Payment",
                                         JOptionPane.OK_CANCEL_OPTION,
                                         JOptionPane.INFORMATION_MESSAGE);

            if (proceed == JOptionPane.OK_OPTION) {
                dispose(); // Close SeatPlan window
                // Pass total amount, seat summary (for display in Payment), and the list of PENDING booking IDs
                new Payment(totalAmountForPayment, seatSummaryForPayment, successfullyCreatedBookingIds, this.userId); // Added userId
            } else {
                // User cancelled before payment.
                // Optionally, you could try to cancel the "Pending" bookings here,
                // or have a background job that cleans up old "Pending" bookings.
                // For simplicity now, we'll leave them as Pending.
                System.out.println("SeatPlan.saveBookings: User cancelled before proceeding to payment. Pending bookings remain.");
                 // Go back to movie showing
                dispose();
                new MovieShowing(this.userId).setVisible(true);
            }

        } else { // No seats were successfully reserved as "Pending"
            JOptionPane.showMessageDialog(this,
                "Failed to reserve any of the selected seats. They might have been booked by someone else. Please try again.",
                "Reservation Failed",
                JOptionPane.ERROR_MESSAGE);
            // Optionally, refresh seat plan here or go back
            loadBookedSeats(); // Refresh to show newly booked seats by others
        }
    }
    
    // For testing the UI
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch with preview mode
        SwingUtilities.invokeLater(() -> {
            new SeatPlan();
        });
    }
}
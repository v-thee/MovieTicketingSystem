package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;     // <--- ADD
import java.sql.DriverManager;  // <--- ADD
import java.sql.PreparedStatement; // <--- ADD
import java.sql.ResultSet;       // <--- ADD
import java.sql.SQLException;    // <--- ADD
import java.time.LocalDate;      // <--- ADD for date operations
import java.time.format.DateTimeFormatter; // <--- ADD
import java.text.DecimalFormat; // <--- ADD for currency formatting

public class Admin extends JFrame implements ActionListener {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem"; // <--- ADD
    private static final String DB_USER = "root";                                       // <--- ADD
    private static final String DB_PASSWORD = ""; 
    
    // Refined color scheme for luxury
    private final Color BLACK = new Color(10, 10, 10);
    private final Color DARKER_BLACK = new Color(5, 5, 5);
    private final Color GOLD = new Color(212, 175, 55);
    private final Color LIGHT_GOLD = new Color(230, 190, 70);
    private final Color DARK_GOLD = new Color(175, 145, 45);
    private final Color CHARCOAL = new Color(30, 30, 30);
    private final Color LIGHT_GRAY = new Color(240, 240, 240);
    private final Color WHITE = new Color(255, 255, 255);
    private final Color OFF_WHITE = new Color(245, 245, 245);
    
    // Components
    private JPanel sidePanel, mainPanel, headerPanel, contentPanel;
    private JButton nowShowing, viewCinema, manageMovies, viewPayments, transactions, manageCinema, dataAnalytics, logOut;
    private JLabel welcomeLabel, dateLabel, logoLabel, headerTitle;
    private JFrame previousFrame;
    private Timer dateTimer;
    private String currentSection = "Dashboard";
    private int userId;          // To store the current user's ID
    private int selectedMovieId;
    private JLabel activeMoviesValueLabel;
    private JLabel todaysBookingsValueLabel;
    private JLabel revenueTodayValueLabel;
    private JLabel totalSeatsValueLabel;

    public Admin() {
        setTitle("UPTOWN CINEMA");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1366, 768);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 1366, 768, 12, 12));

        // Main background panel
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(BLACK);
        add(mainPanel, BorderLayout.CENTER);

        // Create header panel
        createHeaderPanel();
        
        // Create side navigation panel
        createSidePanel();
        
        // Create content area
        createContentArea();
        
        // Add window control functionality
        addWindowControls();
        
        // Update date and time
        startDateTimer();
        
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
    
    private void createHeaderPanel() {
        headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(BLACK);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(40, 40, 40)));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60));
        
        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        logoPanel.setBackground(BLACK);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
            logoLabel = new JLabel(new ImageIcon(scaledLogo));
            logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            logoPanel.add(logoLabel);
        } catch (Exception e) {
            // Fall back to text if image fails
        }
        
        JLabel titleLabel = new JLabel("UPTOWN");
        titleLabel.setFont(new Font("Montserrat", Font.BOLD, 16));
        titleLabel.setForeground(GOLD);
        logoPanel.add(titleLabel);
        
        headerPanel.add(logoPanel, BorderLayout.WEST);
        
        // Header title
        headerTitle = new JLabel(currentSection);
        headerTitle.setFont(new Font("Montserrat", Font.BOLD, 18));
        headerTitle.setForeground(WHITE);
        headerTitle.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(headerTitle, BorderLayout.CENTER);
        
        // Date and window controls panel
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controlsPanel.setOpaque(false);
        controlsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        
        // Date and time
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Montserrat", Font.PLAIN, 12));
        dateLabel.setForeground(LIGHT_GRAY);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        controlsPanel.add(dateLabel);
        
        // Window controls
        JButton minimizeButton = createControlButton("−");
        JButton maximizeButton = createControlButton("□");
        JButton closeButton = createControlButton("×");
        
        minimizeButton.addActionListener(e -> setState(ICONIFIED));
        maximizeButton.addActionListener(e -> {
            if ((getExtendedState() & JFrame.MAXIMIZED_BOTH) == 0) {
                setExtendedState(JFrame.MAXIMIZED_BOTH);
                setShape(null); // Remove rounded corners when maximized
            } else {
                setExtendedState(JFrame.NORMAL);
                setShape(new RoundRectangle2D.Double(0, 0, 1366, 768, 12, 12));
            }
        });
        closeButton.addActionListener(e -> System.exit(0));
        
        controlsPanel.add(minimizeButton);
        controlsPanel.add(maximizeButton);
        controlsPanel.add(closeButton);
        
        headerPanel.add(controlsPanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
    }
    
    private JButton createControlButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Montserrat", Font.BOLD, 14));
        button.setForeground(LIGHT_GRAY);
        button.setBackground(BLACK);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (text.equals("×")) {
                    button.setBackground(new Color(180, 30, 30));
                } else {
                    button.setBackground(CHARCOAL);
                }
                button.setForeground(WHITE);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BLACK);
                button.setForeground(LIGHT_GRAY);
            }
        });
        
        return button;
    }
    
    private void createSidePanel() {
        sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(DARKER_BLACK);
        sidePanel.setPreferredSize(new Dimension(220, getHeight()));
        
        // Admin profile panel
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BorderLayout());
        profilePanel.setBackground(DARKER_BLACK);
        profilePanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        
        // Profile picture (circular avatar)
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = Math.min(getWidth(), getHeight()) - 4;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                g2d.setColor(CHARCOAL);
                g2d.fillOval(x, y, size, size);
                
                g2d.setColor(GOLD);
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawOval(x, y, size, size);
                
                // Draw a placeholder icon or initials
                g2d.setFont(new Font("Montserrat", Font.BOLD, 18));
                g2d.setColor(LIGHT_GRAY);
                FontMetrics fm = g2d.getFontMetrics();
                String text = "A";
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getHeight();
                g2d.drawString(text, x + (size - textWidth) / 2, 
                              y + (size + textHeight) / 2 - fm.getDescent());
                
                g2d.dispose();
            }
            
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(60, 60);
            }
        };
        avatarPanel.setOpaque(false);
        
        JPanel profileInfoPanel = new JPanel();
        profileInfoPanel.setLayout(new BoxLayout(profileInfoPanel, BoxLayout.Y_AXIS));
        profileInfoPanel.setBackground(DARKER_BLACK);
        profileInfoPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        welcomeLabel = new JLabel("Welcome back,");
        welcomeLabel.setFont(new Font("Montserrat", Font.PLAIN, 12));
        welcomeLabel.setForeground(LIGHT_GRAY);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel adminLabel = new JLabel("Admin");
        adminLabel.setFont(new Font("Montserrat", Font.BOLD, 16));
        adminLabel.setForeground(GOLD);
        adminLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        profileInfoPanel.add(welcomeLabel);
        profileInfoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        profileInfoPanel.add(adminLabel);
        
        JPanel avatarContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        avatarContainer.setOpaque(false);
        avatarContainer.add(avatarPanel);
        
        profilePanel.add(avatarContainer, BorderLayout.WEST);
        profilePanel.add(profileInfoPanel, BorderLayout.CENTER);
        
        sidePanel.add(profilePanel);
        
        // Add separator
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(50, 50, 50));
        separator.setBackground(DARKER_BLACK);
        separator.setMaximumSize(new Dimension(220, 1));
        sidePanel.add(separator);
        
        // Navigation section title
        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("Montserrat", Font.BOLD, 11));
        navLabel.setForeground(new Color(120, 120, 120));
        navLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 0));
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidePanel.add(navLabel);
        
        // Navigation buttons
        nowShowing = createSideButton("Add Movies", "/movie/ticketing/system/icons/film.png");
        manageMovies = createSideButton("Manage Movies", "/movie/ticketing/system/icons/edit.png");
        viewCinema = createSideButton("View Cinema", "/movie/ticketing/system/icons/seat.png");
        
        // Second navigation section
        JLabel operationsLabel = new JLabel("OPERATIONS");
        operationsLabel.setFont(new Font("Montserrat", Font.BOLD, 11));
        operationsLabel.setForeground(new Color(120, 120, 120));
        operationsLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 0));
        operationsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidePanel.add(operationsLabel);
        
        //viewPayments = createSideButton("View Payments", "/movie/ticketing/system/icons/payment.png");
        transactions = createSideButton("Transactions", "/movie/ticketing/system/icons/transactions.png");
        dataAnalytics = createSideButton("Data Analytics", "/movie/ticketing/system/icons/chart.png");
        
        sidePanel.add(Box.createVerticalGlue()); // Push logout to bottom
        
        // Logout button at bottom
        logOut = createSideButton("Log Out", "/movie/ticketing/system/icons/logout.png");
        logOut.setForeground(new Color(240, 100, 100));
        sidePanel.add(logOut);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        mainPanel.add(sidePanel, BorderLayout.WEST);
    }
    
    private JButton createSideButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFont(new Font("Montserrat", Font.PLAIN, 13));
        button.setForeground(LIGHT_GRAY);
        button.setBackground(DARKER_BLACK);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(220, 45));
        button.setPreferredSize(new Dimension(220, 45));
        
        // Left padding for the text
        button.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        // Add icon if path is provided
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
            Image img = icon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(img));
            button.setIconTextGap(12);
        } catch (Exception e) {
            // If icon loading fails, continue without icon
        }
        
        // Add hover and selection effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.getBackground().equals(DARKER_BLACK)) {
                    button.setBackground(new Color(25, 25, 25));
                }
                button.setForeground(WHITE);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (!button.getBackground().equals(CHARCOAL)) {
                    button.setBackground(DARKER_BLACK);
                    button.setForeground(LIGHT_GRAY);
                }
            }
        });
        
        button.addActionListener(this);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidePanel.add(button);
        return button;
    }
    
    private void setActiveButton(JButton activeButton) {
        // Reset all buttons
        for (Component comp : sidePanel.getComponents()) {
            if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                btn.setBackground(DARKER_BLACK);
                btn.setForeground(LIGHT_GRAY);
                btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
            }
        }
        
        // Set active button
        if (activeButton != null && activeButton != logOut) {
            activeButton.setBackground(CHARCOAL);
            activeButton.setForeground(GOLD);
            activeButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, GOLD),
                BorderFactory.createEmptyBorder(0, 17, 0, 0)
            ));
        }
    }
    
    private void createContentArea() {
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(BLACK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // Dashboard content
        createDashboardPanel();
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
    }
    
    private void createDashboardPanel() {
        JPanel dashboardPanel = new JPanel();
        dashboardPanel.setLayout(new BorderLayout(0, 20));
        dashboardPanel.setBackground(BLACK);

        // Welcome message (as before)
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(BLACK);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        JLabel greetingLabel = new JLabel("Dashboard Overview");
        greetingLabel.setFont(new Font("Montserrat", Font.BOLD, 24));
        greetingLabel.setForeground(WHITE);
        JLabel subtitleLabel = new JLabel("Welcome to your cinema management console");
        subtitleLabel.setFont(new Font("Montserrat", Font.PLAIN, 14));
        subtitleLabel.setForeground(LIGHT_GRAY);
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(BLACK);
        textPanel.add(greetingLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        textPanel.add(subtitleLabel);
        welcomePanel.add(textPanel, BorderLayout.CENTER);
        dashboardPanel.add(welcomePanel, BorderLayout.NORTH);

        // Stats panels
        JPanel statsGridPanel = new JPanel(new GridLayout(1, 4, 20, 20)); // Changed to 1 row, 4 columns for now
        statsGridPanel.setBackground(BLACK);

        // Fetch data
        int activeMovies = getActiveMovieCount();
        int totalSeats = getTotalSeatsCount();
        int todaysBookings = getTodaysPaidBookingsCount();
        double todaysRevenue = getTodaysRevenue();
        DecimalFormat currencyFormat = new DecimalFormat("₱#,##0.00");


        // Initialize the JLabels if you plan to update them dynamically later
        // (For now, we are just setting text during creation)
        activeMoviesValueLabel = new JLabel(String.valueOf(activeMovies));
        totalSeatsValueLabel = new JLabel(String.valueOf(totalSeats));
        todaysBookingsValueLabel = new JLabel(String.valueOf(todaysBookings));
        revenueTodayValueLabel = new JLabel(currencyFormat.format(todaysRevenue));


        // Define the stats using fetched data
        statsGridPanel.add(createStatCard("Active Movies", activeMoviesValueLabel.getText(), "/movie/ticketing/system/icons/film.png"));
        statsGridPanel.add(createStatCard("Total Seats", totalSeatsValueLabel.getText(), "/movie/ticketing/system/icons/seat.png"));
        statsGridPanel.add(createStatCard("Today's Paid Bookings", todaysBookingsValueLabel.getText(), "/movie/ticketing/system/icons/ticket.png"));
        statsGridPanel.add(createStatCard("Revenue Today", revenueTodayValueLabel.getText(), "/movie/ticketing/system/icons/money.png"));

        // If you want to add more complex stats like "Popular Film" or "Monthly Revenue",
        // you'd create more getter methods and add more cards.
        // For "Popular Film", you might query:
        //String query = "SELECT m.title, COUNT(b.booking_id) AS booking_count FROM movies m JOIN schedules s ON m.movie_id = s.movie_id JOIN bookings b ON s.schedule_id = b.schedule_id WHERE b.booking_status = 'Confirmed' OR b.booking_status = 'Paid' -- or just check payment_status GROUP BY m.movie_id, m.title ORDER BY booking_count DESC LIMIT 1";

        dashboardPanel.add(statsGridPanel, BorderLayout.CENTER);
        contentPanel.removeAll(); // Clear previous content if any
        contentPanel.add(dashboardPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createStatCard(String title, String value, String iconPath) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BorderLayout());
        cardPanel.setBackground(CHARCOAL);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Create gradient border effect
        cardPanel.setBorder(new Border() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient for the border
                g2d.setPaint(new GradientPaint(0, 0, GOLD, width, height, new Color(100, 100, 100)));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(x, y, width - 1, height - 1, 8, 8);
                
                g2d.dispose();
            }
            
            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(20, 20, 20, 20);
            }
            
            @Override
            public boolean isBorderOpaque() {
                return false;
            }
        });
        
        // Icon
        JLabel iconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
            Image img = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            // If icon loading fails, continue without icon
            iconLabel.setText("•");
            iconLabel.setForeground(GOLD);
            iconLabel.setFont(new Font("Montserrat", Font.BOLD, 24));
        }
        
        // Value
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Montserrat", Font.BOLD, 22));
        valueLabel.setForeground(WHITE);
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Montserrat", Font.PLAIN, 14));
        titleLabel.setForeground(LIGHT_GRAY);
        
        // Layout
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setBackground(CHARCOAL);
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(valueLabel, BorderLayout.CENTER);
        
        cardPanel.add(topPanel, BorderLayout.NORTH);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 10)), BorderLayout.CENTER);
        cardPanel.add(titleLabel, BorderLayout.SOUTH);
        
        return cardPanel;
    }
    
    private void addWindowControls() {
        // Make the frame draggable from the header panel
        final Point[] dragPoint = {new Point(0, 0)};
        
        headerPanel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                dragPoint[0] = e.getPoint();
            }
        });
        
        headerPanel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point currentLocation = getLocation();
                setLocation(currentLocation.x + e.getX() - dragPoint[0].x,
                           currentLocation.y + e.getY() - dragPoint[0].y);
            }
        });
    }
    
    private void startDateTimer() {
        dateTimer = new Timer(1000, e -> {
            java.util.Date date = new java.util.Date();
            String dateTimeStr = new java.text.SimpleDateFormat("dd MMM yyyy • HH:mm").format(date);
            dateLabel.setText(dateTimeStr);
        });
        dateTimer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        setActiveButton(clickedButton);
        
        if (e.getSource() == nowShowing) {
            headerTitle.setText("Add Movies");
            new AddMovies();
        } else if (e.getSource() == viewCinema) {
            headerTitle.setText("View Seat Plan");
            new SeatPlan();
        } else if (e.getSource() == manageMovies) {
            headerTitle.setText("Manage Movies");
            new MovieManagement();
        /*} else if (e.getSource() == viewPayments) {
            headerTitle.setText("View Payments");
            new PaymentStatus();*/
        } else if (e.getSource() == transactions) {
            headerTitle.setText("Transactions");
            new Transactions();
        } else if (e.getSource() == dataAnalytics) {
            headerTitle.setText("Data Analytics");
            new DataAnalytics();
        } else if (e.getSource() == logOut) {
            dateTimer.stop();
            setVisible(false);
            new LogIn();
        }
    }
    
        private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
    }

    private int getActiveMovieCount() {
        String query = "SELECT COUNT(*) FROM movies";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0; // Default on error
    }

    private int getTotalSeatsCount() {
        String query = "SELECT COUNT(*) FROM seats";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0; // Default on error
    }

    private int getTodaysPaidBookingsCount() {
        // Counts payments marked as "Paid" today.
        // Assumes payment_date reflects when payment was confirmed.
        String query = "SELECT COUNT(DISTINCT ps.booking_id) FROM payment_status ps " +
                       "WHERE ps.payment_status = 'Paid' AND DATE(ps.payment_date) = CURDATE()";
        // If you want to count based on bookings table directly for 'Confirmed' status:
        // String query = "SELECT COUNT(*) FROM bookings WHERE booking_status = 'Confirmed' AND DATE(booking_timestamp_column) = CURDATE()";
        // This would require a timestamp column in your 'bookings' table for when it was confirmed.
        // For now, let's rely on payment_status.

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private double getTodaysRevenue() {
        String query = "SELECT SUM(payment_amount) FROM payment_status " +
                       "WHERE payment_status = 'Paid' AND DATE(payment_date) = CURDATE()";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // You can add getMonthlyRevenue similar to getTodaysRevenue, adjusting the DATE condition
    // e.g., WHERE MONTH(payment_date) = MONTH(CURDATE()) AND YEAR(payment_date) = YEAR(CURDATE())

    public static void main(String[] args) {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Use custom fonts if available
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            try {
                ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, 
                    Admin.class.getResourceAsStream("/movie/ticketing/system/fonts/Montserrat-Regular.ttf")));
                ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, 
                    Admin.class.getResourceAsStream("/movie/ticketing/system/fonts/Montserrat-Bold.ttf")));
                ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, 
                    Admin.class.getResourceAsStream("/movie/ticketing/system/fonts/Montserrat-Medium.ttf")));
            } catch (Exception e) {
                // Continue with system fonts if custom fonts aren't available
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new Admin());
    }
}
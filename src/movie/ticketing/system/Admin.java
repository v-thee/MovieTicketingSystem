package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;
import java.awt.geom.RoundRectangle2D;

public class Admin extends JFrame implements ActionListener {
    // Color scheme
    private final Color DARK_CHARCOAL = new Color(45, 45, 45);
    private final Color GOLD_ACCENT = new Color(212, 175, 55);
    private final Color LIGHT_GRAY = new Color(240, 240, 240);
    private final Color WHITE = new Color(255, 255, 255);
    private final Color TRANSLUCENT_BLACK = new Color(0, 0, 0, 160);
    
    // Components
    private JPanel sidePanel, mainPanel, headerPanel;
    private JButton nowShowing, viewCinema, manageMovies, viewPayments, transactions, dataAnalytics, logOut;
    private JLabel welcomeLabel, dateLabel, logoLabel;
    private JFrame previousFrame;
    private Timer dateTimer;

    public Admin() {
        setTitle("Uptown Cinema Administration");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1366, 768);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setUndecorated(true); // Remove window decorations for a cleaner look
        setShape(new RoundRectangle2D.Double(0, 0, 1366, 768, 15, 15)); // Rounded corners

        // Main background panel
        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(LIGHT_GRAY);
        add(mainPanel, BorderLayout.CENTER);

        // Create the header panel
        createHeaderPanel();
        
        // Create the side navigation panel
        createSidePanel();
        
        // Create the content area
        createContentArea();
        
        // Add window drag functionality
        addWindowDragListener();
        
        // Update date and time
        startDateTimer();
        
        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
    
    private void createHeaderPanel() {
        headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60));
        
        // Logo
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg"));
            Image scaledLogo = logoIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            logoLabel = new JLabel(new ImageIcon(scaledLogo));
            logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            headerPanel.add(logoLabel, BorderLayout.WEST);
        } catch (Exception e) {
            // If logo cannot be loaded, use text instead
            logoLabel = new JLabel("UPTOWN");
            logoLabel.setFont(new Font("Montserrat", Font.BOLD, 18));
            logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            headerPanel.add(logoLabel, BorderLayout.WEST);
        }
        
        // Date and time panel
        JPanel dateTimePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dateTimePanel.setOpaque(false);
        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Montserrat", Font.PLAIN, 14));
        dateLabel.setForeground(DARK_CHARCOAL);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        dateTimePanel.add(dateLabel);
        
        // Close button
        JButton closeButton = createIconButton("×", 20);
        closeButton.addActionListener(e -> System.exit(0));
        dateTimePanel.add(closeButton);
        
        headerPanel.add(dateTimePanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);
    }
    
    private void createSidePanel() {
        sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(DARK_CHARCOAL);
        sidePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        sidePanel.setPreferredSize(new Dimension(240, getHeight()));
        
        // Welcome panel
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BorderLayout());
        welcomePanel.setBackground(DARK_CHARCOAL);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        
        welcomeLabel = new JLabel("Welcome, Admin");
        welcomeLabel.setFont(new Font("Montserrat", Font.BOLD, 18));
        welcomeLabel.setForeground(WHITE);
        welcomePanel.add(welcomeLabel, BorderLayout.CENTER);
        
        sidePanel.add(welcomePanel);
        
        // Add some spacing
        sidePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Navigation buttons
        nowShowing = createSideButton("Add Movies", "/movie/ticketing/system/icons/film.png");
        manageMovies = createSideButton("Manage Movies", "/movie/ticketing/system/icons/edit.png");
        viewCinema = createSideButton("View Cinema", "/movie/ticketing/system/icons/seat.png");
        viewPayments = createSideButton("View Payments", "/movie/ticketing/system/icons/payment.png");
        transactions = createSideButton("Transactions", "/movie/ticketing/system/icons/transaction.png");
        dataAnalytics = createSideButton("Data Analytics", "/movie/ticketing/system/icons/chart.png");
        
        sidePanel.add(Box.createVerticalGlue()); // Push logout to bottom
        
        // Logout button at bottom
        logOut = createSideButton("Log Out", "/movie/ticketing/system/icons/logout.png");
        logOut.setForeground(GOLD_ACCENT);
        sidePanel.add(logOut);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        mainPanel.add(sidePanel, BorderLayout.WEST);
    }
    
    private JButton createSideButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setFont(new Font("Montserrat", Font.PLAIN, 14));
        button.setForeground(WHITE);
        button.setBackground(DARK_CHARCOAL);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(240, 50));
        button.setPreferredSize(new Dimension(240, 50));
        
        // Add icon if path is provided
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));
            Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(img));
            button.setIconTextGap(15);
        } catch (Exception e) {
            // If icon loading fails, continue without icon
        }
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(60, 60, 60));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(DARK_CHARCOAL);
            }
        });
        
        button.addActionListener(this);
        sidePanel.add(button);
        return button;
    }
    
    private void createContentArea() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Welcome content
        JPanel welcomeContent = new JPanel();
        welcomeContent.setLayout(new BorderLayout());
        welcomeContent.setBackground(WHITE);
        
        /*JLabel headingLabel = new JLabel("Dashboard");
        headingLabel.setFont(new Font("Montserrat", Font.BOLD, 24));
        headingLabel.setForeground(DARK_CHARCOAL);
        welcomeContent.add(headingLabel, BorderLayout.NORTH);
        
        // Dashboard content - quick stats display
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setBackground(WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        String[] statTitles = {"Active Movies", "Today's Bookings", "Revenue Today", 
                              "Total Seats", "Popular Movie", "Monthly Revenue"};
        String[] statValues = {"2", "0", "", "", "", ""};
        
        for (int i = 0; i < statTitles.length; i++) {
            statsPanel.add(createStatPanel(statTitles[i], statValues[i]));
        }
        
        welcomeContent.add(statsPanel, BorderLayout.CENTER);
        contentPanel.add(welcomeContent, BorderLayout.CENTER);*/
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatPanel(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(LIGHT_GRAY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Montserrat", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(100, 100, 100));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Montserrat", Font.BOLD, 24));
        valueLabel.setForeground(DARK_CHARCOAL);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createIconButton(String text, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font("Montserrat", Font.BOLD, fontSize));
        button.setForeground(DARK_CHARCOAL);
        button.setBackground(WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(GOLD_ACCENT);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(DARK_CHARCOAL);
            }
        });
        
        return button;
    }
    
    private void addWindowDragListener() {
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
            String dateTimeStr = new java.text.SimpleDateFormat("EEEE, MMMM d, yyyy • h:mm a").format(date);
            dateLabel.setText(dateTimeStr);
        });
        dateTimer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == nowShowing) {
            new AddMovies();
        } else if (e.getSource() == viewCinema) {
            new SeatPlan();
        } else if (e.getSource() == manageMovies) {
            new AddMovies();
        } else if (e.getSource() == viewPayments) {
            new PaymentStatus();
        } else if (e.getSource() == transactions) {
            new Transactions();
        } else if (e.getSource() == dataAnalytics) {
            new DataAnalytics();
        } else if (e.getSource() == logOut) {
            dateTimer.stop();
            setVisible(false);
            new LogIn();
        }
    }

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
            } catch (Exception e) {
                // Continue with system fonts if custom fonts aren't available
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new Admin());
    }
}
package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.EmptyBorder;
import java.awt.geom.RoundRectangle2D;
import movie.ticketing.system.LogIn;
import movie.ticketing.system.NowShowing;

public class Dashboard extends JFrame implements ActionListener {
    // UI Components
    private JButton loginButton, nowShowingButton;
    private JPanel contentPanel, buttonPanel;
    private JLabel logoLabel, titleLabel, subtitleLabel;
    
    // Colors
    private final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private final Color ACCENT_COLOR = new Color(212, 175, 55); // Gold
    private final Color BUTTON_COLOR = new Color(40, 40, 40);
    private final Color TEXT_COLOR = new Color(255, 255, 255);
    private final Color HOVER_COLOR = new Color(60, 60, 60);
    
    public Dashboard() {
        // Basic frame setup
        setTitle("Uptown Mall Cinema");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1200, 700);
        setLocationRelativeTo(null); // Center on screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Create main container with background color
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout(0, 40));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(60, 80, 60, 80));
        
        // Logo and header section
        JPanel headerPanel = new JPanel(new BorderLayout(20, 0));
        headerPanel.setOpaque(false);
        
        // Logo
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg"));
        Image scaledLogo = logoIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        logoLabel = new JLabel(new ImageIcon(scaledLogo));
        
        // Title and subtitle container
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        
        // Title
        titleLabel = new JLabel("UPTOWN CINEMA");
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setFont(new Font("Montserrat", Font.BOLD, 42));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Subtitle
        subtitleLabel = new JLabel("Premium Movie Experience");
        subtitleLabel.setForeground(ACCENT_COLOR);
        subtitleLabel.setFont(new Font("Montserrat", Font.PLAIN, 18));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        titlePanel.add(subtitleLabel);
        
        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(titlePanel, BorderLayout.CENTER);
        
        // Center content with movie backdrop
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        
        // Movie backdrop
        JLabel backdropLabel = createBackdropPanel();
        centerPanel.add(backdropLabel, BorderLayout.CENTER);
        
        // Button panel (bottom)
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        
        // Login button
        loginButton = createStyledButton("LOGIN", 180, 50);
        loginButton.addActionListener(this);
        
        // Now showing button
        nowShowingButton = createStyledButton("VIEW MOVIES", 180, 50);
        nowShowingButton.addActionListener(this);
        
        // Add spacing between buttons
        buttonPanel.add(Box.createHorizontalGlue());
        buttonPanel.add(loginButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(20, 0)));
        buttonPanel.add(nowShowingButton);
        buttonPanel.add(Box.createHorizontalGlue());
        
        // Assemble all components
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(centerPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add the main panel to the frame
        add(contentPanel);
        
        // Final frame setup
        setResizable(true);
        setVisible(true);
    }
    
    private JLabel createBackdropPanel() {
        // Create a panel with a movie backdrop
        ImageIcon backdropIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/Front.jpg"));
        Image scaledBackdrop = backdropIcon.getImage().getScaledInstance(1000, 400, Image.SCALE_SMOOTH);
        JLabel backdropLabel = new JLabel(new ImageIcon(scaledBackdrop));
        
        // Add a gradient overlay
        backdropLabel.setLayout(new BorderLayout());
        JPanel gradientOverlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Create gradient from transparent to background color
                GradientPaint gradient = new GradientPaint(
                    0, getHeight() - 100, new Color(0, 0, 0, 0),
                    0, getHeight(), BACKGROUND_COLOR
                );
                
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        gradientOverlay.setOpaque(false);
        
        // Welcome text overlay
        JLabel welcomeLabel = new JLabel("WELCOME TO THE FUTURE OF CINEMA");
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setForeground(TEXT_COLOR);
        welcomeLabel.setFont(new Font("Montserrat", Font.BOLD, 24));
        
        JPanel textOverlay = new JPanel(new BorderLayout());
        textOverlay.setOpaque(false);
        textOverlay.add(welcomeLabel, BorderLayout.CENTER);
        textOverlay.setBorder(new EmptyBorder(0, 0, 80, 0));
        
        backdropLabel.add(gradientOverlay, BorderLayout.CENTER);
        backdropLabel.add(textOverlay, BorderLayout.SOUTH);
        
        return backdropLabel;
    }
    
    private JButton createStyledButton(String text, int width, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw button background with rounded corners
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                
                // Draw accent line at bottom
                g2.setColor(ACCENT_COLOR);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width, height));
        button.setMinimumSize(new Dimension(width, height));
        
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(TEXT_COLOR);
        button.setFont(new Font("Montserrat", Font.BOLD, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(HOVER_COLOR);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_COLOR);
            }
        });
        
        return button;
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            new LogIn();
            // Optionally: this.dispose();
        } else if (e.getSource() == nowShowingButton) {
            new NowShowing();
            // Optionally: this.dispose();
        }
    }
    
    public static void main(String[] args) {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Set custom font for Swing components if available
            Font customFont = new Font("Montserrat", Font.PLAIN, 14);
            UIManager.put("Button.font", customFont);
            UIManager.put("Label.font", customFont);
            UIManager.put("TextField.font", customFont);
            UIManager.put("ComboBox.font", customFont);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch application
        SwingUtilities.invokeLater(() -> new Dashboard());
    }
}
package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LogIn extends JFrame implements ActionListener {
    // Constants for design
    private static final Color PRIMARY_COLOR = new Color(20, 20, 20);
    private static final Color ACCENT_COLOR = new Color(218, 165, 32);  // Gold
    private static final Color SECONDARY_COLOR = new Color(40, 40, 40);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color FIELD_BG = new Color(50, 50, 50);
    private static final Color FIELD_TEXT = new Color(220, 220, 220);
    private static final Font HEADER_FONT = new Font("Montserrat", Font.BOLD, 24);
    private static final Font LABEL_FONT = new Font("Montserrat", Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font("Montserrat", Font.BOLD, 14);
    private static final Font INPUT_FONT = new Font("Montserrat", Font.PLAIN, 14);
    private static final int BORDER_RADIUS = 10;

    private JTextField username;
    private JPasswordField password;
    private JButton loginButton, signupButton, showPasswordButton;
    private boolean isPasswordVisible = false;
    private int userId;

    LogIn() {
        setTitle("Uptown Tempur Cinema - Login");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        getContentPane().setBackground(PRIMARY_COLOR);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create gradient panel for background
        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                GradientPaint gp = new GradientPaint(0, 0, new Color(20, 20, 20), 
                                                    w, h, new Color(40, 40, 40, 220));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        gradientPanel.setLayout(null);
        gradientPanel.setBounds(0, 0, 800, 500);
        add(gradientPanel);

        // Left panel for logo and branding
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(null);
        leftPanel.setBounds(0, 0, 400, 500);
        leftPanel.setOpaque(false);
        gradientPanel.add(leftPanel);

        // Logo
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/utm_bg.jpg"));
        Image scaledLogo = logoIcon.getImage().getScaledInstance(300, 100, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
        logoLabel.setBounds(50, 100, 300, 100);
        leftPanel.add(logoLabel);

        // Tagline
        JLabel tagline = new JLabel("PREMIUM CINEMA EXPERIENCE");
        tagline.setFont(new Font("Montserrat", Font.BOLD, 16));
        tagline.setForeground(ACCENT_COLOR);
        tagline.setBounds(50, 220, 300, 30);
        leftPanel.add(tagline);

        // Right panel for login form
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(null);
        rightPanel.setBounds(400, 0, 400, 500);
        rightPanel.setBackground(new Color(30, 30, 30, 220));
        gradientPanel.add(rightPanel);

        // Login header
        JLabel loginHeader = new JLabel("Welcome Back");
        loginHeader.setFont(HEADER_FONT);
        loginHeader.setForeground(ACCENT_COLOR);
        loginHeader.setBounds(50, 80, 300, 40);
        rightPanel.add(loginHeader);

        // Username label and field
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setFont(LABEL_FONT);
        userLabel.setForeground(TEXT_COLOR);
        userLabel.setBounds(50, 150, 300, 20);
        rightPanel.add(userLabel);

        username = new JTextField();
        username.setBounds(50, 175, 300, 40);
        username.setFont(INPUT_FONT);
        username.setBackground(FIELD_BG);
        username.setForeground(FIELD_TEXT);
        username.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        username.setCaretColor(FIELD_TEXT);
        rightPanel.add(username);

        // Password label and field
        JLabel passLabel = new JLabel("PASSWORD");
        passLabel.setFont(LABEL_FONT);
        passLabel.setForeground(TEXT_COLOR);
        passLabel.setBounds(50, 230, 300, 20);
        rightPanel.add(passLabel);

        password = new JPasswordField();
        password.setBounds(50, 255, 260, 40);
        password.setFont(INPUT_FONT);
        password.setBackground(FIELD_BG);
        password.setForeground(FIELD_TEXT);
        password.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        password.setCaretColor(FIELD_TEXT);
        rightPanel.add(password);

        // Show password button
        showPasswordButton = new JButton();
        showPasswordButton.setBounds(310, 255, 40, 40);
        showPasswordButton.setBackground(FIELD_BG);
        showPasswordButton.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
        showPasswordButton.setFocusPainted(false);
        
        // Use eye icon for show/hide password
        ImageIcon closedEyeIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/closed_eye.png"));
        if (closedEyeIcon.getIconWidth() > 0) {
            Image scaledIcon = closedEyeIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            showPasswordButton.setIcon(new ImageIcon(scaledIcon));
        } else {
            // Fallback if icon not found
            showPasswordButton.setText("👁");
            showPasswordButton.setFont(new Font("Arial", Font.PLAIN, 16));
            showPasswordButton.setForeground(FIELD_TEXT);
        }
        
        showPasswordButton.addActionListener(e -> togglePasswordVisibility());
        rightPanel.add(showPasswordButton);

        // Login button with hover effect
        loginButton = new JButton("LOGIN");
        loginButton.setBounds(50, 320, 300, 45);
        loginButton.setFont(BUTTON_FONT);
        loginButton.setBackground(ACCENT_COLOR);
        loginButton.setForeground(PRIMARY_COLOR);
        loginButton.setBorder(null);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        loginButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(new Color(255, 215, 0)); // Brighter gold on hover
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(ACCENT_COLOR);
            }
        });
        
        loginButton.addActionListener(this);
        rightPanel.add(loginButton);

        // Signup link
        JLabel noAccLabel = new JLabel("Don't have an account?");
        noAccLabel.setFont(new Font("Montserrat", Font.PLAIN, 12));
        noAccLabel.setForeground(new Color(180, 180, 180));
        noAccLabel.setBounds(90, 380, 150, 30);
        rightPanel.add(noAccLabel);

        signupButton = new JButton("SIGN UP");
        signupButton.setBounds(230, 380, 120, 30);
        signupButton.setFont(new Font("Montserrat", Font.BOLD, 12));
        signupButton.setForeground(ACCENT_COLOR);
        signupButton.setBackground(null);
        signupButton.setBorder(null);
        signupButton.setContentAreaFilled(false);
        signupButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupButton.setFocusPainted(false);
        
        // Hover effect for signup
        signupButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                signupButton.setForeground(new Color(255, 215, 0)); // Brighter gold on hover
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                signupButton.setForeground(ACCENT_COLOR);
            }
        });
        
        signupButton.addActionListener(this);
        rightPanel.add(signupButton);

        setVisible(true);
    }

    private void togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;
        
        if (isPasswordVisible) {
            password.setEchoChar((char) 0); // Show password
            
            // Change icon to open eye
            ImageIcon openEyeIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/open_eye.png"));
            if (openEyeIcon.getIconWidth() > 0) {
                Image scaledIcon = openEyeIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                showPasswordButton.setIcon(new ImageIcon(scaledIcon));
            } else {
                showPasswordButton.setText("👁️");
            }
        } else {
            password.setEchoChar('•'); // Hide password with bullet character
            
            // Change icon to closed eye
            ImageIcon closedEyeIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/closed_eye.png"));
            if (closedEyeIcon.getIconWidth() > 0) {
                Image scaledIcon = closedEyeIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
                showPasswordButton.setIcon(new ImageIcon(scaledIcon));
            } else {
                showPasswordButton.setText("👁");
            }
        }
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == loginButton) {
            String user = username.getText();
            String pass = new String(password.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                showErrorMessage("Please enter both username and password.");
                return;
            }

            try {
                Database conn = new Database();

                // Check user credentials
                String query = "SELECT * FROM signup WHERE username = ? AND user_password = ?";
                PreparedStatement pst = conn.conn.prepareStatement(query);
                pst.setString(1, user);
                pst.setString(2, pass);

                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    userId = rs.getInt("id");
                    // Store the user ID properly
                    userId = rs.getInt("id");
                    System.out.println("This User ID: " + userId);
                    
                    dispose();
                    new MovieShowing(userId); // Open User Dashboard with correct user ID
                } else {
                    // Check admin credentials
                    String adminQuery = "SELECT * FROM admin_login WHERE admin_username = ? AND admin_password = ?";
                    PreparedStatement adminPst = conn.conn.prepareStatement(adminQuery);
                    adminPst.setString(1, user);
                    adminPst.setString(2, pass);

                    ResultSet adminRs = adminPst.executeQuery();
                    
                    if (adminRs.next()) {
                        dispose();
                        new Admin(); // Open Admin Dashboard
                    } else {
                        showErrorMessage("Invalid username or password.");
                    }

                    adminRs.close();
                    adminPst.close();
                }

                rs.close();
                pst.close();
                conn.conn.close();

            } catch (Exception e) {
                e.printStackTrace();
                showErrorMessage("Database connection error. Please try again.");
            }

        } else if (ae.getSource() == signupButton) {
            dispose();
            new SignUp();
        }
    }
    
    // Custom error message dialog
    private void showErrorMessage(String message) {
        JDialog errorDialog = new JDialog(this, "Error", true);
        errorDialog.setSize(350, 150);
        errorDialog.setLocationRelativeTo(this);
        errorDialog.setLayout(null);
        errorDialog.getContentPane().setBackground(SECONDARY_COLOR);
        
        JLabel errorIcon = new JLabel("!");
        errorIcon.setFont(new Font("Arial", Font.BOLD, 24));
        errorIcon.setForeground(new Color(255, 69, 0));
        errorIcon.setBounds(30, 30, 40, 40);
        errorDialog.add(errorIcon);
        
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Montserrat", Font.PLAIN, 14));
        messageLabel.setForeground(TEXT_COLOR);
        messageLabel.setBounds(80, 40, 250, 30);
        errorDialog.add(messageLabel);
        
        JButton okButton = new JButton("OK");
        okButton.setBounds(130, 80, 80, 30);
        okButton.setBackground(ACCENT_COLOR);
        okButton.setForeground(PRIMARY_COLOR);
        okButton.setFocusPainted(false);
        okButton.setBorder(null);
        okButton.addActionListener(e -> errorDialog.dispose());
        errorDialog.add(okButton);
        
        errorDialog.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new LogIn());
    }
}
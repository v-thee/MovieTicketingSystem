package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SignUp extends JFrame implements ActionListener {
    private JTextField tfname, tfusername, tfemail;
    private JPasswordField tfpassword, tfconfirmpassword;
    private JLabel warningLabel, passWarningLabel;
    private JButton signUpButton, backButton, refreshButton;
    
    // Color scheme - Black and Gold
    private Color primaryBlack = new Color(20, 20, 20);      // Dark black
    private Color secondaryBlack = new Color(40, 40, 40);    // Slightly lighter black
    private Color goldAccent = new Color(212, 175, 55);      // Rich gold
    private Color lightGold = new Color(245, 222, 179);      // Lighter gold/cream for contrast
    
    // Database details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    SignUp() {
        setTitle("Uptown Mall Cinemas");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(primaryBlack);
        setLayout(null); // Using absolute positioning to match your original design
        
        // Header with logo/banner
        JPanel headerPanel = new JPanel();
        headerPanel.setBounds(0, 0, 1000, 150);
        headerPanel.setBackground(primaryBlack);
        headerPanel.setLayout(null);
        
        // Adding a cinema header image or text logo
        JLabel headerTitle = new JLabel("UPTOWN MALL CINEMAS");
        headerTitle.setBounds(50, 50, 900, 60);
        headerTitle.setFont(new Font("Times New Roman", Font.BOLD, 36));
        headerTitle.setForeground(goldAccent);
        headerTitle.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(headerTitle);
        
        // Gold separator line
        JSeparator separator = new JSeparator();
        separator.setBounds(100, 135, 800, 2);
        separator.setForeground(goldAccent);
        separator.setBackground(goldAccent);
        headerPanel.add(separator);
        
        add(headerPanel);
        
        // Sign Up Label
        JLabel header = new JLabel("Sign Up to Uptown Mall");
        header.setBounds(50, 180, 500, 40);
        header.setFont(new Font("Times New Roman", Font.ITALIC, 30));
        header.setForeground(goldAccent);
        add(header);
        
        // Form elements with black and gold theme
        createFormElements();
        
        // Decorative elements - gold star or film reel image
        JLabel decorIcon = new JLabel("★");
        decorIcon.setBounds(900, 180, 40, 40);
        decorIcon.setFont(new Font("Serif", Font.BOLD, 36));
        decorIcon.setForeground(goldAccent);
        add(decorIcon);
        
        // Background film strip effect (simple representation)
        for (int i = 0; i < 10; i++) {
            JPanel filmStrip = new JPanel();
            filmStrip.setBounds(950, 150 + (i * 50), 20, 40);
            filmStrip.setBackground(goldAccent);
            add(filmStrip);
        }
        
        // Luxurious footer with copyright
        JPanel footerPanel = new JPanel();
        footerPanel.setBounds(0, 620, 1000, 40);
        footerPanel.setBackground(secondaryBlack);
        footerPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        JLabel footerText = new JLabel("© Uptown Mall Cinemas - The Ultimate Movie Experience");
        footerText.setForeground(lightGold);
        footerText.setFont(new Font("Times New Roman", Font.ITALIC, 14));
        footerPanel.add(footerText);
        
        add(footerPanel);
        
        setVisible(true);
    }
    
    private void createFormElements() {
        // Name field
        JLabel name = new JLabel("Full Name:");
        name.setBounds(50, 250, 120, 30);
        name.setFont(new Font("Times New Roman", Font.BOLD, 16));
        name.setForeground(goldAccent);
        add(name);
        
        tfname = new JTextField("Enter Name");
        tfname.setBounds(180, 250, 240, 30);
        tfname.setForeground(Color.GRAY);
        tfname.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        tfname.setBackground(secondaryBlack);
        tfname.setForeground(lightGold);
        tfname.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(goldAccent, 1),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        tfname.setCaretColor(lightGold);
        add(tfname);
        
        // Username field
        JLabel username = new JLabel("Username:");
        username.setBounds(50, 300, 120, 30);
        username.setFont(new Font("Times New Roman", Font.BOLD, 16));
        username.setForeground(goldAccent);
        add(username);
        
        tfusername = new JTextField("Select Username");
        tfusername.setBounds(180, 300, 240, 30);
        tfusername.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        tfusername.setBackground(secondaryBlack);
        tfusername.setForeground(lightGold);
        tfusername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(goldAccent, 1),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        tfusername.setCaretColor(lightGold);
        add(tfusername);
        
        warningLabel = new JLabel("");
        warningLabel.setBounds(180, 330, 400, 20);
        warningLabel.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        warningLabel.setForeground(new Color(255, 100, 100));
        add(warningLabel);
        
        // Email field
        JLabel email = new JLabel("Email:");
        email.setBounds(50, 360, 120, 30);
        email.setFont(new Font("Times New Roman", Font.BOLD, 16));
        email.setForeground(goldAccent);
        add(email);
        
        tfemail = new JTextField("Enter Email");
        tfemail.setBounds(180, 360, 240, 30);
        tfemail.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        tfemail.setBackground(secondaryBlack);
        tfemail.setForeground(lightGold);
        tfemail.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(goldAccent, 1),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        tfemail.setCaretColor(lightGold);
        add(tfemail);
        
        // Password field
        JLabel password = new JLabel("Password:");
        password.setBounds(50, 420, 120, 30);
        password.setFont(new Font("Times New Roman", Font.BOLD, 16));
        password.setForeground(goldAccent);
        add(password);
        
        tfpassword = new JPasswordField();
        tfpassword.setBounds(180, 420, 240, 30);
        tfpassword.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        tfpassword.setBackground(secondaryBlack);
        tfpassword.setForeground(lightGold);
        tfpassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(goldAccent, 1),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        tfpassword.setCaretColor(lightGold);
        add(tfpassword);
        
        // Confirm Password field
        JLabel confirmPassword = new JLabel("Confirm Password:");
        confirmPassword.setBounds(50, 470, 150, 30);
        confirmPassword.setFont(new Font("Times New Roman", Font.BOLD, 16));
        confirmPassword.setForeground(goldAccent);
        add(confirmPassword);
        
        tfconfirmpassword = new JPasswordField();
        tfconfirmpassword.setBounds(180, 470, 240, 30);
        tfconfirmpassword.setFont(new Font("Times New Roman", Font.PLAIN, 14));
        tfconfirmpassword.setBackground(secondaryBlack);
        tfconfirmpassword.setForeground(lightGold);
        tfconfirmpassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(goldAccent, 1),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        tfconfirmpassword.setCaretColor(lightGold);
        add(tfconfirmpassword);
        
        passWarningLabel = new JLabel("");
        passWarningLabel.setBounds(180, 500, 400, 20);
        passWarningLabel.setFont(new Font("Times New Roman", Font.ITALIC, 12));
        passWarningLabel.setForeground(new Color(255, 100, 100));
        add(passWarningLabel);
        
        // Buttons - styled with gold and black
        signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(180, 550, 120, 35);
        signUpButton.setBackground(goldAccent);
        signUpButton.setForeground(primaryBlack);
        signUpButton.setFont(new Font("Times New Roman", Font.BOLD, 14));
        signUpButton.setBorder(BorderFactory.createLineBorder(lightGold, 1));
        signUpButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signUpButton.setFocusPainted(false);
        add(signUpButton);
        
        backButton = new JButton("Back");
        backButton.setBounds(310, 550, 120, 35);
        backButton.setBackground(secondaryBlack);
        backButton.setForeground(goldAccent);
        backButton.setFont(new Font("Times New Roman", Font.BOLD, 14));
        backButton.setBorder(BorderFactory.createLineBorder(goldAccent, 1));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setFocusPainted(false);
        add(backButton);
        
        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(50, 550, 120, 35);
        refreshButton.setBackground(secondaryBlack);
        refreshButton.setForeground(goldAccent);
        refreshButton.setFont(new Font("Times New Roman", Font.BOLD, 14));
        refreshButton.setBorder(BorderFactory.createLineBorder(goldAccent, 1));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.setFocusPainted(false);
        add(refreshButton);
        
        // Add event listeners
        addFieldListeners();
        signUpButton.addActionListener(this);
        backButton.addActionListener(this);
        refreshButton.addActionListener(this);
    }
    
    private void addFieldListeners() {
        // Name field focus listener
        tfname.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tfname.getText().equals("Enter Name")) {
                    tfname.setText("");
                    tfname.setForeground(Color.WHITE);
                }
            }

            public void focusLost(FocusEvent e) {
                if (tfname.getText().isEmpty()) {
                    tfname.setText("Enter Name");
                    tfname.setForeground(lightGold);
                }
            }
        });

        // Username field focus listener and validation
        tfusername.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tfusername.getText().equals("Select Username")) {
                    tfusername.setText("");
                    tfusername.setForeground(Color.WHITE);
                }
            }

            public void focusLost(FocusEvent e) {
                if (tfusername.getText().isEmpty()) {
                    tfusername.setText("Select Username");
                    tfusername.setForeground(lightGold);
                }
            }
        });

        tfusername.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String input = tfusername.getText();
                if (!input.matches("[a-zA-Z0-9_.\\-]*")) {
                    warningLabel.setText("<html><i>You can only choose from letters A-Z/a-z, -, _, 1-0</i></html>");
                } else {
                    warningLabel.setText("");
                }
            }
        });

        // Email field focus listener
        tfemail.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tfemail.getText().equals("Enter Email")) {
                    tfemail.setText("");
                    tfemail.setForeground(Color.WHITE);
                }
            }

            public void focusLost(FocusEvent e) {
                if (tfemail.getText().isEmpty()) {
                    tfemail.setText("Enter Email");
                    tfemail.setForeground(lightGold);
                }
            }
        });

        // Password validation
        KeyAdapter passwordValidation = new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String pass = new String(tfpassword.getPassword());
                String confirm = new String(tfconfirmpassword.getPassword());

                if (!pass.isEmpty() && pass.length() < 6) {
                    passWarningLabel.setText("Password can't be short");
                } else if (!confirm.isEmpty() && !pass.equals(confirm)) {
                    passWarningLabel.setText("Password mismatch");
                } else {
                    passWarningLabel.setText("");
                }
            }
        };

        tfpassword.addKeyListener(passwordValidation);
        tfconfirmpassword.addKeyListener(passwordValidation);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == signUpButton) {
            String name = tfname.getText().trim();
            String username = tfusername.getText().trim();
            String email = tfemail.getText().trim();
            String password = new String(tfpassword.getPassword()).trim();
            String confirmPassword = new String(tfconfirmpassword.getPassword()).trim();

            boolean isEmpty = name.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()
                    || name.equals("Enter Name") || username.equals("Select Username") || email.equals("Enter Email");

            boolean usernameInvalid = !username.matches("[a-zA-Z0-9_.\\-]+");
            boolean passwordMismatch = !password.equals(confirmPassword);
            boolean passwordTooShort = password.length() < 6;

            if (isEmpty || usernameInvalid || passwordMismatch || passwordTooShort) {
                JOptionPane.showMessageDialog(null, "Error found! Check and try again.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Proceed to DB save
            try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                String query = "INSERT INTO signup (username, name, email, user_password) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pst = con.prepareStatement(query)) {
                    pst.setString(1, username);
                    pst.setString(2, name);
                    pst.setString(3, email);
                    pst.setString(4, password);
                    int rows = pst.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(null, "User registered successfully!");
                        setVisible(false);
                        new LogIn(); // Navigate to login screen
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database error occurred.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == backButton) {
            setVisible(false);
            new LogIn(); // Go back to login screen
        } else if (e.getSource() == refreshButton) {
            tfname.setText("Enter Name");
            tfname.setForeground(lightGold);
            tfusername.setText("Select Username");
            tfusername.setForeground(lightGold);
            tfemail.setText("Enter Email");
            tfemail.setForeground(lightGold);
            tfpassword.setText("");
            tfconfirmpassword.setText("");
            warningLabel.setText("");
            passWarningLabel.setText("");
        }
    }

    // Custom hover effects for buttons
    private void addButtonHoverEffects() {
        MouseAdapter buttonHover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                JButton button = (JButton) e.getSource();
                if (button == signUpButton) {
                    button.setBackground(new Color(242, 215, 95)); // Brighter gold
                } else {
                    button.setBackground(new Color(60, 60, 60)); // Slightly lighter black
                    button.setForeground(new Color(242, 215, 95)); // Brighter gold
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                JButton button = (JButton) e.getSource();
                if (button == signUpButton) {
                    button.setBackground(goldAccent);
                } else {
                    button.setBackground(secondaryBlack);
                    button.setForeground(goldAccent);
                }
            }
        };
        
        signUpButton.addMouseListener(buttonHover);
        backButton.addMouseListener(buttonHover);
        refreshButton.addMouseListener(buttonHover);
    }

    public static void main(String[] args) {
        try {
            // Set look and feel to system look and feel for better integration
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        new SignUp();
    }
}
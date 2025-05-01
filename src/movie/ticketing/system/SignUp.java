package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class SignUp extends JFrame implements ActionListener {
    private JTextField tfname, tfusername, tfemail;
    private JPasswordField tfpassword, tfconfirmpassword;
    private JLabel warningLabel, passWarningLabel;
    private JButton signUpButton, backButton, refreshButton;

    // Database details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem"; // change to your DB name
    private static final String DB_USER = "root"; // update if needed
    private static final String DB_PASSWORD = ""; // update if needed

    SignUp() {
        setTitle("Sign Up");
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ImageIcon headerImage = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/header.jpg"));
        Image scaledHeader = headerImage.getImage().getScaledInstance(1370, 150, Image.SCALE_SMOOTH);
        JLabel headerLabel = new JLabel(new ImageIcon(scaledHeader));
        headerLabel.setBounds(0, 0, 1370, 150);
        add(headerLabel);

        JLabel header = new JLabel("Sign Up to Uptown Mall!");
        header.setBounds(50, 200, 1000, 50);
        header.setFont(new Font("Times New Roman", Font.ITALIC, 30));
        add(header);

        JLabel name = new JLabel("Full Name:");
        name.setBounds(50, 250, 100, 30);
        name.setFont(new Font("Raleway", Font.BOLD, 16));
        add(name);

        tfname = new JTextField("Enter Name");
        tfname.setBounds(160, 250, 200, 30);
        tfname.setForeground(Color.GRAY);
        add(tfname);

        tfname.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tfname.getText().equals("Enter Name")) {
                    tfname.setText("");
                    tfname.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (tfname.getText().isEmpty()) {
                    tfname.setText("Enter Name");
                    tfname.setForeground(Color.GRAY);
                }
            }
        });

        JLabel username = new JLabel("Username:");
        username.setBounds(50, 290, 100, 30);
        username.setFont(new Font("Raleway", Font.BOLD, 16));
        add(username);

        tfusername = new JTextField("Select Username");
        tfusername.setBounds(160, 290, 200, 30);
        tfusername.setForeground(Color.GRAY);
        add(tfusername);

        warningLabel = new JLabel("");
        warningLabel.setBounds(135, 310, 800, 50);
        warningLabel.setFont(new Font("Raleway", Font.ITALIC, 10));
        warningLabel.setForeground(Color.RED);
        add(warningLabel);

        tfusername.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tfusername.getText().equals("Select Username")) {
                    tfusername.setText("");
                    tfusername.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (tfusername.getText().isEmpty()) {
                    tfusername.setText("Select Username");
                    tfusername.setForeground(Color.GRAY);
                }
            }
        });

        tfusername.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String input = tfusername.getText();
                if (!input.matches("[a-zA-Z0-9_.\\-]*")) {
                    warningLabel.setText("<html><i><font color='red'>You can only choose from letters A-Z/a-z, -, _, 1-0<br>Any characters aside from these aren't allowed</font></i></html>");
                } else {
                    warningLabel.setText("");
                }
            }
        });

        JLabel email = new JLabel("Email:");
        email.setBounds(50, 360, 100, 30);
        email.setFont(new Font("Raleway", Font.BOLD, 16));
        add(email);

        tfemail = new JTextField("Enter Email");
        tfemail.setBounds(160, 360, 200, 30);
        tfemail.setForeground(Color.GRAY);
        add(tfemail);

        tfemail.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tfemail.getText().equals("Enter Email")) {
                    tfemail.setText("");
                    tfemail.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (tfemail.getText().isEmpty()) {
                    tfemail.setText("Enter Email");
                    tfemail.setForeground(Color.GRAY);
                }
            }
        });

        JLabel password = new JLabel("Password:");
        password.setBounds(50, 430, 100, 30);
        password.setFont(new Font("Raleway", Font.BOLD, 16));
        add(password);

        tfpassword = new JPasswordField();
        tfpassword.setBounds(160, 430, 200, 30);
        add(tfpassword);

        JLabel confirmPassword = new JLabel("<html>Confirm<br>Password:</html>");
        confirmPassword.setBounds(50, 470, 150, 40);
        confirmPassword.setFont(new Font("Raleway", Font.BOLD, 16));
        add(confirmPassword);

        tfconfirmpassword = new JPasswordField();
        tfconfirmpassword.setBounds(160, 475, 200, 30);
        add(tfconfirmpassword);

        passWarningLabel = new JLabel("");
        passWarningLabel.setBounds(135, 500, 800, 50);
        passWarningLabel.setFont(new Font("Raleway", Font.ITALIC, 10));
        passWarningLabel.setForeground(Color.RED);
        add(passWarningLabel);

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

        signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(180, 550, 120, 30);
        signUpButton.setBackground(Color.BLACK);
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        add(signUpButton);

        backButton = new JButton("Back");
        backButton.setBounds(310, 550, 120, 30);
        backButton.setBackground(Color.BLACK);
        backButton.setForeground(Color.WHITE);
        backButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        add(backButton);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(50, 550, 120, 30);
        refreshButton.setBackground(Color.BLACK);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        add(refreshButton);

        signUpButton.addActionListener(this);
        backButton.addActionListener(this);
        refreshButton.addActionListener(this);

        setVisible(true);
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
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error occurred.", "Error", JOptionPane.ERROR_MESSAGE);
        }

    } else if (e.getSource() == backButton) {
        setVisible(false);
        new LogIn(); // or whatever your login class is
    } else if (e.getSource() == refreshButton) {
        tfname.setText("Enter Name");
        tfname.setForeground(Color.GRAY);
        tfusername.setText("Select Username");
        tfusername.setForeground(Color.GRAY);
        tfemail.setText("Enter Email");
        tfemail.setForeground(Color.GRAY);
        tfpassword.setText("");
        tfconfirmpassword.setText("");
        warningLabel.setText("");
        passWarningLabel.setText("");
    }
}



    public static void main(String[] args) {
        new SignUp();
    }
}

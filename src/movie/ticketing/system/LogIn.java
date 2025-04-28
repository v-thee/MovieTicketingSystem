package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LogIn extends JFrame implements ActionListener {

    JTextField username;
    JPasswordField password;
    JButton login, signup;
    JLabel showPasswordIcon; // Label for the show/hide password icon
    boolean isPasswordVisible = false; // Flag to track password visibility

    LogIn() {
        setTitle("Log In");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        getContentPane().setBackground(Color.WHITE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel user = new JLabel("Username");
        user.setBounds(40, 20, 100, 30);
        add(user);

        username = new JTextField();
        username.setBounds(150, 20, 150, 30);
        add(username);

        JLabel pass = new JLabel("Password");
        pass.setBounds(40, 70, 100, 30);
        add(pass);

        password = new JPasswordField();
        password.setBounds(150, 70, 150, 30);
        add(password);

        // Show/hide password icon (use actual image paths or change to correct path)
        showPasswordIcon = new JLabel(new ImageIcon("closed_eye.png")); // Default closed eye
        showPasswordIcon.setBounds(310, 70, 40, 40); // Increased size
        showPasswordIcon.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                System.out.println("Icon clicked"); // Debugging line
                togglePasswordVisibility(); // Toggle password visibility when clicked
            }
        });
        add(showPasswordIcon);
        revalidate();
        repaint();

        JLabel noAcc = new JLabel("No Account yet? Sign Up now!!");
        noAcc.setBounds(100, 170, 1500, 40);
        noAcc.setFont(new Font("Raleway", Font.ITALIC, 10));
        noAcc.setForeground(Color.GRAY);
        add(noAcc);

        login = new JButton("Log In");
        login.setBounds(40, 150, 120, 30);
        login.setBackground(Color.BLACK);
        login.setForeground(Color.WHITE);
        login.addActionListener(this);
        add(login);

        signup = new JButton("Sign Up");
        signup.setBounds(180, 150, 120, 30);
        signup.setBackground(Color.BLACK);
        signup.setForeground(Color.WHITE);
        signup.addActionListener(this);
        add(signup);

        setBounds(500, 200, 470, 300);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == login) {
            String user = username.getText();
            String pass = new String(password.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please enter both username and password.");
                return;
            }

            try {
                Database conn = new Database();

                // Now checking from signup table and admin_login table
                String query = "SELECT * FROM signup WHERE username = ? AND user_password = ?";
                PreparedStatement pst = conn.conn.prepareStatement(query);
                pst.setString(1, user);
                pst.setString(2, pass);

                ResultSet rs = pst.executeQuery();
                
                if (rs.next()) {
                    dispose();
                    new UserDashboard(); // Open User Dashboard
                } else {
                    // Check admin login table
                    String adminQuery = "SELECT * FROM admin_login WHERE admin_username = ? AND admin_password = ?";
                    PreparedStatement adminPst = conn.conn.prepareStatement(adminQuery);
                    adminPst.setString(1, user);
                    adminPst.setString(2, pass);

                    ResultSet adminRs = adminPst.executeQuery();
                    
                    if (adminRs.next()) {
                        dispose();
                        new Admin(); // Open Admin Dashboard
                    } else {
                        JOptionPane.showMessageDialog(null, "Wrong username/password: Please check and try again later.");
                    }

                    adminRs.close();
                    adminPst.close();
                }

                rs.close();
                pst.close();
                conn.conn.close();

            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if (ae.getSource() == signup) {
            dispose();
            new SignUp();
        }
    }

    // Toggle password visibility
    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            password.setEchoChar('*'); // Hide password (default)
            showPasswordIcon.setIcon(new ImageIcon("closed_eye.png")); // Update icon to closed eye
        } else {
            password.setEchoChar((char) 0); // Show password (empty echo character)
            showPasswordIcon.setIcon(new ImageIcon("open_eye.png")); // Update icon to open eye
        }
        isPasswordVisible = !isPasswordVisible; // Toggle the state
    }

    public static void main(String[] args) {
        new LogIn();
    }
}

package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LogIn extends JFrame implements ActionListener {

    JTextField username;
    JPasswordField password;
    JButton login, signup;

    LogIn() {
        setTitle("Log In");

        getContentPane().setBackground(Color.WHITE);
        //setSize(1000, 700);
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
        
        JLabel noAcc = new JLabel ("No Account yet? Sign Up now!!");
        noAcc.setBounds(100, 170, 1500, 40);
        noAcc.setFont(new Font("Raleway", Font.ITALIC, 10));
        noAcc.setForeground(Color.GRAY);
        add (noAcc);
        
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

            // Check if username or password is empty
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please enter both username and password.");
                return;
            }

            try {
                Database conn = new Database();

                // Use PreparedStatement for safety
                String query = "SELECT * FROM login WHERE username = ? AND password = ?";
                PreparedStatement pst = conn.conn.prepareStatement(query);
                pst.setString(1, user);
                pst.setString(2, pass);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    dispose();              // Close login window
                    new Dashboard();        // Open Dashboard
                } else {
                    JOptionPane.showMessageDialog(
                    null,
                    "Log In error! Incorrect username or password. Kindly check again!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                    );
                }


            } catch (Exception e) {
                e.printStackTrace();
            }

        } else if (ae.getSource() == signup) {
            new SignUp();
        }
    }

    public static void main(String[] args) {
        new LogIn();
    }
}

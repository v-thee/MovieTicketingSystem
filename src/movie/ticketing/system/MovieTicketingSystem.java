/*package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MovieTicketingSystem extends JFrame implements ActionListener {
    private JButton logInBttn, signUpBttn;
    private JLabel background;

    MovieTicketingSystem() {
        setTitle("Uptown Mall Cinema");
        setSize(1370, 735);
        setLocation(-2, 0);
        setLayout(null);

        // Load background image first
        ImageIcon bgImage = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/Front.jpg"));
        Image scaledImage = bgImage.getImage().getScaledInstance(1370, 735, Image.SCALE_SMOOTH);
        background = new JLabel(new ImageIcon(scaledImage));
        background.setBounds(0, 0, 1370, 735);
        background.setLayout(null);
        add(background);

        // Log In Button
        logInBttn = new JButton("Log In");
        logInBttn.setFocusPainted(false);
        logInBttn.setContentAreaFilled(false);
        logInBttn.setOpaque(true);
        logInBttn.setBackground(Color.decode("#8a7437"));
        logInBttn.setForeground(Color.WHITE);
        logInBttn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logInBttn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        logInBttn.setBounds(665, 410, 120, 40);
        logInBttn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logInBttn.addActionListener(this);

        // Log In Button Hover Effect
        logInBttn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logInBttn.setBackground(Color.decode("#7a6630")); // Darker khaki
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logInBttn.setBackground(Color.decode("#8a7437")); // Original
            }
        });

        // Sign Up Button
        signUpBttn = new JButton("Sign Up");
        signUpBttn.setFocusPainted(false);
        signUpBttn.setContentAreaFilled(false);
        signUpBttn.setOpaque(true);
        signUpBttn.setBackground(Color.decode("#6e6339"));
        signUpBttn.setForeground(Color.WHITE);
        signUpBttn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        signUpBttn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        signUpBttn.setBounds(665, 480, 120, 40);
        signUpBttn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signUpBttn.addActionListener(this);

        // Sign Up Button Hover Effect
        signUpBttn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                signUpBttn.setBackground(Color.decode("#a89858")); // Darker hover
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                signUpBttn.setBackground(Color.decode("#6e6339")); // Original
            }
        });

        // Add both buttons to the image background
        background.add(logInBttn);
        background.add(signUpBttn);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logInBttn) {
            // Open LogIn class when Log In button is pressed
            new LogIn();
            // Optionally close the current frame if desired
            // this.dispose();
        }
    }

    public static void main(String[] args) {
        new MovieTicketingSystem();
    }
}
*/
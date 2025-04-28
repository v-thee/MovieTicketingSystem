package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import movie.ticketing.system.LogIn;
import movie.ticketing.system.NowShowing;

public class Dashboard extends JFrame implements ActionListener {
    private JButton logInBttn, nowShowingBttn;
    private JLabel background;

    Dashboard() {
        setTitle("Uptown Mall Cinema");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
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
        logInBttn.setBounds(620, 410, 160, 40);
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
        nowShowingBttn = new JButton("View Movies");
        nowShowingBttn.setFocusPainted(false);
        nowShowingBttn.setContentAreaFilled(false);
        nowShowingBttn.setOpaque(true);
        nowShowingBttn.setBackground(Color.decode("#6e6339"));
        nowShowingBttn.setForeground(Color.WHITE);
        nowShowingBttn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nowShowingBttn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        nowShowingBttn.setBounds(620, 480, 160, 40);
        nowShowingBttn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nowShowingBttn.addActionListener(this);

        // Sign Up Button Hover Effect
        nowShowingBttn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                nowShowingBttn.setBackground(Color.decode("#a89858")); // Darker hover
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                nowShowingBttn.setBackground(Color.decode("#6e6339")); // Original
            }
        });

        // Add both buttons to the image background
        background.add(logInBttn);
        background.add(nowShowingBttn);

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
        else if (e.getSource() == nowShowingBttn){
            new NowShowing();
        }
        
    }

    public static void main(String[] args) {
        new Dashboard();
    }
}

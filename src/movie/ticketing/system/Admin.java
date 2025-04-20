package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Admin extends JFrame {
    private JButton addMovie;
    private JLabel background;

    Admin() {
        setTitle("Uptown Mall BGC Cinema");
        setSize(1370, 735);
        setLocation(-2, 0);
        setLayout(null);
        
        ImageIcon bgImage = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/uptownmall_bg.jpg"));
        Image scaledImage = bgImage.getImage().getScaledInstance(1370, 735, Image.SCALE_SMOOTH);
        background = new JLabel(new ImageIcon(scaledImage));
        background.setBounds(0, 0, 1370, 735);
        background.setLayout(null);
        add(background);
        
        // Set the window to be visible
        setVisible(true);

        // Set default close operation
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public static void main(String[] args) {
        new Admin();
    }
}

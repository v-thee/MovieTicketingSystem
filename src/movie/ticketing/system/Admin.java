package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;

public class Admin extends JFrame {
    private JButton nowShowing, viewCinema, viewPayments, transactions, dataAnalytics, back;
    private JLabel background;

    Admin() {
        setTitle("Uptown Mall BGC Cinema");
        setSize(1370, 735);
        setLocation(-2, 0);
        setLayout(null);

        // Background setup
        ImageIcon bgImage = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/uptownmall_bg.jpg"));
        Image scaledImage = bgImage.getImage().getScaledInstance(1370, 700, Image.SCALE_SMOOTH);
        background = new JLabel(new ImageIcon(scaledImage));
        background.setBounds(0, 0, 1370, 735);
        background.setLayout(null);
        add(background);

        // Banner panel at the top
        JPanel banner = new JPanel();
        banner.setLayout(null);
        banner.setBackground(Color.WHITE);
        banner.setBounds(0, 0, 1370, 130);
        background.add(banner);

        // Header label inside banner
        JLabel header = new JLabel("Welcome Admin!");
        header.setBounds(30, 10, 500, 40);
        header.setFont(new Font("Raleway", Font.ITALIC, 35));
        header.setForeground(Color.BLACK);
        banner.add(header);

        // Now Showing button
        nowShowing = new JButton("Now Showing");
        nowShowing.setBounds(30, 60, 150, 40);
        nowShowing.setBackground(Color.BLACK);
        nowShowing.setForeground(Color.WHITE);
        banner.add(nowShowing);

        // View Cinema button
        viewCinema = new JButton("View Cinema");
        viewCinema.setBounds(200, 60, 150, 40);
        viewCinema.setBackground(Color.BLACK);
        viewCinema.setForeground(Color.WHITE);
        banner.add(viewCinema);

        // View Payments button
        viewPayments = new JButton("View Payments");
        viewPayments.setBounds(370, 60, 150, 40);
        viewPayments.setBackground(Color.BLACK);
        viewPayments.setForeground(Color.WHITE);
        banner.add(viewPayments);

        // Transactions button
        transactions = new JButton("Transactions");
        transactions.setBounds(540, 60, 150, 40);
        transactions.setBackground(Color.BLACK);
        transactions.setForeground(Color.WHITE);
        banner.add(transactions);

        // Data Analytics button
        dataAnalytics = new JButton("Data Analytics");
        dataAnalytics.setBounds(710, 60, 150, 40);
        dataAnalytics.setBackground(Color.BLACK);
        dataAnalytics.setForeground(Color.WHITE);
        banner.add(dataAnalytics);

        // Back button
        back = new JButton("Back");
        back.setBounds(880, 60, 150, 40);
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        banner.add(back);

        // Final setup
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public static void main(String[] args) {
        new Admin();
    }
}

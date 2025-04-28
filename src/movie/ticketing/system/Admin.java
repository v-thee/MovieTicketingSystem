package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Admin extends JFrame implements ActionListener {
    private JButton nowShowing, viewCinema, manageMovies, viewPayments, transactions, dataAnalytics, back;
    private JLabel background;
    private JFrame previousFrame;

    public Admin() {
        setTitle("Uptown Mall BGC Cinema");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1370, 735);
        setLocation(-2, 0);
        setLayout(null);

        ImageIcon bgImage = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/uptownmall_bg.jpg"));
        Image scaledImage = bgImage.getImage().getScaledInstance(1370, 700, Image.SCALE_SMOOTH);
        background = new JLabel(new ImageIcon(scaledImage));
        background.setBounds(0, 0, 1370, 735);
        background.setLayout(null);
        add(background);

        JPanel banner = new JPanel();
        banner.setLayout(null);
        banner.setBackground(Color.WHITE);
        banner.setBounds(0, 0, 1370, 130);
        background.add(banner);

        JLabel header = new JLabel("Welcome Admin!");
        header.setBounds(30, 10, 500, 40);
        header.setFont(new Font("Raleway", Font.ITALIC, 35));
        header.setForeground(Color.BLACK);
        banner.add(header);

        nowShowing = new JButton("Now Showing");
        nowShowing.setBounds(30, 60, 150, 40);
        nowShowing.setBackground(Color.BLACK);
        nowShowing.setForeground(Color.WHITE);
        nowShowing.addActionListener(this);
        banner.add(nowShowing);

        // Added "Manage Movies" button next to "Now Showing"
        manageMovies = new JButton("Manage Movies");
        manageMovies.setBounds(200, 60, 150, 40);  // Adjusted coordinates to place it next to "Now Showing"
        manageMovies.setBackground(Color.BLACK);
        manageMovies.setForeground(Color.WHITE);
        manageMovies.addActionListener(this);
        banner.add(manageMovies);

        viewCinema = new JButton("View Cinema");
        viewCinema.setBounds(370, 60, 150, 40);
        viewCinema.setBackground(Color.BLACK);
        viewCinema.setForeground(Color.WHITE);
        viewCinema.addActionListener(this);
        banner.add(viewCinema);

        viewPayments = new JButton("View Payments");
        viewPayments.setBounds(540, 60, 150, 40);
        viewPayments.setBackground(Color.BLACK);
        viewPayments.setForeground(Color.WHITE);
        viewPayments.addActionListener(this);
        banner.add(viewPayments);

        transactions = new JButton("Transactions");
        transactions.setBounds(710, 60, 150, 40);
        transactions.setBackground(Color.BLACK);
        transactions.setForeground(Color.WHITE);
        transactions.addActionListener(this);
        banner.add(transactions);

        dataAnalytics = new JButton("Data Analytics");
        dataAnalytics.setBounds(880, 60, 150, 40);
        dataAnalytics.setBackground(Color.BLACK);
        dataAnalytics.setForeground(Color.WHITE);
        dataAnalytics.addActionListener(this);
        banner.add(dataAnalytics);

        back = new JButton("Back");
        back.setBounds(1050, 60, 150, 40);
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        back.addActionListener(this);
        banner.add(back);

        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == nowShowing) {
            new MovieShowing();
        } else if (e.getSource() == viewCinema) {
            new CinemaSeatPlan();
        } else if (e.getSource() == manageMovies) {
            // Open the AddMovies class when "Manage Movies" is clicked
            new AddMovies();
        } else if (e.getSource() == viewPayments) {
            new PaymentStatus();
        } else if (e.getSource() == transactions) {
            new Transactions();
        } else if (e.getSource() == dataAnalytics) {
            new DataAnalytics();
        } else if (e.getSource() == back) {
            setVisible(false);
            new LogIn();
        }
    }

    public static void main(String[] args) {
        new Admin();
    }
}
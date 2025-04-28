package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UserDashboard extends JFrame {
    private JButton Notification;
    private JLabel background;
    
    UserDashboard(){
        setTitle("Movies");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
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

        JLabel header = new JLabel("Welcome!");
        header.setBounds(30, 10, 500, 40);
        header.setFont(new Font("Raleway", Font.ITALIC, 35));
        header.setForeground(Color.BLACK);
        banner.add(header);

        /*nowShowing = new JButton("Now Showing");
        nowShowing.setBounds(30, 60, 150, 40);
        nowShowing.setBackground(Color.BLACK);
        nowShowing.setForeground(Color.WHITE);
        nowShowing.addActionListener(this);
        banner.add(nowShowing);

        viewCinema = new JButton("View Cinema");
        viewCinema.setBounds(200, 60, 150, 40);
        viewCinema.setBackground(Color.BLACK);
        viewCinema.setForeground(Color.WHITE);
        viewCinema.addActionListener(this);
        banner.add(viewCinema);

        viewPayments = new JButton("View Payments");
        viewPayments.setBounds(370, 60, 150, 40);
        viewPayments.setBackground(Color.BLACK);
        viewPayments.setForeground(Color.WHITE);
        viewPayments.addActionListener(this);
        banner.add(viewPayments);

        transactions = new JButton("Transactions");
        transactions.setBounds(540, 60, 150, 40);
        transactions.setBackground(Color.BLACK);
        transactions.setForeground(Color.WHITE);
        transactions.addActionListener(this);
        banner.add(transactions);

        dataAnalytics = new JButton("Data Analytics");
        dataAnalytics.setBounds(710, 60, 150, 40);
        dataAnalytics.setBackground(Color.BLACK);
        dataAnalytics.setForeground(Color.WHITE);
        dataAnalytics.addActionListener(this);
        banner.add(dataAnalytics);

        back = new JButton("Back");
        back.setBounds(880, 60, 150, 40);
        back.setBackground(Color.BLACK);
        back.setForeground(Color.WHITE);
        back.addActionListener(this);
        banner.add(back);*/

        setVisible(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
    public static void main(String[] args) {
        new UserDashboard();
    }
    
}

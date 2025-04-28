package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;

public class DataAnalytics extends JFrame {
    DataAnalytics(){
        setTitle("Data Analytics");
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setVisible(true);
    }
    public static void main(String[] args) {
        new DataAnalytics();
    }
    
}

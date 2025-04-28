package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;

public class PaymentStatus extends JFrame{
    
    PaymentStatus(){
        setTitle("Payment Status");
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setVisible(true);
    }
    public static void main(String[] args) {
        new PaymentStatus();
    }
}

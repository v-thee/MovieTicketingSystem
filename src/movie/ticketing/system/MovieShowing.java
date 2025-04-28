package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;

public class MovieShowing extends JFrame {
    MovieShowing(){
        setTitle("Movies");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        
        setVisible(true);
    }
    public static void main(String[] args) {
        new MovieShowing();
    }
    
}

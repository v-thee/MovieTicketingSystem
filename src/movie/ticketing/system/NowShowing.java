package movie.ticketing.system;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class NowShowing extends JFrame {

    public NowShowing() {
        setTitle("Now Showing");
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(NowShowing::new);
    }
}

package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SignUp extends JFrame{
    private JLabel header, lblName;
    private JTextField tfname;
    
    SignUp(){
        setTitle("Sign Up");
         setSize(1370, 735);
        setLocation(-2, 0);
        setLayout(null);
        
        JLabel user = new JLabel("Full Name");
        user.setBounds(40, 50, 100, 30);
        add(user);

        tfname = new JTextField();
        tfname.setBounds(150, 50, 200, 30);
        add(tfname);
        
        // Set the window to be visible
        setVisible(true);

        // Set default close operation
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

        public static void main(String[] args) {
            new SignUp();
        }
}
   

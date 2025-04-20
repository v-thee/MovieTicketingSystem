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

        // Load background image
        ImageIcon bgIcon = new ImageIcon("src/movie/ticketing/system/icons/nowshowing_bg.jpg"); // your image path
        Image bgImage = bgIcon.getImage();

        // This is the panel that will scroll, with background drawn in it
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                g2d.setColor(new Color(255, 255, 255, 80)); // optional white overlay
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        contentPanel.setLayout(new BorderLayout());

        // Header
        JLabel headerLabel = new JLabel("Now Showing", JLabel.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 30));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        contentPanel.add(headerLabel, BorderLayout.NORTH);

        // Movie Grid Panel
        JPanel movieGridPanel = new JPanel();
        movieGridPanel.setOpaque(false);
        movieGridPanel.setLayout(new GridLayout(0, 3, 20, 20));

        String[] imagePaths = {
            "src/movie/ticketing/system/icons/movie_meangirls.jpg",
            "src/movie/ticketing/system/icons/movie_legallyblonde1.jpg",
            "src/movie/ticketing/system/icons/movie_13goingon30.jpg",
            "src/movie/ticketing/system/icons/movie_thedevilwearsprada.jpg",
            "src/movie/ticketing/system/icons/movie_clueless.jpg",
            "src/movie/ticketing/system/icons/movie_20thcenturygirl.jpg",
            "src/movie/ticketing/system/icons/movie_meangirls.jpg",
            "src/movie/ticketing/system/icons/movie_legallyblonde1.jpg",
            "src/movie/ticketing/system/icons/movie_13goingon30.jpg"
        };

        String[] movieTitles = {
            "Mean Girls", "Legally Blonde", "13 Going On 30",
            "The Devil Wears Prada", "Clueless", "20TH Century Girl",
            "Mean Girls", "Legally Blonde", "13 Going On 30"
        };

        for (int i = 0; i < imagePaths.length; i++) {
            JPanel moviePanel = new JPanel(new BorderLayout());
            moviePanel.setOpaque(false);

            ImageIcon icon = new ImageIcon(imagePaths[i]);
            Image image = icon.getImage().getScaledInstance(200, 250, Image.SCALE_SMOOTH);
            JLabel imageLabel = new JLabel(new ImageIcon(image));
            imageLabel.setHorizontalAlignment(JLabel.CENTER);

            JLabel titleLabel = new JLabel(movieTitles[i], JLabel.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

            moviePanel.add(imageLabel, BorderLayout.CENTER);
            moviePanel.add(titleLabel, BorderLayout.SOUTH);
            movieGridPanel.add(moviePanel);
        }

        // Force grid to be tall enough to scroll
        movieGridPanel.setPreferredSize(new Dimension(1200, 1200));

        JScrollPane scrollPane = new JScrollPane(movieGridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUI(new StyledScrollBarUI());
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, Integer.MAX_VALUE));

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // Wrap contentPanel in another scrollable viewport
        JScrollPane mainScrollPane = new JScrollPane(contentPanel);
        mainScrollPane.setOpaque(false);
        mainScrollPane.getViewport().setOpaque(false);
        mainScrollPane.setBorder(null);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScrollPane.getVerticalScrollBar().setUI(new StyledScrollBarUI());
        mainScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, Integer.MAX_VALUE));

        setContentPane(mainScrollPane);
        setVisible(true);
    }

    // Custom ScrollBar UI class
    static class StyledScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(80, 80, 80, 180);   // Darker thumb
            //trackColor = new Color(255, 255, 255, 50); // Light transparent track
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 10, 10);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(trackColor);
            g2.fillRoundRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height, 10, 10);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(NowShowing::new);
    }
}

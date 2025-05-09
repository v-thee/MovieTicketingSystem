package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MovieShowing extends JFrame {
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    
    // UI Components
    private JPanel contentPane, moviesGridPanel;
    private JScrollPane scrollPane;
    private JLabel headerLabel, welcomeLabel;
    private List<Movie> movies = new ArrayList<>();
    private JTextField searchField;
    private JComboBox<String> genreFilter;
    private String currentUsername;
    private int userId;          // To store the current user's ID
    private int selectedMovieId;
    
    // Colors for the luxury theme
    private final Color BG_COLOR = new Color(18, 18, 18);        // Deep black
    private final Color ACCENT_COLOR = new Color(212, 175, 55);  // Gold
    private final Color TEXT_COLOR = new Color(240, 240, 240);   // Off-white
    private final Color CARD_COLOR = new Color(30, 30, 30);      // Dark gray
    private final Color HIGHLIGHT_COLOR = new Color(45, 45, 45); // Light gray for hover
    
    static {
        try {
            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Error loading MySQL JDBC driver: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public MovieShowing(int userId) {
        this.userId = userId;
        initComponents();
        // Get the current logged-in username
        getCurrentUsername();
        getUsernameById();
        
        setTitle("Uptown Tempur Cinema - Now Showing");
        try {
            Image iconImage = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg"));
            if (iconImage != null) {
                setIconImage(iconImage);
            }
        } catch (Exception e) {
            // Continue without setting an icon
            System.out.println("Could not load application icon: " + e.getMessage());
        }
        setSize(1370, 735);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Initialize components
        initComponents();
        
        // Load movies from database
        loadMoviesFromDatabase();
        
        // Display movies in the grid
        displayMovies();
        
        setVisible(true);
    }
    
    private void getCurrentUsername() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "")) {
            // Get the currently logged-in user from the database
            // This approach assumes you're storing the current session somewhere
            String query = "SELECT * FROM current_session ORDER BY login_time DESC LIMIT 1";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                if (rs.next()) {
                    currentUsername = rs.getString("username");
                    System.out.println("User ID: " + userId);
                    
                    // Get the user ID for the current user
                    String userIdQuery = "SELECT id FROM signup WHERE username = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(userIdQuery)) {
                        pstmt.setString(1, currentUsername);
                        ResultSet userRs = pstmt.executeQuery();
                        if (userRs.next()) {
                            userId = userRs.getInt("id");
                            System.out.println("Movie Showing User ID: " + userId);
                        }
                    }
                } else {
                    // Fallback to the older approach if no session table exists
                    query = "SELECT id, username FROM signup ORDER BY id DESC LIMIT 1";
                    try (Statement fallbackStmt = conn.createStatement();
                         ResultSet fallbackRs = fallbackStmt.executeQuery(query)) {
                        if (fallbackRs.next()) {
                            currentUsername = fallbackRs.getString("username");
                            userId = fallbackRs.getInt("id");
                            System.out.println("Movie Showing (2) User ID: " + userId);
                        } else {
                            currentUsername = "Guest"; // Fallback if no users exist
                            userId = 0;
                        }
                    }
                }
            } catch (SQLException e) {
                
                ////////////////////////////HERE
                ////////////////////////////hERE
                ///////////////////////////HERE
                // If first query fails (perhaps table doesn't exist), try the fallback
                query = "SELECT id, username FROM signup ORDER BY id DESC LIMIT 1";
                try (Statement fallbackStmt = conn.createStatement();
                     ResultSet fallbackRs = fallbackStmt.executeQuery(query)) {
                    if (fallbackRs.next()) {
                        currentUsername = fallbackRs.getString("username");
                        userId = fallbackRs.getInt("id");
                        System.out.println("User ID 3: " + userId);
                    } else {
                        currentUsername = "Guest"; // Fallback if no users exist
                        userId = 0;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            currentUsername = "Guest"; // Fallback if database access fails
            userId = 0;
            JOptionPane.showMessageDialog(this, 
                "Error retrieving user data: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
        private void getUsernameById() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "")) {
            String query = "SELECT username FROM signup WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    currentUsername = rs.getString("username");
                    System.out.println("Found username for User ID: " + userId);
                } else {
                    currentUsername = "Guest"; // Fallback if user ID doesn't exist
                    System.out.println("No username found for User ID: " + userId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            currentUsername = "Guest"; // Fallback if database access fails
            JOptionPane.showMessageDialog(this, 
                "Error retrieving user data: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JLabel createTextLogo() {
        JLabel textLogo = new JLabel("UPTOWN CINEMA");
        textLogo.setFont(new Font("Poppins", Font.BOLD, 16));
        textLogo.setForeground(ACCENT_COLOR);
        textLogo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        return textLogo;
    }
    
    private void initComponents() {
        // Set up main content pane with BorderLayout
        contentPane = new JPanel(new BorderLayout(15, 15));
        contentPane.setBackground(BG_COLOR);
        contentPane.setBorder(new EmptyBorder(20, 25, 25, 25));
        setContentPane(contentPane);
        
        // Header Panel with Logo and Title
        JPanel headerPanel = createHeaderPanel();
        contentPane.add(headerPanel, BorderLayout.NORTH);
        
        // Create main panel to hold search and movies grid
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(BG_COLOR);
        contentPane.add(mainPanel, BorderLayout.CENTER);
        
        // Create search and filter panel
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.NORTH);
        
        // Create scrollable grid for movies
        moviesGridPanel = new JPanel();
        moviesGridPanel.setLayout(new GridLayout(0, 4, 20, 20)); // 4 columns, adjustable rows
        moviesGridPanel.setBackground(BG_COLOR);
        
        scrollPane = new JScrollPane(moviesGridPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Smoother scrolling
        scrollPane.setBackground(BG_COLOR);
        
        // Add scrollPane to mainPanel instead of directly to contentPane
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Adjust component sizes
        headerPanel.setPreferredSize(new Dimension(getWidth(), 100));
        searchPanel.setPreferredSize(new Dimension(getWidth(), 60));
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        // Logo on the left - create a text-based logo if image is not available
        JLabel logoLabel;
        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/utm_bg.jpg"));
            if (logoIcon.getIconWidth() <= 0) {
                // Create text-based logo
                logoLabel = createTextLogo();
            } else {
                Image scaledLogo = logoIcon.getImage().getScaledInstance(180, 60, Image.SCALE_SMOOTH);
                logoLabel = new JLabel(new ImageIcon(scaledLogo));
            }
        } catch (Exception e) {
            logoLabel = createTextLogo();
        }
        logoLabel.setBorder(new EmptyBorder(0, 0, 0, 20));
        
        // Welcome user label to the right of the logo
        welcomeLabel = new JLabel("Welcome, " + currentUsername);
        welcomeLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        welcomeLabel.setForeground(ACCENT_COLOR);
        
        // Create panel to hold logo and welcome label
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setBackground(BG_COLOR);
        leftPanel.add(logoLabel);
        leftPanel.add(welcomeLabel);
        
        // Title in the center
        headerLabel = new JLabel("NOW SHOWING");
        headerLabel.setFont(new Font("Poppins", Font.BOLD, 30));
        headerLabel.setForeground(ACCENT_COLOR);
        headerLabel.setHorizontalAlignment(JLabel.CENTER);
        
        // Add logout button on the right with improved styling
        JButton logoutButton = createStyledButton("Log Out", 14);
        logoutButton.addActionListener(e -> {
            // Close current frame and open login frame
            dispose();
            new LogIn().setVisible(true);
        });
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(BG_COLOR);
        rightPanel.add(logoutButton);
        
        // Add components to the header panel
        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    // Helper method to create styled buttons
    private JButton createStyledButton(String text, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font("Poppins", Font.BOLD, fontSize));
        button.setBackground(ACCENT_COLOR);
        button.setForeground(BG_COLOR);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR.darker(), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_COLOR.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT_COLOR);
            }
        });
        
        return button;
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        searchPanel.setBackground(BG_COLOR);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        // Search field with improved styling
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        searchLabel.setForeground(TEXT_COLOR);
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Poppins", Font.PLAIN, 16));
        searchField.setBackground(CARD_COLOR);
        searchField.setForeground(TEXT_COLOR);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterMovies();
            }
        });
        
        // Genre filter dropdown with improved styling
        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        genreLabel.setForeground(TEXT_COLOR);
        
        String[] genres = {"All Genres", "Action", "Adventure", "Comedy", "Drama", "Horror", "Romance", "Science Fiction", "Thriller"};
        genreFilter = new JComboBox<>(genres);
        genreFilter.setFont(new Font("Poppins", Font.PLAIN, 16));
        genreFilter.setBackground(CARD_COLOR);
        genreFilter.setForeground(TEXT_COLOR);
        genreFilter.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        // Custom renderer for the dropdown
        genreFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                if (isSelected) {
                    setBackground(ACCENT_COLOR);
                    setForeground(BG_COLOR);
                } else {
                    setBackground(CARD_COLOR);
                    setForeground(TEXT_COLOR);
                }
                return this;
            }
        });
        
        // Set preferred size for the dropdown
        genreFilter.setPreferredSize(new Dimension(200, 40));
        genreFilter.addActionListener(e -> filterMovies());
        
        // Add components to search panel
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(genreLabel);
        searchPanel.add(genreFilter);
        
        return searchPanel;
    }
    
    private void loadMoviesFromDatabase() {
        movies.clear();
        String query = "SELECT * FROM movies";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int movieId = rs.getInt("movie_id");
                String title = rs.getString("title");
                String description = rs.getString("description");
                String ageRating = rs.getString("age_rating");
                String genre = rs.getString("genre");
                String duration = rs.getString("duration");
                String cinemaRoom = rs.getString("cinema_room");
                
                // Get schedules for this movie
                String schedules = getSchedulesForMovie(conn, movieId);
                
                // Get poster from database
                ImageIcon poster = null;
                Blob posterBlob = rs.getBlob("poster");
                if (posterBlob != null) {
                    try {
                        // Read blob data into byte array
                        byte[] imageData = posterBlob.getBytes(1, (int) posterBlob.length());
                        
                        // Create ImageIcon from byte array
                        poster = new ImageIcon(imageData);
                        
                        // Scale the image if needed
                        Image image = poster.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
                        poster = new ImageIcon(image);
                    } catch (SQLException e) {
                        System.err.println("Error reading poster for movie: " + title);
                        e.printStackTrace();
                    }
                }
                
                // If no poster in database, try resources or create placeholder
                if (poster == null || poster.getIconWidth() <= 0) {
                    // Try to load from resources
                    String posterPath = "/movie/ticketing/system/posters/" + title.toLowerCase().replace(" ", "_") + ".jpg";
                    try {
                        poster = new ImageIcon(getClass().getResource(posterPath));
                        if (poster != null) {
                            Image image = poster.getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH);
                            poster = new ImageIcon(image);
                        }
                    } catch (Exception e) {
                        System.out.println("Couldn't load poster from resources: " + posterPath);
                    }
                    
                    // If still no poster, create placeholder
                    if (poster == null || poster.getIconWidth() <= 0) {
                        poster = createPlaceholderImage();
                    }
                }
                
                Movie movie = new Movie(movieId, title, description, ageRating, genre, duration, schedules, cinemaRoom, poster, "");
                movies.add(movie);
            }
            
            System.out.println("Loaded " + movies.size() + " movies from database");
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading movies: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private String getSchedulesForMovie(Connection conn, int movie_id) {
        StringBuilder schedulesBuilder = new StringBuilder();
        String query = "SELECT showtime FROM schedules WHERE movie_id = ? ORDER BY showtime ASC";

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, movie_id);
            ResultSet rs = pstmt.executeQuery();

            SimpleDateFormat displayFormat = new SimpleDateFormat("MM/dd/yyyy h:mm a");

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("showtime");
                String formattedDate = displayFormat.format(ts);
                schedulesBuilder.append(formattedDate).append("\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return schedulesBuilder.toString();
    }
    
    private ImageIcon createPlaceholderImage() {
        // Create a simple colored rectangle as a poster placeholder
        BufferedImage bufferedImage = new BufferedImage(200, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = bufferedImage.createGraphics();
        
        // Fill with a gradient background
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(40, 40, 40), 
            0, 300, new Color(20, 20, 20)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, 200, 300);
        
        // Add a border
        g2d.setColor(ACCENT_COLOR);
        g2d.drawRect(0, 0, 199, 299);
        
        // Add "No Image" text
        g2d.setColor(TEXT_COLOR);
        g2d.setFont(new Font("Poppins", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        String text = "No Image";
        int textWidth = fm.stringWidth(text);
        g2d.drawString(text, (200 - textWidth) / 2, 150);
        
        g2d.dispose();
        return new ImageIcon(bufferedImage);
    }
    
    private void displayMovies() {
        moviesGridPanel.removeAll();
        
        if (movies.isEmpty()) {
            JLabel noMoviesLabel = new JLabel("No movies available at this time");
            noMoviesLabel.setFont(new Font("Poppins", Font.BOLD, 18));
            noMoviesLabel.setForeground(TEXT_COLOR);
            noMoviesLabel.setHorizontalAlignment(JLabel.CENTER);
            moviesGridPanel.add(noMoviesLabel);
        } else {
            for (Movie movie : movies) {
                JPanel movieCard = createMovieCard(movie);
                moviesGridPanel.add(movieCard);
            }
        }
        
        moviesGridPanel.revalidate();
        moviesGridPanel.repaint();
    }
    
    private JPanel createMovieCard(Movie movie) {
        // Main card panel with box layout (vertical)
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1, true));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect for the card
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(HIGHLIGHT_COLOR);
                card.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 2, true));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_COLOR);
                card.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1, true));
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                showMovieDetails(movie);
            }
        });
        
        // Poster label - Scale the image to fit
        JLabel posterLabel = new JLabel();
        posterLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Scale poster image
        ImageIcon poster = movie.getPoster();
        Image img = poster.getImage().getScaledInstance(200, 280, Image.SCALE_SMOOTH);
        posterLabel.setIcon(new ImageIcon(img));
        posterLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        
        // Title label with improved styling
        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Genre label with improved styling
        JLabel genreLabel = new JLabel(movie.getGenres());
        genreLabel.setFont(new Font("Poppins", Font.ITALIC, 12));
        genreLabel.setForeground(ACCENT_COLOR);
        genreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add components to card
        card.add(posterLabel);
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5))); // Spacing
        card.add(genreLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10))); // Bottom spacing
        
        return card;
    }
    
    private void showMovieDetails(Movie movie) {
        // Create a new JFrame for movie details
        JFrame detailsFrame = new JFrame("Movie Details - " + movie.getTitle());
        detailsFrame.setSize(900, 600);
        detailsFrame.setLocationRelativeTo(this);
        detailsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        detailsFrame.setIconImage(getIconImage());
        
        // Main panel with dark theme
        JPanel mainPanel = new JPanel(new BorderLayout(20, 0));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Left panel for poster
        JPanel posterPanel = new JPanel(new BorderLayout());
        posterPanel.setBackground(BG_COLOR);
        
        // Scale poster to larger size for detail view
        JLabel posterLabel = new JLabel();
        ImageIcon poster = movie.getPoster();
        Image img = poster.getImage().getScaledInstance(280, 400, Image.SCALE_SMOOTH);
        posterLabel.setIcon(new ImageIcon(img));
        posterLabel.setHorizontalAlignment(JLabel.CENTER);
        posterLabel.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 2));
        
        posterPanel.add(posterLabel, BorderLayout.CENTER);
        
        // Right panel for movie details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(BG_COLOR);
        detailsPanel.setBorder(new EmptyBorder(0, 10, 0, 0));
        
        // Movie title
        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(new Font("Poppins", Font.BOLD, 28));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Age rating with stylized badge
        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        ratingPanel.setBackground(BG_COLOR);
        ratingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel ratingLabel = new JLabel(movie.getAgeRating());
        ratingLabel.setFont(new Font("Poppins", Font.BOLD, 14));
        ratingLabel.setForeground(BG_COLOR);
        ratingLabel.setBackground(ACCENT_COLOR);
        ratingLabel.setOpaque(true);
        ratingLabel.setBorder(new EmptyBorder(2, 8, 2, 8));
        ratingPanel.add(ratingLabel);
        
        // Duration
        JLabel durationLabel = new JLabel(" | " + movie.getDuration());
        durationLabel.setFont(new Font("Poppins", Font.PLAIN, 16));
        durationLabel.setForeground(TEXT_COLOR);
        ratingPanel.add(durationLabel);
        
        // Genre label
        JLabel genreLabel = new JLabel("Genre: " + movie.getGenres());
        genreLabel.setFont(new Font("Poppins", Font.ITALIC, 16));
        genreLabel.setForeground(TEXT_COLOR);
        genreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Cinema room
        JLabel roomLabel = new JLabel("Cinema: Uptown Mall Cinema " + movie.getCinemaRoom());
        roomLabel.setFont(new Font("Poppins", Font.BOLD, 16));
        roomLabel.setForeground(TEXT_COLOR);
        roomLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Description with scroll pane
        JLabel descriptionHeader = new JLabel("Synopsis");
        descriptionHeader.setFont(new Font("Poppins", Font.BOLD, 18));
        descriptionHeader.setForeground(ACCENT_COLOR);
        descriptionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea descriptionArea = new JTextArea(movie.getDescription());
        descriptionArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        descriptionArea.setForeground(TEXT_COLOR);
        descriptionArea.setBackground(CARD_COLOR);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setLineWrap(true);
        descriptionArea.setEditable(false);
        descriptionArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(400, 120));
        descScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));
        
        // Schedules section
        JLabel schedulesHeader = new JLabel("Available Shows");
        schedulesHeader.setFont(new Font("Poppins", Font.BOLD, 18));
        schedulesHeader.setForeground(ACCENT_COLOR);
        schedulesHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea schedulesArea = new JTextArea(movie.getSchedules());
        schedulesArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        schedulesArea.setForeground(TEXT_COLOR);
        schedulesArea.setBackground(CARD_COLOR);
        schedulesArea.setEditable(false);
        schedulesArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JScrollPane schedScrollPane = new JScrollPane(schedulesArea);
        schedScrollPane.setPreferredSize(new Dimension(400, 100));
        schedScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        schedScrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));
        
        // Back button and Book tickets button with improved styling
        JButton backButton = createStyledButton("Back", 14);
        backButton.addActionListener(e -> detailsFrame.dispose());
        
        JButton bookButton = createStyledButton("Book Tickets", 16);
        bookButton.addActionListener(e -> {
            // Show schedule selection dialog before opening SeatPlan
            showScheduleDialog(movie);
            detailsFrame.dispose();
        });
        
        // Button panel for proper alignment
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(BG_COLOR);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.add(backButton);
        buttonPanel.add(bookButton);
        
// Add components to details panel with spacing
detailsPanel.add(titleLabel);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
detailsPanel.add(ratingPanel);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
detailsPanel.add(genreLabel);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
detailsPanel.add(roomLabel);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
detailsPanel.add(descriptionHeader);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
detailsPanel.add(descScrollPane);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
detailsPanel.add(schedulesHeader);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
detailsPanel.add(schedScrollPane);
detailsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
detailsPanel.add(buttonPanel);

// Add poster and details panels to main panel
mainPanel.add(posterPanel, BorderLayout.WEST);
mainPanel.add(detailsPanel, BorderLayout.CENTER);

detailsFrame.add(mainPanel);
detailsFrame.setVisible(true);
}

private void showScheduleDialog(Movie movie) {
    // Store the selected movie ID for booking purposes
    selectedMovieId = movie.getMovieId();
    
    // Create dialog for schedule selection
    JDialog scheduleDialog = new JDialog(this, "Select Show Time", true);
    scheduleDialog.setSize(500, 400);
    scheduleDialog.setLocationRelativeTo(this);
    scheduleDialog.setLayout(new BorderLayout());
    scheduleDialog.getContentPane().setBackground(BG_COLOR);
    
    // Title panel
    JPanel titlePanel = new JPanel();
    titlePanel.setBackground(BG_COLOR);
    titlePanel.setBorder(new EmptyBorder(15, 15, 5, 15));
    
    JLabel titleLabel = new JLabel("Select a Show Time for " + movie.getTitle());
    titleLabel.setFont(new Font("Poppins", Font.BOLD, 18));
    titleLabel.setForeground(ACCENT_COLOR);
    titlePanel.add(titleLabel);
    
    // Create a panel for the schedule list with a border layout
    JPanel schedulesPanel = new JPanel(new BorderLayout());
    schedulesPanel.setBackground(BG_COLOR);
    schedulesPanel.setBorder(new EmptyBorder(5, 15, 5, 15));
    
    // Create table model with columns for Date, Time, and Room
    String[] columnNames = {"Schedule ID", "Date", "Time", "Cinema Room"};
    DefaultListModel<ScheduleItem> scheduleListModel = new DefaultListModel<>();
    JList<ScheduleItem> scheduleList = new JList<>(scheduleListModel);
    
    // Custom cell renderer for the JList
    scheduleList.setCellRenderer(new DefaultListCellRenderer() {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                int index, boolean isSelected, boolean cellHasFocus) {
            
            ScheduleItem item = (ScheduleItem) value;
            
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
            panel.setPreferredSize(new Dimension(450, 50));
            
            if (isSelected) {
                panel.setBackground(ACCENT_COLOR);
            } else {
                panel.setBackground(CARD_COLOR);
            }
            panel.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR, 1));
            
            // Date label
            JLabel dateLabel = new JLabel(item.getDate());
            dateLabel.setFont(new Font("Poppins", Font.BOLD, 14));
            dateLabel.setForeground(isSelected ? BG_COLOR : TEXT_COLOR);
            dateLabel.setPreferredSize(new Dimension(120, 25));
            
            // Time label
            JLabel timeLabel = new JLabel(item.getTime());
            timeLabel.setFont(new Font("Poppins", Font.PLAIN, 14));
            timeLabel.setForeground(isSelected ? BG_COLOR : TEXT_COLOR);
            timeLabel.setPreferredSize(new Dimension(100, 25));
            
            // Room label
            JLabel roomLabel = new JLabel("Cinema " + item.getRoom());
            roomLabel.setFont(new Font("Poppins", Font.PLAIN, 14));
            roomLabel.setForeground(isSelected ? BG_COLOR : TEXT_COLOR);
            roomLabel.setPreferredSize(new Dimension(120, 25));
            
            // Add labels to panel
            panel.add(dateLabel);
            panel.add(timeLabel);
            panel.add(roomLabel);
            
            return panel;
        }
    });
    
    scheduleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    scheduleList.setBackground(BG_COLOR);
    scheduleList.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR));
    
    // Populate the list with schedules from database
    loadSchedulesForMovie(movie.getMovieId(), scheduleListModel);
    
    JScrollPane scrollPane = new JScrollPane(scheduleList);
    scrollPane.setBackground(BG_COLOR);
    scrollPane.setBorder(null);
    schedulesPanel.add(scrollPane, BorderLayout.CENTER);
    
    // Button panel
    JPanel buttonPanel = new JPanel();
    buttonPanel.setBackground(BG_COLOR);
    buttonPanel.setBorder(new EmptyBorder(10, 15, 15, 15));
    
    JButton cancelButton = createStyledButton("Cancel", 14);
    cancelButton.addActionListener(e -> scheduleDialog.dispose());
    
    JButton confirmButton = createStyledButton("Continue to Seat Selection", 14);
    confirmButton.addActionListener(e -> {
        // Get selected schedule
        int selectedIndex = scheduleList.getSelectedIndex();
        if (selectedIndex != -1) {
            ScheduleItem selectedSchedule = scheduleListModel.getElementAt(selectedIndex);
            int scheduleId = selectedSchedule.getScheduleId();
            System.out.println("Selected Schedule ID: " + scheduleId);
            // Open the SeatPlan frame with the selected schedule ID
            new SeatPlan();
            scheduleDialog.dispose();
        } else {
            JOptionPane.showMessageDialog(scheduleDialog, 
                "Please select a schedule first.", 
                "No Schedule Selected", 
                JOptionPane.WARNING_MESSAGE);
        }
    });
    
    buttonPanel.add(cancelButton);
    buttonPanel.add(Box.createRigidArea(new Dimension(10, 0)));
    buttonPanel.add(confirmButton);
    
    // Add components to dialog
    scheduleDialog.add(titlePanel, BorderLayout.NORTH);
    scheduleDialog.add(schedulesPanel, BorderLayout.CENTER);
    scheduleDialog.add(buttonPanel, BorderLayout.SOUTH);
    
    scheduleDialog.setVisible(true);
}

// Helper class to store schedule information
private class ScheduleItem {
    private int scheduleId;
    private String date;
    private String time;
    private String room;
    
    public ScheduleItem(int scheduleId, String date, String time, String room) {
        this.scheduleId = scheduleId;
        this.date = date;
        this.time = time;
        this.room = room;
    }
    
    public int getScheduleId() {
        return scheduleId;
    }
    
    public String getDate() {
        return date;
    }
    
    public String getTime() {
        return time;
    }
    
    public String getRoom() {
        return room;
    }
    
    @Override
    public String toString() {
        return date + " - " + time + " - Cinema " + room;
    }
}

private void loadSchedulesForMovie(int movieId, DefaultListModel<ScheduleItem> listModel) {
    // Clear existing items
    listModel.clear();
    
    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
        // Query to get schedules with room information
        String query = "SELECT s.schedule_id, s.showtime, cr.room_id " +
                       "FROM schedules s " +
                       "JOIN cinema_rooms cr ON s.room_id = cr.room_id " +
                       "WHERE s.movie_id = ? " +
                       "ORDER BY s.showtime ASC";
        
        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, movieId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
                SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a");
                
                while (rs.next()) {
                    int scheduleId = rs.getInt("schedule_id");
                    Timestamp showtime = rs.getTimestamp("showtime");
                    String roomNumber = rs.getString("room_id");
                    
                    Date date = new Date(showtime.getTime());
                    String dateStr = dateFormat.format(date);
                    String timeStr = timeFormat.format(date);
                    
                    ScheduleItem item = new ScheduleItem(scheduleId, dateStr, timeStr, roomNumber);
                    listModel.addElement(item);
                }
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "Error loading schedules: " + e.getMessage(), 
            "Database Error", 
            JOptionPane.ERROR_MESSAGE);
    }
}

private void filterMovies() {
    String searchText = searchField.getText().toLowerCase();
    String selectedGenre = (String) genreFilter.getSelectedItem();
    
    // Clear and rebuild movies grid
    moviesGridPanel.removeAll();
    
    boolean foundMovies = false;
    
    for (Movie movie : movies) {
        // Apply filters
        boolean matchesSearch = movie.getTitle().toLowerCase().contains(searchText);
        boolean matchesGenre = selectedGenre.equals("All Genres") || 
                              movie.getGenres().contains(selectedGenre);
        
        if (matchesSearch && matchesGenre) {
            JPanel movieCard = createMovieCard(movie);
            moviesGridPanel.add(movieCard);
            foundMovies = true;
        }
    }
    
    // Show message if no movies match filters
    if (!foundMovies) {
        JLabel noMatchLabel = new JLabel("No movies match your filters");
        noMatchLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        noMatchLabel.setForeground(TEXT_COLOR);
        noMatchLabel.setHorizontalAlignment(JLabel.CENTER);
        moviesGridPanel.add(noMatchLabel);
    }
    
    // Refresh UI
    moviesGridPanel.revalidate();
    moviesGridPanel.repaint();
}

public static void main(String[] args) {
    int userId = 1;
    try {
        // Set Look and Feel to system look and feel
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    EventQueue.invokeLater(() -> {
        try {
            new MovieShowing(userId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    });
}

// Movie class to store movie data
private class Movie {
    private int movieId;
    private String title;
    private String description;
    private String ageRating;
    private String genres;
    private String duration;
    private String schedules;
    private String cinemaRoom;
    private ImageIcon poster;
    private String director;
    
    public Movie(int movieId, String title, String description, String ageRating, 
                String genres, String duration, String schedules, String cinemaRoom,
                ImageIcon poster, String director) {
        this.movieId = movieId;
        this.title = title;
        this.description = description;
        this.ageRating = ageRating;
        this.genres = genres;
        this.duration = duration;
        this.schedules = schedules;
        this.cinemaRoom = cinemaRoom;
        this.poster = poster;
        this.director = director;
    }
    
    public int getMovieId() {
        return movieId;
    }
    
    public String getTitle() {
        return title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getAgeRating() {
        return ageRating;
    }
    
    public String getGenres() {
        return genres;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public String getSchedules() {
        return schedules;
    }
    
    public String getCinemaRoom() {
        return cinemaRoom;
    }
    
    public ImageIcon getPoster() {
        return poster;
    }
    
    public String getDirector() {
        return director;
    }
}
}
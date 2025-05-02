package movie.ticketing.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import javax.swing.JFileChooser;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.event.ChangeListener;
import com.toedter.calendar.JDateChooser;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JFileChooser;
import java.io.FileInputStream;



public class AddMovies extends JFrame {
    private JTextField movieTitle, movieDuration, cinemaRoomField, txtDescription, txtRating, txtGenre, txtDuration;
    private JTextArea movieDescription, schedulesArea, selectedGenresArea;
    private JComboBox<String> ageRestriction, cinemaRoomComboBox;
    private JTabbedPane tabbedPane;
    private JLabel posterPreview;
    private File selectedPosterFile;
    private List<String> schedules = new ArrayList<>();
    private List<Movie> movies = new ArrayList<>();
    private JTextField txtTitle;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem"; // change to your DB name
    private static final String DB_USER = "root"; // update if needed
    private static final String DB_PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Error loading MySQL JDBC driver: " + e.getMessage());
            e.printStackTrace();
        }
    }
        
    AddMovies() {
        setTitle("Uptown Tempur Cinema - Manage Movies");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1500, 850); // Bigger window
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // Header (now bigger and with colored background)
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(50, 50, 50));
        headerPanel.setBounds(0, 0, 1500, 150);
        headerPanel.setLayout(null);
        add(headerPanel);

        ImageIcon headerImage = new ImageIcon(getClass().getResource("/movie/ticketing/system/icons/utm_bg.jpg"));
        Image scaledHeader = headerImage.getImage().getScaledInstance(300, 100, Image.SCALE_SMOOTH);
        JLabel headerLabel = new JLabel(new ImageIcon(scaledHeader));
        headerLabel.setBounds(50, 25, 300, 100);
        headerPanel.add(headerLabel);

        JLabel title = new JLabel("Manage Movies");
        title.setBounds(400, 50, 600, 50);
        title.setFont(new Font("Poppins", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);

        // TabbedPane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tabbedPane.setBounds(50, 180, 1310, 520);
        add(tabbedPane);

        // Panels
        tabbedPane.addTab("Add Movie", new JScrollPane(createAddMoviePanel()));
        tabbedPane.addTab("Update Movie", createUpdateMoviePanel());
        tabbedPane.addTab("Remove Movie", createRemoveMoviePanel());

        setVisible(true);
    }
    
    private void btnAddMovieActionPerformed(java.awt.event.ActionEvent evt) {
        // This is where we call the method
        addMovieToDatabase();
    }

    // 👇 INSERT THE METHOD RIGHT HERE 👇
    private void addMovieToDatabase() {
    // Get values from the actual form fields
    String title = movieTitle.getText();
    String description = movieDescription.getText();
    String rating = (String) ageRestriction.getSelectedItem();
    String genre = selectedGenresArea.getText();
    String duration = movieDuration.getText();
    String selectedRoom = (String) cinemaRoomComboBox.getSelectedItem();
    String cinemaRoom = parseCinemaRoom(selectedRoom);
    String schedules = schedulesArea.getText();
    File posterFile = selectedPosterFile;
    
    // First check if any required fields are empty
    // First check if any required fields are empty
    if (title.isEmpty() || title.equals("Enter Title") || 
        description.isEmpty() || description.equals("Enter Description") ||
        duration.isEmpty() || duration.equals("Enter Duration (eg: 1h 40mins)")) {
        JOptionPane.showMessageDialog(this, "Please fill in all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    System.out.println("Attempting to save movie: " + title);
    
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "")) { 
    int movieId = -1;

    if (selectedPosterFile != null) {
        String query = "INSERT INTO movies (title, description, age_rating, genre, duration, cinema_room, poster) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
            FileInputStream fis = new FileInputStream(selectedPosterFile);
            PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, rating);
            pstmt.setString(4, genre);
            pstmt.setString(5, duration);
            pstmt.setString(6, cinemaRoom);
            pstmt.setBinaryStream(7, fis, (int) selectedPosterFile.length());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    movieId = rs.getInt(1);
                }
            }
        }
    } else {
        String query = "INSERT INTO movies (title, description, age_rating, genre, duration, cinema_room) VALUES (?, ?, ?, ?, ?, ?)";

        try (
            PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, rating);
            pstmt.setString(4, genre);
            pstmt.setString(5, duration);
            pstmt.setString(6, cinemaRoom);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    movieId = rs.getInt(1);
                }
            }
        }
    }

    // 🎯 Now insert schedules if we got the movie ID
    if (movieId != -1 && schedules != null && !schedules.isEmpty()) {
        String[] scheduleArray = schedules.split(",");  // example: "10:00, 13:00"
        String scheduleInsert = "INSERT INTO schedules (movie_id, room_id, showtime) VALUES (?, ?, ?)";

        try (PreparedStatement schedStmt = conn.prepareStatement(scheduleInsert)) {
            for (String schedule : scheduleArray) {
                schedStmt.setInt(1, movieId);
                schedStmt.setString(2, cinemaRoom); // assuming this maps to room_id
                schedStmt.setString(3, schedule.trim());
                schedStmt.executeUpdate();
            }
        }
    }

} catch (SQLException | IOException ex) {
    ex.printStackTrace();
    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
}
    }

// Helper method to execute the insert and handle success/failure
private void executeMovieInsert(PreparedStatement pstmt) throws SQLException {
    int rows = pstmt.executeUpdate();
    if (rows > 0) {
        JOptionPane.showMessageDialog(this, "Movie added successfully to database!", "Success", JOptionPane.INFORMATION_MESSAGE);
        
        // Create and add movie to the local list as well
        ImageIcon poster = null;
        String posterPath = "";
        if (selectedPosterFile != null) {
            posterPath = selectedPosterFile.getAbsolutePath();
            poster = new ImageIcon(posterPath);
        } else {
            posterPath = "/movie/ticketing/system/icons/default_poster.jpg";
            poster = new ImageIcon(getClass().getResource(posterPath));
        }
        Movie newMovie = new Movie(movieTitle.getText(), movieDescription.getText(), 
                                   (String) ageRestriction.getSelectedItem(), 
                                   selectedGenresArea.getText(), movieDuration.getText(), 
                                   schedulesArea.getText(), 
                                   parseCinemaRoom((String) cinemaRoomComboBox.getSelectedItem()), 
                                   poster, posterPath);
        movies.add(newMovie);
        
        // Clear form after successful save
        clearMovieForm();
    } else {
        JOptionPane.showMessageDialog(this, "Failed to add movie to database.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}

        private void clearMovieForm() {
        movieTitle.setText("Enter Title");
        movieTitle.setForeground(Color.GRAY);
        movieDescription.setText("Enter Description");
        movieDescription.setForeground(Color.GRAY);
        movieDuration.setText("Enter Duration (eg: 1h 40mins)");
        movieDuration.setForeground(Color.GRAY);
        selectedGenresArea.setText("");
        schedulesArea.setText("");
        posterPreview.setIcon(null);
        selectedPosterFile = null;
    }
    
    private boolean testDatabaseConnection() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("Database connection test successful");
            return true;
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private JPanel createAddMoviePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(1400, 600));

        JLabel name = new JLabel("Movie Title:");
        name.setBounds(400, 30, 200, 30);
        name.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(name);

        movieTitle = new JTextField("Enter Title");
        movieTitle.setBounds(600, 30, 300, 35);
        movieTitle.setFont(new Font("Poppins", Font.PLAIN, 16));
        movieTitle.setForeground(Color.GRAY);
        panel.add(movieTitle);

        movieTitle.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (movieTitle.getText().equals("Enter Title")) {
                    movieTitle.setText("");
                    movieTitle.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (movieTitle.getText().isEmpty()) {
                    movieTitle.setText("Enter Title");
                    movieTitle.setForeground(Color.GRAY);
                }
            }
        });

        JLabel description = new JLabel("Description: ");
        description.setBounds(400, 70, 200, 30);
        description.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(description);

        movieDescription = new JTextArea("Enter Description");
        movieDescription.setLineWrap(true); // Automatically wrap text to the next line
        movieDescription.setWrapStyleWord(true);
        movieDescription.setBounds(600, 70, 300, 100);
        movieDescription.setFont(new Font("Poppins", Font.PLAIN, 16));
        movieDescription.setForeground(Color.GRAY);
        panel.add(movieDescription);
        
        JScrollPane scrollPane = new JScrollPane(movieDescription);
        scrollPane.setBounds(600, 70, 300, 100); // Same size as before
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        panel.add(scrollPane);

        movieDescription.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (movieDescription.getText().equals("Enter Description")) {
                    movieDescription.setText("");
                    movieDescription.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (movieDescription.getText().isEmpty()) {
                    movieDescription.setText("Enter Description");
                    movieDescription.setForeground(Color.GRAY);
                }
            }
        });
        
        // Add Age Ratings Label
        JLabel ageRatingLabel = new JLabel("Age Rating:");
        ageRatingLabel.setBounds(400, 190, 200, 30);
        ageRatingLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(ageRatingLabel);

        // Create JComboBox for age ratings
        String[] ratings = {"G", "PG", "PG-13", "R", "NC-17"};
        ageRestriction = new JComboBox<>(ratings);
        ageRestriction.setBounds(600, 190, 300, 35);
        ageRestriction.setFont(new Font("Poppins", Font.PLAIN, 16));
        ageRestriction.setBackground(Color.WHITE); // background white
        ageRestriction.setForeground(Color.BLACK); // text black
        ageRestriction.setFocusable(false); // no ugly border highlight
        ageRestriction.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true)); // soft border
        panel.add(ageRestriction);

        // Add Genre Label
        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setBounds(400, 250, 200, 30);
        genreLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(genreLabel);

        // Box to show selected genres
        selectedGenresArea = new JTextArea();
        selectedGenresArea.setEditable(false);
        selectedGenresArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        selectedGenresArea.setLineWrap(true);
        selectedGenresArea.setWrapStyleWord(true);
        selectedGenresArea.setBackground(new Color(240, 240, 240));
        selectedGenresArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true));
        selectedGenresArea.setBounds(600, 250, 300, 80);
        panel.add(selectedGenresArea);

        // Genre List
        String[] genres = {
            "Action", "Adventure", "Animation", "Biography", "Comedy", "Crime", "Documentary", "Drama",
            "Family", "Fantasy", "Film-Noir", "History", "Horror", "Musical", "Mystery", "Romance",
            "Science Fiction", "Short", "Sport", "Superhero", "Thriller", "War", "Western", "Experimental",
            "Psychological", "Disaster", "Satire", "Coming-of-Age", "Cyberpunk", "Steampunk", "Post-Apocalyptic",
            "Found Footage", "Mockumentary", "Heist", "Road Movie", "Slasher", "Spy", "Martial Arts",
            "Survival", "Vampire", "Zombie", "Teen", "Melodrama", "Dark Comedy", "Political",
            "Religious", "Anthology", "Time Travel", "Sword and Sorcery", "Space Opera"
        };

        // Create a panel to hold the checkboxes
        JPanel genrePanel = new JPanel();
        genrePanel.setLayout(new GridLayout(0, 2, 10, 10)); // 2 columns, spacing
        genrePanel.setBackground(Color.WHITE);

        // Create checkboxes and add them to the panel
        for (String genre : genres) {
            JCheckBox checkBox = new JCheckBox(genre);
            checkBox.setFont(new Font("Poppins", Font.PLAIN, 14));
            checkBox.setBackground(Color.WHITE);

            // Add action listener to update selectedGenresArea
            checkBox.addActionListener(e -> {
                StringBuilder selected = new StringBuilder();
                for (Component comp : genrePanel.getComponents()) {
                    if (comp instanceof JCheckBox) {
                        JCheckBox cb = (JCheckBox) comp;
                        if (cb.isSelected()) {
                            if (selected.length() > 0) selected.append(", ");
                            selected.append(cb.getText());
                        }
                    }
                }
                selectedGenresArea.setText(selected.toString());
            });

            genrePanel.add(checkBox);
        }

        // Put the panel inside a scroll pane
        JScrollPane genreScrollPane = new JScrollPane(genrePanel);
        genreScrollPane.setBounds(600, 340, 300, 200); // moved down (after 80px height of selected genres area)
        genreScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        genreScrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true)); // Styled border
        panel.add(genreScrollPane);
        
        // Upload Poster Button
        JButton uploadPosterButton = new JButton("Upload Poster");
        uploadPosterButton.setBounds(100, 30, 200, 40);
        uploadPosterButton.setBackground(new Color(34, 139, 34)); // Dark Green
        uploadPosterButton.setForeground(Color.WHITE);
        uploadPosterButton.setFont(new Font("Poppins", Font.BOLD, 18));
        uploadPosterButton.setFocusPainted(false);
        panel.add(uploadPosterButton);

        // Poster Preview
        posterPreview = new JLabel();
        posterPreview.setBounds(100, 100, 200, 300);
        posterPreview.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panel.add(posterPreview);

        // Upload button action
        uploadPosterButton.addActionListener(e -> {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Choose a Poster Image");
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png"));
        int result = fileChooser.showOpenDialog(null);
        File selectedFile = null;

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
        }

        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            selectedPosterFile = fileChooser.getSelectedFile();

            // ✅ Create the ImageIcon from the file
            ImageIcon imageIcon = new ImageIcon(selectedPosterFile.getAbsolutePath());

            // ✅ Resize and set the image
            Image img = imageIcon.getImage().getScaledInstance(
                posterPreview.getWidth(),
                posterPreview.getHeight(),
                Image.SCALE_SMOOTH
            );
            posterPreview.setIcon(new ImageIcon(img));
        }
        String insertSQL = "INSERT INTO movies (title, description, image) VALUES (?, ?, ?)";
        try (
            Connection conn = DriverManager.getConnection(DB_URL, "root", "");
            PreparedStatement stmt = conn.prepareStatement(insertSQL);
            FileInputStream fis = new FileInputStream(selectedFile)
        ) {
            stmt.setString(1, "Sample Movie");
            stmt.setBinaryStream(2, fis, (int) selectedFile.length());
            stmt.executeUpdate();
            System.out.println("Image saved successfully!");
        } catch (Exception ea) {
            ea.printStackTrace();
        }
    });

        JLabel duration = new JLabel("Movie Duration: ");
        duration.setBounds(100, 450, 200, 30);
        duration.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(duration);

        movieDuration = new JTextField("Enter Duration (eg: 1h 40mins)");
        movieDuration.setBounds(100, 490, 300, 35);
        movieDuration.setFont(new Font("Poppins", Font.PLAIN, 16));
        movieDuration.setForeground(Color.GRAY);
        panel.add(movieDuration);

        movieDuration.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (movieDuration.getText().equals("Enter Duration (eg: 1h 40mins)")) {
                    movieDuration.setText("");
                    movieDuration.setForeground(Color.BLACK);
                }
            }

            public void focusLost(FocusEvent e) {
                if (movieDuration.getText().isEmpty()) {
                    movieDuration.setText("Enter Duration (eg: 1h 40mins)");
                    movieDuration.setForeground(Color.GRAY);
                }
            }
        });

        // Select Schedule Label
        JLabel selectScheduleLabel = new JLabel("Select Schedule:");
        selectScheduleLabel.setBounds(1000, 30, 200, 30);
        selectScheduleLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(selectScheduleLabel);

        // Add Schedule Button (+)
        JButton addScheduleButton = new JButton("+");
        addScheduleButton.setBounds(1200, 30, 40, 30);
        addScheduleButton.setBackground(Color.BLACK);
        addScheduleButton.setForeground(Color.WHITE);
        addScheduleButton.setFont(new Font("Poppins", Font.BOLD, 9));
        addScheduleButton.setFocusPainted(false);
        panel.add(addScheduleButton);

        // Edit Schedule Button
        JButton editScheduleButton = new JButton("Edit");
        editScheduleButton.setBounds(1250, 30, 60, 30);
        editScheduleButton.setBackground(Color.BLACK); // Dark Green
        editScheduleButton.setForeground(Color.WHITE);
        editScheduleButton.setFont(new Font("Poppins", Font.BOLD, 9));
        editScheduleButton.setFocusPainted(false);
        panel.add(editScheduleButton);

        // Schedules Display Area
        schedulesArea = new JTextArea();
        schedulesArea.setEditable(false);
        schedulesArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        schedulesArea.setLineWrap(true);
        schedulesArea.setWrapStyleWord(true);
        schedulesArea.setBackground(new Color(240, 240, 240));
        schedulesArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true));
        schedulesArea.setBounds(1000, 90, 300, 80);
        panel.add(schedulesArea);
        
        addScheduleButton.addActionListener(e -> showScheduleDialog(schedulesArea));
        editScheduleButton.addActionListener(e -> showEditScheduleDialog(schedulesArea));

        // Select Cinema Room Label
        JLabel selectCinemaLabel = new JLabel("Select Cinema Room:");
        selectCinemaLabel.setBounds(1000, 190, 200, 30);
        selectCinemaLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(selectCinemaLabel);

        // Cinema Room ComboBox
        String[] cinemaRooms = {
            "Uptown Mall Cinema 1",
            "Uptown Mall Cinema 2",
            "Uptown Mall Cinema 3",
            "Uptown Mall Cinema 4",
            "Uptown Mall Ultra Cinema"
        };
        
        //String insertSQL = "INSERT INTO movies (title, poster) VALUES (?, ?)";


        cinemaRoomComboBox = new JComboBox<>(cinemaRooms);
        cinemaRoomComboBox.setBounds(1000, 230, 300, 35);
        cinemaRoomComboBox.setFont(new Font("Poppins", Font.PLAIN, 16));
        cinemaRoomComboBox.setBackground(Color.WHITE);
        cinemaRoomComboBox.setForeground(Color.BLACK);
        cinemaRoomComboBox.setFocusable(false);
        cinemaRoomComboBox.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true));
        panel.add(cinemaRoomComboBox);

        JButton addButton = new JButton("Add Movie");
        addButton.setBounds(1000, 400, 200, 40);
        addButton.setBackground(Color.BLACK);
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Poppins", Font.BOLD, 18));
        addButton.setFocusPainted(false);
        panel.add(addButton);
        
        //addButton.addActionListener(e -> addMovieToDatabase());
        
        addButton.addActionListener(e -> {
            String title = movieTitle.getText();
            String descriptions = movieDescription.getText();
            String ageRating = (String) ageRestriction.getSelectedItem();
            String genress = selectedGenresArea.getText();
            String durations = movieDuration.getText();
            String schedules = schedulesArea.getText();
            String selectedRoom = (String) cinemaRoomComboBox.getSelectedItem();
            String cinemaRoom = parseCinemaRoom(selectedRoom); // Use the parsing method here

            ImageIcon poster = null;
            String posterPath = "";

            if (selectedPosterFile != null) {
                posterPath = selectedPosterFile.getAbsolutePath();
                poster = new ImageIcon(posterPath);
            } else {
                posterPath = "/movie/ticketing/system/icons/default_poster.jpg";
                poster = new ImageIcon(getClass().getResource(posterPath));
            }

            Movie newMovie = new Movie(title, descriptions, ageRating, genress, durations, schedules, cinemaRoom, poster, posterPath);
            movies.add(newMovie);
            addMovieToDatabase();

            // Clear fields after adding
            movieTitle.setText("Enter Title");
            movieDescription.setText("Enter Description");
            movieDuration.setText("Enter Duration (eg: 1h 40mins)");
            schedulesArea.setText("");
            selectedGenresArea.setText("");
            posterPreview.setIcon(null);
            selectedPosterFile = null;

            JOptionPane.showMessageDialog(this, "Movie added successfully!", "Uptown Tempur Cinema", JOptionPane.INFORMATION_MESSAGE);
        });

        
        JButton backButton = new JButton ("Back");
        backButton.setBounds(1000, 350, 200, 40);
        backButton.setBackground(Color.BLACK);
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Poppins", Font.BOLD, 18 ));
        backButton.setFocusPainted(false);
        panel.add(backButton);
        
        backButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            // Open the Admin window
            new Admin().setVisible(true);

            // Close the current window
            Window currentWindow = SwingUtilities.getWindowAncestor(backButton);
            currentWindow.dispose();
        }
    });


        return panel;
    }

        private JPanel createUpdateMoviePanel() {
            JPanel panel = new JPanel();
            panel.setLayout(new BorderLayout());
              panel.setBackground(new Color(245, 245, 245));
            // Create a panel to hold movie posters
            JPanel postersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
            postersPanel.setBackground(new Color(245, 245, 245));
            JScrollPane scrollPane = new JScrollPane(postersPanel);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

            // Add Movie Button
            /*JButton addButton = new JButton("Anong Movie");
            addButton.setBackground(Color.BLACK);
            addButton.setForeground(Color.WHITE);
            addButton.setFont(new Font("Poppins", Font.BOLD, 18));
            addButton.setFocusPainted(false);

            // Add action listener here
            addButton.addActionListener(e -> {
            String title = movieTitle.getText();
            String description = movieDescription.getText();
            String ageRating = (String) ageRestriction.getSelectedItem();
            String genres = selectedGenresArea.getText(); // 👈 gets selected genres from checkboxes
            String duration = movieDuration.getText();     // 👈 must exist
            String schedules = schedulesArea.getText();   // 👈 must exist
            String cinemaRoom = cinemaRoomField.getText(); // 👈 must exist

            ImageIcon poster = null;
            String posterPath = "";

            if (selectedPosterFile != null) {
                posterPath = selectedPosterFile.getAbsolutePath();
                poster = new ImageIcon(posterPath);
            } else {
                posterPath = "/movie/ticketing/system/icons/default_poster.jpg";
                poster = new ImageIcon(getClass().getResource(posterPath));
            }

            Movie newMovie = new Movie(title, description, ageRating, genres, duration, schedules, cinemaRoom, poster, posterPath);
            movies.add(newMovie);

            // Clear fields after adding
            movieTitle.setText("Enter Title");
            movieDescription.setText("Enter Description");
            movieDuration.setText("Enter Duration");
            schedulesArea.setText("Enter Schedule(s)");
            cinemaRoomField.setText("Enter Cinema Room");
            selectedGenresArea.setText(""); // clear selected genres

            JOptionPane.showMessageDialog(this, "Movie added successfully!", "Uptown Tempur Cinema", JOptionPane.INFORMATION_MESSAGE);
            });*/

            // Refresh Button
            JButton refreshButton = new JButton("Refresh Movies");
            refreshButton.setBackground(Color.BLACK);
            refreshButton.setForeground(Color.WHITE);
            refreshButton.setFont(new Font("Poppins", Font.BOLD, 18));
            refreshButton.setFocusPainted(false);
            refreshButton.addActionListener(e -> loadMovies(postersPanel));

            // Add buttons at top
            JPanel topPanel = new JPanel();
            topPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
            topPanel.setBackground(new Color(245, 245, 245));
            topPanel.add(refreshButton);
            //topPanel.add(addButton);

            panel.add(topPanel, BorderLayout.NORTH);
            panel.add(scrollPane, BorderLayout.CENTER);

            loadMovies(postersPanel);

            return panel;
        }


        private void loadMovies(JPanel postersPanel) {
            postersPanel.removeAll();

            if (movies.isEmpty()) {
                JLabel noMoviesLabel = new JLabel("No movies available. Add movies first.");
                noMoviesLabel.setFont(new Font("Poppins", Font.PLAIN, 18));
                postersPanel.add(noMoviesLabel);
            } else {
                for (Movie movie : movies) {
                    JLabel posterLabel = new JLabel();
                    posterLabel.setIcon(new ImageIcon(movie.getPoster().getImage().getScaledInstance(200, 300, Image.SCALE_SMOOTH)));
                    posterLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                    posterLabel.setToolTipText(movie.getTitle());

                    // Make poster clickable
                    posterLabel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            showMovieDetails(movie);
                        }
                    });

                    postersPanel.add(posterLabel);
                }
            }

            postersPanel.revalidate();
            postersPanel.repaint();
        }

        private void showMovieDetails(Movie movie) {
            // Create a dialog to show movie details
            JDialog detailsDialog = new JDialog(this, "Update Movie", true);
            detailsDialog.setSize(1000, 700);
            detailsDialog.setLocationRelativeTo(this);

            // Create a panel similar to the Add Movie panel but with the movie's data
            JPanel panel = new JPanel();
            panel.setLayout(null);
            panel.setBackground(Color.WHITE);

            // Add all the same fields as the Add Movie panel but pre-filled with movie data
            JTextField titleField = new JTextField(movie.getTitle());
            // Add all other fields similarly...

            // Add an "Update Movie" button instead of "Add Movie"
            JButton updateButton = new JButton("Update Movie");
            updateButton.addActionListener(e -> {
                // Update the movie with new data
                // Then close the dialog
                detailsDialog.dispose();
            });

            detailsDialog.add(panel);
            detailsDialog.setVisible(true);
        }

        private void showScheduleDialog(JTextArea schedulesArea) {
            // Create the dialog
            JDialog scheduleDialog = new JDialog(this, "Select Schedule", true);
            scheduleDialog.setSize(400, 300);
            scheduleDialog.setLocationRelativeTo(this);
            scheduleDialog.setLayout(null);

            // Date chooser
            JDateChooser dateChooser = new JDateChooser();
            dateChooser.setDateFormatString("MM/dd/yyyy");
            dateChooser.setBounds(50, 50, 300, 30);
            scheduleDialog.add(dateChooser);

            // Time label
            JLabel timeLabel = new JLabel("Select Time:");
            timeLabel.setBounds(50, 100, 100, 30);
            scheduleDialog.add(timeLabel);

            // Time picker (12-hour format)
            JComboBox<String> timePicker = new JComboBox<>();
            for (int i = 1; i <= 12; i++) {
                timePicker.addItem(i + ":00 AM");
                timePicker.addItem(i + ":30 AM");
                timePicker.addItem(i + ":00 PM");
                timePicker.addItem(i + ":30 PM");
            }
            timePicker.setBounds(150, 100, 200, 30);
            scheduleDialog.add(timePicker);

            // Submit button
            JButton submitButton = new JButton("Add Schedule");
            submitButton.setBounds(150, 150, 150, 40);
            submitButton.setBackground(new Color(34, 139, 34)); // Dark Green
            submitButton.setForeground(Color.WHITE);
            submitButton.setFont(new Font("Poppins", Font.BOLD, 16));
            scheduleDialog.add(submitButton);

            // Action listener for submit button
            submitButton.addActionListener(e -> {
                // Get selected date and time
                Date selectedDate = dateChooser.getDate();
                String selectedTime = (String) timePicker.getSelectedItem();

                if (selectedDate != null && selectedTime != null) {
                    // Format the date
                    SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
                    String formattedDate = sdf.format(selectedDate);

                    // Update the schedulesArea with the new schedule
                    schedulesArea.append("Date: " + formattedDate + " | Time: " + selectedTime + "\n");

                    // Close the dialog
                    scheduleDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(scheduleDialog, "Please select both date and time.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Display the dialog
            scheduleDialog.setVisible(true);
        }
    // Place this method in the AddMovies class
        private void showEditScheduleDialog(JTextArea schedulesArea) {
    // Get the selected schedule from the text area
    String selectedText = schedulesArea.getText();
    int selectionStart = schedulesArea.getSelectionStart();
    int selectionEnd = schedulesArea.getSelectionEnd();
    
    if (selectionStart == selectionEnd) {
        JOptionPane.showMessageDialog(this, "Please select a schedule to edit.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    String selectedSchedule = selectedText.substring(selectionStart, selectionEnd);

    // Create the dialog
    JDialog editScheduleDialog = new JDialog(this, "Edit Schedule", true);
    editScheduleDialog.setSize(400, 350); // Increased height to accommodate the remove button
    editScheduleDialog.setLocationRelativeTo(this);
    editScheduleDialog.setLayout(null);

    // Date chooser
    JDateChooser dateChooser = new JDateChooser();
    dateChooser.setDateFormatString("MM/dd/yyyy");
    dateChooser.setBounds(50, 50, 300, 30);
    editScheduleDialog.add(dateChooser);

    // Time label
    JLabel timeLabel = new JLabel("Select Time:");
    timeLabel.setBounds(50, 100, 100, 30);
    editScheduleDialog.add(timeLabel);

    // Time picker (12-hour format)
    JComboBox<String> timePicker = new JComboBox<>();
    for (int i = 1; i <= 12; i++) {
        timePicker.addItem(i + ":00 AM");
        timePicker.addItem(i + ":30 AM");
        timePicker.addItem(i + ":00 PM");
        timePicker.addItem(i + ":30 PM");
    }
    timePicker.setBounds(150, 100, 200, 30);
    editScheduleDialog.add(timePicker);

    // Parse the selected schedule to get the date and time
    String[] parts = selectedSchedule.split(" \\| ");
    if (parts.length == 2) {
        String datePart = parts[0].replace("Date: ", "").trim();
        String timePart = parts[1].replace("Time: ", "").trim();

        // Set the date and time in the dialog
        try {
            Date date = new SimpleDateFormat("MM/dd/yyyy").parse(datePart);
            dateChooser.setDate(date);
            timePicker.setSelectedItem(timePart);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Update Schedule button
        JButton updateButton = new JButton("Update Schedule");
        updateButton.setBounds(50, 150, 150, 40);
        updateButton.setBackground(new Color(34, 139, 34)); // Dark Green
        updateButton.setForeground(Color.WHITE);
        updateButton.setFont(new Font("Poppins", Font.BOLD, 16));
        editScheduleDialog.add(updateButton);

        // Remove Schedule button
        JButton removeButton = new JButton("Remove");
        removeButton.setBounds(220, 150, 130, 40);
        removeButton.setBackground(new Color(220, 53, 34)); // Red color
        removeButton.setForeground(Color.WHITE);
        removeButton.setFont(new Font("Poppins", Font.BOLD, 16));
        editScheduleDialog.add(removeButton);

    // Action listener for update button
            updateButton.addActionListener(e -> {
                // Get selected date and time
                Date selectedDate = dateChooser.getDate();
                String selectedTime = (String) timePicker.getSelectedItem();

                if (selectedDate != null && selectedTime != null) {
                    // Format the date
                    SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
                    String formattedDate = sdf.format(selectedDate);

                    // Update the schedulesArea with the new schedule
                    String updatedSchedule = "Date: " + formattedDate + " | Time: " + selectedTime + "\n";
                    schedulesArea.replaceRange(updatedSchedule, selectionStart, selectionEnd);

                    // Close the dialog
                    editScheduleDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(editScheduleDialog, "Please select both date and time.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Action listener for remove button
            removeButton.addActionListener(e -> {
                // Remove the selected schedule
                schedulesArea.replaceRange("", selectionStart, selectionEnd);
                editScheduleDialog.dispose();
            });

            // Display the dialog
            editScheduleDialog.setVisible(true);
        }

// Add this action listener for the Edit button in the createAddMoviePanel method

        private String parseCinemaRoom(String selectedRoom) {
            System.out.println("Parsing cinema room: " + selectedRoom);
            if (selectedRoom.equals("Uptown Mall Ultra Cinema")) {
                return "5";
            } else if (selectedRoom.startsWith("Uptown Mall Cinema ")) {
                String roomNum = selectedRoom.substring(selectedRoom.length() - 1);
                System.out.println("Extracted room number: " + roomNum);
                return roomNum;
            }
            return selectedRoom;
        }

        private void updateSchedulesArea(JTextArea schedulesArea) {
            StringBuilder scheduleList = new StringBuilder();
            for (String schedule : schedules) {
                scheduleList.append(schedule).append("\n");
            }
            schedulesArea.setText(scheduleList.toString());
        }


        private JPanel createRemoveMoviePanel() {
            JPanel panel = new JPanel();
            panel.setLayout(null);
            panel.setBackground(new Color(245, 245, 245));

            JLabel label = new JLabel("Remove Movie Section (Coming Soon)");
            label.setFont(new Font("Poppins", Font.BOLD, 22));
            label.setBounds(500, 250, 500, 50);
            panel.add(label);

            return panel;
        }

        public static void main(String[] args) {
        new AddMovies();
    }
}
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
import java.io.FileInputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import javax.swing.JFileChooser;

public class AddMovies extends JFrame {
    private JTextField movieTitle, movieDuration;
    private JTextArea movieDescription, schedulesArea, selectedGenresArea;
    private JComboBox<String> ageRestriction, cinemaRoomComboBox;
    private JLabel posterPreview;
    private File selectedPosterFile;
    private List<String> schedules = new ArrayList<>();
    private List<Movie> movies = new ArrayList<>();

    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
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
        
    public AddMovies() {
        setTitle("Uptown Tempur Cinema - Add Movie");
        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/movie/ticketing/system/icons/logo_bnw.jpg")));
        setSize(1500, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // Header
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

        JLabel title = new JLabel("Add Movie");
        title.setBounds(400, 50, 600, 50);
        title.setFont(new Font("Poppins", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        headerPanel.add(title);

        // Main panel
        JPanel mainPanel = createAddMoviePanel();
        mainPanel.setBounds(50, 180, 1310, 520);
        add(mainPanel);

        setVisible(true);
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
        movieDescription.setLineWrap(true);
        movieDescription.setWrapStyleWord(true);
        movieDescription.setBounds(600, 70, 300, 100);
        movieDescription.setFont(new Font("Poppins", Font.PLAIN, 16));
        movieDescription.setForeground(Color.GRAY);
        
        JScrollPane scrollPane = new JScrollPane(movieDescription);
        scrollPane.setBounds(600, 70, 300, 100);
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
        
        JLabel ageRatingLabel = new JLabel("Age Rating:");
        ageRatingLabel.setBounds(400, 190, 200, 30);
        ageRatingLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(ageRatingLabel);

        String[] ratings = {"G", "PG", "PG-13", "R", "NC-17"};
        ageRestriction = new JComboBox<>(ratings);
        ageRestriction.setBounds(600, 190, 300, 35);
        ageRestriction.setFont(new Font("Poppins", Font.PLAIN, 16));
        ageRestriction.setBackground(Color.WHITE);
        ageRestriction.setForeground(Color.BLACK);
        ageRestriction.setFocusable(false);
        ageRestriction.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true));
        panel.add(ageRestriction);

        JLabel genreLabel = new JLabel("Genre:");
        genreLabel.setBounds(400, 250, 200, 30);
        genreLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(genreLabel);

        selectedGenresArea = new JTextArea();
        selectedGenresArea.setEditable(false);
        selectedGenresArea.setFont(new Font("Poppins", Font.PLAIN, 14));
        selectedGenresArea.setLineWrap(true);
        selectedGenresArea.setWrapStyleWord(true);
        selectedGenresArea.setBackground(new Color(240, 240, 240));
        selectedGenresArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true));
        selectedGenresArea.setBounds(600, 250, 300, 80);
        panel.add(selectedGenresArea);

        String[] genres = {
            "Action", "Adventure", "Animation", "Biography", "Comedy", "Crime", "Documentary", "Drama",
            "Family", "Fantasy", "Film-Noir", "History", "Horror", "Musical", "Mystery", "Romance",
            "Science Fiction", "Short", "Sport", "Superhero", "Thriller", "War", "Western"
        };

        JPanel genrePanel = new JPanel();
        genrePanel.setLayout(new GridLayout(0, 2, 10, 10));
        genrePanel.setBackground(Color.WHITE);

        for (String genre : genres) {
            JCheckBox checkBox = new JCheckBox(genre);
            checkBox.setFont(new Font("Poppins", Font.PLAIN, 14));
            checkBox.setBackground(Color.WHITE);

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

        JScrollPane genreScrollPane = new JScrollPane(genrePanel);
        genreScrollPane.setBounds(600, 340, 300, 200);
        genreScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        genreScrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true));
        panel.add(genreScrollPane);
        
        JButton uploadPosterButton = new JButton("Upload Poster");
        uploadPosterButton.setBounds(100, 30, 200, 40);
        uploadPosterButton.setBackground(new Color(34, 139, 34));
        uploadPosterButton.setForeground(Color.WHITE);
        uploadPosterButton.setFont(new Font("Poppins", Font.BOLD, 18));
        uploadPosterButton.setFocusPainted(false);
        panel.add(uploadPosterButton);

        posterPreview = new JLabel();
        posterPreview.setBounds(100, 100, 200, 300);
        posterPreview.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        panel.add(posterPreview);

        uploadPosterButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Choose a Poster Image");
            fileChooser.setAcceptAllFileFilterUsed(false);
            fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png"));
            
            int option = fileChooser.showOpenDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                selectedPosterFile = fileChooser.getSelectedFile();
                ImageIcon imageIcon = new ImageIcon(selectedPosterFile.getAbsolutePath());
                Image img = imageIcon.getImage().getScaledInstance(
                    posterPreview.getWidth(),
                    posterPreview.getHeight(),
                    Image.SCALE_SMOOTH
                );
                posterPreview.setIcon(new ImageIcon(img));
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

        JLabel selectScheduleLabel = new JLabel("Select Schedule:");
        selectScheduleLabel.setBounds(1000, 30, 200, 30);
        selectScheduleLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(selectScheduleLabel);

        JButton addScheduleButton = new JButton("+");
        addScheduleButton.setBounds(1200, 30, 40, 30);
        addScheduleButton.setBackground(Color.BLACK);
        addScheduleButton.setForeground(Color.WHITE);
        addScheduleButton.setFont(new Font("Poppins", Font.BOLD, 9));
        addScheduleButton.setFocusPainted(false);
        panel.add(addScheduleButton);

        JButton editScheduleButton = new JButton("Edit");
        editScheduleButton.setBounds(1250, 30, 60, 30);
        editScheduleButton.setBackground(Color.BLACK);
        editScheduleButton.setForeground(Color.WHITE);
        editScheduleButton.setFont(new Font("Poppins", Font.BOLD, 9));
        editScheduleButton.setFocusPainted(false);
        panel.add(editScheduleButton);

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

        JLabel selectCinemaLabel = new JLabel("Select Cinema Room:");
        selectCinemaLabel.setBounds(1000, 190, 200, 30);
        selectCinemaLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(selectCinemaLabel);

        String[] cinemaRooms = {
            "Uptown Mall Cinema 1",
            "Uptown Mall Cinema 2",
            "Uptown Mall Cinema 3",
            "Uptown Mall Cinema 4",
            "Uptown Mall Ultra Cinema"
        };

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
        
        addButton.addActionListener(e -> {
            String title = movieTitle.getText();
            String descriptions = movieDescription.getText();
            String ageRating = (String) ageRestriction.getSelectedItem();
            String genress = selectedGenresArea.getText();
            String durations = movieDuration.getText();
            String schedules = schedulesArea.getText();
            String selectedRoom = (String) cinemaRoomComboBox.getSelectedItem();
            String cinemaRoom = parseCinemaRoom(selectedRoom);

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
        
        JButton backButton = new JButton("Back");
        backButton.setBounds(1000, 350, 200, 40);
        backButton.setBackground(Color.BLACK);
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Poppins", Font.BOLD, 18));
        backButton.setFocusPainted(false);
        panel.add(backButton);
        
        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                new Admin().setVisible(true);
                Window currentWindow = SwingUtilities.getWindowAncestor(backButton);
                currentWindow.dispose();
            }
        });

        return panel;
    }
    
    private void showEditScheduleDialog(JTextArea schedulesArea) {
    String selectedText = schedulesArea.getText();
    int selectionStart = schedulesArea.getSelectionStart();
    int selectionEnd = schedulesArea.getSelectionEnd();

    if (selectionStart == selectionEnd) {
        JOptionPane.showMessageDialog(this, "Please select a schedule to edit.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    String selectedSchedule = selectedText.substring(selectionStart, selectionEnd).trim();

    JDialog editScheduleDialog = new JDialog(this, "Edit Schedule", true);
    editScheduleDialog.setSize(400, 350);
    editScheduleDialog.setLocationRelativeTo(this);
    editScheduleDialog.setLayout(null);

    JDateChooser dateChooser = new JDateChooser();
    dateChooser.setDateFormatString("MM/dd/yyyy");
    dateChooser.setBounds(50, 50, 300, 30);
    editScheduleDialog.add(dateChooser);

    JLabel timeLabel = new JLabel("Select Time:");
    timeLabel.setBounds(50, 100, 100, 30);
    editScheduleDialog.add(timeLabel);

    JComboBox<String> timePicker = new JComboBox<>();
    for (int i = 1; i <= 12; i++) {
        timePicker.addItem(i + ":00 AM");
        timePicker.addItem(i + ":30 AM");
        timePicker.addItem(i + ":00 PM");
        timePicker.addItem(i + ":30 PM");
    }
    timePicker.setBounds(150, 100, 200, 30);
    editScheduleDialog.add(timePicker);

    // Parsing the selected schedule to set values in the date chooser and time picker
    String[] parts = selectedSchedule.split(" ");
    if (parts.length >= 3) {  // Changed from 2 to 3 to properly handle AM/PM
        try {
            String datePart = parts[0] + " " + parts[1] + " " + parts[2];
            Date date = new SimpleDateFormat("MM/dd/yyyy h:mm a").parse(datePart);
            dateChooser.setDate(date);
            
            // Set the time picker
            String timeValue = parts[1] + " " + parts[2];
            timePicker.setSelectedItem(timeValue);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    JButton updateButton = new JButton("Update Schedule");
    updateButton.setBounds(50, 150, 150, 40);
    updateButton.setBackground(new Color(34, 139, 34));
    updateButton.setForeground(Color.WHITE);
    updateButton.setFont(new Font("Poppins", Font.BOLD, 16));
    editScheduleDialog.add(updateButton);

    JButton removeButton = new JButton("Remove");
    removeButton.setBounds(220, 150, 130, 40);
    removeButton.setBackground(new Color(220, 53, 34));
    removeButton.setForeground(Color.WHITE);
    removeButton.setFont(new Font("Poppins", Font.BOLD, 16));
    editScheduleDialog.add(removeButton);

    updateButton.addActionListener(e -> {
        Date selectedDate = dateChooser.getDate();
        String selectedTime = (String) timePicker.getSelectedItem();

        if (selectedDate != null && selectedTime != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            String formattedDate = sdf.format(selectedDate);
            String updatedSchedule = formattedDate + " " + selectedTime;

            schedulesArea.replaceRange(updatedSchedule, selectionStart, selectionEnd);
            editScheduleDialog.dispose();
        } else {
            JOptionPane.showMessageDialog(editScheduleDialog, "Please select both date and time.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    });

    removeButton.addActionListener(e -> {
        schedulesArea.replaceRange("", selectionStart, selectionEnd);
        editScheduleDialog.dispose();
    });

    editScheduleDialog.setVisible(true);
}

private void addMovieToDatabase() {
    String title = movieTitle.getText();
    String description = movieDescription.getText();
    String rating = (String) ageRestriction.getSelectedItem();
    String genre = selectedGenresArea.getText();
    String duration = movieDuration.getText();
    String selectedRoom = (String) cinemaRoomComboBox.getSelectedItem();
    String cinemaRoom = parseCinemaRoom(selectedRoom);
    String schedules = schedulesArea.getText();
    File posterFile = selectedPosterFile;
    
    if (title.isEmpty() || title.equals("Enter Title") || 
        description.isEmpty() || description.equals("Enter Description") ||
        duration.isEmpty() || duration.equals("Enter Duration (eg: 1h 40mins)")) {
        JOptionPane.showMessageDialog(this, "Please fill in all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "")) { 
        int movieId = -1;

        // Insert movie data
        if (selectedPosterFile != null) {
            String query = "INSERT INTO movies (title, description, age_rating, genre, duration, cinema_room, poster) VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (FileInputStream fis = new FileInputStream(selectedPosterFile);
                 PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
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

            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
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
        
        // Insert schedules
        if (movieId != -1 && !schedulesArea.getText().isEmpty()) {
            String[] scheduleLines = schedulesArea.getText().split("\\n");
            String scheduleInsert = "INSERT INTO schedules (movie_id, room_id, showtime) VALUES (?, ?, ?)";

            try (PreparedStatement schedStmt = conn.prepareStatement(scheduleInsert)) {
                for (String line : scheduleLines) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    try {
                        SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy h:mm a");
                        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        java.util.Date parsedDate = df.parse(line);
                        String formattedDate = outputFormat.format(parsedDate);

                        schedStmt.setInt(1, movieId);
                        schedStmt.setString(2, cinemaRoom);
                        schedStmt.setString(3, formattedDate);
                        schedStmt.executeUpdate();
                    } catch (ParseException pe) {
                        System.out.println("Skipping invalid schedule: " + line);
                        pe.printStackTrace();
                    }
                }
            }
        }

        JOptionPane.showMessageDialog(this, "Movie added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        clearFields();

    } catch (SQLException | IOException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void clearFields() {
    // Clear text fields and reset placeholders
    movieTitle.setText("Enter Title");
    movieDescription.setText("Enter Description");
    movieDuration.setText("Enter Duration (eg: 1h 40mins)");
    
    // Reset combo boxes to default selections
    ageRestriction.setSelectedIndex(0);
    cinemaRoomComboBox.setSelectedIndex(0);
    
    // Clear genres selection
    selectedGenresArea.setText("");
    
    // Clear all schedules
    schedulesArea.setText("");
    
    // Reset poster preview and file reference
    selectedPosterFile = null;
    posterPreview.setIcon(null);  // Clear the image
    posterPreview.setText("No poster selected");
    
    // Set placeholder styling
    Font placeholderFont = new Font("Poppins", Font.ITALIC, 12);
    Color placeholderColor = Color.GRAY;
    
    movieTitle.setFont(placeholderFont);
    movieTitle.setForeground(placeholderColor);
    
    movieDescription.setFont(placeholderFont);
    movieDescription.setForeground(placeholderColor);
    
    movieDuration.setFont(placeholderFont);
    movieDuration.setForeground(placeholderColor);
    
    // Reset poster preview styling if needed
    posterPreview.setHorizontalAlignment(JLabel.CENTER);
    posterPreview.setVerticalAlignment(JLabel.CENTER);
}


private void showScheduleDialog(JTextArea schedulesArea) {
    JDialog scheduleDialog = new JDialog(this, "Select Schedule", true);
    scheduleDialog.setSize(400, 300);
    scheduleDialog.setLocationRelativeTo(this);
    scheduleDialog.setLayout(null);

    JDateChooser dateChooser = new JDateChooser();
    dateChooser.setDateFormatString("MM/dd/yyyy");
    dateChooser.setBounds(50, 50, 300, 30);
    scheduleDialog.add(dateChooser);

    JLabel timeLabel = new JLabel("Select Time:");
    timeLabel.setBounds(50, 100, 100, 30);
    scheduleDialog.add(timeLabel);

    JComboBox<String> timePicker = new JComboBox<>();
    for (int i = 1; i <= 12; i++) {
        timePicker.addItem(i + ":00 AM");
        timePicker.addItem(i + ":30 AM");
        timePicker.addItem(i + ":00 PM");
        timePicker.addItem(i + ":30 PM");
    }
    timePicker.setBounds(150, 100, 200, 30);
    scheduleDialog.add(timePicker);

    JButton submitButton = new JButton("Add Schedule");
    submitButton.setBounds(150, 150, 150, 40);
    submitButton.setBackground(new Color(34, 139, 34));
    submitButton.setForeground(Color.WHITE);
    submitButton.setFont(new Font("Poppins", Font.BOLD, 16));
    scheduleDialog.add(submitButton);

    submitButton.addActionListener(e -> {
        Date selectedDate = dateChooser.getDate();
        String selectedTime = (String) timePicker.getSelectedItem();

        if (selectedDate != null && selectedTime != null) {
            // Format the date to yyyy-MM-dd HH:mm:ss
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            String formattedDate = sdf.format(selectedDate);
            String fullDateTime = formattedDate + " " + selectedTime;

            // Add the formatted datetime to the schedules area
            schedulesArea.append(fullDateTime + "\n");
            scheduleDialog.dispose();
        } else {
            JOptionPane.showMessageDialog(scheduleDialog, "Please select both date and time.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    });

    scheduleDialog.setVisible(true);
}

    private String parseCinemaRoom(String selectedRoom) {
        if (selectedRoom.equals("Uptown Mall Ultra Cinema")) {
            return "5";
        } else if (selectedRoom.startsWith("Uptown Mall Cinema ")) {
            return selectedRoom.substring(selectedRoom.length() - 1);
        }
        return selectedRoom;
    }

    public static void main(String[] args) {
        new AddMovies();
    }
}
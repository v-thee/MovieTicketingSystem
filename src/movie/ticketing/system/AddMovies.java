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
import java.util.ArrayList;
import java.util.List;


public class AddMovies extends JFrame {
    private JTextField movieTitle;
    private JTextArea movieDescription;
    private JComboBox<String> ageRestriction, cinemaRooms;
    private JComboBox<String> cinemaRoomComboBox;
    private JTabbedPane tabbedPane;
    private JLabel posterPreview;
    private File selectedPosterFile;
    private List<String> schedules = new ArrayList<>();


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
        JTextArea selectedGenresArea = new JTextArea();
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

            int option = fileChooser.showOpenDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                selectedPosterFile = fileChooser.getSelectedFile();
                ImageIcon imageIcon = new ImageIcon(selectedPosterFile.getAbsolutePath());
                Image img = imageIcon.getImage().getScaledInstance(posterPreview.getWidth(), posterPreview.getHeight(), Image.SCALE_SMOOTH);
                posterPreview.setIcon(new ImageIcon(img));
            }
        });


        // Select Schedule Label
        JLabel selectScheduleLabel = new JLabel("Select Schedule:");
        selectScheduleLabel.setBounds(1000, 30, 200, 30);
        selectScheduleLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        panel.add(selectScheduleLabel);

        // Add Schedule Button (+)
        JButton addScheduleButton = new JButton("+");
        addScheduleButton.setBounds(1200, 30, 50, 30);
        addScheduleButton.setBackground(new Color(34, 139, 34)); // Dark Green
        addScheduleButton.setForeground(Color.WHITE);
        addScheduleButton.setFont(new Font("Poppins", Font.BOLD, 18));
        addScheduleButton.setFocusPainted(false);
        panel.add(addScheduleButton);

        // Edit Schedule Button
        JButton editScheduleButton = new JButton("Edit");
        editScheduleButton.setBounds(1250, 30, 100, 30);
        editScheduleButton.setBackground(new Color(34, 139, 34)); // Dark Green
        editScheduleButton.setForeground(Color.WHITE);
        editScheduleButton.setFont(new Font("Poppins", Font.BOLD, 18));
        editScheduleButton.setFocusPainted(false);
        panel.add(editScheduleButton);

        // Schedules Display Area
        JTextArea schedulesArea = new JTextArea();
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
        JComboBox<String> cinemaRoomComboBox = new JComboBox<>(cinemaRooms);
        cinemaRoomComboBox.setBounds(1000, 230, 300, 35);
        cinemaRoomComboBox.setFont(new Font("Poppins", Font.PLAIN, 16));
        cinemaRoomComboBox.setBackground(Color.WHITE);
        cinemaRoomComboBox.setForeground(Color.BLACK);
        cinemaRoomComboBox.setFocusable(false);
        cinemaRoomComboBox.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true));
        panel.add(cinemaRoomComboBox);

        JButton addButton = new JButton("Add Movie");
        addButton.setBounds(1000, 400, 200, 40);
        addButton.setBackground(new Color(70, 130, 180));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Poppins", Font.BOLD, 18));
        addButton.setFocusPainted(false);
        panel.add(addButton);
        
        

        return panel;
    }

    private JPanel createUpdateMoviePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(245, 245, 245));
        
        JLabel label = new JLabel("Update Movie Section (Coming Soon)");
        label.setFont(new Font("Poppins", Font.BOLD, 22));
        label.setBounds(500, 250, 500, 50);
        panel.add(label);

        return panel;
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
            String selectedSchedule = schedulesArea.getSelectedText();
            if (selectedSchedule == null || selectedSchedule.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a schedule to edit.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Create the dialog
            JDialog editScheduleDialog = new JDialog(this, "Edit Schedule", true);
            editScheduleDialog.setSize(400, 300);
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

            // Submit button
            JButton submitButton = new JButton("Update Schedule");
            submitButton.setBounds(150, 150, 150, 40);
            submitButton.setBackground(new Color(34, 139, 34)); // Dark Green
            submitButton.setForeground(Color.WHITE);
            submitButton.setFont(new Font("Poppins", Font.BOLD, 16));
            editScheduleDialog.add(submitButton);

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
                    String updatedSchedule = "Date: " + formattedDate + " | Time: " + selectedTime;
                    int index = schedulesArea.getText().indexOf(selectedSchedule);
                    if (index != -1) {
                        schedulesArea.replaceRange(updatedSchedule, index, index + selectedSchedule.length());
                    }

                    // Close the dialog
                    editScheduleDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(editScheduleDialog, "Please select both date and time.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            // Display the dialog
            editScheduleDialog.setVisible(true);
        }

// Add this action listener for the Edit button in the createAddMoviePanel method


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

package movie.ticketing.system;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.sql.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.util.ArrayList;

public class MovieManagement extends JFrame {
    // Colors for luxury theme
    private static final Color BACKGROUND_COLOR = new Color(15, 15, 15);
    private static final Color TEXT_COLOR = new Color(240, 240, 240);
    private static final Color ACCENT_COLOR = new Color(212, 175, 55); // Gold
    private static final Color SECONDARY_COLOR = new Color(50, 50, 50);
    private static final Color HOVER_COLOR = new Color(70, 70, 70);
    
    private JPanel mainPanel;
    private JTable movieTable;
    private DefaultTableModel tableModel;
    private JButton backButton;
    private Connection conn;
    private ArrayList<Movie> movieList;
    private JPanel detailsPanel;
    private JPanel editPanel;
    private int selectedMovieId;
    private JTextField titleField, ageRatingField, genreField, cinemaRoomField, durationField;
    private JTextArea descriptionArea;
    private JLabel posterLabel;
    private BufferedImage posterImage;
    private File selectedImageFile;
    private Font titleFont, mainFont, buttonFont;

    public MovieManagement() {
        // Set up JFrame
        setTitle("Cinema Elite - Movie Management");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Initialize fonts
        initializeFonts();
        
        // Set the look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            applyCustomLookAndFeel();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Initialize database connection
        initializeDB();
        
        // Initialize components
        initializeComponents();
        
        // Load movies from database
        loadMovies();
        
        setVisible(true);
    }
    
    private void initializeFonts() {
        titleFont = new Font("Segoe UI", Font.BOLD, 24);
        mainFont = new Font("Segoe UI", Font.PLAIN, 14);
        buttonFont = new Font("Segoe UI", Font.BOLD, 14);
    }
    
    private void applyCustomLookAndFeel() {
        // Custom UI settings
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("OptionPane.background", BACKGROUND_COLOR);
        UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
        UIManager.put("Label.foreground", TEXT_COLOR);
        UIManager.put("TextField.background", SECONDARY_COLOR);
        UIManager.put("TextField.foreground", TEXT_COLOR);
        UIManager.put("TextField.caretForeground", ACCENT_COLOR);
        UIManager.put("TextArea.background", SECONDARY_COLOR);
        UIManager.put("TextArea.foreground", TEXT_COLOR);
        UIManager.put("TextArea.caretForeground", ACCENT_COLOR);
        UIManager.put("Button.background", SECONDARY_COLOR);
        UIManager.put("Button.foreground", ACCENT_COLOR);
        UIManager.put("Button.select", HOVER_COLOR);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("ScrollPane.background", BACKGROUND_COLOR);
        UIManager.put("Table.background", SECONDARY_COLOR);
        UIManager.put("Table.foreground", TEXT_COLOR);
        UIManager.put("Table.selectionBackground", ACCENT_COLOR);
        UIManager.put("Table.selectionForeground", BACKGROUND_COLOR);
        UIManager.put("TableHeader.background", BACKGROUND_COLOR);
        UIManager.put("TableHeader.foreground", ACCENT_COLOR);
        UIManager.put("ComboBox.background", SECONDARY_COLOR);
        UIManager.put("ComboBox.foreground", TEXT_COLOR);
        UIManager.put("ComboBox.selectionBackground", ACCENT_COLOR);
        UIManager.put("ComboBox.selectionForeground", BACKGROUND_COLOR);
    }
    
    private void initializeDB() {
        try {
            // Establish database connection
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void initializeComponents() {
        // Set frame background
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Card Layout for switching between views
        mainPanel = new JPanel(new CardLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Create listing panel
        createListingPanel();
        
        // Create details panel
        createDetailsPanel();
        
        // Create edit panel
        createEditPanel();
        
        // Add main panel to frame
        add(mainPanel);
    }
    
    private void createListingPanel() {
        JPanel listingPanel = new JPanel(new BorderLayout(15, 15));
        listingPanel.setBackground(BACKGROUND_COLOR);
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel titleLabel = new JLabel("Movie Collection");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(ACCENT_COLOR);
        
        JButton addButton = createStyledButton("Add New Movie");
        //addButton.setIcon(new ImageIcon(getClass().getResource("/resources/icons/add.png")));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(addButton, BorderLayout.EAST);
        
        // Create table model
        String[] columns = {"ID", "Title", "Genre", "Duration", "Age Rating", "Cinema Room"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Create and style table
        movieTable = new JTable(tableModel);
        movieTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        movieTable.setRowHeight(40);
        movieTable.setFont(mainFont);
        movieTable.setBackground(SECONDARY_COLOR);
        movieTable.setForeground(TEXT_COLOR);
        movieTable.setSelectionBackground(ACCENT_COLOR);
        movieTable.setSelectionForeground(BACKGROUND_COLOR);
        movieTable.setShowGrid(false);
        movieTable.setIntercellSpacing(new Dimension(0, 0));
        
        // Style table header
        JTableHeader header = movieTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(BACKGROUND_COLOR);
        header.setForeground(ACCENT_COLOR);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR));
        
        // Hide ID column
        TableColumnModel columnModel = movieTable.getColumnModel();
        columnModel.getColumn(0).setMinWidth(0);
        columnModel.getColumn(0).setMaxWidth(0);
        columnModel.getColumn(0).setWidth(0);
        
        // Set column widths
        columnModel.getColumn(1).setPreferredWidth(250); // Title
        columnModel.getColumn(2).setPreferredWidth(150); // Genre
        columnModel.getColumn(3).setPreferredWidth(80);  // Duration
        columnModel.getColumn(4).setPreferredWidth(100); // Age Rating
        columnModel.getColumn(5).setPreferredWidth(120); // Cinema Room
        
        // Add event listener for table selection
        movieTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = movieTable.getSelectedRow();
                    if (row != -1) {
                        selectedMovieId = (int) tableModel.getValueAt(row, 0);
                        displayMovieDetails(selectedMovieId);
                    }
                }
            }
        });
        
        // Add table to scroll pane
        JScrollPane scrollPane = new JScrollPane(movieTable);
        scrollPane.setBackground(BACKGROUND_COLOR);
        scrollPane.getViewport().setBackground(SECONDARY_COLOR);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setBackground(BACKGROUND_COLOR);
        searchPanel.setBorder(new EmptyBorder(15, 0, 15, 0));
        
        JTextField searchField = new JTextField();
        searchField.setFont(mainFont);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        
        JButton searchButton = createStyledButton("Search");
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        
        // Add components to listing panel
        listingPanel.add(headerPanel, BorderLayout.NORTH);
        listingPanel.add(searchPanel, BorderLayout.SOUTH);
        listingPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add listing panel to main panel
        mainPanel.add(listingPanel, "listing");
    }
    
    private void createDetailsPanel() {
        detailsPanel = new JPanel(new BorderLayout(20, 20));
        detailsPanel.setBackground(BACKGROUND_COLOR);
        detailsPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel detailsHeaderLabel = new JLabel("Movie Details");
        detailsHeaderLabel.setFont(titleFont);
        detailsHeaderLabel.setForeground(ACCENT_COLOR);
        
        JButton backToListBtn = createStyledButton("Back to List");
        backToListBtn.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "listing");
        });
        
        headerPanel.add(detailsHeaderLabel, BorderLayout.WEST);
        headerPanel.add(backToListBtn, BorderLayout.EAST);
        
        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(30, 0));
        contentPanel.setBackground(BACKGROUND_COLOR);
        
        // Poster panel (left side)
        JPanel posterPanel = new JPanel(new BorderLayout());
        posterPanel.setBackground(BACKGROUND_COLOR);
        posterPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        posterLabel = new JLabel();
        posterLabel.setPreferredSize(new Dimension(240, 360));
        posterLabel.setHorizontalAlignment(JLabel.CENTER);
        posterLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        
        posterPanel.add(posterLabel, BorderLayout.CENTER);
        
        // Details panel (right side)
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(BACKGROUND_COLOR);
        infoPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Movie details labels
        JLabel titleLabel = new JLabel();
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(ACCENT_COLOR);
        
        JPanel infoRowsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        infoRowsPanel.setBackground(BACKGROUND_COLOR);
        
        JLabel genreLabel = createInfoLabel("Genre");
        JLabel ageRatingLabel = createInfoLabel("Age Rating");
        JLabel durationLabel = createInfoLabel("Duration");
        JLabel cinemaRoomLabel = createInfoLabel("Cinema Room");
        
        infoRowsPanel.add(genreLabel);
        infoRowsPanel.add(ageRatingLabel);
        infoRowsPanel.add(durationLabel);
        infoRowsPanel.add(cinemaRoomLabel);
        
        JLabel descriptionHeaderLabel = new JLabel("Description");
        descriptionHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        descriptionHeaderLabel.setForeground(ACCENT_COLOR);
        
        JTextArea descriptionLabel = new JTextArea();
        descriptionLabel.setEditable(false);
        descriptionLabel.setLineWrap(true);
        descriptionLabel.setWrapStyleWord(true);
        descriptionLabel.setFont(mainFont);
        descriptionLabel.setForeground(TEXT_COLOR);
        descriptionLabel.setBackground(BACKGROUND_COLOR);
        descriptionLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        JScrollPane descriptionScrollPane = new JScrollPane(descriptionLabel);
        descriptionScrollPane.setBorder(null);
        descriptionScrollPane.setBackground(BACKGROUND_COLOR);
        
        // Add components to info panel
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(20));
        infoPanel.add(infoRowsPanel);
        infoPanel.add(Box.createVerticalStrut(20));
        infoPanel.add(descriptionHeaderLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(descriptionScrollPane);
        
        // Add poster and info panels to content panel
        contentPanel.add(posterPanel, BorderLayout.WEST);
        contentPanel.add(infoPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        // Edit button
        JButton editBtn = createStyledButton("Edit");
        editBtn.addActionListener(e -> {
            prepareEditForm(selectedMovieId);
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "edit");
        });
        
        // Remove button
        JButton removeBtn = createStyledButton("Remove");
        removeBtn.addActionListener(e -> removeMovie(selectedMovieId));
        
        buttonPanel.add(editBtn);
        buttonPanel.add(removeBtn);
        
        // Add all components to details panel
        detailsPanel.add(headerPanel, BorderLayout.NORTH);
        detailsPanel.add(contentPanel, BorderLayout.CENTER);
        detailsPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Store references to labels for updating
        detailsPanel.putClientProperty("titleLabel", titleLabel);
        detailsPanel.putClientProperty("genreLabel", genreLabel);
        detailsPanel.putClientProperty("ageRatingLabel", ageRatingLabel);
        detailsPanel.putClientProperty("durationLabel", durationLabel);
        detailsPanel.putClientProperty("cinemaRoomLabel", cinemaRoomLabel);
        detailsPanel.putClientProperty("descriptionLabel", descriptionLabel);
        
        // Add details panel to main panel
        mainPanel.add(detailsPanel, "details");
    }
    
    private JLabel createInfoLabel(String labelName) {
        JLabel label = new JLabel();
        label.setFont(mainFont);
        label.setForeground(TEXT_COLOR);
        return label;
    }
    
    private void createEditPanel() {
        editPanel = new JPanel(new BorderLayout(20, 20));
        editPanel.setBackground(BACKGROUND_COLOR);
        editPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        JLabel editHeaderLabel = new JLabel("Edit Movie");
        editHeaderLabel.setFont(titleFont);
        editHeaderLabel.setForeground(ACCENT_COLOR);
        
        headerPanel.add(editHeaderLabel, BorderLayout.WEST);
        
        // Form panel
        JPanel formPanel = new JPanel(new BorderLayout(30, 0));
        formPanel.setBackground(BACKGROUND_COLOR);
        
        // Poster panel (left side)
        JPanel posterPanel = new JPanel(new BorderLayout(0, 10));
        posterPanel.setBackground(BACKGROUND_COLOR);
        posterPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        posterPanel.setPreferredSize(new Dimension(260, 400));
        
        JLabel posterPreviewLabel = new JLabel();
        posterPreviewLabel.setPreferredSize(new Dimension(240, 360));
        posterPreviewLabel.setBackground(SECONDARY_COLOR);
        posterPreviewLabel.setHorizontalAlignment(JLabel.CENTER);
        posterPreviewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        
        JButton selectImageBtn = createStyledButton("Change Poster");
        selectImageBtn.addActionListener(e -> selectImage());
        
        posterPanel.add(posterPreviewLabel, BorderLayout.CENTER);
        posterPanel.add(selectImageBtn, BorderLayout.SOUTH);
        
        // Fields panel (right side)
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setBackground(BACKGROUND_COLOR);
        fieldsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create form fields
        JPanel titleFieldPanel = createFormFieldPanel("Title");
        titleField = createStyledTextField(30);
        titleFieldPanel.add(titleField);
        
        JPanel genreFieldPanel = createFormFieldPanel("Genre");
        genreField = createStyledTextField(20);
        genreFieldPanel.add(genreField);
        
        JPanel ageRatingFieldPanel = createFormFieldPanel("Age Rating");
        ageRatingField = createStyledTextField(10);
        ageRatingFieldPanel.add(ageRatingField);
        
        JPanel cinemaRoomFieldPanel = createFormFieldPanel("Cinema Room");
        cinemaRoomField = createStyledTextField(10);
        cinemaRoomFieldPanel.add(cinemaRoomField);
        
        JPanel durationFieldPanel = createFormFieldPanel("Duration");
        durationField = createStyledTextField(10);
        durationFieldPanel.add(durationField);
        
        JPanel descriptionFieldPanel = createFormFieldPanel("Description");
        descriptionArea = new JTextArea(5, 30);
        descriptionArea.setFont(mainFont);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(SECONDARY_COLOR);
        descriptionArea.setForeground(TEXT_COLOR);
        descriptionArea.setCaretColor(ACCENT_COLOR);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setBorder(null);
        descriptionFieldPanel.add(descScrollPane);
        
        // Add fields to panel
        fieldsPanel.add(titleFieldPanel);
        fieldsPanel.add(Box.createVerticalStrut(15));
        fieldsPanel.add(genreFieldPanel);
        fieldsPanel.add(Box.createVerticalStrut(15));
        
        // Horizontal panel for small fields
        JPanel smallFieldsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        smallFieldsPanel.setBackground(BACKGROUND_COLOR);
        smallFieldsPanel.add(ageRatingFieldPanel);
        smallFieldsPanel.add(durationFieldPanel);
        smallFieldsPanel.add(cinemaRoomFieldPanel);
        
        fieldsPanel.add(smallFieldsPanel);
        fieldsPanel.add(Box.createVerticalStrut(15));
        fieldsPanel.add(descriptionFieldPanel);
        
        // Add panels to form panel
        formPanel.add(posterPanel, BorderLayout.WEST);
        formPanel.add(fieldsPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        // Cancel button
        JButton cancelBtn = createStyledButton("Cancel");
        cancelBtn.addActionListener(e -> {
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "details");
        });
        
        // Save button
        JButton saveBtn = createStyledButton("Save Changes");
        saveBtn.addActionListener(e -> saveMovie());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        
        // Add all components to edit panel
        editPanel.add(headerPanel, BorderLayout.NORTH);
        editPanel.add(formPanel, BorderLayout.CENTER);
        editPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Store reference to poster label
        editPanel.putClientProperty("posterPreviewLabel", posterPreviewLabel);
        
        // Add edit panel to main panel
        mainPanel.add(editPanel, "edit");
    }
    
    private JPanel createFormFieldPanel(String labelText) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(BACKGROUND_COLOR);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(ACCENT_COLOR);
        
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }
    
    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(mainFont);
        field.setBackground(SECONDARY_COLOR);
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(ACCENT_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        return field;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(buttonFont);
        button.setForeground(BACKGROUND_COLOR);
        button.setBackground(ACCENT_COLOR);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(232, 195, 75)); // Lighter gold
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT_COLOR);
            }
        });
        
        return button;
    }
    
    private void loadMovies() {
        try {
            // Clear existing data
            tableModel.setRowCount(0);
            movieList = new ArrayList<>();
            
            // Prepare SQL query
            String query = "SELECT * FROM movies";
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery();
            
            // Process results
            while (rs.next()) {
                int id = rs.getInt("movie_id");
                String title = rs.getString("title");
                String description = rs.getString("description");
                String ageRating = rs.getString("age_rating");
                String genre = rs.getString("genre");
                String cinemaRoom = rs.getString("cinema_room");
                String duration = rs.getString("duration");
                
                // Get poster image if available
                BufferedImage poster = null;
                Blob blob = rs.getBlob("poster");
                if (blob != null) {
                    InputStream is = blob.getBinaryStream();
                    poster = ImageIO.read(is);
                }
                
                // Create Movie object
                Movie movie = new Movie(id, title, description, ageRating, genre, cinemaRoom, duration, poster);
                movieList.add(movie);
                
                // Add to table model
                Object[] row = {id, title, genre, duration, ageRating, cinemaRoom};
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            
        } catch (SQLException | IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading movies: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void displayMovieDetails(int movieId) {
        // Find selected movie
        Movie selectedMovie = null;
        for (Movie movie : movieList) {
            if (movie.getId() == movieId) {
                selectedMovie = movie;
                break;
            }
        }
        
        if (selectedMovie == null) {
            JOptionPane.showMessageDialog(this, "Movie not found",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get label references
        JLabel titleLabel = (JLabel) detailsPanel.getClientProperty("titleLabel");
        JLabel genreLabel = (JLabel) detailsPanel.getClientProperty("genreLabel");
        JLabel ageRatingLabel = (JLabel) detailsPanel.getClientProperty("ageRatingLabel");
        JLabel durationLabel = (JLabel) detailsPanel.getClientProperty("durationLabel");
        JLabel cinemaRoomLabel = (JLabel) detailsPanel.getClientProperty("cinemaRoomLabel");
        JTextArea descriptionLabel = (JTextArea) detailsPanel.getClientProperty("descriptionLabel");
        
        // Update labels with movie details
        titleLabel.setText(selectedMovie.getTitle());
        genreLabel.setText("Genre: " + selectedMovie.getGenre());
        ageRatingLabel.setText("Age Rating: " + selectedMovie.getAgeRating());
        durationLabel.setText("Duration: " + selectedMovie.getDuration());
        cinemaRoomLabel.setText("Cinema Room: " + selectedMovie.getCinemaRoom());
        descriptionLabel.setText(selectedMovie.getDescription());
        
        // Update poster
        BufferedImage poster = selectedMovie.getPoster();
        if (poster != null) {
            Image scaledImage = poster.getScaledInstance(230, 350, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(scaledImage);
            posterLabel.setIcon(icon);
            posterLabel.setText("");
        } else {
            posterLabel.setIcon(null);
            posterLabel.setText("No Image Available");
            posterLabel.setForeground(TEXT_COLOR);
        }
        
        // Show details panel
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        cl.show(mainPanel, "details");
    }
    
    private void prepareEditForm(int movieId) {
        // Find selected movie
        Movie selectedMovie = null;
        for (Movie movie : movieList) {
            if (movie.getId() == movieId) {
                selectedMovie = movie;
                break;
            }
        }
        
        if (selectedMovie == null) {
            JOptionPane.showMessageDialog(this, "Movie not found",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Fill form with movie details
        titleField.setText(selectedMovie.getTitle());
        ageRatingField.setText(selectedMovie.getAgeRating());
        genreField.setText(selectedMovie.getGenre());
        cinemaRoomField.setText(selectedMovie.getCinemaRoom());
        durationField.setText(selectedMovie.getDuration());
        descriptionArea.setText(selectedMovie.getDescription());
        
        // Set poster image
        posterImage = selectedMovie.getPoster();
        selectedImageFile = null;
        
        // Update poster preview
        JLabel posterPreviewLabel = (JLabel) editPanel.getClientProperty("posterPreviewLabel");
        if (posterImage != null) {
            Image scaledImage = posterImage.getScaledInstance(230, 350, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(scaledImage);
            posterPreviewLabel.setIcon(icon);
            posterPreviewLabel.setText("");
        } else {
            posterPreviewLabel.setIcon(null);
            posterPreviewLabel.setText("No Image Selected");
            posterPreviewLabel.setForeground(TEXT_COLOR);
        }
    }
    
    private void selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif"));
        
        int result = fileChooser.showOpenDialog(this);
        //int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fileChooser.getSelectedFile();
            try {
                posterImage = ImageIO.read(selectedImageFile);
                JLabel posterPreviewLabel = (JLabel) editPanel.getClientProperty("posterPreviewLabel");
                if (posterImage != null) {
                    Image scaledImage = posterImage.getScaledInstance(230, 350, Image.SCALE_SMOOTH);
                    ImageIcon icon = new ImageIcon(scaledImage);
                    posterPreviewLabel.setIcon(icon);
                    posterPreviewLabel.setText("");
                }
                JOptionPane.showMessageDialog(this, "Image selected: " + selectedImageFile.getName(),
                        "Image Selected", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading image: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    private void saveMovie() {
        try {
            // Validate form
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title is required",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String description = descriptionArea.getText().trim();
            String ageRating = ageRatingField.getText().trim();
            String genre = genreField.getText().trim();
            String cinemaRoom = cinemaRoomField.getText().trim();
            String duration = durationField.getText().trim();
            
            // Prepare SQL query
            String query = "UPDATE movies SET title=?, description=?, age_rating=?, genre=?, cinema_room=?, duration=?";
            
            // Add poster parameter if a new image was selected
            if (selectedImageFile != null) {
                query += ", poster=?";
            }
            
            query += " WHERE movie_id=?";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, ageRating);
            pstmt.setString(4, genre);
            pstmt.setString(5, cinemaRoom);
            pstmt.setString(6, duration);
            
            int paramIndex = 7;
            if (selectedImageFile != null) {
                FileInputStream fis = new FileInputStream(selectedImageFile);
                pstmt.setBinaryStream(paramIndex++, fis, (int) selectedImageFile.length());
            }
            
            pstmt.setInt(paramIndex, selectedMovieId);
            
            // Execute update
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Movie updated successfully",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Reload movies
                loadMovies();
                
                // Show details for updated movie
                displayMovieDetails(selectedMovieId);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update movie",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException | IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating movie: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void removeMovie(int movieId) {
        // Confirm deletion with styled dialog
        UIManager.put("OptionPane.background", BACKGROUND_COLOR);
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
        UIManager.put("OptionPane.buttonFont", buttonFont);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove this movie?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        try {
            // First, save to history table
            saveToHistory(movieId);
            
            // Then delete from movies table
            String query = "DELETE FROM movies WHERE movie_id=?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, movieId);
            
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Movie removed successfully",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Reload movies
                loadMovies();
                
                // Go back to listing
                CardLayout cl = (CardLayout) mainPanel.getLayout();
                cl.show(mainPanel, "listing");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to remove movie",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error removing movie: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void saveToHistory(int movieId) throws SQLException {
        // Find selected movie
        Movie selectedMovie = null;
        for (Movie movie : movieList) {
            if (movie.getId() == movieId) {
                selectedMovie = movie;
                break;
            }
        }
        
        if (selectedMovie == null) {
            return;
        }
        
        // Create history table if it doesn't exist
        Statement stmt = conn.createStatement();
        String createTableQuery = "CREATE TABLE IF NOT EXISTS movie_history (" +
                "history_id INT PRIMARY KEY AUTO_INCREMENT, " +
                "movie_id INT, " +
                "title VARCHAR(200) NOT NULL, " +
                "description TEXT, " +
                "age_rating VARCHAR(50), " +
                "genre VARCHAR(500), " +
                "cinema_room VARCHAR(10), " +
                "duration VARCHAR(20), " +
                "removed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        stmt.executeUpdate(createTableQuery);
        stmt.close();
        
        // Insert into history table
        String insertQuery = "INSERT INTO movie_history (movie_id, title, description, age_rating, genre, cinema_room, duration) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(insertQuery);
        pstmt.setInt(1, selectedMovie.getId());
        pstmt.setString(2, selectedMovie.getTitle());
        pstmt.setString(3, selectedMovie.getDescription());
        pstmt.setString(4, selectedMovie.getAgeRating());
        pstmt.setString(5, selectedMovie.getGenre());
        pstmt.setString(6, selectedMovie.getCinemaRoom());
        pstmt.setString(7, selectedMovie.getDuration());
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Inner class to store movie data
    private class Movie {
        private int id;
        private String title;
        private String description;
        private String ageRating;
        private String genre;
        private String cinemaRoom;
        private String duration;
        private BufferedImage poster;
        
        public Movie(int id, String title, String description, String ageRating, String genre, 
                     String cinemaRoom, String duration, BufferedImage poster) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.ageRating = ageRating;
            this.genre = genre;
            this.cinemaRoom = cinemaRoom;
            this.duration = duration;
            this.poster = poster;
        }
        
        public int getId() {
            return id;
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
        
        public String getGenre() {
            return genre;
        }
        
        public String getCinemaRoom() {
            return cinemaRoom;
        }
        
        public String getDuration() {
            return duration;
        }
        
        public BufferedImage getPoster() {
            return poster;
        }
    }
    
    // Main method for testing
    public static void main(String[] args) {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(MovieManagement::new);
    }
}
package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

public class Payment extends JFrame {
    // Main panels
    private JPanel mainPanel;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    
    // Payment method selection components
    private JPanel paymentMethodPanel;
    private JRadioButton gcashButton;
    private JRadioButton cardButton;
    
    // Card type selection components
    private JPanel cardTypePanel;
    private JComboBox<String> cardTypeComboBox;
    
    // Card details panels
    private JPanel cardDetailsPanel;
    private JTextField cardholderNameField;
    private JTextField cardNumberField;
    private JComboBox<String> expiryMonthCombo;
    private JComboBox<String> expiryYearCombo;
    private JPasswordField cvvField;
    private JComboBox<String> cardIssuerCombo;
    
    // GCash components
    private JPanel gcashPanel;
    private JTextField gcashNumberField;
    
    // Common components
    private JButton confirmButton;
    private JButton cancelButton;
    private JLabel totalAmountLabel;
    
    // Colors for the luxury theme
    private final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private final Color PRIMARY_COLOR = new Color(212, 175, 55); // Gold
    private final Color TEXT_COLOR = new Color(240, 240, 240);
    private final Color PANEL_COLOR = new Color(30, 30, 30);
    private final Color FIELD_BACKGROUND = new Color(45, 45, 45);
    
    // Payment details
    private double totalAmount;
    private String selectedSeat;
    
    public Payment(double amount, String seat) {
        this.totalAmount = amount;
        this.selectedSeat = seat;
        
        setTitle("Complete Your Payment");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Initialize card layout
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        initializeComponents();
        setupLayout();
        addActionListeners();
        
        // Set the initial card to show
        cardLayout.show(cardPanel, "paymentMethod");
        
        setVisible(true);
    }
    
    private void initializeComponents() {
        // Main panel
        mainPanel = new JPanel();
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Payment method panel
        paymentMethodPanel = createPanel("Select Payment Method");
        
        // Radio buttons for payment method
        gcashButton = createRadioButton("E-Wallet: GCash");
        cardButton = createRadioButton("Card Payment");
        
        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(gcashButton);
        paymentGroup.add(cardButton);
        
        // Card type panel
        cardTypePanel = createPanel("Select Card Type");
        
        // Card type combo box
        String[] cardTypes = {"Credit Card", "Debit Card", "Prepaid Card", "Virtual Card"};
        cardTypeComboBox = createComboBox(cardTypes);
        
        // Card details panel
        cardDetailsPanel = createPanel("Enter Card Details");
        
        // Card details fields
        cardholderNameField = createTextField("Cardholder Name");
        cardNumberField = createTextField("Card Number");
        
        // Month combo box
        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        expiryMonthCombo = createComboBox(months);
        
        // Year combo box
        String[] years = new String[10];
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        for (int i = 0; i < 10; i++) {
            years[i] = String.valueOf(currentYear + i);
        }
        expiryYearCombo = createComboBox(years);
        
        // CVV field
        cvvField = new JPasswordField(3);
        cvvField.setBackground(FIELD_BACKGROUND);
        cvvField.setForeground(TEXT_COLOR);
        cvvField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        cvvField.setCaretColor(TEXT_COLOR);
        
        // Card issuer combo
        Map<String, String[]> issuers = new HashMap<>();
        issuers.put("Credit Card", new String[]{"BDO", "BPI", "Metrobank", "Security Bank", "RCBC", 
                "UnionBank", "EastWest", "HSBC", "Citibank"});
        issuers.put("Debit Card", new String[]{"BDO ATM/Debit Card", "BPI Debit Mastercard", 
                "Metrobank Debit Card", "UnionBank EON", "Landbank Visa Debit"});
        issuers.put("Prepaid Card", new String[]{"GCash Mastercard", "Maya Visa/Mastercard", 
                "BDO Cash Card", "UnionBank Prepaid Card", "RCBC MyWallet"});
        issuers.put("Virtual Card", new String[]{"GCash Amex Virtual Pay", "GCash Visa/Mastercard", 
                "Maya Virtual Card", "UnionBank Virtual Card", "BPI eCredit"});
        
        cardIssuerCombo = createComboBox(issuers.get("Credit Card"));
        
        // GCash panel
        gcashPanel = createPanel("GCash Payment");
        
        // GCash number field
        gcashNumberField = createTextField("GCash Mobile Number");
        
        // Buttons
        confirmButton = createButton("Confirm Payment");
        cancelButton = createButton("Cancel");
        
        // Total amount label
        totalAmountLabel = new JLabel("Total Amount: ₱" + String.format("%.2f", totalAmount));
        totalAmountLabel.setForeground(PRIMARY_COLOR);
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
    }
    
    private void setupLayout() {
        // Set the main layout
        setLayout(new BorderLayout());
        mainPanel.setLayout(new BorderLayout());
        
        // Add top header with title and amount
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel titleLabel = new JLabel("Complete Your Payment");
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(totalAmountLabel, BorderLayout.EAST);
        
        // Add seat info
        JLabel seatInfoLabel = new JLabel("Selected Seat: " + selectedSeat);
        seatInfoLabel.setForeground(TEXT_COLOR);
        seatInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JPanel seatPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        seatPanel.setBackground(BACKGROUND_COLOR);
        seatPanel.add(seatInfoLabel);
        headerPanel.add(seatPanel, BorderLayout.SOUTH);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Setup payment method panel
        JPanel methodContent = new JPanel(new GridLayout(3, 1, 10, 15));
        methodContent.setBackground(PANEL_COLOR);
        methodContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel selectMethodLabel = new JLabel("Please select your payment method:");
        selectMethodLabel.setForeground(TEXT_COLOR);
        selectMethodLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        methodContent.add(selectMethodLabel);
        methodContent.add(gcashButton);
        methodContent.add(cardButton);
        
        paymentMethodPanel.add(methodContent, BorderLayout.CENTER);
        
        // Setup card type panel
        JPanel typeContent = new JPanel(new GridLayout(2, 1, 10, 15));
        typeContent.setBackground(PANEL_COLOR);
        typeContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel selectTypeLabel = new JLabel("Please select your card type:");
        selectTypeLabel.setForeground(TEXT_COLOR);
        selectTypeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        typeContent.add(selectTypeLabel);
        typeContent.add(cardTypeComboBox);
        
        cardTypePanel.add(typeContent, BorderLayout.CENTER);
        
        // Setup card details panel
        JPanel detailsContent = new JPanel(new GridLayout(7, 1, 10, 15));
        detailsContent.setBackground(PANEL_COLOR);
        detailsContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel cardDetailsLabel = new JLabel("Enter your card details:");
        cardDetailsLabel.setForeground(TEXT_COLOR);
        cardDetailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        detailsContent.add(cardDetailsLabel);
        detailsContent.add(cardholderNameField);
        detailsContent.add(cardNumberField);
        
        JPanel expiryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        expiryPanel.setBackground(PANEL_COLOR);
        
        JLabel expiryLabel = new JLabel("Expiration Date:");
        expiryLabel.setForeground(TEXT_COLOR);
        expiryPanel.add(expiryLabel);
        expiryPanel.add(expiryMonthCombo);
        
        JLabel slashLabel = new JLabel("/");
        slashLabel.setForeground(TEXT_COLOR);
        expiryPanel.add(slashLabel);
        
        expiryPanel.add(expiryYearCombo);
        
        detailsContent.add(expiryPanel);
        
        JPanel cvvPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cvvPanel.setBackground(PANEL_COLOR);
        
        JLabel cvvLabel = new JLabel("CVV/Security Code:");
        cvvLabel.setForeground(TEXT_COLOR);
        cvvPanel.add(cvvLabel);
        cvvPanel.add(cvvField);
        
        detailsContent.add(cvvPanel);
        
        JPanel issuerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        issuerPanel.setBackground(PANEL_COLOR);
        
        JLabel issuerLabel = new JLabel("Card Issuer:");
        issuerLabel.setForeground(TEXT_COLOR);
        issuerPanel.add(issuerLabel);
        issuerPanel.add(cardIssuerCombo);
        
        detailsContent.add(issuerPanel);
        
        cardDetailsPanel.add(detailsContent, BorderLayout.CENTER);
        
        // Setup GCash panel
        JPanel gcashContent = new JPanel(new GridLayout(3, 1, 10, 15));
        gcashContent.setBackground(PANEL_COLOR);
        gcashContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel gcashLabel = new JLabel("Enter your GCash details:");
        gcashLabel.setForeground(TEXT_COLOR);
        gcashLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        gcashContent.add(gcashLabel);
        gcashContent.add(gcashNumberField);
        
        JPanel instructionPanel = new JPanel(new BorderLayout());
        instructionPanel.setBackground(PANEL_COLOR);
        
        JLabel instructionLabel = new JLabel("<html>You will receive an OTP to complete your payment via the GCash app.</html>");
        instructionLabel.setForeground(new Color(180, 180, 180));
        instructionLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        
        instructionPanel.add(instructionLabel, BorderLayout.CENTER);
        gcashContent.add(instructionPanel);
        
        gcashPanel.add(gcashContent, BorderLayout.CENTER);
        
        // Setup button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(confirmButton);
        
        // Add panels to card layout
        cardPanel.add(paymentMethodPanel, "paymentMethod");
        cardPanel.add(cardTypePanel, "cardType");
        cardPanel.add(cardDetailsPanel, "cardDetails");
        cardPanel.add(gcashPanel, "gcash");
        
        // Add card panel and button panel to main panel
        mainPanel.add(cardPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Add main panel to frame
        add(mainPanel);
    }
    
    private void addActionListeners() {
        // Payment method selection
        gcashButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "gcash");
            updateConfirmButtonAction("gcash");
        });
        
        cardButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "cardType");
            updateConfirmButtonAction("next");
        });
        
        // Card type selection
        cardTypeComboBox.addActionListener(e -> {
            String selectedType = (String) cardTypeComboBox.getSelectedItem();
            Map<String, String[]> issuers = new HashMap<>();
            issuers.put("Credit Card", new String[]{"BDO", "BPI", "Metrobank", "Security Bank", "RCBC", 
                    "UnionBank", "EastWest", "HSBC", "Citibank"});
            issuers.put("Debit Card", new String[]{"BDO ATM/Debit Card", "BPI Debit Mastercard", 
                    "Metrobank Debit Card", "UnionBank EON", "Landbank Visa Debit"});
            issuers.put("Prepaid Card", new String[]{"GCash Mastercard", "Maya Visa/Mastercard", 
                    "BDO Cash Card", "UnionBank Prepaid Card", "RCBC MyWallet"});
            issuers.put("Virtual Card", new String[]{"GCash Amex Virtual Pay", "GCash Visa/Mastercard", 
                    "Maya Virtual Card", "UnionBank Virtual Card", "BPI eCredit"});
            
            cardIssuerCombo.removeAllItems();
            for (String issuer : issuers.get(selectedType)) {
                cardIssuerCombo.addItem(issuer);
            }
        });
        
        // Cancel button
        cancelButton.addActionListener(e -> dispose());
        
        // Initial confirm button action
        updateConfirmButtonAction("next");
    }
    
private void processGcashPayment() {
    // Validate GCash number
    if (gcashNumberField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Please enter your GCash mobile number.",
            "Validation Error",
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    String gcashNumber = gcashNumberField.getText().trim();
    if (!gcashNumber.matches("\\d{11}") || !gcashNumber.startsWith("09")) {
        JOptionPane.showMessageDialog(this,
            "Please enter a valid GCash mobile number (e.g., 09XXXXXXXXX).",
            "Validation Error",
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Create a panel for the QR code and instructions
    JPanel qrPanel = new JPanel(new BorderLayout());
    qrPanel.setBackground(BACKGROUND_COLOR);
    qrPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    // Try to load the GCash QR code image
    ImageIcon qrIcon = loadGCashQRImage();
    if (qrIcon == null) {
        // If image not found, show error and return
        JOptionPane.showMessageDialog(this,
            "GCash QR code image not found.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Scale the image if needed
    Image scaledImage = qrIcon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
    qrIcon = new ImageIcon(scaledImage);

    JLabel qrLabel = new JLabel(qrIcon);
    qrLabel.setHorizontalAlignment(JLabel.CENTER);
    qrPanel.add(qrLabel, BorderLayout.CENTER);

    // Add instruction text with the required message
    JLabel instructionLabel = new JLabel(
        "<html><center><h2 style='color:" + colorToHex(PRIMARY_COLOR) + "'>GCash Payment</h2>" +
        "<p style='color:" + colorToHex(TEXT_COLOR) + "'>Kindly complete your payment within 15 minutes to continue your reservation.</p>" +
        "<p style='color:" + colorToHex(TEXT_COLOR) + "'>Failure to pay within 15 minutes leads to cancellation of your reservation.</p></center></html>");
    instructionLabel.setHorizontalAlignment(JLabel.CENTER);
    instructionLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
    qrPanel.add(instructionLabel, BorderLayout.NORTH);

    // Add OK button
    JButton okButton = createButton("OK");
    okButton.addActionListener(e -> {
        // Return to MovieShowing class
        returnToMovieShowing();
    });

    JPanel buttonPanel = new JPanel();
    buttonPanel.setBackground(BACKGROUND_COLOR);
    buttonPanel.add(okButton);
    qrPanel.add(buttonPanel, BorderLayout.SOUTH);

    // Create a dialog to show the QR code
    JDialog qrDialog = new JDialog(this, "GCash Payment", true);
    qrDialog.setContentPane(qrPanel);
    qrDialog.pack();
    qrDialog.setLocationRelativeTo(this);
    qrDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    qrDialog.setVisible(true);
}

private ImageIcon loadGCashQRImage() {
    try {
        // Try to load from file system
        java.io.File file = new java.io.File("/movie/ticketing/system/icons/GCash-QR-Code.jpg");
        if (file.exists()) {
            return new ImageIcon(file.getAbsolutePath());
        }
        
        // Try to load from resources
        java.net.URL imageURL = getClass().getResource("/movie/ticketing/system/icons/GCash-QR-Code.jpg");
        if (imageURL != null) {
            return new ImageIcon(imageURL);
        }
        
        // Try alternative resource loading
        imageURL = getClass().getClassLoader().getResource("/movie/ticketing/system/icons/GCash-QR-Code.jpg");
        if (imageURL != null) {
            return new ImageIcon(imageURL);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

private void returnToMovieShowing() {
    // Close the payment window
    this.dispose();
    
    // Open the MovieShowing window
    try {
        // Using reflection to avoid direct dependency
        Class<?> movieShowingClass = Class.forName("movie.ticketing.system.MovieShowing");
        java.awt.EventQueue.invokeLater(() -> {
            try {
                movieShowingClass.getConstructor().newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    } catch (ClassNotFoundException e) {
        JOptionPane.showMessageDialog(this,
            "Could not return to movie selection screen.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

private String colorToHex(Color color) {
    return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
}
    
    private void updateConfirmButtonAction(String action) {
        // Remove existing action listeners
        for (ActionListener al : confirmButton.getActionListeners()) {
            confirmButton.removeActionListener(al);
        }
        
        // Set new action listener based on current state
        switch (action) {
            case "next":
                confirmButton.setText("Next");
                confirmButton.addActionListener(e -> {
                    cardLayout.show(cardPanel, "cardDetails");
                    updateConfirmButtonAction("confirm");
                });
                break;
            case "confirm":
                confirmButton.setText("Confirm Payment");
                confirmButton.addActionListener(e -> processPayment());
                break;
            case "gcash":
                confirmButton.setText("Confirm Payment");
                confirmButton.addActionListener(e -> processGcashPayment());
                break;
        }
    }
    
    private void processPayment() {
        // Validate card details
        if (cardholderNameField.getText().trim().isEmpty() ||
            cardNumberField.getText().trim().isEmpty() ||
            new String(cvvField.getPassword()).trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this,
                "Please fill all required fields.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validate card number (simple check)
        String cardNumber = cardNumberField.getText().replaceAll("\\s+", "");
        if (!cardNumber.matches("\\d{16}")) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid 16-digit card number.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Display success message
        JOptionPane.showMessageDialog(this,
            "Payment successful!\nAmount: ₱" + String.format("%.2f", totalAmount) +
            "\nThank you for your purchase.",
            "Payment Confirmation",
            JOptionPane.INFORMATION_MESSAGE);
        
        dispose();
    }
    
    /*private void processGcashPayment() {
        // Validate GCash number
        if (gcashNumberField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your GCash mobile number.",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String gcashNumber = gcashNumberField.getText().trim();
        if (!gcashNumber.matches("\\d{11}") || !gcashNumber.startsWith("09")) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid GCash mobile number (e.g., 09XXXXXXXXX).",
                "Validation Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Display success message with OTP note
        JOptionPane.showMessageDialog(this,
            "GCash payment initiated!\nAmount: ₱" + String.format("%.2f", totalAmount) +
            "\nPlease check your GCash app for the OTP to complete your payment.",
            "Payment Confirmation",
            JOptionPane.INFORMATION_MESSAGE);
        
        dispose();
    }*/
    
    // Helper methods for creating UI components with consistent styling
    private JPanel createPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        return panel;
    }
    
    private JRadioButton createRadioButton(String text) {
        JRadioButton radioButton = new JRadioButton(text);
        radioButton.setForeground(TEXT_COLOR);
        radioButton.setBackground(PANEL_COLOR);
        radioButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        radioButton.setFocusPainted(false);
        
        return radioButton;
    }
    
    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBackground(FIELD_BACKGROUND);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ((JComponent) comboBox.getRenderer()).setBackground(FIELD_BACKGROUND);
        ((JComponent) comboBox.getRenderer()).setForeground(TEXT_COLOR);
        
        return comboBox;
    }
    
    private JTextField createTextField(String placeholder) {
        JTextField textField = new JTextField(20);
        textField.setBackground(FIELD_BACKGROUND);
        textField.setForeground(TEXT_COLOR);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        textField.setCaretColor(TEXT_COLOR);
        
        // Add placeholder text
        TextPrompt prompt = new TextPrompt(placeholder, textField);
        prompt.setForeground(new Color(150, 150, 150));
        prompt.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        
        return textField;
    }
    
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(BACKGROUND_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(230, 190, 60)); // Lighter gold
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }
    
    // Utility class for text field placeholders
    class TextPrompt extends JLabel implements FocusListener {
        private JTextField textField;
        
        public TextPrompt(String text, JTextField textField) {
            this.textField = textField;
            setText(text);
            setVisible(true);
            
            textField.addFocusListener(this);
            
            textField.setLayout(new BorderLayout());
            textField.add(this);
        }
        
        @Override
        public void focusGained(FocusEvent e) {
            setVisible(textField.getText().isEmpty());
        }
        
        @Override
        public void focusLost(FocusEvent e) {
            setVisible(textField.getText().isEmpty());
        }
    }
    
    // Main method for testing
    public static void main(String[] args) {
        // Set look and feel to system
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create payment frame for testing
        SwingUtilities.invokeLater(() -> {
            new Payment(1500.00, "A5");
        });
    }
}
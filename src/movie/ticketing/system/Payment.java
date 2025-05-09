// --- START OF UPDATED Payment.java (Direct Confirmation Flow) ---
package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class Payment extends JFrame {
    // UI Components (as previously defined)
    private JPanel mainPanel;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private JPanel paymentMethodPanel;
    private JRadioButton gcashButton;
    private JRadioButton cardButton;
    private JPanel cardTypePanel;
    private JComboBox<String> cardTypeComboBox;
    private JPanel cardDetailsPanel;
    private JTextField cardholderNameField;
    private JTextField cardNumberField;
    private JComboBox<String> expiryMonthCombo;
    private JComboBox<String> expiryYearCombo;
    private JPasswordField cvvField;
    private JComboBox<String> cardIssuerCombo;
    private JPanel gcashPanel;
    private JTextField gcashNumberField;
    private JButton confirmButton;
    private JButton cancelButton;
    private JLabel totalAmountLabel;

    // Colors (as previously defined)
    private final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private final Color PRIMARY_COLOR = new Color(212, 175, 55); // Gold
    private final Color TEXT_COLOR = new Color(240, 240, 240);
    private final Color PANEL_COLOR = new Color(30, 30, 30);
    private final Color FIELD_BACKGROUND = new Color(45, 45, 45);

    // Payment details
    private double totalAmount;
    private String selectedSeatInfo;
    private List<Integer> pendingBookingIds;
    private int userId;

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public Payment(double amount, String seatInfo, List<Integer> bookingIds, int currentUserId) {
        this.totalAmount = amount;
        this.selectedSeatInfo = seatInfo;
        this.pendingBookingIds = new ArrayList<>(bookingIds); // Defensive copy
        this.userId = currentUserId;

        System.out.println("Payment screen initialized. Amount: " + totalAmount +
                           ", SeatInfo: " + selectedSeatInfo +
                           ", PendingBookingIDs: " + pendingBookingIds +
                           ", UserID: " + this.userId);

        setTitle("Complete Your Payment");
        setSize(800, 600); // Adjusted size
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        initializeComponents();
        setupLayout();
        addActionListeners();

        // Default to GCash view and update confirm button accordingly
        gcashButton.setSelected(true); // Ensure GCash is selected by default
        cardLayout.show(cardPanel, "gcash");
        updateConfirmButtonAction("processGcash"); // Set confirm button for GCash

        setVisible(true);
    }

    private void initializeComponents() {
        mainPanel = new JPanel();
        mainPanel.setBackground(BACKGROUND_COLOR);

        paymentMethodPanel = createPanel("Select Payment Method");
        gcashButton = createRadioButton("E-Wallet: GCash");
        cardButton = createRadioButton("Card Payment");
        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(gcashButton);
        paymentGroup.add(cardButton);

        cardTypePanel = createPanel("Select Card Type");
        String[] cardTypes = {"Credit Card", "Debit Card", "Prepaid Card", "Virtual Card"};
        cardTypeComboBox = createComboBox(cardTypes);

        cardDetailsPanel = createPanel("Enter Card Details");
        cardholderNameField = createTextField("Cardholder Name");
        cardNumberField = createTextField("Card Number (16 digits)");
        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        expiryMonthCombo = createComboBox(months);
        String[] years = new String[10];
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        for (int i = 0; i < 10; i++) { years[i] = String.valueOf(currentYear + i); }
        expiryYearCombo = createComboBox(years);
        cvvField = new JPasswordField(3);
        cvvField.setBackground(FIELD_BACKGROUND);
        cvvField.setForeground(TEXT_COLOR);
        cvvField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        cvvField.setCaretColor(TEXT_COLOR);

        Map<String, String[]> issuers = new HashMap<>();
        issuers.put("Credit Card", new String[]{"BDO", "BPI", "Metrobank", "Security Bank", "RCBC", "UnionBank", "EastWest", "HSBC", "Citibank"});
        issuers.put("Debit Card", new String[]{"BDO ATM/Debit Card", "BPI Debit Mastercard", "Metrobank Debit Card", "UnionBank EON", "Landbank Visa Debit"});
        // ... (add other card types to issuers map if needed)
        cardIssuerCombo = createComboBox(issuers.get("Credit Card"));

        gcashPanel = createPanel("GCash Payment Details");
        gcashNumberField = createTextField("GCash Mobile Number (e.g., 09XXXXXXXXX)");

        confirmButton = createButton("Confirm Payment"); // Initial text, will be updated
        cancelButton = createButton("Cancel Payment & Reservation");

        totalAmountLabel = new JLabel(); // Will be set in setupLayout
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        mainPanel.setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30)); // Reduced bottom padding
        JLabel titleLabelFrame = new JLabel("Complete Your Payment");
        titleLabelFrame.setForeground(TEXT_COLOR);
        titleLabelFrame.setFont(new Font("Segoe UI", Font.BOLD, 24));
        totalAmountLabel.setText("Total Amount: ₱" + String.format("%.2f", totalAmount));
        totalAmountLabel.setForeground(PRIMARY_COLOR);
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerPanel.add(titleLabelFrame, BorderLayout.WEST);
        headerPanel.add(totalAmountLabel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel seatAndPaymentMethodPanel = new JPanel(new BorderLayout(0,15)); // Panel to hold seat info and method selection
        seatAndPaymentMethodPanel.setBackground(BACKGROUND_COLOR);
        seatAndPaymentMethodPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 10, 30));

        JLabel seatInfoLabel = new JLabel("<html><b>Reserved Seat(s):</b> " + selectedSeatInfo + "</html>");
        seatInfoLabel.setForeground(TEXT_COLOR);
        seatInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        seatInfoLabel.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));
        seatAndPaymentMethodPanel.add(seatInfoLabel, BorderLayout.NORTH);

        // Payment Method Radio Buttons
        JPanel methodSelectionRadios = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        methodSelectionRadios.setBackground(BACKGROUND_COLOR);
        methodSelectionRadios.add(new JLabel("Select Payment Method:") {{ setForeground(TEXT_COLOR);setFont(new Font("Segoe UI", Font.BOLD, 14)); }});
        methodSelectionRadios.add(gcashButton);
        methodSelectionRadios.add(cardButton);
        seatAndPaymentMethodPanel.add(methodSelectionRadios, BorderLayout.SOUTH);

        mainPanel.add(seatAndPaymentMethodPanel, BorderLayout.CENTER); // Add this composite panel

        // Card Panel for different payment details
        cardPanel.setBackground(BACKGROUND_COLOR); // Make cardPanel itself dark
        cardPanel.setBorder(BorderFactory.createEmptyBorder(10,30,0,30)); // Add some padding around the card area
        mainPanel.add(cardPanel, BorderLayout.SOUTH);  // Payment details will go here

        // --- Configure individual payment detail panels ---
        // Payment Method Panel (now mostly for structure, radios are above)
        paymentMethodPanel.removeAll(); // Clear it as radios moved
        paymentMethodPanel.setLayout(new FlowLayout()); // Simpler layout
        paymentMethodPanel.add(new JLabel("Select a method above. Details will appear below.") {{ setForeground(TEXT_COLOR); }});


        // Card Type Panel
        cardTypePanel.removeAll(); // Clear previous content
        cardTypePanel.setLayout(new BorderLayout(10,10));
        JPanel typeContent = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typeContent.setBackground(PANEL_COLOR);
        typeContent.add(new JLabel("Select Card Type:") {{ setForeground(TEXT_COLOR); }});
        typeContent.add(cardTypeComboBox);
        cardTypePanel.add(typeContent, BorderLayout.NORTH);


        // Card Details Panel
        cardDetailsPanel.removeAll();
        cardDetailsPanel.setLayout(new GridLayout(0, 1, 10, 8)); // Use GridLayout for vertical stacking
        cardDetailsPanel.add(new JLabel("Enter Card Details:") {{ setForeground(TEXT_COLOR);setFont(new Font("Segoe UI", Font.BOLD, 14)); }});
        cardDetailsPanel.add(cardholderNameField);
        cardDetailsPanel.add(cardNumberField);
        JPanel expiryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        expiryPanel.setBackground(PANEL_COLOR);
        expiryPanel.add(new JLabel("Expiry (MM/YY):") {{ setForeground(TEXT_COLOR); }});
        expiryPanel.add(expiryMonthCombo);
        expiryPanel.add(new JLabel("/") {{ setForeground(TEXT_COLOR); }});
        expiryPanel.add(expiryYearCombo);
        cardDetailsPanel.add(expiryPanel);
        JPanel cvvPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        cvvPanel.setBackground(PANEL_COLOR);
        cvvPanel.add(new JLabel("CVV:") {{ setForeground(TEXT_COLOR); }});
        cvvPanel.add(cvvField);
        cardDetailsPanel.add(cvvPanel);
        JPanel issuerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        issuerPanel.setBackground(PANEL_COLOR);
        issuerPanel.add(new JLabel("Card Issuer:") {{ setForeground(TEXT_COLOR); }});
        issuerPanel.add(cardIssuerCombo);
        cardDetailsPanel.add(issuerPanel);

        // GCash Panel
        gcashPanel.removeAll();
        gcashPanel.setLayout(new GridLayout(0,1,10,8));
        gcashPanel.add(new JLabel("Enter GCash Mobile Number:") {{ setForeground(TEXT_COLOR);setFont(new Font("Segoe UI", Font.BOLD, 14)); }});
        gcashPanel.add(gcashNumberField);
        // Add the QR code and instructions for GCash (simulation)
        ImageIcon qrIcon = loadGCashQRImage(); // Load QR code image
            if (qrIcon != null) {
                Image scaledImage = qrIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH); // Smaller QR
                JLabel qrLabel = new JLabel(new ImageIcon(scaledImage));
                qrLabel.setHorizontalAlignment(JLabel.CENTER);
                gcashPanel.add(qrLabel);
            } else {
                gcashPanel.add(new JLabel("GCash QR Code: [Display QR Here / Image Not Found]") {{ setForeground(TEXT_COLOR); }});
            }
        gcashPanel.add(new JLabel("<html><center>Scan QR or use number above. Click 'Confirm GCash Payment' after sending.</center></html>") {{ setForeground(TEXT_COLOR); }});


        cardPanel.add(new JPanel(), "empty"); // Default empty panel
        cardPanel.add(gcashPanel, "gcashDetails"); // Use distinct names
        cardPanel.add(cardTypePanel, "cardTypeSelection");
        cardPanel.add(cardDetailsPanel, "cardPaymentDetails");


        JPanel bottomButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomButtonPanel.setBackground(BACKGROUND_COLOR);
        bottomButtonPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
        bottomButtonPanel.add(cancelButton);
        bottomButtonPanel.add(confirmButton);

        add(mainPanel, BorderLayout.NORTH); // Header + Seat Info + Method Radios
        add(cardPanel, BorderLayout.CENTER); // GCash/Card Details
        add(bottomButtonPanel, BorderLayout.SOUTH); // Confirm/Cancel buttons
    }


    private void addActionListeners() {
        gcashButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "gcashDetails");
            updateConfirmButtonAction("processGcashFinal");
        });

        cardButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "cardTypeSelection"); // Show card type selection first
            updateConfirmButtonAction("selectCardType");
        });

        cardTypeComboBox.addActionListener(e -> {
            // When card type changes, update issuers
            String selectedType = (String) cardTypeComboBox.getSelectedItem();
            Map<String, String[]> issuers = new HashMap<>();
            issuers.put("Credit Card", new String[]{"BDO", "BPI", "Metrobank", "Security Bank", "RCBC", "UnionBank", "EastWest", "HSBC", "Citibank"});
            issuers.put("Debit Card", new String[]{"BDO ATM/Debit Card", "BPI Debit Mastercard", "Metrobank Debit Card", "UnionBank EON", "Landbank Visa Debit"});
            issuers.put("Prepaid Card", new String[]{"GCash Mastercard", "Maya Visa/Mastercard", "BDO Cash Card", "UnionBank Prepaid Card", "RCBC MyWallet"});
            issuers.put("Virtual Card", new String[]{"GCash Amex Virtual Pay", "GCash Visa/Mastercard", "Maya Virtual Card", "UnionBank Virtual Card", "BPI eCredit"});
            
            if (selectedType != null && issuers.containsKey(selectedType)) {
                cardIssuerCombo.removeAllItems(); // Clear previous items
                for (String issuer : issuers.get(selectedType)) {
                    cardIssuerCombo.addItem(issuer);
                }
            }
             // After selecting card type, automatically move to card details
            cardLayout.show(cardPanel, "cardPaymentDetails");
            updateConfirmButtonAction("processCardFinal");
        });

        cancelButton.addActionListener(e -> handlePaymentCancellation());

        // Initialize confirm button based on default selected payment method
        if (gcashButton.isSelected()) {
            cardLayout.show(cardPanel, "gcashDetails");
            updateConfirmButtonAction("processGcashFinal");
        } else if (cardButton.isSelected()) {
            cardLayout.show(cardPanel, "cardTypeSelection");
            updateConfirmButtonAction("selectCardType");
        } else {
            cardLayout.show(cardPanel, "empty"); // Show nothing if no selection (shouldn't happen)
            confirmButton.setEnabled(false);
        }
    }

    private void updateConfirmButtonAction(String action) {
        for (ActionListener al : confirmButton.getActionListeners()) {
            confirmButton.removeActionListener(al);
        }
        confirmButton.setEnabled(true);

        switch (action) {
            case "selectCardType": // User chose "Card Payment", button "Next" to go to card details IF cardTypeComboBox does not auto-advance
                confirmButton.setText("Next (Enter Card Details)");
                confirmButton.addActionListener(e -> {
                    // This state might be skipped if cardTypeComboBox auto-advances
                    cardLayout.show(cardPanel, "cardPaymentDetails");
                    updateConfirmButtonAction("processCardFinal");
                });
                break;
            case "processCardFinal": // User is on card details screen
                confirmButton.setText("Confirm Card Payment");
                confirmButton.addActionListener(e -> processSimulatedCardPayment());
                break;
            case "processGcashFinal": // User is on GCash screen
                confirmButton.setText("Confirm GCash Payment (Simulated)");
                confirmButton.addActionListener(e -> processSimulatedGcashPayment());
                break;
            default:
                confirmButton.setText("Confirm");
                confirmButton.setEnabled(false);
                break;
        }
    }

    private void handlePaymentCancellation() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel this payment and release your PENDING reservation?\nThis action cannot be undone.",
            "Cancel Payment & Reservation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            System.out.println("Payment.handlePaymentCancellation: User chose to cancel. Booking IDs: " + pendingBookingIds);
            boolean allCancelled = true;
            for (Integer bookingId : pendingBookingIds) {
                if (!Booking.updateBookingStatusById(bookingId, "Cancelled")) {
                    allCancelled = false;
                    System.err.println("Payment.handlePaymentCancellation: Failed to cancel booking_id " + bookingId);
                } else {
                    // Optionally create a "Cancelled" payment_status record
                    createPaymentStatusRecord(bookingId, "Cancelled", "User Cancelled", "N/A");
                    System.out.println("Payment.handlePaymentCancellation: Cancelled booking_id " + bookingId);
                }
            }

            if (allCancelled) {
                JOptionPane.showMessageDialog(this, "Your PENDING reservation has been cancelled.", "Reservation Cancelled", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Attempted to cancel reservation. Some bookings might not have been updated. Please check.", "Cancellation Notice", JOptionPane.WARNING_MESSAGE);
            }
            returnToMovieShowing();
        }
    }


    private void processSimulatedCardPayment() {
        if (cardholderNameField.getText().trim().isEmpty() ||
            cardNumberField.getText().trim().isEmpty() ||
            new String(cvvField.getPassword()).trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required card fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String cardNumber = cardNumberField.getText().replaceAll("\\s+", "");
        if (!cardNumber.matches("\\d{16}")) { // Simple 16-digit check
            JOptionPane.showMessageDialog(this, "Please enter a valid 16-digit card number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // CVV simple check
        String cvv = new String(cvvField.getPassword());
        if (!cvv.matches("\\d{3}")) {
             JOptionPane.showMessageDialog(this, "Please enter a valid 3-digit CVV.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }


        System.out.println("Payment.processSimulatedCardPayment: Processing for booking IDs: " + pendingBookingIds);
        boolean allBookingsUpdated = true;
        String paymentMethodUsed = cardTypeComboBox.getSelectedItem().toString() + " - " + cardIssuerCombo.getSelectedItem().toString();
        String transactionRef = "CARD_SIM_" + System.currentTimeMillis();


        // Inside Payment.java -> processSimulatedCardPayment()
// ...
        for (Integer bookingId : pendingBookingIds) {
            System.out.println("Payment.processSimulatedCardPayment: Attempting to update booking_id: " + bookingId + " to CONFIRMED");
            if (!Booking.updateBookingStatusById(bookingId, "Confirmed")) { // CHANGED "Paid" to "Confirmed"
                allBookingsUpdated = false;
                System.err.println("Payment.processSimulatedCardPayment: FAILED to update booking_id " + bookingId + " to Confirmed.");
            } else {
                System.out.println("Payment.processSimulatedCardPayment: Successfully updated booking_id " + bookingId + " to Confirmed.");
                createPaymentStatusRecord(bookingId, "Paid", paymentMethodUsed, transactionRef); // payment_status can still be "Paid"
            }
        }
// ...

        if (allBookingsUpdated) {
            JOptionPane.showMessageDialog(this,
                "Card Payment Successful!\nAmount: ₱" + String.format("%.2f", totalAmount) +
                "\nYour booking for seat(s) " + selectedSeatInfo + " is confirmed.\nThank you!",
                "Payment Confirmation",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Card payment processed, but there was an issue confirming all your bookings.\nPlease contact support. Booking IDs: " + pendingBookingIds,
                "Payment Processed - Check Bookings",
                JOptionPane.WARNING_MESSAGE);
        }
        returnToMovieShowing();
    }

    private void processSimulatedGcashPayment() {
        String gcashNumber = gcashNumberField.getText().trim();
        if (gcashNumber.isEmpty() || !gcashNumber.matches("\\d{11}") || !gcashNumber.startsWith("09")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 11-digit GCash mobile number starting with 09.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        System.out.println("Payment.processSimulatedGcashPayment: Processing for booking IDs: " + pendingBookingIds);
        boolean allBookingsUpdated = true;
        String transactionRef = "GCASH_SIM_" + System.currentTimeMillis();

        // Simulate showing QR and user "paying"
        // In this direct confirmation model, clicking confirm means they "paid"
        int confirmGcash = JOptionPane.showConfirmDialog(this,
                "Simulating GCash Payment...\nNumber: " + gcashNumber + "\nAmount: ₱" + String.format("%.2f", totalAmount) +
                "\n\nClick OK to confirm you have 'sent' the payment.",
                "GCash Payment Simulation",
                JOptionPane.OK_CANCEL_OPTION);

        if (confirmGcash != JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(this, "GCash payment simulation cancelled by user.", "GCash Payment", JOptionPane.INFORMATION_MESSAGE);
            return; // User cancelled the simulation
        }


// Inside Payment.java -> processSimulatedGcashPayment()
// ...
        for (Integer bookingId : pendingBookingIds) {
            System.out.println("Payment.processSimulatedGcashPayment: Attempting to update booking_id: " + bookingId + " to CONFIRMED");
            if (!Booking.updateBookingStatusById(bookingId, "Confirmed")) { // CHANGED "Paid" to "Confirmed"
                allBookingsUpdated = false;
                System.err.println("Payment.processSimulatedGcashPayment: FAILED to update booking_id " + bookingId + " to Confirmed.");
            } else {
                System.out.println("Payment.processSimulatedGcashPayment: Successfully updated booking_id " + bookingId + " to Confirmed.");
                createPaymentStatusRecord(bookingId, "Paid", "GCash", transactionRef); // payment_status can still be "Paid"
            }
        }
// ...

        if (allBookingsUpdated) {
            JOptionPane.showMessageDialog(this,
                "GCash Payment Successful (Simulated)!\nAmount: ₱" + String.format("%.2f", totalAmount) +
                "\nYour booking for seat(s) " + selectedSeatInfo + " is confirmed.\nThank you!",
                "Payment Confirmation",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "GCash payment processed, but there was an issue confirming all your bookings.\nPlease contact support. Booking IDs: " + pendingBookingIds,
                "Payment Processed - Check Bookings",
                JOptionPane.WARNING_MESSAGE);
        }
        returnToMovieShowing();
    }

    // Helper method to create a record in payment_status table
    private void createPaymentStatusRecord(int bookingId, String paymentStatus, String paymentMethod, String transactionId) {
        // Note: This assumes one payment_status record per booking_id for simplicity.
        // If you want one payment record for multiple bookings, you'd adjust the schema or how bookingId is stored.
        // The totalAmount here is for the whole transaction, not per bookingId if one payment covers multiple.
        // For this simplified example, we will record the totalAmount with each payment_status entry.
        // A more robust system might have a master payment record and link booking_ids to it.

        System.out.println("Payment.createPaymentStatusRecord: Creating record for BookingID: " + bookingId +
                           ", Status: " + paymentStatus + ", Method: " + paymentMethod +
                           ", Amount (total): " + totalAmount + ", TxnID: " + transactionId);

        String query = "INSERT INTO payment_status (booking_id, payment_amount, payment_method, payment_status, payment_date, transaction_id, payment_reference_number) " +
                       "VALUES (?, ?, ?, ?, NOW(), ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, bookingId);
            // If one payment for multiple bookings, this amount is repeated.
            // Or, you'd calculate per-booking amount if needed. Here, using total.
            stmt.setDouble(2, this.totalAmount / this.pendingBookingIds.size()); // Example: Distribute amount (or just use totalAmount if schema supports it for a single payment record)
                                                                              // For now, let's use a portion, assuming each booking is part of this payment
            stmt.setString(3, paymentMethod);
            stmt.setString(4, paymentStatus);
            // payment_date is NOW()
            stmt.setString(5, transactionId);
            stmt.setString(6, "REF_" + bookingId + "_" + System.currentTimeMillis()); // Example reference

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    System.out.println("Payment.createPaymentStatusRecord: Created payment_status record with payment_id: " + generatedKeys.getInt(1));
                }
            } else {
                System.err.println("Payment.createPaymentStatusRecord: Failed to create payment_status record for BookingID: " + bookingId);
            }
        } catch (SQLException e) {
            System.err.println("Payment.createPaymentStatusRecord: SQL Error for BookingID: " + bookingId);
            e.printStackTrace();
        }
    }

    private void returnToMovieShowing() {
        this.dispose();
        if (this.userId > 0) {
            new MovieShowing(this.userId).setVisible(true);
        } else {
            System.err.println("Payment.returnToMovieShowing: Invalid userId ("+ this.userId +"), returning to LogIn.");
            new LogIn().setVisible(true);
        }
    }

    // Helper UI creation methods (createPanel, createRadioButton, createComboBox, createTextField, createButton)
    // from your provided Payment.java, ensure they are here.
    private JPanel createPanel(String title) { // Title for panel not used in current setup, but kept
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Adjusted padding
        return panel;
    }
    private JRadioButton createRadioButton(String text) {
        JRadioButton radioButton = new JRadioButton(text);
        radioButton.setForeground(TEXT_COLOR);
        radioButton.setBackground(BACKGROUND_COLOR); // Radio button on main background
        radioButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        radioButton.setFocusPainted(false);
        return radioButton;
    }
    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBackground(FIELD_BACKGROUND);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        // Renderer styling might be needed if default L&F doesn't look good
        return comboBox;
    }
    private JTextField createTextField(String placeholder) {
        JTextField textField = new JTextField(20); // Default width
        textField.setBackground(FIELD_BACKGROUND);
        textField.setForeground(TEXT_COLOR);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        textField.setCaretColor(TEXT_COLOR);
        // TextPrompt can be added here if needed
        return textField;
    }
     private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(BACKGROUND_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(new Color(230, 190, 60)); }
            public void mouseExited(MouseEvent e) { button.setBackground(PRIMARY_COLOR); }
        });
        return button;
    }
    // TextPrompt class (if you use it, from your original Payment.java)
    // ...

    // loadGCashQRImage and colorToHex (as previously defined if needed for GCash display)
     private ImageIcon loadGCashQRImage() {
        try {
            // Prioritize resource loading for JAR deployment
            java.net.URL imageURL = getClass().getResource("/movie/ticketing/system/icons/GCash-QR-Code.jpg");
            if (imageURL != null) {
                return new ImageIcon(imageURL);
            }
            // Fallback to file system (mainly for development)
            java.io.File file = new java.io.File("src/movie/ticketing/system/icons/GCash-QR-Code.jpg"); // Adjust path for dev
            if (file.exists()) {
                 System.out.println("Loading QR from file: " + file.getAbsolutePath());
                return new ImageIcon(file.getAbsolutePath());
            }
             System.err.println("GCash QR code image not found via getResource or specific file path.");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    private String colorToHex(Color color) { // For HTML styling in JLabels
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }


    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(() -> {
            List<Integer> testBookingIds = new ArrayList<>();
            testBookingIds.add(1); testBookingIds.add(2); // Use IDs that might exist if testing DB interaction
            new Payment(800.00, "A1, A2 (Test)", testBookingIds, 1);
        });
    }
}
// --- END OF UPDATED Payment.java ---
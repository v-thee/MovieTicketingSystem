// --- START OF COMPLETE Payment.java (with Email Integration) ---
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
import java.sql.Timestamp; // Needed for getMovieAndScheduleDetails
import java.text.SimpleDateFormat; // Needed for getMovieAndScheduleDetails
import java.util.ArrayList;
import java.util.Arrays; // Needed for Arrays.asList
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class Payment extends JFrame {
    // UI Components
    private JPanel mainPanel;
    private JPanel cardPanel; // For CardLayout to switch between payment detail views
    private CardLayout cardLayout;
    private JPanel paymentMethodPanel; // This panel itself might not be shown if radios are outside
    private JRadioButton gcashButton;
    private JRadioButton cardButton;
    private JPanel cardTypePanel; // Holds card type selection
    private JComboBox<String> cardTypeComboBox;
    private JPanel cardDetailsPanel; // Holds all card input fields
    private JTextField cardholderNameField;
    private JTextField cardNumberField;
    private JComboBox<String> expiryMonthCombo;
    private JComboBox<String> expiryYearCombo;
    private JPasswordField cvvField;
    private JComboBox<String> cardIssuerCombo;
    private JPanel gcashPanel; // Holds GCash input fields
    private JTextField gcashNumberField;
    private JButton confirmButton;
    private JButton cancelButton;
    private JLabel totalAmountLabel;
    private JLabel seatInfoLabelGlobal; // To display selected seats

    // Colors
    private final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private final Color PRIMARY_COLOR = new Color(212, 175, 55); // Gold
    private final Color TEXT_COLOR = new Color(240, 240, 240);
    private final Color PANEL_COLOR = new Color(30, 30, 30); // For sub-panels within cardPanel
    private final Color FIELD_BACKGROUND = new Color(45, 45, 45);
    private final Font SEGOE_BOLD_14 = new Font("Segoe UI", Font.BOLD, 14);
    private final Font SEGOE_PLAIN_14 = new Font("Segoe UI", Font.PLAIN, 14);
    private final Color FIELD_BORDER_COLOR = new Color(60, 60, 60);


    // Payment details
    private double totalAmount;
    private String selectedSeatInfo; // Comma-separated string of seat names
    private List<Integer> pendingBookingIds;
    private int userId;

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public Payment(double amount, String seatInfo, List<Integer> bookingIds, int currentUserId) {
        this.totalAmount = amount;
        this.selectedSeatInfo = seatInfo;
        this.pendingBookingIds = new ArrayList<>(bookingIds); // Use a defensive copy
        this.userId = currentUserId;

        System.out.println("Payment screen initialized. Amount: " + totalAmount +
                           ", SeatInfo: " + selectedSeatInfo +
                           ", PendingBookingIDs: " + pendingBookingIds +
                           ", UserID: " + this.userId);

        setTitle("Complete Your Payment");
        setSize(650, 550); // Adjusted size for a more compact payment window
        setMinimumSize(new Dimension(600, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Important: Dispose, don't exit app

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout); // This panel will switch views

        initializeComponents();
        setupLayout();
        addActionListeners();

        // Default to GCash view and update confirm button accordingly
        if (gcashButton.isSelected()) {
            cardLayout.show(cardPanel, "gcashDetails");
            updateConfirmButtonAction("processGcashFinal");
        } else if (cardButton.isSelected()) {
             cardLayout.show(cardPanel, "cardTypeSelection");
            updateConfirmButtonAction("selectCardType");
        }


        setVisible(true);
    }

    private void initializeComponents() {
        mainPanel = new JPanel(new BorderLayout(10,10)); // Main panel for frame content
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(15,15,15,15));

        // Payment Method Selection (Radio Buttons)
        gcashButton = createRadioButton("E-Wallet: GCash");
        cardButton = createRadioButton("Card Payment");
        ButtonGroup paymentGroup = new ButtonGroup();
        paymentGroup.add(gcashButton);
        paymentGroup.add(cardButton);
        gcashButton.setSelected(true); // Default to GCash

        // Card Type Panel (will be a card in cardPanel)
        cardTypePanel = createInnerPanel("Select Card Type"); // Use helper for themed panel
        String[] cardTypes = {"Credit Card", "Debit Card", "Prepaid Card", "Virtual Card"};
        cardTypeComboBox = createComboBox(cardTypes);

        // Card Details Panel (will be a card in cardPanel)
        cardDetailsPanel = createInnerPanel("Enter Card Details");
        cardholderNameField = createTextField("Cardholder Name");
        cardNumberField = createTextField("Card Number (16 digits)");
        String[] months = {"01-Jan", "02-Feb", "03-Mar", "04-Apr", "05-May", "06-Jun", "07-Jul", "08-Aug", "09-Sep", "10-Oct", "11-Nov", "12-Dec"};
        expiryMonthCombo = createComboBox(months); // Using full month names
        String[] years = new String[10];
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        for (int i = 0; i < 10; i++) { years[i] = String.valueOf(currentYear + i); }
        expiryYearCombo = createComboBox(years);
        cvvField = new JPasswordField(3);
        stylePasswordField(cvvField); // Apply styling

        Map<String, String[]> issuers = new HashMap<>();
        issuers.put("Credit Card", new String[]{"BDO", "BPI", "Metrobank", "Security Bank", "RCBC", "UnionBank", "EastWest", "HSBC", "Citibank"});
        issuers.put("Debit Card", new String[]{"BDO ATM/Debit Card", "BPI Debit Mastercard", "Metrobank Debit Card", "UnionBank EON", "Landbank Visa Debit"});
        issuers.put("Prepaid Card", new String[]{"GCash Mastercard", "Maya Visa/Mastercard", "BDO Cash Card", "UnionBank Prepaid Card", "RCBC MyWallet"});
        issuers.put("Virtual Card", new String[]{"GCash Amex Virtual Pay", "GCash Visa/Mastercard", "Maya Virtual Card", "UnionBank Virtual Card", "BPI eCredit"});
        cardIssuerCombo = createComboBox(issuers.get(cardTypes[0])); // Default to first card type's issuers

        // GCash Panel (will be a card in cardPanel)
        gcashPanel = createInnerPanel("GCash Payment Details");
        gcashNumberField = createTextField("GCash Mobile Number (e.g., 09XXXXXXXXX)");

        // Buttons
        confirmButton = createStyledButton("Confirm Payment", PRIMARY_COLOR, Color.BLACK); // Gold button
        cancelButton = createStyledButton("Cancel Payment & Reservation", new Color(100,100,100), TEXT_COLOR); // Greyish cancel

        // Labels for header
        totalAmountLabel = new JLabel(); // Text set in setupLayout
        seatInfoLabelGlobal = new JLabel(); // Text set in setupLayout
    }

    private void setupLayout() {
        // Frame layout
        getContentPane().setLayout(new BorderLayout()); // Use BorderLayout for the JFrame's content pane
        getContentPane().add(mainPanel, BorderLayout.CENTER); // Add mainPanel to content pane

        // --- Top Panel: Title, Amount, Seat Info, Payment Method Radios ---
        JPanel topSectionPanel = new JPanel(new BorderLayout(0,10));
        topSectionPanel.setOpaque(false); // Transparent background

        // Header: Title and Total Amount
        JPanel headerRowPanel = new JPanel(new BorderLayout());
        headerRowPanel.setOpaque(false);
        JLabel frameTitleLabel = new JLabel("Complete Your Payment");
        frameTitleLabel.setForeground(PRIMARY_COLOR); // Gold title
        frameTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        totalAmountLabel.setText("Total: ₱" + String.format("%.2f", totalAmount));
        totalAmountLabel.setForeground(TEXT_COLOR);
        totalAmountLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerRowPanel.add(frameTitleLabel, BorderLayout.WEST);
        headerRowPanel.add(totalAmountLabel, BorderLayout.EAST);
        topSectionPanel.add(headerRowPanel, BorderLayout.NORTH);

        // Seat Info
        seatInfoLabelGlobal.setText("<html><b>Booking for:</b> " + selectedSeatInfo + "</html>");
        seatInfoLabelGlobal.setForeground(TEXT_COLOR);
        seatInfoLabelGlobal.setFont(SEGOE_PLAIN_14);
        seatInfoLabelGlobal.setBorder(new EmptyBorder(5,0,10,0));
        topSectionPanel.add(seatInfoLabelGlobal, BorderLayout.CENTER);

        // Payment Method Radio Buttons
        JPanel methodSelectionRadiosPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        methodSelectionRadiosPanel.setOpaque(false);
        JLabel selectMethodPrompt = new JLabel("Select Payment Method:");
        selectMethodPrompt.setForeground(TEXT_COLOR);
        selectMethodPrompt.setFont(SEGOE_BOLD_14);
        methodSelectionRadiosPanel.add(selectMethodPrompt);
        methodSelectionRadiosPanel.add(gcashButton);
        methodSelectionRadiosPanel.add(cardButton);
        topSectionPanel.add(methodSelectionRadiosPanel, BorderLayout.SOUTH);

        mainPanel.add(topSectionPanel, BorderLayout.NORTH);

        // --- Center Panel: Swappable Payment Details (CardLayout) ---
        cardPanel.setOpaque(false); // Transparent, background from mainPanel shows
        cardPanel.setBorder(new EmptyBorder(15,0,15,0)); // Padding around the details area

        // Configure GCash Panel Content
        gcashPanel.setLayout(new BoxLayout(gcashPanel, BoxLayout.Y_AXIS)); // Vertical stacking
        gcashPanel.add(new JLabel("Enter GCash Mobile Number:") {{setForeground(TEXT_COLOR); setFont(SEGOE_BOLD_14);setAlignmentX(Component.LEFT_ALIGNMENT); }});
        gcashPanel.add(Box.createRigidArea(new Dimension(0,5)));
        gcashNumberField.setAlignmentX(Component.LEFT_ALIGNMENT);
        gcashPanel.add(gcashNumberField);
        gcashPanel.add(Box.createRigidArea(new Dimension(0,10)));
        ImageIcon qrIcon = loadGCashQRImage();
        if (qrIcon != null) {
            Image scaledImage = qrIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            JLabel qrLabel = new JLabel(new ImageIcon(scaledImage));
            qrLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            gcashPanel.add(qrLabel);
        } else {
            JLabel qrPlaceholder = new JLabel("GCash QR: [Image Not Found]");
            qrPlaceholder.setForeground(TEXT_COLOR); qrPlaceholder.setAlignmentX(Component.LEFT_ALIGNMENT);
            gcashPanel.add(qrPlaceholder);
        }
        JLabel gcashInstruction = new JLabel("<html><div style='width:250px;'>Scan QR or use number above. Click 'Confirm GCash Payment' after you have completed the transfer via your GCash app.</div></html>");
        gcashInstruction.setForeground(TEXT_COLOR); gcashInstruction.setAlignmentX(Component.LEFT_ALIGNMENT);
        gcashPanel.add(Box.createRigidArea(new Dimension(0,5)));
        gcashPanel.add(gcashInstruction);


        // Configure Card Type Panel Content (simple)
        cardTypePanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        cardTypePanel.add(new JLabel("Select Card Type:") {{ setForeground(TEXT_COLOR); setFont(SEGOE_BOLD_14); }});
        cardTypePanel.add(cardTypeComboBox);

        // Configure Card Details Panel Content
        cardDetailsPanel.setLayout(new GridLayout(0,1,0,8)); // Single column, vertical flow
        cardDetailsPanel.add(new JLabel("Enter Card Details:") {{ setForeground(TEXT_COLOR); setFont(SEGOE_BOLD_14);}});
        cardDetailsPanel.add(cardholderNameField);
        cardDetailsPanel.add(cardNumberField);
        JPanel expiryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        expiryRow.setOpaque(false);
        expiryRow.add(new JLabel("Expiry (MM/YYYY):") {{ setForeground(TEXT_COLOR); setFont(SEGOE_PLAIN_14); }});
        expiryRow.add(expiryMonthCombo);
        expiryRow.add(new JLabel("/") {{ setForeground(TEXT_COLOR); }});
        expiryRow.add(expiryYearCombo);
        cardDetailsPanel.add(expiryRow);
        JPanel cvvRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        cvvRow.setOpaque(false);
        cvvRow.add(new JLabel("CVV:") {{ setForeground(TEXT_COLOR); setFont(SEGOE_PLAIN_14); }});
        cvvRow.add(cvvField);
        cardDetailsPanel.add(cvvRow);
        JPanel issuerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        issuerRow.setOpaque(false);
        issuerRow.add(new JLabel("Card Issuer:") {{ setForeground(TEXT_COLOR); setFont(SEGOE_PLAIN_14); }});
        issuerRow.add(cardIssuerCombo);
        cardDetailsPanel.add(issuerRow);

        // Add specific detail panels to the cardPanel manager
        cardPanel.add(new JPanel(){{setOpaque(false);}}, "empty"); // An empty panel for default
        cardPanel.add(gcashPanel, "gcashDetails");
        cardPanel.add(cardTypePanel, "cardTypeSelection");
        cardPanel.add(cardDetailsPanel, "cardPaymentDetails");

        mainPanel.add(cardPanel, BorderLayout.CENTER); // Details panel in the center

        // --- Bottom Panel: Action Buttons ---
        JPanel bottomButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomButtonPanel.setOpaque(false);
        bottomButtonPanel.setBorder(new EmptyBorder(10,0,0,0));
        bottomButtonPanel.add(cancelButton);
        bottomButtonPanel.add(confirmButton);
        mainPanel.add(bottomButtonPanel, BorderLayout.SOUTH);
    }

    private void addActionListeners() {
        gcashButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "gcashDetails");
            updateConfirmButtonAction("processGcashFinal");
        });

        cardButton.addActionListener(e -> {
            cardLayout.show(cardPanel, "cardTypeSelection");
            updateConfirmButtonAction("selectCardType");
        });

        cardTypeComboBox.addActionListener(e -> {
            String selectedType = (String) cardTypeComboBox.getSelectedItem();
            Map<String, String[]> issuers = new HashMap<>();
             issuers.put("Credit Card", new String[]{"BDO", "BPI", "Metrobank", "Security Bank", "RCBC", "UnionBank", "EastWest", "HSBC", "Citibank"});
            issuers.put("Debit Card", new String[]{"BDO ATM/Debit Card", "BPI Debit Mastercard", "Metrobank Debit Card", "UnionBank EON", "Landbank Visa Debit"});
            issuers.put("Prepaid Card", new String[]{"GCash Mastercard", "Maya Visa/Mastercard", "BDO Cash Card", "UnionBank Prepaid Card", "RCBC MyWallet"});
            issuers.put("Virtual Card", new String[]{"GCash Amex Virtual Pay", "GCash Visa/Mastercard", "Maya Virtual Card", "UnionBank Virtual Card", "BPI eCredit"});
            if (selectedType != null && issuers.containsKey(selectedType)) {
                cardIssuerCombo.removeAllItems();
                for (String issuer : issuers.get(selectedType)) {
                    cardIssuerCombo.addItem(issuer);
                }
            }
            cardLayout.show(cardPanel, "cardPaymentDetails"); // Show details after type selection
            updateConfirmButtonAction("processCardFinal");
        });

        cancelButton.addActionListener(e -> handlePaymentCancellation());

        // Initialize confirm button based on default (GCash is selected)
        updateConfirmButtonAction("processGcashFinal");
    }

    private void updateConfirmButtonAction(String action) {
        for (ActionListener al : confirmButton.getActionListeners()) {
            confirmButton.removeActionListener(al);
        }
        confirmButton.setEnabled(true);

        switch (action) {
            case "selectCardType": // User clicked "Card Payment" radio, cardTypePanel is shown. Button is "Next".
                confirmButton.setText("Next (Enter Card Details)");
                // The cardTypeComboBox's ActionListener will automatically advance to cardPaymentDetails
                // and call updateConfirmButtonAction("processCardFinal").
                // So, this button's action listener might not even be strictly needed if cardTypeComboBox
                // always has a default selection which triggers its action listener.
                // For safety, let's make it explicitly go to card details.
                confirmButton.addActionListener(e -> {
                    cardLayout.show(cardPanel, "cardPaymentDetails");
                    updateConfirmButtonAction("processCardFinal");
                });
                break;
            case "processCardFinal":
                confirmButton.setText("Confirm Card Payment");
                confirmButton.addActionListener(e -> processSimulatedCardPayment());
                break;
            case "processGcashFinal":
                confirmButton.setText("Confirm GCash Payment");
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
            String paymentMethodCancelled = gcashButton.isSelected() ? "GCash" : "Card"; // Simplified method for cancellation log

            for (Integer bookingId : pendingBookingIds) {
                if (!Booking.updateBookingStatusById(bookingId, "Cancelled")) {
                    allCancelled = false;
                    System.err.println("Payment.handlePaymentCancellation: Failed to cancel booking_id " + bookingId);
                } else {
                    createPaymentStatusRecord(bookingId, "Cancelled", paymentMethodCancelled + " (User Cancelled)", "USER_CANCEL_" + System.currentTimeMillis());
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
        if (!cardNumber.matches("\\d{16}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid 16-digit card number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String cvv = new String(cvvField.getPassword());
        if (!cvv.matches("\\d{3}")) {
             JOptionPane.showMessageDialog(this, "Please enter a valid 3-digit CVV.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        System.out.println("Payment.processSimulatedCardPayment: Processing for booking IDs: " + pendingBookingIds);
        boolean allBookingsUpdatedSuccessfully = true;
        String paymentMethodUsed = cardTypeComboBox.getSelectedItem().toString() + " - " + cardIssuerCombo.getSelectedItem().toString();
        String transactionRef = "CARD_SIM_" + System.currentTimeMillis();

        for (Integer bookingId : pendingBookingIds) {
            if (!Booking.updateBookingStatusById(bookingId, "Paid")) { // Use "Paid" for booking_status
                allBookingsUpdatedSuccessfully = false;
                System.err.println("Payment.processSimulatedCardPayment: FAILED to update booking_id " + bookingId + " to Paid.");
            } else {
                System.out.println("Payment.processSimulatedCardPayment: Successfully updated booking_id " + bookingId + " to Paid.");
                createPaymentStatusRecord(bookingId, "Paid", paymentMethodUsed, transactionRef);
            }
        }

        if (allBookingsUpdatedSuccessfully) {
            JOptionPane.showMessageDialog(this,
                "Card Payment Successful!\nAmount: ₱" + String.format("%.2f", totalAmount) +
                "\nYour booking for seat(s) " + selectedSeatInfo + " is confirmed.\nAn email confirmation will be sent shortly.\nThank you!",
                "Payment Confirmation",
                JOptionPane.INFORMATION_MESSAGE);
            sendConfirmationEmailAsync(paymentMethodUsed);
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

        // Simulate user confirming they have "sent" the GCash payment externally
        int confirmGcash = JOptionPane.showConfirmDialog(this,
                "You are about to confirm payment via GCash to:\nNumber: " + gcashNumber + "\nAmount: ₱" + String.format("%.2f", totalAmount) +
                "\n\nPlease ensure you have completed the transfer in your GCash app BEFORE clicking OK.",
                "Confirm GCash Transfer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);

        if (confirmGcash != JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(this, "GCash payment confirmation cancelled by user. Your booking remains PENDING.", "GCash Payment", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        System.out.println("Payment.processSimulatedGcashPayment: Processing for booking IDs: " + pendingBookingIds);
        boolean allBookingsUpdatedSuccessfully = true;
        String paymentMethodUsed = "GCash";
        String transactionRef = "GCASH_SIM_" + System.currentTimeMillis();

        for (Integer bookingId : pendingBookingIds) {
            if (!Booking.updateBookingStatusById(bookingId, "Paid")) { // Use "Paid" for booking_status
                allBookingsUpdatedSuccessfully = false;
                System.err.println("Payment.processSimulatedGcashPayment: FAILED to update booking_id " + bookingId + " to Paid.");
            } else {
                System.out.println("Payment.processSimulatedGcashPayment: Successfully updated booking_id " + bookingId + " to Paid.");
                createPaymentStatusRecord(bookingId, "Paid", paymentMethodUsed, transactionRef);
            }
        }

        if (allBookingsUpdatedSuccessfully) {
            JOptionPane.showMessageDialog(this,
                "GCash Payment Confirmed (Simulated)!\nAmount: ₱" + String.format("%.2f", totalAmount) +
                "\nYour booking for seat(s) " + selectedSeatInfo + " is confirmed.\nAn email confirmation will be sent shortly.\nThank you!",
                "Payment Confirmation",
                JOptionPane.INFORMATION_MESSAGE);
            sendConfirmationEmailAsync(paymentMethodUsed);
        } else {
            JOptionPane.showMessageDialog(this,
                "GCash payment processed, but there was an issue confirming all your bookings.\nPlease contact support. Booking IDs: " + pendingBookingIds,
                "Payment Processed - Check Bookings",
                JOptionPane.WARNING_MESSAGE);
        }
        returnToMovieShowing();
    }

    private void sendConfirmationEmailAsync(String paymentMethodUsedForEmail) {
        if (pendingBookingIds == null || pendingBookingIds.isEmpty()) {
            System.err.println("Cannot send email: No booking IDs available.");
            return;
        }
        String customerEmail = getCustomerEmailByUserId(this.userId);
        String customerName = getCustomerNameByUserId(this.userId);
        int representativeBookingId = pendingBookingIds.get(0);
        String[] movieScheduleDetails = getMovieAndScheduleDetails(representativeBookingId);
        String movieTitleFromDB = movieScheduleDetails[0];
        String scheduleFromDB = movieScheduleDetails[1];
        String cinemaRoomFromDB = movieScheduleDetails[2];
        String cinemaLocation = "Uptown Tempur Cinema – Mall of City Center";
        List<String> seatNamesList = Arrays.asList(selectedSeatInfo.split("\\s*,\\s*"));
        int numberOfTickets = seatNamesList.size();
        String primaryBookingIdRef = "BK" + representativeBookingId;

        if (customerEmail != null && !customerEmail.isEmpty()) {
            new Thread(() -> {
                System.out.println("Email Thread: Attempting to send confirmation...");
                boolean emailSent = EmailService.sendBookingConfirmationEmail(
                        customerEmail, customerName, primaryBookingIdRef, movieTitleFromDB,
                        scheduleFromDB, cinemaLocation, cinemaRoomFromDB, seatNamesList,
                        numberOfTickets, paymentMethodUsedForEmail, this.totalAmount);
                if (emailSent) System.out.println("Email Thread: Confirmation email dispatch successful for " + customerEmail);
                else System.err.println("Email Thread: Failed to send confirmation email for " + customerEmail);
            }).start();
        } else {
            System.err.println("Customer email not found for user ID: " + this.userId + ". Cannot send confirmation email.");
        }
    }

    private void createPaymentStatusRecord(int bookingId, String paymentStatus, String paymentMethod, String transactionId) {
        System.out.println("Payment.createPaymentStatusRecord: Creating record for BookingID: " + bookingId +
                           ", Status: " + paymentStatus + ", Method: " + paymentMethod +
                           ", TxnID: " + transactionId);
        String query = "INSERT INTO payment_status (booking_id, payment_amount, payment_method, payment_status, payment_date, transaction_id, payment_reference_number) " +
                       "VALUES (?, ?, ?, ?, NOW(), ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, bookingId);
            double amountPerBooking = (this.pendingBookingIds.size() > 0) ? (this.totalAmount / this.pendingBookingIds.size()) : 0;
            stmt.setDouble(2, amountPerBooking); // Store per-booking amount or total - adjust as needed
            stmt.setString(3, paymentMethod);
            stmt.setString(4, paymentStatus);
            stmt.setString(5, transactionId);
            stmt.setString(6, "REF_PAY_" + System.currentTimeMillis()); // Example reference
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("Payment.createPaymentStatusRecord: Created payment_status record with payment_id: " + generatedKeys.getInt(1));
                    }
                }
            } else {
                System.err.println("Payment.createPaymentStatusRecord: Failed for BookingID: " + bookingId);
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

    // --- Helper methods for fetching data for email ---
    private String getCustomerEmailByUserId(int userIdToQuery) {
        String query = "SELECT email FROM signup WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userIdToQuery);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("email");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    private String getCustomerNameByUserId(int userIdToQuery) {
        String query = "SELECT name FROM signup WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userIdToQuery);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("name");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "Valued Customer";
    }
    private String[] getMovieAndScheduleDetails(int representativeBookingId) {
        String query = "SELECT m.title, s.showtime, cr.room_name " +
                       "FROM bookings b " +
                       "JOIN schedules s ON b.schedule_id = s.schedule_id " +
                       "JOIN movies m ON s.movie_id = m.movie_id " +
                       "JOIN cinema_rooms cr ON s.room_id = cr.room_id " +
                       "WHERE b.booking_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, representativeBookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String movieTitle = rs.getString("title");
                    Timestamp showtimeTs = rs.getTimestamp("showtime");
                    String cinemaRoom = rs.getString("room_name");
                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy h:mm a");
                    String scheduleStr = (showtimeTs != null) ? sdf.format(showtimeTs) : "N/A";
                    return new String[]{movieTitle, scheduleStr, cinemaRoom};
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return new String[]{"N/A", "N/A", "N/A"};
    }

    // --- Helper methods for creating styled UI components ---
    private JPanel createInnerPanel(String title) { // Now used for Gcash, CardType, CardDetails
        JPanel panel = new JPanel(); // Will use specific layouts internally
        panel.setBackground(PANEL_COLOR); // Dark background for these inner panels
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER_COLOR, 1), // Subtle border
            new EmptyBorder(15, 15, 15, 15) // Padding
        ));
        // Title for these panels is now added directly within setupLayout()
        return panel;
    }
    private JRadioButton createRadioButton(String text) {
        JRadioButton radioButton = new JRadioButton(text);
        radioButton.setForeground(TEXT_COLOR);
        radioButton.setBackground(BACKGROUND_COLOR); // Match main background
        radioButton.setFont(SEGOE_PLAIN_14);
        radioButton.setFocusPainted(false);
        radioButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return radioButton;
    }
    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBackground(FIELD_BACKGROUND);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setFont(SEGOE_PLAIN_14);
        comboBox.setBorder(BorderFactory.createLineBorder(FIELD_BORDER_COLOR));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setBackground(isSelected ? PRIMARY_COLOR.darker() : FIELD_BACKGROUND);
                label.setForeground(TEXT_COLOR);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
                return label;
            }
        });
        return comboBox;
    }
    private JTextField createTextField(String placeholder) {
        JTextField textField = new JTextField(20);
        textField.setBackground(FIELD_BACKGROUND);
        textField.setForeground(TEXT_COLOR);
        textField.setCaretColor(PRIMARY_COLOR);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER_COLOR, 1),
                new EmptyBorder(8, 10, 8, 10)));
        // Placeholder text handled by TextPrompt if you add it back, or manually
        return textField;
    }
    private void stylePasswordField(JPasswordField pf) {
        pf.setBackground(FIELD_BACKGROUND);
        pf.setForeground(TEXT_COLOR);
        pf.setCaretColor(PRIMARY_COLOR);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }
    private JButton createStyledButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        final Color originalBg = bgColor;
        final Color hoverBg = bgColor.brighter();
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { button.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e) { button.setBackground(originalBg); }
        });
        return button;
    }
    private ImageIcon loadGCashQRImage() {
        try {
            java.net.URL imageURL = getClass().getResource("/movie/ticketing/system/icons/GCash-QR-Code.jpg");
            if (imageURL != null) return new ImageIcon(imageURL);
            java.io.File file = new java.io.File("src/movie/ticketing/system/icons/GCash-QR-Code.jpg");
            if (file.exists()) return new ImageIcon(file.getAbsolutePath());
            System.err.println("GCash QR code image not found.");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    // Removed colorToHex as it's not used in this version for HTML JLabel

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(() -> {
            List<Integer> testBookingIds = new ArrayList<>();
            testBookingIds.add(1); testBookingIds.add(2);
            new Payment(800.00, "A1, A2 (Test)", testBookingIds, 1);
        });
    }
}
// --- END OF COMPLETE Payment.java ---
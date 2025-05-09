// EmailService.java
package movie.ticketing.system;

import com.mysql.cj.Session;
import com.mysql.cj.protocol.Message;
import com.sun.jdi.connect.Transport;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import java.util.ArrayList;
import java.util.Properties;
import java.util.List;
import javax.mail.Authenticator; // Use jakarta.mail.Authenticator for Jakarta Mail
import javax.mail.Message;    // Use jakarta.mail.Message
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication; // Use jakarta.mail.PasswordAuthentication
import javax.mail.Session;    // Use jakarta.mail.Session
import javax.mail.Transport;  // Use jakarta.mail.Transport
import javax.mail.internet.InternetAddress; // Use jakarta.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage;   // Use jakarta.mail.internet.MimeMessage

public class EmailService {

    // Configure these securely - DO NOT hardcode sensitive credentials directly in production code.
    // Consider environment variables, a configuration file, or a secure vault.
    private static final String SENDER_EMAIL = "uptowntempurcinema@gmail.com"; // Your sender email
    private static final String SENDER_PASSWORD = "YOUR_GMAIL_APP_PASSWORD"; // Use App Password for Gmail

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT_TLS = "587"; // For TLS
    // private static final String SMTP_PORT_SSL = "465"; // For SSL

    public static boolean sendBookingConfirmationEmail(
            String customerEmail,
            String customerName,
            String bookingReference,
            String movieTitle,
            String schedule, // e.g., "October 26, 2023 07:30 PM"
            String cinemaLocation, // e.g., "Uptown Tempur Cinema – Mall of City Center"
            String auditorium,     // e.g., "Cinema 1"
            List<String> seatNames,
            int numberOfTickets,
            String paymentMethod,
            double totalPaid) {

        System.out.println("Attempting to send confirmation email to: " + customerEmail);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // For TLS
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT_TLS);
        // If using SSL (port 465), you might need:
        // props.put("mail.smtp.socketFactory.port", SMTP_PORT_SSL);
        // props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message mimeMessage = new MimeMessage(session);
            mimeMessage.setFrom(new InternetAddress(SENDER_EMAIL, "Uptown Tempur Cinema"));
            mimeMessage.setRecipients(Message.RecipientType.TO, InternetAddress.parse(customerEmail));

            String emailSubject = String.format("🎬 Your Movie Ticket Confirmation – %s on %s",
                    movieTitle, schedule.split(" ")[0] + " " + schedule.split(" ")[1]); // Just date part for subject

            mimeMessage.setSubject(emailSubject);

            String seatsString = String.join(", ", seatNames);
            String ticketType = String.format("%d x Regular Admission", numberOfTickets); // Assuming regular admission

            // HTML content for a nicer email (Optional, but recommended)
            String htmlContent = String.format(
                "<html><body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 20px auto; padding: 20px; border: 1px solid #ddd; border-radius: 5px;'>" +
                "<h2 style='color: #d4af37; text-align: center;'>Uptown Tempur Cinema</h2>" +
                "<p>Hi %s,</p>" +
                "<p>Thank you for your purchase! Below are the details of your movie ticket. " +
                "Please present this email (either printed or on your mobile device) at the cinema entrance.</p>" +
                "<hr style='border: 0; border-top: 1px solid #eee;'>" +
                "<h3 style='color: #d4af37;'>🎟 Movie Ticket Confirmation</h3>" +
                "<table style='width: 100%%; border-collapse: collapse;'>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee; width: 150px;'><strong>Booking Reference:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Movie Title:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Date & Time:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Cinema Location:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Auditorium:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Seats:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Ticket Type:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Payment Method:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>%s</td></tr>" +
                "<tr><td style='padding: 8px; border-bottom: 1px solid #eee;'><strong>Total Paid:</strong></td><td style='padding: 8px; border-bottom: 1px solid #eee;'>₱%.2f</td></tr>" +
                "</table>" +
                "<hr style='border: 0; border-top: 1px solid #eee; margin-top: 20px;'>" +
                "<h3 style='color: #d4af37;'>📍 Arrival Instructions:</h3>" +
                "<ul>" +
                "<li>Please arrive at least 15 minutes before showtime.</li>" +
                "<li>Bring a valid ID if you used a student or senior discount (if applicable).</li>" +
                "<li>Show this email at the gate.</li>" +
                "</ul>" +
                "<p>We hope you enjoy the movie!</p>" +
                "<p>Best regards,<br/>Uptown Tempur Cinema Team</p>" +
                "<hr style='border: 0; border-top: 1px solid #eee;'>" +
                "<p style='text-align: center; font-size: 0.9em; color: #777;'>" +
                "📧 uptowntempurcinema@gmail.com | 📞 09(45) 074 232 3131<br>" + // Use your actual contact
                "🌐 www.megaworld-lifestylemalls.com" + // Use your actual website
                "</p>" +
                "</div>" +
                "</body></html>",
                customerName, bookingReference, movieTitle, schedule, cinemaLocation, auditorium,
                seatsString, ticketType, paymentMethod, totalPaid
            );

            mimeMessage.setContent(htmlContent, "text/html; charset=utf-8");
            // For plain text:
            // mimeMessage.setText(plainTextContent);

            Transport.send(mimeMessage);
            System.out.println("Email sent successfully to " + customerEmail);
            return true;

        } catch (MessagingException e) {
            System.err.println("Error sending email to " + customerEmail + ": " + e.getMessage());
            e.printStackTrace(); // Print full stack trace for debugging
            return false;
        } catch (java.io.UnsupportedEncodingException e) {
            System.err.println("Error setting sender name: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Example usage (you'd call this from Payment.java)
    public static void main(String[] args) {
        List<String> seats = new ArrayList<>();
        seats.add("A1");
        seats.add("A2");

        boolean sent = EmailService.sendBookingConfirmationEmail(
                "your_test_recipient_email@example.com", // << REPLACE with a test recipient
                "Test Customer",
                "BK12345XYZ",
                "Awesome Movie Title",
                "November 10, 2023 08:00 PM",
                "Uptown Tempur Cinema – Mall of City Center",
                "Cinema 3",
                seats,
                2, // number of tickets
                "GCash",
                900.00);

        if (sent) {
            System.out.println("Test email sent successfully.");
        } else {
            System.out.println("Failed to send test email.");
        }
    }
}
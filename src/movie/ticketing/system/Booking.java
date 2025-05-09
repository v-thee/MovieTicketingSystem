// Booking.java
package movie.ticketing.system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Timestamp;

public class Booking {
    private int bookingId;
    private int userId;
    private int scheduleId;
    private int seatId;
    private String bookingStatus;

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Constructors
    public Booking() {}

    public Booking(int userId, int scheduleId, int seatId) {
        this.userId = userId;
        this.scheduleId = scheduleId;
        this.seatId = seatId;
        this.bookingStatus = "Pending"; // Default status
    }

    // Getters and setters ... (keep these as they are)
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }
    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }


    public boolean saveBooking() {
        String query = "INSERT INTO bookings (id, schedule_id, seat_id, booking_status) VALUES (?, ?, ?, ?)";
        System.out.println("Booking.saveBooking: Attempting to insert booking with UserID: " + this.userId +
                           ", ScheduleID: " + this.scheduleId + ", SeatID: " + this.seatId +
                           ", Status: " + this.bookingStatus);

        if (this.userId <= 0 || this.scheduleId <= 0 || this.seatId <= 0) {
            System.err.println("Booking.saveBooking: Invalid IDs passed! UserID: " + this.userId +
                               ", ScheduleID: " + this.scheduleId + ", SeatID: " + this.seatId + ". Aborting save.");
            return false;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, this.userId);
            stmt.setInt(2, this.scheduleId);
            stmt.setInt(3, this.seatId);
            stmt.setString(4, this.bookingStatus);

            int rowsAffected = stmt.executeUpdate();
            System.out.println("Booking.saveBooking: Rows affected by insert: " + rowsAffected);

            if (rowsAffected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.bookingId = rs.getInt(1);
                        System.out.println("Booking.saveBooking: Generated booking_id: " + this.bookingId);
                    } else {
                        System.err.println("Booking.saveBooking: Failed to retrieve generated booking_id, but insert was successful.");
                    }
                }
                return true;
            } else {
                 System.err.println("Booking.saveBooking: Insert failed, 0 rows affected.");
            }
        } catch (SQLException e) {
            System.err.println("Booking.saveBooking: SQL Exception during insert!");
            e.printStackTrace();
        }
        return false;
    }

    // Instance method: Updates the status of THIS booking object and reflects it in the DB.
    public boolean updateBookingStatus(String newStatus) {
        // Check if the current object has a valid bookingId
        if (this.bookingId <= 0) {
            System.err.println("Booking.updateBookingStatus (instance): Cannot update, bookingId is not set or invalid for this object.");
            return false;
        }
        boolean success = updateBookingStatusById(this.bookingId, newStatus);
        if (success) {
            this.bookingStatus = newStatus; // Update the status of the current object in memory
        }
        return success;
    }

    // Static method: Updates any booking's status in the DB given its ID.
// Inside Booking.java
public static boolean updateBookingStatusById(int bookingIdToUpdate, String newStatus) {
    String query = "UPDATE bookings SET booking_status = ? WHERE booking_id = ?";
    System.out.println("Booking.updateBookingStatusById: Updating booking_id " + bookingIdToUpdate + " to status '" + newStatus + "'"); // Log input

    if (bookingIdToUpdate <= 0) {
        System.err.println("Booking.updateBookingStatusById: Invalid booking_id: " + bookingIdToUpdate); // Log error
        return false;
    }

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
         PreparedStatement stmt = conn.prepareStatement(query)) {

        stmt.setString(1, newStatus);
        stmt.setInt(2, bookingIdToUpdate);

        int rowsAffected = stmt.executeUpdate();
        System.out.println("Booking.updateBookingStatusById: For booking_id " + bookingIdToUpdate + ", Rows affected: " + rowsAffected); // Log result

        if (rowsAffected > 0) {
            System.out.println("Booking.updateBookingStatusById: Successfully updated booking_id " + bookingIdToUpdate + ". Returning true.");
            return true;
        } else {
            System.err.println("Booking.updateBookingStatusById: UPDATE did not affect any rows for booking_id " + bookingIdToUpdate + ". Returning false.");
            return false; // Explicitly return false if no rows affected
        }

    } catch (SQLException e) {
        System.err.println("Booking.updateBookingStatusById: SQL Exception for booking_id " + bookingIdToUpdate + " while updating to '" + newStatus + "':"); // Log error
        e.printStackTrace(); // Print full stack trace
    }
    System.err.println("Booking.updateBookingStatusById: Reached end of method (likely due to exception or no rows affected), returning false for booking_id " + bookingIdToUpdate); // Fallback log
    return false;
}

    // Get bookings by user ID
    public static List<Booking> getBookingsByUserId(int userId) {
        // ... (implementation as before)
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Booking booking = new Booking();
                    booking.setBookingId(rs.getInt("booking_id"));
                    booking.setUserId(rs.getInt("id"));
                    // System.out.println("User ID: " + userId); // Redundant, already have it
                    booking.setScheduleId(rs.getInt("schedule_id"));
                    booking.setSeatId(rs.getInt("seat_id"));
                    booking.setBookingStatus(rs.getString("booking_status"));
                    
                    bookings.add(booking);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // Check if a seat is already booked for a specific schedule
    public static boolean isSeatBooked(int scheduleId, int seatId) {
        // ... (implementation as before)
        String query = "SELECT COUNT(*) FROM bookings WHERE schedule_id = ? AND seat_id = ? AND booking_status != 'Cancelled'";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, scheduleId);
            stmt.setInt(2, seatId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get seat details by seat ID
    public static String getSeatDetails(int seatId) {
        // ... (implementation as before)
        String query = "SELECT seat_row, seat_number FROM seats WHERE seat_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, seatId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("seat_row") + rs.getInt("seat_number");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }

    // Get schedule details by schedule ID
    public static String getScheduleDetails(int scheduleId) {
        // ... (implementation as before)
        String query = "SELECT m.title, s.showtime, r.room_name " +
                       "FROM schedules s " +
                       "JOIN movies m ON s.movie_id = m.movie_id " +
                       "JOIN cinema_rooms r ON s.room_id = r.room_id " +
                       "WHERE s.schedule_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, scheduleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Format the showtime for better readability
                    Timestamp showtimeTimestamp = rs.getTimestamp("showtime");
                    String formattedShowtime = "N/A";
                    if (showtimeTimestamp != null) {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy hh:mm a");
                        formattedShowtime = sdf.format(showtimeTimestamp);
                    }
                    return "Movie: " + rs.getString("title") + 
                           ", Time: " + formattedShowtime + 
                           ", Room: " + rs.getString("room_name");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }
}
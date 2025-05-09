package movie.ticketing.system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
    
    // Getters and setters
    public int getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getScheduleId() {
        return scheduleId;
    }
    
    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }
    
    public int getSeatId() {
        return seatId;
    }
    
    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }
    
    public String getBookingStatus() {
        return bookingStatus;
    }
    
    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }
    
    // Save booking to database
public boolean saveBooking() {
    String query = "INSERT INTO bookings (id, schedule_id, seat_id, booking_status) VALUES (?, ?, ?, ?)";

    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
         PreparedStatement stmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {

        stmt.setInt(1, userId);        // 'id' in the table (user ID)
        stmt.setInt(2, scheduleId);
        stmt.setInt(3, seatId);
        stmt.setString(4, bookingStatus);

        int rowsAffected = stmt.executeUpdate();

        if (rowsAffected > 0) {
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.bookingId = rs.getInt(1); // booking_id
                }
            }
            return true;
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return false;
}
    
    // Update booking status
    public boolean updateBookingStatus(String newStatus) {
        String query = "UPDATE bookings SET booking_status = ? WHERE booking_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, newStatus);
            stmt.setInt(2, bookingId);
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                this.bookingStatus = newStatus;
                return true;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get bookings by user ID
    public static List<Booking> getBookingsByUserId(int userId) {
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
                    System.out.println("User ID: " + userId);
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
        String query = "SELECT m.title, s.showtime, r.room_name " +
                       "FROM schedules s " +
                       "JOIN movies m ON s.movie_id = m.movie_id " +
                       "JOIN cinema_rooms r ON s.room_id = r.room_id " +
                       "WHERE s.schedule_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, scheduleId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return "Movie: " + rs.getString("title") + 
                           ", Time: " + rs.getString("showtime") + 
                           ", Room: " + rs.getString("room_name");
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return "";
    }
}
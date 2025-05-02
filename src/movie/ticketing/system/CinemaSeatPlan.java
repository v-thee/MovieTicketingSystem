package movie.ticketing.system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class CinemaSeatPlan {

    private int roomId;
    private String seatRow;
    private int seatNumber;
    private String seatStatus;

    // Constructor
    public CinemaSeatPlan(int roomId, String seatRow, int seatNumber, String seatStatus) {
        this.roomId = roomId;
        this.seatRow = seatRow;
        this.seatNumber = seatNumber;
        this.seatStatus = seatStatus;
    }

    // Save seat to the database
    public void saveSeat() {
        String query = "INSERT INTO seats (room_id, seat_row, seat_number, seat_status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/movieticketingsystem", "root", "");
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, roomId);
            stmt.setString(2, seatRow);
            stmt.setInt(3, seatNumber);
            stmt.setString(4, seatStatus);

            stmt.executeUpdate();
            System.out.println("Seat saved successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

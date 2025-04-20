package movie.ticketing.system;
 
 import java.sql.*;
 
 public class Database {
     Connection conn;
     Statement s;
 
     // Constructor to initialize the connection
     public Database() {
         try {
             // Load the JDBC driver (MySQL in this case)
             Class.forName("com.mysql.cj.jdbc.Driver");
 
             // Establish the connection (replace with your DB details)
             conn = DriverManager.getConnection("jdbc:mysql://localhost:3307/movieticketingsystem", "root", "password");
 
             // Create statement object for executing queries
             s = conn.createStatement();
         } catch (Exception e) {
             e.printStackTrace();
         }
     }
 }
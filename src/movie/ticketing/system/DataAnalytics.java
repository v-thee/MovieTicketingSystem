// DataAnalytics.java
package movie.ticketing.system;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap; // For ordered map for chart

// JFreeChart imports
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;

public class DataAnalytics extends JFrame {

    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movieticketingsystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Colors & Fonts (can be inherited or defined locally)
    private final Color BACKGROUND_COLOR = new Color(18, 18, 18);
    private final Color ACCENT_COLOR = new Color(212, 175, 55); // Gold
    private final Color TEXT_COLOR = new Color(240, 240, 240);
    private final Color PANEL_COLOR = new Color(30, 30, 30);
    private final Font TITLE_FONT = new Font("Montserrat", Font.BOLD, 24);
    private final Font HEADER_FONT = new Font("Montserrat", Font.BOLD, 18);
    private final Font VALUE_FONT = new Font("Montserrat", Font.BOLD, 20);
    private final Font LABEL_FONT = new Font("Montserrat", Font.PLAIN, 14);

    private JPanel mainPanel;
    private JPanel summaryPanel;
    private JPanel chartsPanel;

    public DataAnalytics() {
        setTitle("Data Analytics - Uptown Cinema");
        setSize(1200, 700); // Adjusted size
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Dispose so Admin window remains
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(20, 20)); // Add some gaps

        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Cinema Data Analytics");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(new EmptyBorder(0,0,20,0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        summaryPanel = new JPanel(); // Will hold text-based stats
        summaryPanel.setBackground(PANEL_COLOR);
        summaryPanel.setLayout(new GridLayout(2, 2, 15, 15)); // For 4 summary stats
        summaryPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR), "Key Metrics",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                HEADER_FONT, ACCENT_COLOR
        ));
        mainPanel.add(summaryPanel, BorderLayout.WEST); // Summary on the left


        chartsPanel = new JPanel(); // Will hold charts
        chartsPanel.setBackground(PANEL_COLOR);
        chartsPanel.setLayout(new BoxLayout(chartsPanel, BoxLayout.Y_AXIS)); // Stack charts vertically
        chartsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR), "Visualizations",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                HEADER_FONT, ACCENT_COLOR
        ));

        JScrollPane chartsScrollPane = new JScrollPane(chartsPanel);
        chartsScrollPane.setBackground(PANEL_COLOR);
        chartsScrollPane.getViewport().setBackground(PANEL_COLOR);
        chartsScrollPane.setBorder(null);
        mainPanel.add(chartsScrollPane, BorderLayout.CENTER);


        add(mainPanel);

        loadAnalyticsData();

        setVisible(true);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void loadAnalyticsData() {
        summaryPanel.removeAll(); // Clear previous stats
        chartsPanel.removeAll();  // Clear previous charts

        DecimalFormat currencyFormat = new DecimalFormat("₱#,##0.00");
        DecimalFormat countFormat = new DecimalFormat("#,##0");

        // 1. Total Revenue
        double totalRevenue = 0;
        String queryTotalRevenue = "SELECT SUM(payment_amount) FROM payment_status WHERE payment_status = 'Paid'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(queryTotalRevenue);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) totalRevenue = rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        summaryPanel.add(createMetricPanel("Total Revenue", currencyFormat.format(totalRevenue)));

        // 2. Total Paid Bookings
        int totalBookings = 0;
        String queryTotalBookings = "SELECT COUNT(*) FROM bookings WHERE booking_status = 'Confirmed' OR booking_status = 'Paid'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(queryTotalBookings);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) totalBookings = rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        summaryPanel.add(createMetricPanel("Total Confirmed Bookings", countFormat.format(totalBookings)));

        // 3. Average Ticket Price (based on paid transactions)
        double avgTicketPrice = 0;
        if (totalBookings > 0) { // Avoid division by zero
            // This is a rough average. A more accurate one would be total revenue / total number of tickets sold (which might be sum of (totalAmount / number of seats in that booking))
            // For simplicity, let's use total revenue / total paid bookings.
             String queryAvgPrice = "SELECT AVG(payment_amount / (SELECT COUNT(*) FROM bookings b2 WHERE b2.booking_id = ps.booking_id)) " +
                                   "FROM payment_status ps WHERE ps.payment_status = 'Paid' AND ps.booking_id IN (SELECT booking_id FROM bookings WHERE booking_status IN ('Confirmed', 'Paid'))";
            // This query is complex. A simpler, though less accurate, approach if each payment_status is for one ticket:
            // String queryAvgPrice = "SELECT AVG(payment_amount) FROM payment_status WHERE payment_status = 'Paid'";
            // Or if one payment_status can cover multiple bookings (which is what we set up):
            // We need to know how many tickets each payment record covers.
            // Let's assume for now, each 'Paid' booking in the bookings table cost the default seatPrice.
            if (totalBookings > 0) avgTicketPrice = totalRevenue / totalBookings;

        }
        summaryPanel.add(createMetricPanel("Avg. Revenue per Booking", currencyFormat.format(avgTicketPrice)));


        // 4. Number of Unique Customers (who made paid bookings)
        int uniqueCustomers = 0;
        String queryUniqueCustomers = "SELECT COUNT(DISTINCT b.id) FROM bookings b JOIN payment_status ps ON b.booking_id = ps.booking_id WHERE ps.payment_status = 'Paid'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(queryUniqueCustomers);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) uniqueCustomers = rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        summaryPanel.add(createMetricPanel("Unique Paying Customers", countFormat.format(uniqueCustomers)));


        // --- Charts ---
        // Chart 1: Revenue per Movie
        Map<String, Double> revenuePerMovie = getRevenuePerMovie();
        if (!revenuePerMovie.isEmpty()) {
            chartsPanel.add(createBarChartPanel(revenuePerMovie, "Revenue per Movie", "Movie Title", "Total Revenue (₱)"));
        } else {
            chartsPanel.add(new JLabel("No revenue data per movie available.") {{ setForeground(TEXT_COLOR); setFont(LABEL_FONT);}});
        }

        chartsPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer

        // Chart 2: Bookings per Day of the Week (Example)
        Map<String, Integer> bookingsByDay = getBookingsByDayOfWeek();
         if (!bookingsByDay.isEmpty()) {
            chartsPanel.add(createBarChartPanelInt(bookingsByDay, "Bookings by Day of Week", "Day of Week", "Number of Bookings"));
        } else {
            chartsPanel.add(new JLabel("No booking data by day available.") {{ setForeground(TEXT_COLOR); setFont(LABEL_FONT);}});
        }


        summaryPanel.revalidate();
        summaryPanel.repaint();
        chartsPanel.revalidate();
        chartsPanel.repaint();
    }

    private JPanel createMetricPanel(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout(5,5));
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR.darker(), 1),
                new EmptyBorder(15,15,15,15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(LABEL_FONT);
        titleLabel.setForeground(TEXT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(VALUE_FONT);
        valueLabel.setForeground(ACCENT_COLOR);
        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }

    private Map<String, Double> getRevenuePerMovie() {
        Map<String, Double> data = new LinkedHashMap<>(); // Use LinkedHashMap to maintain insertion order for chart
        String query = "SELECT m.title, SUM(ps.payment_amount) AS total_revenue " +
                       "FROM movies m " +
                       "JOIN schedules s ON m.movie_id = s.movie_id " +
                       "JOIN bookings b ON s.schedule_id = b.schedule_id " +
                       "JOIN payment_status ps ON b.booking_id = ps.booking_id " +
                       "WHERE ps.payment_status = 'Paid' " +
                       "GROUP BY m.movie_id, m.title " +
                       "ORDER BY total_revenue DESC LIMIT 10"; // Top 10 movies
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("title"), rs.getDouble("total_revenue"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    private Map<String, Integer> getBookingsByDayOfWeek() {
        Map<String, Integer> data = new LinkedHashMap<>();
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        // Initialize map with all days to ensure order and presence
        for(String day : days) data.put(day, 0);

        // DAYOFWEEK returns 1 for Sunday, 2 for Monday, ..., 7 for Saturday
        String query = "SELECT DAYNAME(b.booking_timestamp_column) AS day_of_week, COUNT(b.booking_id) AS booking_count " +
                       "FROM bookings b " +
                       "WHERE b.booking_status IN ('Confirmed', 'Paid') " + // Consider only confirmed/paid bookings
                       "GROUP BY day_of_week " +
                       "ORDER BY FIELD(day_of_week, 'Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday')";
        // IMPORTANT: You need a timestamp column in your `bookings` table (e.g., `booking_timestamp_column DATETIME DEFAULT CURRENT_TIMESTAMP`)
        // For now, I'll use `payment_status.payment_date` as a proxy if your bookings table doesn't have a timestamp
        String proxyQuery = "SELECT DAYNAME(ps.payment_date) AS day_of_week, COUNT(DISTINCT ps.booking_id) AS booking_count " +
                            "FROM payment_status ps " +
                            "WHERE ps.payment_status = 'Paid' " +
                            "GROUP BY day_of_week " +
                            "ORDER BY FIELD(day_of_week, 'Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday')";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(proxyQuery); // Using proxyQuery for now
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("day_of_week"), rs.getInt("booking_count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }


    private ChartPanel createBarChartPanel(Map<String, Double> data, String title, String categoryAxisLabel, String valueAxisLabel) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), valueAxisLabel, entry.getKey());
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                title,
                categoryAxisLabel,
                valueAxisLabel,
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false); // No legend, tooltips, no URLs

        styleChart(barChart);
        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setPreferredSize(new Dimension(getWidth() - summaryPanel.getWidth() - 80 , 300)); // Adjust height
        chartPanel.setBackground(PANEL_COLOR);
        return chartPanel;
    }
    
    private ChartPanel createBarChartPanelInt(Map<String, Integer> data, String title, String categoryAxisLabel, String valueAxisLabel) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            dataset.addValue(entry.getValue(), valueAxisLabel, entry.getKey());
        }

        JFreeChart barChart = ChartFactory.createBarChart(title, categoryAxisLabel, valueAxisLabel, dataset, PlotOrientation.VERTICAL, false, true, false);
        styleChart(barChart);
        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setPreferredSize(new Dimension(getWidth() - summaryPanel.getWidth() - 80, 300));
        chartPanel.setBackground(PANEL_COLOR);
        return chartPanel;
    }


    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(PANEL_COLOR);
        chart.getTitle().setPaint(ACCENT_COLOR);
        chart.getTitle().setFont(HEADER_FONT);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(BACKGROUND_COLOR); // Chart area background
        plot.setDomainGridlinePaint(PANEL_COLOR.darker());
        plot.setRangeGridlinePaint(PANEL_COLOR.darker());

        // Customize bar renderer
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, ACCENT_COLOR); // Color for the bars
        renderer.setDrawBarOutline(false);
        renderer.setItemMargin(0.10); // Margin between bars in the same category (not relevant for single series)

        // Customize axes
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setLabelPaint(TEXT_COLOR);
        domainAxis.setTickLabelPaint(TEXT_COLOR);
        domainAxis.setLabelFont(LABEL_FONT);
        domainAxis.setTickLabelFont(LABEL_FONT.deriveFont(10f));
        domainAxis.setMaximumCategoryLabelWidthRatio(0.8f); // Prevent long labels from overlapping

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setLabelPaint(TEXT_COLOR);
        rangeAxis.setTickLabelPaint(TEXT_COLOR);
        rangeAxis.setLabelFont(LABEL_FONT);
        rangeAxis.setTickLabelFont(LABEL_FONT.deriveFont(10f));
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Ensure JFreeChart JARs are in classpath
            try {
                 new DataAnalytics();
            } catch (Exception e) {
                e.printStackTrace();
                 JOptionPane.showMessageDialog(null, "Error launching Data Analytics. Ensure JFreeChart library is configured.\n" + e.getMessage(), "Startup Error", JOptionPane.ERROR_MESSAGE);
            }

        });
    }
}
package backend.service;

import backend.database.DBConnection;
import backend.model.Payment;
import backend.model.Vehicle;

import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PaymentService class handles payment calculation and recording
 */
public class PaymentService {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Calculate parking fee based on vehicle type and duration
     * @param vehicle Vehicle object with fee information
     * @param entryTime Entry time
     * @param exitTime Exit time
     * @return Payment object with calculated fee
     */
    public Payment calculateFee(Vehicle vehicle, LocalDateTime entryTime, LocalDateTime exitTime) {
        // Calculate duration in hours (round up)
        Duration duration = Duration.between(entryTime, exitTime);
        double hours = Math.ceil(duration.toMinutes() / 60.0);
        
        if (hours < 1) {
            hours = 1; // Minimum 1 hour charge
        }
        
        double fee = hours * vehicle.getFeePerHour();
        
        Payment payment = new Payment();
        payment.setVehicleNumber(vehicle.getVehicleNumber());
        payment.setEntryTime(entryTime);
        payment.setExitTime(exitTime);
        payment.setHours(hours);
        payment.setFee(fee);
        
        return payment;
    }
    
    /**
     * Record payment in database
     * @param payment Payment object
     * @return true if successful, false otherwise
     */
    public boolean recordPayment(Payment payment) {
        String sql = "INSERT INTO payments (vehicle_number, entry_time, exit_time, hours, fee) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, payment.getVehicleNumber());
            pstmt.setString(2, payment.getEntryTime().format(formatter));
            pstmt.setString(3, payment.getExitTime().format(formatter));
            pstmt.setDouble(4, payment.getHours());
            pstmt.setDouble(5, payment.getFee());
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get total revenue (all time)
     */
    public double getTodayRevenue() {
        String sql = "SELECT COALESCE(SUM(fee), 0) as revenue FROM payments";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}

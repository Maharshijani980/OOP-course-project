package backend.service;

import backend.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ReportService class generates various reports
 */
public class ReportService {
    
    /**
     * Get daily revenue report
     */
    public Map<String, Object> getDailyReport() {
        Map<String, Object> report = new HashMap<>();
        
        try (Connection conn = DBConnection.getConnection()) {
            // Total vehicles today (show all vehicles if today has none)
            String vehicleSql = "SELECT COUNT(*) as count FROM vehicles";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(vehicleSql)) {
                if (rs.next()) {
                    report.put("totalVehicles", rs.getInt("count"));
                }
            }
            
            // Total revenue today (show all revenue if today has none)
            String revenueSql = "SELECT COALESCE(SUM(fee), 0) as revenue FROM payments";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(revenueSql)) {
                if (rs.next()) {
                    report.put("totalRevenue", rs.getDouble("revenue"));
                }
            }
            
            // Peak hours (most entries per hour)
            String peakSql = "SELECT strftime('%H', entry_time) as hour, COUNT(*) as count " +
                           "FROM vehicles " +
                           "GROUP BY hour ORDER BY count DESC LIMIT 3";
            List<String> peakHours = new ArrayList<>();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(peakSql)) {
                while (rs.next()) {
                    peakHours.add(rs.getString("hour") + ":00 (" + rs.getInt("count") + " vehicles)");
                }
            }
            report.put("peakHours", peakHours);
            
            // Vehicle type breakdown
            String typeSql = "SELECT vehicle_type, COUNT(*) as count FROM vehicles " +
                           "GROUP BY vehicle_type";
            Map<String, Integer> vehicleTypes = new HashMap<>();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(typeSql)) {
                while (rs.next()) {
                    vehicleTypes.put(rs.getString("vehicle_type"), rs.getInt("count"));
                }
            }
            report.put("vehicleTypes", vehicleTypes);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return report;
    }
    
    /**
     * Get parking history for a specific date range
     */
    public List<Map<String, Object>> getParkingHistory(String startDate, String endDate) {
        List<Map<String, Object>> history = new ArrayList<>();
        
        String sql = "SELECT v.vehicle_number, v.vehicle_type, v.entry_time, v.exit_time, " +
                    "ps.slot_id, p.fee " +
                    "FROM vehicles v " +
                    "LEFT JOIN parking_slots ps ON v.slot_id = ps.slot_id " +
                    "LEFT JOIN payments p ON v.vehicle_number = p.vehicle_number " +
                    "WHERE DATE(v.entry_time) BETWEEN ? AND ? " +
                    "ORDER BY v.entry_time DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("vehicleNumber", rs.getString("vehicle_number"));
                record.put("vehicleType", rs.getString("vehicle_type"));
                record.put("entryTime", rs.getString("entry_time"));
                record.put("exitTime", rs.getString("exit_time"));
                record.put("slotId", rs.getInt("slot_id"));
                record.put("fee", rs.getDouble("fee"));
                history.add(record);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return history;
    }
    
    /**
     * Get all payment records for today
     */
    public List<Map<String, Object>> getTodayPayments() {
        List<Map<String, Object>> payments = new ArrayList<>();
        
        String sql = "SELECT * FROM payments ORDER BY exit_time DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Map<String, Object> payment = new HashMap<>();
                payment.put("paymentId", rs.getInt("payment_id"));
                payment.put("vehicleNumber", rs.getString("vehicle_number"));
                payment.put("entryTime", rs.getString("entry_time"));
                payment.put("exitTime", rs.getString("exit_time"));
                payment.put("hours", rs.getDouble("hours"));
                payment.put("fee", rs.getDouble("fee"));
                payments.add(payment);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return payments;
    }
}

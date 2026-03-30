package backend.service;

import backend.database.DBConnection;
import backend.model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ReservationService class handles parking slot reservations
 */
public class ReservationService {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Reserve a parking slot
     * @param reservation Reservation object
     * @return true if successful, false otherwise
     */
    public boolean reserveSlot(Reservation reservation) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Find available slot for the vehicle type
            String findSlot = "SELECT slot_id FROM parking_slots WHERE slot_type = ? AND status = 'available' LIMIT 1";
            int slotId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(findSlot)) {
                pstmt.setString(1, reservation.getVehicleType());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    slotId = rs.getInt("slot_id");
                } else {
                    conn.rollback();
                    return false; // No slots available
                }
            }
            
            // Update slot status to reserved
            String updateSlot = "UPDATE parking_slots SET status = 'reserved' WHERE slot_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSlot)) {
                pstmt.setInt(1, slotId);
                pstmt.executeUpdate();
            }
            
            // Insert reservation record
            String insertReservation = "INSERT INTO reservations (vehicle_number, vehicle_type, slot_id, reservation_time, status) VALUES (?, ?, ?, ?, 'active')";
            try (PreparedStatement pstmt = conn.prepareStatement(insertReservation)) {
                pstmt.setString(1, reservation.getVehicleNumber());
                pstmt.setString(2, reservation.getVehicleType());
                pstmt.setInt(3, slotId);
                pstmt.setString(4, reservation.getReservationTime().format(formatter));
                pstmt.executeUpdate();
            }
            
            reservation.setSlotId(slotId);
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    /**
     * Get all active reservations
     */
    public List<Reservation> getActiveReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE status = 'active' ORDER BY reservation_time DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setReservationId(rs.getInt("reservation_id"));
                reservation.setVehicleNumber(rs.getString("vehicle_number"));
                reservation.setVehicleType(rs.getString("vehicle_type"));
                reservation.setSlotId(rs.getInt("slot_id"));
                reservation.setReservationTime(LocalDateTime.parse(rs.getString("reservation_time"), formatter));
                reservation.setStatus(rs.getString("status"));
                reservations.add(reservation);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reservations;
    }
    
    /**
     * Cancel a reservation
     */
    public boolean cancelReservation(int reservationId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Get slot_id from reservation
            String getSlotId = "SELECT slot_id FROM reservations WHERE reservation_id = ?";
            int slotId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(getSlotId)) {
                pstmt.setInt(1, reservationId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    slotId = rs.getInt("slot_id");
                }
            }
            
            if (slotId == -1) {
                conn.rollback();
                return false;
            }
            
            // Update reservation status
            String updateReservation = "UPDATE reservations SET status = 'cancelled' WHERE reservation_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateReservation)) {
                pstmt.setInt(1, reservationId);
                pstmt.executeUpdate();
            }
            
            // Update slot status to available
            String updateSlot = "UPDATE parking_slots SET status = 'available' WHERE slot_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSlot)) {
                pstmt.setInt(1, slotId);
                pstmt.executeUpdate();
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}

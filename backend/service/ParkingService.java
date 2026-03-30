package backend.service;

import backend.database.DBConnection;
import backend.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ParkingService class handles all parking-related operations
 * Demonstrates business logic layer with database operations
 */
public class ParkingService {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Get available slot for a specific vehicle type
     * @param vehicleType Type of vehicle (Bike/Car/Truck)
     * @return ParkingSlot object or null if no slot available
     */
    public ParkingSlot getAvailableSlot(String vehicleType) {
        String sql = "SELECT * FROM parking_slots WHERE slot_type = ? AND status = 'available' LIMIT 1";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, vehicleType);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                ParkingSlot slot = new ParkingSlot();
                slot.setSlotId(rs.getInt("slot_id"));
                slot.setSlotType(rs.getString("slot_type"));
                slot.setStatus(rs.getString("status"));
                slot.setSection(rs.getString("section"));
                slot.setFloor(rs.getInt("floor"));
                return slot;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Assign slot and record vehicle entry
     * @param vehicle Vehicle object
     * @param slot ParkingSlot object
     * @return true if successful, false otherwise
     */
    public boolean assignSlot(Vehicle vehicle, ParkingSlot slot) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Update slot status to occupied
            String updateSlot = "UPDATE parking_slots SET status = 'occupied' WHERE slot_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSlot)) {
                pstmt.setInt(1, slot.getSlotId());
                pstmt.executeUpdate();
            }
            
            // Insert vehicle entry record
            String insertVehicle = "INSERT INTO vehicles (vehicle_number, vehicle_type, slot_id, entry_time) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertVehicle)) {
                pstmt.setString(1, vehicle.getVehicleNumber());
                pstmt.setString(2, vehicle.getVehicleType());
                pstmt.setInt(3, slot.getSlotId());
                pstmt.setString(4, LocalDateTime.now().format(formatter));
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
    
    /**
     * Get vehicle information by vehicle number
     * @param vehicleNumber Vehicle registration number
     * @return Map containing vehicle details
     */
    public VehicleDetails getVehicleDetails(String vehicleNumber) {
        String sql = "SELECT v.*, ps.section, ps.floor FROM vehicles v " +
                    "JOIN parking_slots ps ON v.slot_id = ps.slot_id " +
                    "WHERE v.vehicle_number = ? AND v.exit_time IS NULL";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, vehicleNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                VehicleDetails details = new VehicleDetails();
                details.vehicleNumber = rs.getString("vehicle_number");
                details.vehicleType = rs.getString("vehicle_type");
                details.slotId = rs.getInt("slot_id");
                details.entryTime = LocalDateTime.parse(rs.getString("entry_time"), formatter);
                details.section = rs.getString("section");
                details.floor = rs.getInt("floor");
                return details;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Release parking slot when vehicle exits
     * @param vehicleNumber Vehicle registration number
     * @return true if successful, false otherwise
     */
    public boolean releaseSlot(String vehicleNumber) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Get slot_id from vehicle record
            String getSlotId = "SELECT slot_id FROM vehicles WHERE vehicle_number = ? AND exit_time IS NULL";
            int slotId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(getSlotId)) {
                pstmt.setString(1, vehicleNumber);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    slotId = rs.getInt("slot_id");
                }
            }
            
            if (slotId == -1) {
                conn.rollback();
                return false;
            }
            
            // Update vehicle exit time
            String updateVehicle = "UPDATE vehicles SET exit_time = ? WHERE vehicle_number = ? AND exit_time IS NULL";
            try (PreparedStatement pstmt = conn.prepareStatement(updateVehicle)) {
                pstmt.setString(1, LocalDateTime.now().format(formatter));
                pstmt.setString(2, vehicleNumber);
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
    
    /**
     * Get total number of slots
     */
    public int getTotalSlots() {
        String sql = "SELECT COUNT(*) as count FROM parking_slots";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    /**
     * Get number of available slots (not occupied by any active vehicle)
     */
    public int getAvailableSlots() {
        // Fix orphaned slots first
        fixOrphanedSlots();
        
        // Count slots that don't have active vehicles
        String sql = "SELECT COUNT(*) as count FROM parking_slots " +
                     "WHERE slot_id NOT IN (SELECT slot_id FROM vehicles WHERE exit_time IS NULL) " +
                     "AND status != 'reserved'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    /**
     * Get number of occupied slots (slots with active vehicles)
     */
    public int getOccupiedSlots() {
        // Count slots that have active vehicles (no exit_time)
        String sql = "SELECT COUNT(DISTINCT slot_id) as count FROM vehicles WHERE exit_time IS NULL";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    /**
     * Get total vehicles (all time)
     */
    public int getTodayVehicles() {
        String sql = "SELECT COUNT(*) as count FROM vehicles";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    /**
     * Get all parking slots with their current status
     */
    public List<ParkingSlot> getAllSlots() {
        List<ParkingSlot> slots = new ArrayList<>();
        String sql = "SELECT * FROM parking_slots ORDER BY slot_id";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                ParkingSlot slot = new ParkingSlot();
                slot.setSlotId(rs.getInt("slot_id"));
                slot.setSlotType(rs.getString("slot_type"));
                slot.setStatus(rs.getString("status"));
                slot.setSection(rs.getString("section"));
                slot.setFloor(rs.getInt("floor"));
                slots.add(slot);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return slots;
    }
    
    /**
     * Inner class to hold vehicle details
     */
    public static class VehicleDetails {
        public String vehicleNumber;
        public String vehicleType;
        public int slotId;
        public String slotType;
        public String status;
        public LocalDateTime entryTime;
        public String section;
        public int floor;
    }
    
    /**
     * Fix orphaned slot statuses (slots marked occupied but no active vehicle)
     */
    public void fixOrphanedSlots() {
        String sql = "UPDATE parking_slots SET status = 'available' " +
                     "WHERE status = 'occupied' AND slot_id NOT IN " +
                     "(SELECT slot_id FROM vehicles WHERE exit_time IS NULL)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Get all parking slots with vehicle information
     * @return List of VehicleDetails containing slot and vehicle information
     */
    public List<VehicleDetails> getAllSlotsWithVehicles() {
        // First fix any orphaned slots
        fixOrphanedSlots();
        
        List<VehicleDetails> allSlots = new ArrayList<>();
        String sql = "SELECT ps.slot_id, ps.slot_type, ps.status, ps.section, ps.floor, " +
                     "v.vehicle_number, v.vehicle_type, v.entry_time " +
                     "FROM parking_slots ps " +
                     "LEFT JOIN vehicles v ON ps.slot_id = v.slot_id AND v.exit_time IS NULL " +
                     "ORDER BY ps.slot_id";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                VehicleDetails details = new VehicleDetails();
                details.slotId = rs.getInt("slot_id");
                details.slotType = rs.getString("slot_type");
                
                // Determine actual status based on vehicle presence
                String dbStatus = rs.getString("status");
                String vehicleNumber = rs.getString("vehicle_number");
                if (vehicleNumber != null) {
                    details.status = "OCCUPIED";
                } else {
                    details.status = dbStatus != null ? dbStatus.toUpperCase() : "AVAILABLE";
                }
                
                details.section = rs.getString("section");
                details.floor = rs.getInt("floor");
                details.vehicleNumber = vehicleNumber;
                details.vehicleType = rs.getString("vehicle_type");
                
                String entryTimeStr = rs.getString("entry_time");
                if (entryTimeStr != null) {
                    details.entryTime = LocalDateTime.parse(entryTimeStr, formatter);
                }
                
                allSlots.add(details);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allSlots;
    }
}

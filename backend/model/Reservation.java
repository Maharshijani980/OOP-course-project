package backend.model;

import java.time.LocalDateTime;

/**
 * Reservation class for pre-booking parking slots
 * Demonstrates Encapsulation
 */
public class Reservation {
    private int reservationId;
    private String vehicleNumber;
    private String vehicleType;
    private int slotId;
    private LocalDateTime reservationTime;
    private String status; // active, expired, completed
    
    public Reservation() {
    }
    
    public Reservation(String vehicleNumber, String vehicleType, int slotId, LocalDateTime reservationTime) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
        this.slotId = slotId;
        this.reservationTime = reservationTime;
        this.status = "active";
    }
    
    // Getters and Setters
    public int getReservationId() {
        return reservationId;
    }
    
    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }
    
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    
    public String getVehicleType() {
        return vehicleType;
    }
    
    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }
    
    public int getSlotId() {
        return slotId;
    }
    
    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }
    
    public LocalDateTime getReservationTime() {
        return reservationTime;
    }
    
    public void setReservationTime(LocalDateTime reservationTime) {
        this.reservationTime = reservationTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId=" + reservationId +
                ", vehicleNumber='" + vehicleNumber + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", slotId=" + slotId +
                ", reservationTime=" + reservationTime +
                ", status='" + status + '\'' +
                '}';
    }
}

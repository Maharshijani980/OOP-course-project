package backend.model;

import java.time.LocalDateTime;

/**
 * Abstract base class representing a Vehicle
 * Demonstrates Abstraction and Encapsulation
 */
public abstract class Vehicle {
    private String vehicleNumber;
    private String vehicleType;
    private LocalDateTime entryTime;
    private int slotId;
    
    /**
     * Constructor for Vehicle
     * @param vehicleNumber Unique vehicle registration number
     * @param vehicleType Type of vehicle (Car/Bike/Truck)
     */
    public Vehicle(String vehicleNumber, String vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
    }
    
    // Getters and Setters - Demonstrating Encapsulation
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
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }
    
    public int getSlotId() {
        return slotId;
    }
    
    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }
    
    /**
     * Abstract method to get parking fee per hour
     * Must be implemented by subclasses - Demonstrates Polymorphism
     * @return Fee per hour for this vehicle type
     */
    public abstract double getFeePerHour();
    
    /**
     * Abstract method to get preferred slot type
     * @return Preferred slot type for this vehicle
     */
    public abstract String getPreferredSlotType();
    
    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleNumber='" + vehicleNumber + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                ", slotId=" + slotId +
                '}';
    }
}

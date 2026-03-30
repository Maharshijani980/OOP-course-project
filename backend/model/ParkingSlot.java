package backend.model;

/**
 * ParkingSlot class representing a parking space
 * Demonstrates Encapsulation
 */
public class ParkingSlot {
    private int slotId;
    private String slotType; // Bike, Car, Truck
    private String status; // available, occupied, reserved
    private String section; // A, B, C, etc.
    private int floor;
    
    public ParkingSlot() {
    }
    
    public ParkingSlot(int slotId, String slotType, String status, String section, int floor) {
        this.slotId = slotId;
        this.slotType = slotType;
        this.status = status;
        this.section = section;
        this.floor = floor;
    }
    
    // Getters and Setters
    public int getSlotId() {
        return slotId;
    }
    
    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }
    
    public String getSlotType() {
        return slotType;
    }
    
    public void setSlotType(String slotType) {
        this.slotType = slotType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getSection() {
        return section;
    }
    
    public void setSection(String section) {
        this.section = section;
    }
    
    public int getFloor() {
        return floor;
    }
    
    public void setFloor(int floor) {
        this.floor = floor;
    }
    
    @Override
    public String toString() {
        return "ParkingSlot{" +
                "slotId=" + slotId +
                ", slotType='" + slotType + '\'' +
                ", status='" + status + '\'' +
                ", section='" + section + '\'' +
                ", floor=" + floor +
                '}';
    }
}

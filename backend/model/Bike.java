package backend.model;

/**
 * Bike class extending Vehicle
 * Demonstrates Inheritance and Polymorphism
 */
public class Bike extends Vehicle {
    private static final double FEE_PER_HOUR = 10.0;
    
    public Bike(String vehicleNumber) {
        super(vehicleNumber, "Bike");
    }
    
    @Override
    public double getFeePerHour() {
        return FEE_PER_HOUR;
    }
    
    @Override
    public String getPreferredSlotType() {
        return "Bike";
    }
}

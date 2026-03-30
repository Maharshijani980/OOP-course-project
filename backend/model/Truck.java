package backend.model;

/**
 * Truck class extending Vehicle
 * Demonstrates Inheritance and Polymorphism
 */
public class Truck extends Vehicle {
    private static final double FEE_PER_HOUR = 30.0;
    
    public Truck(String vehicleNumber) {
        super(vehicleNumber, "Truck");
    }
    
    @Override
    public double getFeePerHour() {
        return FEE_PER_HOUR;
    }
    
    @Override
    public String getPreferredSlotType() {
        return "Truck";
    }
}

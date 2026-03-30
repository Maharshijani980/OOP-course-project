package backend.model;

/**
 * Car class extending Vehicle
 * Demonstrates Inheritance and Polymorphism
 */
public class Car extends Vehicle {
    private static final double FEE_PER_HOUR = 20.0;
    
    public Car(String vehicleNumber) {
        super(vehicleNumber, "Car");
    }
    
    @Override
    public double getFeePerHour() {
        return FEE_PER_HOUR;
    }
    
    @Override
    public String getPreferredSlotType() {
        return "Car";
    }
}

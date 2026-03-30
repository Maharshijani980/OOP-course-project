package backend.model;

import java.time.LocalDateTime;

/**
 * Payment class for parking fee transactions
 * Demonstrates Encapsulation
 */
public class Payment {
    private int paymentId;
    private String vehicleNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;
    private double hours;
    
    public Payment() {
    }
    
    public Payment(String vehicleNumber, LocalDateTime entryTime, LocalDateTime exitTime, double fee, double hours) {
        this.vehicleNumber = vehicleNumber;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.fee = fee;
        this.hours = hours;
    }
    
    // Getters and Setters
    public int getPaymentId() {
        return paymentId;
    }
    
    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }
    
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }
    
    public LocalDateTime getExitTime() {
        return exitTime;
    }
    
    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }
    
    public double getFee() {
        return fee;
    }
    
    public void setFee(double fee) {
        this.fee = fee;
    }
    
    public double getHours() {
        return hours;
    }
    
    public void setHours(double hours) {
        this.hours = hours;
    }
}

package backend.model;

import java.time.LocalDateTime;
import java.awt.image.BufferedImage;

/**
 * Ticket class representing a parking ticket
 * Demonstrates Encapsulation
 */
public class Ticket {
    private int ticketId;
    private String vehicleNumber;
    private int slotNumber;
    private LocalDateTime entryTime;
    private BufferedImage qrCode;
    private String qrCodeData;
    
    public Ticket() {
    }
    
    public Ticket(String vehicleNumber, int slotNumber, LocalDateTime entryTime) {
        this.vehicleNumber = vehicleNumber;
        this.slotNumber = slotNumber;
        this.entryTime = entryTime;
        this.qrCodeData = generateQRData();
    }
    
    /**
     * Generate QR code data string
     */
    private String generateQRData() {
        return String.format("Vehicle:%s|Slot:%d|Time:%s", 
                           vehicleNumber, slotNumber, entryTime.toString());
    }
    
    // Getters and Setters
    public int getTicketId() {
        return ticketId;
    }
    
    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }
    
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    
    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }
    
    public int getSlotNumber() {
        return slotNumber;
    }
    
    public void setSlotNumber(int slotNumber) {
        this.slotNumber = slotNumber;
    }
    
    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    
    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }
    
    public BufferedImage getQrCode() {
        return qrCode;
    }
    
    public void setQrCode(BufferedImage qrCode) {
        this.qrCode = qrCode;
    }
    
    public String getQrCodeData() {
        return qrCodeData;
    }
    
    public void setQrCodeData(String qrCodeData) {
        this.qrCodeData = qrCodeData;
    }
}

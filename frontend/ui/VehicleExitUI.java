package frontend.ui;

import backend.model.*;
import backend.service.ParkingService;
import backend.service.PaymentService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * VehicleExitUI - Vehicle exit and payment processing
 */
public class VehicleExitUI extends JFrame {
    private JTextField vehicleNumberField;
    private JButton searchButton;
    private JButton processExitButton;
    private JLabel entryTimeLabel;
    private JLabel exitTimeLabel;
    private JLabel durationLabel;
    private JLabel feeLabel;
    private ParkingService parkingService;
    private PaymentService paymentService;
    private Dashboard dashboard;
    private ParkingService.VehicleDetails currentVehicle;
    
    public VehicleExitUI(Dashboard dashboard) {
        this.dashboard = dashboard;
        this.parkingService = new ParkingService();
        this.paymentService = new PaymentService();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Vehicle Exit");
        setSize(550, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(231, 76, 60));
        titlePanel.setPreferredSize(new Dimension(550, 60));
        JLabel titleLabel = new JLabel("VEHICLE EXIT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Vehicle Number
        JLabel vehicleNumberLabel = new JLabel("Vehicle Number:");
        vehicleNumberLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(vehicleNumberLabel, gbc);
        
        vehicleNumberField = new JTextField(15);
        vehicleNumberField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(vehicleNumberField, gbc);
        
        searchButton = new JButton("🔍 Search");
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));
        searchButton.setBackground(new Color(52, 152, 219));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        searchButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                searchButton.setBackground(Color.WHITE);
                searchButton.setForeground(new Color(52, 152, 219));
                searchButton.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                searchButton.setBackground(new Color(52, 152, 219));
                searchButton.setForeground(Color.WHITE);
                searchButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        gbc.gridx = 2;
        gbc.gridy = 0;
        formPanel.add(searchButton, gbc);
        
        // Details panel
        JPanel detailsPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        detailsPanel.setBackground(new Color(240, 240, 245));
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Parking Details"));
        
        detailsPanel.add(new JLabel("Entry Time:"));
        entryTimeLabel = new JLabel("-");
        entryTimeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(entryTimeLabel);
        
        detailsPanel.add(new JLabel("Exit Time:"));
        exitTimeLabel = new JLabel("-");
        exitTimeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(exitTimeLabel);
        
        detailsPanel.add(new JLabel("Duration (hours):"));
        durationLabel = new JLabel("-");
        durationLabel.setFont(new Font("Arial", Font.BOLD, 12));
        detailsPanel.add(durationLabel);
        
        detailsPanel.add(new JLabel("Total Fee:"));
        feeLabel = new JLabel("-");
        feeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        feeLabel.setForeground(new Color(46, 204, 113));
        detailsPanel.add(feeLabel);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        formPanel.add(detailsPanel, gbc);
        
        // Process Exit button
        processExitButton = new JButton("PROCESS EXIT & PAYMENT");
        processExitButton.setFont(new Font("Arial", Font.BOLD, 16));
        processExitButton.setBackground(new Color(46, 204, 113));
        processExitButton.setForeground(Color.WHITE);
        processExitButton.setFocusPainted(false);
        processExitButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        processExitButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                processExitButton.setBackground(Color.WHITE);
                processExitButton.setForeground(new Color(46, 204, 113));
                processExitButton.setBorder(BorderFactory.createLineBorder(new Color(46, 204, 113), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                processExitButton.setBackground(new Color(46, 204, 113));
                processExitButton.setForeground(Color.WHITE);
                processExitButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        processExitButton.setPreferredSize(new Dimension(300, 45));
        processExitButton.setEnabled(false);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(processExitButton, gbc);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Action listeners
        searchButton.addActionListener(e -> searchVehicle());
        processExitButton.addActionListener(e -> processExit());
    }
    
    private void searchVehicle() {
        String vehicleNumber = vehicleNumberField.getText().trim().toUpperCase();
        
        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter vehicle number!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        currentVehicle = parkingService.getVehicleDetails(vehicleNumber);
        
        if (currentVehicle == null) {
            JOptionPane.showMessageDialog(this, 
                "Vehicle not found or already exited!", 
                "Not Found", 
                JOptionPane.WARNING_MESSAGE);
            resetDetails();
            return;
        }
        
        // Display details and calculate fee
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
        LocalDateTime exitTime = LocalDateTime.now();
        
        // Create vehicle object for fee calculation
        Vehicle vehicle;
        switch (currentVehicle.vehicleType) {
            case "Car":
                vehicle = new Car(currentVehicle.vehicleNumber);
                break;
            case "Bike":
                vehicle = new Bike(currentVehicle.vehicleNumber);
                break;
            case "Truck":
                vehicle = new Truck(currentVehicle.vehicleNumber);
                break;
            default:
                vehicle = new Car(currentVehicle.vehicleNumber);
        }
        
        Payment payment = paymentService.calculateFee(vehicle, currentVehicle.entryTime, exitTime);
        
        entryTimeLabel.setText(currentVehicle.entryTime.format(formatter));
        exitTimeLabel.setText(exitTime.format(formatter));
        durationLabel.setText(String.format("%.2f hours", payment.getHours()));
        feeLabel.setText("₹ " + String.format("%.2f", payment.getFee()));
        
        processExitButton.setEnabled(true);
    }
    
    private void processExit() {
        if (currentVehicle == null) {
            return;
        }
        
        // Release slot
        boolean slotReleased = parkingService.releaseSlot(currentVehicle.vehicleNumber);
        
        if (!slotReleased) {
            JOptionPane.showMessageDialog(this, 
                "Failed to release parking slot!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Record payment
        Vehicle vehicle;
        switch (currentVehicle.vehicleType) {
            case "Car":
                vehicle = new Car(currentVehicle.vehicleNumber);
                break;
            case "Bike":
                vehicle = new Bike(currentVehicle.vehicleNumber);
                break;
            case "Truck":
                vehicle = new Truck(currentVehicle.vehicleNumber);
                break;
            default:
                vehicle = new Car(currentVehicle.vehicleNumber);
        }
        
        Payment payment = paymentService.calculateFee(vehicle, currentVehicle.entryTime, LocalDateTime.now());
        paymentService.recordPayment(payment);
        
        JOptionPane.showMessageDialog(this, 
            "Exit processed successfully!\n" +
            "Vehicle: " + currentVehicle.vehicleNumber + "\n" +
            "Total Fee: ₹" + String.format("%.2f", payment.getFee()) + "\n" +
            "Thank you for parking with us!", 
            "Success", 
            JOptionPane.INFORMATION_MESSAGE);
        
        // Refresh dashboard stats immediately
        dashboard.updateDashboardStats();
        
        // Reset form
        resetDetails();
        vehicleNumberField.setText("");
        currentVehicle = null;
    }
    
    private void resetDetails() {
        entryTimeLabel.setText("-");
        exitTimeLabel.setText("-");
        durationLabel.setText("-");
        feeLabel.setText("-");
        processExitButton.setEnabled(false);
    }
}

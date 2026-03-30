package frontend.ui;

import backend.model.*;
import backend.service.ParkingService;
import backend.util.QRCodeGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * VehicleEntryUI - Vehicle entry form with QR code generation
 */
public class VehicleEntryUI extends JFrame {
    private JTextField vehicleNumberField;
    private JComboBox<String> vehicleTypeCombo;
    private JButton submitButton;
    private ParkingService parkingService;
    private Dashboard dashboard;
    
    public VehicleEntryUI(Dashboard dashboard) {
        this.dashboard = dashboard;
        this.parkingService = new ParkingService();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Vehicle Entry");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(52, 152, 219));
        titlePanel.setPreferredSize(new Dimension(500, 60));
        JLabel titleLabel = new JLabel("VEHICLE ENTRY");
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
        gbc.gridwidth = 1;
        formPanel.add(vehicleNumberLabel, gbc);
        
        vehicleNumberField = new JTextField(15);
        vehicleNumberField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(vehicleNumberField, gbc);
        
        // Vehicle Type
        JLabel vehicleTypeLabel = new JLabel("Vehicle Type:");
        vehicleTypeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(vehicleTypeLabel, gbc);
        
        String[] vehicleTypes = {"Car", "Bike", "Truck"};
        vehicleTypeCombo = new JComboBox<>(vehicleTypes);
        vehicleTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        formPanel.add(vehicleTypeCombo, gbc);
        
        // Submit button
        submitButton = new JButton("SUBMIT ENTRY");
        submitButton.setFont(new Font("Arial", Font.BOLD, 18));
        submitButton.setBackground(new Color(46, 204, 113));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4));
        submitButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                submitButton.setBackground(Color.WHITE);
                submitButton.setForeground(new Color(46, 204, 113));
                submitButton.setBorder(BorderFactory.createLineBorder(new Color(46, 204, 113), 5));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                submitButton.setBackground(new Color(46, 204, 113));
                submitButton.setForeground(Color.WHITE);
                submitButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 4));
            }
        });
        submitButton.setPreferredSize(new Dimension(200, 45));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitButton, gbc);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Action listeners
        submitButton.addActionListener(e -> handleVehicleEntry());
    }
    
    private void handleVehicleEntry() {
        String vehicleNumber = vehicleNumberField.getText().trim().toUpperCase();
        String vehicleType = (String) vehicleTypeCombo.getSelectedItem();
        
        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter vehicle number!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Create vehicle object based on type (Polymorphism)
        Vehicle vehicle;
        switch (vehicleType) {
            case "Car":
                vehicle = new Car(vehicleNumber);
                break;
            case "Bike":
                vehicle = new Bike(vehicleNumber);
                break;
            case "Truck":
                vehicle = new Truck(vehicleNumber);
                break;
            default:
                vehicle = new Car(vehicleNumber);
        }
        
        // Get available slot
        ParkingSlot slot = parkingService.getAvailableSlot(vehicleType);
        
        if (slot == null) {
            JOptionPane.showMessageDialog(this, 
                "No " + vehicleType + " slot available!", 
                "Slot Full", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Assign slot
        boolean success = parkingService.assignSlot(vehicle, slot);
        
        if (success) {
            // Generate ticket with QR code
            Ticket ticket = new Ticket(vehicleNumber, slot.getSlotId(), LocalDateTime.now());
            BufferedImage qrCode = QRCodeGenerator.generateQRCode(ticket.getQrCodeData());
            
            // Show ticket
            showTicket(ticket, qrCode, slot);
            
            // Refresh dashboard stats immediately
            dashboard.updateDashboardStats();
            
            // Clear form
            vehicleNumberField.setText("");
            vehicleTypeCombo.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to assign slot!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showTicket(Ticket ticket, BufferedImage qrCode, ParkingSlot slot) {
        JDialog ticketDialog = new JDialog(this, "Parking Ticket", true);
        ticketDialog.setSize(400, 500);
        ticketDialog.setLocationRelativeTo(this);
        
        JPanel ticketPanel = new JPanel();
        ticketPanel.setLayout(new BoxLayout(ticketPanel, BoxLayout.Y_AXIS));
        ticketPanel.setBackground(Color.WHITE);
        ticketPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("PARKING TICKET");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        ticketPanel.add(titleLabel);
        
        ticketPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
        
        String[] details = {
            "Vehicle Number: " + ticket.getVehicleNumber(),
            "Slot Number: " + slot.getSlotId(),
            "Section: " + slot.getSection(),
            "Floor: " + slot.getFloor(),
            "Entry Time: " + ticket.getEntryTime().format(formatter)
        };
        
        for (String detail : details) {
            JLabel label = new JLabel(detail);
            label.setFont(new Font("Arial", Font.PLAIN, 14));
            label.setAlignmentX(Component.CENTER_ALIGNMENT);
            ticketPanel.add(label);
            ticketPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        ticketPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        if (qrCode != null) {
            JLabel qrLabel = new JLabel(new ImageIcon(qrCode));
            qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            ticketPanel.add(qrLabel);
        }
        
        ticketPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JButton okButton = new JButton("OK");
        okButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        okButton.addActionListener(e -> ticketDialog.dispose());
        ticketPanel.add(okButton);
        
        ticketDialog.add(new JScrollPane(ticketPanel));
        ticketDialog.setVisible(true);
    }
}

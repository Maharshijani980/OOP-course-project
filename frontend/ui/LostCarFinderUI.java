package frontend.ui;

import backend.service.ParkingService;

import javax.swing.*;
import java.awt.*;

/**
 * LostCarFinderUI - Help users locate their parked vehicles
 */
public class LostCarFinderUI extends JFrame {
    private JTextField vehicleNumberField;
    private JButton searchButton;
    private JLabel slotLabel;
    private JLabel sectionLabel;
    private JLabel floorLabel;
    private JLabel entryTimeLabel;
    private JPanel mapPanel;
    private ParkingService parkingService;
    
    public LostCarFinderUI() {
        this.parkingService = new ParkingService();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Lost Car Finder");
        setSize(650, 550);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(241, 196, 15));
        titlePanel.setPreferredSize(new Dimension(650, 60));
        JLabel titleLabel = new JLabel("🔍 LOST CAR FINDER");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        searchPanel.setBackground(Color.WHITE);
        
        JLabel promptLabel = new JLabel("Enter Vehicle Number:");
        promptLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        searchPanel.add(promptLabel);
        
        vehicleNumberField = new JTextField(15);
        vehicleNumberField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchPanel.add(vehicleNumberField);
        
        searchButton = new JButton("🔍 Find My Car");
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));
        searchButton.setBackground(new Color(46, 204, 113));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);
        searchButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        searchButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                searchButton.setBackground(Color.WHITE);
                searchButton.setForeground(new Color(46, 204, 113));
                searchButton.setBorder(BorderFactory.createLineBorder(new Color(46, 204, 113), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                searchButton.setBackground(new Color(46, 204, 113));
                searchButton.setForeground(Color.WHITE);
                searchButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        searchPanel.add(searchButton);
        
        // Details panel
        JPanel detailsPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(241, 196, 15), 2),
            "Vehicle Location Details",
            0,
            0,
            new Font("Arial", Font.BOLD, 16)));
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
            detailsPanel.getBorder(),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)));
        
        JLabel slotTitleLabel = new JLabel("Parking Slot:");
        slotTitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsPanel.add(slotTitleLabel);
        slotLabel = new JLabel("-");
        slotLabel.setFont(new Font("Arial", Font.BOLD, 20));
        slotLabel.setForeground(new Color(46, 204, 113));
        detailsPanel.add(slotLabel);
        
        JLabel sectionTitleLabel = new JLabel("Section:");
        sectionTitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsPanel.add(sectionTitleLabel);
        sectionLabel = new JLabel("-");
        sectionLabel.setFont(new Font("Arial", Font.BOLD, 20));
        sectionLabel.setForeground(new Color(52, 152, 219));
        detailsPanel.add(sectionLabel);
        
        JLabel floorTitleLabel = new JLabel("Floor:");
        floorTitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsPanel.add(floorTitleLabel);
        floorLabel = new JLabel("-");
        floorLabel.setFont(new Font("Arial", Font.BOLD, 20));
        floorLabel.setForeground(new Color(155, 89, 182));
        detailsPanel.add(floorLabel);
        
        JLabel entryTitleLabel = new JLabel("Parked Since:");
        entryTitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsPanel.add(entryTitleLabel);
        entryTimeLabel = new JLabel("-");
        entryTimeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        detailsPanel.add(entryTimeLabel);
        
        // Map panel (simple visual representation)
        mapPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawParkingMap(g);
            }
        };
        mapPanel.setBackground(Color.WHITE);
        mapPanel.setPreferredSize(new Dimension(600, 200));
        mapPanel.setBorder(BorderFactory.createTitledBorder("Parking Map"));
        
        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(240, 240, 245));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(detailsPanel, BorderLayout.CENTER);
        centerPanel.add(mapPanel, BorderLayout.SOUTH);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Action listeners
        searchButton.addActionListener(e -> searchVehicle());
        vehicleNumberField.addActionListener(e -> searchVehicle());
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
        
        ParkingService.VehicleDetails details = parkingService.getVehicleDetails(vehicleNumber);
        
        if (details == null) {
            JOptionPane.showMessageDialog(this, 
                "Vehicle not found!\nThe vehicle may have already exited or was never parked.", 
                "Not Found", 
                JOptionPane.WARNING_MESSAGE);
            resetDetails();
            return;
        }
        
        // Display vehicle location
        slotLabel.setText("Slot #" + details.slotId);
        sectionLabel.setText("Section " + details.section);
        floorLabel.setText("Floor " + details.floor);
        entryTimeLabel.setText(details.entryTime.toString());
        
        // Repaint map to highlight the slot
        mapPanel.repaint();
        
        JOptionPane.showMessageDialog(this, 
            "Vehicle Found!\n\n" +
            "Your vehicle is parked at:\n" +
            "Slot: " + details.slotId + "\n" +
            "Section: " + details.section + "\n" +
            "Floor: " + details.floor, 
            "Vehicle Located", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void resetDetails() {
        slotLabel.setText("-");
        sectionLabel.setText("-");
        floorLabel.setText("-");
        entryTimeLabel.setText("-");
        mapPanel.repaint();
    }
    
    private void drawParkingMap(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = mapPanel.getWidth();
        int height = mapPanel.getHeight();
        
        // Draw simple parking layout
        g2d.setColor(new Color(200, 200, 200));
        g2d.fillRect(50, 50, width - 100, height - 100);
        
        // Draw sections
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        
        // Section A
        g2d.drawRect(60, 60, 150, 60);
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("SECTION A", 100, 95);
        
        // Section B
        g2d.setColor(Color.WHITE);
        g2d.drawRect(220, 60, 150, 60);
        g2d.setColor(Color.BLACK);
        g2d.drawString("SECTION B", 260, 95);
        
        // Section C
        g2d.setColor(Color.WHITE);
        g2d.drawRect(380, 60, 150, 60);
        g2d.setColor(Color.BLACK);
        g2d.drawString("SECTION C", 420, 95);
        
        // Entrance arrow
        g2d.setColor(new Color(46, 204, 113));
        g2d.fillPolygon(
            new int[]{width/2 - 20, width/2 + 20, width/2},
            new int[]{height - 30, height - 30, height - 10},
            3
        );
        g2d.drawString("ENTRANCE", width/2 - 35, height - 35);
    }
}

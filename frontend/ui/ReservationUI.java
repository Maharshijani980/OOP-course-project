package frontend.ui;

import backend.model.Reservation;
import backend.service.ReservationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ReservationUI - Manage parking slot reservations
 */
public class ReservationUI extends JFrame {
    private JTextField vehicleNumberField;
    private JComboBox<String> vehicleTypeCombo;
    private JComboBox<String> dateCombo;
    private JComboBox<String> hourCombo;
    private JComboBox<String> minuteCombo;
    private JButton reserveButton;
    private JButton cancelButton;
    private JButton refreshButton;
    private JTable reservationsTable;
    private DefaultTableModel tableModel;
    private ReservationService reservationService;
    private Dashboard dashboard;
    
    public ReservationUI(Dashboard dashboard) {
        this.dashboard = dashboard;
        this.reservationService = new ReservationService();
        initComponents();
        loadReservations();
    }
    
    private void initComponents() {
        setTitle("Parking Reservations");
        setSize(750, 600);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(155, 89, 182));
        titlePanel.setPreferredSize(new Dimension(750, 60));
        JLabel titleLabel = new JLabel("PARKING RESERVATIONS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("New Reservation"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Row 1: Vehicle details
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row1.setBackground(Color.WHITE);
        row1.add(new JLabel("Vehicle Number:"));
        vehicleNumberField = new JTextField(12);
        vehicleNumberField.setFont(new Font("Arial", Font.PLAIN, 14));
        row1.add(vehicleNumberField);
        
        row1.add(new JLabel("Vehicle Type:"));
        String[] vehicleTypes = {"Car", "Bike", "Truck"};
        vehicleTypeCombo = new JComboBox<>(vehicleTypes);
        vehicleTypeCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        row1.add(vehicleTypeCombo);
        formPanel.add(row1);
        
        // Row 2: Date selection
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row2.setBackground(Color.WHITE);
        row2.add(new JLabel("📅 Reservation Date:"));
        
        String[] dates = new String[7];
        java.time.LocalDate today = java.time.LocalDate.now();
        for (int i = 0; i < 7; i++) {
            java.time.LocalDate date = today.plusDays(i);
            dates[i] = date.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy (EEE)"));
        }
        dateCombo = new JComboBox<>(dates);
        dateCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        dateCombo.setPreferredSize(new Dimension(200, 25));
        row2.add(dateCombo);
        formPanel.add(row2);
        
        // Row 3: Time selection
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row3.setBackground(Color.WHITE);
        row3.add(new JLabel("🕐 Time Slot:"));
        
        String[] hours = new String[24];
        for (int i = 0; i < 24; i++) {
            hours[i] = String.format("%02d", i);
        }
        hourCombo = new JComboBox<>(hours);
        hourCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        hourCombo.setPreferredSize(new Dimension(60, 25));
        row3.add(hourCombo);
        
        row3.add(new JLabel(":"));
        
        String[] minutes = {"00", "15", "30", "45"};
        minuteCombo = new JComboBox<>(minutes);
        minuteCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        minuteCombo.setPreferredSize(new Dimension(60, 25));
        row3.add(minuteCombo);
        
        row3.add(new JLabel("  (24-hour format)"));
        formPanel.add(row3);
        
        // Row 4: Reserve button
        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        row4.setBackground(Color.WHITE);
        
        reserveButton = new JButton("📅 Reserve Slot");
        reserveButton.setBackground(new Color(46, 204, 113));
        reserveButton.setForeground(Color.WHITE);
        reserveButton.setFocusPainted(false);
        reserveButton.setFont(new Font("Arial", Font.BOLD, 16));
        reserveButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        reserveButton.setPreferredSize(new Dimension(200, 40));
        reserveButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                reserveButton.setBackground(Color.WHITE);
                reserveButton.setForeground(new Color(46, 204, 113));
                reserveButton.setBorder(BorderFactory.createLineBorder(new Color(46, 204, 113), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                reserveButton.setBackground(new Color(46, 204, 113));
                reserveButton.setForeground(Color.WHITE);
                reserveButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        row4.add(reserveButton);
        formPanel.add(row4);
        
        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] columns = {"ID", "Vehicle Number", "Type", "Slot ID", "Reserved For", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        reservationsTable = new JTable(tableModel);
        reservationsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        reservationsTable.setRowHeight(25);
        reservationsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        reservationsTable.getTableHeader().setBackground(new Color(155, 89, 182));
        reservationsTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(reservationsTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonsPanel.setBackground(Color.WHITE);
        
        cancelButton = new JButton("Cancel Selected");
        cancelButton.setBackground(new Color(231, 76, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 16));
        cancelButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        cancelButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(Color.WHITE);
                cancelButton.setForeground(new Color(231, 76, 60));
                cancelButton.setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancelButton.setBackground(new Color(231, 76, 60));
                cancelButton.setForeground(Color.WHITE);
                cancelButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        buttonsPanel.add(cancelButton);
        
        refreshButton = new JButton("🔄 Refresh");
        refreshButton.setBackground(new Color(52, 73, 94));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setFont(new Font("Arial", Font.BOLD, 16));
        refreshButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        refreshButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(Color.WHITE);
                refreshButton.setForeground(new Color(52, 73, 94));
                refreshButton.setBorder(BorderFactory.createLineBorder(new Color(52, 73, 94), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(new Color(52, 73, 94));
                refreshButton.setForeground(Color.WHITE);
                refreshButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        buttonsPanel.add(refreshButton);
        
        tablePanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Action listeners
        reserveButton.addActionListener(e -> reserveSlot());
        cancelButton.addActionListener(e -> cancelReservation());
        refreshButton.addActionListener(e -> loadReservations());
    }
    
    private void reserveSlot() {
        String vehicleNumber = vehicleNumberField.getText().trim().toUpperCase();
        String vehicleType = (String) vehicleTypeCombo.getSelectedItem();
        
        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter vehicle number!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Parse selected date and time
        int selectedDay = dateCombo.getSelectedIndex();
        int hour = Integer.parseInt((String) hourCombo.getSelectedItem());
        int minute = Integer.parseInt((String) minuteCombo.getSelectedItem());
        
        LocalDateTime reservationTime = LocalDateTime.now()
            .plusDays(selectedDay)
            .withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0);
        
        // Validate reservation time is in future
        if (reservationTime.isBefore(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(this, 
                "Cannot reserve slot for past time!\nPlease select a future time.", 
                "Invalid Time", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Reservation reservation = new Reservation(
            vehicleNumber, 
            vehicleType, 
            0, // Slot will be assigned by service
            reservationTime
        );
        
        boolean success = reservationService.reserveSlot(reservation);
        
        if (success) {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
            JOptionPane.showMessageDialog(this, 
                "✅ Slot reserved successfully!\n\n" +
                "Vehicle: " + vehicleNumber + "\n" +
                "Type: " + vehicleType + "\n" +
                "Slot: " + reservation.getSlotId() + "\n" +
                "Time: " + reservationTime.format(formatter), 
                "Reservation Confirmed", 
                JOptionPane.INFORMATION_MESSAGE);
            
            vehicleNumberField.setText("");
            vehicleTypeCombo.setSelectedIndex(0);
            dateCombo.setSelectedIndex(0);
            hourCombo.setSelectedIndex(0);
            minuteCombo.setSelectedIndex(0);
            loadReservations();
            
            // Refresh dashboard stats immediately
            if (dashboard != null) {
                dashboard.updateDashboardStats();
            }
        } else {
            JOptionPane.showMessageDialog(this, 
                "No " + vehicleType + " slot available for reservation!", 
                "Reservation Failed", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void cancelReservation() {
        int selectedRow = reservationsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a reservation to cancel!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int reservationId = (int) tableModel.getValueAt(selectedRow, 0);
        String vehicleNumber = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Cancel reservation for " + vehicleNumber + "?", 
            "Confirm Cancellation", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = reservationService.cancelReservation(reservationId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Reservation cancelled successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadReservations();
                
                // Refresh dashboard stats immediately
                if (dashboard != null) {
                    dashboard.updateDashboardStats();
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to cancel reservation!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadReservations() {
        tableModel.setRowCount(0);
        List<Reservation> reservations = reservationService.getActiveReservations();
        
        for (Reservation reservation : reservations) {
            Object[] row = {
                reservation.getReservationId(),
                reservation.getVehicleNumber(),
                reservation.getVehicleType(),
                reservation.getSlotId(),
                reservation.getReservationTime().toString(),
                reservation.getStatus()
            };
            tableModel.addRow(row);
        }
    }
}

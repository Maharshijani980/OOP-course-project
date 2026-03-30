package frontend.ui;

import backend.service.ParkingService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * SlotsViewUI - Display all parking slots with their status and vehicle numbers
 */
public class SlotsViewUI extends JFrame {
    private ParkingService parkingService;
    private JTable slotsTable;
    private DefaultTableModel tableModel;
    
    public SlotsViewUI() {
        this.parkingService = new ParkingService();
        initComponents();
        loadSlotsData();
    }
    
    private void initComponents() {
        setTitle("All Parking Slots Status");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(22, 160, 133));
        titlePanel.setPreferredSize(new Dimension(900, 60));
        JLabel titleLabel = new JLabel("ALL PARKING SLOTS STATUS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Table panel
        String[] columnNames = {"Slot ID", "Slot Type", "Status", "Vehicle Number", "Entry Time"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        slotsTable = new JTable(tableModel);
        slotsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        slotsTable.setRowHeight(30);
        slotsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        slotsTable.getTableHeader().setBackground(new Color(52, 152, 219));
        slotsTable.getTableHeader().setForeground(Color.WHITE);
        
        // Custom cell renderer for status column
        slotsTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (value != null) {
                    String status = value.toString();
                    if (status.equals("OCCUPIED")) {
                        c.setBackground(new Color(255, 200, 200));
                        c.setForeground(new Color(200, 0, 0));
                    } else if (status.equals("AVAILABLE")) {
                        c.setBackground(new Color(200, 255, 200));
                        c.setForeground(new Color(0, 150, 0));
                    } else if (status.equals("RESERVED")) {
                        c.setBackground(new Color(255, 255, 200));
                        c.setForeground(new Color(200, 150, 0));
                    }
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(new Font("Arial", Font.BOLD, 12));
                }
                
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(slotsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Bottom panel with buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(240, 240, 245));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 16));
        refreshBtn.setBackground(new Color(52, 152, 219));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        refreshBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refreshBtn.setBackground(Color.WHITE);
                refreshBtn.setForeground(new Color(52, 152, 219));
                refreshBtn.setBorder(BorderFactory.createLineBorder(new Color(52, 152, 219), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refreshBtn.setBackground(new Color(52, 152, 219));
                refreshBtn.setForeground(Color.WHITE);
                refreshBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.addActionListener(e -> loadSlotsData());
        
        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.setBackground(new Color(231, 76, 60));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        closeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                closeBtn.setBackground(Color.WHITE);
                closeBtn.setForeground(new Color(231, 76, 60));
                closeBtn.setBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 4));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                closeBtn.setBackground(new Color(231, 76, 60));
                closeBtn.setForeground(Color.WHITE);
                closeBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });
        closeBtn.setPreferredSize(new Dimension(150, 40));
        closeBtn.addActionListener(e -> dispose());
        
        bottomPanel.add(refreshBtn);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(closeBtn);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadSlotsData() {
        // Clear existing rows
        tableModel.setRowCount(0);
        
        // Get all slots with vehicle details
        List<ParkingService.VehicleDetails> allSlots = parkingService.getAllSlotsWithVehicles();
        
        for (ParkingService.VehicleDetails details : allSlots) {
            Object[] row = new Object[5];
            row[0] = details.slotId;
            row[1] = details.slotType;
            row[2] = details.status;
            row[3] = details.vehicleNumber != null ? details.vehicleNumber : "-";
            row[4] = details.entryTime != null ? details.entryTime : "-";
            
            tableModel.addRow(row);
        }
        
        // Update title with counts
        int total = allSlots.size();
        int occupied = (int) allSlots.stream().filter(d -> "OCCUPIED".equals(d.status)).count();
        int available = (int) allSlots.stream().filter(d -> "AVAILABLE".equals(d.status)).count();
        int reserved = (int) allSlots.stream().filter(d -> "RESERVED".equals(d.status)).count();
        
        setTitle(String.format("All Parking Slots Status - Total: %d | Available: %d | Occupied: %d | Reserved: %d", 
                               total, available, occupied, reserved));
    }
}

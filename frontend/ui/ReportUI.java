package frontend.ui;

import backend.service.ReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * ReportUI - Daily revenue and parking reports
 */
public class ReportUI extends JFrame {
    private JTable paymentsTable;
    private DefaultTableModel tableModel;
    private JLabel totalVehiclesLabel;
    private ReportService reportService;
    
    public ReportUI() {
        this.reportService = new ReportService();
        initComponents();
        loadReport();
    }
    
    private void initComponents() {
        setTitle("Daily Reports");
        setSize(900, 700);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(46, 204, 113));
        titlePanel.setPreferredSize(new Dimension(900, 60));
        JLabel titleLabel = new JLabel("📊 PARKING REVENUE REPORT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        statsPanel.setBackground(new Color(240, 240, 245));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top stats
        JPanel topStatsPanel = new JPanel(new GridLayout(1, 1, 15, 0));
        topStatsPanel.setBackground(new Color(240, 240, 245));
        
        // Total vehicles card
        JPanel vehiclesCard = new JPanel(new BorderLayout());
        vehiclesCard.setBackground(new Color(52, 152, 219));
        vehiclesCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel vehiclesTitleLabel = new JLabel("Total Vehicles");
        vehiclesTitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        vehiclesTitleLabel.setForeground(Color.WHITE);
        vehiclesTitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        totalVehiclesLabel = new JLabel("0");
        totalVehiclesLabel.setFont(new Font("Arial", Font.BOLD, 36));
        totalVehiclesLabel.setForeground(Color.WHITE);
        totalVehiclesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        vehiclesCard.add(vehiclesTitleLabel, BorderLayout.NORTH);
        vehiclesCard.add(totalVehiclesLabel, BorderLayout.CENTER);
        topStatsPanel.add(vehiclesCard);
        
        statsPanel.add(topStatsPanel);
        
        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Today's Payments"));
        
        String[] columns = {"ID", "Vehicle Number", "Entry Time", "Exit Time", "Hours", "Fee (₹)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        paymentsTable = new JTable(tableModel);
        paymentsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        paymentsTable.setRowHeight(25);
        paymentsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        paymentsTable.getTableHeader().setBackground(new Color(46, 204, 113));
        paymentsTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(paymentsTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // Refresh button
        JButton refreshButton = new JButton("🔄 Refresh Report");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 16));
        refreshButton.setBackground(new Color(52, 73, 94));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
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
        refreshButton.addActionListener(e -> loadReport());
        tablePanel.add(refreshButton, BorderLayout.SOUTH);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadReport() {
        // Load daily report data
        Map<String, Object> report = reportService.getDailyReport();
        
        // Update statistics
        totalVehiclesLabel.setText(report.get("totalVehicles").toString());
        
        // Load payments table
        tableModel.setRowCount(0);
        List<Map<String, Object>> payments = reportService.getTodayPayments();
        
        for (Map<String, Object> payment : payments) {
            Object[] row = {
                payment.get("paymentId"),
                payment.get("vehicleNumber"),
                payment.get("entryTime"),
                payment.get("exitTime"),
                String.format("%.2f", payment.get("hours")),
                String.format("%.2f", payment.get("fee"))
            };
            tableModel.addRow(row);
        }
    }
}

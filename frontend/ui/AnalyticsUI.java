package frontend.ui;

import backend.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * AnalyticsUI - Graphical analytics with charts for peak hours and revenue
 */
public class AnalyticsUI extends JFrame {
    private ReportService reportService;
    private ChartPanel peakHoursChart;
    private ChartPanel revenueChart;
    private Timer refreshTimer;
    
    public AnalyticsUI() {
        this.reportService = new ReportService();
        initComponents();
        loadChartData();
        startAutoRefresh();
    }
    
    private void initComponents() {
        setTitle("Parking Analytics - Live Charts");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 245));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(142, 68, 173));
        titlePanel.setPreferredSize(new Dimension(1000, 60));
        JLabel titleLabel = new JLabel("📈 LIVE ANALYTICS - AUTO REFRESH EVERY 5 SECONDS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Charts panel
        JPanel chartsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        chartsPanel.setBackground(new Color(240, 240, 245));
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Peak Hours Chart
        peakHoursChart = new ChartPanel("Peak Parking Hours", new Color(52, 152, 219));
        chartsPanel.add(peakHoursChart);
        
        // Revenue Chart
        revenueChart = new ChartPanel("Revenue by Vehicle Type", new Color(46, 204, 113));
        chartsPanel.add(revenueChart);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(240, 240, 245));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton refreshBtn = new JButton("🔄 Refresh Now");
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
        refreshBtn.addActionListener(e -> loadChartData());
        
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
        closeBtn.addActionListener(e -> {
            stopAutoRefresh();
            dispose();
        });
        
        bottomPanel.add(refreshBtn);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(closeBtn);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(chartsPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadChartData() {
        Map<String, Object> report = reportService.getDailyReport();
        
        // Load peak hours data
        @SuppressWarnings("unchecked")
        List<String> peakHours = (List<String>) report.get("peakHours");
        
        String[] labels = new String[peakHours.size()];
        double[] values = new double[peakHours.size()];
        
        for (int i = 0; i < peakHours.size(); i++) {
            String hour = peakHours.get(i);
            // Parse "HH:00 (X vehicles)" format
            String[] parts = hour.split(" ");
            labels[i] = parts[0];
            String countStr = parts[1].replace("(", "").replace(")", "");
            values[i] = Double.parseDouble(countStr);
        }
        
        peakHoursChart.setData(labels, values);
        
        // Load revenue by vehicle type
        @SuppressWarnings("unchecked")
        Map<String, Integer> vehicleTypes = (Map<String, Integer>) report.get("vehicleTypes");
        
        int bikeCount = vehicleTypes.getOrDefault("Bike", 0);
        int carCount = vehicleTypes.getOrDefault("Car", 0);
        int truckCount = vehicleTypes.getOrDefault("Truck", 0);
        
        // Calculate revenue (assuming standard rates)
        double bikeRevenue = bikeCount * 10.0;
        double carRevenue = carCount * 20.0;
        double truckRevenue = truckCount * 30.0;
        
        String[] revenueLabels = {"Bike", "Car", "Truck"};
        double[] revenueValues = {bikeRevenue, carRevenue, truckRevenue};
        
        revenueChart.setData(revenueLabels, revenueValues);
    }
    
    private void startAutoRefresh() {
        // Auto refresh every 5 seconds
        refreshTimer = new Timer(5000, e -> loadChartData());
        refreshTimer.start();
    }
    
    private void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
    
    /**
     * Custom panel to draw bar charts
     */
    private class ChartPanel extends JPanel {
        private String title;
        private Color barColor;
        private String[] labels;
        private double[] values;
        private double maxValue;
        
        public ChartPanel(String title, Color barColor) {
            this.title = title;
            this.barColor = barColor;
            this.labels = new String[0];
            this.values = new double[0];
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(barColor, 2), 
                title,
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16),
                barColor
            ));
        }
        
        public void setData(String[] labels, double[] values) {
            this.labels = labels;
            this.values = values;
            this.maxValue = 0;
            for (double v : values) {
                if (v > maxValue) maxValue = v;
            }
            if (maxValue == 0) maxValue = 1; // Avoid division by zero
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (labels.length == 0) {
                g.setFont(new Font("Arial", Font.PLAIN, 16));
                g.setColor(Color.GRAY);
                g.drawString("No data available", getWidth() / 2 - 60, getHeight() / 2);
                return;
            }
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int padding = 50;
            int chartWidth = getWidth() - 2 * padding;
            int chartHeight = getHeight() - 2 * padding - 40;
            
            int barWidth = chartWidth / (labels.length * 2);
            int spacing = barWidth / 2;
            
            // Draw bars
            for (int i = 0; i < labels.length; i++) {
                int barHeight = (int) ((values[i] / maxValue) * chartHeight);
                int x = padding + i * (barWidth + spacing);
                int y = padding + chartHeight - barHeight + 20;
                
                // Draw bar with gradient
                GradientPaint gradient = new GradientPaint(
                    x, y, barColor,
                    x, y + barHeight, barColor.darker()
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
                
                // Draw bar border
                g2d.setColor(barColor.darker());
                g2d.drawRoundRect(x, y, barWidth, barHeight, 10, 10);
                
                // Draw value on top of bar
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                String valueStr = String.format("%.0f", values[i]);
                int valueWidth = g2d.getFontMetrics().stringWidth(valueStr);
                g2d.drawString(valueStr, x + (barWidth - valueWidth) / 2, y - 5);
                
                // Draw label below bar
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                int labelWidth = g2d.getFontMetrics().stringWidth(labels[i]);
                g2d.drawString(labels[i], x + (barWidth - labelWidth) / 2, padding + chartHeight + 35);
            }
            
            // Draw baseline
            g2d.setColor(Color.GRAY);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(padding, padding + chartHeight + 20, 
                        padding + chartWidth, padding + chartHeight + 20);
        }
    }
}

package frontend.ui;

import backend.service.ParkingService;
import backend.service.PaymentService;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard - Main control panel
 */
public class Dashboard extends JFrame {
    private ParkingService parkingService;
    private PaymentService paymentService;
    private boolean darkMode = false;
    
    private JLabel totalSlotsLabel;
    private JLabel availableSlotsLabel;
    private JLabel occupiedSlotsLabel;
    private JLabel todayVehiclesLabel;
    private JLabel todayRevenueLabel;
    private final List<JButton> dashboardButtons = new ArrayList<>();
    
    private JPanel mainPanel;
    private Color lightBg = new Color(236, 242, 255);
    private Color darkBg = new Color(23, 28, 36);
    private Color lightCard = Color.WHITE;
    private Color darkCard = new Color(39, 46, 58);
    
    public Dashboard() {
        parkingService = new ParkingService();
        paymentService = new PaymentService();
        initComponents();
        updateDashboardStats();
    }
    
    private void initComponents() {
        setTitle("Parking Lot Management - Dashboard");
        setSize(1120, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color start = darkMode ? new Color(21, 26, 35) : new Color(233, 241, 255);
                Color end = darkMode ? new Color(31, 38, 50) : new Color(247, 250, 255);
                g2.setPaint(new GradientPaint(0, 0, start, 0, getHeight(), end));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));
        
        // Top panel with title and dark mode toggle
        JPanel topPanel = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color start = darkMode ? new Color(45, 104, 168) : new Color(70, 147, 233);
                Color end = darkMode ? new Color(30, 78, 132) : new Color(50, 116, 191);
                g2.setPaint(new GradientPaint(0, 0, start, getWidth(), 0, end));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
        };
        topPanel.setOpaque(false);
        topPanel.setPreferredSize(new Dimension(1120, 102));
        topPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 16));
        
        JPanel titleWrap = new JPanel(new GridLayout(2, 1));
        titleWrap.setOpaque(false);
        JLabel titleLabel = new JLabel("PARKING LOT DASHBOARD");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titleLabel.setForeground(Color.WHITE);
        JLabel subtitleLabel = new JLabel("Real-time operations, analytics, and reservations");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(226, 239, 255));
        titleWrap.add(titleLabel);
        titleWrap.add(subtitleLabel);
        topPanel.add(titleWrap, BorderLayout.WEST);
        
        JButton darkModeBtn = new JButton("🌙 Dark Mode");
        darkModeBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        darkModeBtn.setBackground(new Color(255, 255, 255, 35));
        darkModeBtn.setForeground(Color.WHITE);
        darkModeBtn.setFocusPainted(false);
        darkModeBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 2, true),
            BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));
        darkModeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        darkModeBtn.addActionListener(e -> toggleDarkMode());
        topPanel.add(darkModeBtn, BorderLayout.EAST);
        
        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 14, 14));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(18, 4, 18, 4));
        
        totalSlotsLabel = createStatCard("Total Slots", "0", new Color(52, 152, 219));
        availableSlotsLabel = createStatCard("Available", "0", new Color(46, 204, 113));
        occupiedSlotsLabel = createStatCard("Occupied", "0", new Color(231, 76, 60));
        todayVehiclesLabel = createStatCard("Today's Vehicles", "0", new Color(155, 89, 182));
        todayRevenueLabel = createStatCard("Today's Revenue", "₹0", new Color(241, 196, 15));
        
        statsPanel.add(totalSlotsLabel);
        statsPanel.add(availableSlotsLabel);
        statsPanel.add(occupiedSlotsLabel);
        statsPanel.add(todayVehiclesLabel);
        statsPanel.add(todayRevenueLabel);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 4, 16, 16));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(8, 24, 14, 24));
        
        JButton vehicleEntryBtn = createMenuButton("🚗 Vehicle Entry", new Color(52, 152, 219));
        JButton vehicleExitBtn = createMenuButton("🚪 Vehicle Exit", new Color(231, 76, 60));
        JButton reservationBtn = createMenuButton("📅 Reservation", new Color(155, 89, 182));
        JButton slotsViewBtn = createMenuButton("🅿️ View All Slots", new Color(22, 160, 133));
        JButton analyticsBtn = createMenuButton("📈 Live Analytics", new Color(142, 68, 173));
        JButton lostCarBtn = createMenuButton("🔍 Lost Car Finder", new Color(241, 196, 15));
        JButton reportBtn = createMenuButton("📊 Reports", new Color(46, 204, 113));
        JButton refreshBtn = createMenuButton("🔄 Refresh", new Color(52, 73, 94));
        
        vehicleEntryBtn.addActionListener(e -> openVehicleEntry());
        vehicleExitBtn.addActionListener(e -> openVehicleExit());
        reservationBtn.addActionListener(e -> openReservation());
        slotsViewBtn.addActionListener(e -> openSlotsView());
        analyticsBtn.addActionListener(e -> openAnalytics());
        lostCarBtn.addActionListener(e -> openLostCarFinder());
        reportBtn.addActionListener(e -> openReports());
        refreshBtn.addActionListener(e -> updateDashboardStats());
        
        buttonsPanel.add(vehicleEntryBtn);
        buttonsPanel.add(vehicleExitBtn);
        buttonsPanel.add(reservationBtn);
        buttonsPanel.add(slotsViewBtn);
        buttonsPanel.add(analyticsBtn);
        buttonsPanel.add(lostCarBtn);
        buttonsPanel.add(reportBtn);
        buttonsPanel.add(refreshBtn);
        
        dashboardButtons.add(vehicleEntryBtn);
        dashboardButtons.add(vehicleExitBtn);
        dashboardButtons.add(reservationBtn);
        dashboardButtons.add(slotsViewBtn);
        dashboardButtons.add(analyticsBtn);
        dashboardButtons.add(lostCarBtn);
        dashboardButtons.add(reportBtn);
        dashboardButtons.add(refreshBtn);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        applyTheme();
    }
    
    private JLabel createStatCard(String title, String value, Color color) {
        JLabel card = new JLabel("<html><div style='text-align: center; padding: 5px;'>" +
                                "<div style='font-size: 13px; color: #6E7784; margin-bottom: 5px;'>" + title + "</div>" +
                                "<div style='font-size: 26px; font-weight: bold; color: " + toHex(color) + "; word-wrap: break-word;'>" + value + "</div>" +
                                "</div></html>");
        card.setHorizontalAlignment(SwingConstants.CENTER);
        card.setOpaque(true);
        card.setBackground(lightCard);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 3, 1, new Color(200, 210, 225)),
                BorderFactory.createLineBorder(color, 2, true)
            ),
            BorderFactory.createEmptyBorder(12, 8, 12, 8)
        ));
        card.setPreferredSize(new Dimension(198, 150));
        return card;
    }
    
    private JButton createMenuButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 160), 2, true),
            BorderFactory.createEmptyBorder(16, 12, 16, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.putClientProperty("baseColor", color);
        
        // Smooth hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.brighter());
                btn.setForeground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.WHITE, 3, true),
                    BorderFactory.createEmptyBorder(16, 12, 16, 12)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
                btn.setForeground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 255, 255, 160), 2, true),
                    BorderFactory.createEmptyBorder(16, 12, 16, 12)
                ));
            }
        });
        
        return btn;
    }
    
    public void updateDashboardStats() {
        int total = parkingService.getTotalSlots();
        int available = parkingService.getAvailableSlots();
        int occupied = parkingService.getOccupiedSlots();
        int todayVehicles = parkingService.getTodayVehicles();
        double todayRevenue = paymentService.getTodayRevenue();
        
        updateStatCard(totalSlotsLabel, "Total Slots", String.valueOf(total), new Color(52, 152, 219));
        updateStatCard(availableSlotsLabel, "Available", String.valueOf(available), new Color(46, 204, 113));
        updateStatCard(occupiedSlotsLabel, "Occupied", String.valueOf(occupied), new Color(231, 76, 60));
        updateStatCard(todayVehiclesLabel, "Total Vehicles", String.valueOf(todayVehicles), new Color(155, 89, 182));
        updateStatCard(todayRevenueLabel, "Total Revenue", "₹" + String.format("%.2f", todayRevenue), new Color(241, 196, 15));
    }
    
    private void updateStatCard(JLabel card, String title, String value, Color color) {
        String titleColor = darkMode ? "#CBD5E1" : "#6E7784";
        card.setText("<html><div style='text-align: center; padding: 5px;'>" +
                    "<div style='font-size: 13px; color: " + titleColor + "; margin-bottom: 5px;'>" + title + "</div>" +
                    "<div style='font-size: 26px; font-weight: bold; color: " + toHex(color) + "; word-wrap: break-word;'>" + value + "</div>" +
                    "</div></html>");
    }
    
    private void toggleDarkMode() {
        darkMode = !darkMode;
        applyTheme();
        updateDashboardStats();
        repaint();
    }
    
    private void applyTheme() {
        Color cardColor = darkMode ? darkCard : lightCard;
        Color borderColor = darkMode ? new Color(56, 67, 82) : new Color(200, 210, 225);
        
        for (JLabel statCard : new JLabel[]{totalSlotsLabel, availableSlotsLabel, occupiedSlotsLabel, todayVehiclesLabel, todayRevenueLabel}) {
            statCard.setBackground(cardColor);
            Border oldBorder = statCard.getBorder();
            if (oldBorder instanceof CompoundBorder) {
                statCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 1, 3, 1, borderColor),
                    ((CompoundBorder) oldBorder).getInsideBorder()
                ));
            }
        }
        
        for (JButton btn : dashboardButtons) {
            Color baseColor = (Color) btn.getClientProperty("baseColor");
            if (baseColor != null) {
                btn.setBackground(baseColor);
            }
            btn.setForeground(Color.WHITE);
        }
    }
    
    private String toHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }
    
    private void openVehicleEntry() {
        new VehicleEntryUI(this).setVisible(true);
    }
    
    private void openVehicleExit() {
        new VehicleExitUI(this).setVisible(true);
    }
    
    private void openReservation() {
        new ReservationUI(this).setVisible(true);
    }
    
    private void openSlotsView() {
        new SlotsViewUI().setVisible(true);
    }
    
    private void openAnalytics() {
        new AnalyticsUI().setVisible(true);
    }
    
    private void openLostCarFinder() {
        new LostCarFinderUI().setVisible(true);
    }
    
    private void openReports() {
        new ReportUI().setVisible(true);
    }
}

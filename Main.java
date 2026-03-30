import backend.database.DBConnection;
import frontend.ui.LoginPage;

import javax.swing.*;

/**
 * Main entry point for Parking Lot Management System
 * 
 * @author Your Name
 * @version 1.0
 * 
 * This application demonstrates:
 * - Object-Oriented Programming (OOP) principles
 * - Encapsulation: All model classes use private fields with getters/setters
 * - Inheritance: Vehicle hierarchy (Car, Bike, Truck extend Vehicle)
 * - Polymorphism: Different vehicle types have different fee calculations
 * - Abstraction: Vehicle is an abstract class with abstract methods
 * - MVC Architecture: Separation of Model, Service (Controller), and UI (View)
 * - Database Integration: SQLite for persistent storage
 * - Java Swing GUI: Desktop application interface
 */
public class Main {
    
    public static void main(String[] args) {
        // Print welcome message
        System.out.println("=========================================");
        System.out.println("  PARKING LOT MANAGEMENT SYSTEM");
        System.out.println("=========================================");
        System.out.println("Starting application...");
        
        // Initialize database
        System.out.println("\n[1/3] Initializing database...");
        try {
            DBConnection.initializeDatabase();
            System.out.println("✓ Database initialized successfully!");
        } catch (Exception e) {
            System.err.println("✗ Database initialization failed!");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Failed to initialize database!\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Set look and feel
        System.out.println("\n[2/3] Setting UI theme...");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("✓ UI theme set successfully!");
        } catch (Exception e) {
            System.err.println("✗ Failed to set UI theme, using default");
            e.printStackTrace();
        }
        
        // Launch application
        System.out.println("\n[3/3] Launching application...");
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    LoginPage loginPage = new LoginPage();
                    loginPage.setVisible(true);
                    System.out.println("✓ Application launched successfully!");
                    System.out.println("\n=========================================");
                    System.out.println("Login Credentials:");
                    System.out.println("Username: admin");
                    System.out.println("Password: admin123");
                    System.out.println("=========================================\n");
                } catch (Exception e) {
                    System.err.println("✗ Failed to launch application!");
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, 
                        "Failed to launch application!\n" + e.getMessage(),
                        "Launch Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                System.out.println("\nClosing database connection...");
                DBConnection.closeConnection();
                System.out.println("Application terminated successfully!");
            }
        });
    }
}

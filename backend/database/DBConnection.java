package backend.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Database Connection class using SQLite
 * Handles all database connectivity and initialization
 */
public class DBConnection {
    private static final String DB_URL = "jdbc:sqlite:parking_lot.db";
    private static Connection connection = null;
    
    /**
     * Get database connection (Singleton pattern)
     * @return Connection object
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("Database connected successfully!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Connection failed!");
            e.printStackTrace();
        }
        return connection;
    }
    
    /**
     * Initialize database tables if they don't exist
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create admin table
            String createAdminTable = "CREATE TABLE IF NOT EXISTS admin (" +
                    "admin_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "full_name TEXT" +
                    ")";
            stmt.execute(createAdminTable);
            
            // Create parking_slots table
            String createSlotsTable = "CREATE TABLE IF NOT EXISTS parking_slots (" +
                    "slot_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "slot_type TEXT NOT NULL," +
                    "status TEXT DEFAULT 'available'," +
                    "section TEXT," +
                    "floor INTEGER" +
                    ")";
            stmt.execute(createSlotsTable);
            
            // Create vehicles table
            String createVehiclesTable = "CREATE TABLE IF NOT EXISTS vehicles (" +
                    "vehicle_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "vehicle_number TEXT NOT NULL," +
                    "vehicle_type TEXT NOT NULL," +
                    "slot_id INTEGER," +
                    "entry_time TIMESTAMP," +
                    "exit_time TIMESTAMP," +
                    "FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id)" +
                    ")";
            stmt.execute(createVehiclesTable);
            
            // Create payments table
            String createPaymentsTable = "CREATE TABLE IF NOT EXISTS payments (" +
                    "payment_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "vehicle_number TEXT NOT NULL," +
                    "entry_time TIMESTAMP," +
                    "exit_time TIMESTAMP," +
                    "hours REAL," +
                    "fee REAL" +
                    ")";
            stmt.execute(createPaymentsTable);
            
            // Create reservations table
            String createReservationsTable = "CREATE TABLE IF NOT EXISTS reservations (" +
                    "reservation_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "vehicle_number TEXT NOT NULL," +
                    "vehicle_type TEXT NOT NULL," +
                    "slot_id INTEGER," +
                    "reservation_time TIMESTAMP," +
                    "status TEXT DEFAULT 'active'," +
                    "FOREIGN KEY (slot_id) REFERENCES parking_slots(slot_id)" +
                    ")";
            stmt.execute(createReservationsTable);
            
            System.out.println("Database tables initialized successfully!");
            
            // Insert default admin if not exists
            insertDefaultAdmin();
            
            // Insert default parking slots if not exists
            insertDefaultSlots();
            
        } catch (SQLException e) {
            System.err.println("Error initializing database!");
            e.printStackTrace();
        }
    }
    
    /**
     * Insert default admin account
     */
    private static void insertDefaultAdmin() {
        String sql = "INSERT OR IGNORE INTO admin (username, password, full_name) VALUES ('admin', 'admin123', 'System Administrator')";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Default admin account created (username: admin, password: admin123)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Insert default parking slots
     */
    private static void insertDefaultSlots() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Check if slots already exist
            var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM parking_slots");
            if (rs.next() && rs.getInt("count") > 0) {
                System.out.println("Parking slots already exist.");
                return;
            }
            
            // Insert Bike slots
            for (int i = 1; i <= 20; i++) {
                String section = i <= 10 ? "A" : "B";
                int floor = (i - 1) / 10 + 1;
                stmt.execute(String.format(
                    "INSERT INTO parking_slots (slot_type, status, section, floor) VALUES ('Bike', 'available', '%s', %d)",
                    section, floor));
            }
            
            // Insert Car slots
            for (int i = 1; i <= 30; i++) {
                String section = i <= 15 ? "A" : "B";
                int floor = (i - 1) / 15 + 1;
                stmt.execute(String.format(
                    "INSERT INTO parking_slots (slot_type, status, section, floor) VALUES ('Car', 'available', '%s', %d)",
                    section, floor));
            }
            
            // Insert Truck slots
            for (int i = 1; i <= 10; i++) {
                String section = "C";
                int floor = 1;
                stmt.execute(String.format(
                    "INSERT INTO parking_slots (slot_type, status, section, floor) VALUES ('Truck', 'available', '%s', %d)",
                    section, floor));
            }
            
            System.out.println("Default parking slots created (20 Bike, 30 Car, 10 Truck)");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

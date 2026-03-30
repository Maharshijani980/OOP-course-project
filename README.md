# Parking Lot Management System

## 📋 Project Overview

A comprehensive **Parking Lot Management System** built using **Java** with **Object-Oriented Programming (OOP)** principles, **Java Swing** for the frontend, and **SQLite** for database management.

This system is designed for managing parking facilities in large areas like malls, airports, or universities. It includes features for vehicle entry/exit management, automatic slot allocation, payment processing, reservations, QR code generation, and a lost car finder.

---

## 🏗️ Architecture

The project follows **MVC (Model-View-Controller)** architecture:

- **Model**: Data structures and entities (`backend/model/`)
- **Controller**: Business logic and services (`backend/service/`)
- **View**: User interface with Java Swing (`frontend/ui/`)

---

## 📁 Project Structure

```
ParkingLotManagementSystem/
│
├── backend/
│   ├── model/                 # Data models
│   │   ├── Vehicle.java       # Abstract base class
│   │   ├── Car.java           # Car extends Vehicle
│   │   ├── Bike.java          # Bike extends Vehicle
│   │   ├── Truck.java         # Truck extends Vehicle
│   │   ├── ParkingSlot.java   # Parking slot entity
│   │   ├── Ticket.java        # Parking ticket entity
│   │   ├── Reservation.java   # Reservation entity
│   │   ├── Admin.java         # Admin entity
│   │   └── Payment.java       # Payment entity
│   │
│   ├── service/               # Business logic layer
│   │   ├── ParkingService.java      # Parking operations
│   │   ├── ReservationService.java  # Reservation management
│   │   ├── PaymentService.java      # Payment processing
│   │   ├── ReportService.java       # Report generation
│   │   └── AuthService.java         # Authentication
│   │
│   ├── database/              # Database layer
│   │   └── DBConnection.java  # Database connection & initialization
│   │
│   └── util/                  # Utility classes
│       └── QRCodeGenerator.java # QR code generation
│
├── frontend/
│   └── ui/                    # User interface
│       ├── LoginPage.java         # Admin login screen
│       ├── Dashboard.java         # Main dashboard
│       ├── VehicleEntryUI.java    # Vehicle entry form
│       ├── VehicleExitUI.java     # Vehicle exit form
│       ├── ReservationUI.java     # Reservation management
│       ├── LostCarFinderUI.java   # Lost car finder
│       └── ReportUI.java          # Reports display
│
├── Main.java                  # Application entry point
├── database_schema.sql        # Database schema & sample data
└── README.md                  # This file
```

---

## 🎯 Features

### 1. **Admin Login System**
- Secure admin authentication
- Default credentials: `admin` / `admin123`

### 2. **Dashboard**
- Real-time statistics display
- Total slots, available, occupied
- Today's vehicles and revenue
- Dark mode toggle

### 3. **Vehicle Entry System**
- Vehicle registration
- Automatic slot assignment based on vehicle type
- QR code ticket generation
- Simulated camera scan feature

### 4. **Vehicle Exit System**
- Vehicle search
- Automatic fee calculation
- Duration-based pricing:
  - Bike: ₹10/hour
  - Car: ₹20/hour
  - Truck: ₹30/hour
- Payment processing

### 5. **Reservation System**
- Pre-book parking slots
- View active reservations
- Cancel reservations

### 6. **Lost Car Finder**
- Search vehicle by number
- Display slot, section, floor information
- Visual parking map

### 7. **Reports**
- Daily revenue report
- Vehicle count by type
- Peak parking hours
- Payment history

### 8. **Additional Features**
- Dark mode UI
- Simulated camera-based vehicle entry
- QR code generation for tickets
- Comprehensive error handling

---

## 🔧 Technology Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 8+ |
| Frontend | Java Swing |
| Database | SQLite |
| QR Code | ZXing Library |
| Architecture | MVC Pattern |

---

## 📊 Database Schema

### Tables

1. **admin** - Administrator credentials
2. **parking_slots** - Parking slot information (60 slots: 20 Bike, 30 Car, 10 Truck)
3. **vehicles** - Vehicle entry/exit records
4. **payments** - Payment transaction records
5. **reservations** - Parking slot reservations

See `database_schema.sql` for complete schema.

---

## 🎓 OOP Concepts Demonstrated

### 1. **Encapsulation**
- All model classes use private fields with public getters/setters
- Data hiding and controlled access

### 2. **Inheritance**
```java
Vehicle (Abstract)
    ├── Car
    ├── Bike
    └── Truck
```

### 3. **Polymorphism**
- Different vehicle types implement `getFeePerHour()` differently
- Runtime method binding

### 4. **Abstraction**
- `Vehicle` is an abstract class with abstract methods
- Hides implementation details

---

## 🚀 How to Run

### Prerequisites
- Java JDK 8 or higher
- SQLite JDBC Driver (`sqlite-jdbc-*.jar`)
- ZXing Library (`core-*.jar`, `javase-*.jar`)

### Steps

1. **Download Required Libraries**

   - SQLite JDBC: https://github.com/xerial/sqlite-jdbc
   - ZXing: https://github.com/zxing/zxing

2. **Compile the Project**

```bash
# Navigate to project directory
cd "C:\Users\MAHARSHI\OneDrive\Desktop\OOP course project"

# Compile all Java files
javac -cp ".;sqlite-jdbc-3.42.0.0.jar;core-3.5.1.jar;javase-3.5.1.jar" Main.java backend/model/*.java backend/service/*.java backend/database/*.java backend/util/*.java frontend/ui/*.java
```

3. **Run the Application**

```bash
# Run Main class
java -cp ".;sqlite-jdbc-3.42.0.0.jar;core-3.5.1.jar;javase-3.5.1.jar" Main
```

4. **Login**
   - Username: `admin`
   - Password: `admin123`

---

## 📖 User Guide

### Vehicle Entry
1. Click "Vehicle Entry" on dashboard
2. Enter vehicle number or use "Scan Vehicle"
3. Select vehicle type (Car/Bike/Truck)
4. Click "Submit Entry"
5. Ticket with QR code will be generated

### Vehicle Exit
1. Click "Vehicle Exit" on dashboard
2. Enter vehicle number
3. Click "Search"
4. Review parking duration and fee
5. Click "Process Exit & Payment"

### Reservation
1. Click "Reservation" on dashboard
2. Enter vehicle details
3. Click "Reserve Slot"
4. View/cancel active reservations

### Lost Car Finder
1. Click "Lost Car Finder"
2. Enter vehicle number
3. View slot location on map

### Reports
1. Click "Reports" on dashboard
2. View daily statistics and revenue
3. Refresh to update data

---

## 🧪 Testing

### Sample Test Data

The database comes pre-populated with:
- 2 admin accounts
- 60 parking slots
- 3 currently parked vehicles
- 3 completed payment records
- 1 active reservation

### Test Scenarios

1. **Entry Test**
   - Enter vehicle: MH12AB1234
   - Type: Car
   - Verify slot assignment

2. **Exit Test**
   - Search vehicle: MH12AB1234
   - Verify fee calculation
   - Process exit

3. **Reservation Test**
   - Reserve slot for future
   - Cancel reservation

4. **Lost Car Test**
   - Search parked vehicle
   - Verify location display

---

## 🎨 UI Features

- **Modern Design**: Clean and intuitive interface
- **Color Coding**: Different colors for different operations
- **Dark Mode**: Toggle between light and dark themes
- **Responsive**: Proper layout management
- **Icons**: Unicode emoji icons for better UX

---

## 📝 Code Quality

- **Comments**: Comprehensive code documentation
- **Error Handling**: Try-catch blocks with user feedback
- **Input Validation**: All user inputs are validated
- **Database Transactions**: Atomic operations with rollback
- **Clean Code**: Following Java naming conventions

---

## 🔐 Security Features

- Password-based authentication
- SQL injection prevention (PreparedStatements)
- Input sanitization
- Session management

---

## 📈 Future Enhancements

- Multi-level parking support
- SMS/Email notifications
- Mobile app integration
- Payment gateway integration
- CCTV integration
- Vehicle image capture
- Monthly pass system
- Analytics dashboard

---

## 🐛 Troubleshooting

### Issue: Database not found
**Solution**: The database is created automatically on first run. Ensure write permissions in the project directory.

### Issue: QR code not generating
**Solution**: Ensure ZXing libraries are in classpath.

### Issue: UI not displaying properly
**Solution**: Update Java to latest version.

---

## 👨‍💻 Developer Information

- **Project Type**: Academic/Educational
- **Purpose**: Demonstrate OOP concepts in Java
- **Level**: Intermediate
- **Estimated Time**: 15-20 hours development

---

## 📄 License

This project is created for educational purposes.

---

## 🤝 Contributing

This is an educational project. Feel free to fork and enhance!

---

## 📞 Support

For issues or questions:
1. Check the troubleshooting section
2. Review code comments
3. Check database schema

---

## ✅ Project Checklist

- [x] Admin Login System
- [x] Dashboard with Statistics
- [x] Vehicle Entry with QR Code
- [x] Vehicle Exit with Fee Calculation
- [x] Automatic Slot Assignment
- [x] Reservation System
- [x] Lost Car Finder
- [x] Daily Reports
- [x] Dark Mode
- [x] Camera Simulation
- [x] Database Integration
- [x] MVC Architecture
- [x] OOP Concepts Implementation
- [x] Error Handling
- [x] Documentation

---

**Happy Parking! 🚗🏍️🚚**

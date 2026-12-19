# SmartPark — Parking Lot Slot Allocation & Tariff System

A pure Java (JDK 8+ compatible) Swing desktop application with a cleanly decoupled Object-Oriented backend controller for managing multi-floor parking slot allocation, live occupancy tracking, and automated tariff billing for **Two-Wheelers**, **Cars**, and **Electric Vehicles (EVs)**.

## Project Structure

```text
ParkingLotSystem/
├── compile_and_run.bat
├── README.md
└── src/com/parking/
    ├── Main.java
    ├── exception/
    │   ├── ParkingException.java
    │   ├── InvalidVehicleException.java
    │   ├── SlotUnavailableException.java
    │   ├── VehicleAlreadyParkedException.java
    │   └── TicketNotFoundException.java
    ├── model/
    │   ├── VehicleType.java
    │   ├── SlotStatus.java
    │   ├── Vehicle.java
    │   ├── TwoWheeler.java
    │   ├── Car.java
    │   ├── ElectricVehicle.java
    │   ├── ParkingSlot.java
    │   ├── ParkingTicket.java
    │   └── Receipt.java
    ├── tariff/
    │   ├── TariffStrategy.java
    │   ├── StandardTariffStrategy.java
    │   └── WeekendTariffStrategy.java
    ├── service/
    │   ├── OccupancyStats.java
    │   ├── ParkingLogManager.java
    │   └── ParkingLotController.java
    └── ui/
        ├── Theme.java
        ├── SlotCard.java
        ├── ReceiptDialog.java
        └── ParkingLotFrame.java
```

## How to Compile & Run

### Option 1: Windows One-Click Script
Double-click `compile_and_run.bat` (requires JDK 8, 11, 17, or 21 on `PATH`).

### Option 2: Command Line (Windows PowerShell)
```powershell
cd ParkingLotSystem
mkdir out -Force
$files = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out com.parking.Main
```

### Option 3: Command Line (Linux / macOS)
```bash
cd ParkingLotSystem
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out com.parking.Main
```

## Tariff Summary
| Vehicle Type | 1st Hour Base | Additional Hour | Daily Cap | Grace Period | Add-On |
| --- | ---: | ---: | ---: | --- | --- |
| Two-Wheeler | Rs. 15.00 | Rs. 10.00 | Rs. 100.00 | 15 min Free | Helmet Locker (+Rs. 10 flat) |
| Car (Hatch/Sedan/SUV) | Rs. 40.00 | Rs. 25.00 | Rs. 250.00 | 15 min Free | SUV Wide Bay (+Rs. 20 flat) |
| Electric Vehicle (EV) | Rs. 30.00 | Rs. 20.00 | Rs. 220.00 | 15 min Free | EV Charging (Rs. 30/started hr) |

*Note: 18% GST applies to the subtotal. Switching the header dropdown to **Weekend / Peak (+15%)** applies a 15% surcharge on base parking charges via the `WeekendTariffStrategy` class.*

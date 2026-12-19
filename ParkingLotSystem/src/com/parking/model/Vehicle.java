package com.parking.model;

import com.parking.exception.InvalidVehicleException;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Abstract base class representing a vehicle entering the parking lot.
 * Demonstrates abstraction and encapsulation of shared vehicle attributes
 * while delegating tariff parameters and category details to subclasses.
 */
public abstract class Vehicle {
    private static final Pattern REG_NO_PATTERN = Pattern.compile("^[A-Z0-9-]{4,15}$");

    private final String registrationNumber;
    private final String ownerName;
    private final String phoneNumber;
    private final VehicleType vehicleType;
    private final LocalDateTime entryTime;

    protected Vehicle(String registrationNumber,
                      String ownerName,
                      String phoneNumber,
                      VehicleType vehicleType,
                      LocalDateTime entryTime) throws InvalidVehicleException {
        String normalizedReg = registrationNumber == null
                ? ""
                : registrationNumber.trim().toUpperCase().replaceAll("\\s+", "");
        if (!REG_NO_PATTERN.matcher(normalizedReg).matches()) {
            throw new InvalidVehicleException(
                    "Invalid registration number. Use 4-15 alphanumeric characters (e.g., KA01AB1234).");
        }
        String cleanOwner = ownerName == null ? "" : ownerName.trim();
        if (cleanOwner.isEmpty()) {
            throw new InvalidVehicleException("Owner name cannot be empty.");
        }
        String cleanPhone = phoneNumber == null ? "" : phoneNumber.trim();
        if (!cleanPhone.isEmpty() && !cleanPhone.matches("^[0-9+\\-\\s]{7,15}$")) {
            throw new InvalidVehicleException("Invalid phone number format.");
        }
        if (vehicleType == null) {
            throw new InvalidVehicleException("Vehicle type must be specified.");
        }

        this.registrationNumber = normalizedReg;
        this.ownerName = cleanOwner;
        this.phoneNumber = cleanPhone.isEmpty() ? "N/A" : cleanPhone;
        this.vehicleType = vehicleType;
        this.entryTime = (entryTime == null) ? LocalDateTime.now() : entryTime;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    /** Base tariff charged for the first hour of parking (after grace period). */
    public abstract double getBaseCharge();

    /** Tariff charged for each additional started hour. */
    public abstract double getHourlyRate();

    /** Maximum daily parking cap per 24-hour cycle. */
    public abstract double getMaxDailyCap();

    /** Optional add-on details displayed on tickets and receipts. */
    public abstract String getSpecialFeatureSummary();

    @Override
    public String toString() {
        return vehicleType.getDisplayName() + " [" + registrationNumber + "] - " + ownerName;
    }
}

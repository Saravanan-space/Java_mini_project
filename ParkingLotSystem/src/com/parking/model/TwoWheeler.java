package com.parking.model;

import com.parking.exception.InvalidVehicleException;
import java.time.LocalDateTime;

/**
 * Concrete subclass representing two-wheelers (motorcycles, scooters).
 */
public class TwoWheeler extends Vehicle {
    public static final double HELMET_LOCKER_FEE = 10.0;

    private final boolean helmetLockerRequested;

    public TwoWheeler(String registrationNumber,
                      String ownerName,
                      String phoneNumber,
                      boolean helmetLockerRequested) throws InvalidVehicleException {
        this(registrationNumber, ownerName, phoneNumber, helmetLockerRequested, LocalDateTime.now());
    }

    public TwoWheeler(String registrationNumber,
                      String ownerName,
                      String phoneNumber,
                      boolean helmetLockerRequested,
                      LocalDateTime entryTime) throws InvalidVehicleException {
        super(registrationNumber, ownerName, phoneNumber, VehicleType.TWO_WHEELER, entryTime);
        this.helmetLockerRequested = helmetLockerRequested;
    }

    public boolean isHelmetLockerRequested() {
        return helmetLockerRequested;
    }

    @Override
    public double getBaseCharge() {
        return VehicleType.TWO_WHEELER.getBaseChargeFirstHour();
    }

    @Override
    public double getHourlyRate() {
        return VehicleType.TWO_WHEELER.getAdditionalHourlyRate();
    }

    @Override
    public double getMaxDailyCap() {
        return VehicleType.TWO_WHEELER.getMaxDailyCap();
    }

    @Override
    public String getSpecialFeatureSummary() {
        return helmetLockerRequested ? "Helmet Locker (+Rs.10 flat)" : "Standard Bay";
    }
}

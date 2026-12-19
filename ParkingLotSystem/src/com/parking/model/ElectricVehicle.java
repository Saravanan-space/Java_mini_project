package com.parking.model;

import com.parking.exception.InvalidVehicleException;
import java.time.LocalDateTime;

/**
 * Concrete subclass representing electric vehicles (EVs) with optional charging support.
 */
public class ElectricVehicle extends Vehicle {
    public static final double CHARGING_RATE_PER_HOUR = 30.0;

    private final boolean chargingRequested;

    public ElectricVehicle(String registrationNumber,
                           String ownerName,
                           String phoneNumber,
                           boolean chargingRequested) throws InvalidVehicleException {
        this(registrationNumber, ownerName, phoneNumber, chargingRequested, LocalDateTime.now());
    }

    public ElectricVehicle(String registrationNumber,
                           String ownerName,
                           String phoneNumber,
                           boolean chargingRequested,
                           LocalDateTime entryTime) throws InvalidVehicleException {
        super(registrationNumber, ownerName, phoneNumber, VehicleType.EV, entryTime);
        this.chargingRequested = chargingRequested;
    }

    public boolean isChargingRequested() {
        return chargingRequested;
    }

    @Override
    public double getBaseCharge() {
        return VehicleType.EV.getBaseChargeFirstHour();
    }

    @Override
    public double getHourlyRate() {
        return VehicleType.EV.getAdditionalHourlyRate();
    }

    @Override
    public double getMaxDailyCap() {
        return VehicleType.EV.getMaxDailyCap();
    }

    @Override
    public String getSpecialFeatureSummary() {
        return chargingRequested
                ? "EV Charging ON (Rs.30/started hr)"
                : "EV Parking Only (No Charging)";
    }
}

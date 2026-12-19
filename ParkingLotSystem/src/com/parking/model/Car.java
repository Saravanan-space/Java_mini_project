package com.parking.model;

import com.parking.exception.InvalidVehicleException;
import java.time.LocalDateTime;

/**
 * Concrete subclass representing four-wheeler passenger cars (Hatchback, Sedan, SUV).
 */
public class Car extends Vehicle {
    public static final double SUV_SURCHARGE = 20.0;

    private final boolean suv;

    public Car(String registrationNumber,
               String ownerName,
               String phoneNumber,
               boolean suv) throws InvalidVehicleException {
        this(registrationNumber, ownerName, phoneNumber, suv, LocalDateTime.now());
    }

    public Car(String registrationNumber,
               String ownerName,
               String phoneNumber,
               boolean suv,
               LocalDateTime entryTime) throws InvalidVehicleException {
        super(registrationNumber, ownerName, phoneNumber, VehicleType.CAR, entryTime);
        this.suv = suv;
    }

    public boolean isSuv() {
        return suv;
    }

    @Override
    public double getBaseCharge() {
        return VehicleType.CAR.getBaseChargeFirstHour();
    }

    @Override
    public double getHourlyRate() {
        return VehicleType.CAR.getAdditionalHourlyRate();
    }

    @Override
    public double getMaxDailyCap() {
        return VehicleType.CAR.getMaxDailyCap();
    }

    @Override
    public String getSpecialFeatureSummary() {
        return suv ? "SUV Wide Bay (+Rs.20 flat)" : "Hatchback / Sedan Bay";
    }
}

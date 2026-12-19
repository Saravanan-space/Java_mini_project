package com.parking.exception;

/**
 * Thrown when a vehicle with the same registration number is already parked.
 */
public class VehicleAlreadyParkedException extends ParkingException {
    public VehicleAlreadyParkedException(String message) {
        super(message);
    }
}

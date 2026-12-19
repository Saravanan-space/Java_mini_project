package com.parking.exception;

/**
 * Thrown when supplied vehicle details fail validation rules.
 */
public class InvalidVehicleException extends ParkingException {
    public InvalidVehicleException(String message) {
        super(message);
    }
}

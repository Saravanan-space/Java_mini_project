package com.parking.exception;

/**
 * Thrown when no compatible parking slot is available for a vehicle.
 */
public class SlotUnavailableException extends ParkingException {
    public SlotUnavailableException(String message) {
        super(message);
    }
}

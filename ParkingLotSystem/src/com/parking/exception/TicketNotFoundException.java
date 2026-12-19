package com.parking.exception;

/**
 * Thrown when a ticket ID or vehicle registration cannot be found among active tickets.
 */
public class TicketNotFoundException extends ParkingException {
    public TicketNotFoundException(String message) {
        super(message);
    }
}

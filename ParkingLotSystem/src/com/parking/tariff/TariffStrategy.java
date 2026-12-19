package com.parking.tariff;

import com.parking.model.ParkingTicket;
import com.parking.model.Receipt;
import java.time.LocalDateTime;

/**
 * Strategy interface for computing parking charges and generating receipts.
 * Demonstrates the Strategy design pattern and interface-based polymorphism.
 */
public interface TariffStrategy {
    String getPolicyName();

    String getDescription();

    Receipt calculateReceipt(ParkingTicket ticket, LocalDateTime exitTime);
}

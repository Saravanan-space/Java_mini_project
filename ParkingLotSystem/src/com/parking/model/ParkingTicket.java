package com.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a parking session ticket issued on vehicle entry and finalized on exit.
 */
public class ParkingTicket {
    public static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a");

    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final LocalDateTime entryTime;

    private LocalDateTime exitTime;
    private long durationMinutes;
    private double parkingFee;
    private double addOnFee;
    private double gstAmount;
    private double totalAmount;
    private String tariffPolicyName;
    private String paymentMethod;
    private boolean paid;

    public ParkingTicket(String ticketId, Vehicle vehicle, ParkingSlot slot) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = vehicle.getEntryTime();
        this.paid = false;
        this.paymentMethod = "Pending";
        this.tariffPolicyName = "Standard";
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSlot getSlot() {
        return slot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public long getDurationMinutes() {
        return durationMinutes;
    }

    public double getParkingFee() {
        return parkingFee;
    }

    public double getAddOnFee() {
        return addOnFee;
    }

    public double getGstAmount() {
        return gstAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getTariffPolicyName() {
        return tariffPolicyName;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public boolean isPaid() {
        return paid;
    }

    public long getElapsedMinutes(LocalDateTime referenceTime) {
        LocalDateTime ref = (referenceTime == null) ? LocalDateTime.now() : referenceTime;
        long mins = Duration.between(entryTime, ref).toMinutes();
        return Math.max(0L, mins);
    }

    public void markPaid(Receipt receipt, String paymentMethod) {
        this.exitTime = receipt.getExitTime();
        this.durationMinutes = receipt.getDurationMinutes();
        this.parkingFee = receipt.getParkingCharge();
        this.addOnFee = receipt.getAddOnCharge();
        this.gstAmount = receipt.getGstAmount();
        this.totalAmount = receipt.getGrandTotal();
        this.tariffPolicyName = receipt.getPolicyName();
        this.paymentMethod = (paymentMethod == null || paymentMethod.trim().isEmpty())
                ? "Cash" : paymentMethod.trim();
        this.paid = true;
    }

    public String formatEntryTicketText() {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("         SMARTPARK ENTRY TICKET           \n");
        sb.append("==========================================\n");
        sb.append(String.format("Ticket ID      : %s%n", ticketId));
        sb.append(String.format("Slot Assigned  : %s (Floor %d)%n", slot.getSlotId(), slot.getFloorNumber()));
        sb.append(String.format("Bay Type       : %s%s%n",
                slot.getAllowedType().getDisplayName(),
                slot.hasChargingPoint() ? " [EV Charger]" : ""));
        sb.append("------------------------------------------\n");
        sb.append(String.format("Vehicle Type   : %s%n", vehicle.getVehicleType().getDisplayName()));
        sb.append(String.format("Reg. Number    : %s%n", vehicle.getRegistrationNumber()));
        sb.append(String.format("Owner Name     : %s%n", vehicle.getOwnerName()));
        sb.append(String.format("Phone Number   : %s%n", vehicle.getPhoneNumber()));
        sb.append(String.format("Options        : %s%n", vehicle.getSpecialFeatureSummary()));
        sb.append(String.format("Entry Time     : %s%n", entryTime.format(DISPLAY_FMT)));
        sb.append("------------------------------------------\n");
        sb.append("Note: First 15 min grace period is FREE.\n");
        sb.append("Please retain this ticket for checkout.\n");
        sb.append("==========================================\n");
        return sb.toString();
    }
}

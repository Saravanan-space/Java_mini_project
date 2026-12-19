package com.parking.model;

import java.time.LocalDateTime;

/**
 * Immutable receipt summary holding the itemized tariff breakdown
 * for a parking checkout or live billing preview.
 */
public class Receipt {
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSlot slot;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;
    private final long durationMinutes;
    private final long billedHours;
    private final String policyName;
    private final double parkingCharge;
    private final double addOnCharge;
    private final String addOnLabel;
    private final double surchargeAmount;
    private final double subtotal;
    private final double gstRatePercent;
    private final double gstAmount;
    private final double grandTotal;
    private final boolean graceApplied;

    public Receipt(String ticketId,
                   Vehicle vehicle,
                   ParkingSlot slot,
                   LocalDateTime entryTime,
                   LocalDateTime exitTime,
                   long durationMinutes,
                   long billedHours,
                   String policyName,
                   double parkingCharge,
                   double addOnCharge,
                   String addOnLabel,
                   double surchargeAmount,
                   double subtotal,
                   double gstRatePercent,
                   double gstAmount,
                   double grandTotal,
                   boolean graceApplied) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.durationMinutes = durationMinutes;
        this.billedHours = billedHours;
        this.policyName = policyName;
        this.parkingCharge = parkingCharge;
        this.addOnCharge = addOnCharge;
        this.addOnLabel = addOnLabel;
        this.surchargeAmount = surchargeAmount;
        this.subtotal = subtotal;
        this.gstRatePercent = gstRatePercent;
        this.gstAmount = gstAmount;
        this.grandTotal = grandTotal;
        this.graceApplied = graceApplied;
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

    public long getBilledHours() {
        return billedHours;
    }

    public String getPolicyName() {
        return policyName;
    }

    public double getParkingCharge() {
        return parkingCharge;
    }

    public double getAddOnCharge() {
        return addOnCharge;
    }

    public String getAddOnLabel() {
        return addOnLabel;
    }

    public double getSurchargeAmount() {
        return surchargeAmount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getGstRatePercent() {
        return gstRatePercent;
    }

    public double getGstAmount() {
        return gstAmount;
    }

    public double getGrandTotal() {
        return grandTotal;
    }

    public boolean isGraceApplied() {
        return graceApplied;
    }

    public String formatDuration() {
        long hours = durationMinutes / 60;
        long mins = durationMinutes % 60;
        if (hours == 0) {
            return mins + " min";
        }
        return hours + " hr " + mins + " min";
    }

    public String formatReceiptText(String paymentMethod, boolean isFinalized) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append(isFinalized
                ? "         SMARTPARK TAX INVOICE            \n"
                : "       SMARTPARK BILLING PREVIEW          \n");
        sb.append("==========================================\n");
        sb.append(String.format("Ticket ID      : %s%n", ticketId));
        sb.append(String.format("Slot           : %s (Floor %d)%n", slot.getSlotId(), slot.getFloorNumber()));
        sb.append(String.format("Vehicle        : %s%n", vehicle.getVehicleType().getDisplayName()));
        sb.append(String.format("Reg. Number    : %s%n", vehicle.getRegistrationNumber()));
        sb.append(String.format("Owner          : %s%n", vehicle.getOwnerName()));
        sb.append("------------------------------------------\n");
        sb.append(String.format("Entry Time     : %s%n", entryTime.format(ParkingTicket.DISPLAY_FMT)));
        sb.append(String.format("Exit Time      : %s%n", exitTime.format(ParkingTicket.DISPLAY_FMT)));
        sb.append(String.format("Duration       : %s (Billed: %d hr)%n", formatDuration(), billedHours));
        sb.append(String.format("Tariff Policy  : %s%n", policyName));
        sb.append("------------------------------------------\n");
        sb.append(String.format("Parking Charge : Rs. %8.2f%s%n",
                parkingCharge, graceApplied ? " (Grace Free)" : ""));
        if (addOnCharge > 0.0 || !"None".equals(addOnLabel)) {
            sb.append(String.format("%-14s : Rs. %8.2f%n", trimLabel(addOnLabel), addOnCharge));
        }
        if (surchargeAmount > 0.0) {
            sb.append(String.format("Peak Surcharge : Rs. %8.2f%n", surchargeAmount));
        }
        sb.append(String.format("Subtotal       : Rs. %8.2f%n", subtotal));
        sb.append(String.format("GST (%.0f%%)      : Rs. %8.2f%n", gstRatePercent, gstAmount));
        sb.append("==========================================\n");
        sb.append(String.format("GRAND TOTAL    : Rs. %8.2f%n", grandTotal));
        sb.append("------------------------------------------\n");
        if (isFinalized) {
            sb.append(String.format("Payment Mode   : %s%n", paymentMethod));
            sb.append("Status         : PAID — Thank you!\n");
        } else {
            sb.append("Status         : PENDING CONFIRMATION\n");
        }
        sb.append("==========================================\n");
        return sb.toString();
    }

    private String trimLabel(String label) {
        if (label == null || label.isEmpty()) {
            return "Add-On Fee";
        }
        return label.length() > 14 ? label.substring(0, 14) : label;
    }
}

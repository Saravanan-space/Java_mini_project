package com.parking.service;

import com.parking.model.ParkingTicket;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Handles file-based persistence for parking transaction CSV logs
 * and plain-text receipt exports using standard Java I/O.
 */
public class ParkingLogManager {
    private static final String CSV_HEADER =
            "TicketID,SlotID,VehicleType,RegNo,Owner,EntryTime,ExitTime,DurationMin,ParkingFee,AddOnFee,GST,TotalAmount,Policy,PaymentMethod";

    public void exportTransactionsToCsv(List<ParkingTicket> tickets, File targetFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (ParkingTicket t : tickets) {
                writer.write(formatCsvRow(t));
                writer.newLine();
            }
        }
    }

    public void appendTransactionToCsv(ParkingTicket ticket, File logFile) throws IOException {
        boolean writeHeader = !logFile.exists() || logFile.length() == 0L;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            if (writeHeader) {
                writer.write(CSV_HEADER);
                writer.newLine();
            }
            writer.write(formatCsvRow(ticket));
            writer.newLine();
        }
    }

    public void saveTextReceipt(String receiptText, File targetFile) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile))) {
            writer.write(receiptText);
        }
    }

    private String formatCsvRow(ParkingTicket t) {
        String exitStr = t.getExitTime() == null ? "" : t.getExitTime().format(ParkingTicket.DISPLAY_FMT);
        return String.join(",",
                escape(t.getTicketId()),
                escape(t.getSlot().getSlotId()),
                escape(t.getVehicle().getVehicleType().getDisplayName()),
                escape(t.getVehicle().getRegistrationNumber()),
                escape(t.getVehicle().getOwnerName()),
                escape(t.getEntryTime().format(ParkingTicket.DISPLAY_FMT)),
                escape(exitStr),
                String.valueOf(t.getDurationMinutes()),
                String.format("%.2f", t.getParkingFee()),
                String.format("%.2f", t.getAddOnFee()),
                String.format("%.2f", t.getGstAmount()),
                String.format("%.2f", t.getTotalAmount()),
                escape(t.getTariffPolicyName()),
                escape(t.getPaymentMethod())
        );
    }

    private String escape(String raw) {
        if (raw == null) {
            return "";
        }
        String sanitized = raw.replace("\"", "\"\"");
        if (sanitized.contains(",") || sanitized.contains("\"")) {
            return "\"" + sanitized + "\"";
        }
        return sanitized;
    }
}

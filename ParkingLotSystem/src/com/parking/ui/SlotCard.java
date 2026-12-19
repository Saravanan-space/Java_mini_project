package com.parking.ui;

import com.parking.model.ElectricVehicle;
import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;

/**
 * Custom visual card button representing a single parking slot on the floor grid.
 * Color-coded by occupancy status (Available / Occupied / Maintenance).
 */
public class SlotCard extends JButton {
    private final ParkingSlot slot;
    private final JLabel idLabel;
    private final JLabel typeLabel;
    private final JLabel statusLabel;

    public SlotCard(ParkingSlot slot, ActionListener clickListener) {
        this.slot = slot;
        setLayout(new BorderLayout(2, 2));
        setPreferredSize(new Dimension(132, 82));
        setMinimumSize(new Dimension(110, 74));
        setFocusPainted(false);
        setContentAreaFilled(true);
        setOpaque(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        idLabel = new JLabel(slot.getSlotId(), SwingConstants.CENTER);
        idLabel.setFont(Theme.FONT_SLOT_ID);

        String typeBadge = slot.getAllowedType().getCodePrefix();
        if (slot.hasChargingPoint()) {
            typeBadge += " [EV CHG]";
        }
        typeLabel = new JLabel(typeBadge, SwingConstants.CENTER);
        typeLabel.setFont(Theme.FONT_SMALL);

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setFont(new FontHolder().statusFont);

        add(idLabel, BorderLayout.NORTH);
        add(typeLabel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        if (clickListener != null) {
            addActionListener(clickListener);
        }
        refreshView();
    }

    public ParkingSlot getSlot() {
        return slot;
    }

    public final void refreshView() {
        SlotStatus status = slot.getStatus();
        Color bg;
        Color borderColor;
        Color textColor;
        String bottomText;
        String tooltip;

        if (status == SlotStatus.OCCUPIED && slot.getParkedVehicle() != null) {
            bg = Theme.STATUS_OCCUPIED_BG;
            borderColor = Theme.STATUS_OCCUPIED_BORDER;
            textColor = Theme.STATUS_OCCUPIED_TEXT;
            String plate = slot.getParkedVehicle().getRegistrationNumber();
            boolean charging = (slot.getParkedVehicle() instanceof ElectricVehicle)
                    && ((ElectricVehicle) slot.getParkedVehicle()).isChargingRequested();
            bottomText = plate + (charging ? " *" : "");
            tooltip = "<html><b>" + slot.getSlotId() + " - OCCUPIED</b><br/>"
                    + "Vehicle: " + slot.getParkedVehicle().getVehicleType().getDisplayName() + "<br/>"
                    + "Reg No: " + plate + "<br/>"
                    + "Owner: " + slot.getParkedVehicle().getOwnerName() + "<br/>"
                    + "Option: " + slot.getParkedVehicle().getSpecialFeatureSummary()
                    + "<br/><i>Click to preview checkout bill</i></html>";
        } else if (status == SlotStatus.MAINTENANCE) {
            bg = Theme.STATUS_MAINT_BG;
            borderColor = Theme.STATUS_MAINT_BORDER;
            textColor = Theme.STATUS_MAINT_TEXT;
            bottomText = "MAINTENANCE";
            tooltip = "<html><b>" + slot.getSlotId() + "</b><br/>Under Maintenance — unavailable for parking.</html>";
        } else {
            bg = Theme.STATUS_AVAILABLE_BG;
            borderColor = Theme.STATUS_AVAILABLE_BORDER;
            textColor = Theme.STATUS_AVAILABLE_TEXT;
            bottomText = "AVAILABLE";
            tooltip = "<html><b>" + slot.getSlotId() + " - AVAILABLE</b><br/>"
                    + "Bay Type: " + slot.getAllowedType().getDisplayName()
                    + (slot.hasChargingPoint() ? " (EV Charger Installed)" : "")
                    + "<br/><i>Click to select vehicle type for entry</i></html>";
        }

        setBackground(bg);
        setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(borderColor, 2, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));
        idLabel.setForeground(Theme.TEXT_PRIMARY);
        typeLabel.setForeground(slot.hasChargingPoint() ? Theme.ACCENT_EV : Theme.TEXT_SECONDARY);
        statusLabel.setForeground(textColor);
        statusLabel.setText(bottomText);
        setToolTipText(tooltip);
    }

    private static final class FontHolder {
        private final java.awt.Font statusFont = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11);
    }
}

package com.parking.model;

import com.parking.exception.SlotUnavailableException;

/**
 * Represents a single physical parking slot on a specific floor.
 * Encapsulates slot compatibility rules and occupancy state transitions.
 */
public class ParkingSlot {
    private final String slotId;
    private final int floorNumber;
    private final VehicleType allowedType;
    private final boolean hasChargingPoint;

    private SlotStatus status;
    private Vehicle parkedVehicle;

    public ParkingSlot(String slotId,
                       int floorNumber,
                       VehicleType allowedType,
                       boolean hasChargingPoint) {
        this.slotId = slotId;
        this.floorNumber = floorNumber;
        this.allowedType = allowedType;
        this.hasChargingPoint = hasChargingPoint;
        this.status = SlotStatus.AVAILABLE;
        this.parkedVehicle = null;
    }

    public String getSlotId() {
        return slotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public VehicleType getAllowedType() {
        return allowedType;
    }

    public boolean hasChargingPoint() {
        return hasChargingPoint;
    }

    public SlotStatus getStatus() {
        return status;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    public boolean isAvailable() {
        return status == SlotStatus.AVAILABLE;
    }

    public boolean isOccupied() {
        return status == SlotStatus.OCCUPIED;
    }

    public boolean isUnderMaintenance() {
        return status == SlotStatus.MAINTENANCE;
    }

    /**
     * Checks whether this slot can accept the given vehicle.
     * Strict match for dedicated bays; optional overflow allows non-charging EVs
     * to park inside standard Car bays when allowed.
     */
    public boolean isCompatible(Vehicle vehicle, boolean allowEvOverflowToCar) {
        if (vehicle == null) {
            return false;
        }
        if (this.allowedType == vehicle.getVehicleType()) {
            if (vehicle instanceof ElectricVehicle) {
                ElectricVehicle ev = (ElectricVehicle) vehicle;
                return !ev.isChargingRequested() || this.hasChargingPoint;
            }
            return true;
        }
        if (allowEvOverflowToCar
                && vehicle instanceof ElectricVehicle
                && this.allowedType == VehicleType.CAR) {
            ElectricVehicle ev = (ElectricVehicle) vehicle;
            return !ev.isChargingRequested();
        }
        return false;
    }

    public void assignVehicle(Vehicle vehicle) throws SlotUnavailableException {
        if (status != SlotStatus.AVAILABLE) {
            throw new SlotUnavailableException(
                    "Slot " + slotId + " is currently " + status.getLabel() + ".");
        }
        this.parkedVehicle = vehicle;
        this.status = SlotStatus.OCCUPIED;
    }

    public Vehicle releaseVehicle() {
        Vehicle leaving = this.parkedVehicle;
        this.parkedVehicle = null;
        if (this.status == SlotStatus.OCCUPIED) {
            this.status = SlotStatus.AVAILABLE;
        }
        return leaving;
    }

    public void setMaintenance(boolean underMaintenance) throws SlotUnavailableException {
        if (underMaintenance && this.status == SlotStatus.OCCUPIED) {
            throw new SlotUnavailableException(
                    "Cannot place occupied slot " + slotId + " under maintenance.");
        }
        this.status = underMaintenance ? SlotStatus.MAINTENANCE : SlotStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return slotId + " (" + allowedType.getCodePrefix() + ", " + status.getLabel() + ")";
    }
}

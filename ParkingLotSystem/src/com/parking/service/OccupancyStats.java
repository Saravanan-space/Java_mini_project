package com.parking.service;

import com.parking.model.VehicleType;
import java.util.EnumMap;
import java.util.Map;

/**
 * Snapshot data transfer object capturing live occupancy metrics
 * overall and grouped by vehicle category.
 */
public class OccupancyStats {
    private final int totalSlots;
    private final int occupiedSlots;
    private final int availableSlots;
    private final int maintenanceSlots;
    private final double totalRevenue;
    private final int completedTransactions;
    private final Map<VehicleType, Integer> totalByType;
    private final Map<VehicleType, Integer> occupiedByType;
    private final Map<VehicleType, Integer> availableByType;

    public OccupancyStats(int totalSlots,
                          int occupiedSlots,
                          int availableSlots,
                          int maintenanceSlots,
                          double totalRevenue,
                          int completedTransactions,
                          Map<VehicleType, Integer> totalByType,
                          Map<VehicleType, Integer> occupiedByType,
                          Map<VehicleType, Integer> availableByType) {
        this.totalSlots = totalSlots;
        this.occupiedSlots = occupiedSlots;
        this.availableSlots = availableSlots;
        this.maintenanceSlots = maintenanceSlots;
        this.totalRevenue = totalRevenue;
        this.completedTransactions = completedTransactions;
        this.totalByType = new EnumMap<VehicleType, Integer>(totalByType);
        this.occupiedByType = new EnumMap<VehicleType, Integer>(occupiedByType);
        this.availableByType = new EnumMap<VehicleType, Integer>(availableByType);
    }

    public int getTotalSlots() {
        return totalSlots;
    }

    public int getOccupiedSlots() {
        return occupiedSlots;
    }

    public int getAvailableSlots() {
        return availableSlots;
    }

    public int getMaintenanceSlots() {
        return maintenanceSlots;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public int getCompletedTransactions() {
        return completedTransactions;
    }

    public int getTotalForType(VehicleType type) {
        Integer value = totalByType.get(type);
        return value == null ? 0 : value;
    }

    public int getOccupiedForType(VehicleType type) {
        Integer value = occupiedByType.get(type);
        return value == null ? 0 : value;
    }

    public int getAvailableForType(VehicleType type) {
        Integer value = availableByType.get(type);
        return value == null ? 0 : value;
    }

    public double getOccupancyPercentage() {
        int activeCapacity = totalSlots - maintenanceSlots;
        if (activeCapacity <= 0) {
            return 0.0;
        }
        return (occupiedSlots * 100.0) / activeCapacity;
    }
}

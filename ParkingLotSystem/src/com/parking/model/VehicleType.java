package com.parking.model;

/**
 * Enumerates supported vehicle categories along with display metadata
 * and default tariff parameters used by the parking lot controller.
 */
public enum VehicleType {
    TWO_WHEELER("Two-Wheeler", "TW", 15.0, 10.0, 100.0),
    CAR("Car", "CR", 40.0, 25.0, 250.0),
    EV("Electric Vehicle (EV)", "EV", 30.0, 20.0, 220.0);

    private final String displayName;
    private final String codePrefix;
    private final double baseChargeFirstHour;
    private final double additionalHourlyRate;
    private final double maxDailyCap;

    VehicleType(String displayName,
                String codePrefix,
                double baseChargeFirstHour,
                double additionalHourlyRate,
                double maxDailyCap) {
        this.displayName = displayName;
        this.codePrefix = codePrefix;
        this.baseChargeFirstHour = baseChargeFirstHour;
        this.additionalHourlyRate = additionalHourlyRate;
        this.maxDailyCap = maxDailyCap;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCodePrefix() {
        return codePrefix;
    }

    public double getBaseChargeFirstHour() {
        return baseChargeFirstHour;
    }

    public double getAdditionalHourlyRate() {
        return additionalHourlyRate;
    }

    public double getMaxDailyCap() {
        return maxDailyCap;
    }

    @Override
    public String toString() {
        return displayName;
    }
}

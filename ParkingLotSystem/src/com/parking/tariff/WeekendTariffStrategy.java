package com.parking.tariff;

/**
 * Weekend / Peak-hour tariff strategy adding a 15% surcharge
 * on base parking charges while reusing standard calculation rules.
 */
public class WeekendTariffStrategy extends StandardTariffStrategy {
    public static final double PEAK_SURCHARGE_RATE = 0.15;

    public WeekendTariffStrategy() {
        super("Weekend / Peak (+15%)", PEAK_SURCHARGE_RATE);
    }

    @Override
    public String getDescription() {
        return "Standard rules plus 15% peak/weekend surcharge on parking charge.";
    }
}

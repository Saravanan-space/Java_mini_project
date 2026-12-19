package com.parking.tariff;

import com.parking.model.Car;
import com.parking.model.ElectricVehicle;
import com.parking.model.ParkingTicket;
import com.parking.model.Receipt;
import com.parking.model.TwoWheeler;
import com.parking.model.Vehicle;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Standard weekday parking tariff policy:
 * - First 15 minutes free (grace period) for parking charge.
 * - First hour base charge + per-started-hour rate thereafter.
 * - Daily cap enforced per 24-hour cycle.
 * - Optional add-on fees (EV charging, helmet locker, SUV wide bay).
 * - 18% GST applied on subtotal.
 */
public class StandardTariffStrategy implements TariffStrategy {
    public static final long GRACE_PERIOD_MINUTES = 15L;
    public static final double GST_RATE_PERCENT = 18.0;

    private final String policyName;
    private final double peakSurchargeMultiplier;

    public StandardTariffStrategy() {
        this("Standard Weekday", 0.0);
    }

    protected StandardTariffStrategy(String policyName, double peakSurchargeMultiplier) {
        this.policyName = policyName;
        this.peakSurchargeMultiplier = peakSurchargeMultiplier;
    }

    @Override
    public String getPolicyName() {
        return policyName;
    }

    @Override
    public String getDescription() {
        return "15 min grace free, base 1st hr + hourly rate, daily cap, 18% GST.";
    }

    @Override
    public Receipt calculateReceipt(ParkingTicket ticket, LocalDateTime exitTime) {
        LocalDateTime effectiveExit = (exitTime == null) ? LocalDateTime.now() : exitTime;
        long durationMinutes = Math.max(0L, Duration.between(ticket.getEntryTime(), effectiveExit).toMinutes());

        Vehicle vehicle = ticket.getVehicle();
        boolean graceApplied = durationMinutes <= GRACE_PERIOD_MINUTES;
        long billedHours = 0L;
        double parkingCharge = 0.0;

        if (!graceApplied) {
            billedHours = (long) Math.ceil(durationMinutes / 60.0);
            long fullDays = durationMinutes / 1440L;
            long remainderMinutes = durationMinutes % 1440L;

            parkingCharge = fullDays * vehicle.getMaxDailyCap();
            if (remainderMinutes > 0L) {
                long remHours = (long) Math.ceil(remainderMinutes / 60.0);
                double remCharge = vehicle.getBaseCharge()
                        + Math.max(0L, remHours - 1L) * vehicle.getHourlyRate();
                parkingCharge += Math.min(remCharge, vehicle.getMaxDailyCap());
            }
        }

        double addOnCharge = 0.0;
        String addOnLabel = "None";
        if (vehicle instanceof ElectricVehicle) {
            ElectricVehicle ev = (ElectricVehicle) vehicle;
            if (ev.isChargingRequested()) {
                long chargingHours = Math.max(1L, (long) Math.ceil(durationMinutes / 60.0));
                addOnCharge = chargingHours * ElectricVehicle.CHARGING_RATE_PER_HOUR;
                addOnLabel = "EV Charging";
            }
        } else if (vehicle instanceof TwoWheeler) {
            TwoWheeler tw = (TwoWheeler) vehicle;
            if (tw.isHelmetLockerRequested() && !graceApplied) {
                addOnCharge = TwoWheeler.HELMET_LOCKER_FEE;
                addOnLabel = "Helmet Locker";
            }
        } else if (vehicle instanceof Car) {
            Car car = (Car) vehicle;
            if (car.isSuv() && !graceApplied) {
                addOnCharge = Car.SUV_SURCHARGE;
                addOnLabel = "SUV Bay Fee";
            }
        }

        double surchargeAmount = round2(parkingCharge * peakSurchargeMultiplier);
        double subtotal = round2(parkingCharge + addOnCharge + surchargeAmount);
        double gstAmount = round2(subtotal * (GST_RATE_PERCENT / 100.0));
        double grandTotal = round2(subtotal + gstAmount);

        return new Receipt(
                ticket.getTicketId(),
                vehicle,
                ticket.getSlot(),
                ticket.getEntryTime(),
                effectiveExit,
                durationMinutes,
                billedHours,
                policyName,
                round2(parkingCharge),
                round2(addOnCharge),
                addOnLabel,
                surchargeAmount,
                subtotal,
                GST_RATE_PERCENT,
                gstAmount,
                grandTotal,
                graceApplied
        );
    }

    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

package parking.policy;

import parking.domain.ParkingSession;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Policy 1 — Standard Hourly Rate with Peak Hour Surcharge.
 */
public class StandardHourlyPolicy implements PricingPolicy {

    private static final BigDecimal HOUR_1_RATE      = new BigDecimal("5.00");
    private static final BigDecimal HOUR_2_RATE      = new BigDecimal("3.00");
    private static final BigDecimal HOUR_3_PLUS_RATE = new BigDecimal("2.00");
    private static final BigDecimal PEAK_MULTIPLIER  = new BigDecimal("1.5");

    @Override
    public String name() { return "Standard Hourly"; }

    @Override
    public boolean isApplicable(ParkingSession session) {
        return true;
    }

    @Override
    public BigDecimal calculate(ParkingSession session) {
        int totalHours          = session.getBilledHours();
        LocalDateTime entryTime = session.getEntryTime();
        BigDecimal totalFee     = BigDecimal.ZERO;

        for (int i = 0; i < totalHours; i++) {
            LocalDateTime blockStart = entryTime.plusHours(i);
            LocalDateTime blockEnd   = entryTime.plusHours(i + 1);

            BigDecimal hourRate = baseRateForHour(i);

            if (overlapsPeakWindow(blockStart, blockEnd)) {
                hourRate = hourRate.multiply(PEAK_MULTIPLIER);
            }
            totalFee = totalFee.add(hourRate);
        }

        return totalFee
                .multiply(BigDecimal.valueOf(session.getVehicleType().getRateMultiplier()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal baseRateForHour(int zeroBasedIndex) {
        if (zeroBasedIndex == 0) return HOUR_1_RATE;
        if (zeroBasedIndex == 1) return HOUR_2_RATE;
        return HOUR_3_PLUS_RATE;
    }

    private boolean overlapsPeakWindow(LocalDateTime blockStart, LocalDateTime blockEnd) {
        LocalDate date = blockStart.toLocalDate();
        LocalDate lastDate = blockEnd.toLocalDate();

        while (!date.isAfter(lastDate)) {
            if (isWeekday(date)) {
                LocalDateTime morningStart = date.atTime(7, 0);
                LocalDateTime morningEnd   = date.atTime(10, 0);
                LocalDateTime eveningStart = date.atTime(16, 0);
                LocalDateTime eveningEnd   = date.atTime(19, 0);

                if (overlaps(blockStart, blockEnd, morningStart, morningEnd)
                        || overlaps(blockStart, blockEnd, eveningStart, eveningEnd)) {
                    return true;
                }
            }
            date = date.plusDays(1);
        }
        return false;
    }

    private boolean overlaps(LocalDateTime s1, LocalDateTime e1,
                             LocalDateTime s2, LocalDateTime e2) {
        return s1.isBefore(e2) && e1.isAfter(s2);
    }

    private boolean isWeekday(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
    }
}


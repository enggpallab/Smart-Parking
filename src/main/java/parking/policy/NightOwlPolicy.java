package parking.policy;

import parking.domain.ParkingSession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Policy 3 — Night Owl Special.
 */
public class NightOwlPolicy extends AbstractFlatRatePolicy {

    private static final BigDecimal BASE_CAR_RATE = new BigDecimal("8.00");


    private static final LocalTime ENTRY_START = LocalTime.of(18, 0);


    private static final LocalTime EXIT_START = LocalTime.of(5, 0);   // inclusive
    private static final LocalTime EXIT_END   = LocalTime.of(10, 0);  // exclusive

    @Override
    public String name() { return "Night Owl Special"; }

    @Override
    public boolean isApplicable(ParkingSession session) {

        if (session.getDurationMinutes() > 24 * 60) {
            return false;
        }

        LocalTime entryTime = session.getEntryTime().toLocalTime();
        LocalTime exitTime  = session.getExitTime().toLocalTime();
        LocalDate entryDate = session.getEntryTime().toLocalDate();
        LocalDate exitDate  = session.getExitTime().toLocalDate();

        boolean entryInWindow = !entryTime.isBefore(ENTRY_START); // >= 18:00 (end of day inclusive)
        boolean exitInWindow  = !exitTime.isBefore(EXIT_START) && exitTime.isBefore(EXIT_END);
        boolean nextDay       = exitDate.equals(entryDate.plusDays(1));

        return entryInWindow && exitInWindow && nextDay;
    }

    @Override
    public BigDecimal calculate(ParkingSession session) {
        return applyVehicleAndLoyalty(BASE_CAR_RATE, session);
    }
}

package parking.policy;

import parking.domain.ParkingSession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Policy 2 — Early Bird Special.
 * */
public class EarlyBirdPolicy extends AbstractFlatRatePolicy {

    private static final BigDecimal BASE_CAR_RATE = new BigDecimal("15.00");

    private static final LocalTime ENTRY_START = LocalTime.of(6, 0);   // 06:00 inclusive
    private static final LocalTime ENTRY_END   = LocalTime.of(9, 0);   // 09:00 exclusive

    private static final LocalTime EXIT_START  = LocalTime.of(15, 30); // 15:30 inclusive
    private static final LocalTime EXIT_END    = LocalTime.of(19, 0);  // 19:00 exclusive

    @Override
    public String name() { return "Early Bird Special"; }

    @Override
    public boolean isApplicable(ParkingSession session) {

        if (session.getDurationMinutes() > 24 * 60) {
            return false;
        }

        LocalTime entryTime = session.getEntryTime().toLocalTime();
        LocalTime exitTime  = session.getExitTime().toLocalTime();
        LocalDate entryDate = session.getEntryTime().toLocalDate();
        LocalDate exitDate  = session.getExitTime().toLocalDate();

        boolean entryInWindow = !entryTime.isBefore(ENTRY_START) && entryTime.isBefore(ENTRY_END);
        boolean exitInWindow  = !exitTime.isBefore(EXIT_START)   && exitTime.isBefore(EXIT_END);
        boolean sameDay       = entryDate.equals(exitDate);

        return entryInWindow && exitInWindow && sameDay;
    }

    @Override
    public BigDecimal calculate(ParkingSession session) {
        return applyVehicleAndLoyalty(BASE_CAR_RATE, session);
    }
}

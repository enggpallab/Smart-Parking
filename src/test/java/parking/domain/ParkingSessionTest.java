package parking.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ParkingSessionTest {

    private static final LocalDateTime MONDAY_9AM =
            LocalDateTime.of(2026, 9, 21, 9, 0);

    @Test
    void getBilledHours_exactHour_returnsThatHour() {
        ParkingSession session = session(MONDAY_9AM, MONDAY_9AM.plusHours(2));
        assertEquals(2, session.getBilledHours());
    }

    @Test
    void getBilledHours_oneMinuteOver_ceilsToNextHour() {
        ParkingSession session = session(MONDAY_9AM, MONDAY_9AM.plusHours(2).plusMinutes(1));
        assertEquals(3, session.getBilledHours());
    }

    @Test
    void constructor_rejectsExitBeforeEntry() {
        assertThrows(IllegalArgumentException.class, () ->
                session(MONDAY_9AM, MONDAY_9AM.minusMinutes(1)));
    }

    @Test
    void constructor_rejectsEqualEntryAndExit() {
        assertThrows(IllegalArgumentException.class, () ->
                session(MONDAY_9AM, MONDAY_9AM));
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit) {
        return new ParkingSession(new Ticket(entry, VehicleType.CAR), exit);
    }
}

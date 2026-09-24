package parking.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import parking.domain.LoyaltyTier;
import parking.domain.ParkingSession;
import parking.domain.Ticket;
import parking.domain.VehicleType;
import parking.policy.NightOwlPolicy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;


class NightOwlPolicyTest {

    private NightOwlPolicy policy;

    private static final LocalDateTime MON_EVE  = LocalDateTime.of(2026, 9, 21, 0, 0);
    private static final LocalDateTime TUE_MORN = LocalDateTime.of(2026, 9, 22, 0, 0);

    @BeforeEach
    void setUp() { policy = new NightOwlPolicy(); }


    @Test
    void applicable_entry18h_exit5h_nextDay() {
        assertTrue(policy.isApplicable(
                session(MON_EVE.withHour(18), TUE_MORN.withHour(5), VehicleType.CAR)));
    }

    @Test
    void applicable_entry23h_exit9h59_nextDay() {
        assertTrue(policy.isApplicable(
                session(MON_EVE.withHour(23), TUE_MORN.withHour(9).withMinute(59), VehicleType.CAR)));
    }

    @Test
    void applicable_entry22h_exit7h_nextDay() {
        assertTrue(policy.isApplicable(
                session(MON_EVE.withHour(22), TUE_MORN.withHour(7), VehicleType.CAR)));
    }


    @Test
    void calculate_car_noLoyalty_returns8() {
        BigDecimal fee = policy.calculate(
                session(MON_EVE.withHour(22), TUE_MORN.withHour(7), VehicleType.CAR));
        assertEquals(new BigDecimal("8.00"), fee);
    }

    @Test
    void calculate_motorcycle_noLoyalty() {
        BigDecimal fee = policy.calculate(
                session(MON_EVE.withHour(22), TUE_MORN.withHour(7), VehicleType.MOTORCYCLE));
        assertEquals(new BigDecimal("6.40"), fee);
    }

    @Test
    void calculate_bus_noLoyalty() {

        BigDecimal fee = policy.calculate(
                session(MON_EVE.withHour(22), TUE_MORN.withHour(7), VehicleType.BUS));
        assertEquals(new BigDecimal("16.00"), fee);
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v) {
        return new ParkingSession(new Ticket(entry, v, LoyaltyTier.NONE), exit);
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v, LoyaltyTier tier) {
        return new ParkingSession(new Ticket(entry, v, tier), exit);
    }
}

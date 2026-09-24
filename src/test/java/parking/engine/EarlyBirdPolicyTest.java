package parking.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import parking.domain.LoyaltyTier;
import parking.domain.ParkingSession;
import parking.domain.Ticket;
import parking.domain.VehicleType;
import parking.policy.EarlyBirdPolicy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EarlyBirdPolicyTest {

    private EarlyBirdPolicy policy;

    private static final LocalDateTime MON = LocalDateTime.of(2026, 9, 21, 0, 0);

    @BeforeEach
    void setUp() { policy = new EarlyBirdPolicy(); }


    @Test
    void applicable_entryAt6am_exitAt3h30pm() {
        assertTrue(policy.isApplicable(session(MON.withHour(6), MON.withHour(15).withMinute(30), VehicleType.CAR)));
    }

    @Test
    void applicable_entryAt7am_exitAt4pm_sameDay() {
        assertTrue(policy.isApplicable(session(MON.withHour(7), MON.withHour(16), VehicleType.CAR)));
    }

    @Test
    void calculate_car_silver_10percentOff() {
        BigDecimal fee = policy.calculate(session(MON.withHour(7), MON.withHour(16), VehicleType.CAR, LoyaltyTier.SILVER));
        assertEquals(new BigDecimal("13.50"), fee);
    }


   @Test
    void calculate_bus_platinum_loyalty() {
          BigDecimal fee = policy.calculate(session(MON.withHour(7), MON.withHour(16), VehicleType.BUS, LoyaltyTier.PLATINUM));
        assertEquals(new BigDecimal("21.00"), fee);
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v) {
        return new ParkingSession(new Ticket(entry, v, LoyaltyTier.NONE), exit);
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v, LoyaltyTier tier) {
        return new ParkingSession(new Ticket(entry, v, tier), exit);
    }
}

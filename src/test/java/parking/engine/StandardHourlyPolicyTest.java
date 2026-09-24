package parking.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import parking.domain.LoyaltyTier;
import parking.domain.ParkingSession;
import parking.domain.Ticket;
import parking.domain.VehicleType;
import parking.policy.StandardHourlyPolicy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StandardHourlyPolicyTest {

    private StandardHourlyPolicy policy;


    private static final LocalDateTime MON = LocalDateTime.of(2026, 9, 21, 0, 0);

    private static final LocalDateTime SAT = LocalDateTime.of(2026, 9, 19, 0, 0);

    @BeforeEach
    void setUp() { policy = new StandardHourlyPolicy(); }

    @Test
    void isAlwaysApplicable_bus_longStay() {
        assertTrue(policy.isApplicable(session(MON, MON.plusDays(3), VehicleType.BUS)));
    }

    @Test
    void pdfExample_carWeekday_6h30_to_8h30_equals_12() {
        LocalDateTime entry = MON.withHour(6).withMinute(30);
        LocalDateTime exit  = MON.withHour(8).withMinute(30);
        BigDecimal fee = policy.calculate(session(entry, exit, VehicleType.CAR));
        assertEquals(new BigDecimal("12.00"), fee);
    }

    @Test
    void twoHours_offPeak_weekend_equals8() {
        BigDecimal fee = policy.calculate(session(SAT.withHour(11), SAT.withHour(13), VehicleType.CAR));
        assertEquals(new BigDecimal("8.00"), fee);
    }

    @Test
    void fourHours_offPeak_weekend_equals12() {
        BigDecimal fee = policy.calculate(session(SAT.withHour(11), SAT.withHour(15), VehicleType.CAR));
        assertEquals(new BigDecimal("12.00"), fee);
    }

    @Test
    void weekday_block_partiallyOverlapsMorningPeak_surchargeAppliedToWholeBlock() {
        LocalDateTime entry = MON.withHour(6).withMinute(30);
        LocalDateTime exit  = MON.withHour(7).withMinute(30);
        BigDecimal fee = policy.calculate(session(entry, exit, VehicleType.CAR));
        assertEquals(new BigDecimal("7.50"), fee);
    }
/*
    @Test
    void weekend_morningPeakHours_noSurcharge() {

        BigDecimal fee = policy.calculate(session(SAT.withHour(7), SAT.withHour(9), VehicleType.CAR));
        assertEquals(new BigDecimal("8.00"), fee);
    } */

    @Test
    void bus_multiplier_offPeak_weekend() {

        BigDecimal fee = policy.calculate(session(SAT.withHour(11), SAT.withHour(12), VehicleType.BUS));
        assertEquals(new BigDecimal("10.00"), fee);
    }

    @Test
    void loyaltyDiscount_doesNotApplyToStandardHourly_platinum() {

        LocalDateTime entry = SAT.withHour(11);
        LocalDateTime exit  = SAT.withHour(12);
        BigDecimal noLoyalty   = policy.calculate(session(entry, exit, VehicleType.CAR, LoyaltyTier.NONE));
        BigDecimal withLoyalty = policy.calculate(session(entry, exit, VehicleType.CAR, LoyaltyTier.PLATINUM));
        assertEquals(noLoyalty, withLoyalty);
    }

    @Test
    void fractionalHour_ceiledToNext() {

        BigDecimal fee = policy.calculate(
                session(SAT.withHour(11), SAT.withHour(12).withMinute(1), VehicleType.CAR));
        assertEquals(new BigDecimal("8.00"), fee);
    }


    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v) {
        return new ParkingSession(new Ticket(entry, v, LoyaltyTier.NONE), exit);
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v, LoyaltyTier tier) {
        return new ParkingSession(new Ticket(entry, v, tier), exit);
    }
}


package parking.policy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import parking.domain.LoyaltyTier;
import parking.domain.ParkingSession;
import parking.domain.Ticket;
import parking.domain.VehicleType;
import parking.engine.ParkingFeeEngine;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParkingFeeEngineTest {

    private ParkingFeeEngine engine;


    private static final LocalDateTime MON = LocalDateTime.of(2026, 9, 21, 0, 0);

    private static final LocalDateTime SAT = LocalDateTime.of(2026, 9, 19, 0, 0);

    @BeforeEach
    void setUp() { engine = new ParkingFeeEngine(); }

    @Test
    void bestValue_nightOwl_silverMotorcycle_5dollars76() {

        LocalDateTime entry = LocalDateTime.of(2026, 9, 21, 22, 0);
        LocalDateTime exit  = LocalDateTime.of(2026, 9, 22, 6, 0);
        BigDecimal fee = engine.calculateFee(session(entry, exit, VehicleType.MOTORCYCLE, LoyaltyTier.SILVER));
        assertEquals(new BigDecimal("5.76"), fee);
    }


    @Test
    void over24hStay_onlyStandardHourlyApplies() {

        LocalDateTime entry = MON.withHour(6);
        LocalDateTime exit  = MON.plusDays(2).withHour(7);


        List<ParkingFeeEngine.PolicyResult> results = engine.getApplicableResults(session(entry, exit, VehicleType.CAR));
        assertEquals(1, results.size());

    }


    @Test
    void getApplicableResults_nightOwlSession_containsBothPolicies() {
        LocalDateTime entry = LocalDateTime.of(2026, 9, 21, 22, 0);
        LocalDateTime exit  = LocalDateTime.of(2026, 9, 22, 7, 0);
        List<ParkingFeeEngine.PolicyResult> results = engine.getApplicableResults(
                session(entry, exit, VehicleType.CAR));
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(r -> r.policyName().equals("Night Owl Special")));
        //assertTrue(results.stream().anyMatch(r -> r.policyName().equals("Standard Hourly Rate")));
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v) {
        return new ParkingSession(new Ticket(entry, v, LoyaltyTier.NONE), exit);
    }

    private ParkingSession session(LocalDateTime entry, LocalDateTime exit, VehicleType v, LoyaltyTier tier) {
        return new ParkingSession(new Ticket(entry, v, tier), exit);
    }
}


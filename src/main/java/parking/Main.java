package parking;

import parking.domain.LoyaltyTier;
import parking.domain.ParkingSession;
import parking.domain.Ticket;
import parking.domain.VehicleType;
import parking.engine.ParkingFeeEngine;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class Main {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final ParkingFeeEngine ENGINE = new ParkingFeeEngine();

    public static void main(String[] args) {

    }

    private static void run(String label,
                            LocalDateTime entry, LocalDateTime exit,
                            VehicleType vehicle, LoyaltyTier loyalty) {
        System.out.println();
        System.out.println("  Scenario: " + label);
        System.out.printf ("  Entry: %-18s  Exit: %-18s  Vehicle: %-12s  Loyalty: %s%n",
                entry.format(FMT), exit.format(FMT), vehicle, loyalty);

        Ticket ticket = new Ticket(entry, vehicle, loyalty);
        ParkingSession session = new ParkingSession(ticket, exit);

        System.out.println("  Breakdown of applicable policies:");
        List<ParkingFeeEngine.PolicyResult> results = ENGINE.getApplicableResults(session);
        results.forEach(r -> System.out.printf("    %-28s → $%s%n", r.policyName(), r.fee()));

        BigDecimal finalFee = results.stream()
                .map(ParkingFeeEngine.PolicyResult::fee)
                .min(BigDecimal::compareTo)
                .orElseThrow();

        System.out.printf("  ✅ FINAL FEE (best value): $%s%n", finalFee);
        System.out.println("  " + "-".repeat(66));
    }
}


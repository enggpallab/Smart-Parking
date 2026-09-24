package parking.engine;

import parking.domain.ParkingSession;
import parking.policy.EarlyBirdPolicy;
import parking.policy.NightOwlPolicy;
import parking.policy.PricingPolicy;
import parking.policy.StandardHourlyPolicy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * The core billing engine.
 */
public class ParkingFeeEngine {

    private final List<PricingPolicy> policies;

    public ParkingFeeEngine() {
        this.policies = List.of(
                new StandardHourlyPolicy(),
                new EarlyBirdPolicy(),
                new NightOwlPolicy()
        );
    }
    public BigDecimal calculateFee(ParkingSession session) {
        List<PolicyResult> results = new ArrayList<>();

        for (PricingPolicy policy : policies) {
            if (policy.isApplicable(session)) {
                BigDecimal fee = policy.calculate(session);
                results.add(new PolicyResult(policy.name(), fee));
            }
        }

        if (results.isEmpty()) {
            throw new IllegalStateException(
                    "No applicable policy found for session: " + session +
                            ". At minimum StandardHourlyPolicy must always apply.");
        }

        return results.stream()
                .map(PolicyResult::fee)
                .min(BigDecimal::compareTo)
                .orElseThrow();
    }

    public List<PolicyResult> getApplicableResults(ParkingSession session) {
        List<PolicyResult> results = new ArrayList<>();
        for (PricingPolicy policy : policies) {
            if (policy.isApplicable(session)) {
                results.add(new PolicyResult(policy.name(), policy.calculate(session)));
            }
        }
        return List.copyOf(results);
    }

    public record PolicyResult(String policyName, BigDecimal fee) {}
}

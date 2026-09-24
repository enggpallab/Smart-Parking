package parking.policy;

import parking.domain.ParkingSession;
import java.math.BigDecimal;

public interface PricingPolicy {

    String name();

    boolean isApplicable(ParkingSession session);

    BigDecimal calculate(ParkingSession session);
}
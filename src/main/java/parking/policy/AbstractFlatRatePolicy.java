package parking.policy;

import parking.domain.ParkingSession;
import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class AbstractFlatRatePolicy implements PricingPolicy {

    protected BigDecimal applyVehicleAndLoyalty(BigDecimal baseCarRate, ParkingSession session) {
        BigDecimal afterVehicle = baseCarRate
                .multiply(BigDecimal.valueOf(session.getVehicleType().getRateMultiplier()));

        BigDecimal discountAmount = afterVehicle
                .multiply(session.getLoyaltyTier().getDiscountFraction());

        return afterVehicle.subtract(discountAmount)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
package parking.domain;

import java.math.BigDecimal;

/**
 * Loyalty programme tiers applied
 */
public enum LoyaltyTier {
    NONE(BigDecimal.ZERO),
    SILVER(new BigDecimal("0.10")),
    GOLD(new BigDecimal("0.20")),
    PLATINUM(new BigDecimal("0.30"));

    private final BigDecimal discountFraction;

    LoyaltyTier(BigDecimal discountFraction) {
        this.discountFraction = discountFraction;
    }

    public BigDecimal getDiscountFraction() {
        return discountFraction;
    }
}

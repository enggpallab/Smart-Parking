package parking.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Ticket {

    private final LocalDateTime entryTime;
    private final VehicleType vehicleType;
    private final LoyaltyTier loyaltyTier;

    public Ticket(LocalDateTime entryTime, VehicleType vehicleType, LoyaltyTier loyaltyTier) {
        this.entryTime   = Objects.requireNonNull(entryTime,   "entryTime must not be null");
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType must not be null");
        this.loyaltyTier = Objects.requireNonNull(loyaltyTier, "loyaltyTier must not be null");
    }

    public Ticket(LocalDateTime entryTime, VehicleType vehicleType) {
        this(entryTime, vehicleType, LoyaltyTier.NONE);
    }

    public LocalDateTime getEntryTime()  { return entryTime;   }
    public VehicleType   getVehicleType(){ return vehicleType; }
    public LoyaltyTier   getLoyaltyTier(){ return loyaltyTier; }

    @Override
    public String toString() {
        return "Ticket{entry=" + entryTime + ", vehicle=" + vehicleType + ", loyalty=" + loyaltyTier + "}";
    }
}

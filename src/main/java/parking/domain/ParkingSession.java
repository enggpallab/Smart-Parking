package parking.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents one complete parking stay: a ticket (entry) paired with an exit time.
 */
public final class ParkingSession {

    private final Ticket ticket;
    private final LocalDateTime exitTime;

    public ParkingSession(Ticket ticket, LocalDateTime exitTime) {
        this.ticket   = Objects.requireNonNull(ticket,   "ticket must not be null");
        this.exitTime = Objects.requireNonNull(exitTime, "exitTime must not be null");
        if (!exitTime.isAfter(ticket.getEntryTime())) {
            throw new IllegalArgumentException(
                    "exitTime must be after entryTime. entry=" + ticket.getEntryTime() + " exit=" + exitTime);
        }
    }

    public long getDurationMinutes() {
        return ChronoUnit.MINUTES.between(ticket.getEntryTime(), exitTime);
    }

    public int getBilledHours() {
        long mins = getDurationMinutes();
        return (int) Math.ceil(mins / 60.0);
    }

    public LocalDateTime getEntryTime()  { return ticket.getEntryTime();   }
    public LocalDateTime getExitTime()   { return exitTime;                }
    public VehicleType   getVehicleType(){ return ticket.getVehicleType(); }
    public LoyaltyTier   getLoyaltyTier(){ return ticket.getLoyaltyTier(); }
    public Ticket        getTicket()     { return ticket;                  }

    @Override
    public String toString() {
        return "ParkingSession{ticket=" + ticket + ", exit=" + exitTime +
                ", durationMin=" + getDurationMinutes() + ", billedHours=" + getBilledHours() + "}";
    }
}
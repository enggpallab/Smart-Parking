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
}


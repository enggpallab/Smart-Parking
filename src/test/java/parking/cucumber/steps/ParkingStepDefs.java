package parking.cucumber.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import parking.domain.LoyaltyTier;
import parking.domain.ParkingSession;
import parking.domain.Ticket;
import parking.domain.VehicleType;
import parking.engine.ParkingFeeEngine;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParkingStepDefs {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // ── Scenario-scoped state ─────────────────────────────────────────────────
    private ParkingFeeEngine engine;
    private LocalDateTime    entryDateTime;
    private VehicleType      vehicleType;
    private LoyaltyTier      loyaltyTier = LoyaltyTier.NONE;
    private ParkingSession   session;


    @Given("the parking fee engine is initialized")
    public void theParkingFeeEngineIsInitialized() {
        engine = new ParkingFeeEngine();
    }

    @Given("a {word} vehicle enters on a Monday at {string}")
    public void aVehicleEntersOnAMondayAt(String vehicleStr, String timeStr) {
        vehicleType   = VehicleType.valueOf(vehicleStr);
        loyaltyTier   = LoyaltyTier.NONE;
        entryDateTime = anchor(DayOfWeek.MONDAY).atTime(LocalTime.parse(timeStr, TIME_FMT));
    }

    @Given("a {word} vehicle enters on a Saturday at {string}")
    public void aVehicleEntersOnASaturdayAt(String vehicleStr, String timeStr) {
        vehicleType   = VehicleType.valueOf(vehicleStr);
        loyaltyTier   = LoyaltyTier.NONE;
        entryDateTime = anchor(DayOfWeek.SATURDAY).atTime(LocalTime.parse(timeStr, TIME_FMT));
    }

    @Given("a {word} vehicle with {word} loyalty enters on a Monday at {string}")
    public void aVehicleWithLoyaltyEntersOnAMondayAt(String vehicleStr, String loyaltyStr, String timeStr) {
        vehicleType   = VehicleType.valueOf(vehicleStr);
        loyaltyTier   = LoyaltyTier.valueOf(loyaltyStr);
        entryDateTime = anchor(DayOfWeek.MONDAY).atTime(LocalTime.parse(timeStr, TIME_FMT));
    }

    @Given("a {word} vehicle with {word} loyalty enters on a Saturday at {string}")
    public void aVehicleWithLoyaltyEntersOnASaturdayAt(String vehicleStr, String loyaltyStr, String timeStr) {
        vehicleType   = VehicleType.valueOf(vehicleStr);
        loyaltyTier   = LoyaltyTier.valueOf(loyaltyStr);
        entryDateTime = anchor(DayOfWeek.SATURDAY).atTime(LocalTime.parse(timeStr, TIME_FMT));
    }

    @When("the vehicle exits at {string} on the same day")
    public void theVehicleExitsOnTheSameDay(String timeStr) {
        buildSession(entryDateTime.toLocalDate()
                .atTime(LocalTime.parse(timeStr, TIME_FMT)));
    }

    @When("the vehicle exits at {string} the next day")
    public void theVehicleExitsTheNextDay(String timeStr) {
        buildSession(entryDateTime.toLocalDate()
                .plusDays(1)
                .atTime(LocalTime.parse(timeStr, TIME_FMT)));
    }

    @When("the vehicle exits at {string} two days later")
    public void theVehicleExitsTwoDaysLater(String timeStr) {
        buildSession(entryDateTime.toLocalDate()
                .plusDays(2)
                .atTime(LocalTime.parse(timeStr, TIME_FMT)));
    }

    @Then("the final fee should be {string}")
    public void theFinalFeeShouldBe(String expectedFeeStr) {
        BigDecimal expected = new BigDecimal(expectedFeeStr.replace("$", ""));
        BigDecimal actual   = engine.calculateFee(session);
        assertEquals(0, expected.compareTo(actual),
                "Expected $" + expected + " but got $" + actual);
    }

    @Then("the {string} policy was applicable")
    public void thePolicyWasApplicable(String policyName) {
        boolean found = applicableResults().stream()
                .anyMatch(r -> r.policyName().equalsIgnoreCase(policyName));
        assertTrue(found,
                "Expected '" + policyName + "' to be applicable. Found: "
                        + applicableResults().stream().map(ParkingFeeEngine.PolicyResult::policyName).toList());
    }

    @Then("the {string} policy is NOT applicable")
    public void thePolicyIsNotApplicable(String policyName) {
        boolean found = applicableResults().stream()
                .anyMatch(r -> r.policyName().equalsIgnoreCase(policyName));
        assertFalse(found,
                "Expected '" + policyName + "' NOT to be applicable. Found: "
                        + applicableResults().stream().map(ParkingFeeEngine.PolicyResult::policyName).toList());
    }

    @Then("only the {string} policy was applicable")
    public void onlyThePolicyWasApplicable(String policyName) {
        List<ParkingFeeEngine.PolicyResult> results = applicableResults();
        assertEquals(1, results.size(),
                "Expected exactly 1 applicable policy but found: "
                        + results.stream().map(ParkingFeeEngine.PolicyResult::policyName).toList());
        assertTrue(results.get(0).policyName().equalsIgnoreCase(policyName),
                "Expected only '" + policyName + "' but found: " + results.get(0).policyName());
    }

    private void buildSession(LocalDateTime exit) {
        Ticket ticket = new Ticket(entryDateTime, vehicleType, loyaltyTier);
        session = new ParkingSession(ticket, exit);
    }

    private List<ParkingFeeEngine.PolicyResult> applicableResults() {
        return engine.getApplicableResults(session);
    }


    private static LocalDate anchor(DayOfWeek target) {
        LocalDate monday = LocalDate.of(2026, 9, 21);
        return monday.plusDays((target.getValue() - monday.getDayOfWeek().getValue() + 7) % 7);
    }
}

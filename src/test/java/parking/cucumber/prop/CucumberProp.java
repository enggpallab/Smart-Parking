package parking.cucumber.prop;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;


public class CucumberProp {

    @Before
    public void beforeScenario(Scenario scenario) {
        System.out.println("\n▶  Scenario: " + scenario.getName());
    }

    @After
    public void afterScenario(Scenario scenario) {
        String status = scenario.isFailed() ? "❌ FAILED" : "✅ PASSED";
        System.out.println("   " + status + " — " + scenario.getName());
    }
}

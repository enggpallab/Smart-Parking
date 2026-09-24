Feature: Best-Value Engine Selection
When multiple pricing policies are applicable, the engine must select the
MINIMUM fee (best value for the customer). StandardHourlyPolicy always applies
as the universal fallback; flat-rate policies apply only when their time windows
and duration constraints are met.

  # I need to add scenerios for both Standard Hourly and Early Birds
  Background:
    Given the parking fee engine is initialized

  Scenario: Early Bird is cheaper than Standard Hourly for an 8-hour weekday stay
    Given a CAR vehicle enters on a Monday at "08:00"
    When the vehicle exits at "16:00" on the same day
    Then the final fee should be "$15.00"
    And the "Early Bird Special" policy was applicable

  Scenario: Early Bird with GOLD loyalty beats Standard Hourly
    Given a CAR vehicle with GOLD loyalty enters on a Monday at "08:00"
    When the vehicle exits at "16:00" on the same day
    Then the final fee should be "$12.00"



  Scenario: Night Owl is cheaper than Standard Hourly for an overnight stay
    Given a MOTORCYCLE vehicle with SILVER loyalty enters on a Monday at "22:00"
    When the vehicle exits at "06:00" the next day
    Then the final fee should be "$5.76"
    And the "Night Owl Special" policy was applicable


  Scenario: Both Standard Hourly and Night Owl are applicable for overnight stay
    Given a CAR vehicle enters on a Monday at "20:00"
    When the vehicle exits at "06:00" the next day
    Then the "Standard Hourly" policy was applicable
    And the "Night Owl Special" policy was applicable

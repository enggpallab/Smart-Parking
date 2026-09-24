Feature: Early Bird Special Pricing Policy
  The Early Bird policy offers a flat $15.00 Car rate for customers who enter
  between 06:00 (inclusive) and 09:00 (exclusive) and exit between 15:30 (inclusive)
  and 19:00 (exclusive) on the SAME calendar day.
  Stays exceeding 24 hours are disqualified.
  Vehicle multiplier and loyalty discounts are both applied.

  Background:
    Given the parking fee engine is initialized

 Scenario Outline: Early Bird flat rate with loyalty discounts for a Car
    Given a CAR vehicle with <loyalty> loyalty enters on a Monday at "07:00"
    When the vehicle exits at "16:00" on the same day
    Then the final fee should be "<expected_fee>"

    Examples:
      | loyalty  | expected_fee |
      | NONE     | $15.00       |
      | SILVER   | $13.50       |
      | GOLD     | $12.00       |
      | PLATINUM | $10.50       |

   Scenario Outline: Early Bird rate with vehicle multipliers (no loyalty)
    Given a <vehicle> vehicle enters on a Monday at "07:00"
    When the vehicle exits at "16:00" on the same day
    Then the final fee should be "<expected_fee>"

    Examples:
      | vehicle    | expected_fee |
      | MOTORCYCLE | $12.00       |
      | CAR        | $15.00       |
      | BUS        | $30.00       |

  Scenario: Motorcycle with GOLD loyalty on Early Bird
    # $15.00 × 0.8 × 0.80 = $9.60
    Given a MOTORCYCLE vehicle with GOLD loyalty enters on a Monday at "07:00"
    When the vehicle exits at "16:00" on the same day
    Then the final fee should be "$9.60"

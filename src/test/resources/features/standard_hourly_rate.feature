Feature: Standard Hourly Rate with Peak Surcharge
  The Standard Hourly policy is the universal fallback that applies to every parking session.
  It uses progressive rates ($5 / $3 / $2) and applies a 1.5x surcharge to any
  hourly block that partially or fully overlaps a weekday peak window:
    Morning peak: 07:00 (inclusive) – 10:00 (exclusive)
    Evening peak: 16:00 (inclusive) – 19:00 (exclusive)

  Background:
    Given the parking fee engine is initialized

  Scenario Outline: Progressive off-peak rates for a Car on a Saturday
    Given a CAR vehicle enters on a Saturday at "11:00"
    When the vehicle exits at "<exit_time>" on the same day
    Then the final fee should be "<expected_fee>"

    Examples:
      | exit_time | expected_fee |
      | 12:00     | $5.00        |
      | 13:00     | $8.00        |
      | 14:00     | $10.00       |
      | 15:00     | $12.00       |

  Scenario Outline: Vehicle multipliers applied correctly for off-peak weekend stay
    Given a <vehicle> vehicle enters on a Saturday at "11:00"
    When the vehicle exits at "12:00" on the same day
    Then the final fee should be "<expected_fee>"

    Examples:
      | vehicle    | expected_fee |
      | MOTORCYCLE | $4.00        |
      | CAR        | $5.00        |
      | BUS        | $10.00       |

  Scenario: Bus on weekday morning peak — surcharge AND vehicle multiplier combined

    Given a BUS vehicle enters on a Monday at "09:00"
    When the vehicle exits at "10:00" on the same day
    Then the final fee should be "$15.00"


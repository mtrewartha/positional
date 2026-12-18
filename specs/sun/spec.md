# Feature: Sun

## Blueprint

### Context
The Sun feature tells users when the sun rises and sets, and when twilight starts and ends, at a place on a date. Users use it to plan around daylight for hiking, photography, camping, and travel.

The feature calculates every time on the device from coordinates, a date, and a time zone. No coordinates are stored or sent, which keeps to the app's core privacy promise. Where the coordinates come from is covered by the [Location spec](../location/spec.md).

Behavior marked _(pending POS-n)_ is intended but not yet implemented; the marker covers only the sentence it follows, the linked issue tracks the change, and the marker is removed in the same commit as the fix.

#### Glossary
- **Sunrise and sunset:** the moments the upper edge of the sun reaches the horizon, allowing for atmospheric refraction. The center of the sun is 90.833° from the zenith.
- **Civil, nautical, and astronomical twilight:** the periods when the center of the sun is less than 6°, 12°, and 18° below the horizon.
- **Dawn and dusk:** the morning and evening moments at which the center of the sun reaches the depth that marks the start or end of a twilight. Civil, nautical, and astronomical dawn and dusk are the six twilight events; with sunrise and sunset they make up the eight solar events.
- **Requested date:** the calendar date in the time zone the times are calculated for.
- **No time:** the result for a solar event that doesn't occur on the requested date.
- **Reference time:** the time at which the sun's position from NASA JPL's DE421 ephemeris reaches a solar event's angle, at the same place, on the same date, and in the same time zone.
- **Clear:** the sun's altitude clears an event's angle on a date when the sun's lowest and highest altitudes that day are both more than 1° from that angle.

### Architecture
- **Where it lives:** `feature/sun`.
- **Behavior:**
  - Calculating:
    - The calculator gives a time of day for each of the eight solar events at coordinates on a requested date, in the given time zone.
    - Between 72°S and 72°N, each time is within 30 seconds of its reference time when the sun's altitude clears the event's angle.
    - Beyond 72° of latitude, each time is within 1 minute of its reference time when the sun's altitude clears the event's angle.
    - When the sun's altitude doesn't clear an event's angle, the time can be several minutes from its reference time. Near the start or end of polar night or midnight sun, the event can fall on a neighboring date or get no time.
    - The calculator accepts coordinates in any supported format.
    - The calculator uses the equations of the [NOAA Solar Calculator](https://gml.noaa.gov/grad/solcalc/).
  - Time zones:
    - Times use the time zone's UTC offset at the moment of each event, including offsets that aren't a whole number of hours.
    - Daylight saving time shifts clocks by the amount the time zone's rules define, which isn't always one hour.
    - On a day when daylight saving time starts or ends, each time uses the UTC offset in effect at that moment.
    - Times depend only on the coordinates, the date, and the time zone, never on when the calculation runs.
  - Dates:
    - A solar event gets no time when the sun doesn't cross its angle that day, either because the sun stays above that angle all day or because it stays below it all day.
    - Sunrise and sunset get no time during polar night and during midnight sun.
    - A twilight event gets no time when the sun never gets as low as the twilight's depth, even if the sun sets, or when the sun never gets as high as that depth.
    - An event belongs to the local date on which it occurs, even when the sun reaches its angle on a neighboring date in UTC.
    - A date a time zone skipped has no times.
    - A calculation never fails, for any finite coordinates, date, and time zone.
- **Depends on:**
  - Coordinates from the measurement module. The calculator uses their geodetic latitude and longitude.
- **Depended on by:**
  - The sun screen shows each time. The [Location spec](../location/spec.md) lists the sun screen as a consumer of location.
- **Constraints:**
  - Coordinates are used only for the calculation. They aren't stored, logged, or sent anywhere.
  - The calculation is pure Kotlin with no Android APIs, so it runs in plain JVM unit tests, and it uses no network.

## Contract

### Definition of Done
- [x] Each of the eight solar events gets a time of day in the given time zone when it occurs.
- [x] Sunrise and sunset get no time during polar night.
- [x] Sunrise and sunset get no time during midnight sun.
- [x] A twilight event gets no time when the sun never gets as low as that twilight's depth, even if the sun sets.
- [x] A twilight event gets no time when the sun never gets as high as that twilight's depth.
- [x] Times between 72°S and 72°N are within 30 seconds of their reference times when the sun's altitude clears the event's angle.
- [x] Times beyond 72° of latitude are within 1 minute of their reference times when the sun's altitude clears the event's angle.
- [x] Times in time zones with a UTC offset that isn't a whole number of hours are within 30 seconds of their reference times when the sun's altitude clears the event's angle.
- [x] Times in a time zone whose daylight saving shift isn't one hour are within 30 seconds of their reference times when the sun's altitude clears the event's angle.
- [x] Times on a day when daylight saving time starts or ends are within 30 seconds of their reference times when the sun's altitude clears the event's angle.
- [x] An event whose UTC date differs from its local date gets a time on its local date.
- [x] A date a time zone skipped has no times.
- [x] A calculation doesn't fail for any finite coordinates, date, and time zone.

### Regression Guardrails
- Coordinates are used only for the calculation. Enforced in review by two checks: `feature/sun`'s build file adds no storage, database, or networking libraries; and no log message or logged exception in `feature/sun` includes coordinates.
- Reference times in calculator tests come from NASA JPL's DE421 ephemeris, through Skyfield, with the source recorded next to each value, so a test never checks the calculator against itself.
  - Skyfield version 1.55 (https://rhodesmill.org/skyfield/) generated the reference times. The generator isn't committed.
  - Each reference time is the moment the center of the sun's apparent position, without atmospheric refraction, crosses the event's altitude on the date in the time zone, rounded to the second. The altitudes are -0.833° for sunrise and sunset, which allows for refraction and the sun's radius, and -6°, -12°, and -18° for civil, nautical, and astronomical dawn and dusk. When an event occurs twice on the date, the reference time is the earlier one. An event that doesn't occur on the date has no reference time.
  - Each reference place and date also records the sun's lowest and highest altitude of the date, in degrees, which decide whether the sun's altitude clears each event's angle. When the time zone skipped the date, there are no altitudes.
  - The reference places and dates cover both hemispheres, both sides of the prime meridian and the antimeridian, solstices and equinoxes, UTC offsets that aren't whole hours, daylight saving transitions, time zones far from their longitude, a skipped date, polar night, midnight sun, and the poles.

### Scenarios
```gherkin
Scenario: Calculating the solar times
  Given coordinates, a date, and a time zone
  When the solar times are calculated
  Then each of the eight solar events that occurs on the date has a time of day in that time zone

Scenario: Polar night
  Given a place where the sun stays below the horizon all day
  When the solar times are calculated for that date
  Then sunrise has no time
  And sunset has no time

Scenario: Midnight sun
  Given a place where the sun stays above the horizon all day
  When the solar times are calculated for that date
  Then sunrise has no time
  And sunset has no time

Scenario: Twilight that never ends
  Given a place where the sun sets but never gets 6° below the horizon
  When the solar times are calculated for that date
  Then sunset has a time
  And civil dawn has no time
  And civil dusk has no time

Scenario: Twilight that never starts
  Given a place where the sun stays more than 6° below the horizon all day
  When the solar times are calculated for that date
  Then civil dawn has no time
  And civil dusk has no time
  And sunrise has no time
  And sunset has no time

Scenario Outline: Accuracy between 72°S and 72°N
  Given a place at <latitude>, <longitude> in the time zone <time zone>
  When the solar times are calculated for <date>
  Then each event whose angle the sun's altitude clears has a time within 30 seconds of its reference time

  Examples:
    | place    | latitude | longitude | time zone           | date       |
    | Seattle  | 47.61    | -122.33   | America/Los_Angeles | 2023-06-21 |
    | Sydney   | -33.87   | 151.21    | Australia/Sydney    | 2023-12-21 |
    | Quito    | -0.18    | -78.47    | America/Guayaquil   | 2023-03-20 |
    | Tromsø   | 69.65    | 18.96     | Europe/Oslo         | 2023-09-23 |

Scenario Outline: Accuracy beyond 72° of latitude
  Given a place at <latitude>, <longitude> in the time zone <time zone>
  When the solar times are calculated for <date>
  Then each event whose angle the sun's altitude clears has a time within 1 minute of its reference time

  Examples:
    | place        | latitude | longitude | time zone           | date       |
    | Longyearbyen | 78.22    | 15.65     | Arctic/Longyearbyen | 2023-03-21 |
    | McMurdo      | -77.85   | 166.67    | Antarctica/McMurdo  | 2023-03-21 |

Scenario Outline: Time zone with a UTC offset that isn't a whole number of hours
  Given a place at <latitude>, <longitude> in the time zone <time zone>
  When the solar times are calculated for <date>
  Then each event whose angle the sun's altitude clears has a time within 30 seconds of its reference time

  Examples:
    | place            | latitude | longitude | time zone           | date       |
    | Kathmandu        | 27.72    | 85.32     | Asia/Kathmandu      | 2023-06-21 |
    | Chatham Islands  | -43.95   | -176.56   | Pacific/Chatham     | 2023-06-21 |
    | Lord Howe Island | -31.55   | 159.08    | Australia/Lord_Howe | 2023-06-21 |
    | Adelaide         | -34.93   | 138.60    | Australia/Adelaide  | 2023-06-21 |
    | Delhi            | 28.61    | 77.21     | Asia/Kolkata        | 2023-06-21 |

Scenario: Daylight saving time that shifts clocks by 30 minutes
  Given Lord Howe Island, whose daylight saving time shifts clocks by 30 minutes
  When the solar times are calculated for 2023-12-21
  Then each event whose angle the sun's altitude clears has a time within 30 seconds of its reference time

Scenario Outline: Day when daylight saving time starts or ends
  Given a place at <latitude>, <longitude> in the time zone <time zone>
  When the solar times are calculated for <date>, whatever time of day the calculation runs
  Then each event whose angle the sun's altitude clears has a time within 30 seconds of its reference time

  Examples:
    | place  | latitude | longitude | time zone        | date       |
    | London | 51.51    | -0.13     | Europe/London    | 2023-03-26 |
    | London | 51.51    | -0.13     | Europe/London    | 2023-10-29 |
    | Sydney | -33.87   | 151.21    | Australia/Sydney | 2023-10-01 |

Scenario: Event whose UTC date differs from its local date
  Given Kiritimati, which is 14 hours ahead of UTC
  When the solar times are calculated for 2023-06-21
  Then sunrise has a time on 2023-06-21 local time
  And sunset has a time on 2023-06-21 local time

Scenario: Event shortly after midnight
  Given a place at 60°N, 179.9°W in the time zone Pacific/Kiritimati
  When the solar times are calculated for 2023-06-21
  Then civil dusk has a time shortly after midnight on 2023-06-21 local time
  And the calculation doesn't fail

Scenario: Date a time zone skipped
  Given the time zone Pacific/Apia, which skipped 2011-12-30
  When the solar times are calculated for 2011-12-30
  Then every solar event has no time

Scenario: Any coordinates, date, and time zone
  Given any finite coordinates, any date, and any time zone
  When the solar times are calculated
  Then the calculation doesn't fail
```

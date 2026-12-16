"""Prints ReferenceTimes.kt, the reference times that SolarCalculatorTest checks against.

The times come from Skyfield (https://rhodesmill.org/skyfield/) with NASA JPL's DE421 ephemeris, an
independent and much more precise model of the sun's position than the calculator's equations.
For each place and date, the script finds each solar event on that local date: the moments the
center of the sun's apparent position, without atmospheric refraction, crosses -0.833° (sunrise and
sunset, which allows for refraction and the sun's radius), -6°, -12°, or -18° of altitude. When an
event occurs twice on the date, it keeps the earlier one. It also records the sun's lowest and
highest altitude on the date, because a time is very sensitive to small errors when the sun only
just reaches the event's angle.

Run from the repository root, with the packages in requirements.txt installed:

    python3 feature/sun/tools/reference_times.py \\
        > feature/sun/src/test/kotlin/io/trewartha/positional/sun/ReferenceTimes.kt

The first run downloads de421.bsp (17 MB) from JPL into ~/.cache/positional-skyfield.
"""

import datetime as dt
import os
from zoneinfo import ZoneInfo

import numpy as np
from skyfield import almanac
from skyfield.api import Loader, wgs84

EVENTS = [
    ("astronomicalDawn", -18.0, True),
    ("nauticalDawn", -12.0, True),
    ("civilDawn", -6.0, True),
    ("sunrise", -0.833, True),
    ("sunset", -0.833, False),
    ("civilDusk", -6.0, False),
    ("nauticalDusk", -12.0, False),
    ("astronomicalDusk", -18.0, False),
]

# (place, latitude, longitude, time zone, dates)
CASES = [
    ("Seattle", 47.61, -122.33, "America/Los_Angeles", ["2023-06-21"]),
    ("Sydney", -33.87, 151.21, "Australia/Sydney", ["2023-12-21"]),
    ("Quito", -0.18, -78.47, "America/Guayaquil", ["2023-03-20"]),
    ("Tromsø", 69.65, 18.96, "Europe/Oslo", ["2023-09-23"]),
    ("London", 51.51, -0.13, "Europe/London", ["2023-03-20", "2023-06-21", "2023-09-23", "2023-12-21"]),
    ("Cape Town", -33.92, 18.42, "Africa/Johannesburg", ["2023-03-20", "2023-06-21", "2023-09-23", "2023-12-21"]),
    ("Buenos Aires", -34.60, -58.38, "America/Argentina/Buenos_Aires", ["2023-06-21", "2023-12-21"]),
    ("Tokyo", 35.68, 139.69, "Asia/Tokyo", ["2023-06-21", "2023-12-21"]),
    ("Singapore", 1.35, 103.82, "Asia/Singapore", ["2023-03-20", "2023-09-23"]),
    ("Suva", -18.14, 178.44, "Pacific/Fiji", ["2023-06-21", "2023-12-21"]),
    ("Taveuni, east of the antimeridian", -16.85, -179.97, "Pacific/Fiji", ["2023-06-21", "2023-12-21"]),
    ("Equator at 180°", 0.0, 180.0, "Etc/GMT-12", ["2023-06-21"]),
    ("Equator at -180°", 0.0, -180.0, "Etc/GMT-12", ["2023-06-21"]),
    ("Kathmandu", 27.72, 85.32, "Asia/Kathmandu", ["2023-06-21"]),
    ("Chatham Islands", -43.95, -176.56, "Pacific/Chatham", ["2023-06-21"]),
    ("Lord Howe Island", -31.55, 159.08, "Australia/Lord_Howe",
     ["2023-04-01", "2023-04-02", "2023-04-03", "2023-06-21", "2023-09-30", "2023-10-01", "2023-10-02",
      "2023-12-21"]),
    ("Adelaide", -34.93, 138.60, "Australia/Adelaide", ["2023-06-21"]),
    ("Delhi", 28.61, 77.21, "Asia/Kolkata", ["2023-06-21"]),
    ("London", 51.51, -0.13, "Europe/London",
     ["2023-03-25", "2023-03-26", "2023-03-27", "2023-10-28", "2023-10-29", "2023-10-30", "2024-02-29",
      "2024-12-31"]),
    ("Sydney", -33.87, 151.21, "Australia/Sydney",
     ["2023-04-01", "2023-04-02", "2023-04-03", "2023-09-30", "2023-10-01", "2023-10-02", "2024-01-01"]),
    ("Kiritimati", 1.87, -157.36, "Pacific/Kiritimati", ["2023-06-21", "2023-12-31", "2024-01-01"]),
    ("Apia", -13.83, -171.76, "Pacific/Apia", ["2011-12-29", "2011-12-30", "2011-12-31", "2023-06-21"]),
    ("Anchorage", 61.22, -149.90, "America/Anchorage", ["2023-06-21", "2023-12-21"]),
    ("Kashgar", 39.47, 75.99, "Asia/Shanghai", ["2023-06-21", "2023-12-21"]),
    ("Baker Island", 0.19, -176.48, "Etc/GMT+12", ["2023-06-21", "2023-12-31", "2024-01-01"]),
    ("60°N, 179.9°W", 60.0, -179.9, "Pacific/Kiritimati", ["2023-06-21"]),
    ("Longyearbyen", 78.22, 15.65, "Arctic/Longyearbyen", ["2023-03-21", "2023-06-21", "2023-12-21"]),
    ("McMurdo", -77.85, 166.67, "Antarctica/McMurdo", ["2023-03-21", "2023-06-21", "2023-12-21"]),
    ("Bjørnøya", 74.50, 19.00, "Arctic/Longyearbyen", ["2023-12-21"]),
    ("Halley", -75.58, -26.66, "Etc/UTC", ["2023-06-21"]),
    ("Tórshavn", 62.01, -6.77, "Atlantic/Faroe", ["2023-06-21"]),
    ("Edinburgh", 55.95, -3.19, "Europe/London", ["2023-06-21"]),
    ("Ushuaia", -54.80, -68.30, "America/Argentina/Ushuaia", ["2023-12-21"]),
    ("Kiruna", 67.86, 20.23, "Europe/Stockholm", ["2023-06-21"]),
    ("Rovaniemi", 66.50, 25.73, "Europe/Helsinki", ["2023-06-21", "2023-12-21"]),
    ("Davis", -68.58, 77.97, "Antarctica/Davis", ["2023-12-21"]),
    ("Dumont d'Urville", -66.66, 140.00, "Antarctica/DumontDUrville", ["2023-06-21", "2023-12-21"]),
    ("88°N", 88.0, 0.0, "Etc/UTC", ["2023-10-06"]),
    ("88°S", -88.0, 0.0, "Etc/UTC", ["2023-03-22"]),
    ("North Pole", 90.0, 0.0, "Etc/UTC", ["2023-06-21", "2023-12-21"]),
    ("South Pole", -90.0, 0.0, "Etc/UTC", ["2023-06-21", "2023-12-21"]),
]

ALTITUDE_SAMPLE_MINUTES = 2

load = Loader(os.path.expanduser("~/.cache/positional-skyfield"), verbose=False)
ephemeris = load("de421.bsp")
timescale = load.timescale()
sun, earth = ephemeris["sun"], ephemeris["earth"]


def local_date(utc_datetime, zone):
    return utc_datetime.astimezone(zone).date()


def search_window(date):
    """UTC times that cover every instant of the local date in any time zone."""
    start = dt.datetime.combine(date - dt.timedelta(days=2), dt.time(), dt.timezone.utc)
    end = dt.datetime.combine(date + dt.timedelta(days=3), dt.time(), dt.timezone.utc)
    return timescale.from_datetime(start), timescale.from_datetime(end)


def event_time(observer, zone, date, altitude, rising):
    find = almanac.find_risings if rising else almanac.find_settings
    times, crosses_altitude = find(observer, sun, *search_window(date), horizon_degrees=altitude)
    on_date = [
        utc for utc, crosses in zip(times.utc_datetime(), crosses_altitude)
        if crosses and local_date(utc, zone) == date
    ]
    if not on_date:
        return None
    earliest = min(on_date).astimezone(zone)
    rounded = earliest.replace(microsecond=0) + dt.timedelta(seconds=round(earliest.microsecond / 1e6))
    return rounded.time()


def altitude_range(observer, zone, date):
    """Lowest and highest altitude of the sun's center on the local date, in degrees."""
    start, end = search_window(date)
    count = int((end.tt - start.tt) * 24 * 60 / ALTITUDE_SAMPLE_MINUTES) + 1
    times = timescale.tt_jd(np.linspace(start.tt, end.tt, count))
    on_date = np.array([local_date(utc, zone) == date for utc in times.utc_datetime()])
    if not on_date.any():
        return None
    altitudes = observer.at(times[on_date]).observe(sun).apparent().altaz()[0].degrees
    return altitudes.min(), altitudes.max()


def kotlin_double(value):
    text = f"{value:.2f}".rstrip("0")
    text = text + "0" if text.endswith(".") else text
    return f"({text})" if value < 0 else text


def kotlin_time(time):
    if time is None:
        return "null"
    if time.second == 0:
        return f"LocalTime({time.hour}, {time.minute})"
    return f"LocalTime({time.hour}, {time.minute}, {time.second})"


KOTLIN_HEADER = """package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

// Generated by feature/sun/tools/reference_times.py. Don't edit by hand.

/**
 * Times of the eight solar events at [coordinates] on [date] in [timeZone], from Skyfield with
 * NASA JPL's DE421 ephemeris. A `null` time means the event doesn't occur on that date.
 *
 * @property lowestSunAltitude Lowest altitude of the sun's center on [date], in degrees, or `null`
 * if the time zone skipped [date].
 * @property highestSunAltitude Highest altitude of the sun's center on [date], in degrees, or
 * `null` if the time zone skipped [date].
 */
internal data class ReferenceTimes(
    val place: String,
    val coordinates: GeodeticCoordinates,
    val timeZone: TimeZone,
    val date: LocalDate,
    val lowestSunAltitude: Double?,
    val highestSunAltitude: Double?,
    val astronomicalDawn: LocalTime?,
    val nauticalDawn: LocalTime?,
    val civilDawn: LocalTime?,
    val sunrise: LocalTime?,
    val sunset: LocalTime?,
    val civilDusk: LocalTime?,
    val nauticalDusk: LocalTime?,
    val astronomicalDusk: LocalTime?,
)

/**
 * Reference times for places and dates that cover both hemispheres, both sides of the prime
 * meridian and the antimeridian, solstices and equinoxes, UTC offsets that aren't whole hours,
 * daylight saving transitions, time zones far from their longitude, a skipped date, polar night,
 * midnight sun, and the poles.
 */
internal val REFERENCE_TIMES: List<ReferenceTimes> = listOf("""


def main():
    print(KOTLIN_HEADER)
    for place, latitude, longitude, zone_id, dates in CASES:
        zone = ZoneInfo(zone_id)
        observer = earth + wgs84.latlon(latitude, longitude)
        for iso_date in dates:
            date = dt.date.fromisoformat(iso_date)
            altitudes = altitude_range(observer, zone, date)
            lowest, highest = ("null", "null") if altitudes is None else map(kotlin_double, altitudes)
            lines = [
                "    ReferenceTimes(",
                f'        place = "{place}",',
                f"        coordinates = GeodeticCoordinates({kotlin_double(latitude)}.degrees, "
                f"{kotlin_double(longitude)}.degrees),",
                f'        timeZone = TimeZone.of("{zone_id}"),',
                f"        date = LocalDate({date.year}, {date.month}, {date.day}),",
                f"        lowestSunAltitude = {lowest},",
                f"        highestSunAltitude = {highest},",
            ]
            for name, altitude, rising in EVENTS:
                lines.append(f"        {name} = {kotlin_time(event_time(observer, zone, date, altitude, rising))},")
            lines.append("    ),")
            print("\n".join(lines))
    print(")")


if __name__ == "__main__":
    main()

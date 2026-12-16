// Prints NoaaReference.kt, the NOAA reference times that SolarCalculatorTest checks against.
//
// The functions in the "NOAA Solar Calculator" section are copied from the NOAA Solar Calculator's
// own code (https://gml.noaa.gov/grad/solcalc/main.js, a US Government work in the public domain).
// The only change lets calcHourAngleSunrise and calcSunriseSetUTC take the zenith as a parameter
// in place of the fixed 90.833°, because NOAA's page shows only sunrise and sunset. noaaEventTime
// calls them exactly as NOAA's calcSunriseSet does: once at 0:00 UTC of the day, then again at the
// result.
//
// NOAA's page converts every time with the UTC offset at midnight of the date. The spec requires the
// offset at the moment of each event, so the script converts each UTC time with the time zone's rules
// (from Node's ICU data) at that moment. It reports each event on the local date it occurs on, by
// trying the UTC days around the date and keeping the earliest result on that local date.
//
// Run with Node 18 or later, from the repository root:
//
//   node feature/sun/tools/noaa-reference-times.mjs \
//     > feature/sun/src/test/kotlin/io/trewartha/positional/sun/NoaaReference.kt

const EVENTS = [
    ["astronomicalDawn", 108, true],
    ["nauticalDawn", 102, true],
    ["civilDawn", 96, true],
    ["sunrise", 90.833, true],
    ["sunset", 90.833, false],
    ["civilDusk", 96, false],
    ["nauticalDusk", 102, false],
    ["astronomicalDusk", 108, false],
];

// [place, latitude, longitude, time zone, dates]
const CASES = [
    ["Seattle", 47.61, -122.33, "America/Los_Angeles", ["2023-06-21"]],
    ["Sydney", -33.87, 151.21, "Australia/Sydney", ["2023-12-21"]],
    ["Quito", -0.18, -78.47, "America/Guayaquil", ["2023-03-20"]],
    ["Tromsø", 69.65, 18.96, "Europe/Oslo", ["2023-09-23"]],
    ["London", 51.51, -0.13, "Europe/London", ["2023-03-20", "2023-06-21", "2023-09-23", "2023-12-21"]],
    ["Cape Town", -33.92, 18.42, "Africa/Johannesburg", ["2023-03-20", "2023-06-21", "2023-09-23", "2023-12-21"]],
    ["Buenos Aires", -34.60, -58.38, "America/Argentina/Buenos_Aires", ["2023-06-21", "2023-12-21"]],
    ["Tokyo", 35.68, 139.69, "Asia/Tokyo", ["2023-06-21", "2023-12-21"]],
    ["Singapore", 1.35, 103.82, "Asia/Singapore", ["2023-03-20", "2023-09-23"]],
    ["Suva", -18.14, 178.44, "Pacific/Fiji", ["2023-06-21", "2023-12-21"]],
    ["Taveuni, east of the antimeridian", -16.85, -179.97, "Pacific/Fiji", ["2023-06-21", "2023-12-21"]],
    ["Equator at 180°", 0.0, 180.0, "Etc/GMT-12", ["2023-06-21"]],
    ["Equator at -180°", 0.0, -180.0, "Etc/GMT-12", ["2023-06-21"]],
    ["Kathmandu", 27.72, 85.32, "Asia/Kathmandu", ["2023-06-21"]],
    ["Chatham Islands", -43.95, -176.56, "Pacific/Chatham", ["2023-06-21"]],
    ["Lord Howe Island", -31.55, 159.08, "Australia/Lord_Howe",
        ["2023-04-01", "2023-04-02", "2023-04-03", "2023-06-21", "2023-09-30", "2023-10-01", "2023-10-02", "2023-12-21"]],
    ["Adelaide", -34.93, 138.60, "Australia/Adelaide", ["2023-06-21"]],
    ["Delhi", 28.61, 77.21, "Asia/Kolkata", ["2023-06-21"]],
    ["London", 51.51, -0.13, "Europe/London",
        ["2023-03-25", "2023-03-26", "2023-03-27", "2023-10-28", "2023-10-29", "2023-10-30", "2024-02-29", "2024-12-31"]],
    ["Sydney", -33.87, 151.21, "Australia/Sydney",
        ["2023-04-01", "2023-04-02", "2023-04-03", "2023-09-30", "2023-10-01", "2023-10-02", "2024-01-01"]],
    ["Kiritimati", 1.87, -157.36, "Pacific/Kiritimati", ["2023-06-21", "2023-12-31", "2024-01-01"]],
    ["Apia", -13.83, -171.76, "Pacific/Apia", ["2011-12-29", "2011-12-30", "2011-12-31", "2023-06-21"]],
    ["Anchorage", 61.22, -149.90, "America/Anchorage", ["2023-06-21", "2023-12-21"]],
    ["Kashgar", 39.47, 75.99, "Asia/Shanghai", ["2023-06-21", "2023-12-21"]],
    ["Baker Island", 0.19, -176.48, "Etc/GMT+12", ["2023-06-21", "2023-12-31", "2024-01-01"]],
    ["60°N, 179.9°W", 60.0, -179.9, "Pacific/Kiritimati", ["2023-06-21"]],
    ["Longyearbyen", 78.22, 15.65, "Arctic/Longyearbyen", ["2023-03-21", "2023-06-21", "2023-12-21"]],
    ["McMurdo", -77.85, 166.67, "Antarctica/McMurdo", ["2023-03-21", "2023-06-21", "2023-12-21"]],
    ["Tórshavn", 62.01, -6.77, "Atlantic/Faroe", ["2023-06-21"]],
    ["Ushuaia", -54.80, -68.30, "America/Argentina/Ushuaia", ["2023-12-21"]],
    ["Rovaniemi", 66.50, 25.73, "Europe/Helsinki", ["2023-06-21", "2023-12-21"]],
    ["Dumont d'Urville", -66.66, 140.00, "Antarctica/DumontDUrville", ["2023-06-21", "2023-12-21"]],
    ["North Pole", 90.0, 0.0, "Etc/UTC", ["2023-06-21", "2023-12-21"]],
    ["South Pole", -90.0, 0.0, "Etc/UTC", ["2023-06-21", "2023-12-21"]],
];

// ---- NOAA Solar Calculator ----

function calcTimeJulianCent(jd) {
    var T = (jd - 2451545.0)/36525.0
    return T
}

function radToDeg(angleRad) {
    return (180.0 * angleRad / Math.PI);
}

function degToRad(angleDeg) {
    return (Math.PI * angleDeg / 180.0);
}

function calcGeomMeanLongSun(t) {
    var L0 = 280.46646 + t * (36000.76983 + t*(0.0003032))
    while(L0 > 360.0) {
        L0 -= 360.0
    }
    while(L0 < 0.0) {
        L0 += 360.0
    }
    return L0        // in degrees
}

function calcGeomMeanAnomalySun(t) {
    var M = 357.52911 + t * (35999.05029 - 0.0001537 * t);
    return M;        // in degrees
}

function calcEccentricityEarthOrbit(t) {
    var e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t);
    return e;        // unitless
}

function calcSunEqOfCenter(t) {
    var m = calcGeomMeanAnomalySun(t);
    var mrad = degToRad(m);
    var sinm = Math.sin(mrad);
    var sin2m = Math.sin(mrad+mrad);
    var sin3m = Math.sin(mrad+mrad+mrad);
    var C = sinm * (1.914602 - t * (0.004817 + 0.000014 * t)) + sin2m * (0.019993 - 0.000101 * t) + sin3m * 0.000289;
    return C;        // in degrees
}

function calcSunTrueLong(t) {
    var l0 = calcGeomMeanLongSun(t);
    var c = calcSunEqOfCenter(t);
    var O = l0 + c;
    return O;        // in degrees
}

function calcSunApparentLong(t) {
    var o = calcSunTrueLong(t);
    var omega = 125.04 - 1934.136 * t;
    var lambda = o - 0.00569 - 0.00478 * Math.sin(degToRad(omega));
    return lambda;        // in degrees
}

function calcMeanObliquityOfEcliptic(t) {
    var seconds = 21.448 - t*(46.8150 + t*(0.00059 - t*(0.001813)));
    var e0 = 23.0 + (26.0 + (seconds/60.0))/60.0;
    return e0;        // in degrees
}

function calcObliquityCorrection(t) {
    var e0 = calcMeanObliquityOfEcliptic(t);
    var omega = 125.04 - 1934.136 * t;
    var e = e0 + 0.00256 * Math.cos(degToRad(omega));
    return e;        // in degrees
}

function calcSunDeclination(t) {
    var e = calcObliquityCorrection(t);
    var lambda = calcSunApparentLong(t);
    var sint = Math.sin(degToRad(e)) * Math.sin(degToRad(lambda));
    var theta = radToDeg(Math.asin(sint));
    return theta;        // in degrees
}

function calcEquationOfTime(t) {
    var epsilon = calcObliquityCorrection(t);
    var l0 = calcGeomMeanLongSun(t);
    var e = calcEccentricityEarthOrbit(t);
    var m = calcGeomMeanAnomalySun(t);

    var y = Math.tan(degToRad(epsilon)/2.0);
    y *= y;

    var sin2l0 = Math.sin(2.0 * degToRad(l0));
    var sinm   = Math.sin(degToRad(m));
    var cos2l0 = Math.cos(2.0 * degToRad(l0));
    var sin4l0 = Math.sin(4.0 * degToRad(l0));
    var sin2m  = Math.sin(2.0 * degToRad(m));

    var Etime = y * sin2l0 - 2.0 * e * sinm + 4.0 * e * y * sinm * cos2l0 - 0.5 * y * y * sin4l0 - 1.25 * e * e * sin2m;
    return radToDeg(Etime)*4.0;    // in minutes of time
}

function calcHourAngleSunrise(lat, solarDec, zenith) {
    var latRad = degToRad(lat);
    var sdRad  = degToRad(solarDec);
    var HAarg = (Math.cos(degToRad(zenith))/(Math.cos(latRad)*Math.cos(sdRad))-Math.tan(latRad) * Math.tan(sdRad));
    var HA = Math.acos(HAarg);
    return HA;        // in radians (for sunset, use -HA)
}

function isNumber(inputVal) {
    var oneDecimal = false;
    var inputStr = "" + inputVal;
    for (var i = 0; i < inputStr.length; i++) {
        var oneChar = inputStr.charAt(i);
        if (i == 0 && (oneChar == "-" || oneChar == "+")) {
            continue;
        }
        if (oneChar == "." && !oneDecimal) {
            oneDecimal = true;
            continue;
        }
        if (oneChar < "0" || oneChar > "9") {
            return false;
        }
    }
    return true;
}

function getJD(year, month, day) {
    if (month <= 2) {
        year -= 1
        month += 12
    }
    var A = Math.floor(year/100)
    var B = 2 - A + Math.floor(A/4)
    var JD = Math.floor(365.25*(year + 4716)) + Math.floor(30.6001*(month+1)) + day + B - 1524.5
    return JD
}

function calcSunriseSetUTC(rise, JD, latitude, longitude, zenith) {
    var t = calcTimeJulianCent(JD);
    var eqTime = calcEquationOfTime(t);
    var solarDec = calcSunDeclination(t);
    var hourAngle = calcHourAngleSunrise(latitude, solarDec, zenith);
    if (!rise) hourAngle = -hourAngle;
    var delta = longitude + radToDeg(hourAngle);
    var timeUTC = 720 - (4.0 * delta) - eqTime;    // in minutes

    return timeUTC
}

// ---- End of NOAA Solar Calculator ----

const MS_PER_DAY = 86_400_000;

function utcDay(isoDate) {
    return Date.parse(`${isoDate}T00:00:00Z`);
}

// The NOAA page's calcSunriseSet, without its time zone handling: returns the event's UTC time in
// milliseconds since the epoch, or null if there is none on the UTC day.
function noaaEventTime(dayMs, latitude, longitude, zenith, rise) {
    const [year, month, day] = new Date(dayMs).toISOString().slice(0, 10).split("-").map(Number);
    const jd = getJD(year, month, day);
    const timeUTC = calcSunriseSetUTC(rise, jd, latitude, longitude, zenith);
    const newTimeUTC = calcSunriseSetUTC(rise, jd + timeUTC / 1440.0, latitude, longitude, zenith);
    return isNumber(newTimeUTC) ? dayMs + newTimeUTC * 60_000 : null;
}

function localDateTime(ms, timeZone) {
    const parts = Object.fromEntries(
        new Intl.DateTimeFormat("en-US", {
            timeZone, hourCycle: "h23", year: "numeric", month: "2-digit", day: "2-digit",
            hour: "2-digit", minute: "2-digit", second: "2-digit",
        }).formatToParts(new Date(Math.round(ms / 1000) * 1000)).map((p) => [p.type, p.value]),
    );
    return { date: `${parts.year}-${parts.month}-${parts.day}`, time: [parts.hour, parts.minute, parts.second].map(Number) };
}

function referenceTime(isoDate, timeZone, latitude, longitude, zenith, rise) {
    const results = [];
    for (let offset = -2; offset <= 2; offset++) {
        const ms = noaaEventTime(utcDay(isoDate) + offset * MS_PER_DAY, latitude, longitude, zenith, rise);
        if (ms === null) continue;
        const local = localDateTime(ms, timeZone);
        if (local.date === isoDate) results.push({ ms, local });
    }
    results.sort((a, b) => a.ms - b.ms);
    return results.length ? results[0].local.time : null;
}

function kotlinTime(time) {
    if (time === null) return "null";
    const [h, m, s] = time;
    return s === 0 ? `LocalTime(${h}, ${m})` : `LocalTime(${h}, ${m}, ${s})`;
}

function kotlinDouble(value) {
    const text = String(value);
    const literal = text.includes(".") ? text : `${text}.0`;
    return value < 0 ? `(${literal})` : literal;
}

const KOTLIN_HEADER = `package io.trewartha.positional.sun

import io.trewartha.positional.core.measurement.GeodeticCoordinates
import io.trewartha.positional.core.measurement.degrees
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

// Generated by feature/sun/tools/noaa-reference-times.mjs. Don't edit by hand.

/**
 * Times of the eight solar events at [coordinates] on [date] in [timeZone], as calculated by the
 * code of the NOAA Solar Calculator (https://gml.noaa.gov/grad/solcalc/main.js). A \`null\` time
 * means NOAA finds no such event on that date. The script that generates this file describes how
 * it runs NOAA's code.
 */
internal data class NoaaReference(
    val place: String,
    val coordinates: GeodeticCoordinates,
    val timeZone: TimeZone,
    val date: LocalDate,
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
 * NOAA reference times for places and dates that cover both hemispheres, both sides of the prime
 * meridian and the antimeridian, solstices and equinoxes, UTC offsets that aren't whole hours,
 * daylight saving transitions, time zones far from their longitude, a skipped date, polar night,
 * midnight sun, and the poles.
 */
internal val NOAA_REFERENCES: List<NoaaReference> = listOf(`;

console.log(KOTLIN_HEADER);
for (const [place, latitude, longitude, timeZone, dates] of CASES) {
    for (const isoDate of dates) {
        const [year, month, day] = isoDate.split("-").map(Number);
        const times = EVENTS.map(([name, zenith, rise]) =>
            `        ${name} = ${kotlinTime(referenceTime(isoDate, timeZone, latitude, longitude, zenith, rise))},`);
        console.log([
            "    NoaaReference(",
            `        place = "${place}",`,
            `        coordinates = GeodeticCoordinates(${kotlinDouble(latitude)}.degrees, ${kotlinDouble(longitude)}.degrees),`,
            `        timeZone = TimeZone.of("${timeZone}"),`,
            `        date = LocalDate(${year}, ${month}, ${day}),`,
            ...times,
            "    ),",
        ].join("\n"));
    }
}
console.log(")");

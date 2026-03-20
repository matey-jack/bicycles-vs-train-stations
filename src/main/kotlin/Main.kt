package ebuparser

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import java.io.File
import kotlin.math.*

data class GeoPoint(
    val lat: Double,
    val lon: Double,
)

fun parseDms(dms: String): Double {
    val regex = Regex("""(\d+)°(\d+)'(\d+)"([NSEW])""")
    val match = regex.find(dms.trim()) ?: error("Cannot parse DMS: $dms")
    val (deg, min, sec, dir) = match.destructured
    val decimal = deg.toDouble() + min.toDouble() / 60 + sec.toDouble() / 3600
    return if (dir == "S" || dir == "W") -decimal else decimal
}

fun haversineKm(
    a: GeoPoint,
    b: GeoPoint,
): Double {
    val r = 6371.0
    val dLat = Math.toRadians(b.lat - a.lat)
    val dLon = Math.toRadians(b.lon - a.lon)
    val h =
        sin(dLat / 2).pow(2) +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLon / 2).pow(2)
    return 2 * r * asin(sqrt(h))
}

/** Bearing in degrees (0=N, 90=E, 180=S, 270=W) from [a] to [b]. */
fun bearingDeg(
    a: GeoPoint,
    b: GeoPoint,
): Double {
    val lat1 = Math.toRadians(a.lat)
    val lat2 = Math.toRadians(b.lat)
    val dLon = Math.toRadians(b.lon - a.lon)
    val x = sin(dLon) * cos(lat2)
    val y = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    return (Math.toDegrees(atan2(x, y)) + 360) % 360
}

fun bearingToCompass(deg: Double): String {
    val points = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
    return points[((deg + 11.25) / 22.5).toInt() % 16]
}

fun main() {
    val n = 10

    // Read Berlin Hbf coordinates from CSV
    val csvLines =
        object {}.javaClass
            .getResourceAsStream("/station-coordinates.csv")!!
            .bufferedReader()
            .readLines()
    val values = csvLines[1].split(",")
    val berlinMainStationLoc = GeoPoint(lat = parseDms(values[1]), lon = parseDms(values[2]))

    // Read all locations from quelle-ziel-zellen.json
    val mapper = jacksonObjectMapper()
    val zellenNode = mapper.readTree(File("bewegunsdaten-berlin/quelle-ziel-zellen.json"))
    val features = zellenNode["features"]

    data class Location(val h3: String, val point: GeoPoint, val distanceKm: Double, val bearingDeg: Double)

    val locations =
        features.map { feature ->
            val h3 = feature["properties"]["h3"].asText()
            val coords = feature["geometry"]["coordinates"]
            val point = GeoPoint(lat = coords[1].asDouble(), lon = coords[0].asDouble())
            Location(h3, point, haversineKm(berlinMainStationLoc, point), bearingDeg(berlinMainStationLoc, point))
        }

    val closest = locations.sortedBy { it.distanceKm }.take(n)
    val closestH3s = closest.map { it.h3 }.toSet()

    // Sum counts from quelle-ziel-statistiken.json for closest locations (as org or dst)
    val countsByH3 = mutableMapOf<String, Long>()
    val statsNode = mapper.readTree(File("bewegunsdaten-berlin/quelle-ziel-statistiken.json"))
    for (stat in statsNode) {
        val orgH3 = stat["org_h3"].asText()
        val dstH3 = stat["dst_h3"].asText()
        val count = stat["count"].asLong()
        if (orgH3 in closestH3s) countsByH3[orgH3] = (countsByH3[orgH3] ?: 0L) + count
        if (dstH3 in closestH3s) countsByH3[dstH3] = (countsByH3[dstH3] ?: 0L) + count
    }

    // Print results
    println("Berlin Hbf: lat=%.6f, lon=%.6f".format(berlinMainStationLoc.lat, berlinMainStationLoc.lon))
    println("\nThe $n closest locations:")
    println("%-5s %-20s %-14s %-10s %-5s %s".format("Rank", "H3", "Distance (km)", "Bearing (°)", "Dir", "Count"))
    closest.forEachIndexed { index, loc ->
        val count = countsByH3[loc.h3] ?: 0L
        val compass = bearingToCompass(loc.bearingDeg)
        println("%-5d %-20s %-14.3f %-10.1f %-5s %d".format(index + 1, loc.h3, loc.distanceKm, loc.bearingDeg, compass, count))
    }
}

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import java.io.File
import kotlin.math.*

val mapper = jacksonObjectMapper()

data class GeoPoint(
    val lat: Double,
    val lon: Double,
)

data class Station(
    val name: String,
    val location: GeoPoint,
)

data class TrafficCell(
    val h3: String,
    val location: GeoPoint,
)

data class TrafficCellNearStation(
    val station: Station,
    val trafficCell: TrafficCell,
) {
    val distanceKm: Double = haversineKm(station.location, trafficCell.location)
    val bearingDeg: Double =     bearingDeg(station.location, trafficCell.location)
}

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
    val points =
        arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
    return points[((deg + 11.25) / 22.5).toInt() % 16]
}

fun readStations(): Station {
    // Read Berlin Hbf coordinates from CSV
    val csvLines =
        object {}.javaClass
            .getResourceAsStream("/station-coordinates.csv")!!
            .bufferedReader()
            .readLines()
    val values = csvLines[1].split(",")
    val berlinMainStation = Station(
        "Berlin Hbf",
        GeoPoint(lat = parseDms(values[1]), lon = parseDms(values[2]))
    )
    return berlinMainStation
}

fun main() {
    val n = 3
    val berlinMainStation = readStations()
    val locations = readTrafficCellLocations()

    val closest = locations.map {
        TrafficCellNearStation(berlinMainStation, it)
    }
        .sortedBy { it.distanceKm }.take(n)
    val closestH3s = closest.map { it.trafficCell.h3 }.toSet()
    val countsByH3 = readTrafficCellCounts(closestH3s)


    // Print results
    println("Berlin Hbf: lat=%.6f, lon=%.6f".format(berlinMainStation.location.lat, berlinMainStation.location.lon))
    println("\nThe $n closest locations:")
    println("%-5s %-20s %-14s %-10s %-5s %s".format("Rank", "H3", "Distance (km)", "Bearing (°)", "Dir", "Count"))
    closest.forEachIndexed { index, loc ->
        val count = countsByH3[loc.trafficCell.h3] ?: 0L
        val compass = bearingToCompass(loc.bearingDeg)
        println(
            "%-5d %-20s %-14.3f %-10.1f %-5s %d".format(
                index + 1,
                loc.trafficCell.h3,
                loc.distanceKm,
                loc.bearingDeg,
                compass,
                count
            )
        )
    }
}

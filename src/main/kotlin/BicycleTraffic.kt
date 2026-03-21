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

fun readStations(): List<Station> {
    return File("station-data/stop-place-locations-berlin.csv")
        .readLines()
        .drop(1) // skip header
        .map { line ->
            // Format: "name",longitude,latitude  (name may be quoted)
            val parts = line.split(",")
            val name = parts[0].trim('"')
            val lon = parts[1].toDouble()
            val lat = parts[2].toDouble()
            Station(name, GeoPoint(lat = lat, lon = lon))
        }
}

fun main() {
    val n = 3
    val stations = readStations()
    val locations = readTrafficCellLocations()

    // Pre-compute counts for all H3 cells referenced by any station's top-3
    val allClosestH3s = stations.flatMap { station ->
        locations.map { TrafficCellNearStation(station, it) }
            .sortedBy { it.distanceKm }.take(n)
            .map { it.trafficCell.h3 }
    }.toSet()
    val countsByH3 = readTrafficCellCounts(allClosestH3s)

    val outputFile = File("berlin-stations-bike-traffic.csv")
    val header = "station_name,lat,lon," +
            "cell1_distance_km,cell1_count," +
            "cell2_distance_km,cell2_count," +
            "cell3_distance_km,cell3_count"
    outputFile.printWriter().use { writer ->
        writer.println(header)
        for (station in stations) {
            val closest = locations.map { TrafficCellNearStation(station, it) }
                .sortedBy { it.distanceKm }.take(n)
            val row = buildString {
                append('"'); append(station.name); append('"')
                append(','); append("%.7f".format(station.location.lat))
                append(','); append("%.7f".format(station.location.lon))
                for (cell in closest) {
                    val count = countsByH3[cell.trafficCell.h3] ?: 0L
                    append(','); append("%.4f".format(cell.distanceKm))
                    append(','); append(count)
                }
            }
            writer.println(row)
        }
    }
    println("Written ${stations.size} stations to ${outputFile.path}")
}

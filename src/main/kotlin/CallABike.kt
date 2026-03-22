data class CallABikeStation(
    val id: String, // "ANI"
    val name: String,
    val location: GeoPoint,
    val mobilityHub: Boolean,
    val subwayStop: Boolean, // U-Bahn
    val commuterRailStop: Boolean, // S-Bahn
    val railwayStation: Boolean, // Regionnalbahn
    val intercityStation: Boolean, // Fernverkehr
)

fun readCallABikeStations(): List<CallABikeStation> {
    return java.io.File("call-a-bike/Areas_COL_BER_HH_20260317.csv")
        .readLines(Charsets.UTF_8)
        .drop(1) // skip header
        .map { line ->
            val parts = line.split(";")
            CallABikeStation(
                id = parts[0],
                name = parts[1],
                location = GeoPoint(lat = parts[6].toDouble(), lon = parts[7].toDouble()),
                mobilityHub = parts[9] == "1",
                subwayStop = parts[11] == "1",
                commuterRailStop = parts[10] == "1",
                railwayStation = parts[12] == "1",
                intercityStation = parts[13] == "1",
            )
        }
}

data class Nearby(
    val railStation: Station,
    val bikeStation: CallABikeStation,
) {
    val distanceKm: Double = haversineKm(railStation.location, bikeStation.location)
}

fun main() {
    val railwayStations = readStations()
    val callABikeStations = readCallABikeStations()

    for (station in railwayStations) {
        val nearby = callABikeStations
            .map { Nearby(station, it) }
            .filter { it.distanceKm <= 1.0 }
        if (nearby.isEmpty()) continue
        println(station.name)
        for (n in nearby) {
            val station = n.bikeStation
            val flags = buildList {
                if (station.mobilityHub) add("MobilityHub")
                if (station.commuterRailStop) add("S-Bahn")
                if (station.subwayStop) add("U-Bahn")
                if (station.railwayStation) add("Regionalbahn")
                if (station.intercityStation) add("Fernverkehr")
            }
            val flagStr = if (flags.isEmpty()) "" else " [${flags.joinToString(", ")}]"
            val dist = "%.2f km".format(n.distanceKm)
            println("  $dist - ${station.name}$flagStr")
        }
    }
}
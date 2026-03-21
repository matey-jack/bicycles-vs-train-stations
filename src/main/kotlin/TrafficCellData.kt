import java.io.File

fun readTrafficCellCounts(closestH3s: Set<String>? = null): MutableMap<String, Long> {
    // Sum counts from quelle-ziel-statistiken.json for closest locations (as org or dst)
    val countsByH3 = mutableMapOf<String, Long>()
    val statsNode = mapper.readTree(File("bewegunsdaten-berlin/quelle-ziel-statistiken.json"))
    for (stat in statsNode) {
        val orgH3 = stat["org_h3"].asText()
        val dstH3 = stat["dst_h3"].asText()
        val count = stat["count"].asLong()
        if (closestH3s == null || orgH3 in closestH3s) {
            countsByH3[orgH3] = (countsByH3[orgH3] ?: 0L) + count
            countsByH3[dstH3] = (countsByH3[dstH3] ?: 0L) + count
        }
    }
    return countsByH3
}

fun readTrafficCellLocations(): List<TrafficCell> {
    // Read all locations from quelle-ziel-zellen.json
    val zellenNode = mapper.readTree(File("bewegunsdaten-berlin/quelle-ziel-zellen.json"))
    val features = zellenNode["features"]

    val trafficCells =
        features.map { feature ->
            val h3 = feature["properties"]["h3"].asText()
            val coords = feature["geometry"]["coordinates"]
            val point = GeoPoint(lat = coords[1].asDouble(), lon = coords[0].asDouble())
            TrafficCell(h3, point)
        }
    return trafficCells
}

fun main() {
    val locations = readTrafficCellLocations()
    val counts = readTrafficCellCounts()
    val outputFile = File("berlin-all-cells-traffic.csv")
    val header = "id,lat,lon,count"
    outputFile.printWriter().use { writer ->
        writer.println(header)
        locations.forEach { cell ->
            val count = counts[cell.h3] ?: return@forEach
            val row = listOf(
                (cell.h3),
                ("%.7f".format(cell.location.lat)),
                ("%.7f".format(cell.location.lon)),
                count.toString(),
            ).joinToString(",")
            writer.println(row)
        }
    }
}
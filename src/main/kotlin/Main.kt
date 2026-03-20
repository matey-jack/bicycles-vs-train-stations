data class GeoPoint(
    val lat: Double,
    val lon: Double
)

fun main() {
    val berlinMainStationLoc: GeoPoint = () // read from "station-coordinates.csv"
    /* TODO:
    - read all locations from bewegunsdaten-berlin/quelle-ziel-zellen.json and store the N closest to berlinMainStationLoc. Keep the distances in memory.
    - sum all counts for those locations (both org and dst) from quelle-ziel-statistiken.json
    - print results: the N closest locations, distance from main station, and summed counts for each.
     */

}
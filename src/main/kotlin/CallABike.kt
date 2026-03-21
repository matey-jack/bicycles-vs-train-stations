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

fun main() {
    val railwayStations = readStations()
    /*
     TODO:
      - read "call-a-bike/Areas_COL_BER_HH_20260317.csv" into a List<CallABikeStation>
      - for each railway station, find all call-a-bike stations within 1 km; Print all railways stations which have call-a-bike stations near them, with the name and all boolean flags.
     */
}
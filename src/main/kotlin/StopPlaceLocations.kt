package ebuparser

import org.jdom2.Element
import org.jdom2.Namespace
import org.jdom2.input.SAXBuilder
import java.io.File

private val NS = Namespace.getNamespace("netex", "http://www.netex.org.uk/netex")

data class StopPlace(val name: String)

data class Location(val stopPlaceName: String, val longitude: Double, val latitude: Double)

fun Element.child(localName: String): Element? = getChild(localName, NS)

fun Element.children(localName: String): List<Element> = getChildren(localName, NS)

fun Element.allDescendants(localName: String): List<Element> {
    val result = mutableListOf<Element>()
    for (child in children) {
        if (child.name == localName) result.add(child)
        result.addAll(child.allDescendants(localName))
    }
    return result
}

fun main() {
    val xmlFile = File("station-data/2026-03-20T02_28_09.xml")
    val root = SAXBuilder().build(xmlFile).rootElement

    // PublicationDelivery > dataObjects > CompositeFrame > frames > SiteFrame > stopPlaces > StopPlace
    val stopPlacesEl = root
        .child("dataObjects")!!
        .child("CompositeFrame")!!
        .child("frames")!!
        .child("SiteFrame")!!
        .child("stopPlaces")!!

    val locations = mutableListOf<Location>()

    for (stopPlaceEl in stopPlacesEl.children("StopPlace")) {
        val name = stopPlaceEl.child("Name")?.textTrim ?: continue

        for (locationEl in stopPlaceEl.allDescendants("Location")) {
            val lon = locationEl.child("Longitude")?.textTrim?.toDoubleOrNull() ?: continue
            val lat = locationEl.child("Latitude")?.textTrim?.toDoubleOrNull() ?: continue
            locations.add(Location(name, lon, lat))
        }
    }

    fun writeCsv(file: File, rows: List<Location>) {
        file.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write("stop_place_name,longitude,latitude")
            writer.newLine()
            for (loc in rows) {
                val escapedName = loc.stopPlaceName.replace("\"", "\"\"")
                writer.write("\"$escapedName\",${loc.longitude},${loc.latitude}")
                writer.newLine()
            }
        }
    }

    val keys = stopPlacesEl.children("StopPlace")
        .flatMap { it.child("keyList")?.children("KeyValue") ?: emptyList() }
        .mapNotNull { it.child("Key")?.textTrim }
        .toSortedSet()
    println("Keys in StopPlace keyList:")
    keys.forEach { println("  $it") }

    val csvFile = File("station-data/stop-place-locations.csv")
    writeCsv(csvFile, locations)
    println("Wrote ${locations.size} locations to ${csvFile.path}")

    val berlinFirst = locations
        .filter { "Berlin" in it.stopPlaceName }
        .groupBy { it.stopPlaceName }
        .values
        .mapNotNull { it.firstOrNull() }
    val berlinCsvFile = File("station-data/stop-place-locations-berlin.csv")
    writeCsv(berlinCsvFile, berlinFirst)
    println("Wrote ${berlinFirst.size} Berlin locations to ${berlinCsvFile.path}")
}

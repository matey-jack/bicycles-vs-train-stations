package ebuparser

import org.jdom2.Element
import org.jdom2.Namespace
import org.jdom2.input.SAXBuilder
import java.io.File

/**
 * Parses station-data/station-data.xsd and prints a recursive element tree
 * starting from the top-level element PublicationDelivery.
 */
fun main() {
    val doc = SAXBuilder().build(File("station-data/station-data.xsd"))
    val schemaRoot = doc.rootElement
    val xs = schemaRoot.getNamespace("xs")

    // Build map: element name -> ordered list of child element names (from all ref= attributes)
    val childrenOf = mutableMapOf<String, List<String>>()
    for (el in schemaRoot.getChildren("element", xs)) {
        val name = el.getAttributeValue("name") ?: continue
        val refs = mutableListOf<String>()
        collectRefs(el, xs, refs)
        childrenOf[name] = refs
    }

    printTree("PublicationDelivery", childrenOf, "", mutableListOf())
}

/** Recursively collects all ref= attribute values from descendant xs:element nodes. */
private fun collectRefs(node: Element, xs: Namespace, result: MutableList<String>) {
    for (child in node.children) {
        val ref = child.getAttributeValue("ref")
        if (ref != null) {
            // refs look like "netex:ElementName" — strip namespace prefix
            val localName = ref.substringAfter(':')
            result += localName
        }
        collectRefs(child, xs, result)
    }
}

/**
 * Prints the element tree recursively.
 * [ancestors] tracks the current path to detect cycles and avoid infinite recursion.
 */
private fun printTree(
    name: String,
    childrenOf: Map<String, List<String>>,
    indent: String,
    ancestors: MutableList<String>,
) {
    val children = childrenOf[name]
    val marker = if (children.isNullOrEmpty()) "" else ""
    println("$indent$name$marker")

    if (name in ancestors) return // cycle guard (shouldn't happen in this XSD)

    if (children.isNullOrEmpty()) return

    ancestors += name
    for (child in children) {
        printTree(child, childrenOf, "$indent  ", ancestors)
    }
    ancestors.removeLast()
}

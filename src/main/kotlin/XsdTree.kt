package ebuparser

import org.jdom2.Element
import org.jdom2.Namespace
import org.jdom2.input.SAXBuilder
import java.io.File

/**
 * Parses station-data/station-data.xsd and writes a recursive element tree
 * to station-data/xsd-tree.tst, starting from the top-level element PublicationDelivery.
 * Elements that have already appeared earlier in the tree are marked with ** and not expanded.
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

    val lines = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    buildTree("PublicationDelivery", childrenOf, "", seen, lines)

    val output = File("station-data/xsd-tree.tst")
    output.writeText(lines.joinToString("\n") + "\n")
    println("Written to ${output.path}")
}

/** Recursively collects all ref= attribute values from descendant xs:element nodes. */
private fun collectRefs(node: Element, xs: Namespace, result: MutableList<String>) {
    for (child in node.children) {
        val ref = child.getAttributeValue("ref")
        if (ref != null) {
            result += ref.substringAfter(':')
        }
        collectRefs(child, xs, result)
    }
}

/**
 * Builds the tree lines recursively.
 * [seen] is a global set of elements already printed; a repeat gets ** and is not expanded further.
 */
private fun buildTree(
    name: String,
    childrenOf: Map<String, List<String>>,
    indent: String,
    seen: MutableSet<String>,
    lines: MutableList<String>,
) {
    if (name in seen) {
        lines += "$indent$name **"
        return
    }
    seen += name
    lines += "$indent$name"

    val children = childrenOf[name] ?: return
    for (child in children) {
        buildTree(child, childrenOf, "$indent  ", seen, lines)
    }
}

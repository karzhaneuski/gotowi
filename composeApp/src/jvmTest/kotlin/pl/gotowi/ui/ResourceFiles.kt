package pl.gotowi.ui

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Reads Compose string resources directly from the source tree (tests run in the module directory). */
internal object ResourceFiles {
    val root = File("src/commonMain/composeResources")
    val languages = mapOf("en" to File(root, "values/strings.xml"), "pl" to File(root, "values-pl/strings.xml"))

    /** key → text for `<string>`, and key → (quantity → text) for `<plurals>`. */
    data class Strings(
        val strings: Map<String, String>,
        val plurals: Map<String, Map<String, String>>,
    ) {
        val allTexts get() = strings.values + plurals.values.flatMap { it.values }
    }

    fun read(file: File): Strings {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val strings = document.elements("string").associate { it.getAttribute("name") to it.textContent }
        val plurals =
            document.elements("plurals").associate { plural ->
                plural.getAttribute("name") to
                    plural.elements("item").associate { it.getAttribute("quantity") to it.textContent }
            }
        return Strings(strings, plurals)
    }

    private fun org.w3c.dom.Document.elements(tag: String) = getElementsByTagName(tag).toList()

    private fun Element.elements(tag: String) = getElementsByTagName(tag).toList()

    private fun org.w3c.dom.NodeList.toList(): List<Element> = (0 until length).map { item(it) as Element }
}

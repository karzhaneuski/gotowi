package pl.gotowi.ui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Compose for Web draws text with its bundled default font, which lacks symbols such as ✓ and →
 * (they render as empty boxes). UI code and string resources may only use the non-ASCII characters
 * verified in the browser; anything else should be an icon.
 */
class WebGlyphTest {
    private val polish = "ąćęłńóśźżĄĆĘŁŃÓŚŹŻ"
    private val punctuation = "·’—…"
    private val verified = (polish + punctuation).toSet()

    private fun unsupported(text: String) = text.filter { it.code > 0x7F && it !in verified }

    @Test
    fun kotlinSourcesUseOnlyGlyphsTheWebFontRenders() {
        val offending =
            File("src/commonMain/kotlin")
                .walk()
                .filter { it.extension == "kt" }
                .flatMap { file ->
                    file.readLines().withIndex().mapNotNull { (index, line) ->
                        val code = line.trim()
                        val comment = code.startsWith("*") || code.startsWith("/*") || code.startsWith("//")
                        val bad = if (comment) "" else unsupported(code)
                        if (bad.isEmpty()) null else "${file.name}:${index + 1} '$bad'"
                    }
                }.toList()
        assertEquals(emptyList(), offending)
    }

    @Test
    fun stringResourcesUseOnlyGlyphsTheWebFontRenders() {
        val offending =
            ResourceFiles.languages.flatMap { (language, file) ->
                ResourceFiles.read(file).allTexts.mapNotNull { text ->
                    unsupported(text).ifEmpty { null }?.let { "$language: '$it' in \"$text\"" }
                }
            }
        assertEquals(emptyList(), offending)
    }
}

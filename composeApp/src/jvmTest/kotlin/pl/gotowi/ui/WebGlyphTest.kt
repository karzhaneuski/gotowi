package pl.gotowi.ui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Compose for Web draws text with its bundled default font, which lacks symbols such as ✓ and →
 * (they render as empty boxes). UI code may only use the non-ASCII characters verified in the browser;
 * anything else should be an icon.
 */
class WebGlyphTest {
    private val verified = "·’—…ąćęłńóśźżĄĆĘŁŃÓŚŹŻ".toSet()

    @Test
    fun uiStringsUseOnlyGlyphsTheWebFontRenders() {
        val offending =
            File("src/commonMain/kotlin")
                .walk()
                .filter { it.extension == "kt" }
                .flatMap { file ->
                    file.readLines().withIndex().mapNotNull { (index, line) ->
                        val code = line.trim()
                        if (code.startsWith("*") ||
                            code.startsWith("/*") ||
                            code.startsWith("//")
                        ) {
                            return@mapNotNull null
                        }
                        val unsupported = code.filter { it.code > 0x7F && it !in verified }
                        if (unsupported.isEmpty()) null else "${file.name}:${index + 1} '$unsupported'"
                    }
                }.toList()
        assertEquals(emptyList(), offending)
    }
}

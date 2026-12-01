package pl.gotowi.ui

import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getPluralString
import pl.gotowi.resources.Res
import pl.gotowi.resources.count_different
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StringResourcesTest {
    private val english = ResourceFiles.read(ResourceFiles.languages.getValue("en"))
    private val polish = ResourceFiles.read(ResourceFiles.languages.getValue("pl"))
    private val placeholder = Regex("""%\d+\$[sd]""")

    private fun placeholders(text: String) = placeholder.findAll(text).map { it.value }.toSet()

    @Test
    fun everyKeyExistsInBothLanguages() {
        assertEquals(english.strings.keys.sorted(), polish.strings.keys.sorted())
        assertEquals(english.plurals.keys.sorted(), polish.plurals.keys.sorted())
    }

    @Test
    fun pluralsDefineEveryCategoryTheLanguageUses() {
        english.plurals.forEach { (key, items) -> assertEquals(setOf("one", "other"), items.keys, key) }
        polish.plurals.forEach { (key, items) -> assertEquals(setOf("one", "few", "many", "other"), items.keys, key) }
    }

    @Test
    fun translationsKeepTheSamePlaceholders() {
        for ((key, text) in english.strings) {
            assertEquals(placeholders(text), placeholders(polish.strings.getValue(key)), key)
        }
        for ((key, items) in english.plurals) {
            for ((quantity, translation) in polish.plurals.getValue(key)) {
                val source = items[quantity] ?: items.getValue("other")
                assertEquals(placeholders(source), placeholders(translation), "$key/$quantity")
            }
        }
    }

    @Test
    fun polishCountsSelectTheCorrectFormAtIntegerBoundaries() =
        runTest {
            val original = Locale.getDefault()
            try {
                applyResourceLanguage("pl")
                val expected =
                    mapOf(
                        1 to "różna odpowiedź",
                        2 to "różne odpowiedzi",
                        22 to "różne odpowiedzi",
                        0 to "różnych odpowiedzi",
                        5 to "różnych odpowiedzi",
                        12 to "różnych odpowiedzi",
                        14 to "różnych odpowiedzi",
                        21 to "różnych odpowiedzi",
                    )
                for ((count, form) in expected) {
                    assertEquals("$count $form", getPluralString(Res.plurals.count_different, count, count))
                }
            } finally {
                Locale.setDefault(original)
            }
        }

    @Test
    fun noTextIsBlank() {
        assertTrue((english.allTexts + polish.allTexts).none { it.isBlank() })
    }
}

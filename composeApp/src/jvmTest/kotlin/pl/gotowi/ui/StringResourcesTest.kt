package pl.gotowi.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StringResourcesTest {
    private val english = ResourceFiles.read(ResourceFiles.languages.getValue("en"))
    private val polish = ResourceFiles.read(ResourceFiles.languages.getValue("pl"))
    private val placeholder = Regex("""%\d+\$[sd]""")

    private fun placeholders(texts: Collection<String>) =
        texts
            .flatMap {
                placeholder.findAll(it).map { m -> m.value }
            }.toSet()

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
            assertEquals(placeholders(listOf(text)), placeholders(listOf(polish.strings.getValue(key))), key)
        }
        for ((key, items) in english.plurals) {
            assertEquals(placeholders(items.values), placeholders(polish.plurals.getValue(key).values), key)
        }
    }

    @Test
    fun noTextIsBlank() {
        assertTrue((english.allTexts + polish.allTexts).none { it.isBlank() })
    }
}

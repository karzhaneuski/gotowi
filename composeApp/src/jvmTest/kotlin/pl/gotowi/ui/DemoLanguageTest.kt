package pl.gotowi.ui

import kotlinx.coroutines.test.runTest
import pl.gotowi.ui.onboarding.localizedDemoText
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class DemoLanguageTest {
    @Test
    fun demoUsesTheChosenResourcesBeforeTheUiRecomposes() =
        runTest {
            val original = Locale.getDefault()
            try {
                Locale.setDefault(Locale.ENGLISH)
                val polish = localizedDemoText("pl")
                assertEquals(
                    listOf("Brama parku", "Ciocia Ewa", "Woda pitna"),
                    listOf(polish.gate, polish.aunt, polish.water),
                )
                val english = localizedDemoText("en")
                assertEquals(
                    listOf("Park gate", "Aunt Ewa", "Drinking water"),
                    listOf(english.gate, english.aunt, english.water),
                )
            } finally {
                Locale.setDefault(original)
            }
        }
}

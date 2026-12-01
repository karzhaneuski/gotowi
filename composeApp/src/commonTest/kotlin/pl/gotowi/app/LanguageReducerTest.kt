package pl.gotowi.app

import kotlin.test.Test
import kotlin.test.assertEquals

class LanguageReducerTest {
    @Test
    fun restoreAcceptsOnlySavedChoicesAndEmitsNoWrite() {
        for (tag in listOf("en", "pl", null)) {
            assertEquals(Reduction<String?, SaveLanguage>(tag), reduceLanguage(null, LanguageIntent.Restore(tag)))
        }
        assertEquals(Reduction<String?, SaveLanguage>(null), reduceLanguage(null, LanguageIntent.Restore("unknown")))
    }

    @Test
    fun choosingALanguagePersistsItAndReseedsOnlyAnActiveDemo() {
        assertEquals(
            Reduction<String?, SaveLanguage>("en", SaveLanguage("en", reseedDemo = false)),
            reduceLanguage(null, LanguageIntent.Choose("en", demoActive = false)),
        )
        assertEquals(
            Reduction<String?, SaveLanguage>("pl", SaveLanguage("pl", reseedDemo = true)),
            reduceLanguage("en", LanguageIntent.Choose("pl", demoActive = true)),
        )
    }

    @Test
    fun repeatAndInvalidChoicesHaveNoEffect() {
        for (tag in listOf("pl", "unknown")) {
            assertEquals(
                Reduction<String?, SaveLanguage>("pl"),
                reduceLanguage("pl", LanguageIntent.Choose(tag, demoActive = true)),
            )
        }
    }
}

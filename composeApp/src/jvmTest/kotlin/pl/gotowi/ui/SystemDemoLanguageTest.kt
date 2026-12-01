package pl.gotowi.ui

import kotlinx.coroutines.test.runTest
import pl.gotowi.app.AppContainer
import pl.gotowi.app.AppStores
import pl.gotowi.data.storage.InMemoryTextStore
import pl.gotowi.data.storage.JsonPlanStorage
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SystemDemoLanguageTest {
    @Test
    fun followsEffectiveResourceLanguageAcrossRestartsWithoutSavingAPreference() =
        runTest {
            val household = InMemoryTextStore()
            val demo = InMemoryTextStore()
            val preference = InMemoryTextStore()
            val services = AppContainer(JsonPlanStorage(household), JsonPlanStorage(demo), preference)
            val original = Locale.getDefault()
            try {
                Locale.setDefault(Locale.forLanguageTag("pl-PL"))
                val polish = AppStores(services, this)
                polish.session.open(true)
                assertEquals(
                    "Brama parku",
                    polish.session.plan.places
                        .first()
                        .name,
                )

                Locale.setDefault(Locale.GERMAN)
                val fallback = AppStores(services, this)
                fallback.session.open(true)
                assertEquals(
                    "Park gate",
                    fallback.session.plan.places
                        .first()
                        .name,
                )
                assertEquals(Locale.GERMAN, Locale.getDefault())
                val edited = fallback.session.plan.copy(supplies = emptyList())
                fallback.session.save(edited) {}

                Locale.setDefault(Locale.ENGLISH)
                val english = AppStores(services, this)
                english.session.open(true)
                assertEquals(edited, english.session.plan)
                assertNull(preference.read())
                assertNull(household.read())
            } finally {
                Locale.setDefault(original)
            }
        }
}

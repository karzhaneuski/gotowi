@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package pl.gotowi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale
import kotlinx.browser.document

/** Read by the browser locale overrides in index.html, which Compose resources consult. */
private fun setCustomLocale(tag: String?): Unit = js("{ window.__customLocale = tag; }")

internal actual fun applyResourceLanguage(tag: String) = setCustomLocale(tag)

actual object LocalAppLocale {
    private val locale = staticCompositionLocalOf { Locale.current.toLanguageTag() }

    actual val current: String
        @Composable get() = locale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        setCustomLocale(value)
        val active = Locale.current
        val pageLanguage = if (active.language == "pl") "pl" else "en"
        SideEffect { document.documentElement?.setAttribute("lang", pageLanguage) }
        return locale.provides(active.toLanguageTag())
    }
}

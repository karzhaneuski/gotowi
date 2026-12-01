package pl.gotowi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.text.intl.Locale

/**
 * Overrides the locale used by Compose resources. `null` follows the system locale.
 * Wrap the UI in `key(tag)` so every string is resolved again after a switch.
 */
expect object LocalAppLocale {
    val current: String
        @Composable get

    @Composable
    infix fun provides(value: String?): ProvidedValue<*>
}

/** The resource language selected by the UI, including its English fallback. */
internal fun currentUiLanguage(): String = if (Locale.current.language == "pl") "pl" else "en"

/** Apply an explicit choice before non-composable resource reads, including demo seeding. */
internal expect fun applyResourceLanguage(tag: String)

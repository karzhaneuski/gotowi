package pl.gotowi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue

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

/** Apply an explicit choice before non-composable resource reads, including demo seeding. */
internal expect fun applyResourceLanguage(tag: String)

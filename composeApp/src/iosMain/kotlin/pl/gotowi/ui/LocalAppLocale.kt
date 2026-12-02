package pl.gotowi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

private const val APPLE_LANGUAGES = "AppleLanguages"

internal actual fun applyResourceLanguage(tag: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(tag), forKey = APPLE_LANGUAGES)
}

actual object LocalAppLocale {
    private val locale = staticCompositionLocalOf { NSLocale.preferredLanguages.first() as String }

    actual val current: String
        @Composable get() = locale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        if (value == null) {
            NSUserDefaults.standardUserDefaults.removeObjectForKey(APPLE_LANGUAGES)
        } else {
            applyResourceLanguage(value)
        }
        return locale.provides(value ?: NSLocale.preferredLanguages.first() as String)
    }
}

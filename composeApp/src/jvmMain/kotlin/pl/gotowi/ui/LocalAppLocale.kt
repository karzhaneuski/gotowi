package pl.gotowi.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

actual object LocalAppLocale {
    private var systemDefault: Locale? = null
    private val locale = staticCompositionLocalOf { Locale.getDefault().toLanguageTag() }

    actual val current: String
        @Composable get() = locale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val system = systemDefault ?: Locale.getDefault().also { systemDefault = it }
        val next = value?.let(Locale::forLanguageTag) ?: system
        Locale.setDefault(next)
        return locale.provides(next.toLanguageTag())
    }
}

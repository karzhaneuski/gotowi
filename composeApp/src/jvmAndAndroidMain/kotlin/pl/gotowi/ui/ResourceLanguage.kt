package pl.gotowi.ui

import java.util.Locale

internal actual fun applyResourceLanguage(tag: String) {
    Locale.setDefault(Locale.forLanguageTag(tag))
}

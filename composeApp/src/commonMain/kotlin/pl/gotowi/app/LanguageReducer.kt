package pl.gotowi.app

sealed interface LanguageIntent {
    data class Restore(
        val stored: String?,
    ) : LanguageIntent

    data class Choose(
        val tag: String,
        val demoActive: Boolean,
    ) : LanguageIntent
}

data class SaveLanguage(
    val tag: String,
    val reseedDemo: Boolean,
)

private val supportedTags = setOf("en", "pl")

/** A missing or unrecognized preference leaves resource selection to the system. */
fun reduceLanguage(
    current: String?,
    intent: LanguageIntent,
): Reduction<String?, SaveLanguage> =
    when (intent) {
        is LanguageIntent.Restore -> Reduction(intent.stored?.takeIf { it in supportedTags })
        is LanguageIntent.Choose ->
            if (intent.tag == current || intent.tag !in supportedTags) {
                Reduction(current)
            } else {
                Reduction(intent.tag, SaveLanguage(intent.tag, intent.demoActive))
            }
    }

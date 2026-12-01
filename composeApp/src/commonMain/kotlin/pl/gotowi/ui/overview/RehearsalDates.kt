package pl.gotowi.ui.overview

import pl.gotowi.domain.model.Timestamp
import pl.gotowi.domain.readiness.ReadinessWeights
import kotlin.time.Duration.Companion.days
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

internal data class RehearsalDates(
    val last: String,
    val next: String,
)

/** UTC calendar dates keep a printed card consistent with the scorer's elapsed-day clock. */
@OptIn(ExperimentalTime::class)
internal fun rehearsalDates(timestamp: Timestamp): RehearsalDates {
    val last = Instant.fromEpochMilliseconds(timestamp.epochMillis)
    val next = last + ReadinessWeights.FRESH_DAYS.days
    return RehearsalDates(last.toString().substringBefore('T'), next.toString().substringBefore('T'))
}

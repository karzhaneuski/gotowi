package pl.gotowi.domain.model

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/**
 * A point in time as milliseconds since the Unix epoch (UTC).
 *
 * Kept as a tiny value class so the domain needs no date-time dependency;
 * the readiness score only needs whole days between two instants.
 */
@Serializable
@JvmInline
value class Timestamp(
    val epochMillis: Long,
) : Comparable<Timestamp> {
    override fun compareTo(other: Timestamp): Int = epochMillis.compareTo(other.epochMillis)

    /** Whole days elapsed from this instant to [later]; never negative. */
    fun daysUntil(later: Timestamp): Long = ((later.epochMillis - epochMillis) / MILLIS_PER_DAY).coerceAtLeast(0)

    private companion object {
        const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000
    }
}

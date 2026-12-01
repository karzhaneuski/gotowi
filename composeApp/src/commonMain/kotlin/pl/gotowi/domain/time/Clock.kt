package pl.gotowi.domain.time

import pl.gotowi.domain.model.Timestamp
import kotlin.time.ExperimentalTime
import kotlin.time.Clock as KotlinClock

/** Source of the current time; injected so that time-dependent logic stays testable. */
fun interface Clock {
    fun now(): Timestamp

    companion object {
        /** The real wall clock. */
        @OptIn(ExperimentalTime::class)
        val System: Clock = Clock { Timestamp(KotlinClock.System.now().toEpochMilliseconds()) }
    }
}

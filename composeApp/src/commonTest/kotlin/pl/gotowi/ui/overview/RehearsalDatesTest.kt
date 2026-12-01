package pl.gotowi.ui.overview

import pl.gotowi.domain.model.Timestamp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class RehearsalDatesTest {
    @OptIn(ExperimentalTime::class)
    @Test
    fun cardUsesCalendarDatesAcrossLeapDayAndTheNewYear() {
        fun dates(iso: String) = rehearsalDates(Timestamp(Instant.parse(iso).toEpochMilliseconds()))
        assertEquals(RehearsalDates("2024-01-30", "2024-02-29"), dates("2024-01-30T23:59:59Z"))
        assertEquals(RehearsalDates("2026-12-30", "2027-01-29"), dates("2026-12-30T00:00:00Z"))
    }
}

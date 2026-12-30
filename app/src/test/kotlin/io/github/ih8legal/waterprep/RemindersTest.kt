package io.github.ih8legal.waterprep

import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RemindersTest {
    private fun next(now: String, minute: Int) = Reminders.next(ZonedDateTime.parse(now), minute).toString()

    @Test fun `it comes today if the time is still ahead, and tomorrow otherwise`() {
        assertEquals("2026-12-29T19:00-08:00[America/Los_Angeles]", next("2026-12-29T18:59:59-08:00[America/Los_Angeles]", 19 * 60))
        assertEquals("2026-12-30T19:00-08:00[America/Los_Angeles]", next("2026-12-29T19:00:00-08:00[America/Los_Angeles]", 19 * 60))
        assertEquals("2027-01-01T00:00-08:00[America/Los_Angeles]", next("2026-12-31T23:59:00-08:00[America/Los_Angeles]", 0))
    }

    @Test fun `it stays at the same time on the clock when daylight saving time starts`() {
        assertEquals("2027-03-14T07:30-07:00[America/Los_Angeles]", next("2027-03-13T07:30:00-08:00[America/Los_Angeles]", 7 * 60 + 30))
    }
}

package com.example.ephemeralpad.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class NoteTest {

    private val createdAt = 1_000_000L
    private val sixHoursMs = TimeUnit.HOURS.toMillis(6)
    private val note = Note(
        id = 1L,
        content = "Gate code #4821",
        createdAt = createdAt,
        expiresAt = createdAt + sixHoursMs
    )

    @Test
    fun `remainingHours and remainingMinutes compute exact countdown mid-lifecycle`() {
        val elapsed = TimeUnit.HOURS.toMillis(2) + TimeUnit.MINUTES.toMillis(15)
        val now = createdAt + elapsed

        assertEquals(3L, note.remainingHours(now))
        assertEquals(45L, note.remainingMinutes(now))
    }

    @Test
    fun `remainingHours and remainingMinutes clamp to zero after expiration`() {
        val afterExpiry = note.expiresAt + TimeUnit.MINUTES.toMillis(10)

        assertEquals(0L, note.remainingHours(afterExpiry))
        assertEquals(0L, note.remainingMinutes(afterExpiry))
    }

    @Test
    fun `progressFraction returns 1 at creation, 0_5 at midpoint, and 0 at expiration`() {
        assertEquals(1.0f, note.progressFraction(createdAt), 0.001f)
        assertEquals(0.5f, note.progressFraction(createdAt + (sixHoursMs / 2)), 0.001f)
        assertEquals(0.0f, note.progressFraction(note.expiresAt), 0.001f)
    }

    @Test
    fun `progressFraction clamps safely outside createdAt to expiresAt bounds`() {
        assertEquals(1.0f, note.progressFraction(createdAt - 5_000L), 0.001f)
        assertEquals(0.0f, note.progressFraction(note.expiresAt + 5_000L), 0.001f)
    }
}

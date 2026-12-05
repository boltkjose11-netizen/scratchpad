package com.example.ephemeralpad.domain.model

import java.util.concurrent.TimeUnit

data class Note(
    val id: Long = 0,
    val content: String,
    val createdAt: Long,
    val expiresAt: Long
) {
    fun remainingHours(now: Long = System.currentTimeMillis()): Long {
        val diff = (expiresAt - now).coerceAtLeast(0L)
        return TimeUnit.MILLISECONDS.toHours(diff)
    }

    fun remainingMinutes(now: Long = System.currentTimeMillis()): Long {
        val diff = (expiresAt - now).coerceAtLeast(0L)
        return TimeUnit.MILLISECONDS.toMinutes(diff) % 60
    }

    fun progressFraction(now: Long = System.currentTimeMillis()): Float {
        val total = (expiresAt - createdAt).coerceAtLeast(1L)
        val remaining = (expiresAt - now).coerceIn(0L, total)
        return remaining.toFloat() / total.toFloat()
    }
}

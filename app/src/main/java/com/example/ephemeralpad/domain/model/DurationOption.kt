package com.example.ephemeralpad.domain.model

import java.util.concurrent.TimeUnit

enum class DurationOption(
    val label: String,
    val ttlMillis: Long
) {
    ONE_HOUR("1h", TimeUnit.HOURS.toMillis(1)),
    SIX_HOURS("6h", TimeUnit.HOURS.toMillis(6)),
    TWENTY_FOUR_HOURS("24h", TimeUnit.HOURS.toMillis(24))
}

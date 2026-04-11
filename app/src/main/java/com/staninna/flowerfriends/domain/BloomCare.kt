package com.staninna.flowerfriends.domain

import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.RelationshipMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val LocalDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

data class IntervalParts(
    val everyYears: Int,
    val everyMonths: Int,
    val everyWeeks: Int,
    val everyDays: Int,
)

object BloomCare {
    enum class CareBand(val label: String) {
        THRIVING("thriving"),
        STEADY("steady"),
        DRY("dry"),
        NEEDS_CARE("needs care"),
    }

    fun localDateKey(date: LocalDate): String = date.format(LocalDateFormatter)

    fun parseLocalDateKey(value: String?): LocalDate? {
        if (value.isNullOrBlank()) return null
        return runCatching { LocalDate.parse(value, LocalDateFormatter) }.getOrNull()
    }

    fun todayKey(): String = localDateKey(LocalDate.now())

    fun diffCalendarDays(fromKey: String?, toDate: LocalDate): Long {
        val from = parseLocalDateKey(fromKey) ?: return 0
        return max(0, ChronoUnit.DAYS.between(from, toDate))
    }

    fun startOfCalendarWeekKey(date: LocalDate): String {
        val monday = date.with(DayOfWeek.MONDAY)
        return localDateKey(monday)
    }

    fun isWaterAlreadyLoggedThisWeek(lastWaterWeekStartKey: String?, date: LocalDate): Boolean {
        return lastWaterWeekStartKey != null && lastWaterWeekStartKey == startOfCalendarWeekKey(date)
    }

    fun clampHealth(value: Double): Double = min(100.0, max(0.0, value))

    fun careBand(health: Double): CareBand = when {
        health < 25.0 -> CareBand.NEEDS_CARE
        health < 50.0 -> CareBand.DRY
        health < 75.0 -> CareBand.STEADY
        else -> CareBand.THRIVING
    }

    private fun scaledCadence(cadence: Int, multiplier: Double): Int {
        return max(1, (cadence * multiplier).roundToInt())
    }

    private fun recencyScore(daysSince: Long?, cadence: Int): Double {
        val days = daysSince ?: return 18.0
        val ratio = days.toDouble() / max(1, cadence)
        return when {
            ratio <= 0.75 -> lerp(100.0, 78.0, ratio / 0.75)
            ratio <= 1.15 -> lerp(78.0, 58.0, (ratio - 0.75) / 0.4)
            ratio <= 1.75 -> lerp(58.0, 32.0, (ratio - 1.15) / 0.6)
            ratio <= 3.0 -> lerp(32.0, 6.0, (ratio - 1.75) / 1.25)
            else -> 4.0
        }
    }

    private fun lerp(start: Double, end: Double, fraction: Double): Double {
        return start + (end - start) * fraction.coerceIn(0.0, 1.0)
    }

    private fun derivedHealth(bloom: Bloom, at: LocalDate): Double {
        val cadence = max(1, bloom.seeEveryDays)
        val daysSinceChat = bloom.lastChattedAt?.let { diffCalendarDays(it, at) }
        val daysSinceMeet = bloom.lastInPersonAt?.let { diffCalendarDays(it, at) }

        val remoteScore = recencyScore(daysSinceChat, cadence)
        val nearbyRemoteScore = recencyScore(daysSinceChat, scaledCadence(cadence, 0.65)) * 0.82
        val onlineRemoteScore = recencyScore(daysSinceChat, scaledCadence(cadence, 1.1))
        val inPersonScore = recencyScore(daysSinceMeet, cadence)
        val longDistanceMeetScore = recencyScore(daysSinceMeet, scaledCadence(cadence, 2.0)) * 0.72
        val onlineMeetScore = recencyScore(daysSinceMeet, scaledCadence(cadence, 2.0)) * 0.6

        val score = when (bloom.relationshipMode) {
            RelationshipMode.NEARBY -> max(inPersonScore, nearbyRemoteScore)
            RelationshipMode.LONG_DISTANCE -> max(remoteScore, longDistanceMeetScore)
            RelationshipMode.ONLINE -> max(onlineRemoteScore, onlineMeetScore)
            RelationshipMode.MIXED -> max(remoteScore * 0.95, inPersonScore * 0.95)
        }

        return clampHealth(score)
    }

    fun reconcile(bloom: Bloom, at: LocalDate): Bloom {
        return bloom.copy(
            health = derivedHealth(bloom, at),
            healthUpdatedAt = localDateKey(at),
        )
    }

    fun waterThisWeek(bloom: Bloom, at: LocalDate): Bloom {
        val dayKey = localDateKey(at)
        return bloom.copy(
            health = derivedHealth(bloom.copy(lastChattedAt = dayKey), at),
            healthUpdatedAt = dayKey,
            lastChattedAt = dayKey,
            lastWaterWeekStartKey = startOfCalendarWeekKey(at),
        )
    }

    fun completeFertilize(bloom: Bloom, at: LocalDate): Bloom {
        val dayKey = localDateKey(at)
        return bloom.copy(
            health = derivedHealth(
                bloom.copy(
                    lastInPersonAt = dayKey,
                    plannedDate = null,
                    planNote = "",
                ),
                at,
            ),
            healthUpdatedAt = dayKey,
            lastInPersonAt = dayKey,
            plannedDate = null,
            planNote = "",
        )
    }

    fun intervalTotalDays(parts: IntervalParts): Int {
        return parts.everyDays + parts.everyYears * 365 + parts.everyWeeks * 7 + parts.everyMonths * 30
    }

    fun seeEveryDaysToYmw(totalDays: Int): IntervalParts {
        var days = max(1, totalDays)
        val years = min(20, days / 365)
        days -= years * 365
        val months = min(12, days / 30)
        days -= months * 30
        val weeks = min(52, days / 7)
        days -= weeks * 7
        return IntervalParts(
            everyYears = years,
            everyMonths = months,
            everyWeeks = weeks,
            everyDays = days,
        )
    }

    fun waterPointsThisWeek(): Int = 0
}

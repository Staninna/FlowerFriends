package com.staninna.flowerfriends.domain

import com.staninna.flowerfriends.domain.model.Bloom
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private val LocalDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
private const val HealthDecayPerInterval = 25.0
private const val WaterThisWeekPoints = 5.0

data class IntervalParts(
    val everyYears: Int,
    val everyMonths: Int,
    val everyWeeks: Int,
    val everyDays: Int,
)

object BloomCare {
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

    fun healthAfterDecay(
        health: Double,
        healthUpdatedAt: String,
        seeEveryDays: Int,
        at: LocalDate,
    ): Pair<Double, String> {
        val days = diffCalendarDays(healthUpdatedAt, at)
        if (days <= 0) return clampHealth(health) to healthUpdatedAt

        val interval = max(1, seeEveryDays)
        val lost = days * (HealthDecayPerInterval / interval)
        return clampHealth(health - lost) to localDateKey(at)
    }

    fun reconcile(bloom: Bloom, at: LocalDate): Bloom {
        val (health, updatedAt) = healthAfterDecay(
            health = bloom.health,
            healthUpdatedAt = bloom.healthUpdatedAt,
            seeEveryDays = bloom.seeEveryDays,
            at = at,
        )
        return bloom.copy(
            health = health,
            healthUpdatedAt = updatedAt,
        )
    }

    fun waterThisWeek(bloom: Bloom, at: LocalDate): Bloom {
        if (isWaterAlreadyLoggedThisWeek(bloom.lastWaterWeekStartKey, at)) return bloom

        val dayKey = localDateKey(at)
        val reconciled = reconcile(bloom, at)
        return reconciled.copy(
            health = clampHealth(reconciled.health + WaterThisWeekPoints),
            healthUpdatedAt = dayKey,
            lastChattedAt = dayKey,
            lastWaterWeekStartKey = startOfCalendarWeekKey(at),
        )
    }

    fun fertilizeBoost(lastInPersonAt: String?, seeEveryDays: Int, at: LocalDate): Double {
        val interval = max(1, seeEveryDays)
        val daysSince = diffCalendarDays(lastInPersonAt, at).toDouble()
        val extra = min(38.0, floor((daysSince / interval) * 14.0))
        return 16.0 + extra
    }

    fun completeFertilize(bloom: Bloom, at: LocalDate): Bloom {
        val dayKey = localDateKey(at)
        val reconciled = reconcile(bloom, at)
        return reconciled.copy(
            health = clampHealth(
                reconciled.health + fertilizeBoost(bloom.lastInPersonAt, bloom.seeEveryDays, at),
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

    fun waterPointsThisWeek(): Int = WaterThisWeekPoints.toInt()
}

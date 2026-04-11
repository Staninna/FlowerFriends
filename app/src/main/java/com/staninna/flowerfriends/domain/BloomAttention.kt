package com.staninna.flowerfriends.domain

import com.staninna.flowerfriends.domain.model.Bloom
import java.time.LocalDate

object BloomAttention {
    fun bloomsNeedingCare(
        blooms: List<Bloom>,
        today: LocalDate,
    ): List<Bloom> = blooms.filter { shouldPromptForCare(it, today) }

    fun shouldPromptForCare(
        bloom: Bloom,
        today: LocalDate,
    ): Boolean {
        val snoozedUntil = BloomCare.parseLocalDateKey(bloom.snoozedUntil)
        if (snoozedUntil != null && snoozedUntil.isAfter(today)) return false

        val planTomorrow = bloom.plannedDate == BloomCare.localDateKey(today.plusDays(1))
        return isOverdue(bloom) || planTomorrow
    }

    fun isOverdue(bloom: Bloom): Boolean {
        return BloomCare.careBand(bloom.health) == BloomCare.CareBand.NEEDS_CARE
    }

    fun isPlannedSoon(
        bloom: Bloom,
        today: LocalDate,
    ): Boolean {
        val planned = BloomCare.parseLocalDateKey(bloom.plannedDate) ?: return false
        return !planned.isBefore(today) && !planned.isAfter(today.plusDays(2))
    }

    fun shouldShowInInbox(
        bloom: Bloom,
        today: LocalDate,
    ): Boolean {
        val planned = BloomCare.parseLocalDateKey(bloom.plannedDate)
        return isOverdue(bloom) || (planned != null && !planned.isAfter(today.plusDays(1)))
    }
}

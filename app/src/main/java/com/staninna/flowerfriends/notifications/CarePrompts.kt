package com.staninna.flowerfriends.notifications

import com.staninna.flowerfriends.calllog.RecentCallSuggestion
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import java.time.LocalDate

internal fun bloomsNeedingCare(
    blooms: List<Bloom>,
    today: LocalDate,
): List<Bloom> = blooms.filter { shouldPromptForCare(it, today) }

internal fun shouldPromptForCare(
    bloom: Bloom,
    today: LocalDate,
): Boolean {
    val snoozedUntil = BloomCare.parseLocalDateKey(bloom.snoozedUntil)
    if (snoozedUntil != null && snoozedUntil.isAfter(today)) return false

    val planTomorrow = bloom.plannedDate == BloomCare.localDateKey(today.plusDays(1))
    return BloomCare.careBand(bloom.health) == BloomCare.CareBand.NEEDS_CARE || planTomorrow
}

internal data class CareNotificationCopy(
    val title: String,
    val body: String,
    val actionLabel: String,
    val actionBloomId: Long,
    val actionKind: CareActionKind,
)

internal enum class CareActionKind {
    LOG_CHECK_IN,
    COUNT_CALL,
}

internal fun buildCareNotificationCopy(
    blooms: List<Bloom>,
    callSuggestion: RecentCallSuggestion?,
): CareNotificationCopy? {
    val primary = blooms.firstOrNull()
    if (primary == null && callSuggestion == null) return null

    return if (callSuggestion != null) {
        CareNotificationCopy(
            title = "Recent call with ${callSuggestion.bloomName}",
            body = "Seen in call log ${callSuggestion.relativeLabel}. Count it as check-in?",
            actionLabel = "Count call",
            actionBloomId = callSuggestion.bloomId,
            actionKind = CareActionKind.COUNT_CALL,
        )
    } else {
        CareNotificationCopy(
            title = if (blooms.size == 1) "${primary!!.name} needs a little care" else "${blooms.size} blooms need care",
            body = blooms.joinToString(separator = " • ") { bloom ->
                bloom.nickname?.takeIf { it.isNotBlank() } ?: bloom.name
            },
            actionLabel = "Logged check-in",
            actionBloomId = primary!!.id,
            actionKind = CareActionKind.LOG_CHECK_IN,
        )
    }
}

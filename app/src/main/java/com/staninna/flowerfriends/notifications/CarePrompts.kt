package com.staninna.flowerfriends.notifications

import com.staninna.flowerfriends.calllog.RecentCallSuggestion
import com.staninna.flowerfriends.domain.model.Bloom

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
            body = blooms.joinToString(separator = " • ") { bloom -> bloom.name },
            actionLabel = "Logged check-in",
            actionBloomId = primary!!.id,
            actionKind = CareActionKind.LOG_CHECK_IN,
        )
    }
}

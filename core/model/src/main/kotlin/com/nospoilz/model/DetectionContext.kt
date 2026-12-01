package com.nospoilz.model

import kotlinx.serialization.Serializable

@Serializable
data class DetectionContext(
    val watchItems: List<WatchItem>,
    val lexicon: Lexicon,
    val sensitivityOverrides: Map<Long, Sensitivity> = emptyMap(),
    val aiBudget: AiBudget = AiBudget(),
    val userFeedback: UserFeedback = UserFeedback()
)

@Serializable
data class AiBudget(
    val callsPerMinute: Int = 10,
    val callsPerDay: Int = 100,
    val usedThisMinute: Int = 0,
    val usedToday: Int = 0,
    val lastMinuteReset: Long = System.currentTimeMillis(),
    val lastDayReset: Long = System.currentTimeMillis()
) {
    fun canMakeCall(): Boolean {
        val now = System.currentTimeMillis()
        val minuteElapsed = now - lastMinuteReset >= 60_000
        val dayElapsed = now - lastDayReset >= 86_400_000
        val effectiveUsedMinute = if (minuteElapsed) 0 else usedThisMinute
        val effectiveUsedDay = if (dayElapsed) 0 else usedToday
        return effectiveUsedMinute < callsPerMinute && effectiveUsedDay < callsPerDay
    }

    fun recordCall(): AiBudget {
        val now = System.currentTimeMillis()
        val minuteElapsed = now - lastMinuteReset >= 60_000
        val dayElapsed = now - lastDayReset >= 86_400_000
        return copy(
            usedThisMinute = if (minuteElapsed) 1 else usedThisMinute + 1,
            usedToday = if (dayElapsed) 1 else usedToday + 1,
            lastMinuteReset = if (minuteElapsed) now else lastMinuteReset,
            lastDayReset = if (dayElapsed) now else lastDayReset
        )
    }
}

@Serializable
data class UserFeedback(
    val notASpoilerPostKeys: Set<PostKey> = emptySet(),
    val revealedPostKeys: Set<PostKey> = emptySet(),
    val thresholdAdjustments: Map<Long, Float> = emptyMap() // watchItemId -> adjustment
) {
    fun withNotASpoiler(key: PostKey): UserFeedback =
        copy(notASpoilerPostKeys = notASpoilerPostKeys + key)

    fun withRevealed(key: PostKey): UserFeedback =
        copy(revealedPostKeys = revealedPostKeys + key)

    fun withThresholdAdjustment(watchItemId: Long, adjustment: Float): UserFeedback =
        copy(thresholdAdjustments = thresholdAdjustments + (watchItemId to adjustment))
}
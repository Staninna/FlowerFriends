package com.staninna.flowerfriends

import com.staninna.flowerfriends.domain.BloomAttention
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.RelationshipMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {
    @Test
    fun `prompt includes overdue bloom`() {
        val bloom = testBloom(health = 20.0)

        assertTrue(BloomAttention.shouldPromptForCare(bloom, LocalDate.of(2026, 4, 11)))
    }

    @Test
    fun `prompt excludes snoozed bloom until snooze expires`() {
        val bloom = testBloom(
            health = 20.0,
            snoozedUntil = "2026-04-13",
        )

        assertFalse(BloomAttention.shouldPromptForCare(bloom, LocalDate.of(2026, 4, 11)))
        assertTrue(BloomAttention.shouldPromptForCare(bloom, LocalDate.of(2026, 4, 13)))
    }

    @Test
    fun `inbox includes bloom with plan due tomorrow`() {
        val bloom = testBloom(
            health = 80.0,
            plannedDate = "2026-04-12",
        )

        assertTrue(BloomAttention.shouldShowInInbox(bloom, LocalDate.of(2026, 4, 11)))
    }

    @Test
    fun `complete hangout clears plan and updates last seen date`() {
        val updated = BloomCare.completeHangout(
            bloom = testBloom(
                plannedDate = "2026-04-12",
                planNote = "Coffee",
            ),
            at = LocalDate.of(2026, 4, 11),
        )

        assertEquals("2026-04-11", updated.lastInPersonAt)
        assertNull(updated.plannedDate)
        assertEquals("", updated.planNote)
    }

    private fun testBloom(
        health: Double = 80.0,
        plannedDate: String? = null,
        planNote: String = "",
        snoozedUntil: String? = null,
    ): Bloom {
        return Bloom(
            id = 1L,
            name = "Maya",
            flowerType = FlowerType.BLUE,
            seeEveryDays = 7,
            health = health,
            healthUpdatedAt = "2026-04-11",
            contactLookupKey = null,
            relationshipMode = RelationshipMode.MIXED,
            profileNote = "",
            lastInPersonAt = null,
            plannedDate = plannedDate,
            planNote = planNote,
            lastChattedAt = null,
            lastWaterWeekStartKey = null,
            snoozedUntil = snoozedUntil,
        )
    }
}

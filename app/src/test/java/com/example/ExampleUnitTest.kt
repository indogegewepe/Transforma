package com.example

import com.example.data.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun test_engine_initialRank_is_E() {
        val rank = TransformaEngine.calculateRank(1)
        assertEquals("E", rank)
    }

    @Test
    fun test_engine_highLevel_gives_S_Rank() {
        val rank = TransformaEngine.calculateRank(42)
        assertEquals("S", rank)
    }

    @Test
    fun test_questCompletion_adds_XP_and_Gold() {
        val baseProfile = HunterProfileEntity(
            userId = "PRO_HUNTER",
            name = "Sung Jin-Woo",
            level = 1,
            xp = 0,
            gold = 10,
            strength = 10
        )

        val quest = QuestEntity(
            title = "Push up Routine",
            category = "Daily Quest",
            difficulty = "E",
            xpReward = 40,
            goldReward = 50,
            statReward = "Strength"
        )

        val (newProfile, leveledUp) = TransformaEngine.processQuestCompletion(baseProfile, quest)

        assertFalse(leveledUp)
        assertEquals(40, newProfile.xp)
        assertEquals(60, newProfile.gold)
        assertEquals(11, newProfile.strength) // Stat gain +1 (difficulty E)
    }

    @Test
    fun test_questCompletion_triggersLevelUp() {
        val baseProfile = HunterProfileEntity(
            userId = "PRO_HUNTER",
            name = "Sung Jin-Woo",
            level = 1,
            xp = 130, // Level 1 needs 1 * 100 + 50 = 150 total XP to level up
            gold = 10,
            strength = 10,
            agility = 10
        )

        val quest = QuestEntity(
            title = "Dungeon Raid",
            category = "Main Quest",
            difficulty = "C",
            xpReward = 50, // total XP will hit 180, which is >= 150
            goldReward = 100,
            statReward = "Agility"
        )

        val (newProfile, leveledUp) = TransformaEngine.processQuestCompletion(baseProfile, quest)

        assertTrue(leveledUp)
        assertEquals(2, newProfile.level)
        // Level 1 max XP: 150. Remainder: 180 - 150 = 30.
        assertEquals(30, newProfile.xp)
        // Stats: Agility +2 (difficulty C) + 1 (natural level up bonus)
        assertEquals(13, newProfile.agility)
        // Strength: +1 (level up bonus empty)
        assertEquals(11, newProfile.strength)
    }
}

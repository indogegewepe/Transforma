package com.example.data

object TransformaEngine {

    /**
     * Process completion of a quest.
     * Returns the updated [HunterProfileEntity] and a boolean indicating if a level-up occurred.
     */
    fun processQuestCompletion(
        profile: HunterProfileEntity,
        quest: QuestEntity
    ): Pair<HunterProfileEntity, Boolean> {
        val totalXp = profile.xp + quest.xpReward
        var currentLevel = profile.level
        var currentXp = totalXp
        var reachedLevelUp = false

        // Calculate level-up with custom scaling
        while (currentXp >= (currentLevel * 100 + 50)) {
            currentXp -= (currentLevel * 100 + 50)
            currentLevel += 1
            reachedLevelUp = true
        }

        // Handle stats increase based on reward
        var strength = profile.strength
        var agility = profile.agility
        var intelligence = profile.intelligence
        var endurance = profile.endurance
        var discipline = profile.discipline

        val statIncrement = when (quest.difficulty) {
            "S" -> 5
            "A" -> 4
            "B" -> 3
            "C" -> 2
            "D" -> 1
            else -> 1
        }

        // Apply attribute bonuses
        when (quest.statReward.uppercase()) {
            "STRENGTH" -> strength += statIncrement
            "AGILITY" -> agility += statIncrement
            "INTELLIGENCE" -> intelligence += statIncrement
            "ENDURANCE" -> endurance += statIncrement
            "DISCIPLINE" -> discipline += statIncrement
        }

        // Also, if leveled up, give a small natural stat points increment (+1 to all stats)
        if (reachedLevelUp) {
            strength += 1
            agility += 1
            intelligence += 1
            endurance += 1
            discipline += 1
        }

        // Scale rank dynamically based on Level
        val newRank = calculateRank(currentLevel)

        val updatedProfile = profile.copy(
            level = currentLevel,
            xp = currentXp,
            gold = profile.gold + quest.goldReward,
            strength = strength,
            agility = agility,
            intelligence = intelligence,
            endurance = endurance,
            discipline = discipline,
            rank = newRank
        )

        return Pair(updatedProfile, reachedLevelUp)
    }

    /**
     * Calculates Hunter Rank from Level
     */
    fun calculateRank(level: Int): String {
        return when {
            level >= 50 -> "SSS"
            level >= 40 -> "S"
            level >= 30 -> "A"
            level >= 20 -> "B"
            level >= 10 -> "C"
            level >= 5  -> "D"
            else -> "E"
        }
    }
}

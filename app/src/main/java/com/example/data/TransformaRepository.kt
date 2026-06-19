package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class TransformaRepository(private val dao: TransformaDao) {

    // --- STREAMING UI STATE FLOWS ---
    val profileFlow: Flow<HunterProfileEntity?> = dao.getProfileFlow()
    val allQuestsFlow: Flow<List<QuestEntity>> = dao.getAllQuestsFlow()
    val allInventoryFlow: Flow<List<InventoryItemEntity>> = dao.getAllInventoryFlow()
    val systemLogsFlow: Flow<List<SystemLogEntity>> = dao.getSystemLogsFlow()

    // --- DIRECT DATABASE ACTIONS ---

    /**
     * Initializes profile if empty or returns current
     */
    suspend fun getOrInitializeProfile(): HunterProfileEntity = withContext(Dispatchers.IO) {
        val current = dao.getProfileDirect()
        if (current == null) {
            val defaultProfile = HunterProfileEntity()
            dao.insertProfile(defaultProfile)
            
            // Log System Activation
            dao.insertSystemLog(SystemLogEntity(
                message = "SYSTEM ACTIVATED: Hunter coordinates successfully registered to Sung Jin-Woo.",
                type = "SYSTEM"
            ))
            
            // Seed initial quests
            seedInitialQuests()
            defaultProfile
        } else {
            current
        }
    }

    private suspend fun seedInitialQuests() {
        // Seeding starter hunter quests
        dao.insertQuest(QuestEntity(
            title = "Morning Physical Training (100 Push-ups, 100 Sit-ups, 100 Squats, 10km Run)",
            category = "Daily Quest",
            difficulty = "E",
            xpReward = 60,
            goldReward = 50,
            statReward = "Strength"
        ))
        dao.insertQuest(QuestEntity(
            title = "Read the Dungeon Raider Guidebook",
            category = "Side Quest",
            difficulty = "D",
            xpReward = 80,
            goldReward = 100,
            statReward = "Intelligence"
        ))
        dao.insertQuest(QuestEntity(
            title = "Dungeon Gate Raid: Double Dungeon Survival",
            category = "Main Quest",
            difficulty = "B",
            xpReward = 200,
            goldReward = 500,
            statReward = "Agility"
        ))
    }

    suspend fun insertProfile(profile: HunterProfileEntity) = withContext(Dispatchers.IO) {
        dao.insertProfile(profile)
    }

    suspend fun addQuest(
        title: String,
        category: String,
        difficulty: String,
        xpReward: Int,
        goldReward: Int,
        statReward: String
    ) = withContext(Dispatchers.IO) {
        val quest = QuestEntity(
            title = title,
            category = category,
            difficulty = difficulty,
            xpReward = xpReward,
            goldReward = goldReward,
            statReward = statReward
        )
        dao.insertQuest(quest)
        
        dao.insertSystemLog(SystemLogEntity(
            message = "New Quest Registered: $title [Rank $difficulty]",
            type = "QUEST_ACCEPTED"
        ))
    }

    suspend fun deleteQuest(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteQuest(id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.clearAllQuests()
        dao.clearAllLogs()
        // Re-initialize standard default
        val defaultProfile = HunterProfileEntity()
        dao.insertProfile(defaultProfile)
        seedInitialQuests()
    }

    /**
     * Completes a quest, awards XP, handles Level Up and stats increments.
     */
    suspend fun completeQuest(questId: Int) = withContext(Dispatchers.IO) {
        // Pull current state
        val quests = dao.getAllQuestsFlow().firstOrNull() ?: emptyList()
        val quest = quests.find { it.id == questId } ?: return@withContext
        if (quest.isCompleted) return@withContext

        val updatedQuest = quest.copy(isCompleted = true)
        dao.updateQuest(updatedQuest)

        val currentProfile = getOrInitializeProfile()
        val (newProfile, leveledUp) = TransformaEngine.processQuestCompletion(currentProfile, updatedQuest)
        dao.insertProfile(newProfile)

        // Logs
        dao.insertSystemLog(SystemLogEntity(
            message = "Quest Cleared: \"${quest.title}\". XP +${quest.xpReward}, Gold +${quest.goldReward}, ${quest.statReward} UP!",
            type = "QUEST_COMPLETED"
        ))

        if (leveledUp) {
            dao.insertSystemLog(SystemLogEntity(
                message = "★ SYSTEM ALERT: OVERCOMING THE LIMITS. Level increased to ${newProfile.level}! Rank upgraded to ${newProfile.rank}.",
                type = "LEVEL_UP"
            ))
        }
    }

    /**
     * Loot box rolling mechanism
     */
    suspend fun rollLootBox(rarity: String): InventoryItemEntity = withContext(Dispatchers.IO) {
        val profile = getOrInitializeProfile()
        val cost = when (rarity) {
            "Legendary" -> 300
            "Epic" -> 150
            "Rare" -> 80
            else -> 40
        }

        if (profile.gold < cost) {
            throw IllegalStateException("Insufficient Gold. You need $cost Gold to unlock a $rarity loot box.")
        }

        // Deduct gold
        dao.insertProfile(profile.copy(gold = profile.gold - cost))

        // Create standard gamified rewards
        val item = when (rarity) {
            "Legendary" -> {
                val names = listOf("Knight Killer Dagger", "Kamish's Wrath", "Demon King's Shortsword")
                val statBonusList = listOf("+15 Strength", "+12 Agility", "+15 Agility")
                val selectIdx = (names.indices).random()
                InventoryItemEntity(
                    name = names[selectIdx],
                    type = "WEAPON",
                    rarity = "Legendary",
                    statBonus = statBonusList[selectIdx],
                    itemDescription = "A legendary peak-tier weapon forged in absolute darkness."
                )
            }
            "Epic" -> {
                val names = listOf("High Spellcaster Ring", "Red Knight Armor", "Shadow Monarch Token")
                val statBonusList = listOf("+10 Intelligence", "+8 Endurance", "+10 Discipline")
                val selectIdx = (names.indices).random()
                InventoryItemEntity(
                    name = names[selectIdx],
                    type = "ACC",
                    rarity = "Epic",
                    statBonus = statBonusList[selectIdx],
                    itemDescription = "An epic treasure vibrating with intense magical mana."
                )
            }
            "Rare" -> {
                val names = listOf("Iron Gate Shield", "Assassin Boots", "Ranger Dagger")
                val statBonusList = listOf("+5 Endurance", "+6 Agility", "+4 Strength")
                val selectIdx = (names.indices).random()
                InventoryItemEntity(
                    name = names[selectIdx],
                    type = "ACC",
                    rarity = "Rare",
                    statBonus = statBonusList[selectIdx],
                    itemDescription = "A high-quality gear preferred by seasoned Dungeon raiders."
                )
            }
            else -> {
                val names = listOf("Broken Knight Sword", "Elixir of Life (Standard)", "E-Rank Hunter Ring")
                val statBonusList = listOf("+2 Strength", "+2 Endurance", "+1 Discipline")
                val selectIdx = (names.indices).random()
                InventoryItemEntity(
                    name = names[selectIdx],
                    type = "WEAPON",
                    rarity = "Common",
                    statBonus = statBonusList[selectIdx],
                    itemDescription = "A basic tool found scattered near the outer edges of low-level gates."
                )
            }
        }

        dao.insertInventoryItem(item)

        // Log to terminal console
        dao.insertSystemLog(SystemLogEntity(
            message = "⚠️ SYSTEM AWARD: [${item.rarity}] \"${item.name}\" extracted from standard Loot Box. Stats Bonus applied: ${item.statBonus}!",
            type = "LOOT_BOX"
        ))

        item
    }

    suspend fun equipItem(itemId: Int, equip: Boolean) = withContext(Dispatchers.IO) {
        val items = dao.getAllInventoryFlow().firstOrNull() ?: return@withContext
        val target = items.find { it.id == itemId } ?: return@withContext
        dao.updateInventoryItem(target.copy(isEquipped = equip))
        
        val text = if (equip) "Equipped" else "Unequipped"
        dao.insertSystemLog(SystemLogEntity(
            message = "Equipment Update: [${target.rarity}] ${target.name} has been $text.",
            type = "SYSTEM"
        ))
    }

    suspend fun addSystemLog(message: String, type: String = "SYSTEM") = withContext(Dispatchers.IO) {
        dao.insertSystemLog(SystemLogEntity(message = message, type = type))
    }
}

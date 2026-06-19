package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hunter_profiles")
data class HunterProfileEntity(
    @PrimaryKey val userId: String = "SUNG_JINWOO",
    val name: String = "Sung Jin-Woo",
    val rank: String = "E", // E, D, C, B, A, S, SSS
    val level: Int = 1,
    val xp: Int = 0,
    val gold: Int = 100,
    // Base Attributes
    val strength: Int = 10,
    val agility: Int = 10,
    val intelligence: Int = 10,
    val endurance: Int = 10,
    val discipline: Int = 10
) {
    fun xpToNextLevel(): Int {
        return level * 100 + 50
    }
}

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Daily Quest", "Main Quest", "Side Quest"
    val difficulty: String, // E, D, C, B, A, S
    val xpReward: Int,
    val goldReward: Int,
    val statReward: String, // "Strength", "Agility", "Intelligence", "Endurance", "Discipline", "None"
    val durationSec: Int = 0, // Quest timer limit (0 = infinite/manual check)
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false,
    val deadlineTimestamp: Long = 0L // Epoch of deadline
) {
    fun difficultyColor(): Long {
        return when (difficulty) {
            "S" -> 0xFFFF2F80 // Neon magenta red
            "A" -> 0xFFA855F7 // Bright purple
            "B" -> 0xFF2F80FF // Neon blue
            "C" -> 0xFF00FF9D // Green neon
            "D" -> 0xFFFFD700 // Gold
            else -> 0xFFCCCCCC // Light grey
        }
    }
}

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "TITLE", "BADGE", "WEAPON", "ACC"
    val rarity: String, // "Common", "Rare", "Epic", "Legendary", "Mythic"
    val statBonus: String, // e.g. "+5 Strength"
    val isEquipped: Boolean = false,
    val itemDescription: String = "",
    val timestampAcquired: Long = System.currentTimeMillis()
) {
    fun rarityColor(): Long {
        return when (rarity) {
            "Mythic" -> 0xFFFF3B3B // Red glow
            "Legendary" -> 0xFFFFD700 // Gold
            "Epic" -> 0xFFA855F7 // Purple
            "Rare" -> 0xFF2F80FF // Neon blue
            else -> 0xFF00FF9D // Green neon
        }
    }
}

@Entity(tableName = "system_logs")
data class SystemLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val type: String = "SYSTEM" // "QUEST_ACCEPTED" | "LEVEL_UP" | "QUEST_COMPLETED" | "LOOT_BOX" | "SYSTEM"
)

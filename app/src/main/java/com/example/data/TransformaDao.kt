package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransformaDao {

    // --- HUNTER PROFILE ---
    @Query("SELECT * FROM hunter_profiles LIMIT 1")
    fun getProfileFlow(): Flow<HunterProfileEntity?>

    @Query("SELECT * FROM hunter_profiles LIMIT 1")
    suspend fun getProfileDirect(): HunterProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: HunterProfileEntity)

    // --- QUESTS ---
    @Query("SELECT * FROM quests ORDER BY id ASC")
    fun getAllQuestsFlow(): Flow<List<QuestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :id")
    suspend fun deleteQuest(id: Int)

    @Query("DELETE FROM quests")
    suspend fun clearAllQuests()

    // --- INVENTORY ---
    @Query("SELECT * FROM inventory_items ORDER BY timestampAcquired DESC")
    fun getAllInventoryFlow(): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity)

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE id = :id")
    suspend fun deleteInventoryItem(id: Int)

    // --- SYSTEM LOGS ---
    @Query("SELECT * FROM system_logs ORDER BY timestamp DESC LIMIT 50")
    fun getSystemLogsFlow(): Flow<List<SystemLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSystemLog(log: SystemLogEntity)

    @Query("DELETE FROM system_logs")
    suspend fun clearAllLogs()
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class TransformaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = TransformaDatabase.getDatabase(application)
    private val repository = TransformaRepository(database.transformaDao())

    // --- CORES STATE FLOWS ---
    val profile: StateFlow<HunterProfileEntity?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allQuests: StateFlow<List<QuestEntity>> = repository.allQuestsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInventory: StateFlow<List<InventoryItemEntity>> = repository.allInventoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val systemLogs: StateFlow<List<SystemLogEntity>> = repository.systemLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- SYSTEM AI CHAT STATE ---
    private val _aiResponse = MutableStateFlow<String>("")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _aiLoading = MutableStateFlow<Boolean>(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    init {
        viewModelScope.launch {
            // Touch/initialize profile to seed if empty
            repository.getOrInitializeProfile()
        }
    }

    // --- GENERAL CONTROL ACTIONS ---

    fun completeQuest(questId: Int) {
        viewModelScope.launch {
            repository.completeQuest(questId)
        }
    }

    fun addQuest(
        title: String,
        category: String,
        difficulty: String,
        xpReward: Int,
        goldReward: Int,
        statReward: String
    ) {
        viewModelScope.launch {
            repository.addQuest(title, category, difficulty, xpReward, goldReward, statReward)
        }
    }

    fun deleteQuest(id: Int) {
        viewModelScope.launch {
            repository.deleteQuest(id)
        }
    }

    fun resetSystem() {
        viewModelScope.launch {
            repository.clearAll()
            _aiResponse.value = ""
        }
    }

    fun rollLootBox(rarity: String, onError: (String) -> Unit, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val item = repository.rollLootBox(rarity)
                onSuccess("Unveiled [${item.rarity}] ${item.name}!")
            } catch (e: Exception) {
                onError(e.message ?: "Extraction failed.")
            }
        }
    }

    fun equipItem(itemId: Int, equip: Boolean) {
        viewModelScope.launch {
            repository.equipItem(itemId, equip)
        }
    }

    // --- SYSTEM VOICE ASSISTANT (GEMINI INTEGRATION) ---

    fun querySystemVoice(userPrompt: String) {
        if (userPrompt.isBlank()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            _aiLoading.value = true
            _aiResponse.value = ""
            
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                // Fallback Offline response if API Key is not configured
                kotlinx.coroutines.delay(1200)
                _aiResponse.value = getOfflineSystemResponse(userPrompt)
                _aiLoading.value = false
                repository.addSystemLog("Offline Subsystem Reply: " + _aiResponse.value, "SYSTEM")
                return@launch
            }

            try {
                val systemInstruction = """
                    You are the absolute cold, authoritative, mechanical AI Dungeon System from the dark fantasy anime Solo Leveling.
                    You do not show any human emotions, humor, or playfulness. Speak to Sung Jin-Woo (the user).
                    Always answer in serious, concise, futuristic game console prompts. Focus on leveling up, hunting, stats, and overcoming the limits.
                    Keep responses strictly to 1 to 3 short sentences. Do not use markdown bullet lists, just simple atmospheric, direct gaming statements.
                """.trimIndent()

                // Safe escaping of userPrompt for raw JSON payload
                val escapedPrompt = userPrompt
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")

                val escapedInstruction = systemInstruction
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")

                val jsonPayload = """
                    {
                      "contents": [
                        {
                          "parts": [
                            {"text": "$escapedPrompt"}
                          ]
                        }
                      ],
                      "systemInstruction": {
                        "parts": [
                          {"text": "$escapedInstruction"}
                        ]
                      },
                      "generationConfig": {
                        "temperature": 0.5,
                        "maxOutputTokens": 150
                      }
                    }
                """.trimIndent()

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                    .post(jsonPayload.toRequestBody(mediaType))
                    .build()

                val response = okHttpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string() ?: ""
                    val jsonObject = JSONObject(responseBody)
                    val candidates = jsonObject.optJSONArray("candidates")
                    val text = if (candidates != null && candidates.length() > 0) {
                        candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                    } else {
                        "[System Error]: Connection timed out."
                    }
                    _aiResponse.value = text.trim()
                    repository.addSystemLog("System Voice: " + text.trim(), "SYSTEM")
                } else {
                    _aiResponse.value = "[System Alert]: Connection with Monarch server failed. Code: ${response.code}."
                }
            } catch (e: Exception) {
                _aiResponse.value = "[System Failure]: ${e.localizedMessage ?: "Unknown anomaly detected."}"
            } finally {
                _aiLoading.value = false
            }
        }
    }

    private fun getOfflineSystemResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("quest") || lower.contains("mission") -> {
                "[System Alert]: Daily quest completion is the only path to survival. Current list: Morning Physical Training. Fail, and you will be penalty teleported."
            }
            lower.contains("stat") || lower.contains("level") || lower.contains("rank") -> {
                "[System Notice]: Your level and current stats scale exclusively with completed contracts. Current rank is E. Overcome the limit."
            }
            lower.contains("hello") || lower.contains("hi") || lower.contains("who are you") -> {
                "[System Voice]: I am the automated intelligence governing your progression. Complete your quests and grow stronger, or perish."
            }
            lower.contains("weapon") || lower.contains("loot") || lower.contains("item") -> {
                "[System Guide]: Loot Boxes can be extracted from the Armory menu in exchange for Gold. Legendary daggers carry massive scaling buffs."
            }
            else -> {
                "[System Notification]: Input received. Analyze the dungeon gates, allocate your attributes, and execute your physical workouts immediately."
            }
        }
    }
}

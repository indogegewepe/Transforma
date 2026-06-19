package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Color Scheme Constants for Solo Leveling Hunter HUD
val DbBlack = Color(0xFF070A11)
val DbCardBg = Color(0xFF101424)
val NeonBlue = Color(0xFF2F80FF)
val PurpleGlow = Color(0xFFA855F7)
val WarningRed = Color(0xFFFF3B3B)
val SuccessGreen = Color(0xFF00FF9D)
val GoldArmor = Color(0xFFFFD700)
val DarkSteelGray = Color(0xFF1F243A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransformaApp(
    viewModel: TransformaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val quests by viewModel.allQuests.collectAsStateWithLifecycle()
    val inventory by viewModel.allInventory.collectAsStateWithLifecycle()
    val logs by viewModel.systemLogs.collectAsStateWithLifecycle()
    val aiResponse by viewModel.aiResponse.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0=STATUS, 1=QUESTS, 2=TRAINING, 3=STATS, 4=ARMORY, 5=AI SYSTEM

    // Dialog & Interaction States
    var showAddQuestDialog by remember { mutableStateOf(false) }
    var questTitle by remember { mutableStateOf("") }
    var questCategory by remember { mutableStateOf("Daily Quest") }
    var questDifficulty by remember { mutableStateOf("E") }
    var questStatReward by remember { mutableStateOf("Strength") }
    var questXpReward by remember { mutableStateOf("50") }
    var questGoldReward by remember { mutableStateOf("40") }

    var latestGainedItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var showLootDialog by remember { mutableStateOf(false) }

    // Double check Level Up dialogue triggers
    var previousLevel by remember { mutableStateOf(1) }
    var showLevelUpEffect by remember { mutableStateOf(false) }

    LaunchedEffect(profile?.level) {
        profile?.let {
            if (it.level > previousLevel) {
                showLevelUpEffect = true
                previousLevel = it.level
            } else {
                previousLevel = it.level
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DbBlack)
    ) {
        // Holographic Background Wallpaper
        Image(
            painter = painterResource(id = R.drawable.img_system_bg),
            contentDescription = "System Holographic Grid Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.35f
        )

        // Floating ambient particle flow simulated via graphics layer (decorative)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DbBlack.copy(alpha = 0.4f),
                            DbBlack.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // High tech system topbar
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "HUNTER PROGRESSION SYSTEM",
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    letterSpacing = 2.sp,
                                    color = NeonBlue
                                ),
                                modifier = Modifier.testTag("app_title")
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen)
                                )
                                Text(
                                    text = "MONARCH SYSTEM OVERLAY: ONLINE",
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                viewModel.resetSystem()
                                Toast.makeText(context, "System Re-Initialized to Rank-E.", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("reset_system_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset System Progress",
                                tint = WarningRed
                            )
                        }
                    },
                    actions = {
                        Text(
                            text = "Lvl ${profile?.level ?: 1}",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GoldArmor
                            ),
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .border(1.dp, GoldArmor, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = DbBlack.copy(alpha = 0.85f),
                        titleContentColor = Color.White
                    ),
                    modifier = Modifier.border(0.5.dp, NeonBlue.copy(alpha = 0.3f))
                )
            },
            bottomBar = {
                // High tech holographic bottom drawer navigation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DbBlack.copy(alpha = 0.95f))
                        .border(1.dp, PurpleGlow.copy(alpha = 0.25f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .padding(bottom = 12.dp)
                ) {
                    // Quick state status indicators
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "GOLD: ${profile?.gold ?: 0}G",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = GoldArmor,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "CURRENT TITLE: THE MONARCH",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = PurpleGlow,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val navItems = listOf(
                            Pair(Icons.Default.Person, "Status"),
                            Pair(Icons.Default.Menu, "Quests"),
                            Pair(Icons.Default.PlayArrow, "Train"),
                            Pair(Icons.Default.Info, "Stats"),
                            Pair(Icons.Default.Star, "Armory"),
                            Pair(Icons.Default.Face, "AI Voice")
                        )

                        navItems.forEachIndexed { idx, item ->
                            val isSelected = activeTab == idx
                            val glowColor = if (isSelected) NeonBlue else Color.Gray

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { activeTab = idx }
                                    .padding(vertical = 6.dp)
                                    .testTag("nav_tab_$idx")
                            ) {
                                Icon(
                                    imageVector = item.first,
                                    contentDescription = item.second,
                                    tint = glowColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.second,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = glowColor
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .width(18.dp)
                                            .height(2.dp)
                                            .background(NeonBlue)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Crossfade animation between screens
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "ScreenTransitions"
                ) { targetState ->
                    when (targetState) {
                        0 -> StatusDashboardScreen(
                            profile = profile,
                            logs = logs,
                            onExploreQuests = { activeTab = 1 },
                            onUpgradeStats = { activeTab = 3 }
                        )
                        1 -> QuestsScreen(
                            quests = quests,
                            onCompleteQuest = { viewModel.completeQuest(it) },
                            onDeleteQuest = { viewModel.deleteQuest(it) },
                            onAddNewQuestClick = { showAddQuestDialog = true }
                        )
                        2 -> TrainingActionScreen(
                            profile = profile,
                            viewModel = viewModel
                        )
                        3 -> StatsScreen(
                            profile = profile
                        )
                        4 -> InventoryArmoryScreen(
                            profile = profile,
                            inventory = inventory,
                            viewModel = viewModel,
                            onRollError = { err -> Toast.makeText(context, err, Toast.LENGTH_LONG).show() },
                            onRollSuccess = { success, item ->
                                latestGainedItem = item
                                showLootDialog = true
                            }
                        )
                        5 -> AiSystemAssistantScreen(
                            aiResponse = aiResponse,
                            aiLoading = aiLoading,
                            logs = logs,
                            onSendPrompt = { viewModel.querySystemVoice(it) }
                        )
                    }
                }
            }
        }

        // --- LEVEL UP GLOW DIALOGUE OVERLAY ---
        if (showLevelUpEffect) {
            LevelUpOverlay(
                level = profile?.level ?: 1,
                rank = profile?.rank ?: "E",
                onDismiss = { showLevelUpEffect = false }
            )
        }

        // --- ADD QUEST DIALOGUE ---
        if (showAddQuestDialog) {
            Dialog(onDismissRequest = { showAddQuestDialog = false }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DbCardBg),
                    border = BorderStroke(1.dp, NeonBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "REGISTER NEW QUEST CONTRACT",
                            style = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = NeonBlue
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        OutlinedTextField(
                            value = questTitle,
                            onValueChange = { questTitle = it },
                            label = { Text("Quest Objective / Title", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NeonBlue,
                                unfocusedBorderColor = Color.Gray
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quest_title_input")
                        )

                        // Category Dropdown Simplified Choice
                        Text("Category:", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Daily Quest", "Main Quest", "Side Quest").forEach { cat ->
                                val selected = questCategory == cat
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) NeonBlue else DarkSteelGray)
                                        .clickable { questCategory = cat }
                                        .padding(vertical = 8.dp)
                                        .testTag("quest_cat_$cat"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat.replace(" Quest", ""),
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (selected) Color.White else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Difficulty choice
                        Text("Difficulty Rank:", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("E", "D", "C", "B", "A", "S").forEach { diff ->
                                val selected = questDifficulty == diff
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (selected) PurpleGlow else DarkSteelGray)
                                        .clickable { questDifficulty = diff }
                                        .padding(vertical = 8.dp)
                                        .testTag("quest_diff_$diff"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = diff,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Attribute Stat Reward
                        Text("Attribute Boost Reward:", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("Strength", "Agility", "Intelligence", "Endurance", "Discipline").forEach { stat ->
                                val selected = questStatReward == stat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) SuccessGreen.copy(alpha = 0.3f) else DarkSteelGray)
                                        .border(1.dp, if (selected) SuccessGreen else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { questStatReward = stat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("quest_stat_$stat")
                                ) {
                                    Text(
                                        text = stat,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (selected) SuccessGreen else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Rewards manual indicators
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = questXpReward,
                                onValueChange = { questXpReward = it },
                                label = { Text("XP Reward", fontSize = 9.sp, color = Color.Gray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = NeonBlue,
                                    unfocusedBorderColor = Color.Gray
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quest_xp_input")
                            )

                            OutlinedTextField(
                                value = questGoldReward,
                                onValueChange = { questGoldReward = it },
                                label = { Text("Gold Reward", fontSize = 9.sp, color = Color.Gray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = NeonBlue,
                                    unfocusedBorderColor = Color.Gray
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quest_gold_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { showAddQuestDialog = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("TERMINATE", color = WarningRed, fontFamily = FontFamily.Monospace)
                            }
                            Button(
                                onClick = {
                                    if (questTitle.isNotBlank()) {
                                        viewModel.addQuest(
                                            title = questTitle,
                                            category = questCategory,
                                            difficulty = questDifficulty,
                                            xpReward = questXpReward.toIntOrNull() ?: 50,
                                            goldReward = questGoldReward.toIntOrNull() ?: 40,
                                            statReward = questStatReward
                                        )
                                        showAddQuestDialog = false
                                        // Reset
                                        questTitle = ""
                                    } else {
                                        Toast.makeText(context, "Objective is empty.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_quest_contract_button")
                            ) {
                                Text("INITIALIZE", color = Color.White, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }

        // --- LOOT BOX RESULTS DIALOG ---
        if (showLootDialog && latestGainedItem != null) {
            val item = latestGainedItem!!
            Dialog(onDismissRequest = { showLootDialog = false }) {
                LootBoxArtifactFlipRevealCard(
                    item = item,
                    onClose = { showLootDialog = false }
                )
            }
        }
    }
}

// ==========================================
// SCREEN 1: STATUS DASHBOARD (HOME)
// ==========================================
@Composable
fun StatusDashboardScreen(
    profile: HunterProfileEntity?,
    logs: List<SystemLogEntity>,
    onExploreQuests: () -> Unit,
    onUpgradeStats: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // PLAYER PROFILE CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hunter_profile_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Profile Header: Avatar, Name, Rank Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Digital Holographic Avatar Border
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(2.dp, PurpleGlow, RoundedCornerShape(8.dp))
                                .background(DarkSteelGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile headshot avatar",
                                tint = NeonBlue,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Player details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.name ?: "SUNG JIN-WOO",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "CLASS: SHADOW MONARCH",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = PurpleGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Rank shield decoration
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(GoldArmor.copy(0.4f), Color.Transparent)))
                                .border(1.dp, GoldArmor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile?.rank ?: "E",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = GoldArmor,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // LEVEL INDICATOR WITH XP METER
                    val currentXp = profile?.xp ?: 0
                    val nextLvlXp = profile?.xpToNextLevel() ?: 150
                    val xpFraction = (currentXp.toFloat() / nextLvlXp.toFloat()).coerceIn(0f, 1f)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "LEVEL: ${profile?.level ?: 1}",
                                fontSize = 12.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "XP: $currentXp / $nextLvlXp (${(xpFraction * 100).toInt()}%)",
                                fontSize = 11.sp,
                                color = NeonBlue,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Neon XP Slider bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkSteelGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpFraction)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(NeonBlue, PurpleGlow)
                                        )
                                    )
                                    .border(0.5.dp, SuccessGreen, RoundedCornerShape(6.dp))
                            )
                        }
                    }

                    // Gold Balance display with secondary progress indicator
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "Gold symbol", tint = GoldArmor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${profile?.gold ?: 0} GOLD (G)",
                                fontSize = 12.sp,
                                color = GoldArmor,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Text(
                            text = "COMPLETED STAT REWARDS: ACTIVE",
                            fontSize = 10.sp,
                            color = SuccessGreen,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // FLOATING NOTIFICATIONS / REAL-TIME TERMINAL CONSOLE LOGS
        item {
            Text(
                text = "SYSTEM GATE CHRONOLOGY LOGS",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = PurpleGlow.copy(alpha = 0.9f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(alpha = 0.6f)),
                border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (logs.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Console silent. System metrics normalized.",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(logs) { log ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    val logColor = when (log.type) {
                                        "LEVEL_UP" -> GoldArmor
                                        "QUEST_COMPLETED" -> SuccessGreen
                                        "QUEST_ACCEPTED" -> NeonBlue
                                        "LOOT_BOX" -> PurpleGlow
                                        else -> Color.LightGray
                                    }
                                    
                                    Text(
                                        text = ">",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = logColor,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = log.message,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = logColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ACTION GRID DIRECT HIGHLIGHT QUICK ACCESS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onExploreQuests() }
                        .testTag("explore_quests_quick_access"),
                    colors = CardDefaults.cardColors(containerColor = DarkSteelGray.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Menu, "Quest board", tint = NeonBlue, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "GATE QUESTS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                        Text(
                            "Level Up Target",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onUpgradeStats() }
                        .testTag("upgrade_stats_quick_access"),
                    colors = CardDefaults.cardColors(containerColor = DarkSteelGray.copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Info, "Stats detail", tint = PurpleGlow, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "HUD ATTRIBUTES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                        Text(
                            "Review level gaps",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: QUEST BOARD CONTRACTS
// ==========================================
@Composable
fun QuestsScreen(
    quests: List<QuestEntity>,
    onCompleteQuest: (Int) -> Unit,
    onDeleteQuest: (Int) -> Unit,
    onAddNewQuestClick: () -> Unit
) {
    var activeFilter by remember { mutableStateOf("All") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quest board title with quick active filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ACTIVE GATE CONTRACTS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = NeonBlue
                )
                Text(
                    text = "Fail the daily contracts at your own peril.",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )
            }

            IconButton(
                onClick = onAddNewQuestClick,
                modifier = Modifier
                    .background(NeonBlue, RoundedCornerShape(4.dp))
                    .size(36.dp)
                    .testTag("add_quest_button")
            ) {
                Icon(Icons.Default.Add, "Add physical quest", tint = Color.White)
            }
        }

        // Filters categories Daily / Main / Side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("All", "Daily Quest", "Main Quest", "Side Quest").forEach { filter ->
                val selected = activeFilter == filter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) NeonBlue else DarkSteelGray)
                        .clickable { activeFilter = filter }
                        .padding(vertical = 8.dp)
                        .testTag("filter_tab_$filter"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter.replace(" Quest", ""),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (selected) Color.White else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Render matching quests
        val filteredQuests = if (activeFilter == "All") quests else quests.filter { it.category == activeFilter }

        if (filteredQuests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No active scrolls detected in target classification.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredQuests) { quest ->
                    QuestContractCard(
                        quest = quest,
                        onComplete = { onCompleteQuest(quest.id) },
                        onDelete = { onDeleteQuest(quest.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun QuestContractCard(
    quest: QuestEntity,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(alpha = 0.85f)),
        border = BorderStroke(
            1.dp,
            if (quest.isCompleted) SuccessGreen.copy(alpha = 0.4f) else Color(quest.difficultyColor()).copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quest_card_${quest.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Rank badge, Category, and Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Difficulty shield
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(quest.difficultyColor())),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = quest.difficulty,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = DbBlack,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = quest.category.uppercase(),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(quest.difficultyColor())
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("delete_quest_${quest.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Abort Quest Contract",
                        tint = WarningRed.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Quest Title
            Text(
                text = quest.title,
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                textDecoration = if (quest.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )

            // Quest Rewards footer
            Divider(color = DarkSteelGray, modifier = Modifier.padding(vertical = 2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rewards display
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "XP: +${quest.xpReward}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = NeonBlue,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "GOLD: +${quest.goldReward}G",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GoldArmor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (quest.statReward != "None") {
                        Text(
                            text = "BOOST: +${quest.statReward}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Completion status stamp or button
                if (quest.isCompleted) {
                    // Glowing holographic Completed Stamp
                    Box(
                        modifier = Modifier
                            .border(1.5.dp, SuccessGreen, RoundedCornerShape(4.dp))
                            .background(SuccessGreen.copy(0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "QUEST CLEARED",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = SuccessGreen,
                            letterSpacing = 1.sp
                        )
                    }
                } else {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("complete_quest_${quest.id}")
                    ) {
                        Text(
                            text = "EXECUTE",
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: TRAINING COMBAT SCREEN
// ==========================================
@Composable
fun TrainingActionScreen(
    profile: HunterProfileEntity?,
    viewModel: TransformaViewModel
) {
    var comboCount by remember { mutableStateOf(0) }
    var streakCount by remember { mutableStateOf(3) } // Mock streak tracker
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "ACTIVE TRAINING ARENA",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = WarningRed
            )
            Text(
                text = "Generate real-world energy output. Turn workouts into XP.",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.Gray
            )
        }

        // Active buffs dashboard (Focus +10%, Strength +5%)
        Card(
            colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, WarningRed.copy(0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ACTIVE HUNTER BUFFS",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Strength +5% | Agility +5% (Multiplier active)",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SuccessGreen
                    )
                }

                Box(
                    modifier = Modifier
                        .background(WarningRed.copy(0.15f), RoundedCornerShape(4.dp))
                        .border(1.dp, WarningRed, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "COMBO: x$comboCount",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = WarningRed
                    )
                }
            }
        }

        // Exercise Click Matrix: Tap to execute real tasks
        Text(
            text = "ARENA DIRECTIVE EXERCISES",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        val exercises = listOf(
            Triple("Push-ups Set (x25)", "Strength", "AGILITY"),
            Triple("Squats Routine (x25)", "Agility", "STRENGTH"),
            Triple("Cardio Run Run (15m)", "Agility", "ENDURANCE"),
            Triple("Mind Core Meditation (15m)", "Discipline", "INTELLIGENCE"),
            Triple("Read dungeon lore (20m)", "Intelligence", "DISCIPLINE")
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(exercises) { ex ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSteelGray.copy(0.6f)),
                    border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            comboCount += 1
                            streakCount += 1
                            // Simulate small quest completing in the system
                            viewModel.addQuest(
                                title = "Simulated ${ex.first}",
                                category = "Daily Quest",
                                difficulty = "E",
                                xpReward = 30,
                                goldReward = 20,
                                statReward = ex.second
                            )
                            Toast
                                .makeText(
                                    context,
                                    "Training logged! Simulated quest scroll created and claimed.",
                                    Toast.LENGTH_SHORT
                                )
                                .show()
                        }
                        .testTag("log_exercise_${ex.second}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Log workout",
                            tint = SuccessGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ex.first,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Instantly logs physical milestone and increases ${ex.second} stats.",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray
                            )
                        }

                        Box(
                            modifier = Modifier
                                .border(1.dp, SuccessGreen.copy(0.5f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "+${ex.second.substring(0, 3).uppercase()}",
                                fontSize = 9.sp,
                                color = SuccessGreen,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: STATS INJECTION SCREEN
// ==========================================
@Composable
fun StatsScreen(
    profile: HunterProfileEntity?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "SYSTEM HUD ATTRIBUTION CORE",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = PurpleGlow
            )
            Text(
                text = "Attributes dictate your combat prowess inside higher dungeon ranks.",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.Gray
            )
        }

        // Radar chart representation mapped as customized modern scales
        val attributes = listOf(
            Pair("STRENGTH (STR)", profile?.strength ?: 10),
            Pair("AGILITY (AGI)", profile?.agility ?: 10),
            Pair("INTELLIGENCE (INT)", profile?.intelligence ?: 10),
            Pair("ENDURANCE (END)", profile?.endurance ?: 10),
            Pair("DISCIPLINE (DIS)", profile?.discipline ?: 10)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().weight(1.0f)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                attributes.forEach { attr ->
                    val skillFraction = (attr.second / 150f).coerceIn(0.05f, 1f)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = attr.first,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${attr.second} PT",
                                fontSize = 11.sp,
                                color = PurpleGlow,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Horizontal glowing sliders
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(DarkSteelGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(skillFraction)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(PurpleGlow, NeonBlue)
                                        )
                                    )
                                    .border(0.5.dp, GoldArmor, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: INVENTORY & REWARDS (ARMORY)
// ==========================================
@Composable
fun InventoryArmoryScreen(
    profile: HunterProfileEntity?,
    inventory: List<InventoryItemEntity>,
    viewModel: TransformaViewModel,
    onRollError: (String) -> Unit,
    onRollSuccess: (String, InventoryItemEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "ROYAL HUNTER ARMORY",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = GoldArmor
            )
            Text(
                text = "Equip mythical weapons to unleash immense state multipliers.",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.Gray
            )
        }

        // Custom Loot box generator options
        Text(
            text = "EXTRACT MYTHIC LOOT BOX",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val lootBoxes = listOf(
                Pair("Common", 40),
                Pair("Rare", 80),
                Pair("Epic", 150),
                Pair("Legendary", 300)
            )

            lootBoxes.forEach { box ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DarkSteelGray.copy(0.7f))
                        .border(1.dp, GoldArmor.copy(0.3f), RoundedCornerShape(6.dp))
                        .clickable {
                            viewModel.rollLootBox(
                                rarity = box.first,
                                onError = onRollError,
                                onSuccess = { msg ->
                                    // Complete and find the latest registered item to animate!
                                    val target = inventory.firstOrNull()
                                    if (target != null) {
                                        onRollSuccess(msg, target)
                                    } else {
                                        // fallback representation
                                        onRollSuccess(
                                            msg,
                                            InventoryItemEntity(name = "Monarch Relic", type = "ACC", rarity = box.first, statBonus = "+5 Agility")
                                        )
                                    }
                                }
                            )
                        }
                        .padding(vertical = 10.dp)
                        .testTag("roll_box_${box.first}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = box.first,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${box.second}G",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GoldArmor,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Itemised listing
        Text(
            text = "ACQUIRED RELICS / INVENTORY",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        if (inventory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Inventory empty. Roll mythic loot boxes above.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(inventory) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(0.8f)),
                        border = BorderStroke(
                            1.dp,
                            if (item.isEquipped) SuccessGreen else Color(item.rarityColor()).copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inventory_item_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hologram weapon outline placeholder
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DarkSteelGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.type == "WEAPON") Icons.Default.Star else Icons.Default.Info,
                                    contentDescription = "Weapon Relic Symbol",
                                    tint = Color(item.rarityColor()),
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = item.rarity,
                                        fontSize = 10.sp,
                                        color = Color(item.rarityColor()),
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "(${item.statBonus})",
                                        fontSize = 10.sp,
                                        color = SuccessGreen,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Equip action
                            Button(
                                onClick = { viewModel.equipItem(item.id, !item.isEquipped) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (item.isEquipped) SuccessGreen.copy(0.2f) else NeonBlue
                                ),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(28.dp)
                                    .border(1.dp, if (item.isEquipped) SuccessGreen else Color.Transparent, RoundedCornerShape(4.dp))
                                    .testTag("item_equip_${item.id}")
                            ) {
                                Text(
                                    text = if (item.isEquipped) "EQUIPPED" else "EQUIP",
                                    fontSize = 9.sp,
                                    color = if (item.isEquipped) SuccessGreen else Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: SYSTEM AI CHAT INTERFACE
// ==========================================
@Composable
fun AiSystemAssistantScreen(
    aiResponse: String,
    aiLoading: Boolean,
    logs: List<SystemLogEntity>,
    onSendPrompt: (String) -> Unit
) {
    var chatText by remember { mutableStateOf("") }
    val keyboardState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "🧠 MONARCH ASSISTANT HUD",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = SuccessGreen
            )
            Text(
                text = "Serious, cold intelligence governing your gate progression loops.",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.Gray
            )
        }

        // Holographic console screen displaying system instructions
        Card(
            colors = CardDefaults.cardColors(containerColor = DbCardBg.copy(alpha = 0.9f)),
            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
                    .verticalScroll(keyboardState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "[SYSTEM COMMAND TERMINAL]",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                if (aiResponse.isNotBlank()) {
                    Text(
                        text = aiResponse,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                } else if (aiLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = SuccessGreen,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "EXTRACTING GATE DATA...",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "[System Alert]: Sung Jin-Woo, are you prepared to face the dungeon challenges? Type or call commands below to configure stats.",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                }

                Divider(color = DarkSteelGray, modifier = Modifier.padding(vertical = 4.dp))

                // Suggest macros below
                Text(
                    text = "EXECUTE DIRECTIVE MACROS:",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                val macros = listOf(
                    "Activate daily physical routine!",
                    "Check target level multiplier requirements",
                    "How do I level up my Strengths?"
                )

                macros.forEach { macro ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(DarkSteelGray.copy(alpha = 0.5f))
                            .clickable { onSendPrompt(macro) }
                            .padding(8.dp)
                            .testTag("macro_${macro.substring(0, 10)}")
                    ) {
                        Text(
                            text = "▹ $macro",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Search Input TextField
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatText,
                onValueChange = { chatText = it },
                placeholder = { Text("Query Monarch system assistant...", fontSize = 12.sp, color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = SuccessGreen,
                    unfocusedBorderColor = Color.Gray
                ),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_console_input"),
                singleLine = true
            )

            Button(
                onClick = {
                    if (chatText.isNotBlank()) {
                        onSendPrompt(chatText)
                        chatText = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("ai_console_send")
            ) {
                Icon(Icons.Default.Send, "Query assistant", tint = DbBlack)
            }
        }
    }
}

// ==========================================
// LOOT BOX ANIMATED REVEAL COMPONENT
// ==========================================
@Composable
fun LootBoxArtifactFlipRevealCard(
    item: InventoryItemEntity,
    onClose: () -> Unit
) {
    var flipped by remember { mutableStateOf(false) }

    val rotationY by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(600, easing = LinearOutSlowInEasing),
        label = "FlipAnimation"
    )

    LaunchedEffect(Unit) {
        delay(300)
        flipped = true
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DbCardBg),
        border = BorderStroke(1.5.dp, GoldArmor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 12f * density
            }
            .testTag("loot_reveal_card")
    ) {
        // Since composable rotates, prevent mirror imagery text in 180 flip
        if (rotationY < 90f) {
            // Front side (unrevealed box)
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "UNVEILING ARTIFACT...",
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GoldArmor
                )

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(GoldArmor.copy(0.1f))
                        .border(1.dp, GoldArmor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Unboxing chest glow",
                        tint = GoldArmor,
                        modifier = Modifier.size(48.dp)
                    )
                }
                
                Text(
                    text = "Deciphering monarch signatures...",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )
            }
        } else {
            // Back side (revealed item results) - reverse graphics layer to avoid mirrored text
            Column(
                modifier = Modifier
                    .graphicsLayer { this.rotationY = 180f }
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "EXTRACTION SUCCESS!",
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = SuccessGreen
                )

                Text(
                    text = item.rarity.uppercase() + " GRADE RELIC",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(item.rarityColor())
                )

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(item.rarityColor()).copy(0.15f))
                        .border(1.5.dp, Color(item.rarityColor()), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Loot artifact icon",
                        tint = Color(item.rarityColor()),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Bonus Boost: " + item.statBonus,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    text = item.itemDescription,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .testTag("dismiss_loot_button")
                ) {
                    Text("ADD TO INVENTORY", color = Color.White, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

// ==========================================
// OVERLAY: LEVEL UP ANIMATION BANNER
// ==========================================
@Composable
fun LevelUpOverlay(
    level: Int,
    rank: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DbCardBg),
            border = BorderStroke(2.dp, GoldArmor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("level_up_dialog")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "★ LEVEL UP ★",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = GoldArmor,
                    letterSpacing = 2.sp
                )

                Divider(color = GoldArmor.copy(0.4f))

                Text(
                    text = "[LIMITS BROKEN SUCCESSFULLY]",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "YOUR STRENGTH CONTINUES TO EVOLVE.",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LEVEL", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Text(
                            "$level",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = GoldArmor
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("RANK", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                        Text(
                            rank,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = PurpleGlow
                        )
                    }
                }

                Text(
                    text = "Attributes points scaled. Natural strength increased.",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldArmor),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dismiss_levelup_button")
                ) {
                    Text(
                        text = "ACCEPT MULTIPLIERS",
                        color = DbBlack,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

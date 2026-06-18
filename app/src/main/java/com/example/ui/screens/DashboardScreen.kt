package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.LanguageViewModel
import com.example.data.Achievement
import com.example.data.LeaderboardUser
import com.example.data.Quest
import com.example.engine.ContentGenerator
import com.example.engine.CourseLesson

@Composable
fun DashboardScreen(
    viewModel: LanguageViewModel,
    onNavigateToExplore: () -> Unit,
    onNavigateToLesson: (CourseLesson) -> Unit,
    onNavigateToSrs: () -> Unit,
    onNavigateToPlayground: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val userConfig by viewModel.userConfig.collectAsState()
    val allLessons by viewModel.allLessons.collectAsState()
    val allProgLessons by viewModel.allProgLessons.collectAsState()
    val srsCards by viewModel.srsCards.collectAsState()
    val quests by viewModel.quests.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val leaderboard by viewModel.leaderboard.collectAsState()

    // Dynamically retrieve course catalog based on current selecting configs
    val humanSyllabus = remember(userConfig.selectedHumanLang) {
        ContentGenerator.generateHumanSyllabus(userConfig.selectedHumanLang)
    }
    val progSyllabus = remember(userConfig.selectedProgLang) {
        ContentGenerator.generateProgSyllabus(userConfig.selectedProgLang)
    }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Elegant Custom Title Bar Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Languages 🏛️", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    IconButton(onClick = onNavigateToSettings, modifier = Modifier.testTag("nav_settings_icon")) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.size(28.dp))
                    }
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            // 1. User Header Status Row Card (XP, Level, Streak)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Level Badge
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${userConfig.level}",
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome back, ${userConfig.username}!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                // XP progress level gauge
                                val progressPercent = (userConfig.xp % 100) / 100f
                                Column(modifier = Modifier.padding(top = 4.dp)) {
                                    LinearProgressIndicator(
                                        progress = progressPercent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${userConfig.xp} Total XP", style = MaterialTheme.typography.labelSmall)
                                        Text("${100 - (userConfig.xp % 100)} XP to Next Level", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f))

                        // Streak Flame + quick actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak Flame",
                                    tint = Color(0xFFF97316),
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${userConfig.streak} Day Active Streak ",
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Button(
                                onClick = onNavigateToExplore,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("explore_nav_btn")
                            ) {
                                Text("Select Language")
                            }
                        }
                    }
                }
            }

            // 2. Action Shortcuts Toolbar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShortcutCardButton(
                        title = "Coding IDE",
                        subtitle = "Playground",
                        icon = Icons.Default.Code,
                        color = Color(0xFF334155),
                        textColor = Color.White,
                        modifier = Modifier.weight(1f).testTag("nav_playground_card"),
                        onClick = onNavigateToPlayground
                    )
                    ShortcutCardButton(
                        title = "Glossary & Docs",
                        subtitle = "Library search",
                        icon = Icons.Default.MenuBook,
                        color = Color(0xFF0F766E),
                        textColor = Color.White,
                        modifier = Modifier.weight(1f).testTag("nav_library_card"),
                        onClick = onNavigateToSearch
                    )
                }
            }

            // 3. Spaced Repetition Notification Prompt
            item {
                val dueTime = System.currentTimeMillis()
                val countDue = srsCards.filter { it.nextReviewMs <= dueTime }.size
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToSrs() }
                        .testTag("nav_srs_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Spaced Repetition Deck", fontWeight = FontWeight.Bold)
                            Text(
                                if (countDue > 0) "$countDue card item reviews due now!" else "All cards memorized for today. Review anyway!",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }

            // 4. ACTIVE DYNAMIC LANGUAGE SYLLABUS PATH (Greetings, Variables lessons)
            item {
                Text(
                    text = "Your Syllabus Path: ${userConfig.selectedHumanLang} Course 💬",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            humanSyllabus.forEach { unit ->
                item {
                    Text(
                        text = unit.title.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )
                    Text(
                        text = unit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(unit.lessons) { lesson ->
                    val isCompleted = allLessons.any { it.lessonId == lesson.id && it.completed }
                    LessonRowCard(
                        lesson = lesson,
                        isDone = isCompleted,
                        onClick = { onNavigateToLesson(lesson) }
                    )
                }
            }

            // 5. ACTIVE DYNAMIC PROGRAMMING SYLLABUS PATH
            item {
                Text(
                    text = "Your Syllabus Path: ${userConfig.selectedProgLang} Course 💻",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            progSyllabus.forEach { unit ->
                item {
                    Text(
                        text = unit.title.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )
                    Text(
                        text = unit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(unit.lessons) { lesson ->
                    val isCompleted = allProgLessons.any { it.lessonId == lesson.id && it.completed }
                    LessonRowCard(
                        lesson = lesson,
                        isDone = isCompleted,
                        onClick = { onNavigateToLesson(lesson) }
                    )
                }
            }

            // 6. DAILY QUESTS TRACKER
            item {
                Text(
                    text = "Today's Active Quests 🎯",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            items(quests) { quest ->
                QuestItemCard(quest)
            }

            // 7. LEAGUES LADDER COMPETITION
            item {
                Text(
                    text = "Obsidian Ladder League 🏆",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            items(leaderboard) { rival ->
                LeaderboardRivalCard(rival)
            }

            // 8. UNLOCKED ACHIEVEMENTS LIST
            item {
                Text(
                    text = "Unlocked Achievements 🏆",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            val unlockedAchievements = achievements.filter { it.unlocked }
            if (unlockedAchievements.isEmpty()) {
                item {
                    Text(
                        text = "No achievements unlocked yet. Finish lessons to display badges!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            } else {
                items(unlockedAchievements) { ach ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("achievement_badge_${ach.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(ach.title, fontWeight = FontWeight.Bold)
                                Text(ach.description, style = MaterialTheme.typography.labelSmall)
                                Text("Unlocked on: ${ach.unlockedTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShortcutCardButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(24.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = textColor, style = MaterialTheme.typography.bodyMedium)
                Text(subtitle, color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun LessonRowCard(
    lesson: CourseLesson,
    isDone: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("lesson_row_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(lesson.title, fontWeight = FontWeight.Bold)
                Text("Tap to play exercises stack", style = MaterialTheme.typography.labelSmall)
            }
            if (!isDone) {
                Text(
                    text = "+15 XP",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun QuestItemCard(quest: Quest) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (quest.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("quest_card_${quest.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            if (quest.completed) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.outlineVariant,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (quest.completed) Icons.Default.Check else Icons.Default.Adjust,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (quest.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(quest.title, fontWeight = FontWeight.Bold)
                    Text(quest.description, style = MaterialTheme.typography.labelSmall)
                }
                Text(
                    text = "+${quest.xpReward} XP",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quest progress bar
            val prg = quest.currentValue.toFloat() / quest.targetValue
            LinearProgressIndicator(
                progress = prg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (quest.completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
            ) {
                Text(
                    text = "${quest.currentValue}/${quest.targetValue}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun LeaderboardRivalCard(rival: LeaderboardUser) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (rival.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("rival_card_${rival.username}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(rival.username, fontWeight = FontWeight.Black)
                Text("Level ${rival.level} • Streak ${rival.streak} 🔥", style = MaterialTheme.typography.labelSmall)
            }
            Text(
                "${rival.xp} XP",
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

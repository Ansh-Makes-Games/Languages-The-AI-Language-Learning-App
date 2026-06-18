package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.LanguageViewModel
import com.example.data.SrsCard

@Composable
fun SrsFlashcardsScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit
) {
    val userConfig by viewModel.userConfig.collectAsState()
    val cards by viewModel.srsCards.collectAsState()

    // Filter due cards (nextReviewMs <= currentTimeMs) or let them study any card if due empty
    val currentTime = System.currentTimeMillis()
    val dueCards = cards.filter { it.nextReviewMs <= currentTime }
    val activeDeck = dueCards.ifEmpty { cards } // fallback to full deck if none strictly due

    var activeCardIndex by remember { mutableStateOf(0) }
    var isRevealed by remember { mutableStateOf(false) }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Beautiful Custom Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("srs_back_btn")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Spaced Repetition Review (SM-2) 🧠", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 16.dp))
            // Deck Status Header
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = "SRS info",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        val dueNum = dueCards.size
                        Text(
                            text = if (dueNum > 0) "$dueNum vocabulary items due for active recall" else "Deck fully memorized! Undergoing retention sleep 😴",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Learning session in target language: ${userConfig.selectedHumanLang}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            if (activeDeck.isEmpty()) {
                // Empty state handling
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AutoAwesome, "no cards", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No cards created yet for ${userConfig.selectedHumanLang}.\nTry starting a lesson unit to generate introductory word stacks!",
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (activeCardIndex >= activeDeck.size) {
                // Finished session
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EmojiEvents, "completed deck", modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Session Complete! 🎉", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("You checked all available items inside active scheduled stack. Memory retention rating metrics saved offline.", textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(onClick = { activeCardIndex = 0; isRevealed = false }, modifier = Modifier.testTag("restart_study_btn")) {
                            Text("Re-Practice Deck")
                        }
                    }
                }
            } else {
                // Flash Card active player
                val card = activeDeck[activeCardIndex]

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Item ${activeCardIndex + 1} of ${activeDeck.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Flashcard Card Base
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isRevealed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.55f)
                            .clickable { isRevealed = !isRevealed }
                            .testTag("srs_active_card_box")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "PROMPT",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = card.prompt,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )

                            Divider(modifier = Modifier.padding(vertical = 24.dp))

                            if (!isRevealed) {
                                Text(
                                    text = "Tap Card to Reveal Translation",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text(
                                    text = "TRANSLATION / ANSWER",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = card.answer,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                                if (card.info.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = card.info,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Buttons representing scheduling choices
                    if (isRevealed) {
                        Text(
                            text = "How recallable was this memory item?",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SrsRateButton(
                                label = "Hard",
                                score = 1,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f).testTag("rate_hard_btn"),
                                onClick = {
                                    viewModel.rateSrsCard(card, 1)
                                    isRevealed = false
                                    activeCardIndex++
                                }
                            )
                            SrsRateButton(
                                label = "Good",
                                score = 3,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f).testTag("rate_good_btn"),
                                onClick = {
                                    viewModel.rateSrsCard(card, 3)
                                    isRevealed = false
                                    activeCardIndex++
                                }
                            )
                            SrsRateButton(
                                label = "Easy",
                                score = 5,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f).testTag("rate_easy_btn"),
                                onClick = {
                                    viewModel.rateSrsCard(card, 5)
                                    isRevealed = false
                                    activeCardIndex++
                                }
                            )
                        }
                    } else {
                        Button(
                            onClick = { isRevealed = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reveal_btn_card")
                        ) {
                            Text("Reveal Translation Answer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SrsRateButton(
    label: String,
    score: Int,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text("Rating $score", style = MaterialTheme.typography.labelSmall)
        }
    }
}

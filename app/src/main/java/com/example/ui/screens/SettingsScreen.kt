package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.LanguageViewModel

@Composable
fun SettingsScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit
) {
    val userConfig by viewModel.userConfig.collectAsState()
    var geminiKeyInput by remember { mutableStateOf(userConfig.geminiApiKey) }
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Elegant Custom Title Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("settings_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("App Preferences & Settings ⚙️", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 12.dp))
            }
            // 1. Theme Configuration Panel
            item {
                Text(
                    text = "Aesthetic Styles Theme Selection",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeOptionChip(
                        name = "Classic Mint",
                        isSelected = userConfig.selectedTheme == "classic",
                        modifier = Modifier.weight(1f).testTag("theme_classic"),
                        onClick = { viewModel.updateTheme("classic") }
                    )
                    ThemeOptionChip(
                        name = "Cyber Obsidian",
                        isSelected = userConfig.selectedTheme == "cyber",
                        modifier = Modifier.weight(1f).testTag("theme_cyber"),
                        onClick = { viewModel.updateTheme("cyber") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeOptionChip(
                        name = "Earth Sage",
                        isSelected = userConfig.selectedTheme == "earth",
                        modifier = Modifier.weight(1f).testTag("theme_earth"),
                        onClick = { viewModel.updateTheme("earth") }
                    )
                    ThemeOptionChip(
                        name = "Slate Grey",
                        isSelected = userConfig.selectedTheme == "slate",
                        modifier = Modifier.weight(1f).testTag("theme_slate"),
                        onClick = { viewModel.updateTheme("slate") }
                    )
                }
            }

            // 2. Accessibility Suite Settings
            item {
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Accessibility & Legibility Suite",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Dyslexic Mode Configuration
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dyslexia Friendly Font", fontWeight = FontWeight.Bold)
                            Text("Toggles text outputs inside highly readable monospaced font sizes.", style = MaterialTheme.typography.labelSmall)
                        }
                        Switch(
                            checked = userConfig.isDyslexicMode,
                            onCheckedChange = { viewModel.toggleDyslexicMode(it) },
                            modifier = Modifier.testTag("dyslexic_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Text Scaling Configuration
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Display Text Scale Multiplier", fontWeight = FontWeight.Bold)
                                Text("Active zoom index for users requiring large letters.", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "%.1fx".format(userConfig.textScale),
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = userConfig.textScale,
                            onValueChange = { viewModel.setTextScale(it) },
                            valueRange = 0.8f..1.5f,
                            steps = 6,
                            modifier = Modifier.testTag("text_scale_slider")
                        )
                    }
                }
            }

            // 3. Optional Advanced Gemini Settings
            item {
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Advanced Explanation AI (Optional)",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Connect Google Gemini API",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Generate advanced granular explanations of errors or grammatical rules. Requires a free Gemini model key.",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = geminiKeyInput,
                            onValueChange = { geminiKeyInput = it },
                            label = { Text("Gemini API Key ID") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val curr = userConfig
                                        val isEnabled = geminiKeyInput.isNotBlank()
                                        viewModel.saveUserConfig(curr.copy(geminiApiKey = geminiKeyInput, isGeminiEnabled = isEnabled))
                                    },
                                    modifier = Modifier.testTag("gemini_key_save_btn")
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = "Save Key")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 4. Offline Backups and Local Reset
            item {
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Local Storage & Migration backups",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f).testTag("wipe_db_btn")
                    ) {
                        Text("Reset All Progress")
                    }
                }
            }
        }

        // Wipe / Reset Confirmation Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Wipe Local Storage Database?") },
                text = { Text("This will permanently delete all earned XP, levels, daily goals progress, achievements, saved projects and SRS decks history locally. This cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.resetProgressData()
                            showResetDialog = false
                        },
                        modifier = Modifier.testTag("confirm_wipe_btn")
                    ) {
                        Text("Confirm Wipe", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ThemeOptionChip(
    name: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

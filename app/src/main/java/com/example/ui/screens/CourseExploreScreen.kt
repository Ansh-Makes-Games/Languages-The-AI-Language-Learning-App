package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.engine.ContentGenerator

@Composable
fun CourseExploreScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit
) {
    val userConfig by viewModel.userConfig.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Human Languages, 1: Programming Languages
    var searchFilter by remember { mutableStateOf("") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Beautiful Custom Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("explore_back_btn")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Explore Courses 🚀", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 16.dp))

            // Search Input Block
            OutlinedTextField(
                value = searchFilter,
                onValueChange = { searchFilter = it },
                label = { Text("Search for any language...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchFilter.isNotEmpty()) {
                        IconButton(onClick = { searchFilter = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("course_search_input")
            )

            // Switch Tab between Human vs Programming courses
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Human Living 🗣️", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_human_lang")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Code & Devs 💻", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_prog_lang")
                )
            }

            // Grid catalog matching selection lists
            if (selectedTab == 0) {
                val languages = ContentGenerator.HumanLanguages.filter {
                    it.contains(searchFilter, ignoreCase = true)
                }
                Text(
                    text = "Conversational Fluency Matrix (${languages.size})",
                    style = MaterialTheme.styleFactorTitle(),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(languages) { lang ->
                        val isActive = userConfig.selectedHumanLang.lowercase() == lang.lowercase()
                        LanguageCard(
                            name = lang,
                            badge = if (isActive) "ACTIVE 🎓" else "CEFR A1-C2",
                            icon = Icons.Default.Language,
                            isSelected = isActive,
                            onClick = { 
                                viewModel.changeHumanLanguage(lang)
                                onNavigateBack()
                            }
                        )
                    }
                }
            } else {
                val codingLangs = ContentGenerator.ProgrammingLanguages.filter {
                    it.contains(searchFilter, ignoreCase = true)
                }
                Text(
                    text = "Software Engineering Curriculums (${codingLangs.size})",
                    style = MaterialTheme.styleFactorTitle(),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 140.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(codingLangs) { lang ->
                        val isActive = userConfig.selectedProgLang.lowercase() == lang.lowercase()
                        LanguageCard(
                            name = lang,
                            badge = if (isActive) "ACTIVE ⚡" else "Full Syllabus",
                            icon = Icons.Default.Code,
                            isSelected = isActive,
                            onClick = { 
                                viewModel.changeProgrammingLanguage(lang)
                                onNavigateBack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageCard(
    name: String,
    badge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 6.dp else 2.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("lang_card_$name")
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(36.dp)
                )
            }

            Text(
                text = name,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MaterialTheme.styleFactorTitle() = typography.titleMedium.copy(
    fontWeight = FontWeight.Black,
    color = colorScheme.secondary
)

package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.LanguageViewModel

@Composable
fun SearchLibraryScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val libraryItems = remember {
        listOf(
            LibraryItem(
                category = "Grammar 📝",
                title = "Spanish Noun Genders",
                details = "In Spanish, nouns are either masculine or feminine. Masculine nouns usually end in '-o' (el libro) and take the article 'el'. Feminine nouns usually end in '-a' (la mesa) and take the article 'la'.",
                keywords = listOf("spanish", "noun", "el", "la", "gender")
            ),
            LibraryItem(
                category = "Cheatsheet 💻",
                title = "Python List Methods",
                details = "Use 'items.append(x)' to add an element. Use 'items.remove(y)' to excise a specific value. Query elements counting length with 'len(items)'. Slice matrices with 'items[start:end]'.",
                keywords = listOf("python", "list", "append", "slice", "len")
            ),
            LibraryItem(
                category = "Vocabulary 🗣️",
                title = "French Essential Verbs",
                details = "1. Être (to be): Je suis, Tu es, Il/Elle est.\n2. Avoir (to have): J'ai, Tu as, Il/Elle a.\n3. Aller (to go): Je vais, Tu vas, Il/Elle va.",
                keywords = listOf("french", "verb", "etre", "avoir", "aller", "conjugation")
            ),
            LibraryItem(
                category = "Cheatsheet 💻",
                title = "SQL SELECT Queries",
                details = "Extract tables data with 'SELECT columns FROM table;'. Filter rows output results matching attributes with 'WHERE condition;'. Order rows sequentially using 'ORDER BY column;'.",
                keywords = listOf("sql", "select", "where", "filter", "database")
            ),
            LibraryItem(
                category = "Grammar 📝",
                title = "German Cases & Nominative",
                details = "German has 4 grammatical cases: Nominative (subject), Accusative (direct object), Dative (indirect object), and Genitive (possessive). Masculine articles change: der -> den -> dem -> des.",
                keywords = listOf("german", "case", "article", "nominative", "accusative")
            ),
            LibraryItem(
                category = "Cheatsheet 💻",
                title = "JavaScript Arrow Functions",
                details = "Define a concise lambda expression with: 'const multiply = (x, y) => x * y;'. Binds scope lexically automatically in dynamic environments.",
                keywords = listOf("js", "javascript", "arrow", "function", "lambda")
            )
        )
    }

    val filteredList = libraryItems.filter { item ->
        item.title.contains(searchQuery, ignoreCase = true) ||
                item.details.contains(searchQuery, ignoreCase = true) ||
                item.keywords.any { it.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Elegant Custom Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("search_back_btn")) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Offline Reference Library 📚", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 16.dp))
            // Search Input Block
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search glossary, grammar, or cheatsheets...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("library_search_field")
            )

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No reference topics match: \"$searchQuery\"", fontWeight = FontWeight.Bold)
                        Text("Try search keywords like 'German', 'SQL' or 'Python'.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredList) { item ->
                        LibraryCardItem(item)
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryCardItem(item: LibraryItem) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().testTag("lib_item_${item.title}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.details,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

data class LibraryItem(
    val category: String,
    val title: String,
    val details: String,
    val keywords: List<String>
)

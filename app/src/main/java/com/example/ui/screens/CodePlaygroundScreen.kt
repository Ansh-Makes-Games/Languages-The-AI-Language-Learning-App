package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.LanguageViewModel
import com.example.engine.CodeSimulator
import kotlinx.coroutines.launch

@Composable
fun CodePlaygroundScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit
) {
    val userConfig by viewModel.userConfig.collectAsState()
    val savedProjects by viewModel.savedProjects.collectAsState()

    val scope = rememberCoroutineScope()
    var aiRefactorExplanationState by remember { mutableStateOf<String?>(null) }
    var isLoadingAiRefactorExplanation by remember { mutableStateOf(false) }

    val currentLang = userConfig.selectedProgLang

    // Define initial code templates based on selected programming language
    val templates = remember(currentLang) {
        when (currentLang.lowercase()) {
            "python" -> listOf(
                CodeTemplate(
                    "Factorial calculation",
                    "python",
                    "# Python factorial loop\nx = 5\nfactorial = 1\nfor i in range(1, 6):\n  factorial = factorial * i\nprint(\"Factorial calculation:\")\nprint(factorial)"
                ),
                CodeTemplate(
                    "Variable aggregation",
                    "python",
                    "x = 10\ny = 25\nprint(\"Aggregated coordinates:\")\nprint(x + y)"
                )
            )
            "javascript", "typescript" -> listOf(
                CodeTemplate(
                    "Arithmetic operations",
                    "javascript",
                    "// JS variables operations\nconst first = 40;\nconst second = 60;\nconsole.log(first + second);"
                ),
                CodeTemplate(
                    "Greetings String",
                    "javascript",
                    "let greeting = \"Hello, World!\";\nconsole.log(greeting);"
                )
            )
            "sql" -> listOf(
                CodeTemplate(
                    "Standard users selector",
                    "sql",
                    "SELECT * FROM students;"
                ),
                CodeTemplate(
                    "Filtered students quiz",
                    "sql",
                    "SELECT name, score FROM students WHERE score > 80;"
                )
            )
            else -> listOf(
                CodeTemplate(
                    "Hello world",
                    currentLang.lowercase(),
                    "// Hello World template for $currentLang\nprint(\"Hello, World!\")"
                )
            )
        }
    }

    var editorCode by remember { mutableStateOf(templates.firstOrNull()?.code ?: "") }
    var consoleOutput by remember { mutableStateOf("[Console Ready - Click RUN SCRIPT to evaluate your code]") }
    var detectedVariables by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var projectTitleSave by remember { mutableStateOf("") }
    var showSaveDialog by remember { mutableStateOf(false) }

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
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("playground_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go Back")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Code Playground ($currentLang) 🧪", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 12.dp))
            }
            // 1. Template selectors row
            item {
                Text(
                    text = "Select Starter Code Template:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    templates.forEach { temp ->
                        FilterChip(
                            selected = false,
                            onClick = { editorCode = temp.code },
                            label = { Text(temp.title) },
                            modifier = Modifier.testTag("temp_chip_${temp.title}")
                        )
                    }
                }
            }

            // 2. Monospace Code Area with nice simulated lines numbers
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Source Code Editor", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp)) {
                            // line numbers column
                            val linesCount = editorCode.split("\n").size
                            Column(
                                modifier = Modifier
                                    .padding(end = 12.dp, top = 8.dp)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.End
                            ) {
                                for (i in 1..maxOf(1, linesCount)) {
                                    Text(
                                        text = "$i",
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            // real text area editor input field
                            OutlinedTextField(
                                value = editorCode,
                                onValueChange = { editorCode = it },
                                placeholder = { Text("# Type your code here...") },
                                textStyle = LocalTextStyle.current.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize
                                ),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("code_editor_field")
                            )
                        }
                    }
                }
            }

            // 3. Command Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.executeCodeInPlayground(currentLang, editorCode) { result ->
                                consoleOutput = if (result.success) {
                                    result.output
                                } else {
                                    "Error: ${result.error.orEmpty()}"
                                }
                                detectedVariables = result.variables
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("run_script_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RUN SCRIPT", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            // basic formatter to strip leading spacings and semicolons properly
                            val lines = editorCode.split("\n").map { line ->
                                var trimmed = line
                                if (line.endsWith(";;")) {
                                    trimmed = line.dropLast(1)
                                }
                                trimmed
                            }
                            editorCode = lines.joinToString("\n")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("format_code_btn")
                    ) {
                        Text("Format")
                    }

                    OutlinedButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_script_btn")
                    ) {
                        Text("Save")
                    }
                }
            }

            // 4. Black simulated retro stdout console output
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF10B981))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Execution Console / stdout", color = Color(0xFFE2E8F0), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = consoleOutput,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF34D399),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth()
                        )

                            // If variables traced, display them
                        if (detectedVariables.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Variable Traces Index:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Transparent),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                detectedVariables.forEach { (k, v) ->
                                    val safeV = if (v.startsWith("[")) v else "\"$v\""
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text("$k = $safeV", fontFamily = FontFamily.Monospace, color = Color(0xFF60A5FA)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Companion Analysis & Review Panel
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Code Companion Analysis 🧠", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        if (isLoadingAiRefactorExplanation) {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("AI Coach assembles & refactors...", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        } else if (aiRefactorExplanationState != null) {
                            Text(
                                aiRefactorExplanationState!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { aiRefactorExplanationState = null },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline)
                            ) {
                                Text("Clear Analysis")
                            }
                        } else {
                            Text(
                                "Request the AI Companion to compile, analyze, refactor, and explain style recommendations for your code sandbox script.",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Button(
                                onClick = {
                                    isLoadingAiRefactorExplanation = true
                                    scope.launch {
                                        val prompt = """
                                            Analyze the following code snippet and execution output.
                                            Tell me if there are bugs, suggest high-quality software style updates, and explain the performance characteristics.
                                            
                                            Language: $currentLang
                                            Source Code:
                                            $editorCode
                                            
                                            Console Run Output:
                                            $consoleOutput
                                        """.trimIndent()
                                        aiRefactorExplanationState = com.example.engine.GeminiGenerator.generateContent(
                                            apiKey = userConfig.geminiApiKey.ifBlank { com.example.BuildConfig.GEMINI_API_KEY },
                                            systemInstruction = "You are an elite developer developer-architect and expert compiler educator. Give crisp, precise, elegant reviews and suggested optimized code versions.",
                                            prompt = prompt
                                        )
                                        isLoadingAiRefactorExplanation = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("ai_explain_code_btn")
                            ) {
                                Text("Analyze & Refactor Code 🧠", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. Local projects lists
            item {
                Text(
                    text = "Saved Sandbox Projects (${savedProjects.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            if (savedProjects.isEmpty()) {
                item {
                    Text(
                        text = "No saved projects found in offline db database.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            } else {
                items(savedProjects, key = { it.id }) { proj ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editorCode = proj.code
                                consoleOutput = "[Loaded project: ${proj.projectName}]"
                                detectedVariables = emptyMap()
                            }
                            .testTag("saved_proj_${proj.projectName}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Article, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proj.projectName, fontWeight = FontWeight.Bold)
                                Text("${proj.language.uppercase()} • Tap to open", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(
                                onClick = { viewModel.deleteProject(proj.id) },
                                modifier = Modifier.testTag("delete_proj_${proj.projectName}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // Save project pop up dialog
        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text("Save Sandbox Project") },
                text = {
                    Column {
                        Text("Enter a descriptive filename:")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = projectTitleSave,
                            onValueChange = { projectTitleSave = it },
                            placeholder = { Text("e.g. MyFactorialRunner") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("save_title_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (projectTitleSave.isNotBlank()) {
                                viewModel.saveProject(projectTitleSave, editorCode, currentLang)
                                projectTitleSave = ""
                                showSaveDialog = false
                            }
                        },
                        modifier = Modifier.testTag("dialog_confirm_save_btn")
                    ) {
                        Text("Confirm Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

data class CodeTemplate(
    val title: String,
    val language: String,
    val code: String
)

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.LanguageViewModel
import com.example.engine.ExerciseType
import com.example.engine.LessonExercise
import kotlinx.coroutines.launch

@Composable
fun LessonScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit
) {
    val activeLesson by viewModel.activeLesson.collectAsState()
    val exerciseIndex by viewModel.exerciseIndex.collectAsState()
    val userAnswers by viewModel.userAnswers.collectAsState()
    val selectedWordOrderList by viewModel.selectedWordOrderList.collectAsState()
    val isAnswerChecked by viewModel.isAnswerChecked.collectAsState()
    val feedbackMessage by viewModel.feedbackMessage.collectAsState()

    val userConfig by viewModel.userConfig.collectAsState()
    val scope = rememberCoroutineScope()
    var aiExplanationState by remember { mutableStateOf<String?>(null) }
    var isLoadingAiExplanation by remember { mutableStateOf(false) }

    LaunchedEffect(exerciseIndex) {
        aiExplanationState = null
        isLoadingAiExplanation = false
    }

    val lesson = activeLesson ?: return

    val exercises = lesson.exercises
    if (exercises.isEmpty()) {
        onNavigateBack()
        return
    }

    val currentExercise = exercises[exerciseIndex]
    val progress = (exerciseIndex.toFloat() / exercises.size)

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
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("lesson_close_btn")) {
                    Icon(Icons.Default.Close, contentDescription = "Close Lesson")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(lesson.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(bottom = 16.dp))
            // Linear Progress Indicator representing course progress
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${exerciseIndex + 1}/${exercises.size}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Exercise Prompt Box
            Text(
                text = currentExercise.prompt,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Dynamic exercise container based on Exercise Type
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Code block if syntax context exists (for coding unit lessons)
                if (currentExercise.context.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Code, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("CODE EXCERPT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentExercise.context,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Question Inputs depending on matching configurations
                when (currentExercise.type) {
                    ExerciseType.WORD_ORDER -> {
                        WordScrambleOrderLayout(
                            allWords = currentExercise.options,
                            selectedWords = selectedWordOrderList,
                            onWordToggled = { viewModel.toggleWordInOrder(it) }
                        )
                    }
                    else -> {
                        // Standard Multiple Choice options
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(currentExercise.options) { option ->
                                val isSelected = userAnswers.contains(option)
                                ChoiceRowCard(
                                    text = option,
                                    isSelected = isSelected,
                                    onClick = {
                                        if (!isAnswerChecked) {
                                            viewModel.selectUserAnswer(option)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Correctness Feedback / Answer Sheet
            if (isAnswerChecked) {
                val isCorrect = feedbackMessage?.startsWith("Correct") == true
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) Color(0xFFE6F4EA) else Color(0xFFFCE8E6)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = if (isCorrect) Color(0xFF137333) else Color(0xFFC5221F),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCorrect) "Fantastic! Correct. ✨" else "Incorrect Match",
                                fontWeight = FontWeight.Black,
                                color = if (isCorrect) Color(0xFF137333) else Color(0xFFC5221F),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = feedbackMessage.orEmpty().substringAfter("\n").trim(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        
                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                        
                        if (isLoadingAiExplanation) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("AI Coach is analyzing...", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        } else if (aiExplanationState != null) {
                            Column {
                                Text(
                                    text = "AI Deep Coaching Explanation 🧠",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = aiExplanationState!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    isLoadingAiExplanation = true
                                    scope.launch {
                                        val promptText = """
                                            Analyze this educational exercise and explain precisely why the selected answer is correct or incorrect, and provide helpful learning mnemonics.
                                            
                                            Lesson Title: ${lesson.title}
                                            Question Prompt: ${currentExercise.prompt}
                                            Context (Code or Phrase): ${currentExercise.context}
                                            All Available Options: ${currentExercise.options.joinToString(", ")}
                                            User selected answer: ${if (currentExercise.type == ExerciseType.WORD_ORDER) selectedWordOrderList.joinToString(" ") else userAnswers.joinToString(", ")}
                                            Result Status: ${if (isCorrect) "CORRECT" else "INCORRECT"}
                                        """.trimIndent()
                                        
                                        aiExplanationState = com.example.engine.GeminiGenerator.generateContent(
                                            apiKey = userConfig.geminiApiKey.ifBlank { com.example.BuildConfig.GEMINI_API_KEY },
                                            systemInstruction = "You are an elite, world-class linguistic professor and programming compiler educator. Give incredibly precise, concise, and clear coaching feedback.",
                                            prompt = promptText
                                        )
                                        isLoadingAiExplanation = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("ai_explain_lesson_btn")
                            ) {
                                Text("Ask AI Coach to Explain 🧠", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        viewModel.progressNextExercise(onComplete = onNavigateBack)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("lesson_continue_btn")
                ) {
                    Text("Continue Journey")
                }
            } else {
                val hasSelection = when (currentExercise.type) {
                    ExerciseType.WORD_ORDER -> selectedWordOrderList.isNotEmpty()
                    else -> userAnswers.isNotEmpty()
                }

                Button(
                    onClick = { viewModel.checkExerciseAnswer() },
                    enabled = hasSelection,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("lesson_check_btn")
                ) {
                    Text("Verify Selection")
                }
            }
        }
    }
}

@Composable
fun ChoiceRowCard(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("option_$text")
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordScrambleOrderLayout(
    allWords: List<String>,
    selectedWords: List<String>,
    onWordToggled: (String) -> Unit
) {
    Column {
        Text(
            text = "Tap the scattered words to construct the proper translation:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 1. Chosen words panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            if (selectedWords.isEmpty()) {
                Text(
                    text = "No words selected yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedWords.forEach { word ->
                        WordChipItem(text = word, isSelected = true) { onWordToggled(word) }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Scattered choices panel
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            allWords.forEach { word ->
                val alreadySelected = selectedWords.contains(word)
                if (!alreadySelected) {
                    WordChipItem(text = word, isSelected = false) { onWordToggled(word) }
                } else {
                    // Gray placeholder of used chip placeholder to maintain length ratios
                    Box(
                        modifier = Modifier
                            .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(text = word, color = Color.Transparent)
                    }
                }
            }
        }
    }
}

@Composable
fun WordChipItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        modifier = Modifier.testTag("word_chip_$text")
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

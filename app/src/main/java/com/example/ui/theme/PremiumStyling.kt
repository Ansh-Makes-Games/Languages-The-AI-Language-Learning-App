package com.example.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

// --- PREMIUM DESIGN STYLES & EFFECT MODIFIERS ---

/**
 * Glassmorphic style modifier mimicking frosted translucent glass with light-refracting edge.
 */
fun Modifier.premiumGlass(
    backgroundColor: Color = Color(0x33FFFFFF),
    borderColor: Color = Color(0x26FFFFFF),
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 8.dp
): Modifier = this
    .shadow(elevation, shape = RoundedCornerShape(cornerRadius), clip = false)
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                backgroundColor.copy(alpha = backgroundColor.alpha * 1.2f),
                backgroundColor.copy(alpha = backgroundColor.alpha * 0.7f)
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                borderColor,
                borderColor.copy(alpha = borderColor.alpha * 0.2f),
                borderColor
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

/**
 * Skeuomorphic tactile hardware effect modifier.
 * Incorporates vertically graded shadows, simulated metal/plastic gradient surface, and highlight refraction.
 */
fun Modifier.premiumSkeuomorphic(
    surfaceColor: Color,
    isPressed: Boolean = false,
    cornerRadius: Dp = 12.dp
): Modifier = this
    .drawBehind {
        val width = size.width
        val height = size.height
        val cornerRad = cornerRadius.toPx()

        // 1. Draw outer deep dark drop-shadow if elevated
        if (!isPressed) {
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.25f),
                topLeft = Offset(2f, 4f),
                size = size,
                cornerRadius = CornerRadius(cornerRad),
                style = Stroke(width = 4f)
            )
        }

        // 2. Vertically graded metallic finish background
        val gradColors = if (isPressed) {
            listOf(
                surfaceColor.darken(0.18f),
                surfaceColor.darken(0.08f),
                surfaceColor
            )
        } else {
            listOf(
                surfaceColor.lighten(0.12f),
                surfaceColor,
                surfaceColor.darken(0.15f)
            )
        }

        drawRoundRect(
            brush = Brush.verticalGradient(gradColors),
            cornerRadius = CornerRadius(cornerRad)
        )

        // 3. Crisp inner drop shadow/highlight line to simulate premium precision chamfer
        val borderHighlight = if (isPressed) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.25f)
        drawRoundRect(
            color = borderHighlight,
            topLeft = Offset(if (isPressed) 1f else 0f, if (isPressed) 1f else 0f),
            size = size,
            cornerRadius = CornerRadius(cornerRad),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
    .clip(RoundedCornerShape(cornerRadius))

/**
 * Claymorphic style modifier mimicking organic, friendly volumetric 3D pillow designs.
 * Incorporates smooth pastel fields with dual-layered highlights and deep soft shadows.
 */
fun Modifier.premiumClaymorphic(
    clayColor: Color,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 10.dp
): Modifier = this
    .shadow(elevation, shape = RoundedCornerShape(cornerRadius), clip = false)
    .background(clayColor, shape = RoundedCornerShape(cornerRadius))
    .drawWithContent {
        // Draw the default component content
        drawContent()

        val cornerRad = cornerRadius.toPx()
        // Overlay inner 3D glow highlights (Top-Left inner white sheen)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
            size = size.copy(width = size.width - 6.dp.toPx(), height = size.height - 6.dp.toPx()),
            cornerRadius = CornerRadius(cornerRad),
            style = Stroke(width = 3.dp.toPx())
        )
        // Overlay deep inner shadow (Bottom-Right inner dark rim)
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.15f),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = size,
            cornerRadius = CornerRadius(cornerRad),
            style = Stroke(width = 2.dp.toPx())
        )
    }

// --- UTILITY EXTENSIONS ---
private fun Color.darken(factor: Float): Color {
    return Color(
        red = (this.red * (1f - factor)).coerceIn(0f, 1f),
        green = (this.green * (1f - factor)).coerceIn(0f, 1f),
        blue = (this.blue * (1f - factor)).coerceIn(0f, 1f),
        alpha = this.alpha
    )
}

private fun Color.lighten(factor: Float): Color {
    return Color(
        red = (this.red + (1f - this.red) * factor).coerceIn(0f, 1f),
        green = (this.green + (1f - this.green) * factor).coerceIn(0f, 1f),
        blue = (this.blue + (1f - this.blue) * factor).coerceIn(0f, 1f),
        alpha = this.alpha
    )
}

// --- RETENTION LOADERS (COGNITIVE PSYCHOLOGY) ---

/**
 * The Neural Consolidation Pacing Ring:
 * geometric core breathing cycle (4s expand, 1s hold, 4s contract) with calm emerald/aqua neon waves.
 */
@Composable
fun NeuralConsolidationPacingRing(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pacing_ring")
    
    // Smooth 9-second cycle (4s expand + 1s hold + 4s contract)
    val animatorSec = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 9f,
        animationSpec = infiniteTransitionSpec(9000),
        label = "seconds"
    )

    val scale by remember {
        derivedStateOf {
            val t = animatorSec.value
            when {
                t < 4f -> { // Expand (0.4f to 1.0f)
                    val progress = t / 4f
                    0.4f + 0.6f * sin(progress * (Math.PI / 2).toFloat())
                }
                t < 5f -> { // Hold
                    1.0f
                }
                else -> { // Contract (1.0f back to 0.4f)
                    val progress = (t - 5f) / 4f
                    0.4f + 0.6f * cos(progress * (Math.PI / 2).toFloat())
                }
            }
        }
    }

    val rotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteTransitionSpec(12000),
        label = "rotation"
    )

    val opacity = infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteTransitionSpec(3000),
        label = "opacity"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .drawBehind {
                    val center = Offset(size.width / 2, size.height / 2)
                    val baseRadius = size.minDimension / 3
                    val activeRadius = baseRadius * scale

                    // Draw glowing cyber backgrounds
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF00FFCC).copy(alpha = 0.15f * opacity.value),
                                Color(0xFF10B981).copy(alpha = 0.02f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = activeRadius * 1.5f
                        )
                    )

                    // Draw outer pulsing wave ring
                    drawCircle(
                        color = Color(0xFF00FFCC).copy(alpha = 0.4f * opacity.value),
                        radius = activeRadius,
                        center = center,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Draw inner core mandala geometric rings
                    for (i in 1..3) {
                        val ringRad = activeRadius * (i * 0.25f)
                        drawCircle(
                            color = Color(0xFF10B981).copy(alpha = 0.15f * i),
                            radius = ringRad,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), rotation.value))
                        )
                    }

                    // Rotating node orbits
                    val nodeCount = 5
                    for (n in 0 until nodeCount) {
                        val angle = (rotation.value + (n * (360f / nodeCount))) * (Math.PI / 180f)
                        val orbitX = center.x + activeRadius * cos(angle).toFloat()
                        val orbitY = center.y + activeRadius * sin(angle).toFloat()

                        drawCircle(
                            color = Color(0xFF00FFCC),
                            radius = 6.dp.toPx(),
                            center = Offset(orbitX, orbitY)
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Calm breathing instructions
            val t = animatorSec.value
            val breatheLabel = when {
                t < 4f -> "Breathe In 🌊"
                t < 5f -> "Hold Pace 🧘‍♀️"
                else -> "Breathe Out 🌱"
            }
            Text(
                text = breatheLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00FFCC),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Consolidating neural synaphetic registers...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Synchronizing breathing cycles aligns vocabulary retention matrices.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp).padding(top = 4.dp)
        )
    }
}

private fun infiniteTransitionSpec(duration: Int): InfiniteRepeatableSpec<Float> {
    return infiniteRepeatable(
        animation = tween(duration, easing = LinearEasing),
        repeatMode = RepeatMode.Restart
    )
}

/**
 * The Progress Tracer Stream Engine:
 * Flowing geometric node tracing animations paired with automated typing sub-text readouts.
 */
@Composable
fun ProgressTracerStreamEngine(
    modifier: Modifier = Modifier
) {
    val logs = listOf(
        "Analyzing AST parse branches for grammatical dependencies...",
        "Evaluating vocabulary token retrieval weights...",
        "Compiling local dynamic lexical dictionary matrices...",
        "Generating space-repetition review decay curves...",
        "Validating sandbox memory segment mapping...",
        "Tracing local compiler output streams for diagnostic analysis...",
        "Optimizing neural retention weight logs..."
    )

    var currentLogIndex by remember { mutableStateOf(0) }
    var runningLog by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val fullText = logs[currentLogIndex]
            runningLog = ""
            for (char in fullText) {
                runningLog += char
                delay(35)
            }
            delay(1200)
            currentLogIndex = (currentLogIndex + 1) % logs.size
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "tracer_stream")
    val lineOffset = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "line_offset"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Connecting node network canvas
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val width = size.width
            val height = size.height

            // 1. Draw horizontal trace network wireframes
            val path = Path().apply {
                moveTo(0f, height * 0.5f)
                cubicTo(
                    width * 0.25f, height * 0.2f,
                    width * 0.75f, height * 0.8f,
                    width, height * 0.5f
                )
            }

            // Draw base trace line
            drawPath(
                path = path,
                color = Color(0x2238BDF8),
                style = Stroke(width = 2.dp.toPx())
            )

            // 2. Draw flowing particles/nodes
            val measurePath = PathMeasure()
            measurePath.setPath(path, false)
            val pathLength = measurePath.length

            for (particle in 0..2) {
                val progress = (lineOffset.value + (particle * 0.33f)) % 1f
                val distance = progress * pathLength
                val pos = measurePath.getPosition(distance)

                // Particle glow aura
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.25f),
                    radius = 12.dp.toPx(),
                    center = pos
                )
                // Particle inner core
                drawCircle(
                    color = Color(0xFF38BDF8),
                    radius = 4.dp.toPx(),
                    center = pos
                )
            }

            // Draw network hub vertices
            val hubs = listOf(
                Offset(width * 0.15f, height * 0.43f),
                Offset(width * 0.45f, height * 0.35f),
                Offset(width * 0.85f, height * 0.57f)
            )
            for (hub in hubs) {
                drawCircle(
                    color = Color(0xFF00FFCC).copy(alpha = 0.5f),
                    radius = 6.dp.toPx(),
                    center = hub,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF00FFCC).copy(alpha = 0.15f),
                    radius = 16.dp.toPx(),
                    center = hub
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom typewriter compiler readouts
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = Color(0x3338BDF8),
                    shape = RoundedCornerShape(8.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0E17)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ENVIRONMENT TRACER ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8),
                        fontFamily = FontFamily.Monospace
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.Green, RoundedCornerShape(4.dp))
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$ " + runningLog,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0),
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// --- CORE COMPREHENSIVE SCREEN STATE MATRIX CONTAINER ---

enum class MatrixScreenState {
    ACTIVE,
    EMPTY,
    ERROR,
    LOADING
}

enum class LoadingEngineType {
    NEURAL_PACING_RING,
    PROGRESS_TRACER_STREAM
}

/**
 * Premium Wrapper holding the 4 mandated states (Active, Empty, Error, Loading) for any container hierarchy.
 */
@Composable
fun PremiumScreenStateMatrixContainer(
    state: MatrixScreenState,
    loadingType: LoadingEngineType = LoadingEngineType.NEURAL_PACING_RING,
    onSeedSampleAction: (() -> Unit)? = null,
    onRecoverAction: (() -> Unit)? = null,
    emptyTitle: String = "No Records Discovered offline",
    emptyDescription: String = "The database context matches zero records. Populate content seed cards to kick off your microtraining.",
    errorDescription: String = "Internal execution compilation path dropped or connection timed out.",
    activeContent: @Composable () -> Unit
) {
    when (state) {
        MatrixScreenState.ACTIVE -> {
            activeContent()
        }
        MatrixScreenState.LOADING -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (loadingType == LoadingEngineType.NEURAL_PACING_RING) {
                    NeuralConsolidationPacingRing()
                } else {
                    ProgressTracerStreamEngine()
                }
            }
        }
        MatrixScreenState.EMPTY -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premiumClaymorphic(
                            clayColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            cornerRadius = 24.dp
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                    RoundedCornerShape(36.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = "Empty indices",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = emptyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = emptyDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        if (onSeedSampleAction != null) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = onSeedSampleAction,
                                modifier = Modifier
                                    .premiumSkeuomorphic(MaterialTheme.colorScheme.primary)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Text("Seed Sample Database Content Matrix Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        MatrixScreenState.ERROR -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .premiumGlass(
                            backgroundColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                            cornerRadius = 20.dp
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                                    RoundedCornerShape(36.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = "Error warnings",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Sandbox Runtime Interrupted",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = errorDescription,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        // Clear diagnostic tracing tag
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "DIAG_TRACE_ID: ERR_COMP_PATH_TIMEOUT_REF_0x20F9",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.5f),
                            fontFamily = FontFamily.Monospace
                        )

                        if (onRecoverAction != null) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = onRecoverAction,
                                modifier = Modifier
                                    .premiumSkeuomorphic(MaterialTheme.colorScheme.error)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Re-initialize Core Local Runtime Environment Handshaking", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tactical floating simulator controls to toggle screens between the 4 required states.
 */
@Composable
fun PremiumStateControls(
    currentState: MatrixScreenState,
    onStateChange: (MatrixScreenState) -> Unit,
    currentLoadingType: LoadingEngineType = LoadingEngineType.NEURAL_PACING_RING,
    onLoadingTypeChange: (LoadingEngineType) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .premiumGlass(
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                cornerRadius = 16.dp,
                elevation = 4.dp
            ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Premium Interface State Matrix Simulator",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    MatrixScreenState.ACTIVE to "Active 🟢",
                    MatrixScreenState.LOADING to "Loading ⏳",
                    MatrixScreenState.EMPTY to "Empty 📭",
                    MatrixScreenState.ERROR to "Error ⚠️"
                ).forEach { (state, label) ->
                    val isSelected = currentState == state
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .premiumSkeuomorphic(
                                surfaceColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                isPressed = isSelected,
                                cornerRadius = 8.dp
                            )
                            .clickable { onStateChange(state) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (currentState == MatrixScreenState.LOADING) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Loader Engine Type:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    listOf(
                        LoadingEngineType.NEURAL_PACING_RING to "Neural Ring 🧘‍♀️",
                        LoadingEngineType.PROGRESS_TRACER_STREAM to "Tracer stream 💻"
                    ).forEach { (type, label) ->
                        val isSelected = currentLoadingType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .premiumSkeuomorphic(
                                    surfaceColor = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                    isPressed = isSelected,
                                    cornerRadius = 6.dp
                                )
                                .clickable { onLoadingTypeChange(type) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}


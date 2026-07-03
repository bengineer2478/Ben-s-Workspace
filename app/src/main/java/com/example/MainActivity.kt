package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AmbientType
import com.example.audio.SoundType
import com.example.data.BreathingSession
import com.example.data.FavoritePattern
import com.example.ui.BreathingViewModel
import com.example.ui.Phase
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BreathingTheme {
                MainAppScreen()
            }
        }
    }
}

enum class NavigationTab {
    TIMER,
    FAVORITES,
    STATS,
    SETTINGS
}

@Composable
fun MainAppScreen() {
    val viewModel: BreathingViewModel = viewModel()
    val showOnboarding by viewModel.showOnboarding.collectAsStateWithLifecycle()

    if (showOnboarding) {
        OnboardingScreen(onDismiss = { viewModel.completeOnboarding() })
    } else {
        AppNavigationContainer(viewModel)
    }
}

@Composable
fun OnboardingScreen(onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkMidnight
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "BreathBell",
                    style = MaterialTheme.typography.headlineLarge,
                    color = CalmTeal,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = "Calm your mind, one breath at a time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Lotus graphical drawing
            SereneLotusDraw(
                modifier = Modifier
                    .size(240.dp)
                    .padding(24.dp)
            )

            // Benefits Checklist
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OnboardingBenefitRow(
                        icon = Icons.Default.CheckCircle,
                        title = "Reduce Stress & Anxiety",
                        description = "Triggers the parasympathetic nervous system to slow heart rate."
                    )
                    OnboardingBenefitRow(
                        icon = Icons.Default.CheckCircle,
                        title = "Improve Focus",
                        description = "Box Breathing is trusted by elite professionals to clear thoughts."
                    )
                    OnboardingBenefitRow(
                        icon = Icons.Default.CheckCircle,
                        title = "Better Sleep",
                        description = "4-7-8 timing is scientifically designed for rapid relaxation."
                    )
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CalmTeal),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp)
                    .testTag("onboarding_start_button")
            ) {
                Text(
                    text = "Begin Journey",
                    color = DarkMidnight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun OnboardingBenefitRow(icon: ImageVector, title: String, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CalmTeal,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
fun SereneLotusDraw(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2
        val centerY = height / 2
        val baseRadius = width * 0.16f
        
        // Draw glow aura
        drawCircle(
            color = Color(0x102DD4BF),
            radius = baseRadius * 2.5f,
            center = Offset(centerX, centerY)
        )
        drawCircle(
            color = Color(0x083B82F6),
            radius = baseRadius * 4f,
            center = Offset(centerX, centerY)
        )

        // Draw lotus petals
        val petalColor = Color(0x602DD4BF)
        val outlineColor = Color(0xFF2DD4BF)
        
        // Center petal
        val pathCenter = Path().apply {
            moveTo(centerX, centerY - baseRadius * 1.5f)
            quadraticTo(centerX + baseRadius * 0.8f, centerY, centerX, centerY + baseRadius)
            quadraticTo(centerX - baseRadius * 0.8f, centerY, centerX, centerY - baseRadius * 1.5f)
        }
        drawPath(pathCenter, color = petalColor)
        drawPath(pathCenter, color = outlineColor, style = Stroke(width = 2.dp.toPx()))

        // Left petal
        val pathLeft = Path().apply {
            moveTo(centerX, centerY + baseRadius)
            quadraticTo(centerX - baseRadius * 1.8f, centerY - baseRadius * 0.5f, centerX - baseRadius * 1.2f, centerY - baseRadius * 1.2f)
            quadraticTo(centerX - baseRadius * 0.3f, centerY, centerX, centerY + baseRadius)
        }
        drawPath(pathLeft, color = Color(0x503B82F6))
        drawPath(pathLeft, color = Color(0xFF3B82F6), style = Stroke(width = 2.dp.toPx()))

        // Right petal
        val pathRight = Path().apply {
            moveTo(centerX, centerY + baseRadius)
            quadraticTo(centerX + baseRadius * 1.8f, centerY - baseRadius * 0.5f, centerX + baseRadius * 1.2f, centerY - baseRadius * 1.2f)
            quadraticTo(centerX + baseRadius * 0.3f, centerY, centerX, centerY + baseRadius)
        }
        drawPath(pathRight, color = Color(0x503B82F6))
        drawPath(pathRight, color = Color(0xFF3B82F6), style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun AppNavigationContainer(viewModel: BreathingViewModel) {
    var currentTab by remember { mutableStateOf(NavigationTab.TIMER) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = currentTab == NavigationTab.TIMER,
                    onClick = { currentTab = NavigationTab.TIMER },
                    icon = { Icon(Icons.Outlined.Timer, contentDescription = "Timer") },
                    label = { Text("Timer") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SoftPurple,
                        selectedTextColor = SoftPurple,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = SoftPurple.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("nav_timer")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.FAVORITES,
                    onClick = { currentTab = NavigationTab.FAVORITES },
                    icon = { Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SoftPurple,
                        selectedTextColor = SoftPurple,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = SoftPurple.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("nav_favorites")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.STATS,
                    onClick = { currentTab = NavigationTab.STATS },
                    icon = { Icon(Icons.Outlined.History, contentDescription = "History") },
                    label = { Text("Stats") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SoftPurple,
                        selectedTextColor = SoftPurple,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = SoftPurple.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("nav_stats")
                )
                NavigationBarItem(
                    selected = currentTab == NavigationTab.SETTINGS,
                    onClick = { currentTab = NavigationTab.SETTINGS },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SoftPurple,
                        selectedTextColor = SoftPurple,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = SoftPurple.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("nav_settings")
                )
            }
        },
        containerColor = DarkMidnight
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                NavigationTab.TIMER -> TimerTab(viewModel, onFavoriteSaved = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Custom pattern saved to Favorites!")
                    }
                })
                NavigationTab.FAVORITES -> FavoritesTab(viewModel, onApplyPattern = {
                    currentTab = NavigationTab.TIMER
                    scope.launch {
                        snackbarHostState.showSnackbar("Pattern Applied!")
                    }
                })
                NavigationTab.STATS -> StatsTab(viewModel)
                NavigationTab.SETTINGS -> SettingsTab(viewModel)
            }
        }
    }
}

@Composable
fun TimerTab(viewModel: BreathingViewModel, onFavoriteSaved: () -> Unit) {
    val isActive by viewModel.isActive.collectAsStateWithLifecycle()
    val currentPhase by viewModel.currentPhase.collectAsStateWithLifecycle()
    val timeLeft by viewModel.timeLeftInPhase.collectAsStateWithLifecycle()
    val phaseDuration by viewModel.phaseDurationSeconds.collectAsStateWithLifecycle()
    val round by viewModel.currentRound.collectAsStateWithLifecycle()

    val inhale by viewModel.inhaleTime.collectAsStateWithLifecycle()
    val holdFull by viewModel.holdFullTime.collectAsStateWithLifecycle()
    val exhale by viewModel.exhaleTime.collectAsStateWithLifecycle()
    val holdEmpty by viewModel.holdEmptyTime.collectAsStateWithLifecycle()
    val maxRounds by viewModel.maxRounds.collectAsStateWithLifecycle()

    var showSaveDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(CalmTeal.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, CalmTeal.copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Spa,
                        contentDescription = null,
                        tint = CalmTeal,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "BreathBell",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = if (isActive) {
                            val totalLimit = if (maxRounds > 0) "/ $maxRounds" else "Infinite"
                            "Round $round of $totalLimit"
                        } else {
                            "Customize and Start"
                        }.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Animated Breathing Visualizer
        item {
            BreathingVisualizer(
                isActive = isActive,
                currentPhase = currentPhase,
                timeLeft = timeLeft,
                phaseDuration = phaseDuration
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Active State Play / Pause / Reset Buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isActive) {
                    Button(
                        onClick = { viewModel.startSession() },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftPurple),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp), ambientColor = SoftPurple, spotColor = SoftPurple)
                            .testTag("start_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start",
                            tint = TextLight,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START SESSION",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))
                    IconButton(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier
                            .size(56.dp)
                            .background(DarkSurface, shape = RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF334155), shape = RoundedCornerShape(16.dp))
                            .testTag("save_pattern_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Save Preset",
                            tint = WarmAmber,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = { viewModel.resetSession() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp), ambientColor = Color(0xFFEF4444), spotColor = Color(0xFFEF4444))
                            .testTag("stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Square,
                            contentDescription = "Stop",
                            tint = TextLight,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "STOP SESSION",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Presets Section (Only editable when not active)
        if (!isActive) {
            item {
                Text(
                    text = "Presets",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetButton(
                        label = "4-7-8",
                        onClick = { viewModel.applyPreset(4, 7, 8, 0) },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        label = "Box (4s)",
                        onClick = { viewModel.applyPreset(4, 4, 4, 4) },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        label = "5-5",
                        onClick = { viewModel.applyPreset(5, 0, 5, 0) },
                        modifier = Modifier.weight(1f)
                    )
                    PresetButton(
                        label = "6-2-8",
                        onClick = { viewModel.applyPreset(6, 2, 8, 0) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Customizable Cards Grid & Rounds Slider
            item {
                Text(
                    text = "Configure Custom Pattern",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PhaseAdjusterCard(
                        label = "Inhale",
                        value = inhale,
                        onValueChange = { viewModel.inhaleTime.value = it },
                        color = CalmTeal,
                        range = 1..15,
                        modifier = Modifier.weight(1f)
                    )
                    PhaseAdjusterCard(
                        label = "Hold (Full)",
                        value = holdFull,
                        onValueChange = { viewModel.holdFullTime.value = it },
                        color = CalmBlue,
                        range = 0..15,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PhaseAdjusterCard(
                        label = "Exhale",
                        value = exhale,
                        onValueChange = { viewModel.exhaleTime.value = it },
                        color = WarmAmber,
                        range = 1..15,
                        modifier = Modifier.weight(1f)
                    )
                    PhaseAdjusterCard(
                        label = "Hold (Empty)",
                        value = holdEmpty,
                        onValueChange = { viewModel.holdEmptyTime.value = it },
                        color = SoftPurple,
                        range = 0..15,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                CustomTimerSlider(
                    label = "Rounds (0 for Infinite)",
                    value = maxRounds,
                    onValueChange = { viewModel.maxRounds.value = it },
                    color = SoftLavender,
                    range = 0f..20f,
                    formatter = { if (it == 0) "Infinite" else "$it Rounds" }
                )
                Spacer(modifier = Modifier.height(40.dp))
            }
        } else {
            // Read-Only stats section during active exercises
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Current Pattern Active",
                            style = MaterialTheme.typography.titleSmall,
                            color = CalmTeal,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ActiveStatItem("Inhale", "${inhale}s", CalmTeal)
                            ActiveStatItem("Hold (F)", "${holdFull}s", CalmBlue)
                            ActiveStatItem("Exhale", "${exhale}s", WarmAmber)
                            ActiveStatItem("Hold (E)", "${holdEmpty}s", SoftPurple)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (showSaveDialog) {
        var presetName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Favorite Pattern", color = TextLight) },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    label = { Text("Pattern Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        focusedBorderColor = CalmTeal,
                        unfocusedBorderColor = TextMuted,
                        focusedLabelColor = CalmTeal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("preset_name_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (presetName.isNotBlank()) {
                            viewModel.saveCurrentAsFavorite(presetName)
                            showSaveDialog = false
                            onFavoriteSaved()
                        }
                    },
                    modifier = Modifier.testTag("preset_save_confirm")
                ) {
                    Text("Save", color = CalmTeal)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
fun PhaseAdjusterCard(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    color: Color,
    range: IntRange,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF334155)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${value}s",
                style = MaterialTheme.typography.titleLarge,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (value > range.first) onValueChange(value - 1) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF334155), shape = RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease",
                        tint = TextLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = { if (value < range.last) onValueChange(value + 1) },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF334155), shape = RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase",
                        tint = TextLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PresetButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(DarkSurface, shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0x15FFFFFF), shape = RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextLight,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CustomTimerSlider(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    color: Color,
    range: ClosedFloatingPointRange<Float>,
    formatter: (Int) -> String = { "${it}s" }
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextLight)
            Text(
                text = formatter(value),
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = Color(0xFF334155)
            ),
            modifier = Modifier.fillMaxWidth().testTag("slider_${label.replace(" ", "_").lowercase()}")
        )
    }
}

@Composable
fun BreathingVisualizer(
    isActive: Boolean,
    currentPhase: Phase,
    timeLeft: Int,
    phaseDuration: Int
) {
    // Circle Scale Animation
    val targetScale = when (currentPhase) {
        Phase.INHALE -> 1.6f
        Phase.HOLD_FULL -> 1.6f
        Phase.EXHALE -> 1.0f
        Phase.HOLD_EMPTY -> 1.0f
        Phase.IDLE -> 1.0f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (currentPhase == Phase.IDLE) {
            tween(1000, easing = LinearOutSlowInEasing)
        } else {
            // Animate scale over the EXACT duration of the phase to ensure perfectly constant pacing!
            tween(durationMillis = phaseDuration * 1000, easing = LinearEasing)
        }
    )

    // Smooth background color matching current phase
    val circleColor by animateColorAsState(
        targetValue = when (currentPhase) {
            Phase.INHALE -> CalmTeal
            Phase.HOLD_FULL -> CalmBlue
            Phase.EXHALE -> WarmAmber
            Phase.HOLD_EMPTY -> SoftPurple
            Phase.IDLE -> Color(0xFF475569)
        },
        animationSpec = tween(500)
    )

    // Sweep fractional progress for the outer ring
    val progressFraction by animateFloatAsState(
        targetValue = if (isActive && phaseDuration > 0) {
            (timeLeft.toFloat() / phaseDuration.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        },
        animationSpec = tween(1000, easing = LinearEasing)
    )

    Box(
        modifier = Modifier
            .size(240.dp)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer Progress Ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF1E293B),
                radius = size.minDimension / 2f,
                style = Stroke(width = 4.dp.toPx())
            )
            
            if (isActive) {
                drawArc(
                    color = circleColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progressFraction,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
        }

        // Concentric Breathing Glow Ring (drawn behind)
        Box(
            modifier = Modifier
                .fillMaxSize(0.7f * animatedScale)
                .shadow(elevation = 24.dp, shape = CircleShape, ambientColor = circleColor, spotColor = circleColor)
                .clip(CircleShape)
                .background(circleColor)
        )

        // Text & Numbers inside Circle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isActive && timeLeft > 0) "$timeLeft" else "Ready",
                style = MaterialTheme.typography.displayMedium,
                color = DarkMidnight,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = when (currentPhase) {
                    Phase.INHALE -> "Breathe In"
                    Phase.HOLD_FULL -> "Hold"
                    Phase.EXHALE -> "Breathe Out"
                    Phase.HOLD_EMPTY -> "Hold Empty"
                    Phase.IDLE -> "Tap Play"
                }.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = DarkMidnight.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun FavoritesTab(viewModel: BreathingViewModel, onApplyPattern: () -> Unit) {
    val favorites by viewModel.favoritePatterns.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Favorite Patterns",
            style = MaterialTheme.typography.headlineSmall,
            color = TextLight,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your Calm Library is Empty",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Customize your ideal timers and click the favorite heart icon to save custom presets here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites) { pattern ->
                    FavoritePatternCard(
                        pattern = pattern,
                        onApply = {
                            viewModel.applyPreset(
                                inhale = pattern.inhale,
                                holdFull = pattern.hold,
                                exhale = pattern.exhale,
                                holdEmpty = 0
                            )
                            onApplyPattern()
                        },
                        onDelete = { viewModel.deleteFavorite(pattern) }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritePatternCard(pattern: FavoritePattern, onApply: () -> Unit, onDelete: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onApply() }
            .testTag("favorite_card_${pattern.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pattern.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChipInfo("Inhale", "${pattern.inhale}s", CalmTeal)
                    ChipInfo("Hold", "${pattern.hold}s", CalmBlue)
                    ChipInfo("Exhale", "${pattern.exhale}s", WarmAmber)
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_favorite_${pattern.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFEF4444)
                )
            }
        }
    }
}

@Composable
fun ChipInfo(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .background(Color(0x0FFFFFFF), shape = RoundedCornerShape(8.dp))
            .border(1.dp, Color(0x10FFFFFF), shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$label: $value",
                style = MaterialTheme.typography.labelSmall,
                color = TextLight,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun StatsTab(viewModel: BreathingViewModel) {
    val sessions by viewModel.allSessions.collectAsStateWithLifecycle()

    val totalSessions = sessions.size
    val totalTimeSeconds = sessions.sumOf { it.durationSeconds }
    val totalTimeMinutes = totalTimeSeconds / 60f

    // Daily breakdown calculations
    val calendarDays = listOf(
        java.util.Calendar.MONDAY,
        java.util.Calendar.TUESDAY,
        java.util.Calendar.WEDNESDAY,
        java.util.Calendar.THURSDAY,
        java.util.Calendar.FRIDAY,
        java.util.Calendar.SATURDAY,
        java.util.Calendar.SUNDAY
    )
    val minutesPerDay = remember(sessions) {
        val mapping = mutableMapOf<Int, Float>()
        calendarDays.forEach { mapping[it] = 0f }
        
        val cal = Calendar.getInstance()
        val currentWeek = cal.get(Calendar.WEEK_OF_YEAR)
        val currentYear = cal.get(Calendar.YEAR)

        sessions.forEach { s ->
            cal.timeInMillis = s.timestamp
            val sWeek = cal.get(Calendar.WEEK_OF_YEAR)
            val sYear = cal.get(Calendar.YEAR)
            if (sWeek == currentWeek && sYear == currentYear) {
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val currentMins = mapping[dayOfWeek] ?: 0f
                mapping[dayOfWeek] = currentMins + (s.durationSeconds / 60f)
            }
        }
        mapping
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        item {
            Text(
                text = "My Progress",
                style = MaterialTheme.typography.headlineSmall,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Summary Cards Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Total Time",
                    value = if (totalTimeMinutes < 1f) "%.0fs".format(totalTimeSeconds.toFloat()) else "%.1f m".format(totalTimeMinutes),
                    subtitle = "This Week",
                    color = CalmTeal,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Sessions",
                    value = "$totalSessions",
                    subtitle = "Exercises Done",
                    color = CalmBlue,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Custom Weekly Chart
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Weekly Practice (Minutes)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    WeeklyBreathingChart(minutesPerDay = minutesPerDay)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // History Log Section
        item {
            Text(
                text = "Exercise History",
                style = MaterialTheme.typography.titleMedium,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (sessions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No history logged yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(sessions) { session ->
                SessionHistoryRow(session)
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
fun WeeklyBreathingChart(minutesPerDay: Map<Int, Float>) {
    val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val calendarDays = listOf(
        java.util.Calendar.MONDAY,
        java.util.Calendar.TUESDAY,
        java.util.Calendar.WEDNESDAY,
        java.util.Calendar.THURSDAY,
        java.util.Calendar.FRIDAY,
        java.util.Calendar.SATURDAY,
        java.util.Calendar.SUNDAY
    )

    val maxVal = (minutesPerDay.values.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        calendarDays.forEachIndexed { index, calDay ->
            val minutes = minutesPerDay[calDay] ?: 0f
            // Scale bar height fraction
            val progressFraction = (minutes / maxVal).coerceIn(0f, 1f)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                if (minutes > 0f) {
                    Text(
                        text = if (minutes >= 1f) "%.1fm".format(minutes) else "%.0fs".format(minutes * 60f),
                        style = MaterialTheme.typography.labelSmall,
                        color = CalmTeal,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(80.dp)
                        .background(Color(0xFF334155), shape = RoundedCornerShape(6.dp))
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (minutes > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(progressFraction)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(CalmTeal, CalmBlue)
                                    ),
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = dayLabels[index],
                    style = MaterialTheme.typography.labelSmall,
                    color = if (minutes > 0) CalmTeal else TextMuted,
                    fontWeight = if (minutes > 0) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun SessionHistoryRow(session: BreathingSession) {
    val formatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }
    val dateString = remember(session.timestamp) { formatter.format(Date(session.timestamp)) }
    val mins = session.durationSeconds / 60
    val secs = session.durationSeconds % 60

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Pattern: ${session.inhale}-${session.hold}-${session.exhale}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextLight,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = dateString,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (mins > 0) "${mins}m ${secs}s" else "${secs}s",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CalmTeal,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${session.roundsCompleted} Rounds",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun SettingsTab(viewModel: BreathingViewModel) {
    val currentChime by viewModel.phaseSound.collectAsStateWithLifecycle()
    val currentAmbient by viewModel.ambientSound.collectAsStateWithLifecycle()
    val isHaptic by viewModel.isHapticEnabled.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = "Preferences",
                style = MaterialTheme.typography.headlineSmall,
                color = TextLight,
                fontWeight = FontWeight.Bold
            )
        }

        // Chime Selection Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Phase Start Chime",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Plays a soft soothing chime at each breath transition",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SoundSelectionRow(
                        label = "Tibetan Bowl",
                        isSelected = currentChime == SoundType.TIBETAN_BOWL,
                        onSelected = {
                            viewModel.phaseSound.value = SoundType.TIBETAN_BOWL
                            viewModel.audioEngine.playPhaseSound(SoundType.TIBETAN_BOWL)
                        }
                    )
                    SoundSelectionRow(
                        label = "Gentle Chime",
                        isSelected = currentChime == SoundType.GENTLE_CHIME,
                        onSelected = {
                            viewModel.phaseSound.value = SoundType.GENTLE_CHIME
                            viewModel.audioEngine.playPhaseSound(SoundType.GENTLE_CHIME)
                        }
                    )
                    SoundSelectionRow(
                        label = "Soft Gong",
                        isSelected = currentChime == SoundType.SOFT_GONG,
                        onSelected = {
                            viewModel.phaseSound.value = SoundType.SOFT_GONG
                            viewModel.audioEngine.playPhaseSound(SoundType.SOFT_GONG)
                        }
                    )
                    SoundSelectionRow(
                        label = "Ocean Ding",
                        isSelected = currentChime == SoundType.OCEAN_DING,
                        onSelected = {
                            viewModel.phaseSound.value = SoundType.OCEAN_DING
                            viewModel.audioEngine.playPhaseSound(SoundType.OCEAN_DING)
                        }
                    )
                    SoundSelectionRow(
                        label = "None (Muted)",
                        isSelected = currentChime == SoundType.NONE,
                        onSelected = { viewModel.phaseSound.value = SoundType.NONE }
                    )
                }
            }
        }

        // Ambient Sound Stream Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ambient Background Stream",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Continuous synthesized relaxing loop during active sessions",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    AmbientSelectionRow(
                        label = "None (Quiet)",
                        isSelected = currentAmbient == AmbientType.NONE,
                        onSelected = { viewModel.updateAmbient(AmbientType.NONE) }
                    )
                    AmbientSelectionRow(
                        label = "Gentle Rain",
                        isSelected = currentAmbient == AmbientType.RAIN,
                        onSelected = { viewModel.updateAmbient(AmbientType.RAIN) }
                    )
                    AmbientSelectionRow(
                        label = "Soft Wind",
                        isSelected = currentAmbient == AmbientType.WIND,
                        onSelected = { viewModel.updateAmbient(AmbientType.WIND) }
                    )
                }
            }
        }

        // Haptic Feedback Row
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Haptic Vibration",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Slight physical vibration tap on each breathing state transition",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = isHaptic,
                        onCheckedChange = { viewModel.isHapticEnabled.value = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CalmTeal,
                            checkedTrackColor = CalmTeal.copy(alpha = 0.4f),
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = Color(0xFF334155)
                        ),
                        modifier = Modifier.testTag("toggle_haptic")
                    )
                }
            }
        }

        // Science info Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Why Breathwork?",
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmTeal,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "By extending your exhales (e.g. 4-7-8) or standardizing cycle phases (e.g. Box Breathing), you stimulate the Vagus Nerve. This lowers cortisol levels, reduces heart rate variability metrics, signals deep physical safety, and clears psychological stress instantly. Practice daily for long-term health benefits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SoundSelectionRow(label: String, isSelected: Boolean, onSelected: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelected() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelected,
            colors = RadioButtonDefaults.colors(
                selectedColor = CalmTeal,
                unselectedColor = TextMuted
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextLight)
    }
}

@Composable
fun AmbientSelectionRow(label: String, isSelected: Boolean, onSelected: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelected() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onSelected,
            colors = RadioButtonDefaults.colors(
                selectedColor = CalmTeal,
                unselectedColor = TextMuted
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextLight)
    }
}

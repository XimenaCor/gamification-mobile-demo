package com.example.gamificationdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamificationdemo.ui.theme.GamificationDemoTheme
import kotlin.random.Random

/**
 * MainActivity for the Gamification Demo.
 * This app is designed to showcase dynamic UI
 * and animations in Jetpack Compose, simulating common gamification mechanics.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enables edge-to-edge support for a modern look
        enableEdgeToEdge()
        setContent {
            GamificationDemoTheme {
                GamificationDashboard()
            }
        }
    }
}

/**
 * Defines the possible visual states for the gamification engine.
 */
enum class StreakLevel {
    CALM, ENERGIZED, LEGENDARY
}

@Composable
fun GamificationDashboard() {
    // --- STATE MANAGEMENT ---
    // We use 'remember' and 'mutableIntStateOf' to keep track of the user's progress locally.
    // In Jetpack Compose, when these values change, the UI automatically updates (recomposes).
    var streak by remember { mutableIntStateOf(0) }
    var xp by remember { mutableIntStateOf(0) }

    // Derived values: Level increases every 100 XP.
    val level = (xp / 100) + 1
    // Progress is a percentage (0.0 to 1.0) towards the next level for the progress bar.
    val progress = (xp % 100) / 100f

    // --- CONDITIONAL UI LOGIC ---
    // The visual "state" of the dashboard shifts based on the current streak.
    val currentStreakLevel = when {
        streak >= 6 -> StreakLevel.LEGENDARY // 6+ streaks: celebratory feeling
        streak >= 3 -> StreakLevel.ENERGIZED  // 3-5 streaks: badges appear, stronger colors
        else -> StreakLevel.CALM              // 0-2 streaks: minimal feedback
    }

    // ANIMATION: Smoothly transition the background color as the user gains momentum.
    val backgroundColor by animateColorAsState(
        targetValue = when (currentStreakLevel) {
            StreakLevel.CALM -> Color(0xFFF8FAFC)      // Soft grey-blue
            StreakLevel.ENERGIZED -> Color(0xFFF0FDF4)  // Fresh light green
            StreakLevel.LEGENDARY -> Color(0xFFFFF7ED)  // Warm light orange
        },
        animationSpec = tween(durationMillis = 1000), label = "bgTransition"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = backgroundColor
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header: Large typography suitable for classroom projection.
            Text(
                text = "Quest Dashboard",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )

            // --- STREAK CARD ---
            // Visualizes the current streak with different icons, colors, and scaling.
            StreakCard(streak, currentStreakLevel)

            // --- LEVEL & PROGRESS CARD ---
            // Shows Level, XP, and a smooth animated progress bar.
            ExperienceCard(level, xp, progress, currentStreakLevel)

            // Spacer pushes the message and button to the bottom.
            Spacer(modifier = Modifier.weight(1f))

            // --- DYNAMIC FEEDBACK MESSAGE ---
            // AnimatedContent handles swapping text with a smooth slide-and-fade transition.
            AnimatedContent(
                targetState = currentStreakLevel,
                transitionSpec = {
                    (slideInVertically { height -> height } + fadeIn()) togetherWith
                    (slideOutVertically { height -> -height } + fadeOut())
                },
                label = "feedbackMessage"
            ) { state ->
                val (message, color) = when (state) {
                    StreakLevel.CALM -> "Complete a task to start your journey!" to Color.Gray
                    StreakLevel.ENERGIZED -> "You're on fire! Keep it going!" to Color(0xFF166534)
                    StreakLevel.LEGENDARY -> "LEGENDARY STATUS! You're a master!" to Color(0xFF9A3412)
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            // --- MAIN INTERACTION BUTTON ---
            // Simulates task completion: increases streak and grants random XP rewards.
            Button(
                onClick = {
                    // RANDOM REWARDS: Generate random XP between 15 and 40.
                    val earnedXp = Random.nextInt(15, 41)
                    xp += earnedXp
                    streak += 1
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (currentStreakLevel) {
                        StreakLevel.CALM -> MaterialTheme.colorScheme.primary
                        StreakLevel.ENERGIZED -> Color(0xFF22C55E)
                        StreakLevel.LEGENDARY -> Color(0xFFF97316)
                    }
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text("Complete Daily Task", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StreakCard(streak: Int, state: StreakLevel) {
    // ANIMATION: Icon pulse scaling specifically for the legendary state.
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val iconScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state == StreakLevel.LEGENDARY) 1.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "iconScale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon container with dynamic coloring based on streak state.
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        when (state) {
                            StreakLevel.CALM -> Color(0xFFF1F5F9)
                            StreakLevel.ENERGIZED -> Color(0xFFDCFCE7)
                            StreakLevel.LEGENDARY -> Color(0xFFFEF3C7)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state == StreakLevel.LEGENDARY) Icons.Default.EmojiEvents else Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak Icon",
                    modifier = Modifier
                        .size(36.dp)
                        .scale(iconScale),
                    tint = when (state) {
                        StreakLevel.CALM -> Color.LightGray
                        StreakLevel.ENERGIZED -> Color(0xFF22C55E)
                        StreakLevel.LEGENDARY -> Color(0xFFF59E0B)
                    }
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text("Current Streak", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                Text(
                    text = "$streak Days",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // ANIMATION: Badges only appear when streak reaches certain thresholds (3+).
            AnimatedVisibility(
                visible = streak >= 3,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                BadgeChip(
                    text = if (streak >= 6) "MASTER" else "ACTIVE",
                    color = if (streak >= 6) Color(0xFFF97316) else Color(0xFF22C55E)
                )
            }
        }
    }
}

@Composable
fun ExperienceCard(level: Int, totalXp: Int, progress: Float, state: StreakLevel) {
    // ANIMATION: The progress bar filling up is animated for a premium feel.
    // 'spring' creates a slight "bounce" effect when the bar fills.
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "progressBar"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("Level", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                    Text(
                        text = "$level",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total XP", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                    Text(
                        text = "$totalXp XP",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Animated Linear Progress Indicator Section
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Progress to next level", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Black)
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = when (state) {
                        StreakLevel.CALM -> MaterialTheme.colorScheme.primary
                        StreakLevel.ENERGIZED -> Color(0xFF22C55E)
                        StreakLevel.LEGENDARY -> Color(0xFFF59E0B)
                    },
                    trackColor = Color(0xFFF1F5F9),
                )
            }

            // CELEBRATORY FEEDBACK: Special multiplier indicator for the Legendary state.
            if (state == StreakLevel.LEGENDARY) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(listOf(Color(0xFFF97316), Color(0xFFF59E0B))),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "LEGENDARY XP MULTIPLIER ACTIVE",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * A reusable small chip to display badges with custom colors.
 */
@Composable
fun BadgeChip(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    GamificationDemoTheme {
        GamificationDashboard()
    }
}

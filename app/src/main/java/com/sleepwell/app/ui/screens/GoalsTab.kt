package com.sleepwell.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepwell.app.data.AppDatabase
import com.sleepwell.app.data.GoalEntity
import kotlinx.coroutines.launch

@Composable
fun GoalsTab() {
    var showAddDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    var goals by remember { mutableStateOf<List<GoalEntity>>(emptyList()) }
    var sessions by remember { mutableStateOf<List<com.sleepwell.app.data.SleepSessionEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        goals = database.goalDao().getAllGoals()
        sessions = database.sleepSessionDao().getAllSessions()
    }

    val activeGoal = goals.firstOrNull { !it.achieved }
    val avgDuration = if (sessions.isNotEmpty()) {
        sessions.take(7).map { it.durationMinutes }.average().toInt()
    } else 0

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Your Sleep Goal",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                if (activeGoal != null) {
                    GoalProgressCard(activeGoal, avgDuration)
                } else {
                    EmptyGoalCard()
                }
            }

            item {
                Text(
                    "Goal History",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            items(goals.size) { index ->
                GoalHistoryCard(goals[index])
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Goal")
        }
    }

    if (showAddDialog) {
        AddGoalDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { targetHours, targetQuality ->
                scope.launch {
                    val goal = GoalEntity(
                        targetDurationMinutes = targetHours * 60,
                        targetQuality = targetQuality,
                        startDate = System.currentTimeMillis(),
                        achieved = false
                    )
                    database.goalDao().insertGoal(goal)
                    goals = database.goalDao().getAllGoals()
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
fun GoalProgressCard(goal: GoalEntity, currentAvgDuration: Int) {
    val progress = (currentAvgDuration.toFloat() / goal.targetDurationMinutes).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(200.dp)) {
                    val stroke = Stroke(width = 20f, cap = StrokeCap.Round)
                    drawCircle(
                        color = Color(0xFFE0E0E0),
                        style = stroke
                    )
                    drawArc(
                        color = Color(0xFF4A90E2),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = stroke
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(animatedProgress * 100).toInt()}%",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A90E2)
                    )
                    Text(
                        "Complete",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Current",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        "${currentAvgDuration / 60}h ${currentAvgDuration % 60}m",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Goal",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        "${goal.targetDurationMinutes / 60}h",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4A90E2)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyGoalCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F9FC))
    ) {
        Column(
            modifier = Modifier
                .padding(40.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "🎯",
                fontSize = 64.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No Active Goal",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Set a sleep goal to start tracking your progress",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun GoalHistoryCard(goal: GoalEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (goal.achieved) Color(0xFFE8F5E9) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Goal: ${goal.targetDurationMinutes / 60}h per night",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                        .format(java.util.Date(goal.startDate)),
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

            if (goal.achieved) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Achieved",
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (Int, Int) -> Unit
) {
    var hours by remember { mutableStateOf("8") }
    var quality by remember { mutableStateOf(4) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Sleep Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Target Hours per Night") },
                    modifier = Modifier.fillMaxWidth()
                )
                Column {
                    Text("Minimum Quality: ${getQualityText(quality)}")
                    Slider(
                        value = quality.toFloat(),
                        onValueChange = { quality = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onAdd(hours.toIntOrNull() ?: 8, quality)
            }) {
                Text("Set Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

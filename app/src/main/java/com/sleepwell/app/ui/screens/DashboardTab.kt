package com.sleepwell.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepwell.app.data.AppDatabase
import com.sleepwell.app.data.SleepSessionEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardTab() {
    var showAddDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    var sessions by remember { mutableStateOf<List<SleepSessionEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        sessions = database.sleepSessionDao().getAllSessions()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SleepSummaryCard(sessions)
            }

            item {
                InsightCard(sessions)
            }

            item {
                Text(
                    "Recent Sessions",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            items(sessions.size) { index ->
                SleepSessionCard(sessions[index])
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Sleep Session")
        }
    }

    if (showAddDialog) {
        AddSleepDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { duration, quality ->
                scope.launch {
                    val session = SleepSessionEntity(
                        date = System.currentTimeMillis(),
                        durationMinutes = duration,
                        quality = quality
                    )
                    database.sleepSessionDao().insertSession(session)
                    sessions = database.sleepSessionDao().getAllSessions()
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
fun SleepSummaryCard(sessions: List<SleepSessionEntity>) {
    val lastSession = sessions.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFA4D7E1),
                            Color(0xFF4A90E2)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Bedtime,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        "Last Night",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (lastSession != null) {
                    Text(
                        "You slept ${lastSession.durationMinutes / 60}h ${lastSession.durationMinutes % 60}m",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Quality: ${getQualityText(lastSession.quality)}",
                        fontSize = 18.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                } else {
                    Text(
                        "No sleep data yet",
                        fontSize = 20.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun InsightCard(sessions: List<SleepSessionEntity>) {
    if (sessions.size < 2) return

    val avgDuration = sessions.take(7).map { it.durationMinutes }.average().toInt()
    val prevAvgDuration = sessions.drop(7).take(7).map { it.durationMinutes }.average().toInt()
    val difference = avgDuration - prevAvgDuration

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F9FC)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                "💡 Insight",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                when {
                    difference > 0 -> "You're sleeping ${difference} minutes more than last week! 🌟"
                    difference < 0 -> "You're sleeping ${-difference} minutes less than last week."
                    else -> "Your sleep duration is consistent. Keep it up!"
                },
                fontSize = 16.sp,
                color = Color(0xFF666666)
            )
        }
    }
}

@Composable
fun SleepSessionCard(session: SleepSessionEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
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
                    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(session.date)),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "${session.durationMinutes / 60}h ${session.durationMinutes % 60}m",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

            Surface(
                color = getQualityColor(session.quality),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    getQualityText(session.quality),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AddSleepDialog(
    onDismiss: () -> Unit,
    onAdd: (Int, Int) -> Unit
) {
    var hours by remember { mutableStateOf("7") }
    var minutes by remember { mutableStateOf("30") }
    var quality by remember { mutableStateOf(3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Sleep Session") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Hours") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it },
                    label = { Text("Minutes") },
                    modifier = Modifier.fillMaxWidth()
                )
                Column {
                    Text("Quality: ${getQualityText(quality)}")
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
                val totalMinutes = (hours.toIntOrNull() ?: 0) * 60 + (minutes.toIntOrNull() ?: 0)
                onAdd(totalMinutes, quality)
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun getQualityText(quality: Int): String {
    return when (quality) {
        1 -> "Poor"
        2 -> "Fair"
        3 -> "Good"
        4 -> "Very Good"
        5 -> "Excellent"
        else -> "Unknown"
    }
}

fun getQualityColor(quality: Int): Color {
    return when (quality) {
        1 -> Color(0xFFE74C3C)
        2 -> Color(0xFFE67E22)
        3 -> Color(0xFFF39C12)
        4 -> Color(0xFF27AE60)
        5 -> Color(0xFF7ED321)
        else -> Color.Gray
    }
}
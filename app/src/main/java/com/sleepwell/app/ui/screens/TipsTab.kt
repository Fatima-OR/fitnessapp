package com.sleepwell.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SleepTip(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun TipsTab() {
    val tips = listOf(
        SleepTip(
            "Consistent Schedule",
            "Go to bed and wake up at the same time every day, even on weekends",
            Icons.Default.Schedule
        ),
        SleepTip(
            "Screen Time",
            "Turn off screens 30-60 minutes before bedtime",
            Icons.Default.PhoneAndroid
        ),
        SleepTip(
            "Cool Room",
            "Keep your bedroom temperature between 60-67°F (15-19°C)",
            Icons.Default.AcUnit
        ),
        SleepTip(
            "Exercise Daily",
            "Regular physical activity can help you fall asleep faster",
            Icons.Default.FitnessCenter
        ),
        SleepTip(
            "Avoid Caffeine",
            "Don't consume caffeine 6 hours before bedtime",
            Icons.Default.LocalCafe
        ),
        SleepTip(
            "Dark Environment",
            "Use blackout curtains or eye masks for complete darkness",
            Icons.Default.Bedtime
        ),
        SleepTip(
            "Relaxation Techniques",
            "Try meditation, deep breathing, or progressive muscle relaxation",
            Icons.Default.SelfImprovement
        ),
        SleepTip(
            "Comfortable Mattress",
            "Invest in a quality mattress and pillows for better support",
            Icons.Default.Hotel
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Sleep Better Tonight",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        items(tips.size) { index ->
            TipCard(tips[index])
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF4A90E2)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        "Need More Help?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Consult with a sleep specialist if you continue to have sleep problems.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun TipCard(tip: SleepTip) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = Color(0xFFA4D7E1).copy(alpha = 0.3f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            tip.icon,
                            contentDescription = null,
                            tint = Color(0xFF4A90E2),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tip.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    tip.description,
                    fontSize = 15.sp,
                    color = Color.Gray,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
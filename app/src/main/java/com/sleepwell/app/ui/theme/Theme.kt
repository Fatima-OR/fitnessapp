package com.sleepwell.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF4A90E2)
val PrimaryLight = Color(0xFFA4D7E1)
val Secondary = Color(0xFF7ED321)
val Background = Color(0xFFF5F9FC)
val TextPrimary = Color(0xFF333333)
val TextLight = Color(0xFFFFFFFF)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    secondary = Secondary,
    background = Background,
    surface = Color.White,
    onPrimary = TextLight,
    onSecondary = TextLight,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun SleepWellTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

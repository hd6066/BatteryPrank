package com.hd6066.battery.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GreenAccent = Color(0xFF30D158)
val RedAccent = Color(0xFFFF453A)
val AmberAccent = Color(0xFFFFD60A)
val AmoledBg = Color(0xFF000000)
val DarkSurface = Color(0xFF121214)
val CardSurface = Color(0xFF1C1C1F)

private val AmoledScheme = darkColorScheme(
    primary = GreenAccent,
    secondary = AmberAccent,
    background = AmoledBg,
    surface = CardSurface,
    error = RedAccent
)

private val LightScheme = lightColorScheme(
    primary = GreenAccent,
    secondary = AmberAccent
)

@Composable
fun HccBatteryTheme(amoled: Boolean = true, content: @Composable () -> Unit) {
    val scheme = if (amoled) AmoledScheme else LightScheme
    MaterialTheme(colorScheme = scheme, content = content)
}

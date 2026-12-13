package com.hd6066.battery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hd6066.battery.ui.theme.AmberAccent
import com.hd6066.battery.ui.theme.CardSurface
import com.hd6066.battery.ui.theme.GreenAccent
import com.hd6066.battery.ui.theme.RedAccent
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    state: UiState,
    onToggleFake: (Boolean) -> Unit,
    onFakePercent: (Int) -> Unit,
    onPreset: (Int) -> Unit,
    onStartPowerCycle: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("HCC Fake Battery", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            IconButtonSettings(onClick = onOpenSettings)
        }
        Spacer(Modifier.height(20.dp))

        BatteryCard(state)

        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Fake Battery Mode", fontWeight = FontWeight.SemiBold)
                    Switch(checked = state.fakeBatteryEnabled, onCheckedChange = onToggleFake)
                }
                AnimatedVisibility(visible = state.fakeBatteryEnabled) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        Text("Fake percentage: ${state.fakePercent}%", color = Color.Gray)
                        Slider(
                            value = state.fakePercent.toFloat(),
                            onValueChange = { onFakePercent(it.toInt()) },
                            valueRange = 0f..100f
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Presets", color = Color.Gray, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        FlowPresets(onPreset)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onStartPowerCycle,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RedAccent)
        ) {
            Text("Start Fake Power Cycle", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Attempt counter: ${state.attemptCount} / ${state.maxOffAttempts}",
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun IconButtonSettings(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(CardSurface),
        contentAlignment = Alignment.Center
    ) {
        Text("⚙", fontSize = 18.sp, modifier = Modifier.clickableNoRipple(onClick))
    }
}

@Composable
private fun FlowPresets(onPreset: (Int) -> Unit) {
    Column {
        DEFAULT_PRESETS.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { preset ->
                    OutlinedButton(
                        onClick = { onPreset(preset.percent) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    ) { Text("${preset.label} ${preset.percent}%", fontSize = 12.sp) }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun BatteryCard(state: UiState) {
    val shownPercent = if (state.fakeBatteryEnabled) state.fakePercent else state.real.percent
    val color = when {
        shownPercent <= 15 -> RedAccent
        shownPercent <= 40 -> AmberAccent
        else -> GreenAccent
    }
    val animated by animateFloatAsState(targetValue = shownPercent / 100f, animationSpec = tween(600))

    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (state.fakeBatteryEnabled) "SIMULATED" else "ACTUAL DEVICE BATTERY",
                color = Color.Gray,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
            BatteryShape(percent = animated, color = color)
            Spacer(Modifier.height(12.dp))
            Text("$shownPercent%", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = color)
            if (!state.fakeBatteryEnabled && state.real.charging) {
                Text("Charging", color = Color.Gray, fontSize = 13.sp)
            }
            state.real.temperature?.let {
                if (!state.fakeBatteryEnabled) {
                    Spacer(Modifier.height(4.dp))
                    Text("Temp: ${it}°C", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun BatteryShape(percent: Float, color: Color) {
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(64.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2A2A2E))
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(percent.coerceIn(0.02f, 1f))
                .padding(4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(color)
        )
    }
}

@Composable
fun PowerCycleScreen(
    state: UiState,
    onExit: () -> Unit,
    onFinished: () -> Unit
) {
    var phase by remember { mutableStateOf(0) } // 0 = shutting down, 1 = black, 2 = booting
    LaunchedEffect(Unit) {
        phase = 0
        delay(1600)
        phase = 1
        delay(1200)
        phase = 2
        delay(1500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        when (phase) {
            0 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Battery Critically Low",
                    color = RedAccent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text("Shutting down...", color = Color.Gray)
            }
            1 -> Spacer(Modifier.size(1.dp))
            2 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = GreenAccent)
                Spacer(Modifier.height(16.dp))
                if (state.powerCycleShowsFake) {
                    Text("Starting up...", color = Color.Gray)
                } else {
                    Text("Battery Restored", color = GreenAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        TextButton(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text("Exit Simulation", color = Color.Gray)
        }
    }
}

@Composable
fun SettingsScreen(
    state: UiState,
    onBack: () -> Unit,
    onPowerCycleEnabled: (Boolean) -> Unit,
    onMaxAttempts: (Int) -> Unit,
    onAmoled: (Boolean) -> Unit,
    onVibration: (Boolean) -> Unit,
    onResetCounter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("←", fontSize = 22.sp, modifier = Modifier.clickableNoRipple(onBack))
            Spacer(Modifier.width(12.dp))
            Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))

        SettingSwitchRow("Fake Power Cycle", state.powerCycleEnabled, onPowerCycleEnabled)
        Spacer(Modifier.height(16.dp))

        Text("Simulated OFF attempts before restore: ${state.maxOffAttempts}", color = Color.Gray)
        Slider(
            value = state.maxOffAttempts.toFloat(),
            onValueChange = { onMaxAttempts(it.toInt()) },
            valueRange = 1f..20f,
            steps = 18
        )

        Spacer(Modifier.height(16.dp))
        SettingSwitchRow("AMOLED Dark Theme", state.amoledMode, onAmoled)
        Spacer(Modifier.height(16.dp))
        SettingSwitchRow("Vibration", state.vibrationEnabled, onVibration)

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onResetCounter, modifier = Modifier.fillMaxWidth()) {
            Text("Reset Attempt Counter")
        }

        Spacer(Modifier.height(32.dp))
        Text(
            "This app only simulates battery display and a startup/shutdown animation inside the app. It cannot and does not change your device's real battery, power button, bootloader or shutdown behaviour.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

// Small helper to avoid pulling in indication/interactionSource boilerplate for simple taps
@Composable
fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    return this.then(
        Modifier.clickable(
            indication = null,
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            onClick = onClick
        )
    )
}

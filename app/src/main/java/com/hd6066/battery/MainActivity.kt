package com.hd6066.battery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hd6066.battery.ui.theme.HccBatteryTheme

class MainActivity : ComponentActivity() {

    private val vm: BatteryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by vm.state.collectAsState()
            HccBatteryTheme(amoled = state.amoledMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot(state = state, vm = vm)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshRealBattery()
    }
}

@Composable
private fun AppRoot(state: UiState, vm: BatteryViewModel) {
    var screen by remember { mutableStateOf("dashboard") }

    when {
        state.inPowerCycleScreen -> PowerCycleScreen(
            state = state,
            onExit = { vm.exitPowerCycle() },
            onFinished = { vm.exitPowerCycle() }
        )
        screen == "settings" -> SettingsScreen(
            state = state,
            onBack = { screen = "dashboard" },
            onPowerCycleEnabled = { vm.setPowerCycleEnabled(it) },
            onMaxAttempts = { vm.setMaxAttempts(it) },
            onAmoled = { vm.setAmoled(it) },
            onVibration = { vm.setVibration(it) },
            onResetCounter = { vm.resetCounter() }
        )
        else -> DashboardScreen(
            state = state,
            onToggleFake = { vm.setFakeEnabled(it) },
            onFakePercent = { vm.setFakePercent(it) },
            onPreset = { vm.setFakePercent(it) },
            onStartPowerCycle = { vm.startPowerCycle() },
            onOpenSettings = { screen = "settings" }
        )
    }
}

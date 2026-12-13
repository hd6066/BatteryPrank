package com.hd6066.battery

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RealBattery(
    val percent: Int = 0,
    val charging: Boolean = false,
    val temperature: Float? = null
)

data class Preset(val label: String, val percent: Int)

val DEFAULT_PRESETS = listOf(
    Preset("Critical", 0),
    Preset("Extremely Low", 1),
    Preset("Very Low", 5),
    Preset("Low", 10),
    Preset("Warning", 20),
    Preset("Normal", 50),
    Preset("Full", 100)
)

data class UiState(
    val fakeBatteryEnabled: Boolean = false,
    val fakePercent: Int = 15,
    val powerCycleEnabled: Boolean = true,
    val maxOffAttempts: Int = 8,
    val attemptCount: Int = 0,
    val amoledMode: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val real: RealBattery = RealBattery(),
    val inPowerCycleScreen: Boolean = false,
    val powerCycleShowsFake: Boolean = false
)

private const val PREFS = "hcc_battery_prefs"
private const val KEY_FAKE_ENABLED = "fake_enabled"
private const val KEY_FAKE_PERCENT = "fake_percent"
private const val KEY_POWER_CYCLE_ENABLED = "power_cycle_enabled"
private const val KEY_MAX_ATTEMPTS = "max_attempts"
private const val KEY_ATTEMPT_COUNT = "attempt_count"
private const val KEY_AMOLED = "amoled_mode"
private const val KEY_VIBRATION = "vibration_enabled"

class BatteryViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refreshRealBattery()
    }

    private fun load(): UiState = UiState(
        fakeBatteryEnabled = prefs.getBoolean(KEY_FAKE_ENABLED, false),
        fakePercent = prefs.getInt(KEY_FAKE_PERCENT, 15),
        powerCycleEnabled = prefs.getBoolean(KEY_POWER_CYCLE_ENABLED, true),
        maxOffAttempts = prefs.getInt(KEY_MAX_ATTEMPTS, 8),
        attemptCount = prefs.getInt(KEY_ATTEMPT_COUNT, 0),
        amoledMode = prefs.getBoolean(KEY_AMOLED, true),
        vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true)
    )

    private fun save() {
        val s = _state.value
        prefs.edit()
            .putBoolean(KEY_FAKE_ENABLED, s.fakeBatteryEnabled)
            .putInt(KEY_FAKE_PERCENT, s.fakePercent)
            .putBoolean(KEY_POWER_CYCLE_ENABLED, s.powerCycleEnabled)
            .putInt(KEY_MAX_ATTEMPTS, s.maxOffAttempts)
            .putInt(KEY_ATTEMPT_COUNT, s.attemptCount)
            .putBoolean(KEY_AMOLED, s.amoledMode)
            .putBoolean(KEY_VIBRATION, s.vibrationEnabled)
            .apply()
    }

    fun refreshRealBattery() {
        val app = getApplication<Application>()
        val intent = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        val temp = if (tempTenths != Int.MIN_VALUE) tempTenths / 10f else null
        _state.value = _state.value.copy(real = RealBattery(percent, charging, temp))
    }

    fun setFakeEnabled(on: Boolean) {
        _state.value = _state.value.copy(fakeBatteryEnabled = on)
        save()
    }

    fun setFakePercent(p: Int) {
        _state.value = _state.value.copy(fakePercent = p.coerceIn(0, 100))
        save()
    }

    fun setPowerCycleEnabled(on: Boolean) {
        _state.value = _state.value.copy(powerCycleEnabled = on)
        save()
    }

    fun setMaxAttempts(n: Int) {
        _state.value = _state.value.copy(maxOffAttempts = n.coerceIn(1, 20))
        save()
    }

    fun setAmoled(on: Boolean) {
        _state.value = _state.value.copy(amoledMode = on)
        save()
    }

    fun setVibration(on: Boolean) {
        _state.value = _state.value.copy(vibrationEnabled = on)
        save()
    }

    fun resetCounter() {
        _state.value = _state.value.copy(attemptCount = 0)
        save()
    }

    /** Starts the in-app fake power-cycle simulation (does not touch real device power). */
    fun startPowerCycle() {
        viewModelScope.launch {
            refreshRealBattery()
            val next = _state.value.attemptCount + 1
            val showsFake = next < _state.value.maxOffAttempts || _state.value.maxOffAttempts == 0
            // On the configured final attempt, show the real battery instead of fake-off
            val finalAttempt = next >= _state.value.maxOffAttempts
            _state.value = _state.value.copy(
                attemptCount = if (finalAttempt) 0 else next,
                inPowerCycleScreen = true,
                powerCycleShowsFake = !finalAttempt
            )
            save()
        }
    }

    fun exitPowerCycle() {
        _state.value = _state.value.copy(inPowerCycleScreen = false)
    }
}

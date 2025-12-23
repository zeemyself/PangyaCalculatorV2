package com.zeemyself.pangyacalculatorv2.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zeemyself.pangyacalculatorv2.logic.CCBs
import com.zeemyself.pangyacalculatorv2.logic.CCDunk
import com.zeemyself.pangyacalculatorv2.logic.CCTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val distance: String = "250",
    val height: String = "3.5",
    val wind: String = "3",
    val angle: String = "40",
    val terrain: String = "100",
    val slope: String = "0",
    val resultTomahawk: CalculationResult? = null,
    val resultDunk: CalculationResult? = null,
    val resultSpike: CalculationResult? = null
)

data class CalculationResult(
    val resultFront: String,
    val resultBack: String,
    val percentFront: String,
    val percentBack: String,
    val forceFront: String,
    val forceBack: String,
    val spinFront: String = "",
    val spinBack: String = ""
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val prefs = application.getSharedPreferences("pro", Context.MODE_PRIVATE)

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _uiState.update { currentState ->
            currentState.copy(
                distance = prefs.getString("distance", "250") ?: "250",
                height = prefs.getString("height", "3.5") ?: "3.5",
                wind = prefs.getString("wind", "3") ?: "3",
                angle = prefs.getString("angle", "40") ?: "40",
                terrain = prefs.getString("terrain", "100") ?: "100",
                slope = prefs.getString("slope", "0") ?: "0"
            )
        }
    }

    fun onDistanceChange(newValue: String) {
        _uiState.update { it.copy(distance = newValue) }
        saveSetting("distance", newValue)
    }

    fun onHeightChange(newValue: String) {
        _uiState.update { it.copy(height = newValue) }
        saveSetting("height", newValue)
    }

    fun onWindChange(newValue: String) {
        _uiState.update { it.copy(wind = newValue) }
        saveSetting("wind", newValue)
    }

    fun onAngleChange(newValue: String) {
        _uiState.update { it.copy(angle = newValue) }
        saveSetting("angle", newValue)
    }

    fun onTerrainChange(newValue: String) {
        _uiState.update { it.copy(terrain = newValue) }
        saveSetting("terrain", newValue)
    }

    fun onSlopeChange(newValue: String) {
        _uiState.update { it.copy(slope = newValue) }
        saveSetting("slope", newValue)
    }

    private fun saveSetting(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun calculate() {
        val s = _uiState.value
        val toma = CCTo(s.distance, s.height, s.wind, s.angle, s.terrain, s.slope)
        val dunk = CCDunk(s.distance, s.height, s.wind, s.angle, s.terrain, s.slope)
        val bs = CCBs(s.distance, s.height, s.wind, s.angle, s.terrain, s.slope)

        _uiState.update {
            it.copy(
                resultTomahawk = CalculationResult(
                    resultFront = toma.getResultFront().toString(),
                    resultBack = toma.getResultBack().toString(),
                    percentFront = "${toma.getPercentFront()}%",
                    percentBack = "${toma.getPercentBack()}%",
                    forceFront = toma.getForceFront().toString(),
                    forceBack = toma.getForceBack().toString()
                ),
                resultDunk = CalculationResult(
                    resultFront = dunk.getResultFront().toString(),
                    resultBack = dunk.getResultBack().toString(),
                    percentFront = "${dunk.getPercentFront()}%",
                    percentBack = "${dunk.getPercentBack()}%",
                    forceFront = dunk.getForceFront().toString(),
                    forceBack = dunk.getForceBack().toString(),
                    spinFront = dunk.getSpinFront().toString(),
                    spinBack = dunk.getSpinBack().toString()
                ),
                resultSpike = CalculationResult(
                    resultFront = bs.getResultFront().toString(),
                    resultBack = bs.getResultBack().toString(),
                    percentFront = "${bs.getPercentFront()}%",
                    percentBack = "${bs.getPercentBack()}%",
                    forceFront = bs.getForceFront().toString(),
                    forceBack = bs.getForceBack().toString(),
                    spinFront = bs.getSpinFront().toString(),
                    spinBack = bs.getSpinBack().toString()
                )
            )
        }
    }
}

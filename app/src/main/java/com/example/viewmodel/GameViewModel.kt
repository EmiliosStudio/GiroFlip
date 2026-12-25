package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.StatsRepository
import com.example.model.GamePhase
import com.example.model.LandedTrickEvent
import com.example.model.PlayerStats
import com.example.model.RunSummary
import com.example.model.SensitivityLevel
import com.example.model.SkateTrick
import com.example.model.TrickCatalog
import com.example.sensor.LiveTelemetry
import com.example.sensor.MotionTrickEngine
import com.example.sensor.TrickSensorCallback
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

data class SimFlipAnimation(
    val id: Long = 0L,
    val targetPitch: Float = 0f,
    val targetRoll: Float = 0f,
    val targetYaw: Float = 0f,
    val endsFaceDown: Boolean = false
)

data class GameUiState(
    val phase: GamePhase = GamePhase.READY,
    val currentScore: Int = 0,
    val currentStreak: Int = 0,
    val bestStreakThisRun: Int = 0,
    val tricksThisRun: Int = 0,
    val comboProgress: Float = 0f,
    val lastLanded: LandedTrickEvent? = null,
    val isNewRecordThisRun: Boolean = false,
    val isSafetyMode: Boolean = false,
    val telemetry: LiveTelemetry = LiveTelemetry(),
    val stats: PlayerStats = PlayerStats(),
    val statsLoaded: Boolean = false,
    val simFlip: SimFlipAnimation = SimFlipAnimation(),
    val bailFlashTrigger: Long = 0L,
    val popupVisible: Boolean = false,
    val showSafetyDialog: Boolean = false,
    val recentFeed: List<LandedTrickEvent> = emptyList(),
    val calibratedBannerTrigger: Long = 0L
)

class GameViewModel(application: Application) : AndroidViewModel(application), TrickSensorCallback {

    private val repository = StatsRepository(application)
    private val soundEngine = SoundEngine(application)
    private val motionEngine = MotionTrickEngine(application, this)

    private val _uiState = MutableStateFlow(
        GameUiState(
            isSafetyMode = !motionEngine.hasGyroscope,
            telemetry = LiveTelemetry(
                hasGyroscope = motionEngine.hasGyroscope,
                hasAccelerometer = motionEngine.hasAccelerometer
            )
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var eventCounter = 0L
    private var lastTrickId: String? = null
    private var comboJob: Job? = null
    private var popupJob: Job? = null
    private var simJob: Job? = null
    private var isResumed = false
    private var isOnPlayTab = true

    private val comboWindowMs = 8500L

    init {
        viewModelScope.launch {
            repository.statsFlow.collect { loadedStats ->
                soundEngine.soundEnabled = loadedStats.soundEnabled
                soundEngine.hapticsEnabled = loadedStats.hapticsEnabled
                motionEngine.sensitivity = loadedStats.sensitivity
                _uiState.update { current ->
                    val shouldShowTip = !current.statsLoaded && !loadedStats.safetyTipDismissed
                    current.copy(
                        stats = loadedStats,
                        statsLoaded = true,
                        showSafetyDialog = current.showSafetyDialog || shouldShowTip
                    )
                }
            }
        }
    }

    fun onResume() {
        isResumed = true
        updateSensorState()
    }

    fun onPause() {
        isResumed = false
        updateSensorState()
    }

    fun setOnPlayTab(onPlay: Boolean) {
        isOnPlayTab = onPlay
        updateSensorState()
    }

    private fun updateSensorState() {
        val state = _uiState.value
        val shouldListen = isResumed && isOnPlayTab && !state.isSafetyMode && state.phase != GamePhase.BAILED
        motionEngine.isActiveListening = shouldListen
        motionEngine.canTriggerBailOnRestingFaceDown = !state.isSafetyMode && state.phase != GamePhase.BAILED && state.tricksThisRun > 0
        if (isResumed && isOnPlayTab && !state.isSafetyMode) {
            motionEngine.start()
        } else {
            motionEngine.stop()
        }
    }

    fun toggleSafetyMode() {
        soundEngine.playTap()
        _uiState.update { current ->
            val nextSafety = !current.isSafetyMode
            current.copy(
                isSafetyMode = nextSafety,
                phase = if (current.phase == GamePhase.SPINNING) GamePhase.READY else current.phase
            )
        }
        if (!_uiState.value.isSafetyMode) {
            motionEngine.resetForNewRound()
        }
        updateSensorState()
    }

    fun calibrateNeutral() {
        soundEngine.playTap()
        motionEngine.calibrateNeutral()
        _uiState.update { it.copy(calibratedBannerTrigger = System.currentTimeMillis()) }
    }

    fun dismissSafetyDialog() {
        soundEngine.playTap()
        _uiState.update { it.copy(showSafetyDialog = false) }
        viewModelScope.launch {
            repository.dismissSafetyTip()
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.stats.soundEnabled
        soundEngine.soundEnabled = next
        if (next) soundEngine.playTap()
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.stats.hapticsEnabled
        soundEngine.hapticsEnabled = next
        if (next) soundEngine.playTap()
        viewModelScope.launch {
            repository.setHapticsEnabled(next)
        }
    }

    fun setSensitivity(level: SensitivityLevel) {
        soundEngine.playTap()
        motionEngine.sensitivity = level
        viewModelScope.launch {
            repository.setSensitivity(level)
        }
    }

    fun resetRecords() {
        soundEngine.playTap()
        viewModelScope.launch {
            repository.resetAllRecords()
        }
    }

    fun restartRun() {
        soundEngine.playPop()
        comboJob?.cancel()
        popupJob?.cancel()
        simJob?.cancel()
        lastTrickId = null
        _uiState.update {
            it.copy(
                phase = GamePhase.READY,
                currentScore = 0,
                currentStreak = 0,
                bestStreakThisRun = 0,
                tricksThisRun = 0,
                comboProgress = 0f,
                lastLanded = null,
                popupVisible = false,
                isNewRecordThisRun = false,
                recentFeed = emptyList()
            )
        }
        motionEngine.resetForNewRound()
        updateSensorState()
    }

    fun simulateTrick(trick: SkateTrick) {
        if (_uiState.value.phase == GamePhase.BAILED || _uiState.value.phase == GamePhase.SPINNING) return
        simJob?.cancel()
        simJob = viewModelScope.launch {
            onSpinStarted()
            eventCounter++
            val flipId = eventCounter
            _uiState.update {
                it.copy(
                    simFlip = SimFlipAnimation(
                        id = flipId,
                        targetPitch = trick.simPitchDeg,
                        targetRoll = trick.simRollDeg,
                        targetYaw = trick.simYawDeg,
                        endsFaceDown = false
                    )
                )
            }
            delay(760L)
            if (_uiState.value.phase == GamePhase.SPINNING) {
                val isPerfect = Random.nextFloat() < 0.45f
                onTrickLanded(
                    trick = trick,
                    pitchDeg = trick.simPitchDeg,
                    rollDeg = trick.simRollDeg,
                    yawDeg = trick.simYawDeg,
                    isPerfect = isPerfect
                )
            }
        }
    }

    fun simulateRandomTrick() {
        val pool = TrickCatalog.all
        val picked = pool[Random.nextInt(pool.size)]
        simulateTrick(picked)
    }

    fun simulateBail() {
        if (_uiState.value.phase == GamePhase.BAILED || _uiState.value.phase == GamePhase.SPINNING) return
        simJob?.cancel()
        simJob = viewModelScope.launch {
            onSpinStarted()
            eventCounter++
            val flipId = eventCounter
            _uiState.update {
                it.copy(
                    simFlip = SimFlipAnimation(
                        id = flipId,
                        targetPitch = 180f,
                        targetRoll = 30f,
                        targetYaw = 0f,
                        endsFaceDown = true
                    )
                )
            }
            delay(680L)
            if (_uiState.value.phase == GamePhase.SPINNING) {
                onBailFaceDown()
            }
        }
    }

    override fun onTelemetry(telemetry: LiveTelemetry) {
        _uiState.update { current ->
            if (current.isSafetyMode) current else current.copy(telemetry = telemetry)
        }
    }

    override fun onSpinStarted() {
        if (_uiState.value.phase == GamePhase.BAILED) return
        soundEngine.playPop()
        _uiState.update { it.copy(phase = GamePhase.SPINNING) }
    }

    override fun onTrickLanded(
        trick: SkateTrick,
        pitchDeg: Float,
        rollDeg: Float,
        yawDeg: Float,
        isPerfect: Boolean
    ) {
        val current = _uiState.value
        if (current.phase == GamePhase.BAILED) return

        val newStreak = current.currentStreak + 1
        val multiplier = newStreak.coerceIn(1, 10)
        val isVariety = lastTrickId != null && lastTrickId != trick.id
        val isNewTrick = (current.stats.trickCounts[trick.id] ?: 0) == 0

        var bonusFactor = 1f
        if (isPerfect) bonusFactor += 0.25f
        if (isVariety) bonusFactor += 0.15f
        val earnedPoints = (trick.basePoints * bonusFactor * multiplier).roundToInt()

        val newRunScore = current.currentScore + earnedPoints
        val newBestStreakThisRun = maxOf(current.bestStreakThisRun, newStreak)
        val wasRecord = current.stats.highScore
        val isNowRecord = newRunScore > wasRecord && (current.isNewRecordThisRun || wasRecord > 0)

        eventCounter++
        val event = LandedTrickEvent(
            id = eventCounter,
            trick = trick,
            totalPoints = earnedPoints,
            basePoints = trick.basePoints,
            streakMultiplier = multiplier,
            isPerfect = isPerfect,
            isVarietyBonus = isVariety,
            isNewTrick = isNewTrick,
            isNewRecord = isNowRecord && !current.isNewRecordThisRun,
            pitchDeg = pitchDeg.roundToInt(),
            rollDeg = rollDeg.roundToInt(),
            yawDeg = yawDeg.roundToInt()
        )
        lastTrickId = trick.id

        soundEngine.playTrickLanded(streak = multiplier, isNewRecord = event.isNewRecord)

        _uiState.update {
            it.copy(
                phase = GamePhase.READY,
                currentScore = newRunScore,
                currentStreak = newStreak,
                bestStreakThisRun = newBestStreakThisRun,
                tricksThisRun = it.tricksThisRun + 1,
                comboProgress = 1f,
                lastLanded = event,
                popupVisible = true,
                isNewRecordThisRun = it.isNewRecordThisRun || newRunScore > wasRecord,
                recentFeed = (listOf(event) + it.recentFeed).take(4)
            )
        }

        viewModelScope.launch {
            repository.recordTrickLanded(
                trickId = trick.id,
                currentRunScore = newRunScore,
                currentStreak = newStreak
            )
        }

        startComboTimer()
        schedulePopupFade()
        updateSensorState()
    }

    override fun onBailFaceDown() {
        val current = _uiState.value
        if (current.phase == GamePhase.BAILED) return

        comboJob?.cancel()
        popupJob?.cancel()
        soundEngine.playBail()

        val summary = RunSummary(
            score = current.currentScore,
            tricksLanded = current.tricksThisRun,
            bestStreak = current.bestStreakThisRun,
            timestampMs = System.currentTimeMillis()
        )

        _uiState.update {
            it.copy(
                phase = GamePhase.BAILED,
                currentStreak = 0,
                comboProgress = 0f,
                popupVisible = false,
                bailFlashTrigger = System.currentTimeMillis()
            )
        }

        viewModelScope.launch {
            repository.recordBail(summary)
        }
        updateSensorState()
    }

    private fun startComboTimer() {
        comboJob?.cancel()
        comboJob = viewModelScope.launch {
            val startMs = System.currentTimeMillis()
            while (true) {
                val elapsed = System.currentTimeMillis() - startMs
                val remaining = (1f - elapsed.toFloat() / comboWindowMs).coerceIn(0f, 1f)
                _uiState.update { it.copy(comboProgress = remaining) }
                if (remaining <= 0f) {
                    _uiState.update { it.copy(currentStreak = 0) }
                    lastTrickId = null
                    break
                }
                delay(40L)
            }
        }
    }

    private fun schedulePopupFade() {
        popupJob?.cancel()
        popupJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(popupVisible = false) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        motionEngine.stop()
        comboJob?.cancel()
        popupJob?.cancel()
        simJob?.cancel()
    }
}

package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientType
import com.example.audio.AudioEngine
import com.example.audio.SoundType
import com.example.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

enum class Phase {
    IDLE,
    INHALE,
    HOLD_FULL,
    EXHALE,
    HOLD_EMPTY
}

class BreathingViewModel(application: Application) : AndroidViewModel(application) {
    private val database = BreathingDatabase.getDatabase(application, viewModelScope)
    private val repository = BreathingRepository(database.breathingDao())
    val audioEngine = AudioEngine()

    // Configuration / Timers
    val inhaleTime = MutableStateFlow(4)
    val holdFullTime = MutableStateFlow(4)
    val exhaleTime = MutableStateFlow(4)
    val holdEmptyTime = MutableStateFlow(0) // Default 0 means no empty hold
    val maxRounds = MutableStateFlow(0) // 0 means infinite

    // Session status
    val isActive = MutableStateFlow(false)
    val currentPhase = MutableStateFlow(Phase.IDLE)
    val timeLeftInPhase = MutableStateFlow(0)
    val phaseDurationSeconds = MutableStateFlow(1)
    val currentRound = MutableStateFlow(1)

    // Sound preferences
    val phaseSound = MutableStateFlow(SoundType.TIBETAN_BOWL)
    val ambientSound = MutableStateFlow(AmbientType.NONE)
    val isHapticEnabled = MutableStateFlow(true)

    // Navigation and screen UI state
    val showOnboarding = MutableStateFlow(true)

    // DB flows
    val favoritePatterns: StateFlow<List<FavoritePattern>> = repository.favoritePatterns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSessions: StateFlow<List<BreathingSession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var timerJob: Job? = null
    private var sessionStartTime = 0L

    init {
        val prefs = application.getSharedPreferences("breathbell_prefs", Context.MODE_PRIVATE)
        showOnboarding.value = prefs.getBoolean("show_onboarding", true)
    }

    fun completeOnboarding() {
        showOnboarding.value = false
        val prefs = getApplication<Application>().getSharedPreferences("breathbell_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("show_onboarding", false).apply()
    }

    fun startSession() {
        if (isActive.value) return
        isActive.value = true
        currentRound.value = 1
        sessionStartTime = System.currentTimeMillis()
        
        // Start background ambient if selected
        audioEngine.startAmbient(ambientSound.value)

        startPhase(Phase.INHALE)
    }

    private fun startPhase(phase: Phase) {
        currentPhase.value = phase
        val duration = when (phase) {
            Phase.INHALE -> inhaleTime.value
            Phase.HOLD_FULL -> holdFullTime.value
            Phase.EXHALE -> exhaleTime.value
            Phase.HOLD_EMPTY -> holdEmptyTime.value
            else -> 0
        }

        phaseDurationSeconds.value = if (duration > 0) duration else 1
        timeLeftInPhase.value = duration

        if (duration > 0) {
            // Play start bell
            audioEngine.playPhaseSound(phaseSound.value)
            triggerHaptic()
            
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (timeLeftInPhase.value > 0) {
                    delay(1000)
                    timeLeftInPhase.value -= 1
                }
                transitionToNextPhase()
            }
        } else {
            // If phase duration is 0, transition to next
            transitionToNextPhase()
        }
    }

    private fun transitionToNextPhase() {
        when (currentPhase.value) {
            Phase.INHALE -> {
                if (holdFullTime.value > 0) {
                    startPhase(Phase.HOLD_FULL)
                } else {
                    startPhase(Phase.EXHALE)
                }
            }
            Phase.HOLD_FULL -> {
                startPhase(Phase.EXHALE)
            }
            Phase.EXHALE -> {
                if (holdEmptyTime.value > 0) {
                    startPhase(Phase.HOLD_EMPTY)
                } else {
                    finishRound()
                }
            }
            Phase.HOLD_EMPTY -> {
                finishRound()
            }
            else -> {}
        }
    }

    private fun finishRound() {
        val nextRound = currentRound.value + 1
        val limit = maxRounds.value
        if (limit > 0 && nextRound > limit) {
            // Session completed!
            stopSession(saveSession = true)
        } else {
            currentRound.value = nextRound
            startPhase(Phase.INHALE)
        }
    }

    fun stopSession(saveSession: Boolean = false) {
        if (!isActive.value) return
        isActive.value = false
        timerJob?.cancel()
        timerJob = null
        currentPhase.value = Phase.IDLE
        audioEngine.stopAmbient()

        if (saveSession) {
            val roundsCompleted = if (currentRound.value > maxRounds.value && maxRounds.value > 0) maxRounds.value else currentRound.value
            val totalSecs = (System.currentTimeMillis() - sessionStartTime) / 1000L
            viewModelScope.launch {
                repository.insertSession(
                    BreathingSession(
                        durationSeconds = totalSecs.toInt(),
                        inhale = inhaleTime.value,
                        hold = holdFullTime.value,
                        exhale = exhaleTime.value,
                        roundsCompleted = roundsCompleted
                    )
                )
            }
        }
    }

    fun resetSession() {
        stopSession(saveSession = false)
    }

    fun applyPreset(inhale: Int, holdFull: Int, exhale: Int, holdEmpty: Int = 0) {
        stopSession()
        inhaleTime.value = inhale
        holdFullTime.value = holdFull
        exhaleTime.value = exhale
        holdEmptyTime.value = holdEmpty
    }

    fun saveCurrentAsFavorite(name: String) {
        viewModelScope.launch {
            repository.insertFavorite(
                FavoritePattern(
                    name = name,
                    inhale = inhaleTime.value,
                    hold = holdFullTime.value,
                    exhale = exhaleTime.value
                )
            )
        }
    }

    fun deleteFavorite(pattern: FavoritePattern) {
        viewModelScope.launch {
            repository.deleteFavorite(pattern)
        }
    }

    fun updateAmbient(type: AmbientType) {
        ambientSound.value = type
        if (isActive.value) {
            audioEngine.startAmbient(type)
        }
    }

    private fun triggerHaptic() {
        if (!isHapticEnabled.value) return
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(80)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}

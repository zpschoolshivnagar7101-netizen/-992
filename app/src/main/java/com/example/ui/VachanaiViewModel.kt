package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MarathiTtsManager
import com.example.audio.RecorderState
import com.example.audio.SoundEffects
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechState
import com.example.audio.VoiceRecorderHelper
import com.example.data.AppDatabase
import com.example.data.VachanaiData
import com.example.data.VachanaiRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProgressSnapshot(
    val totalStars: Int = 0,
    val swarDone: Int = 0,
    val wordsDone: Int = 0,
    val sentencesDone: Int = 0,
    val passagesDone: Int = 0,
    val gamesDone: Int = 0,
    val completedKeys: Set<String> = emptySet(),
    val soundEnabled: Boolean = true
)

sealed interface DataUiState {
    data object Loading : DataUiState
    data class Ready(val data: VachanaiData) : DataUiState
    data class Error(val message: String) : DataUiState
}

data class RewardToast(
    val message: String,
    val starsAdded: Int
)

class VachanaiViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = VachanaiRepository(application, db.vachanaiDao())

    val tts = MarathiTtsManager(application)
    val soundEffects = SoundEffects()
    val recorder = VoiceRecorderHelper(application)

    private val _dataState = MutableStateFlow<DataUiState>(DataUiState.Loading)
    val dataState: StateFlow<DataUiState> = _dataState.asStateFlow()

    private val _rewardToast = MutableSharedFlow<RewardToast>(extraBufferCapacity = 4)
    val rewardToast: SharedFlow<RewardToast> = _rewardToast.asSharedFlow()

    private val _splashCompleted = MutableStateFlow(false)
    val splashCompleted: StateFlow<Boolean> = _splashCompleted.asStateFlow()

    val speechState: StateFlow<SpeechState> = tts.state
    val recorderState: StateFlow<RecorderState> = recorder.state

    // Allows jumping directly from a Passage card to its matching MCQ quiz in Games
    private val _pendingQuizPassageId = MutableStateFlow<Int?>(null)
    val pendingQuizPassageId: StateFlow<Int?> = _pendingQuizPassageId.asStateFlow()

    val progress: StateFlow<ProgressSnapshot> = combine(
        repository.allCompleted,
        repository.totalStars,
        repository.swarCount,
        repository.wordCount,
        repository.sentenceCount,
        repository.passageCount,
        repository.gameCount,
        repository.soundEnabledPref
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val completed = values[0] as List<com.example.data.CompletedItemEntity>
        val total = values[1] as Int
        val swar = values[2] as Int
        val words = values[3] as Int
        val sentences = values[4] as Int
        val passages = values[5] as Int
        val games = values[6] as Int
        val soundStr = values[7] as String?
        val soundOn = soundStr?.toBooleanStrictOrNull() ?: true
        soundEffects.setEnabled(soundOn)
        ProgressSnapshot(
            totalStars = total,
            swarDone = swar,
            wordsDone = words,
            sentencesDone = sentences,
            passagesDone = passages,
            gamesDone = games,
            completedKeys = completed.map { it.itemKey }.toSet(),
            soundEnabled = soundOn
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProgressSnapshot()
    )

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _dataState.value = DataUiState.Loading
            try {
                val data = repository.loadCurriculum()
                _dataState.value = DataUiState.Ready(data)
            } catch (e: Throwable) {
                _dataState.value = DataUiState.Error("डेटा लोड करताना अडचण आली: ${e.message ?: ""}")
            }
        }
    }

    fun markSplashCompleted() {
        _splashCompleted.value = true
    }

    fun playTap() = soundEffects.playTap()

    fun speak(text: String, tag: String = "plain") {
        soundEffects.playTap()
        tts.speak(text, tag)
    }

    fun stopSpeaking() {
        tts.stop()
    }

    fun setSpeed(speed: SpeechSpeed) {
        soundEffects.playTap()
        tts.setSpeed(speed)
    }

    fun speakLetter(letter: String) {
        soundEffects.playTap()
        tts.speakLetter(letter)
    }

    fun speakSyllables(word: String, syllables: List<String>) {
        soundEffects.playTap()
        tts.speakSyllables(word, syllables)
    }

    fun openTtsSettings(context: android.content.Context) {
        tts.openVoiceInstallSettings(context)
    }

    fun toggleSound() {
        val next = !progress.value.soundEnabled
        viewModelScope.launch {
            repository.setSoundEnabled(next)
            soundEffects.setEnabled(next)
            if (next) soundEffects.playTap()
        }
    }

    fun markCompleted(itemKey: String, category: String, stars: Int, labelMr: String) {
        viewModelScope.launch {
            val isNew = repository.markCompleted(itemKey, category, stars)
            if (isNew) {
                soundEffects.playStar()
                _rewardToast.emit(RewardToast(labelMr, stars))
            } else {
                soundEffects.playTap()
            }
        }
    }

    fun requestPassageQuiz(passageId: Int) {
        _pendingQuizPassageId.value = passageId
    }

    fun consumePendingQuizPassageId(): Int? {
        val id = _pendingQuizPassageId.value
        _pendingQuizPassageId.value = null
        return id
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            soundEffects.playTap()
        }
    }

    override fun onCleared() {
        tts.shutdown()
        soundEffects.release()
        recorder.release()
        super.onCleared()
    }
}

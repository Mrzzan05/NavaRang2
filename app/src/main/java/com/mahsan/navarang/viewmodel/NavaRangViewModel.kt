package com.mahsan.navarang.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahsan.navarang.audio.BellAudioEngine
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.data.repository.ProgressStore
import com.mahsan.navarang.data.repository.SongRepository
import com.mahsan.navarang.data.repository.UserPreferences
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen { HOME, PLAY, FREE_PLAY }
enum class PlaySpeed(val labelFa: String, val multiplier: Double) {
    SLOW("آرام", 0.65),
    NORMAL("معمولی", 1.0),
    FAST("شاد", 1.25)
}

data class NavaRangUiState(
    val screen: AppScreen = AppScreen.HOME,
    val songs: List<Song> = emptyList(),
    val selectedDifficulty: String = "all",
    val currentSong: Song? = null,
    val currentStepIndex: Int = 0,
    val octaveShift: Int = 0, // 0 = default, 1 = shift up by 1 octave when possible
    val speed: PlaySpeed = PlaySpeed.NORMAL,
    val isPlayingDemo: Boolean = false,
    val activeNoteIndex: Int? = null,
    val practiceMode: Boolean = false,
    val practiceNoteIndex: Int = 0,
    val practiceFeedback: String? = null,
    val highlightedBarId: Int? = null,
    val lastTappedBarId: Int? = null,
    val celebrationMessage: String? = null,
    val celebrationHasNext: Boolean = false,
    val noteTick: Int = 0,
    val prefs: UserPreferences = UserPreferences()
)

class NavaRangViewModel(application: Application) : AndroidViewModel(application) {
    private val songRepository = SongRepository(application)
    private val progressStore = ProgressStore(application)
    private val audioEngine = BellAudioEngine(application)

    private val _uiState = MutableStateFlow(NavaRangUiState())
    val uiState: StateFlow<NavaRangUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null

    init {
        val loadedSongs = songRepository.loadAllSongs()
        _uiState.update { it.copy(songs = loadedSongs) }

        viewModelScope.launch {
            progressStore.preferences.collect { prefs ->
                _uiState.update { it.copy(prefs = prefs) }
            }
        }
    }

    fun selectDifficulty(diff: String) {
        _uiState.update { it.copy(selectedDifficulty = diff) }
    }

    fun openSong(song: Song) {
        stopPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAY,
                currentSong = song,
                currentStepIndex = 0,
                octaveShift = 0,
                practiceMode = false,
                practiceNoteIndex = 0,
                practiceFeedback = null,
                highlightedBarId = null,
                activeNoteIndex = null
            )
        }
    }

    fun openFreePlay() {
        stopPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.FREE_PLAY,
                practiceMode = false,
                highlightedBarId = null,
                lastTappedBarId = null
            )
        }
    }

    fun goHome() {
        stopPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME,
                celebrationMessage = null,
                practiceMode = false,
                highlightedBarId = null,
                activeNoteIndex = null
            )
        }
    }

    fun selectStep(index: Int) {
        stopPlayback()
        _uiState.update {
            it.copy(
                currentStepIndex = index,
                practiceMode = false,
                practiceNoteIndex = 0,
                practiceFeedback = null,
                highlightedBarId = null,
                activeNoteIndex = null
            )
        }
    }

    fun setSpeed(speed: PlaySpeed) {
        _uiState.update { it.copy(speed = speed) }
    }

    fun toggleOctaveShift() {
        stopPlayback()
        _uiState.update { state ->
            val nextShift = if (state.octaveShift == 0) 1 else 0
            val nextBar = if (state.practiceMode) {
                resolveTargetBar(state.copy(octaveShift = nextShift))
            } else null
            state.copy(octaveShift = nextShift, highlightedBarId = nextBar?.id)
        }
    }

    fun setColorProfile(profile: ColorProfile) {
        viewModelScope.launch { progressStore.setColorProfile(profile) }
    }

    fun toggleShowNoteLetters() {
        viewModelScope.launch { progressStore.setShowNoteLetters(!_uiState.value.prefs.showNoteLetters) }
    }

    fun toggleMute() {
        viewModelScope.launch { progressStore.setMuted(!_uiState.value.prefs.muted) }
    }

    fun toggleDemoPlayback() {
        if (_uiState.value.isPlayingDemo) {
            stopPlayback()
            return
        }
        val state = _uiState.value
        val song = state.currentSong ?: return
        val step = song.steps.getOrNull(state.currentStepIndex) ?: return

        stopPlayback()
        _uiState.update {
            it.copy(
                isPlayingDemo = true,
                practiceMode = false,
                practiceFeedback = null
            )
        }

        playbackJob = viewModelScope.launch {
            val baseBeatMs = (60_000.0 / song.defaultBpm) / _uiState.value.speed.multiplier
            step.notes.forEachIndexed { idx, songNote ->
                val bar = resolveBar(songNote.pitch, songNote.octave, _uiState.value.octaveShift)
                _uiState.update {
                    it.copy(
                        activeNoteIndex = idx,
                        highlightedBarId = bar?.id,
                        noteTick = it.noteTick + 1
                    )
                }
                if (bar != null) {
                    audioEngine.playBar(bar.id, _uiState.value.prefs.muted)
                }
                delay((songNote.beats * baseBeatMs).toLong().coerceAtLeast(180L))
            }
            stopPlayback()
        }
    }

    fun startPractice() {
        stopPlayback()
        val state = _uiState.value
        val song = state.currentSong ?: return
        val step = song.steps.getOrNull(state.currentStepIndex) ?: return
        val firstNote = step.notes.firstOrNull() ?: return
        val targetBar = resolveBar(firstNote.pitch, firstNote.octave, state.octaveShift)

        _uiState.update {
            it.copy(
                practiceMode = true,
                practiceNoteIndex = 0,
                activeNoteIndex = 0,
                highlightedBarId = targetBar?.id,
                noteTick = it.noteTick + 1,
                practiceFeedback = "روی تیغه‌ی درخشان بزن! 👇"
            )
        }
    }

    fun exitPractice() {
        _uiState.update {
            it.copy(
                practiceMode = false,
                practiceNoteIndex = 0,
                activeNoteIndex = null,
                highlightedBarId = null,
                practiceFeedback = null
            )
        }
    }

    fun onBarTapped(bar: BellBar) {
        audioEngine.playBar(bar.id, _uiState.value.prefs.muted)
        _uiState.update { it.copy(lastTappedBarId = bar.id) }

        val state = _uiState.value
        if (!state.practiceMode) return

        val song = state.currentSong ?: return
        val step = song.steps.getOrNull(state.currentStepIndex) ?: return
        val expectedNote = step.notes.getOrNull(state.practiceNoteIndex) ?: return
        val expectedBar = resolveBar(expectedNote.pitch, expectedNote.octave, state.octaveShift)

        if (expectedBar != null && bar.id == expectedBar.id) {
            val nextIdx = state.practiceNoteIndex + 1
            if (nextIdx >= step.notes.size) {
                viewModelScope.launch {
                    progressStore.markStepCompleted(song.id, step.id)
                }
                _uiState.update {
                    it.copy(
                        practiceMode = false,
                        practiceNoteIndex = 0,
                        activeNoteIndex = null,
                        highlightedBarId = null,
                        practiceFeedback = null
                    )
                }
                showCelebration(
                    "آفرین قهرمان! مرحله ${step.id} رو عالی زدی",
                    hasNext = state.currentStepIndex < song.steps.lastIndex
                )
            } else {
                val nextNote = step.notes[nextIdx]
                val nextBar = resolveBar(nextNote.pitch, nextNote.octave, state.octaveShift)
                _uiState.update {
                    it.copy(
                        practiceNoteIndex = nextIdx,
                        activeNoteIndex = nextIdx,
                        highlightedBarId = nextBar?.id,
                        noteTick = it.noteTick + 1,
                        practiceFeedback = "عالی! حالا رنگ بعدی... 🌟"
                    )
                }
            }
        } else {
            val expectedPitch = Pitch.fromSymbol(expectedNote.pitch)
            val colorName = expectedPitch?.let { state.prefs.colorProfile.styleFor(it).nameFa } ?: ""
            _uiState.update {
                it.copy(practiceFeedback = "نزدیک بود! تیغه «$colorName» چشمک‌زن رو بزن 🌟")
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _uiState.update {
            it.copy(
                isPlayingDemo = false,
                activeNoteIndex = if (it.practiceMode) it.practiceNoteIndex else null,
                highlightedBarId = if (it.practiceMode) resolveTargetBar(it)?.id else null
            )
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(celebrationMessage = null) }
    }

    /** "Next step" button on the celebration card (or back to the song list after the last step). */
    fun celebrationNext() {
        val state = _uiState.value
        dismissCelebration()
        if (state.celebrationHasNext) {
            selectStep(state.currentStepIndex + 1)
            startPractice()
        } else {
            goHome()
        }
    }

    /** "Play it again" button on the celebration card. */
    fun celebrationRepeat() {
        dismissCelebration()
        startPractice()
    }

    private fun showCelebration(msg: String, hasNext: Boolean) {
        _uiState.update { it.copy(celebrationMessage = msg, celebrationHasNext = hasNext) }
    }

    private fun resolveTargetBar(state: NavaRangUiState): BellBar? {
        val step = state.currentSong?.steps?.getOrNull(state.currentStepIndex) ?: return null
        val note = step.notes.getOrNull(state.practiceNoteIndex) ?: return null
        return resolveBar(note.pitch, note.octave, state.octaveShift)
    }

    fun resolveBar(pitchSymbol: String, baseOctave: Int, shift: Int): BellBar? {
        val pitch = Pitch.fromSymbol(pitchSymbol) ?: return null
        val targetOctave = (baseOctave + shift).coerceIn(1, if (pitch == Pitch.C) 3 else 2)
        return RahaInstrument.findBar(pitch, targetOctave)
            ?: RahaInstrument.findBar(pitch, baseOctave)
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}

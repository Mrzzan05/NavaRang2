package com.mahsan.navarang.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahsan.navarang.audio.BellAudioEngine
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.data.model.SongNote
import com.mahsan.navarang.data.repository.NotationMode
import com.mahsan.navarang.data.repository.ProgressStore
import com.mahsan.navarang.data.repository.SongRepository
import com.mahsan.navarang.data.repository.UserPreferences
import com.mahsan.navarang.ui.util.toFa
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen { HOME, PLAY, FREE_PLAY, EAR_GAME, STICKERS }

enum class PlaySpeed(val labelFa: String, val multiplier: Double) {
    SLOW("آرام", 0.65), NORMAL("معمولی", 1.0), FAST("شاد", 1.25)
}

enum class EarGameLevel(val key: String, val labelFa: String, val length: Int, val maxBarIndex: Int) {
    EASY("easy", "آسان", 3, 4),
    MEDIUM("medium", "متوسط", 4, 7),
    HARD("hard", "قهرمان", 5, 11);

    companion object {
        fun fromKey(key: String): EarGameLevel = entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: EASY
    }
}

data class RecordedHit(val barId: Int, val offsetMs: Long)

data class NavaRangUiState(
    val screen: AppScreen = AppScreen.HOME,
    val songs: List<Song> = emptyList(),
    val selectedDifficulty: String = "all",
    val currentSong: Song? = null,
    val currentStepIndex: Int = 0,
    val isConcertMode: Boolean = false,
    val octaveShift: Int = 0,
    val speed: PlaySpeed = PlaySpeed.NORMAL,
    val isPlayingDemo: Boolean = false,
    val activeNoteIndex: Int? = null,
    val practiceMode: Boolean = false,
    val practiceNoteIndex: Int = 0,
    val practiceFeedback: String? = null,
    val highlightedBarId: Int? = null,
    val lastTappedBarId: Int? = null,
    val wrongTapBarId: Int? = null,
    val wrongTapTick: Int = 0,
    val rightTapTick: Int = 0,
    val celebrationMessage: String? = null,
    val celebrationHasNext: Boolean = false,
    val celebrationIsConcert: Boolean = false,
    val noteTick: Int = 0,
    val isRecording: Boolean = false,
    val isPlayingRecording: Boolean = false,
    val isPlayingRainbow: Boolean = false,
    val recordedHits: List<RecordedHit> = emptyList(),
    val recentFreePlayBars: List<Int> = emptyList(),
    val earLevel: EarGameLevel = EarGameLevel.EASY,
    val earPattern: List<Int> = emptyList(),
    val earInputIndex: Int = 0,
    val earIsPlayingPattern: Boolean = false,
    val earPlayingSlotIndex: Int? = null,
    val earShowVisualHint: Boolean = true,
    val earStreak: Int = 0,
    val earFeedback: String = "گوش بده و همون رنگ‌ها رو بزن!",
    val earRoundWon: Boolean = false,
    val earWrongTick: Int = 0,
    val playingStickerSongId: String? = null,
    val prefs: UserPreferences = UserPreferences()
) {
    fun activeSongNotes(): List<SongNote> {
        val song = currentSong ?: return emptyList()
        return if (isConcertMode) song.steps.flatMap { it.notes } else song.steps.getOrNull(currentStepIndex)?.notes ?: emptyList()
    }

    fun canShiftOctave(): Boolean = notesFitOctaveShift(activeSongNotes(), 1)
}

private fun notesFitOctaveShift(notes: List<SongNote>, shift: Int): Boolean {
    if (notes.isEmpty()) return false
    return notes.all { n ->
        val pitch = Pitch.fromSymbol(n.pitch) ?: return@all false
        val maxOctave = if (pitch == Pitch.C) 3 else 2
        (n.octave + shift) in 1..maxOctave
    }
}

class NavaRangViewModel(application: Application) : AndroidViewModel(application) {
    private val songRepository = SongRepository(application)
    private val progressStore = ProgressStore(application)
    private val audioEngine = BellAudioEngine(application)

    private val _uiState = MutableStateFlow(NavaRangUiState())
    val uiState: StateFlow<NavaRangUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var chimeJob: Job? = null
    private var recordingStartMs: Long = 0L

    init {
        _uiState.update { it.copy(songs = songRepository.loadAllSongs()) }
        viewModelScope.launch { progressStore.preferences.collect { prefs -> _uiState.update { it.copy(prefs = prefs) } } }
    }

    fun selectDifficulty(diff: String) { _uiState.update { it.copy(selectedDifficulty = diff) } }

    fun openSong(song: Song, concertMode: Boolean = false) {
        stopAllPlayback()
        val notes = if (concertMode) song.steps.flatMap { it.notes } else song.steps.firstOrNull()?.notes.orEmpty()
        val desiredShift = (song.defaultOctave - 1).coerceIn(0, 1)
        val safeShift = if (desiredShift > 0 && notesFitOctaveShift(notes, desiredShift)) desiredShift else 0
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAY, currentSong = song, currentStepIndex = 0, isConcertMode = concertMode,
                octaveShift = safeShift, practiceMode = false, practiceNoteIndex = 0, practiceFeedback = null,
                highlightedBarId = null, activeNoteIndex = null, celebrationMessage = null, wrongTapBarId = null
            )
        }
    }

    fun openFreePlay() {
        stopAllPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.FREE_PLAY, practiceMode = false, highlightedBarId = null, lastTappedBarId = null,
                isRecording = false, isPlayingRecording = false, isPlayingRainbow = false,
                recentFreePlayBars = emptyList(), wrongTapBarId = null
            )
        }
    }

    fun openEarGame() {
        stopAllPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.EAR_GAME, practiceMode = false, highlightedBarId = null,
                earStreak = 0, earRoundWon = false, earPlayingSlotIndex = null, wrongTapBarId = null
            )
        }
        startNewEarRound()
    }

    fun openStickers() {
        stopAllPlayback()
        _uiState.update { it.copy(screen = AppScreen.STICKERS, practiceMode = false, highlightedBarId = null, playingStickerSongId = null) }
    }

    fun goHome() {
        stopAllPlayback()
        _uiState.update {
            it.copy(
                screen = AppScreen.HOME, celebrationMessage = null, practiceMode = false, isConcertMode = false,
                isRecording = false, isPlayingRecording = false, isPlayingRainbow = false,
                earIsPlayingPattern = false, earPlayingSlotIndex = null,
                playingStickerSongId = null, highlightedBarId = null, activeNoteIndex = null, wrongTapBarId = null
            )
        }
    }

    fun onAppBackgrounded() {
        stopAllPlayback()
        if (_uiState.value.isRecording) {
            _uiState.update { it.copy(isRecording = false) }
        }
    }

    fun selectStep(index: Int) {
        stopAllPlayback()
        _uiState.update { state ->
            val targetNotes = state.currentSong?.steps?.getOrNull(index)?.notes.orEmpty()
            val safeShift = if (state.octaveShift > 0 && notesFitOctaveShift(targetNotes, state.octaveShift)) state.octaveShift else 0
            state.copy(
                currentStepIndex = index, isConcertMode = false, octaveShift = safeShift,
                practiceMode = false, practiceNoteIndex = 0, practiceFeedback = null,
                highlightedBarId = null, activeNoteIndex = null, wrongTapBarId = null
            )
        }
    }

    fun selectConcertMode() {
        stopAllPlayback()
        _uiState.update { state ->
            val allNotes = state.currentSong?.steps?.flatMap { it.notes }.orEmpty()
            val safeShift = if (state.octaveShift > 0 && notesFitOctaveShift(allNotes, state.octaveShift)) state.octaveShift else 0
            state.copy(
                isConcertMode = true, octaveShift = safeShift, practiceMode = false, practiceNoteIndex = 0,
                practiceFeedback = null, highlightedBarId = null, activeNoteIndex = null, wrongTapBarId = null
            )
        }
    }

    fun setSpeed(speed: PlaySpeed) { _uiState.update { it.copy(speed = speed) } }
    fun setNotationMode(mode: NotationMode) { viewModelScope.launch { progressStore.setNotationMode(mode) } }

    fun toggleOctaveShift() {
        val current = _uiState.value
        val nextShift = if (current.octaveShift == 0) 1 else 0
        if (nextShift > 0 && !current.canShiftOctave()) return
        stopAllPlayback()
        _uiState.update { state ->
            val nextBar = if (state.practiceMode) resolveTargetBar(state.copy(octaveShift = nextShift)) else null
            state.copy(octaveShift = nextShift, highlightedBarId = nextBar?.id, wrongTapBarId = null)
        }
    }

    fun setColorProfile(profile: ColorProfile) { viewModelScope.launch { progressStore.setColorProfile(profile) } }
    fun toggleShowNoteLetters() { viewModelScope.launch { progressStore.setShowNoteLetters(!_uiState.value.prefs.showNoteLetters) } }
    fun toggleUseSolfegeNames() { viewModelScope.launch { progressStore.setUseSolfegeNames(!_uiState.value.prefs.useSolfegeNames) } }
    fun toggleMute() { viewModelScope.launch { progressStore.setMuted(!_uiState.value.prefs.muted) } }

    fun toggleDemoPlayback() {
        if (_uiState.value.isPlayingDemo) { stopAllPlayback(); return }
        val state = _uiState.value
        val song = state.currentSong ?: return
        val notes = state.activeSongNotes()
        if (notes.isEmpty()) return
        stopAllPlayback()
        _uiState.update { it.copy(isPlayingDemo = true, practiceMode = false, practiceFeedback = null, wrongTapBarId = null) }
        playbackJob = viewModelScope.launch {
            notes.forEachIndexed { idx, songNote ->
                val cur = _uiState.value
                val baseBeatMs = (60_000.0 / song.defaultBpm) / cur.speed.multiplier
                val bar = resolveBar(songNote.pitch, songNote.octave, cur.octaveShift)
                _uiState.update { it.copy(activeNoteIndex = idx, highlightedBarId = bar?.id, noteTick = it.noteTick + 1) }
                if (bar != null) audioEngine.playBar(bar.id, cur.prefs.muted)
                delay((songNote.beats * baseBeatMs).toLong().coerceAtLeast(160L))
            }
            stopAllPlayback()
        }
    }

    fun startPractice() {
        stopAllPlayback()
        val state = _uiState.value
        val firstNote = state.activeSongNotes().firstOrNull() ?: return
        val targetBar = resolveBar(firstNote.pitch, firstNote.octave, state.octaveShift)
        _uiState.update {
            it.copy(
                practiceMode = true, practiceNoteIndex = 0, activeNoteIndex = 0,
                highlightedBarId = targetBar?.id, noteTick = it.noteTick + 1,
                practiceFeedback = "روی تیغه‌ی درخشان بزن!", wrongTapBarId = null
            )
        }
    }

    fun exitPractice() {
        _uiState.update {
            it.copy(
                practiceMode = false, practiceNoteIndex = 0, activeNoteIndex = null,
                highlightedBarId = null, practiceFeedback = null, wrongTapBarId = null
            )
        }
    }

    fun previewBar(bar: BellBar) {
        audioEngine.playBar(bar.id, _uiState.value.prefs.muted)
        _uiState.update { it.copy(lastTappedBarId = bar.id) }
    }

    fun playRainbowScale() {
        if (_uiState.value.isPlayingRainbow) { stopAllPlayback(); return }
        stopAllPlayback()
        _uiState.update { it.copy(isRecording = false, isPlayingRecording = false, isPlayingRainbow = true, recentFreePlayBars = emptyList()) }
        playbackJob = viewModelScope.launch {
            val sequence = RahaInstrument.bars + RahaInstrument.bars.dropLast(1).reversed()
            for (bar in sequence) {
                audioEngine.playBar(bar.id, _uiState.value.prefs.muted, 0.9f)
                _uiState.update { state ->
                    state.copy(
                        highlightedBarId = bar.id,
                        lastTappedBarId = bar.id,
                        noteTick = state.noteTick + 1,
                        recentFreePlayBars = (state.recentFreePlayBars + bar.id).takeLast(9)
                    )
                }
                delay(95L)
            }
            delay(260L)
            _uiState.update { it.copy(isPlayingRainbow = false, highlightedBarId = null) }
        }
    }

    fun toggleRecording() {
        if (_uiState.value.isRecording) {
            _uiState.update { it.copy(isRecording = false) }
        } else {
            stopAllPlayback()
            recordingStartMs = SystemClock.elapsedRealtime()
            _uiState.update {
                it.copy(
                    isRecording = true, isPlayingRecording = false, isPlayingRainbow = false,
                    recordedHits = emptyList(), recentFreePlayBars = emptyList(), highlightedBarId = null
                )
            }
        }
    }

    fun togglePlayRecording() {
        val state = _uiState.value
        if (state.isPlayingRecording) { stopAllPlayback(); return }
        val hits = state.recordedHits
        if (hits.isEmpty()) return
        stopAllPlayback()
        _uiState.update { it.copy(isRecording = false, isPlayingRecording = true, recentFreePlayBars = emptyList()) }
        playbackJob = viewModelScope.launch {
            var prevOffset = 0L
            for (hit in hits) {
                val waitMs = (hit.offsetMs - prevOffset).coerceIn(0L, 2_200L)
                if (waitMs > 0L) delay(waitMs)
                prevOffset = hit.offsetMs
                _uiState.update {
                    it.copy(
                        highlightedBarId = hit.barId,
                        lastTappedBarId = hit.barId,
                        noteTick = it.noteTick + 1,
                        recentFreePlayBars = (it.recentFreePlayBars + hit.barId).takeLast(9)
                    )
                }
                audioEngine.playBar(hit.barId, _uiState.value.prefs.muted)
            }
            delay(380L)
            _uiState.update { it.copy(isPlayingRecording = false, highlightedBarId = null) }
        }
    }

    fun clearRecording() {
        stopAllPlayback()
        _uiState.update { it.copy(isRecording = false, isPlayingRecording = false, recordedHits = emptyList(), recentFreePlayBars = emptyList()) }
    }

    fun setEarLevel(level: EarGameLevel) {
        _uiState.update { it.copy(earLevel = level, earStreak = 0, wrongTapBarId = null) }
        startNewEarRound()
    }

    fun toggleEarVisualHint() { _uiState.update { it.copy(earShowVisualHint = !it.earShowVisualHint) } }

    fun startNewEarRound() {
        val level = _uiState.value.earLevel
        val pattern = MutableList(level.length) { Random.nextInt(0, level.maxBarIndex + 1) }
        if (pattern.toSet().size == 1) pattern[pattern.lastIndex] = (pattern.last() + 2) % (level.maxBarIndex + 1)
        _uiState.update {
            it.copy(
                earPattern = pattern, earInputIndex = 0, earRoundWon = false,
                earPlayingSlotIndex = null, earFeedback = "خوب گوش بده...",
                highlightedBarId = null, wrongTapBarId = null
            )
        }
        replayEarPattern()
    }

    fun replayEarPattern() {
        val pattern = _uiState.value.earPattern
        if (pattern.isEmpty()) return
        stopAllPlayback()
        _uiState.update {
            it.copy(
                earIsPlayingPattern = true, earInputIndex = 0, earPlayingSlotIndex = null,
                earFeedback = "خوب گوش بده و حفظ کن...", highlightedBarId = null, wrongTapBarId = null
            )
        }
        playbackJob = viewModelScope.launch {
            delay(280L)
            val showGlow = _uiState.value.earShowVisualHint
            pattern.forEachIndexed { slotIdx, barId ->
                _uiState.update {
                    it.copy(
                        earPlayingSlotIndex = slotIdx,
                        highlightedBarId = if (showGlow) barId else null,
                        noteTick = if (showGlow) it.noteTick + 1 else it.noteTick
                    )
                }
                audioEngine.playBar(barId, _uiState.value.prefs.muted)
                delay(560L)
                _uiState.update { it.copy(highlightedBarId = null, earPlayingSlotIndex = null) }
                delay(100L)
            }
            _uiState.update { it.copy(earIsPlayingPattern = false, earPlayingSlotIndex = null, highlightedBarId = null, earFeedback = "حالا نوبت توئه!") }
        }
    }

    fun playStickerPreview(song: Song) {
        stopAllPlayback()
        val motif = song.steps.firstOrNull()?.notes?.take(7) ?: return
        _uiState.update { it.copy(playingStickerSongId = song.id) }
        playbackJob = viewModelScope.launch {
            val baseBeatMs = (60_000.0 / song.defaultBpm).coerceIn(250.0, 520.0)
            for (note in motif) {
                val bar = resolveBar(note.pitch, note.octave, 0)
                if (bar != null) audioEngine.playBar(bar.id, _uiState.value.prefs.muted)
                delay((note.beats * baseBeatMs * 0.85).toLong().coerceAtLeast(155L))
            }
            _uiState.update { it.copy(playingStickerSongId = null) }
        }
    }

    fun onBarTapped(bar: BellBar) {
        if (_uiState.value.isPlayingRainbow) {
            stopAllPlayback()
        }
        audioEngine.playBar(bar.id, _uiState.value.prefs.muted)
        _uiState.update { state ->
            state.copy(
                lastTappedBarId = bar.id,
                recentFreePlayBars = if (state.screen == AppScreen.FREE_PLAY) (state.recentFreePlayBars + bar.id).takeLast(9) else state.recentFreePlayBars
            )
        }

        val state = _uiState.value
        if (state.screen == AppScreen.FREE_PLAY && state.isRecording) {
            val offset = (SystemClock.elapsedRealtime() - recordingStartMs).coerceAtLeast(0L)
            if (state.recordedHits.size < 120) _uiState.update { it.copy(recordedHits = it.recordedHits + RecordedHit(bar.id, offset)) }
            return
        }

        if (state.screen == AppScreen.EAR_GAME) {
            if (state.earIsPlayingPattern || state.earRoundWon || state.earPattern.isEmpty()) return
            val expectedBarId = state.earPattern.getOrNull(state.earInputIndex) ?: return
            if (bar.id == expectedBarId) {
                val nextIdx = state.earInputIndex + 1
                if (nextIdx >= state.earPattern.size) {
                    val newStreak = state.earStreak + 1
                    viewModelScope.launch { progressStore.updateEarBestStreak(newStreak) }
                    _uiState.update {
                        it.copy(
                            earInputIndex = nextIdx, earStreak = newStreak, earRoundWon = true,
                            rightTapTick = it.rightTapTick + 1, wrongTapBarId = null,
                            earFeedback = "آفرین! گوش خیلی تیزی داری!"
                        )
                    }
                    playVictoryChime(isConcert = false, gentle = true)
                    playbackJob?.cancel()
                    playbackJob = viewModelScope.launch {
                        delay(1350L)
                        if (_uiState.value.screen == AppScreen.EAR_GAME) startNewEarRound()
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            earInputIndex = nextIdx, rightTapTick = it.rightTapTick + 1,
                            wrongTapBarId = null, earFeedback = "آفرین! نت بعدی!"
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        earInputIndex = 0, earStreak = 0, wrongTapBarId = bar.id,
                        wrongTapTick = it.wrongTapTick + 1, earWrongTick = it.earWrongTick + 1,
                        earFeedback = "نزدیک بود! دوباره گوش بده..."
                    )
                }
                playbackJob?.cancel()
                playbackJob = viewModelScope.launch {
                    delay(850L)
                    if (_uiState.value.screen == AppScreen.EAR_GAME && !_uiState.value.earRoundWon) {
                        replayEarPattern()
                    }
                }
            }
            return
        }

        if (!state.practiceMode) return
        val song = state.currentSong ?: return
        val notes = state.activeSongNotes()
        val expectedNote = notes.getOrNull(state.practiceNoteIndex) ?: return
        val expectedBar = resolveBar(expectedNote.pitch, expectedNote.octave, state.octaveShift)

        if (expectedBar != null && bar.id == expectedBar.id) {
            val nextIdx = state.practiceNoteIndex + 1
            if (nextIdx >= notes.size) {
                if (state.isConcertMode) {
                    viewModelScope.launch { progressStore.markConcertCompleted(song.id, song.steps.map { it.id }) }
                    _uiState.update {
                        it.copy(
                            practiceMode = false, practiceNoteIndex = 0, activeNoteIndex = null,
                            highlightedBarId = null, practiceFeedback = null,
                            rightTapTick = it.rightTapTick + 1, wrongTapBarId = null
                        )
                    }
                    playVictoryChime(isConcert = true)
                    showCelebration("ستاره کنسرت! «${song.title}» رو عالی زدی!", hasNext = false, isConcert = true)
                } else {
                    val step = song.steps.getOrNull(state.currentStepIndex)
                    if (step != null) viewModelScope.launch { progressStore.markStepCompleted(song.id, step.id) }
                    _uiState.update {
                        it.copy(
                            practiceMode = false, practiceNoteIndex = 0, activeNoteIndex = null,
                            highlightedBarId = null, practiceFeedback = null,
                            rightTapTick = it.rightTapTick + 1, wrongTapBarId = null
                        )
                    }
                    playVictoryChime(isConcert = false)
                    val stepId = step?.id ?: (state.currentStepIndex + 1)
                    showCelebration("آفرین قهرمان! مرحله ${stepId.toFa()} عالی بود!", hasNext = state.currentStepIndex < song.steps.lastIndex, isConcert = false)
                }
            } else {
                val nextNote = notes[nextIdx]
                val nextBar = resolveBar(nextNote.pitch, nextNote.octave, state.octaveShift)
                _uiState.update {
                    it.copy(
                        practiceNoteIndex = nextIdx, activeNoteIndex = nextIdx,
                        highlightedBarId = nextBar?.id, noteTick = it.noteTick + 1,
                        rightTapTick = it.rightTapTick + 1, wrongTapBarId = null,
                        practiceFeedback = "آفرین! حالا بعدی!"
                    )
                }
            }
        } else {
            val expectedPitch = Pitch.fromSymbol(expectedNote.pitch)
            val colorName = expectedPitch?.let { state.prefs.colorProfile.styleFor(it).nameFa } ?: ""
            _uiState.update {
                it.copy(
                    wrongTapBarId = bar.id,
                    wrongTapTick = it.wrongTapTick + 1,
                    noteTick = it.noteTick + 1,
                    practiceFeedback = "تیغه «$colorName» رو بزن!"
                )
            }
        }
    }

    private fun playVictoryChime(isConcert: Boolean, gentle: Boolean = false) {
        chimeJob?.cancel()
        chimeJob = viewModelScope.launch {
            delay(180L)
            val arpeggio = if (isConcert) listOf(7, 9, 11, 14, 11, 14) else listOf(7, 9, 11, 14)
            val stepMs = if (isConcert) 115L else 105L
            val vol = if (gentle) 0.78f else 0.90f
            for (barId in arpeggio) {
                audioEngine.playBar(barId, _uiState.value.prefs.muted, vol)
                delay(stepMs)
            }
        }
    }

    fun stopAllPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        chimeJob?.cancel()
        chimeJob = null
        _uiState.update {
            it.copy(
                isPlayingDemo = false, isPlayingRecording = false, isPlayingRainbow = false,
                earIsPlayingPattern = false, earPlayingSlotIndex = null, playingStickerSongId = null,
                activeNoteIndex = if (it.practiceMode) it.practiceNoteIndex else null,
                highlightedBarId = if (it.practiceMode) resolveTargetBar(it)?.id else null
            )
        }
    }

    fun dismissCelebration() { _uiState.update { it.copy(celebrationMessage = null) } }

    fun celebrationNext() {
        val state = _uiState.value
        dismissCelebration()
        when {
            state.celebrationHasNext -> { selectStep(state.currentStepIndex + 1); startPractice() }
            !state.isConcertMode && state.currentSong != null -> { selectConcertMode(); startPractice() }
            else -> goHome()
        }
    }

    fun celebrationRepeat() { dismissCelebration(); startPractice() }

    private fun showCelebration(msg: String, hasNext: Boolean, isConcert: Boolean) {
        _uiState.update { it.copy(celebrationMessage = msg, celebrationHasNext = hasNext, celebrationIsConcert = isConcert) }
    }

    private fun resolveTargetBar(state: NavaRangUiState): BellBar? {
        val note = state.activeSongNotes().getOrNull(state.practiceNoteIndex) ?: return null
        return resolveBar(note.pitch, note.octave, state.octaveShift)
    }

    fun resolveBar(pitchSymbol: String, baseOctave: Int, shift: Int): BellBar? {
        val pitch = Pitch.fromSymbol(pitchSymbol) ?: return null
        val targetOctave = (baseOctave + shift).coerceIn(1, if (pitch == Pitch.C) 3 else 2)
        return RahaInstrument.findBar(pitch, targetOctave) ?: RahaInstrument.findBar(pitch, baseOctave)
    }

    override fun onCleared() { super.onCleared(); audioEngine.release() }
}

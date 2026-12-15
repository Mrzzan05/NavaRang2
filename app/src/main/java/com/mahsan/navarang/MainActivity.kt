package com.mahsan.navarang

import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahsan.navarang.ui.components.CelebrationOverlay
import com.mahsan.navarang.ui.components.ParentGateDialog
import com.mahsan.navarang.ui.components.SkyBackground
import com.mahsan.navarang.ui.components.VisualFirstTourBanner
import com.mahsan.navarang.ui.screens.EarGameScreen
import com.mahsan.navarang.ui.screens.FreePlayScreen
import com.mahsan.navarang.ui.screens.HomeScreen
import com.mahsan.navarang.ui.screens.PlayScreen
import com.mahsan.navarang.ui.screens.SettingsDialog
import com.mahsan.navarang.ui.screens.StarRainScreen
import com.mahsan.navarang.ui.screens.StickerAlbumScreen
import com.mahsan.navarang.ui.theme.NavaRangTheme
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.viewmodel.AppScreen
import com.mahsan.navarang.viewmodel.NavaRangViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        hideSystemBars()

        setContent {
            NavaRangTheme {
                val vm: NavaRangViewModel = viewModel()
                val state by vm.uiState.collectAsState()
                val lang = state.prefs.language
                val layoutDir = if (lang.isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

                var showParentGate by remember { mutableStateOf(false) }
                var showSettings by remember { mutableStateOf(false) }

                CompositionLocalProvider(
                    LocalAppLanguage provides lang,
                    LocalLayoutDirection provides layoutDir
                ) {
                    // Stop any active melody/demo/voice audio cleanly when app goes to background!
                    DisposableEffect(this@MainActivity) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_STOP) {
                                vm.onAppBackgrounded()
                            }
                        }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }

                    BackHandler(enabled = showParentGate || showSettings || state.screen != AppScreen.HOME) {
                        when {
                            showParentGate -> showParentGate = false
                            showSettings -> showSettings = false
                            else -> vm.goHome()
                        }
                    }

                    SkyBackground(worldTheme = state.prefs.worldTheme) {
                        Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                            Crossfade(targetState = state.screen, label = "screen") { screen ->
                                when (screen) {
                                    AppScreen.HOME -> HomeScreen(
                                        state = state,
                                        onSelectDifficulty = vm::selectDifficulty,
                                        onOpenSong = vm::openSong,
                                        onOpenFreePlay = vm::openFreePlay,
                                        onOpenEarGame = vm::openEarGame,
                                        onOpenStarRain = vm::openStarRain,
                                        onOpenStickers = vm::openStickers,
                                        onCycleWorld = vm::cycleWorldTheme,
                                        onOpenSettings = { showParentGate = true }
                                    )
                                    AppScreen.PLAY -> PlayScreen(
                                        state = state,
                                        resolveBar = vm::resolveBar,
                                        onBack = vm::goHome,
                                        onSelectStep = vm::selectStep,
                                        onSelectConcert = vm::selectConcertMode,
                                        onSetNotationMode = vm::setNotationMode,
                                        onToggleDemo = vm::toggleDemoPlayback,
                                        onStartPractice = vm::startPractice,
                                        onExitPractice = vm::exitPractice,
                                        onSetSpeed = vm::setSpeed,
                                        onToggleOctave = vm::toggleOctaveShift,
                                        onCycleInstrument = vm::cycleInstrumentSound,
                                        onPreviewBar = vm::previewBar,
                                        onBarTap = vm::onBarTapped
                                    )
                                    AppScreen.FREE_PLAY -> FreePlayScreen(
                                        state = state,
                                        onBack = vm::goHome,
                                        onToggleRecord = vm::toggleRecording,
                                        onTogglePlayRecording = vm::togglePlayRecording,
                                        onClearRecording = vm::clearRecording,
                                        onPlayRainbowScale = vm::playRainbowScale,
                                        onCycleInstrument = vm::cycleInstrumentSound,
                                        onBarTap = vm::onBarTapped
                                    )
                                    AppScreen.EAR_GAME -> EarGameScreen(
                                        state = state,
                                        onBack = vm::goHome,
                                        onSelectLevel = vm::setEarLevel,
                                        onReplayPattern = vm::replayEarPattern,
                                        onToggleVisualHint = vm::toggleEarVisualHint,
                                        onBarTap = vm::onBarTapped
                                    )
                                    AppScreen.STAR_RAIN -> StarRainScreen(
                                        state = state,
                                        onBack = vm::goHome,
                                        onSelectLevel = vm::setStarRainLevel,
                                        onCycleInstrument = vm::cycleInstrumentSound,
                                        onCatchStar = vm::onStarRainCatch,
                                        onMissBar = vm::onStarRainMissBar,
                                        onStarEscaped = vm::onStarRainStarEscaped
                                    )
                                    AppScreen.STICKERS -> StickerAlbumScreen(
                                        state = state,
                                        onBack = vm::goHome,
                                        onPlayPreview = vm::playStickerPreview,
                                        onOpenSong = vm::openSong
                                    )
                                }
                            }
                        }

                        // Zero-text first-launch visual guide (Home & Play)
                        if (state.screen == AppScreen.HOME && !state.prefs.hasSeenHomeTour && !showParentGate && !showSettings) {
                            VisualFirstTourBanner(isPlayScreen = false, onDismiss = vm::markHomeTourSeen)
                        } else if (state.screen == AppScreen.PLAY && !state.prefs.hasSeenPlayTour && state.celebrationMessage == null) {
                            VisualFirstTourBanner(isPlayScreen = true, onDismiss = vm::markPlayTourSeen)
                        }

                        state.celebrationMessage?.let { message ->
                            CelebrationOverlay(
                                message = message,
                                hasNext = state.celebrationHasNext,
                                isConcert = state.celebrationIsConcert,
                                isStarRain = state.celebrationIsStarRain,
                                songId = if (state.celebrationIsStarRain) null else state.currentSong?.id,
                                onNext = vm::celebrationNext,
                                onRepeat = vm::celebrationRepeat
                            )
                        }
                    }

                    if (showParentGate) {
                        ParentGateDialog(
                            onUnlocked = {
                                showParentGate = false
                                showSettings = true
                            },
                            onDismiss = { showParentGate = false }
                        )
                    }

                    if (showSettings) {
                        SettingsDialog(
                            prefs = state.prefs,
                            onSelectProfile = vm::setColorProfile,
                            onSelectWorld = vm::setWorldTheme,
                            onSelectInstrument = vm::setInstrumentSound,
                            onSelectLanguage = vm::setLanguage,
                            onToggleLetters = vm::toggleShowNoteLetters,
                            onToggleSolfege = vm::toggleUseSolfegeNames,
                            onToggleVoice = vm::toggleVoiceEnabled,
                            onToggleMute = vm::toggleMute,
                            onReplayTour = vm::resetTours,
                            onDismiss = { showSettings = false }
                        )
                    }
                }
            }
        }
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }
}

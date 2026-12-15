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
import com.mahsan.navarang.ui.components.SkyBackground
import com.mahsan.navarang.ui.screens.EarGameScreen
import com.mahsan.navarang.ui.screens.FreePlayScreen
import com.mahsan.navarang.ui.screens.HomeScreen
import com.mahsan.navarang.ui.screens.PlayScreen
import com.mahsan.navarang.ui.screens.SettingsDialog
import com.mahsan.navarang.ui.screens.StickerAlbumScreen
import com.mahsan.navarang.ui.theme.NavaRangTheme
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
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val vm: NavaRangViewModel = viewModel()
                    val state by vm.uiState.collectAsState()
                    var showSettings by remember { mutableStateOf(false) }

                    // Stop any active melody/demo audio cleanly when the app goes to background!
                    DisposableEffect(this@MainActivity) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_STOP) {
                                vm.onAppBackgrounded()
                            }
                        }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }

                    BackHandler(enabled = showSettings || state.screen != AppScreen.HOME) {
                        if (showSettings) showSettings = false else vm.goHome()
                    }

                    SkyBackground {
                        Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                            Crossfade(targetState = state.screen, label = "screen") { screen ->
                                when (screen) {
                                    AppScreen.HOME -> HomeScreen(
                                        state = state,
                                        onSelectDifficulty = vm::selectDifficulty,
                                        onOpenSong = vm::openSong,
                                        onOpenFreePlay = vm::openFreePlay,
                                        onOpenEarGame = vm::openEarGame,
                                        onOpenStickers = vm::openStickers,
                                        onOpenSettings = { showSettings = true }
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
                                    AppScreen.STICKERS -> StickerAlbumScreen(
                                        state = state,
                                        onBack = vm::goHome,
                                        onPlayPreview = vm::playStickerPreview,
                                        onOpenSong = vm::openSong
                                    )
                                }
                            }
                        }

                        state.celebrationMessage?.let { message ->
                            CelebrationOverlay(
                                message = message,
                                hasNext = state.celebrationHasNext,
                                isConcert = state.celebrationIsConcert,
                                songId = state.currentSong?.id,
                                onNext = vm::celebrationNext,
                                onRepeat = vm::celebrationRepeat
                            )
                        }
                    }

                    if (showSettings) {
                        SettingsDialog(
                            prefs = state.prefs,
                            onSelectProfile = vm::setColorProfile,
                            onToggleLetters = vm::toggleShowNoteLetters,
                            onToggleSolfege = vm::toggleUseSolfegeNames,
                            onToggleMute = vm::toggleMute,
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

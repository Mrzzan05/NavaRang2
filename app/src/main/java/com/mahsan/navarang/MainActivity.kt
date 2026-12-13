package com.mahsan.navarang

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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahsan.navarang.ui.components.CelebrationOverlay
import com.mahsan.navarang.ui.components.SkyBackground
import com.mahsan.navarang.ui.screens.FreePlayScreen
import com.mahsan.navarang.ui.screens.HomeScreen
import com.mahsan.navarang.ui.screens.PlayScreen
import com.mahsan.navarang.ui.screens.SettingsDialog
import com.mahsan.navarang.ui.theme.NavaRangTheme
import com.mahsan.navarang.viewmodel.AppScreen
import com.mahsan.navarang.viewmodel.NavaRangViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()

        setContent {
            NavaRangTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val vm: NavaRangViewModel = viewModel()
                    val state by vm.uiState.collectAsState()
                    var showSettings by remember { mutableStateOf(false) }

                    // System Back goes up one level instead of closing the app.
                    BackHandler(enabled = showSettings || state.screen != AppScreen.HOME) {
                        if (showSettings) showSettings = false else vm.goHome()
                    }

                    SkyBackground {
                        // Content stays clear of the camera notch / system bars ...
                        Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                            Crossfade(targetState = state.screen, label = "screen") { screen ->
                                when (screen) {
                                    AppScreen.HOME -> HomeScreen(
                                        state = state,
                                        onSelectDifficulty = vm::selectDifficulty,
                                        onOpenSong = vm::openSong,
                                        onOpenFreePlay = vm::openFreePlay,
                                        onOpenSettings = { showSettings = true }
                                    )
                                    AppScreen.PLAY -> PlayScreen(
                                        state = state,
                                        resolveBar = vm::resolveBar,
                                        onBack = vm::goHome,
                                        onSelectStep = vm::selectStep,
                                        onToggleDemo = vm::toggleDemoPlayback,
                                        onStartPractice = vm::startPractice,
                                        onExitPractice = vm::exitPractice,
                                        onSetSpeed = vm::setSpeed,
                                        onToggleOctave = vm::toggleOctaveShift,
                                        onBarTap = vm::onBarTapped
                                    )
                                    AppScreen.FREE_PLAY -> FreePlayScreen(
                                        state = state,
                                        onBack = vm::goHome,
                                        onBarTap = vm::onBarTapped
                                    )
                                }
                            }
                        }

                        // ... while the party overlay covers the whole screen.
                        state.celebrationMessage?.let { message ->
                            CelebrationOverlay(
                                message = message,
                                hasNext = state.celebrationHasNext,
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
                            onToggleMute = vm::toggleMute,
                            onDismiss = { showSettings = false }
                        )
                    }
                }
            }
        }
    }

    /** Full-screen "immersive" mode: bars come back only with a swipe from the edge. */
    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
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

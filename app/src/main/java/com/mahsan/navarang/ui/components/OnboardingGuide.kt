package com.mahsan.navarang.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.Sun

/**
 * Zero-text visual-first guide badge shown only on the child's very first visit!
 * Dismisses the instant the child taps anywhere or starts playing.
 */
@Composable
fun VisualFirstTourBanner(
    isPlayScreen: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x5516244A))
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnDismiss() }) },
        contentAlignment = if (isPlayScreen) Alignment.TopCenter else Alignment.Center
    ) {
        LiquidGlassSurface(
            modifier = Modifier.padding(top = if (isPlayScreen) 58.dp else 0.dp),
            shape = RoundedCornerShape(30.dp),
            tint = Sun,
            elevation = 10.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PointingHandGuideIcon(modifier = Modifier.size(44.dp))
                if (isPlayScreen) {
                    // Pure visual 1 -> 2 -> 3 flow: Listen -> Tap Mallet -> Earn Star!
                    ListeningHeadphoneMascot(modifier = Modifier.size(38.dp), isPlaying = true)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Ink, modifier = Modifier.size(22.dp))
                    MalletTapIcon(modifier = Modifier.size(38.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Ink, modifier = Modifier.size(22.dp))
                    GlossyStarIcon(filled = true, withFace = true, animated = true, modifier = Modifier.size(40.dp))
                } else {
                    // Pure visual: Tap a Song Mascot -> Play Bellz -> Win Stars!
                    SongMascotIcon("mary_little_lamb", modifier = Modifier.size(48.dp), animated = true)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Ink, modifier = Modifier.size(22.dp))
                    NavarangLogoBadge(modifier = Modifier.size(44.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Ink, modifier = Modifier.size(22.dp))
                    GlossyStarIcon(filled = true, withFace = true, animated = true, modifier = Modifier.size(42.dp))
                }
            }
        }
    }
}

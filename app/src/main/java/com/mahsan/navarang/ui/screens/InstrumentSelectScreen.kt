package com.mahsan.navarang.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.ui.components.InstrumentArtIcon
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.RoundIconButton
import com.mahsan.navarang.ui.components.WoodBoardSurface
import com.mahsan.navarang.ui.components.WoodHeaderPlaque
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.WoodText
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage

/**
 * Storybook 3-Instrument Selection screen matching the bottom-left concept art panel:
 * Carved wooden board holding Metal Glockenspiel, Wooden Marimba, and Fairy Music Box!
 * Tapping any instrument selects it AND plays a live 3-note chime in that instrument's voice.
 */
@Composable
fun InstrumentSelectScreen(
    selectedInstrument: InstrumentSound,
    onSelectInstrument: (InstrumentSound) -> Unit,
    onBack: () -> Unit
) {
    val lang = LocalAppLanguage.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                tint = Color.White,
                surfaceTint = Grape,
                onClick = onBack
            )
            WoodHeaderPlaque(
                title = AppStrings.selectInstrument(lang),
                leadingIcon = {
                    Icon(Icons.Rounded.MusicNote, null, tint = WoodText, modifier = Modifier.size(24.dp))
                }
            )
            LiquidHomeButton(onClick = onBack, size = 44.dp)
        }

        // Carved Wooden Board with 3 Glossy Illustrated Instrument Cards
        WoodBoardSurface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            cornerRadius = 28.dp,
            showBlossoms = true,
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstrumentSound.entries.forEach { inst ->
                    InstrumentChoiceCard(
                        instrument = inst,
                        title = AppStrings.instrumentName(inst, lang),
                        selected = inst == selectedInstrument,
                        onClick = { onSelectInstrument(inst) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun InstrumentChoiceCard(
    instrument: InstrumentSound,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            selected -> 1.04f
            else -> 0.985f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "instChoiceScale"
    )

    val radialAccent = when (instrument) {
        InstrumentSound.GLOCKENSPIEL -> Color(0xFFFFD866)
        InstrumentSound.MARIMBA -> Color(0xFFFFB572)
        InstrumentSound.MUSIC_BOX -> Color(0xFFFFA8DC)
    }

    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .pointerInput(instrument.id) {
                detectTapGestures(
                    onPress = { pressed = true; tryAwaitRelease(); pressed = false },
                    onTap = { currentOnClick() }
                )
            },
        shape = RoundedCornerShape(24.dp),
        tint = if (selected) Color(0xFFFFF8DF) else null,
        glowBorderColor = if (selected) GoldGlow else null,
        borderWidth = if (selected) 3.5.dp else 2.dp,
        elevation = if (selected) 8.dp else 5.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val halo = Brush.radialGradient(
                        0f to radialAccent.copy(alpha = if (selected) 0.55f else 0.30f),
                        0.72f to Color.Transparent
                    )
                    onDrawBehind { drawCircle(halo, radius = size.minDimension * 0.52f) }
                }
                .padding(12.dp)
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Grape)
                        .border(2.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                InstrumentArtIcon(
                    instrument = instrument,
                    animated = selected,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(0.84f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(0xFFFFE599) else Color(0xFFEAF3FF))
                        .border(1.5.dp, Color.White, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = WoodText,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

package com.mahsan.navarang.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mahsan.navarang.ui.theme.CoralEdge
import com.mahsan.navarang.ui.theme.GoldGlow
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.GrapeEdge
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.WoodText
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.formatLocalized
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Storybook Parent Gate matching the bottom-right concept art panel:
 * Warm parchment panel with golden padlock emblem, cozy peeking kitten, and 3 glossy answer buttons.
 */
@Composable
fun ParentGateDialog(
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var questionSeed by remember { mutableIntStateOf(Random.nextInt(1, 1000)) }
    val (a, b, choices) = remember(questionSeed) {
        val x = Random.nextInt(4, 10)
        val y = Random.nextInt(3, 9)
        val ans = x + y
        val d1 = ans + Random.nextInt(1, 4)
        val d2 = (ans - Random.nextInt(1, 4)).coerceAtLeast(2)
        Triple(x, y, listOf(ans, d1, d2).shuffled())
    }
    val shake = remember { Animatable(0f) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ParchmentSurface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.88f)
                .graphicsLayer {
                    val s = shake.value
                    if (s > 0f && s < 1f) {
                        translationX = sin(s * 4f * PI.toFloat()) * 10.dp.toPx() * (1f - s)
                    }
                },
            cornerRadius = 28.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(GoldGlow, Sun)))
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = WoodText, modifier = Modifier.size(21.dp))
                        }
                        Text(AppStrings.parentGateTitle(lang), fontSize = 19.sp, fontWeight = FontWeight.Black, color = WoodText)
                    }
                    RoundIconButton(Icons.Rounded.Close, size = 36.dp, tint = CoralEdge, onClick = onDismiss)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KittenPeekMascot(
                        animated = true,
                        modifier = Modifier.size(width = 88.dp, height = 58.dp)
                    )
                    Text(
                        text = AppStrings.parentGatePrompt(a, b, lang),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Black,
                        color = WoodText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val colors = listOf(Ocean to OceanEdge, Mint to MintEdge, Grape to GrapeEdge)
                    choices.forEachIndexed { idx, value ->
                        val (face, edge) = colors[idx % colors.size]
                        ChunkyButton(
                            label = value.formatLocalized(lang),
                            face = face,
                            edge = edge,
                            height = 46.dp,
                            fontSize = 17.sp,
                            horizontalPadding = 22.dp,
                            onClick = {
                                if (value == a + b) {
                                    onUnlocked()
                                } else {
                                    questionSeed++
                                    scope.launch {
                                        shake.snapTo(0f)
                                        shake.animateTo(1f, tween(340))
                                        shake.snapTo(0f)
                                    }
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

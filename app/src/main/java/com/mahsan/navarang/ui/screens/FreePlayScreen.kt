package com.mahsan.navarang.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.ui.components.BellzBoard
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidHomeButton
import com.mahsan.navarang.ui.components.SparkleCoachIcon
import com.mahsan.navarang.ui.components.XylophoneMiniIcon
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.viewmodel.NavaRangUiState

@Composable
fun FreePlayScreen(
    state: NavaRangUiState,
    onBack: () -> Unit,
    onBarTap: (BellBar) -> Unit
) {
    val profile = state.prefs.colorProfile
    val lastBar = state.lastTappedBarId?.let { id -> RahaInstrument.bars.firstOrNull { it.id == id } }
    val lastStyle = lastBar?.let { profile.styleFor(it.pitch) }
    val badgeColor by animateColorAsState(
        targetValue = lastStyle?.fill ?: Color.Transparent,
        label = "freePlayColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidHomeButton(onClick = onBack, size = 46.dp, showLabel = true)

            LiquidGlassSurface(
                modifier = Modifier.height(44.dp),
                shape = RoundedCornerShape(50),
                elevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    XylophoneMiniIcon(modifier = Modifier.size(26.dp))
                    Text(
                        text = "بازی آزاد",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                }
            }

            LiquidGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(50),
                tint = if (lastStyle != null) badgeColor else null,
                elevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (lastStyle == null) {
                        SparkleCoachIcon(modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = lastStyle?.nameFa ?: "روی هر رنگی که دوست داری بزن!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = lastStyle?.content ?: Ink
                    )
                }
            }
        }

        BellzBoard(
            colorProfile = profile,
            highlightedBarId = null,
            activeBarIds = null,
            showNoteLetters = state.prefs.showNoteLetters,
            showPointer = false,
            hitTick = 0,
            onBarTap = onBarTap,
            modifier = Modifier.weight(1f)
        )
    }
}

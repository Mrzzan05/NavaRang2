package com.mahsan.navarang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.BellBar
import com.mahsan.navarang.data.model.RahaInstrument
import com.mahsan.navarang.ui.components.BellzBoard
import com.mahsan.navarang.ui.components.RoundEmojiButton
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoundEmojiButton(emoji = "🏠", size = 44.dp, onClick = onBack)
            Text(
                text = "🎹 بازی آزاد",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(lastStyle?.fill ?: Color.White.copy(alpha = 0.85f))
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lastStyle?.nameFa ?: "روی هر رنگی که دوست داری بزن! 👇",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = lastStyle?.content ?: Ink
                )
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

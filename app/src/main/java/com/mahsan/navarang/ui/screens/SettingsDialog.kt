package com.mahsan.navarang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.repository.UserPreferences
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge

@Composable
fun SettingsDialog(
    prefs: UserPreferences,
    onSelectProfile: (ColorProfile) -> Unit,
    onToggleLetters: () -> Unit,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp),
        title = { Text("⚙️ تنظیمات", fontWeight = FontWeight.Black, color = Ink) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("رنگ‌های بلز تو کدومه؟", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Ink)
                ColorProfile.entries.forEach { profile ->
                    ProfileCard(
                        profile = profile,
                        selected = prefs.colorProfile == profile,
                        onClick = { onSelectProfile(profile) }
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                SwitchRow("🔤 نمایش حروف نت (C, D, E)", prefs.showNoteLetters, onToggleLetters)
                SwitchRow("🔇 بی‌صدا", prefs.muted, onToggleMute)
            }
        },
        confirmButton = {
            ChunkyButton(label = "باشه", emoji = "👍", face = Mint, edge = MintEdge, onClick = onDismiss)
        }
    )
}

@Composable
private fun ProfileCard(profile: ColorProfile, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0xFFE9FBF3) else Color(0xFFF5F6FF))
            .border(3.dp, if (selected) Mint else Color.Transparent, shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(profile.titleFa, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Pitch.entries.forEach { pitch ->
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(profile.styleFor(pitch).fill)
                )
            }
        }
        Text(profile.subtitleFa, fontSize = 12.sp, color = InkSoft)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.repository.UserPreferences
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.NoteLetterBadgeIcon
import com.mahsan.navarang.ui.components.SettingsGearIcon
import com.mahsan.navarang.ui.components.SoundToggleIcon
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge

@Composable
fun SettingsDialog(
    prefs: UserPreferences,
    onSelectProfile: (ColorProfile) -> Unit,
    onToggleLetters: () -> Unit,
    onToggleSolfege: () -> Unit,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LiquidGlassSurface(
            modifier = Modifier.padding(vertical = 12.dp).widthIn(max = 650.dp).fillMaxWidth(0.90f),
            shape = RoundedCornerShape(32.dp),
            elevation = 18.dp,
            borderWidth = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.74f))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsGearIcon(modifier = Modifier.size(30.dp), animated = true)
                        Text("تنظیمات نوارنگ", fontSize = 19.sp, fontWeight = FontWeight.Black, color = Ink)
                    }
                    ChunkyButton("باشه", Mint, MintEdge, icon = Icons.Rounded.Check, height = 38.dp, onClick = onDismiss)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1.08f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("رنگ‌های بلز تو کدومه؟", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Ink)
                        ColorProfile.entries.forEach { profile ->
                            ProfileCard(profile, prefs.colorProfile == profile) { onSelectProfile(profile) }
                        }
                    }
                    Column(modifier = Modifier.weight(0.92f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("نمایش و صدا", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Ink)
                        SwitchRow("نمایش نام نت روی تیغه‌ها", prefs.showNoteLetters, { NoteLetterBadgeIcon(Modifier.size(24.dp)) }, onToggleLetters)
                        SwitchRow("نام فارسی نت (دو، ر، می)", prefs.useSolfegeNames, {
                            Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(7.dp)).background(Grape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Translate, null, tint = Color.White, modifier = Modifier.size(15.dp))
                            }
                        }, onToggleSolfege)
                        SwitchRow("بی‌صدا", prefs.muted, { SoundToggleIcon(prefs.muted, Modifier.size(24.dp)) }, onToggleMute)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(profile: ColorProfile, selected: Boolean, onClick: () -> Unit) {
    val currentOnClick by rememberUpdatedState(onClick)
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0xFFE4FFF3) else Color.White.copy(alpha = 0.78f))
            .border(if (selected) 2.4.dp else 1.dp, if (selected) Mint else Color(0xFFCDE2FA), shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(profile.titleFa, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Pitch.entries.forEach { pitch ->
                val col = profile.styleFor(pitch).fill
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(lerp(col, Color.White, 0.45f), col, lerp(col, Color.Black, 0.2f))))
                        .border(1.dp, Color.White, CircleShape)
                )
            }
        }
        Text(profile.subtitleFa, fontSize = 11.sp, color = InkSoft, maxLines = 1)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, icon: @Composable () -> Unit, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.72f))
            .border(1.dp, Color.White, RoundedCornerShape(16.dp))
            .padding(horizontal = 11.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            icon()
            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Ink, maxLines = 2)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Switch(checked = checked, onCheckedChange = { onToggle() }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Mint))
    }
}

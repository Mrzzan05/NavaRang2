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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.86f),
            shape = RoundedCornerShape(32.dp),
            elevation = 16.dp,
            borderWidth = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.72f))
                    .padding(horizontal = 22.dp, vertical = 18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SettingsGearIcon(modifier = Modifier.size(28.dp), tint = Ink)
                    Text(
                        text = "تنظیمات",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink
                    )
                }

                Text(
                    text = "رنگ‌های بلز تو کدومه؟",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Ink
                )

                ColorProfile.entries.forEach { profile ->
                    ProfileCard(
                        profile = profile,
                        selected = prefs.colorProfile == profile,
                        onClick = { onSelectProfile(profile) }
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                SwitchRow(
                    label = "نمایش حروف نت (C, D, E)",
                    checked = prefs.showNoteLetters,
                    icon = { NoteLetterBadgeIcon(modifier = Modifier.size(24.dp)) },
                    onToggle = onToggleLetters
                )
                SwitchRow(
                    label = "بی‌صدا",
                    checked = prefs.muted,
                    icon = { SoundToggleIcon(muted = prefs.muted, modifier = Modifier.size(24.dp)) },
                    onToggle = onToggleMute
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    ChunkyButton(
                        label = "باشه",
                        icon = Icons.Rounded.Check,
                        face = Mint,
                        edge = MintEdge,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(profile: ColorProfile, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0xFFE6FFF4) else Color.White.copy(alpha = 0.75f))
            .border(if (selected) 2.5.dp else 1.dp, if (selected) Mint else Color(0xFFD0E3FA), shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(profile.titleFa, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Pitch.entries.forEach { pitch ->
                val col = profile.styleFor(pitch).fill
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(lerp(col, Color.White, 0.45f), col, lerp(col, Color.Black, 0.2f))
                            )
                        )
                        .border(1.dp, Color.White, CircleShape)
                )
            }
        }
        Text(profile.subtitleFa, fontSize = 12.sp, color = InkSoft)
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    icon: @Composable () -> Unit,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.65f))
            .border(1.dp, Color.White, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Mint
            )
        )
    }
}

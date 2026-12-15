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
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.WorldTheme
import com.mahsan.navarang.data.repository.UserPreferences
import com.mahsan.navarang.ui.components.ChunkyButton
import com.mahsan.navarang.ui.components.InstrumentSoundIcon
import com.mahsan.navarang.ui.components.LiquidGlassSurface
import com.mahsan.navarang.ui.components.LiquidSegmentItem
import com.mahsan.navarang.ui.components.LiquidSegmentedControl
import com.mahsan.navarang.ui.components.NoteLetterBadgeIcon
import com.mahsan.navarang.ui.components.SettingsGearIcon
import com.mahsan.navarang.ui.components.SoundToggleIcon
import com.mahsan.navarang.ui.components.WorldThemeIcon
import com.mahsan.navarang.ui.theme.Berry
import com.mahsan.navarang.ui.theme.Grape
import com.mahsan.navarang.ui.theme.Ink
import com.mahsan.navarang.ui.theme.InkSoft
import com.mahsan.navarang.ui.theme.Mint
import com.mahsan.navarang.ui.theme.MintEdge
import com.mahsan.navarang.ui.theme.Ocean
import com.mahsan.navarang.ui.theme.OceanEdge
import com.mahsan.navarang.ui.theme.Sun
import com.mahsan.navarang.ui.theme.ToyBorder
import com.mahsan.navarang.ui.theme.ToyCream
import com.mahsan.navarang.ui.theme.ToyCreamSoft
import com.mahsan.navarang.ui.util.AppLanguage
import com.mahsan.navarang.ui.util.AppStrings
import com.mahsan.navarang.ui.util.LocalAppLanguage
import com.mahsan.navarang.ui.util.localizedSubtitle
import com.mahsan.navarang.ui.util.localizedTitle

@Composable
fun SettingsDialog(
    prefs: UserPreferences,
    onSelectProfile: (ColorProfile) -> Unit,
    onSelectWorld: (WorldTheme) -> Unit,
    onSelectInstrument: (InstrumentSound) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLetters: () -> Unit,
    onToggleSolfege: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleMute: () -> Unit,
    onReplayTour: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val langItems = remember {
        listOf(
            LiquidSegmentItem(AppLanguage.FA.id, "فارسی", Ocean),
            LiquidSegmentItem(AppLanguage.EN.id, "English", Grape)
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LiquidGlassSurface(
            modifier = Modifier.padding(vertical = 10.dp).widthIn(max = 700.dp).fillMaxWidth(0.92f),
            shape = RoundedCornerShape(30.dp),
            elevation = 10.dp,
            borderWidth = 2.5.dp
        ) {
            Column(
                modifier = Modifier
                    .background(ToyCream)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsGearIcon(modifier = Modifier.size(30.dp), animated = false)
                        Text(AppStrings.settingsTitle(lang), fontSize = 19.sp, fontWeight = FontWeight.Black, color = Ink)
                    }
                    ChunkyButton(AppStrings.ok(lang), Mint, MintEdge, icon = Icons.Rounded.Check, height = 38.dp, onClick = onDismiss)
                }

                // World Theme & Instrument Sound Visual Selectors!
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(AppStrings.chooseWorld(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WorldTheme.entries.forEach { w ->
                                val selected = prefs.worldTheme == w
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) w.previewColor else ToyCreamSoft)
                                        .border(if (selected) 2.5.dp else 1.5.dp, if (selected) w.previewEdge else ToyBorder, RoundedCornerShape(16.dp))
                                        .pointerInput(w) { detectTapGestures(onTap = { onSelectWorld(w) }) }
                                        .padding(vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    WorldThemeIcon(w, Modifier.size(26.dp))
                                    Text(
                                        text = AppStrings.worldName(w, lang),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (selected) Color.White else Ink,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(AppStrings.chooseInstrument(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            InstrumentSound.entries.forEach { inst ->
                                val selected = prefs.instrumentSound == inst
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) Color(0xFFFFF2C2) else ToyCreamSoft)
                                        .border(if (selected) 2.5.dp else 1.5.dp, if (selected) Sun else ToyBorder, RoundedCornerShape(16.dp))
                                        .pointerInput(inst) { detectTapGestures(onTap = { onSelectInstrument(inst) }) }
                                        .padding(vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    InstrumentSoundIcon(inst, Modifier.size(26.dp))
                                    Text(
                                        text = AppStrings.instrumentName(inst, lang),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Ink,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Color Palettes + Toggles + Language
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(AppStrings.chooseColors(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink)
                        ColorProfile.entries.forEach { profile ->
                            ProfileCard(profile, prefs.colorProfile == profile) { onSelectProfile(profile) }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        // Language Switcher
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ToyCreamSoft)
                                .border(1.5.dp, ToyBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Language, null, tint = Ocean, modifier = Modifier.size(21.dp))
                                Text(AppStrings.languageLabel(lang), fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Ink)
                            }
                            LiquidSegmentedControl(
                                items = langItems,
                                selectedKey = prefs.language.id,
                                onSelect = { onSelectLanguage(AppLanguage.fromId(it)) },
                                modifier = Modifier.width(142.dp),
                                height = 34.dp,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(0.95f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(AppStrings.displayAndSound(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink)
                        SwitchRow(AppStrings.showNoteNames(lang), prefs.showNoteLetters, { NoteLetterBadgeIcon(Modifier.size(23.dp)) }, onToggleLetters)
                        SwitchRow(AppStrings.useSolfege(lang), prefs.useSolfegeNames, {
                            Box(modifier = Modifier.size(23.dp).clip(RoundedCornerShape(7.dp)).background(Grape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Translate, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }, onToggleSolfege)
                        SwitchRow(AppStrings.cheerVoice(lang), prefs.voiceEnabled, {
                            Box(modifier = Modifier.size(23.dp).clip(RoundedCornerShape(7.dp)).background(Berry), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.RecordVoiceOver, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }, onToggleVoice)
                        SwitchRow(AppStrings.muteAll(lang), prefs.muted, { SoundToggleIcon(prefs.muted, Modifier.size(23.dp)) }, onToggleMute)
                        ChunkyButton(
                            label = AppStrings.replayTour(lang),
                            face = Ocean,
                            edge = OceanEdge,
                            icon = Icons.Rounded.Replay,
                            height = 36.dp,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onReplayTour(); onDismiss() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(profile: ColorProfile, selected: Boolean, onClick: () -> Unit) {
    val lang = LocalAppLanguage.current
    val currentOnClick by rememberUpdatedState(onClick)
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color(0xFFE4FFF3) else ToyCreamSoft)
            .border(if (selected) 2.4.dp else 1.5.dp, if (selected) Mint else ToyBorder, shape)
            .pointerInput(Unit) { detectTapGestures(onTap = { currentOnClick() }) }
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(profile.localizedTitle(lang), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Pitch.entries.forEach { pitch ->
                val col = profile.styleFor(pitch).fill
                Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(col).border(1.2.dp, Color.White, CircleShape))
            }
        }
        Text(profile.localizedSubtitle(lang), fontSize = 10.5.sp, color = InkSoft, maxLines = 1)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, icon: @Composable () -> Unit, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(ToyCreamSoft)
            .border(1.5.dp, ToyBorder, RoundedCornerShape(15.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            icon()
            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ink, maxLines = 2)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Switch(checked = checked, onCheckedChange = { onToggle() }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Mint))
    }
}

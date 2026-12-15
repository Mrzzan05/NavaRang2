package com.mahsan.navarang.ui.util

import androidx.compose.runtime.compositionLocalOf
import com.mahsan.navarang.data.model.BarColorStyle
import com.mahsan.navarang.data.model.ColorProfile
import com.mahsan.navarang.data.model.InstrumentSound
import com.mahsan.navarang.data.model.Pitch
import com.mahsan.navarang.data.model.Song
import com.mahsan.navarang.data.model.WorldTheme
import java.util.Locale

enum class AppLanguage(val id: String, val nativeName: String) {
    FA("fa", "فارسی"),
    EN("en", "English");

    val isPersian: Boolean get() = this == FA

    companion object {
        /** Always defaults to Persian (FA); English is one tap away in Settings. */
        fun fromId(id: String?): AppLanguage = when (id?.lowercase(Locale.US)) {
            "en" -> EN
            else -> FA
        }
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.FA }

fun Int.formatLocalized(lang: AppLanguage): String = if (lang.isPersian) toFa() else toString()

fun BarColorStyle.localizedName(lang: AppLanguage): String = if (lang.isPersian) nameFa else nameEn
fun ColorProfile.localizedTitle(lang: AppLanguage): String = if (lang.isPersian) titleFa else titleEn
fun ColorProfile.localizedSubtitle(lang: AppLanguage): String = if (lang.isPersian) subtitleFa else subtitleEn
fun Pitch.localizedSolfege(lang: AppLanguage): String = if (lang.isPersian) solfegeFa else solfegeEn

object AppStrings {
    fun appName(lang: AppLanguage) = if (lang.isPersian) "نوارنگ" else "NavaRang"
    fun tagline(lang: AppLanguage) = if (lang.isPersian) "یاد بگیر • بنواز • لذت ببر!" else "Learn • Play • Enjoy!"
    fun selectSong(lang: AppLanguage) = if (lang.isPersian) "انتخاب آهنگ" else "Choose a Song"
    fun selectWorld(lang: AppLanguage) = if (lang.isPersian) "انتخاب دنیا" else "Choose World"
    fun selectInstrument(lang: AppLanguage) = if (lang.isPersian) "انتخاب ساز" else "Choose Instrument"
    fun worldsBtn(lang: AppLanguage) = if (lang.isPersian) "دنیاها" else "Worlds"
    fun instrumentsBtn(lang: AppLanguage) = if (lang.isPersian) "سازها" else "Sounds"
    fun stickersBtn(lang: AppLanguage) = if (lang.isPersian) "استیکرها" else "Stickers"
    fun songsShort(lang: AppLanguage) = if (lang.isPersian) "آهنگ‌ها" else "Songs"
    fun bravoRibbon(lang: AppLanguage) = if (lang.isPersian) "عالی بود!" else "Awesome!"

    fun freePlay(lang: AppLanguage, compact: Boolean = false) = when {
        lang.isPersian && compact -> "آزاد"
        lang.isPersian -> "بازی آزاد"
        compact -> "Free"
        else -> "Free Play"
    }
    fun earGame(lang: AppLanguage, compact: Boolean = false) = when {
        lang.isPersian && compact -> "گوش"
        lang.isPersian -> "گوش تیز"
        compact -> "Ear"
        else -> "Ear Game"
    }
    fun starRain(lang: AppLanguage, compact: Boolean = false) = when {
        lang.isPersian && compact -> "باران"
        lang.isPersian -> "باران رنگ"
        compact -> "Rain"
        else -> "Star Rain"
    }
    fun all(lang: AppLanguage) = if (lang.isPersian) "همه" else "All"
    fun easy(lang: AppLanguage) = if (lang.isPersian) "آسان" else "Easy"
    fun medium(lang: AppLanguage) = if (lang.isPersian) "متوسط" else "Medium"
    fun hard(lang: AppLanguage) = if (lang.isPersian) "قهرمان" else "Pro"
    fun songsCount(count: Int, lang: AppLanguage) =
        if (lang.isPersian) "${count.toFa()} آهنگ" else "$count Songs"

    fun difficultyLabel(diff: String, lang: AppLanguage): String = when (diff.lowercase()) {
        "medium" -> medium(lang)
        "hard" -> hard(lang)
        else -> easy(lang)
    }

    fun listen(lang: AppLanguage, compact: Boolean = false) = when {
        lang.isPersian && compact -> "بشنو"
        lang.isPersian -> "گوش بده"
        else -> "Listen"
    }
    fun stop(lang: AppLanguage) = if (lang.isPersian) "وایسا" else "Stop"
    fun myTurn(lang: AppLanguage, compact: Boolean = false) = when {
        lang.isPersian && compact -> "بزن!"
        lang.isPersian -> "نوبت منه!"
        compact -> "Play!"
        else -> "My Turn!"
    }
    fun finish(lang: AppLanguage) = if (lang.isPersian) "پایان" else "Done"
    fun bigBars(lang: AppLanguage) = if (lang.isPersian) "بزرگ" else "Low"
    fun smallBars(lang: AppLanguage) = if (lang.isPersian) "کوچیک" else "High"
    fun tapGlowingBar(lang: AppLanguage) = if (lang.isPersian) "روی تیغه‌ی درخشان بزن!" else "Tap the glowing bar!"
    fun greatNext(lang: AppLanguage) = if (lang.isPersian) "آفرین! حالا بعدی!" else "Awesome! Next one!"
    fun tryColor(colorName: String, lang: AppLanguage) =
        if (lang.isPersian) "تیغه «$colorName» رو بزن!" else "Tap the $colorName bar!"
    fun concertInfo(notesCount: Int, lang: AppLanguage) =
        if (lang.isPersian) "کنسرت کامل · ${notesCount.toFa()} نت" else "Full Concert · $notesCount notes"
    fun stepWon(stepNum: Int, lang: AppLanguage) =
        if (lang.isPersian) "مرحله ${stepNum.toFa()} رو مثل قهرمان زدی!" else "You nailed Stage $stepNum!"
    fun concertWon(songTitle: String, lang: AppLanguage) =
        if (lang.isPersian) "ستاره کنسرت! «$songTitle» فوق‌العاده بود!" else "Concert Star! \"$songTitle\" was amazing!"

    fun repeat(lang: AppLanguage) = if (lang.isPersian) "دوباره" else "Again"
    fun next(lang: AppLanguage) = if (lang.isPersian) "بعدی!" else "Next!"
    fun concertBtn(lang: AppLanguage) = if (lang.isPersian) "کنسرت!" else "Concert!"
    fun songsBtn(lang: AppLanguage) = if (lang.isPersian) "آهنگ‌ها" else "Songs"

    // Free Play
    fun tapOrSlide(lang: AppLanguage) = if (lang.isPersian) "بزن یا انگشتت رو بکش!" else "Tap or glide across the bars!"
    fun recordingCount(count: Int, lang: AppLanguage) =
        if (lang.isPersian) "${count.toFa()} نت ضبط شد..." else "Recording $count notes..."
    fun playingMelody(lang: AppLanguage) = if (lang.isPersian) "ملودی خودت!" else "Playing your song!"
    fun rainbowWave(lang: AppLanguage) = if (lang.isPersian) "موج رنگین‌کمون!" else "Rainbow Wave!"
    fun record(lang: AppLanguage) = if (lang.isPersian) "ضبط" else "Rec"
    fun stopRec(lang: AppLanguage) = if (lang.isPersian) "توقف" else "Stop"
    fun playRec(count: Int, lang: AppLanguage) =
        if (lang.isPersian) "پخش (${count.toFa()})" else "Play ($count)"

    // Ear Game
    fun earListen(lang: AppLanguage) = if (lang.isPersian) "خوب گوش بده و حفظ کن..." else "Listen carefully..."
    fun earYourTurn(lang: AppLanguage) = if (lang.isPersian) "حالا نوبت توئه!" else "Now it's your turn!"
    fun earNextNote(lang: AppLanguage) = if (lang.isPersian) "آفرین! نت بعدی!" else "Nice! Next note!"
    fun earWon(lang: AppLanguage) = if (lang.isPersian) "آفرین! گوش خیلی تیزی داری!" else "Bravo! Super musical ears!"
    fun earRetry(lang: AppLanguage) = if (lang.isPersian) "نزدیک بود! دوباره گوش بده..." else "Almost! Listen once more..."
    fun lightOn(lang: AppLanguage) = if (lang.isPersian) "نور" else "Glow"
    fun earOnly(lang: AppLanguage) = if (lang.isPersian) "گوش" else "Ears"

    // Star Rain Arcade
    fun starRainRoundDone(score: Int, lang: AppLanguage) =
        if (lang.isPersian) "ایول! ${score.toFa()} ستاره رنگی گرفتی!" else "Woohoo! You caught $score colorful stars!"
    fun comboLabel(combo: Int, lang: AppLanguage) =
        if (lang.isPersian) "کمبو! ${combo.toFa()}" else "Combo! $combo"

    // Stickers
    fun stickerAlbum(lang: AppLanguage, compact: Boolean = false) = when {
        lang.isPersian && compact -> "استیکرها"
        lang.isPersian -> "آلبوم استیکرهای موسیقی"
        compact -> "Stickers"
        else -> "Music Sticker Album"
    }
    fun crownsCount(count: Int, lang: AppLanguage, compact: Boolean) = when {
        compact -> count.formatLocalized(lang)
        lang.isPersian -> "${count.toFa()} تاج"
        else -> "$count Crowns"
    }
    fun stickerPlaying(lang: AppLanguage) = if (lang.isPersian) "داره می‌خونه!" else "Playing!"
    fun stickerTapPlay(lang: AppLanguage) = if (lang.isPersian) "بزن بخونه!" else "Tap to hear!"
    fun stickerLocked(lang: AppLanguage) = if (lang.isPersian) "بزن باز شه!" else "Tap to unlock!"

    // Settings & Parent Gate
    fun settingsTitle(lang: AppLanguage) = if (lang.isPersian) "تنظیمات نوارنگ" else "NavaRang Settings"
    fun ok(lang: AppLanguage) = if (lang.isPersian) "باشه" else "Done"
    fun chooseColors(lang: AppLanguage) = if (lang.isPersian) "رنگ‌های بلز تو کدومه؟" else "Bellz Color Palette"
    fun chooseWorld(lang: AppLanguage) = if (lang.isPersian) "دنیای بازی" else "Game World"
    fun chooseInstrument(lang: AppLanguage) = if (lang.isPersian) "صدای ساز" else "Instrument Sound"
    fun displayAndSound(lang: AppLanguage) = if (lang.isPersian) "نمایش، صدا و زبان" else "Display, Sound & Language"
    fun showNoteNames(lang: AppLanguage) = if (lang.isPersian) "نمایش نام نت روی تیغه‌ها" else "Show Note Labels on Bars"
    fun useSolfege(lang: AppLanguage) = if (lang.isPersian) "نام فارسی نت (دو، ر، می)" else "Use Solfège (Do, Re, Mi)"
    fun muteAll(lang: AppLanguage) = if (lang.isPersian) "بی‌صدا" else "Mute Audio"
    fun languageLabel(lang: AppLanguage) = if (lang.isPersian) "زبان برنامه" else "Language"
    fun replayTour(lang: AppLanguage) = if (lang.isPersian) "نمایش دوباره راهنما" else "Replay Kid Guide"

    fun parentGateTitle(lang: AppLanguage) = if (lang.isPersian) "قفل والدین" else "Parents Only"
    fun parentGatePrompt(a: Int, b: Int, lang: AppLanguage) =
        if (lang.isPersian) "برای ورود به تنظیمات پاسخ را بزنید:\n${a.toFa()} + ${b.toFa()} = ؟"
        else "For grown-ups, tap the answer:\n$a + $b = ?"

    fun worldName(world: WorldTheme, lang: AppLanguage): String = when (world) {
        WorldTheme.SKY -> if (lang.isPersian) "سرزمین رنگین‌کمان" else "Rainbow Land"
        WorldTheme.OCEAN -> if (lang.isPersian) "اقیانوس شگفت‌انگیز" else "Magic Ocean"
        WorldTheme.NIGHT -> if (lang.isPersian) "شب ستاره‌ای" else "Starry Night"
        WorldTheme.FOREST -> if (lang.isPersian) "جنگل شاد" else "Happy Forest"
    }

    fun instrumentName(inst: InstrumentSound, lang: AppLanguage): String = when (inst) {
        InstrumentSound.GLOCKENSPIEL -> if (lang.isPersian) "بلز فلزی" else "Metal Bellz"
        InstrumentSound.MARIMBA -> if (lang.isPersian) "ماریمبا چوبی" else "Wooden Marimba"
        InstrumentSound.MUSIC_BOX -> if (lang.isPersian) "جعبه موسیقی" else "Music Box"
    }

    private val englishSongs: Map<String, Pair<String, String>> = mapOf(
        "mary_little_lamb" to ("Mary Had a Little Lamb" to "Just 4 colors! Perfect starter song"),
        "jingle_bells" to ("Jingle Bells" to "Only 5 colors! Cheerful & easy"),
        "twinkle_star" to ("Twinkle Twinkle Little Star" to "Classic dreamy bedtime melody"),
        "baroon_miad" to ("Rain Is Falling" to "Happy Iranian rain rhyme with 6 colors"),
        "atal_matal" to ("Atal Matal" to "Bouncy Persian folk rhyme with 5 colors"),
        "tab_tab_abbasi" to ("Playground Swing" to "Joyful Persian swing rhyme with 5 colors"),
        "old_macdonald" to ("Old MacDonald's Farm" to "Fun barnyard song with happy animals!"),
        "wheels_on_the_bus" to ("Wheels on the Bus" to "Round and round all through the town!"),
        "happy_birthday" to ("Happy Birthday" to "Play for Mom, Dad, and friends' parties!"),
        "ode_to_joy" to ("Ode to Joy" to "Famous classical masterpiece in 5 colors!"),
        "frere_jacques" to ("Frère Jacques" to "Wake up! Playful 2-row morning canon"),
        "gonjeshkak" to ("Little Sparrow" to "Beloved Persian children's melody"),
        "khooneh_madarbozorg" to ("Grandma's Cottage" to "Sweet nostalgic fairy-tale tune"),
        "yankee_doodle" to ("Yankee Doodle Pony" to "Bouncy upbeat march for rhythm practice"),
        "jingle_bells_full" to ("Jingle Bells (2 Rows)" to "Full snowy sleigh ride across both rows!"),
        "ye_toop_daram" to ("My Bouncy Ball" to "Playful Iranian rhyme with 5 easy colors"),
        "amoo_zanjirbaf" to ("Uncle Chainmaker" to "Beloved Iranian playground game song"),
        "row_your_boat" to ("Row Your Boat" to "Smooth flowing boat melody in 2 octaves"),
        "london_bridge" to ("London Bridge" to "Famous playful classic with 6 colors"),
        "baby_shark" to ("Baby Shark" to "Super energetic ocean favorite for kids!"),
        "if_youre_happy" to ("If You're Happy" to "Clap along to this joyful bouncy tune!"),
        "brahms_lullaby" to ("Brahms' Lullaby" to "Gentle starry-night classic in 2 octaves"),
        "gol_e_gandom" to ("Wheat Flower" to "Joyful Iranian spring dance in 2 octaves"),
        "fur_elise" to ("Für Elise" to "Kid-friendly diatonic Beethoven classic"),
        "canon_in_c" to ("Pachelbel's Canon" to "Magical fairytale classical piece in 2 octaves")
    )

    fun songTitle(song: Song, lang: AppLanguage): String =
        if (lang.isPersian) song.title else englishSongs[song.id]?.first ?: song.title

    fun songSubtitle(song: Song, lang: AppLanguage): String =
        if (lang.isPersian) song.subtitle else englishSongs[song.id]?.second ?: song.subtitle
}

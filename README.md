<p align="center">
  <img src="store_assets/ic_store_512.png" width="128" height="128" alt="NavaRang Icon" />
</p>

<h1 align="center">نوارنگ 🔔🌈 NavaRang</h1>

<p align="center">
  <a href="https://github.com/Mrzzan05/NavaRang2/actions/workflows/android-ci.yml">
    <img src="https://github.com/Mrzzan05/NavaRang2/actions/workflows/android-ci.yml/badge.svg" alt="Android CI" />
  </a>
  <a href="https://github.com/Mrzzan05/NavaRang2/releases/latest">
    <img src="https://img.shields.io/github/v/release/Mrzzan05/NavaRang2?label=Release&color=28D59C" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-33A6FF?logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Songs-25-FFCA3A" alt="25 Songs" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-8B63F8" alt="MIT License" />
  </a>
</p>

<div dir="rtl">

## درباره نوارنگ

**نوارنگ** یک بازی شاد، رنگارنگ و **کاملاً آفلاین** اندروید برای یادگیری و نواختن **ساز بلز رنگی (گلاکن‌اشپیل)** مخصوص کودکان ۴ تا ۱۰ سال است.
کودک بدون نیاز به خواندن نت (و حتی بدون نیاز به سواد خواندن برای سنین ۴ تا ۶ سال!) با کمک **رنگ‌ها، کاراکترهای انیمیشنی، ستاره مربی و چکش راهنمای متحرک** آهنگ‌های محبوب ایرانی، کودکانه و کلاسیک را می‌نوازد.

### دانلود مستقیم APK
- آخرین نسخه آماده نصب را از بخش **[Releases گیت‌هاب](https://github.com/Mrzzan05/NavaRang2/releases/latest)** دانلود کنید.
- همچنین با هر `push` روی شاخه‌ی `main`، آخرین فایل APK به‌صورت خودکار در تب **[Actions](https://github.com/Mrzzan05/NavaRang2/actions)** ساخته می‌شود.

### ویژگی‌ها
- 🎵 **۲۵ آهنگ محبوب ایرانی، کودکانه و کلاسیک:** شامل *بره کوچولو، تاب تاب عباسی، اتل متل، بارون میاد جرجر، یه توپ دارم، عمو زنجیرباف، گنجشکک اشی‌مشی، خونه مادربزرگه، گل گندم، تولدت مبارک، چشمک بزن ستاره، مزرعه حیوانات، اتوبوس رنگی، بیبی شارک، جینگل بلز، سرود شادی، لالایی برامس، فور الیزه و کانن پاخلبل* و بیشتر!
- ✨ **طراحی تصویری و انیمیشنی ویژه کودکان ۴ تا ۶ سال:** ستاره‌ی مربی با حالت‌های احساسی، چکش ضربه‌زننده‌ی متحرک بالای تیغه، آیکون‌های تصویری برای حالت نت/رنگ/حامل، انتخاب سرعت با حیوانات (لاک‌پشت، کودک، خرگوش) و دایره‌های رنگی روی کارت هر آهنگ.
- 🎧 **«گوش بده» + 🎯 «نوبت منه!» + 👑 «اجرای کنسرت»:** آموزش مرحله‌به‌مرحله همراه با ستاره‌گیری، آلبوم برچسب‌های جایزه، کنفتی و صدای آرپژ جشن.
- 🦉 **بازی «گوش تیز»:** تقویت هوش شنوایی و حافظه موسیقایی با جغد انیمیشنی، دایره‌های هماهنگ با صدا، ۳ سطح سختی و تکرار خودکار الگو.
- 🎹 **«بازی آزاد» + ضبط ملودی + موج رنگین‌کمان:** نواختن آزاد با چند لمس همزمان (Multi-touch) و گلیساندو، نمایش زنده حباب‌های رنگی، ضبط و پخش ملودی خود کودک، و دکمه جادویی موج رنگین‌کمان.
- 🎼 **۳ حالت نمایش:** دایره‌های رنگی، نام نت‌ها (`دو، ر، می` یا `C, D, E`) و خطوط حامل واقعی برای رشد تدریجی کودک.
- 🎨 **۲ پروفایل رنگ:** بلز **۲ اکتاو رها** (پیش‌فرض با تفکیک واضح سبز روشن و تیره) و استاندارد بین‌المللی **Boomwhacker**.
- ⚡ **سبک، روان و بهینه:** انیمیشن‌های کش‌شده با کمترین مصرف حافظه و حجم نسخه Release حدود **۴ مگابایت** برای اجرای روان روی همه گوشی‌ها.
- 🔒 **کاملاً آفلاین و امن برای کودک:** بدون دسترسی اینترنت، بدون تبلیغات و بدون جمع‌آوری هیچ‌گونه داده ([سیاست حریم خصوصی](PRIVACY_POLICY.md)).

### ساخت پروژه و افزودن آهنگ
- افزودن آهنگ جدید فقط با یک فایل JSON بدون تغییر کد کاتلین: راهنمای [CONTRIBUTING.md](CONTRIBUTING.md) را ببینید.
- تست واحد: `./gradlew testDebugUnitTest`
- ساخت Debug APK: `./gradlew assembleDebug`
- ساخت Release (برای Google Play، کافه‌بازار و مایکت): فایل `keystore.properties` (شامل `storeFile`, `storePassword`, `keyAlias`, `keyPassword`) را کنار `build.gradle.kts` قرار دهید و `./gradlew assembleRelease bundleRelease` اجرا کنید.

</div>

---

## About NavaRang (English)

**NavaRang** is a joyful, colorful, **100% offline** Android musical game that teaches children (ages 4–10) to play the **colored glockenspiel / handbells (Bellz)** through colors, animated guides, and playful mini-games—no sheet music or reading skills required.

### Download
- Grab the latest APK from **[GitHub Releases](https://github.com/Mrzzan05/NavaRang2/releases/latest)**.
- Every push to `main` also builds an APK artifact under **[GitHub Actions](https://github.com/Mrzzan05/NavaRang2/actions)**.

### Highlights
- **25 Beloved Songs** — Iranian children's classics, international nursery rhymes, and classical masterpieces, all arranged cleanly for a 2-octave C-major diatonic glockenspiel (15 bars, C5–C7).
- **Pre-Reader Friendly (Ages 4–6)** — Expressive animated Star Coach, realistic swinging mallet pointer, icon-first notation & octave controls, animal speed toggles (turtle/kid/bunny), and color-dot song previews.
- **Listen · Practice · Concert Mode** — Guided step-by-step practice with animated progress bars, celebratory glockenspiel chimes, confetti, sticker rewards, and concert crowns.
- **Sharp Ear Game** — Musical memory & ear-training game with an expressive owl mascot, synced visual note slots, and 3 difficulty levels.
- **Free Play Studio** — Low-latency multi-touch & glissando board, live color-bubble visualizer, melody recorder/playback, and a magical Rainbow Scale wave button.
- **Gradual Music Literacy** — Toggle seamlessly between Color Beads, Solfège/Letter Names (`دو ر می` / `C D E`), and a 5-line Musical Staff.
- **Two Color Palettes** — Iranian **Raha 2-octave bellz** (default) and international **Boomwhacker** palette.
- **Lightweight & Child-Safe** — Cached 60 FPS animations, ~4 MB R8-shrunk release APK, zero ads, zero tracking, and **no `INTERNET` permission** ([PRIVACY_POLICY.md](PRIVACY_POLICY.md)).

### Tech Stack
Kotlin · Jetpack Compose (Material 3) · `SoundPool` (44.1 kHz glockenspiel WAVs) · Preferences DataStore · kotlinx.serialization · R8 Shrinking · GitHub Actions.

### License
Code: MIT ([LICENSE](LICENSE)). Font: Vazirmatn, SIL Open Font License ([licenses/Vazirmatn-OFL.txt](licenses/Vazirmatn-OFL.txt)).

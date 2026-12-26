package com.raha.islamic.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------- أدوات تنسيق عربية (مطابقة لعميل الويب) ----------

private val AR_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun Int.toArabicDigits(): String = toString().map { c ->
    if (c.isDigit()) AR_DIGITS[c - '0'] else c
}.joinToString("")

fun Long.toArabicDigits(): String = toString().map { c ->
    if (c.isDigit()) AR_DIGITS[c - '0'] else c
}.joinToString("")

/** formatTimeAr في العميل: ١٢ ساعة مع ص/م. يقبل "HH:mm" أو ISO. */
fun formatTimeAr(raw: String?): String {
    if (raw.isNullOrBlank()) return ""
    val timePart = raw.substringAfter('T', raw).take(5)
    val parts = timePart.split(":")
    if (parts.size < 2) return raw
    var hour = parts[0].toIntOrNull() ?: return raw
    val minute = parts[1].take(2)
    val suffix = if (hour < 12) "ص" else "م"
    hour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "${hour.toArabicDigits()}:${minute.map { c -> if (c.isDigit()) AR_DIGITS[c - '0'] else c }.joinToString("")} $suffix"
}

fun arabicDateLine(date: Date = Date()): String {
    val fmt = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
    return fmt.format(date)
}

fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun greetingForHour(hour: Int): Pair<String, String> = when (hour) {
    in 5..11 -> "صباح الخير" to "أسعد الله صباحكم بالخير والبركة"
    in 12..16 -> "مرحباً بك" to "نسأل الله أن يبارك يومك"
    in 17..19 -> "مساء الخير" to "طاب مساؤكم بالطاعة والذكر"
    in 20..23 -> "ليلة مباركة" to "تقبّل الله منّا ومنكم صالح الأعمال"
    else -> "الليل جُنَّة العابدين" to "ما أجمل الوقوف بين يدي الله في الأسحار"
}

fun relativeDateAr(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    val parsed = runCatching {
        val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        f.parse(iso.take(19))
    }.getOrNull() ?: return ""
    val elapsed = (System.currentTimeMillis() - parsed.time).coerceAtLeast(0)
    val minutes = elapsed / 60_000
    if (minutes < 1) return "الآن"
    if (minutes < 60) return "منذ ${minutes.toInt().toArabicDigits()} دقيقة"
    val hours = minutes / 60
    if (hours < 24) return "منذ ${hours.toInt().toArabicDigits()} ساعة"
    if (hours < 48) return "أمس"
    return SimpleDateFormat("d MMM", Locale("ar")).format(parsed)
}

// ---------- آية اليوم (الجدول نفسه في home.tsx) ----------

data class DailyVerse(val arabic: String, val surah: String, val meaning: String)

val DAILY_VERSES = listOf(
    DailyVerse("إِنَّ مَعَ الْعُسْرِ يُسْرًا", "الشرح: ٦", "إن مع كل شدة فرجاً"),
    DailyVerse("وَعَسَىٰ أَن تَكْرَهُوا شَيْئًا وَهُوَ خَيْرٌ لَّكُمْ", "البقرة: ٢١٦", "ربما تكره شيئاً وفيه خيرٌ لك"),
    DailyVerse("فَإِنَّ اللَّهَ لَا يُضِيعُ أَجْرَ الْمُحْسِنِينَ", "التوبة: ١٢٠", "الله لا يضيع أجر المحسنين"),
    DailyVerse("وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا", "الطلاق: ٢", "تقوى الله تفتح أبواب الفرج"),
    DailyVerse("وَتَوَكَّلْ عَلَى اللَّهِ ۚ وَكَفَىٰ بِاللَّهِ وَكِيلًا", "النساء: ٨١", "توكّل على الله فهو حسبك"),
    DailyVerse("وَلَذِكْرُ اللَّهِ أَكْبَرُ", "العنكبوت: ٤٥", "ذكر الله أعظم العبادات"),
    DailyVerse("رَبِّ زِدْنِي عِلْمًا", "طه: ١١٤", "اطلب من الله دائماً المزيد من العلم"),
)

fun dailyVerse(): DailyVerse {
    val day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
    return DAILY_VERSES[day % DAILY_VERSES.size]
}

// ---------- الأذكار (ADHKAR_DATA حرفيًا من adhkar.tsx) ----------

data class Thikr(val id: Int, val arabic: String, val source: String, val repeat: Int)

val ADHKAR_MORNING = listOf(
    Thikr(1, "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "رواه مسلم", 1),
    Thikr(2, "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ", "رواه البخاري — سيد الاستغفار", 1),
    Thikr(3, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "رواه مسلم", 100),
    Thikr(4, "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ", "رواه أبو داود", 1),
    Thikr(5, "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ", "رواه أبو داود", 3),
    Thikr(6, "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ", "رواه أبو داود والترمذي", 3),
    Thikr(7, "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا", "رواه أبو داود والترمذي", 3),
)

val ADHKAR_EVENING = listOf(
    Thikr(1, "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "رواه مسلم", 1),
    Thikr(2, "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ", "رواه أبو داود", 1),
    Thikr(3, "اللَّهُمَّ إِنِّي أَمْسَيْتُ أُشْهِدُكَ وَأُشْهِدُ حَمَلَةَ عَرْشِكَ، وَمَلَائِكَتَكَ وَجَمِيعَ خَلْقِكَ، أَنَّكَ أَنْتَ اللَّهُ لَا إِلَهَ إِلَّا أَنْتَ وَحْدَكَ لَا شَرِيكَ لَكَ، وَأَنَّ مُحَمَّدًا عَبْدُكَ وَرَسُولُكَ", "رواه أبو داود", 4),
    Thikr(4, "اللَّهُمَّ مَا أَمْسَى بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ", "رواه أبو داود", 1),
    Thikr(5, "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ", "رواه مسلم", 3),
)

val ADHKAR_SLEEP = listOf(
    Thikr(1, "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", "رواه البخاري", 1),
    Thikr(2, "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ", "رواه أبو داود", 3),
    Thikr(3, "اللَّهُمَّ بِاسْمِكَ أَحْيَا وَأَمُوتُ", "رواه البخاري", 1),
    Thikr(4, "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ", "رواه النسائي والترمذي", 1),
    Thikr(5, "سُبْحَانَ اللَّهِ", "رواه البخاري ومسلم", 33),
    Thikr(6, "الْحَمْدُ لِلَّهِ", "رواه البخاري ومسلم", 33),
    Thikr(7, "اللَّهُ أَكْبَرُ", "رواه البخاري ومسلم", 34),
)

// ---------- التسبيح (DHIKR_OPTIONS من tasbih.tsx) ----------

data class DhikrOption(val text: String, val target: Int)

val DHIKR_OPTIONS = listOf(
    DhikrOption("سبحان الله", 33),
    DhikrOption("الحمد لله", 33),
    DhikrOption("الله أكبر", 34),
    DhikrOption("أستغفر الله", 100),
    DhikrOption("اللهم صل على محمد", 100),
    DhikrOption("لا إله إلا الله", 100),
)

// ---------- الأذان (قائمة العميل) ----------

data class AdhanOption(val id: String, val name: String, val url: String)

val ADHAN_OPTIONS = listOf(
    AdhanOption("afasy", "مشاري العفاسي", "https://www.islamcan.com/audio/adhan/azan1.mp3"),
    AdhanOption("makkah", "أذان مكة المكرمة", "https://www.islamcan.com/audio/adhan/azan2.mp3"),
    AdhanOption("madinah", "أذان المدينة المنورة", "https://www.islamcan.com/audio/adhan/azan3.mp3"),
    AdhanOption("turkey", "الأذان التركي", "https://www.islamcan.com/audio/adhan/azan4.mp3"),
    AdhanOption("egypt", "الأذان المصري", "https://www.islamcan.com/audio/adhan/azan5.mp3"),
)

// ---------- القبلة (منطق lib/qibla.ts) ----------

const val MAKKAH_LAT = 21.4225
const val MAKKAH_LON = 39.8262

fun qiblaBearing(lat: Double, lon: Double): Double {
    val latRad = Math.toRadians(lat)
    val dLon = Math.toRadians(MAKKAH_LON - lon)
    val makkahLatRad = Math.toRadians(MAKKAH_LAT)
    val y = sin(dLon)
    val x = cos(latRad) * tan(makkahLatRad) - sin(latRad) * cos(dLon)
    var bearing = Math.toDegrees(atan2(y, x))
    if (bearing < 0) bearing += 360.0
    return bearing
}

private fun tan(v: Double) = kotlin.math.tan(v)

fun distanceToMakkahKm(lat: Double, lon: Double): Double {
    val r = 6371.0088
    val dLat = Math.toRadians(MAKKAH_LAT - lat)
    val dLon = Math.toRadians(MAKKAH_LON - lon)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat)) * cos(Math.toRadians(MAKKAH_LAT)) *
        sin(dLon / 2) * sin(dLon / 2)
    return 2 * r * atan2(sqrt(a), sqrt(1 - a))
}

fun directionNameAr(degrees: Double): String {
    val names = listOf(
        "شمال", "شمال شرقي", "شرق", "جنوب شرقي",
        "جنوب", "جنوب غربي", "غرب", "شمال غربي",
    )
    val idx = (((degrees + 22.5) % 360) / 45).toInt()
    return names[idx]
}

// ---------- المكتبة (أقسام library-index.tsx) ----------

data class LibrarySection(val id: String, val title: String, val subtitle: String)

val LIBRARY_SECTIONS = listOf(
    LibrarySection("pillars", "الأركان الإسلامية", "أركان الإسلام والإيمان بالتفصيل"),
    LibrarySection("names", "أسماء الله الحسنى", "الأسماء الـ٩٩ ومعانيها"),
    LibrarySection("hadith", "الأحاديث النبوية", "أحاديث مختارة مصنّفة"),
    LibrarySection("duas", "الأدعية الشاملة", "أدعية لكل الأوقات والمناسبات"),
    LibrarySection("seerah", "السيرة النبوية", "حياة النبي ﷺ ومراحلها"),
    LibrarySection("stories", "قصص القرآن", "قصص الأنبياء والأمم"),
    LibrarySection("fiqh", "الفقه الإسلامي", "أحكام العبادات والمعاملات"),
    LibrarySection("tafsir", "التفسير", "تفسير آيات مختارة"),
    LibrarySection("halal-haram", "الحلال والحرام", "ما يحلّ وما يحرم"),
    LibrarySection("creed", "العقيدة الإسلامية", "أصول الإيمان والتوحيد"),
)

val COMMUNITY_CATEGORIES = listOf(
    "الكل", "إسلامي", "عام", "القرآن", "الأذكار", "دعاء",
    "حديث", "سيرة", "فقه", "تفسير", "تجربة شخصية", "سؤال",
)

val RECITERS = listOf(
    "ar.alafasy" to "مشاري العفاسي",
    "ar.abdulbasitmurattal" to "عبد الباسط عبد الصمد",
    "ar.hudhaify" to "علي الحذيفي",
    "ar.minshawi" to "محمد صديق المنشاوي",
)

fun verseAudioUrl(reciterId: String, globalVerseNumber: Int): String =
    "https://cdn.islamic.network/quran/audio/128/$reciterId/$globalVerseNumber.mp3"

package com.raha.islamic.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.raha.islamic.R
import com.raha.islamic.data.AppSettings

val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

/** ألوان «راحة» كما هي في عميل الويب الحالي (index.css / theme.ts) — بلا أي إعادة تصميم. */
data class RahaPalette(
    val primary: Color,
    val onPrimary: Color = Color(0xFFFAF8F5),
    val gold: Color,
    val goldLight: Color,
    val goldDark: Color,
    val background: Color,
    val foreground: Color,
    val card: Color,
    val surfaceMuted: Color,
    val surfaceHover: Color,
    val border: Color,
    val headerGreen: Color,
    val mutedText: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val dark: Boolean,
)

fun rahaPalette(primaryHex: Long, goldHex: Long, dark: Boolean): RahaPalette {
    val primary = Color(primaryHex)
    val gold = Color(goldHex)
    return if (dark) {
        RahaPalette(
            primary = primary,
            gold = gold,
            goldLight = Color(0xFFDFB78C),
            goldDark = Color(0xFFB8834A),
            background = Color(0xFF0D2321),
            foreground = Color(0xFFFAF8F5),
            card = Color(0xFF133330),
            surfaceMuted = Color(0xFF163835),
            surfaceHover = Color(0xFF1B423E),
            border = Color(0xFF26524D),
            headerGreen = Color(0xFF134E4A),
            mutedText = Color(0xFFA3B8B5),
            heroStart = Color(0xFF0A1C1A),
            heroEnd = Color(0xFF133330),
            dark = true,
        )
    } else {
        RahaPalette(
            primary = primary,
            gold = gold,
            goldLight = Color(0xFFDFB78C),
            goldDark = Color(0xFFB8834A),
            background = Color(0xFFFAF8F5),
            foreground = Color(0xFF1F2937),
            card = Color(0xFFFFFFFF),
            surfaceMuted = Color(0xFFF3EFE6),
            surfaceHover = Color(0xFFEEE9DD),
            border = Color(0xFFE5DEC9),
            headerGreen = Color(0xFF134E4A),
            mutedText = Color(0xFF6B7280),
            heroStart = Color(0xFF0A1C1A),
            heroEnd = Color(0xFF133330),
            dark = false,
        )
    }
}

val LocalRahaPalette = staticCompositionLocalOf { rahaPalette(0xFF0D2321, 0xFFD4A373, true) }

@Composable
fun RahaTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.appearance) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }
    val primaryHex = if (settings.themeId == "custom") settings.customPrimary else themePrimary(settings.themeId)
    val goldHex = if (settings.themeId == "custom") settings.customGold else themeGold(settings.themeId)
    val palette = rahaPalette(primaryHex, goldHex, dark)
    val scheme: ColorScheme = if (dark) {
        darkColorScheme(
            primary = palette.primary, onPrimary = palette.onPrimary,
            secondary = palette.gold, onSecondary = Color(0xFF0D2321),
            background = palette.background, onBackground = palette.foreground,
            surface = palette.card, onSurface = palette.foreground,
            surfaceVariant = palette.surfaceMuted, onSurfaceVariant = palette.mutedText,
            outline = palette.border,
        )
    } else {
        lightColorScheme(
            primary = palette.primary, onPrimary = palette.onPrimary,
            secondary = palette.gold, onSecondary = Color(0xFF0D2321),
            background = palette.background, onBackground = palette.foreground,
            surface = palette.card, onSurface = palette.foreground,
            surfaceVariant = palette.surfaceMuted, onSurfaceVariant = palette.mutedText,
            outline = palette.border,
        )
    }
    val typography = Typography(
        headlineLarge = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Bold, fontSize = 30.sp),
        headlineMedium = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Bold, fontSize = 24.sp),
        titleLarge = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Bold, fontSize = 20.sp),
        titleMedium = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Bold, fontSize = 16.sp),
        bodyLarge = TextStyle(fontFamily = PlexArabic, fontSize = 16.sp, lineHeight = 26.sp),
        bodyMedium = TextStyle(fontFamily = PlexArabic, fontSize = 14.sp, lineHeight = 22.sp),
        bodySmall = TextStyle(fontFamily = PlexArabic, fontSize = 12.sp, lineHeight = 18.sp),
        labelSmall = TextStyle(fontFamily = PlexArabic, fontWeight = FontWeight.Bold, fontSize = 10.sp),
    )
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalRahaPalette provides palette,
        LocalDensity provides Density(density.density, density.fontScale * settings.fontScale),
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}

data class ThemeDef(val id: String, val nameAr: String, val primary: Long, val gold: Long, val swatch: String)

val THEME_DEFS = listOf(
    ThemeDef("raha-light", "راحة", 0xFF0D2321, 0xFFD4A373, "زمردي عميق وذهبي رملي"),
    ThemeDef("calm-green", "أخضر هادئ", 0xFF285B43, 0xFFD0A94F, "أخضر طبيعي وذهبي"),
    ThemeDef("calm-gold", "ذهبي متوازن", 0xFF32634A, 0xFFB78B2D, "أخضر عميق وذهبي"),
    ThemeDef("high-contrast", "تباين عالٍ", 0xFF075D3B, 0xFF946900, "ألوان قوية وواضحة"),
    ThemeDef("ocean-blue", "أزرق المحيط", 0xFF1768D2, 0xFF10A6B2, "أزرق وسماوي"),
    ThemeDef("violet", "بنفسجي", 0xFF7042BD, 0xFFC084D8, "بنفسجي ووردي فاتح"),
    ThemeDef("rose", "وردي", 0xFFB73559, 0xFFF08B9E, "وردي ومرجاني"),
    ThemeDef("sunset", "غروب", 0xFFC34A24, 0xFFED9A37, "برتقالي ونحاسي"),
    ThemeDef("teal", "فيروزي", 0xFF087F8C, 0xFF59B8AA, "فيروزي ونعناعي"),
    ThemeDef("slate", "رمادي وسماوي", 0xFF475569, 0xFF38A9CF, "رمادي وأزرق فاتح"),
    ThemeDef("custom", "ألوان مخصصة", 0xFF0D2321, 0xFFD4A373, "اختر لونين بنفسك"),
)

fun themePrimary(id: String): Long = THEME_DEFS.firstOrNull { it.id == id }?.primary ?: 0xFF0D2321
fun themeGold(id: String): Long = THEME_DEFS.firstOrNull { it.id == id }?.gold ?: 0xFFD4A373

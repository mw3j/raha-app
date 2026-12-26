package com.raha.islamic.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.raha.islamic.data.ADHAN_OPTIONS
import com.raha.islamic.data.Api
import com.raha.islamic.data.PrayerMethod
import com.raha.islamic.data.PrayerTimes
import com.raha.islamic.data.Store
import com.raha.islamic.data.arabicDateLine
import com.raha.islamic.data.formatTimeAr
import com.raha.islamic.data.toArabicDigits
import com.raha.islamic.ui.AudioPlayer
import com.raha.islamic.ui.ErrorBox
import com.raha.islamic.ui.LoadingBox
import com.raha.islamic.ui.LocalRahaPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PrayerEntry(val key: String, val name: String, val time: String)

fun prayerEntries(t: PrayerTimes): List<PrayerEntry> = listOf(
    PrayerEntry("fajr", "الفجر", t.fajr),
    PrayerEntry("sunrise", "الشروق", t.sunrise),
    PrayerEntry("dhuhr", "الظهر", t.dhuhr),
    PrayerEntry("asr", "العصر", t.asr),
    PrayerEntry("sunset", "الغروب", t.sunset),
    PrayerEntry("maghrib", "المغرب", t.maghrib),
    PrayerEntry("isha", "العشاء", t.isha),
) + listOfNotNull(t.midnight?.let { PrayerEntry("midnight", "منتصف الليل", it) })

private fun minutesOf(time: String): Int {
    val part = time.substringAfter('T', time).take(5).split(":")
    if (part.size < 2) return -1
    return (part[0].toIntOrNull() ?: 0) * 60 + (part[1].take(2).toIntOrNull() ?: 0)
}

fun nextPrayer(entries: List<PrayerEntry>): Pair<PrayerEntry?, Long> {
    val now = Calendar.getInstance()
    val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val nowSec = nowMin * 60L + now.get(Calendar.SECOND)
    for (e in entries) {
        val m = minutesOf(e.time)
        if (m >= 0 && m > nowMin) return e to (m * 60L - nowSec)
    }
    val first = entries.firstOrNull()
    return if (first != null) {
        val m = minutesOf(first.time)
        first to ((24 * 3600L) - nowSec + m * 60L)
    } else null to 0L
}

@Composable
fun rememberLocationFetcher(store: Store, onLocated: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) pending = true
    }
    LaunchedEffect(pending) {
        if (!pending) return@LaunchedEffect
        pending = false
        fetchLastLocation(context, store)
        onLocated()
    }
    return {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            scope.launch { fetchLastLocation(context, store); onLocated() }
        } else {
            launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }
}

suspend fun fetchLastLocation(context: Context, store: Store) {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val loc = withContext(Dispatchers.IO) {
        runCatching {
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            providers.firstNotNullOfOrNull { p ->
                @Suppress("MissingPermission")
                runCatching { lm.getLastKnownLocation(p) }.getOrNull()
            }
        }.getOrNull()
    }
    if (loc != null) {
        store.savedLat = loc.latitude
        store.savedLon = loc.longitude
        store.hasLocation = true
        val place = withContext(Dispatchers.IO) {
            runCatching {
                val geo = Geocoder(context, Locale("ar"))
                @Suppress("DEPRECATION")
                val res = geo.getFromLocation(loc.latitude, loc.longitude, 1)
                res?.firstOrNull()?.let { it.locality ?: it.subAdminArea ?: it.adminArea ?: it.countryName }
            }.getOrNull()
        }
        if (!place.isNullOrBlank()) store.savedPlace = place
    }
}

@Composable
fun PrayerScreen(api: Api, store: Store, onOpenQibla: () -> Unit, onOpenTasbih: () -> Unit) {
    val p = LocalRahaPalette.current
    var times by remember { mutableStateOf<PrayerTimes?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var methods by remember { mutableStateOf<List<PrayerMethod>>(emptyList()) }
    var methodId by remember { mutableStateOf("MWL") }
    var methodOpen by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var adhan by remember { mutableStateOf(ADHAN_OPTIONS[0]) }
    var adhanOpen by remember { mutableStateOf(false) }
    var playingAdhan by remember { mutableStateOf(false) }
    var showAdhanSettings by remember { mutableStateOf(false) }
    var adhanToggles by remember { mutableStateOf(mapOf("fajr" to true, "dhuhr" to true, "asr" to true, "maghrib" to true, "isha" to true)) }
    var tick by remember { mutableStateOf(0) }

    val locate = rememberLocationFetcher(store) { reloadKey++ }

    DisposableEffect(Unit) { onDispose { AudioPlayer.stop() } }
    LaunchedEffect(Unit) {
        while (true) { delay(30_000); tick++ }
    }
    LaunchedEffect(methodId, reloadKey) {
        times = null
        error = null
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        runCatching { api.prayerTimes(store.savedLat, store.savedLon, methodId, date) }
            .onSuccess { times = it }
            .onFailure { error = it.message ?: "تعذّر جلب مواقيت الصلاة" }
        if (methods.isEmpty()) {
            runCatching { api.prayerMethods() }.onSuccess { methods = it }
        }
    }

    val entries = times?.let { prayerEntries(it) } ?: emptyList()
    @Suppress("UNUSED_EXPRESSION") tick
    val (next, remainSec) = nextPrayer(entries)
    val remainText = if (next != null) {
        val h = remainSec / 3600
        val m = (remainSec % 3600) / 60
        if (h > 0) "بعد ${h.toInt().toArabicDigits()} ساعة و${m.toInt().toArabicDigits()} دقيقة"
        else "بعد ${m.toInt().toArabicDigits()} دقيقة"
    } else ""

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(20.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(arabicDateLine(), color = Color(0xFFFDE68A), fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = p.gold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(store.savedPlace, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(onClick = { }) {
                            Icon(Icons.Filled.Notifications, contentDescription = "التنبيهات", tint = Color.White)
                        }
                        IconButton(onClick = locate) {
                            Icon(Icons.Filled.LocationOn, contentDescription = "تحديد الموقع", tint = p.gold)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.20f)).padding(16.dp),
                    ) {
                        Column {
                            Text("الصلاة القادمة", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                            if (next != null) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(next.name, color = p.gold, fontWeight = FontWeight.Bold, fontSize = 36.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        formatTimeAr(next.time),
                                        color = Color.White, fontSize = 30.sp,
                                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(remainText, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            } else {
                                Text("جارٍ التحميل…", color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box {
                        Text(
                            "طريقة الحساب: ${methods.firstOrNull { it.id == methodId }?.nameAr ?: methods.firstOrNull { it.id == methodId }?.name ?: methodId}",
                            color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.12f))
                                .clickable { methodOpen = true }.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                        DropdownMenu(expanded = methodOpen, onDismissRequest = { methodOpen = false }) {
                            methods.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.nameAr ?: m.name) },
                                    onClick = { methodId = m.id; methodOpen = false },
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            // مشغّل الأذان
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = p.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("مشغّل الأذان", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground)
                        Spacer(Modifier.weight(1f))
                        Text(
                            if (showAdhanSettings) "إخفاء الإعدادات" else "الإعدادات",
                            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.primary,
                            modifier = Modifier.clickable { showAdhanSettings = !showAdhanSettings },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Box {
                        Text(
                            adhan.name, fontSize = 13.sp, color = p.foreground,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(p.surfaceMuted).border(1.dp, p.border, RoundedCornerShape(12.dp))
                                .clickable { adhanOpen = true }.padding(13.dp),
                        )
                        DropdownMenu(expanded = adhanOpen, onDismissRequest = { adhanOpen = false }) {
                            ADHAN_OPTIONS.forEach { a ->
                                DropdownMenuItem(text = { Text(a.name) }, onClick = { adhan = a; adhanOpen = false })
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.primary)
                            .clickable {
                                if (playingAdhan) {
                                    AudioPlayer.stop(); playingAdhan = false
                                } else {
                                    playingAdhan = true
                                    AudioPlayer.play(adhan.url) { playingAdhan = false }
                                }
                            }
                            .padding(vertical = 13.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (playingAdhan) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null, tint = p.onPrimary, modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (playingAdhan) "إيقاف الأذان" else "تشغيل الأذان", color = p.onPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    if (showAdhanSettings) {
                        Spacer(Modifier.height(10.dp))
                        listOf("fajr" to "الفجر", "dhuhr" to "الظهر", "asr" to "العصر", "maghrib" to "المغرب", "isha" to "العشاء").forEach { (key, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                Text(label, fontSize = 13.sp, color = p.foreground, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = adhanToggles[key] == true,
                                    onCheckedChange = { adhanToggles = adhanToggles + (key to it) },
                                    colors = SwitchDefaults.colors(checkedTrackColor = p.primary, checkedThumbColor = p.gold),
                                )
                            }
                        }
                        Text(
                            "تنبيه: جدولة تنبيهات الأذان في الخلفية تُستكمل في المرحلة الثانية.",
                            fontSize = 11.sp, color = p.mutedText,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            // اختصاران
            Row {
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.weight(1f).clickable { onOpenQibla() },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Icon(Icons.Filled.Explore, contentDescription = null, tint = p.gold, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("بوصلة القبلة", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        Text("اتجاه مكة المكرمة", fontSize = 11.sp, color = p.mutedText)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.weight(1f).clickable { onOpenTasbih() },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = p.gold, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("المسبحة الإلكترونية", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        Text("عداد الأذكار", fontSize = 11.sp, color = p.mutedText)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("أوقات الصلاة", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.foreground)
            Spacer(Modifier.height(10.dp))
        }
        when {
            times == null && error == null -> item { LoadingBox() }
            error != null -> item { ErrorBox(error!!) { reloadKey++ } }
            else -> items(entries.size) { idx ->
                val e = entries[idx]
                val isNext = next?.key == e.key
                Surface(
                    color = if (isNext && p.dark) p.gold else p.card,
                    shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            e.name, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                            color = if (isNext && p.dark) Color(0xFF0D2321) else p.foreground,
                            modifier = Modifier.weight(1f),
                        )
                        if (isNext) {
                            Text("القادمة", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (p.dark) Color(0xFF0D2321) else p.goldDark)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            formatTimeAr(e.time), fontSize = 15.sp, fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (isNext && p.dark) Color(0xFF0D2321) else p.primary,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}

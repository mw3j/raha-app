package com.raha.islamic.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raha.islamic.data.ADHKAR_EVENING
import com.raha.islamic.data.ADHKAR_MORNING
import com.raha.islamic.data.ADHKAR_SLEEP
import com.raha.islamic.data.DHIKR_OPTIONS
import com.raha.islamic.data.Store
import com.raha.islamic.data.Thikr
import com.raha.islamic.data.toArabicDigits
import com.raha.islamic.data.todayKey
import com.raha.islamic.ui.Amiri
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.PrimaryButton

private data class AdhkarSection(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val gradient: List<Color>,
    val data: List<Thikr>,
)

@Composable
fun AdhkarScreen(store: Store, onBack: () -> Unit, onOpenTasbih: () -> Unit) {
    val p = LocalRahaPalette.current
    val day = remember { todayKey() }
    val sections = remember {
        listOf(
            AdhkarSection("morning", "أذكار الصباح", Icons.Filled.WbSunny, listOf(Color(0xFFF59E0B), Color(0xFFFDE047)), ADHKAR_MORNING),
            AdhkarSection("evening", "أذكار المساء", Icons.Filled.DarkMode, listOf(Color(0xFF6366F1), Color(0xFFA78BFA)), ADHKAR_EVENING),
            AdhkarSection("sleep", "أذكار النوم", Icons.Filled.Hotel, listOf(Color(0xFF475569), Color(0xFF64748B)), ADHKAR_SLEEP),
        )
    }
    var current by remember { mutableStateOf(sections[0]) }
    var doneMap by remember {
        mutableStateOf(sections.associate { it.id to store.adhkarDone(it.id, day) })
    }
    val totalAll = sections.sumOf { it.data.size }
    val doneAll = doneMap.values.sumOf { it.size }

    fun toggle(section: AdhkarSection, thikr: Thikr) {
        val currentSet = doneMap[section.id].orEmpty()
        val next = if (currentSet.contains(thikr.id)) currentSet - thikr.id else currentSet + thikr.id
        store.setAdhkarDone(section.id, day, next)
        doneMap = doneMap + (section.id to next)
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = p.foreground)
                }
                Text("الأذكار", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = p.foreground)
            }
            // بطاقة التقدّم
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(20.dp),
            ) {
                Column {
                    Text("تقدّم اليوم", color = Color(0xFFFDE68A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${doneAll.toArabicDigits()} / ${totalAll.toArabicDigits()} ذكر",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.20f)),
                    ) {
                        val frac = if (totalAll == 0) 0f else doneAll.toFloat() / totalAll
                        Box(
                            Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).height(8.dp)
                                .clip(RoundedCornerShape(50)).background(Color.White),
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            // تبويبات الأقسام
            Row {
                sections.forEach { s ->
                    val selected = current.id == s.id
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) Brush.linearGradient(s.gradient)
                                else Brush.linearGradient(listOf(p.surfaceMuted, p.surfaceMuted)),
                            )
                            .clickable { current = s }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(s.icon, contentDescription = null, tint = if (selected) Color.White else p.mutedText, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                s.label, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else p.foreground,
                            )
                        }
                    }
                    if (s != sections.last()) Spacer(Modifier.width(8.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row {
                PrimaryButton("إعادة تعيين", Modifier.height(42.dp)) {
                    store.setAdhkarDone(current.id, day, emptySet())
                    doneMap = doneMap + (current.id to emptySet())
                }
                Spacer(Modifier.width(10.dp))
                PrimaryButton("المسبحة", Modifier.height(42.dp)) { onOpenTasbih() }
            }
            Spacer(Modifier.height(14.dp))
        }
        items(current.data, key = { it.id }) { thikr ->
            val isDone = doneMap[current.id].orEmpty().contains(thikr.id)
            Surface(
                color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        thikr.arabic, fontFamily = Amiri, fontSize = 24.sp, lineHeight = 53.sp,
                        color = p.foreground,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = p.gold.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                            Text(
                                "${thikr.repeat.toArabicDigits()}×",
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.goldDark,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(thikr.source, fontSize = 11.sp, color = p.mutedText)
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(if (isDone) p.primary else p.surfaceMuted)
                                .border(1.dp, if (isDone) p.primary else p.border, CircleShape)
                                .clickable { toggle(current, thikr) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isDone) {
                                Icon(Icons.Filled.Check, contentDescription = "تم", tint = p.onPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (isDone) {
                        Spacer(Modifier.height(8.dp))
                        Text("أحسنت!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.primary)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}

@Composable
fun TasbihScreen(store: Store, onBack: () -> Unit) {
    val p = LocalRahaPalette.current
    val context = LocalContext.current
    var selected by remember { mutableStateOf(DHIKR_OPTIONS[0]) }
    var pickerOpen by remember { mutableStateOf(false) }
    var count by remember { mutableStateOf(store.tasbihCount(DHIKR_OPTIONS[0].text)) }
    var rounds by remember { mutableStateOf(store.tasbihRounds(DHIKR_OPTIONS[0].text)) }
    var total by remember { mutableStateOf(store.tasbihTotal()) }

    fun vibrate() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION") v.vibrate(30)
                }
            }
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(p.surfaceMuted)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = p.foreground, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text("المسبحة الإلكترونية", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.foreground)
            }
            Spacer(Modifier.height(16.dp))
            // بطاقة اختيار الذكر
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(selected.text, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.foreground)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            Text(
                                "تغيير الذكر", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.onPrimary,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(p.primary)
                                    .clickable { pickerOpen = true }.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                            DropdownMenu(expanded = pickerOpen, onDismissRequest = { pickerOpen = false }) {
                                DHIKR_OPTIONS.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text("${opt.text} — الهدف: ${opt.target.toArabicDigits()}") },
                                        onClick = {
                                            selected = opt
                                            count = store.tasbihCount(opt.text)
                                            rounds = store.tasbihRounds(opt.text)
                                            pickerOpen = false
                                        },
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("الهدف: ${selected.target.toArabicDigits()}", fontSize = 12.sp, color = p.mutedText)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            // حلقة التقدّم
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(260.dp),
                    color = p.surfaceMuted, strokeWidth = 12.dp,
                )
                CircularProgressIndicator(
                    progress = { if (selected.target == 0) 0f else (count.toFloat() / selected.target).coerceIn(0f, 1f) },
                    modifier = Modifier.size(260.dp),
                    color = p.primary, strokeWidth = 12.dp,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(count.toArabicDigits(), fontWeight = FontWeight.Bold, fontSize = 60.sp, color = p.foreground)
                    Text("من ${selected.target.toArabicDigits()}", fontSize = 13.sp, color = p.mutedText)
                    if (rounds > 0) {
                        Spacer(Modifier.height(6.dp))
                        Surface(color = p.gold.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                            Text("${rounds.toArabicDigits()} جولة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.goldDark, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                if (count == 0) "ابدأ التسبيح" else "${(selected.target - count).coerceAtLeast(0).toArabicDigits()} متبقٍ",
                fontSize = 13.sp, color = p.mutedText,
            )
            Spacer(Modifier.height(14.dp))
            // زر التسبيح الكبير
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(p.primary)
                    .clickable {
                        vibrate()
                        var newCount = count + 1
                        var newRounds = rounds
                        if (newCount >= selected.target) {
                            newRounds += 1
                            newCount = 0
                            store.setTasbihRounds(selected.text, newRounds)
                        }
                        count = newCount
                        rounds = newRounds
                        store.setTasbihCount(selected.text, newCount)
                        store.addTasbihTotal()
                        total = store.tasbihTotal()
                    }
                    .padding(vertical = 26.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(selected.text, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = p.onPrimary)
            }
            Spacer(Modifier.height(16.dp))
            // إحصاءات
            Row(Modifier.fillMaxWidth()) {
                Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(total.toArabicDigits(), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.primary)
                        Text("إجمالي", fontSize = 11.sp, color = p.mutedText)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(rounds.toArabicDigits(), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.goldDark)
                        Text("جولات مكتملة", fontSize = 11.sp, color = p.mutedText)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.weight(1f).clickable {
                        count = 0
                        store.setTasbihCount(selected.text, 0)
                    },
                ) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Refresh, contentDescription = "إعادة", tint = p.foreground, modifier = Modifier.size(18.dp))
                        Text("إعادة", fontSize = 11.sp, color = p.mutedText, textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
    }
}

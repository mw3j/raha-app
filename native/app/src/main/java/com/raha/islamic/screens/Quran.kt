package com.raha.islamic.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raha.islamic.data.Api
import com.raha.islamic.data.RECITERS
import com.raha.islamic.data.Store
import com.raha.islamic.data.SurahInfo
import com.raha.islamic.data.Verse
import com.raha.islamic.data.toArabicDigits
import com.raha.islamic.data.verseAudioUrl
import com.raha.islamic.ui.Amiri
import com.raha.islamic.ui.AudioPlayer
import com.raha.islamic.ui.ErrorBox
import com.raha.islamic.ui.LoadingBox
import com.raha.islamic.ui.LocalRahaPalette
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun QuranScreen(api: Api, onOpenSurah: (Int) -> Unit) {
    val p = LocalRahaPalette.current
    var surahs by remember { mutableStateOf<List<SurahInfo>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(reloadKey) {
        runCatching { api.getSurahs() }
            .onSuccess { surahs = it }
            .onFailure { error = it.message ?: "تعذّر تحميل فهرس السور" }
    }
    val shown = surahs.orEmpty().filter {
        search.isBlank() || it.name.contains(search) || it.englishName.contains(search, true) ||
            it.number.toString() == search.trim()
    }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            // ترويسة القرآن — تدرّج أساسي بحواف سفلية دائرية كبيرة كما في العميل
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd)))
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("القرآن الكريم", fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("اقرأ وارتقِ، فإن منزلتك عند آخر آية تقرأها", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("ابحث عن سورة...", color = Color(0xFF6B7280), fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF6B7280)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.White.copy(alpha = 0.95f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.95f),
                            focusedTextColor = Color(0xFF1F2937), unfocusedTextColor = Color(0xFF1F2937),
                        ),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Book, contentDescription = null, tint = p.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("الفهرس", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.foreground)
                Spacer(Modifier.weight(1f))
                Surface(color = p.primary.copy(alpha = 0.10f), shape = RoundedCornerShape(50)) {
                    Text("${(surahs?.size ?: 0).toArabicDigits()} سورة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        when {
            surahs == null && error == null -> item { LoadingBox() }
            error != null -> item { Box(Modifier.padding(horizontal = 16.dp)) { ErrorBox(error!!) { error = null; surahs = null; reloadKey++ } } }
            else -> items(shown, key = { it.number }) { s ->
                Box(Modifier.padding(horizontal = 16.dp)) {
                    Surface(
                        color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(s.number) },
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                                    .background(p.surfaceMuted)
                                    .border(1.dp, if (p.dark) p.gold else p.border, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(s.number.toArabicDigits(), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.foreground)
                                Text(
                                    "${s.englishName} • ${if (s.revelationType.equals("Meccan", true)) "مكية" else "مدنية"}",
                                    fontSize = 11.sp, color = p.mutedText,
                                )
                            }
                            Surface(color = p.primary.copy(alpha = 0.10f), shape = RoundedCornerShape(50)) {
                                Text("${s.numberOfAyahs.toArabicDigits()} آية", fontSize = 11.sp, color = p.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}

@Composable
fun SurahScreen(api: Api, store: Store, number: Int, onBack: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var info by remember(number) { mutableStateOf<SurahInfo?>(null) }
    var verses by remember(number) { mutableStateOf<List<Verse>?>(null) }
    var error by remember(number) { mutableStateOf<String?>(null) }
    var reciter by remember { mutableStateOf(RECITERS[0]) }
    var reciterOpen by remember { mutableStateOf(false) }
    var playingVerse by remember { mutableStateOf<Int?>(null) }
    var tafsirByVerse by remember(number) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var tafsirOpen by remember(number) { mutableStateOf<Int?>(null) }
    var reloadKey by remember(number) { mutableStateOf(0) }

    DisposableEffect(Unit) { onDispose { AudioPlayer.stop() } }

    LaunchedEffect(number, reloadKey) {
        runCatching { api.getSurah(number) }
            .onSuccess { (inf, vs) ->
                info = inf
                verses = vs
                if (store.token != null && vs.isNotEmpty()) {
                    scope.launch { api.saveReadingProgress(number, vs.first().numberInSurah) }
                }
            }
            .onFailure { error = it.message ?: "تعذّر تحميل السورة" }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = p.foreground)
            }
            Text(info?.name ?: "سورة ${number.toArabicDigits()}", fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = p.foreground)
            Spacer(Modifier.weight(1f))
            Box {
                Text(
                    reciter.second, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.primary,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(p.surfaceMuted)
                        .clickable { reciterOpen = true }.padding(horizontal = 12.dp, vertical = 8.dp),
                )
                DropdownMenu(expanded = reciterOpen, onDismissRequest = { reciterOpen = false }) {
                    RECITERS.forEach { r ->
                        DropdownMenuItem(text = { Text(r.second) }, onClick = { reciter = r; reciterOpen = false })
                    }
                }
            }
        }
        when {
            verses == null && error == null -> LoadingBox()
            error != null -> Box(Modifier.padding(16.dp)) { ErrorBox(error!!) { error = null; verses = null; reloadKey++ } }
            else -> LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                if (number != 1 && number != 9) {
                    item {
                        Text(
                            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontFamily = Amiri, fontSize = 26.sp, color = p.foreground,
                            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        )
                    }
                }
                items(verses.orEmpty(), key = { it.numberInSurah }) { v ->
                    Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = p.gold.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                    Text(v.numberInSurah.toArabicDigits(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.goldDark, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(
                                    onClick = {
                                        if (playingVerse == v.numberInSurah) {
                                            AudioPlayer.stop(); playingVerse = null
                                        } else {
                                            playingVerse = v.numberInSurah
                                            AudioPlayer.play(verseAudioUrl(reciter.first, v.number)) { playingVerse = null }
                                        }
                                    },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        if (playingVerse == v.numberInSurah) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "استماع", tint = p.primary, modifier = Modifier.size(20.dp),
                                    )
                                }
                                Text(
                                    if (tafsirOpen == v.numberInSurah) "إخفاء التفسير" else "التفسير",
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.primary,
                                    modifier = Modifier.clickable {
                                        if (tafsirOpen == v.numberInSurah) {
                                            tafsirOpen = null
                                        } else {
                                            tafsirOpen = v.numberInSurah
                                            if (!tafsirByVerse.containsKey(v.numberInSurah)) {
                                                scope.launch {
                                                    runCatching {
                                                        val txt = api.fetchText("https://api.alquran.cloud/v1/surah/$number/ar.muyassar")
                                                        val data = JSONObject(txt).optJSONObject("data")
                                                        val ayahs = data?.optJSONArray("ayahs")
                                                        val map = mutableMapOf<Int, String>()
                                                        if (ayahs != null) {
                                                            for (i in 0 until ayahs.length()) {
                                                                val a = ayahs.getJSONObject(i)
                                                                map[a.optInt("numberInSurah")] = a.optString("text")
                                                            }
                                                        }
                                                        tafsirByVerse = map
                                                    }
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(v.text, fontFamily = Amiri, fontSize = 24.sp, lineHeight = 53.sp, color = p.foreground)
                            v.translation?.let {
                                Spacer(Modifier.height(8.dp))
                                Text(it, fontSize = 12.sp, color = p.mutedText, lineHeight = 19.sp)
                            }
                            if (tafsirOpen == v.numberInSurah) {
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                        .background(p.surfaceMuted).padding(12.dp),
                                ) {
                                    Text(
                                        tafsirByVerse[v.numberInSurah] ?: "جارٍ تحميل التفسير الميسّر…",
                                        fontSize = 13.sp, color = p.foreground, lineHeight = 21.sp,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                item { Spacer(Modifier.height(30.dp)) }
            }
        }
    }
}

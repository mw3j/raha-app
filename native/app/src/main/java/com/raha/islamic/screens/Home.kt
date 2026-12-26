package com.raha.islamic.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raha.islamic.R
import com.raha.islamic.data.Api
import com.raha.islamic.data.Post
import com.raha.islamic.data.Store
import com.raha.islamic.data.arabicDateLine
import com.raha.islamic.data.dailyVerse
import com.raha.islamic.data.greetingForHour
import com.raha.islamic.data.toPostList
import com.raha.islamic.ui.Amiri
import com.raha.islamic.ui.CreatePostSheet
import com.raha.islamic.ui.ErrorBox
import com.raha.islamic.ui.LoadingBox
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.PostCard
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun HomeScreen(api: Api, store: Store, onNeedLogin: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var posts by remember { mutableStateOf<List<Post>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(reloadKey) {
        runCatching { api.getPosts(1, 20) }
            .onSuccess { res -> posts = (res.optJSONArray("posts")?.let { arr ->
                (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
            } ?: emptyList()).map { it.toPostCompat() } }
            .onFailure { error = it.message ?: "تعذّر تحميل المنشورات" }
    }

    val shown = posts.orEmpty().filter {
        search.isBlank() || it.title.contains(search, true) || it.content.contains(search, true)
    }
    val (greeting, greetingSub) = greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    val verse = dailyVerse()
    val user = store.user

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            item {
                Spacer(Modifier.height(4.dp))
                // بطاقة الترحيب (hero) — نفس تصميم العميل الحالي
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd)))
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(R.drawable.raha_icon),
                            contentDescription = "راحة",
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(arabicDateLine(), color = Color(0xFFFDE68A), fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (user != null) "$greeting، ${user.name}" else greeting,
                                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                            )
                            Text(greetingSub, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                        }
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.NightsStay, contentDescription = null, tint = p.gold, modifier = Modifier.size(24.dp))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                // آية اليوم
                Surface(
                    color = Color(0xFFFFFBEB), shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("آية اليوم", color = Color(0xFFB45309), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            verse.arabic, fontFamily = Amiri, fontSize = 24.sp, lineHeight = 48.sp,
                            color = Color(0xFF1F2937),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Text(verse.surah, fontSize = 11.sp, color = Color(0xFFD97706), fontWeight = FontWeight.Medium)
                            Spacer(Modifier.weight(1f))
                            Text(verse.meaning, fontSize = 11.sp, color = Color(0xFF6B7280))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("ابحث عن المنشورات...", color = p.mutedText, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.mutedText) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = p.border, unfocusedBorderColor = p.border,
                        focusedContainerColor = p.surfaceMuted, unfocusedContainerColor = p.surfaceMuted,
                        focusedTextColor = p.foreground, unfocusedTextColor = p.foreground,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
                    Text("المجتمع الإسلامي — للمحتوى الديني فقط", fontSize = 11.sp, color = p.mutedText)
                }
                if (notice.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(notice, fontSize = 12.sp, color = p.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
            }
            when {
                posts == null && error == null -> item { LoadingBox() }
                error != null -> item { ErrorBox(error!!) { error = null; posts = null; reloadKey++ } }
                shown.isEmpty() -> item {
                    Text("لا توجد منشورات مطابقة.", color = p.mutedText, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                }
                else -> items(shown, key = { it.id }) { post ->
                    PostCard(api, store, post, community = false, onNeedLogin = onNeedLogin)
                    Spacer(Modifier.height(14.dp))
                }
            }
            item { Spacer(Modifier.height(90.dp)) }
        }
        FloatingActionButton(
            onClick = { if (store.token == null) onNeedLogin() else showCreate = true },
            containerColor = p.primary, contentColor = p.onPrimary,
            shape = RoundedCornerShape(50),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 16.dp).size(56.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "منشور جديد")
        }
    }
    if (showCreate) {
        CreatePostSheet(
            api = api,
            title = "منشور جديد",
            categories = listOf("إسلامي", "عام", "القرآن", "الأذكار", "دعاء", "حديث", "سيرة", "فقه", "تفسير", "تجربة شخصية", "سؤال"),
            onClose = { showCreate = false },
            onCreated = {
                notice = "تم إرسال المنشور. قد يخضع للمراجعة قبل ظهوره."
                reloadKey++
                scope.launch { }
            },
        )
    }
}

private fun org.json.JSONObject.toPostCompat(): Post = com.raha.islamic.data.Post(
    id = optString("id"),
    title = optString("title"),
    content = optString("content"),
    category = optString("category"),
    source = optString("source").ifBlank { null },
    imageUrl = optString("imageUrl").ifBlank { null },
    authorId = optString("authorId"),
    authorName = optString("authorName"),
    authorUsername = optString("authorUsername").ifBlank { null },
    authorAvatar = optString("authorAvatar").ifBlank { null },
    likesCount = optInt("likesCount"),
    sharesCount = optInt("sharesCount"),
    savesCount = optInt("savesCount"),
    commentsCount = optInt("commentsCount"),
    viewerLiked = optBoolean("viewerLiked"),
    viewerSaved = optBoolean("viewerSaved"),
    moderationStatus = optString("moderationStatus").ifBlank { null },
    createdAt = optString("createdAt"),
)

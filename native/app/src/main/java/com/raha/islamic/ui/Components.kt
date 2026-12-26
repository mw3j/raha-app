package com.raha.islamic.ui

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.raha.islamic.data.Api
import com.raha.islamic.data.Comment
import com.raha.islamic.data.Post
import com.raha.islamic.data.Store
import com.raha.islamic.data.relativeDateAr
import com.raha.islamic.data.toArabicDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

// ---------------- صورة شبكية خفيفة (بديل مكتبات الصور) ----------------

private val imageCache = mutableStateMapOf<String, android.graphics.Bitmap>()

@Composable
fun NetworkImage(url: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    if (url.isNullOrBlank()) return
    var bitmap by remember(url) { mutableStateOf(imageCache[url]) }
    LaunchedEffect(url) {
        if (bitmap == null) {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.connectTimeout = 15_000
                    conn.readTimeout = 20_000
                    conn.inputStream.use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            }
            if (loaded != null) {
                imageCache[url] = loaded
                bitmap = loaded
            }
        }
    }
    bitmap?.let {
        Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = modifier, contentScale = contentScale)
    }
}

// ---------------- مشغّل صوت بسيط ----------------

object AudioPlayer {
    private var player: MediaPlayer? = null
    var currentUrl: String? = null
        private set

    fun play(url: String, onEnd: () -> Unit = {}) {
        stop()
        val mp = MediaPlayer()
        player = mp
        currentUrl = url
        runCatching {
            mp.setDataSource(url)
            mp.setOnCompletionListener { stop(); onEnd() }
            mp.setOnErrorListener { _, _, _ -> stop(); onEnd(); true }
            mp.prepareAsync()
            mp.setOnPreparedListener { it.start() }
        }
    }

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        currentUrl = null
    }

    fun isPlaying(url: String): Boolean = currentUrl == url && (player?.isPlaying == true)
}

// ---------------- عناصر مشتركة ----------------

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = LocalRahaPalette.current.gold)
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    val p = LocalRahaPalette.current
    Column(
        Modifier.fillMaxWidth().padding(16.dp)
            .clip(RoundedCornerShape(16.dp)).background(p.card)
            .border(1.dp, p.border, RoundedCornerShape(16.dp)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, color = Color(0xFFB3261E), fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = p.primary, contentColor = p.onPrimary),
            shape = RoundedCornerShape(12.dp),
        ) { Text("إعادة المحاولة") }
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalRahaPalette.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = p.primary, contentColor = p.onPrimary),
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
}

@Composable
fun RahaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = 1,
) {
    val p = LocalRahaPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = p.mutedText, fontSize = 13.sp) },
        modifier = modifier,
        singleLine = singleLine,
        maxLines = maxLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = p.primary,
            unfocusedBorderColor = p.border,
            focusedContainerColor = p.card,
            unfocusedContainerColor = p.card,
            focusedTextColor = p.foreground,
            unfocusedTextColor = p.foreground,
        ),
    )
}

@Composable
fun AvatarInitial(name: String, size: Int = 36) {
    val p = LocalRahaPalette.current
    Box(
        Modifier.size(size.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(p.primary.copy(alpha = 0.15f), p.gold.copy(alpha = 0.30f)))),
        contentAlignment = Alignment.Center,
    ) {
        Text(name.firstOrNull()?.toString() ?: "ر", color = p.primary, fontWeight = FontWeight.Bold, fontSize = (size * 0.42).sp)
    }
}

@Composable
fun CategoryChip(text: String) {
    val p = LocalRahaPalette.current
    Surface(color = p.gold.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
        Text(text, color = p.goldDark, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
    }
}

// ---------------- بطاقة منشور (الرئيسية/المجتمع) ----------------

@Composable
fun PostCard(
    api: Api,
    store: Store,
    post: Post,
    community: Boolean,
    onNeedLogin: () -> Unit,
) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var liked by remember(post.id) { mutableStateOf(post.viewerLiked) }
    var saved by remember(post.id) { mutableStateOf(post.viewerSaved || store.deviceSavedIds().contains(post.id)) }
    var likes by remember(post.id) { mutableStateOf(post.likesCount) }
    var saves by remember(post.id) { mutableStateOf(post.savesCount) }
    var shares by remember(post.id) { mutableStateOf(post.sharesCount) }
    var showComments by remember(post.id) { mutableStateOf(false) }

    Surface(
        color = p.card,
        shape = RoundedCornerShape(if (community) 24.dp else 16.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            post.imageUrl?.let { img ->
                NetworkImage(img, Modifier.fillMaxWidth().height(240.dp))
            }
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!post.authorAvatar.isNullOrBlank()) {
                        NetworkImage(post.authorAvatar, Modifier.size(36.dp).clip(CircleShape))
                    } else {
                        AvatarInitial(post.authorName, 36)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                        Text(relativeDateAr(post.createdAt), fontSize = 11.sp, color = p.mutedText)
                    }
                    CategoryChip(post.category)
                }
                if (post.moderationStatus != null && post.moderationStatus != "approved" && post.moderationStatus != "published") {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        when (post.moderationStatus) {
                            "pending" -> "قيد المراجعة"
                            "draft" -> "مسودة"
                            "needs_changes" -> "يتطلب تعديلات"
                            "rejected" -> "مرفوض"
                            "hidden" -> "مخفي"
                            "archived" -> "مؤرشف"
                            else -> post.moderationStatus
                        },
                        fontSize = 11.sp, color = p.goldDark, fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(post.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.foreground)
                Spacer(Modifier.height(4.dp))
                Text(
                    post.content, fontSize = 13.sp, color = p.mutedText, lineHeight = 20.sp,
                    maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
                post.source?.let {
                    Spacer(Modifier.height(6.dp))
                    Row {
                        Box(Modifier.width(2.dp).height(16.dp).background(p.gold))
                        Spacer(Modifier.width(6.dp))
                        Text(it, fontSize = 11.sp, color = p.mutedText)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().border(0.dp, Color.Transparent),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        Modifier.clickable {
                            if (store.token == null && community) { onNeedLogin(); return@clickable }
                            val newState = !liked
                            liked = newState
                            likes += if (newState) 1 else -1
                            scope.launch {
                                runCatching {
                                    if (community) api.communityInteraction(post.id, "like", newState)
                                    else api.likePost(post.id, if (newState) "like" else "unlike")
                                }
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "إعجاب",
                            tint = if (liked) Color(0xFFE0245E) else p.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(likes.toArabicDigits(), fontSize = 12.sp, color = p.mutedText)
                    }
                    Row(
                        Modifier.clickable { showComments = !showComments },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "تعليقات", tint = p.mutedText, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(post.commentsCount.toArabicDigits(), fontSize = 12.sp, color = p.mutedText)
                    }
                    Row(
                        Modifier.clickable {
                            shares += 1
                            scope.launch { runCatching { api.sharePost(post.id) } }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة", tint = p.mutedText, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(shares.toArabicDigits(), fontSize = 12.sp, color = p.mutedText)
                    }
                    Row(
                        Modifier.clickable {
                            val newState = !saved
                            saved = newState
                            saves += if (newState) 1 else -1
                            scope.launch {
                                runCatching {
                                    if (community) api.communityInteraction(post.id, "save", newState)
                                    else api.savePost(post.id)
                                }
                                val ids = store.deviceSavedIds().toMutableSet()
                                if (newState) ids.add(post.id) else ids.remove(post.id)
                                store.setDeviceSavedIds(ids)
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "حفظ",
                            tint = if (saved) Color(0xFFD97706) else p.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(saves.toArabicDigits(), fontSize = 12.sp, color = p.mutedText)
                    }
                }
                if (showComments) {
                    CommentsSection(api, store, post.id, onNeedLogin)
                }
            }
        }
    }
}

@Composable
fun CommentsSection(api: Api, store: Store, postId: String, onNeedLogin: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var comments by remember(postId) { mutableStateOf<List<Comment>?>(null) }
    var total by remember(postId) { mutableStateOf(0) }
    var loadingMore by remember(postId) { mutableStateOf(false) }
    var draft by remember(postId) { mutableStateOf("") }
    var error by remember(postId) { mutableStateOf<String?>(null) }

    fun load(offset: Int) {
        scope.launch {
            runCatching { api.getComments(postId, 20, offset) }
                .onSuccess { res ->
                    val arr = res.optJSONArray("comments") ?: JSONArray()
                    val list = (0 until arr.length()).map { arr.getJSONObject(it).let { o ->
                        Comment(
                            id = o.optString("id"), content = o.optString("content"),
                            userId = o.optString("userId"), userName = o.optString("userName"),
                            userAvatar = o.optString("userAvatar").ifBlank { null },
                            createdAt = o.optString("createdAt"),
                        )
                    } }
                    total = res.optInt("total")
                    comments = if (offset == 0) list else (comments ?: emptyList()) + list
                }
                .onFailure { error = it.message }
            loadingMore = false
        }
    }
    LaunchedEffect(postId) { load(0) }

    Column(Modifier.padding(top = 12.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.border))
        Spacer(Modifier.height(10.dp))
        when {
            comments == null && error == null -> LoadingBox()
            error != null -> Text(error!!, color = Color(0xFFB3261E), fontSize = 12.sp)
            else -> {
                comments.orEmpty().forEach { c ->
                    Row(Modifier.padding(vertical = 5.dp)) {
                        if (!c.userAvatar.isNullOrBlank()) {
                            NetworkImage(c.userAvatar, Modifier.size(30.dp).clip(CircleShape))
                        } else {
                            AvatarInitial(c.userName, 30)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .background(p.surfaceMuted.copy(alpha = 0.5f)).padding(10.dp),
                        ) {
                            Row {
                                Text(c.userName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground)
                                Spacer(Modifier.width(6.dp))
                                Text(relativeDateAr(c.createdAt), fontSize = 10.sp, color = p.mutedText)
                            }
                            Text(c.content, fontSize = 13.sp, color = p.foreground, lineHeight = 19.sp)
                        }
                    }
                }
                if ((comments?.size ?: 0) < total) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            if (loadingMore) "جارٍ التحميل…" else "تحميل المزيد",
                            color = p.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(p.surfaceMuted)
                                .clickable { loadingMore = true; load(comments?.size ?: 0) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (store.token != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RahaTextField(
                            value = draft, onValueChange = { if (it.length <= 1000) draft = it },
                            placeholder = "أضف تعليقاً إسلامياً...",
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (draft.isBlank()) return@IconButton
                                val text = draft.trim()
                                draft = ""
                                scope.launch {
                                    runCatching { api.addComment(postId, text) }
                                        .onSuccess { load(0) }
                                        .onFailure { error = it.message }
                                }
                            },
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(p.primary),
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "إرسال", tint = p.onPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    Text(
                        "سجّل دخولك للتعليق",
                        color = p.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                        modifier = Modifier.clickable { onNeedLogin() },
                    )
                }
            }
        }
    }
}

// ---------------- ورقة إنشاء منشور ----------------

@Composable
fun CreatePostSheet(
    api: Api,
    title: String,
    categories: List<String>,
    onClose: () -> Unit,
    onCreated: () -> Unit,
) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var postTitle by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "عام") }
    var source by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var categoryOpen by remember { mutableStateOf(false) }
    val sourceRequired = category in listOf("القرآن", "حديث", "تفسير")

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = p.background, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
        ) {
            LazyColumn(Modifier.padding(20.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.foreground, modifier = Modifier.weight(1f))
                        Text("إغلاق", color = p.mutedText, fontSize = 13.sp, modifier = Modifier.clickable { onClose() })
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "شارك ما تثق بمصدره، واكتب بلغة هادئة تحفظ حرمة الاختلاف.",
                        fontSize = 11.sp, color = Color(0xFF92400E), lineHeight = 17.sp,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFFBEB)).padding(10.dp).fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("العنوان", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Spacer(Modifier.height(6.dp))
                    RahaTextField(postTitle, { if (it.length <= 200) postTitle = it }, "", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text("المجال", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Spacer(Modifier.height(6.dp))
                    Box {
                        Text(
                            category, fontSize = 13.sp, color = p.foreground,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(p.card).border(1.dp, p.border, RoundedCornerShape(12.dp))
                                .clickable { categoryOpen = true }.padding(14.dp),
                        )
                        androidx.compose.material3.DropdownMenu(expanded = categoryOpen, onDismissRequest = { categoryOpen = false }) {
                            categories.forEach { c ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = { category = c; categoryOpen = false },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (sourceRequired) "المصدر أو المرجع *" else "المصدر أو المرجع (اختياري)",
                        fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground,
                    )
                    Spacer(Modifier.height(6.dp))
                    RahaTextField(source, { if (it.length <= 500) source = it }, "اسم الكتاب أو السورة والآية", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text("المحتوى", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Spacer(Modifier.height(6.dp))
                    RahaTextField(content, { if (it.length <= 5000) content = it }, "", Modifier.fillMaxWidth(), singleLine = false, maxLines = 6)
                    Text("${content.length}/5000", fontSize = 10.sp, color = p.mutedText)
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = Color(0xFFB3261E), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        text = if (sending) "جارٍ الإرسال…" else "إرسال للمجتمع",
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sending && postTitle.isNotBlank() && content.isNotBlank(),
                    ) {
                        if (sourceRequired && source.isBlank()) {
                            error = "أضف مصدر الآية أو الحديث قبل الإرسال."
                            return@PrimaryButton
                        }
                        sending = true
                        error = ""
                        scope.launch {
                            runCatching { api.createPost(postTitle.trim(), content.trim(), category, source.trim().ifBlank { null }) }
                                .onSuccess { onCreated(); onClose() }
                                .onFailure { error = it.message ?: "تعذّر إرسال المحتوى للمراجعة." }
                            sending = false
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "إرفاق الصور غير مفعّل في هذه المرحلة من التطبيق الأصلي.",
                        fontSize = 11.sp, color = p.mutedText,
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

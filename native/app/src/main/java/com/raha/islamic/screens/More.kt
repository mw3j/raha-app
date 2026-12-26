package com.raha.islamic.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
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
import androidx.compose.ui.window.Dialog
import com.raha.islamic.R
import com.raha.islamic.data.Api
import com.raha.islamic.data.AppSettings
import com.raha.islamic.data.LIBRARY_SECTIONS
import com.raha.islamic.data.LibrarySection
import com.raha.islamic.data.NotificationItem
import com.raha.islamic.data.Post
import com.raha.islamic.data.Store
import com.raha.islamic.data.relativeDateAr
import com.raha.islamic.data.toArabicDigits
import com.raha.islamic.data.toPost
import com.raha.islamic.ui.Amiri
import com.raha.islamic.ui.ErrorBox
import com.raha.islamic.ui.LoadingBox
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.PostCard
import com.raha.islamic.ui.PrimaryButton
import com.raha.islamic.ui.RahaTextField
import com.raha.islamic.ui.THEME_DEFS
import kotlinx.coroutines.launch
import org.json.JSONObject

// ---------------- الإعدادات ----------------

private val CUSTOM_COLOR_CHOICES = listOf(
    0xFF0D2321, 0xFF285B43, 0xFF1768D2, 0xFF7042BD, 0xFFB73559,
    0xFFC34A24, 0xFF087F8C, 0xFF475569, 0xFFD4A373, 0xFFD0A94F,
    0xFFF08B9E, 0xFFED9A37, 0xFF59B8AA, 0xFF38A9CF,
)

@Composable
fun SettingsScreen(
    api: Api,
    store: Store,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSupport: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var notice by remember { mutableStateOf("") }
    var showDelete by remember { mutableStateOf(false) }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("راحة · تفضيلاتك", color = p.gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("الإعدادات", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                        Text("مساحة تناسب قراءتك واحتياجاتك اليومية.", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                    }
                    Box(
                        Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                            .border(1.dp, p.gold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = p.gold, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (notice.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(notice, fontSize = 12.sp, color = p.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(18.dp))
            Text("هوية راحة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(p.gold.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = p.goldDark, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("ألوان وثيمات التطبيق", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                            Text("اختر ألوانًا مختلفة أو خصص لونين؛ ستتغير ألوان الواجهة على مستوى التطبيق كله", fontSize = 11.sp, color = p.mutedText, lineHeight = 17.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    // شبكة الثيمات (٢×…)
                    val rows = THEME_DEFS.chunked(2)
                    rows.forEach { rowThemes ->
                        Row {
                            rowThemes.forEach { theme ->
                                val selectedTheme = settings.themeId == theme.id
                                Column(
                                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                        .background(if (selectedTheme) p.primary.copy(alpha = 0.05f) else p.card)
                                        .border(1.dp, if (selectedTheme) p.primary else p.border, RoundedCornerShape(16.dp))
                                        .clickable {
                                            onSettingsChange(settings.copy(themeId = theme.id))
                                            notice = "تم اختيار مظهر ${theme.nameAr}."
                                        }
                                        .padding(12.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.width(48.dp).height(28.dp).clip(RoundedCornerShape(50))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(theme.primary), Color(theme.primary), Color(theme.gold), Color(0xFFF8F7F1)),
                                                    ),
                                                )
                                                .border(1.dp, p.border, RoundedCornerShape(50)),
                                        )
                                        Spacer(Modifier.weight(1f))
                                        if (selectedTheme) {
                                            Box(Modifier.size(20.dp).clip(CircleShape).background(p.primary), contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = p.onPrimary, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(theme.nameAr, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground)
                                    Text(theme.swatch, fontSize = 10.sp, color = p.mutedText)
                                }
                                if (theme != rowThemes.last()) Spacer(Modifier.width(8.dp))
                            }
                            if (rowThemes.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    // ألوان مخصصة — اختيار من لوحة جاهزة (منتقي الألوان الحر في العميل يعتمد على منتقي المتصفح)
                    Text("اصنع ألوانك الخاصة", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Text("اختر اللون الرئيسي ولون التفاصيل", fontSize = 11.sp, color = p.mutedText)
                    Spacer(Modifier.height(8.dp))
                    Text("اللون الرئيسي", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.foreground)
                    Spacer(Modifier.height(6.dp))
                    Row {
                        CUSTOM_COLOR_CHOICES.take(7).forEach { c ->
                            Box(
                                Modifier.size(28.dp).clip(CircleShape).background(Color(c))
                                    .border(if (settings.customPrimary == c) 3.dp else 1.dp, if (settings.customPrimary == c) p.primary else p.border, CircleShape)
                                    .clickable { onSettingsChange(settings.copy(customPrimary = c, themeId = "custom")) },
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("لون التفاصيل", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.foreground)
                    Spacer(Modifier.height(6.dp))
                    Row {
                        CUSTOM_COLOR_CHOICES.drop(7).forEach { c ->
                            Box(
                                Modifier.size(28.dp).clip(CircleShape).background(Color(c))
                                    .border(if (settings.customGold == c) 3.dp else 1.dp, if (settings.customGold == c) p.primary else p.border, CircleShape)
                                    .clickable { onSettingsChange(settings.copy(customGold = c, themeId = "custom")) },
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("تطبيق ألواني", Modifier.fillMaxWidth()) {
                        onSettingsChange(settings.copy(themeId = "custom"))
                        notice = "تم تطبيق ألوانك على التطبيق بالكامل."
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("المظهر والقراءة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("وضع العرض", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Spacer(Modifier.height(8.dp))
                    Row {
                        listOf("system" to "تلقائي", "light" to "فاتح", "dark" to "داكن").forEach { (id, label) ->
                            val sel = settings.appearance == id
                            Text(
                                label, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = if (sel) p.onPrimary else p.foreground,
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(if (sel) p.primary else p.surfaceMuted)
                                    .clickable { onSettingsChange(settings.copy(appearance = id)) }
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("حجم الخط", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Spacer(Modifier.height(8.dp))
                    Row {
                        listOf(0.9f to "صغير", 1.0f to "متوسط", 1.15f to "كبير").forEach { (scale, label) ->
                            val sel = settings.fontScale == scale
                            Text(
                                label, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = if (sel) p.onPrimary else p.foreground,
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(if (sel) p.primary else p.surfaceMuted)
                                    .clickable { onSettingsChange(settings.copy(fontScale = scale)) }
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("روابط سريعة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsLink("البحث الموحد", "ابحث في المجتمع والقرآن والمكتبة") { onOpenSearch() }
                    SettingsLink("اتجاه القبلة", "بوصلة مكة المكرمة") { onOpenQibla() }
                    SettingsLink("مجتمع راحة", "منشورات المجتمع") { onOpenCommunity() }
                    SettingsLink("المكتبة الإسلامية", "أقسام المكتبة", last = true) { onOpenLibrary() }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("التنبيهات والموقع", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = p.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("إشعارات الهاتف (FCM)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                            Text("تُفعَّل في المرحلة الثانية مع إعداد Firebase للتطبيق الأصلي.", fontSize = 11.sp, color = p.mutedText, lineHeight = 17.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("الموقع المحفوظ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                    Text(
                        if (store.hasLocation) store.savedPlace else "مكة المكرمة (الافتراضي)",
                        fontSize = 12.sp, color = p.mutedText,
                    )
                    if (store.hasLocation) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "حذف الموقع المحفوظ", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold, fontSize = 12.sp,
                            modifier = Modifier.clickable { store.clearLocation(); notice = "تم حذف الموقع المحفوظ." },
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("البيانات", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsLink("حذف المفضلة", "إزالة محفوظات هذا الجهاز") {
                        store.clearFavorites(); notice = "تم حذف مفضلة الجهاز."
                    }
                    SettingsLink("مسح تقدّم الأذكار", "تصفير تقدّم الأذكار المحفوظ") {
                        store.clearAdhkar(); notice = "تم مسح تقدّم الأذكار."
                    }
                    SettingsLink("حذف الحساب", "حذف نهائي لا يمكن التراجع عنه", danger = true, last = true) {
                        showDelete = true
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("الدعم والتطبيق", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                SettingsLink("الدعم والمساعدة", "تواصل معنا", last = true) { onOpenSupport() }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "محتوى إسلامي للتعلّم والعبادة، مع عناية بالمصدر والخصوصية.",
                fontSize = 11.sp, color = p.mutedText,
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(90.dp))
        }
    }

    if (showDelete) {
        var confirmText by remember { mutableStateOf("") }
        var deleting by remember { mutableStateOf(false) }
        var deleteError by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showDelete = false }) {
            Surface(color = p.background, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("حذف الحساب نهائيًا؟", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFB3261E))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "سيتم حذف حسابك وبياناته نهائيًا ولا يمكن التراجع. اكتب «احذف حسابي» للتأكيد.",
                        fontSize = 12.sp, color = p.mutedText, lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    RahaTextField(confirmText, { confirmText = it }, "احذف حسابي", Modifier.fillMaxWidth())
                    if (deleteError.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(deleteError, color = Color(0xFFB3261E), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        if (deleting) "جارٍ الحذف…" else "حذف حسابي نهائيًا",
                        Modifier.fillMaxWidth(),
                        enabled = !deleting && confirmText.trim() == "احذف حسابي",
                    ) {
                        deleting = true
                        scope.launch {
                            runCatching { api.deleteAccount() }
                                .onSuccess {
                                    store.clearSession()
                                    showDelete = false
                                    onLoggedOut()
                                }
                                .onFailure { deleteError = it.message ?: "تعذّر حذف الحساب" }
                            deleting = false
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("إلغاء", color = p.mutedText, fontSize = 13.sp, modifier = Modifier.clickable { showDelete = false }.padding(6.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsLink(title: String, description: String, danger: Boolean = false, last: Boolean = false, onClick: () -> Unit) {
    val p = LocalRahaPalette.current
    Column {
        Column(
            Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (danger) Color(0xFFB3261E) else p.foreground)
            Text(description, fontSize = 11.sp, color = p.mutedText)
        }
        if (!last) Box(Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(p.border.copy(alpha = 0.5f)))
    }
}

// ---------------- المفضلة ----------------

@Composable
fun FavoritesScreen(api: Api, store: Store, onNeedLogin: () -> Unit) {
    val p = LocalRahaPalette.current
    var accountPosts by remember { mutableStateOf<List<Post>?>(null) }
    var devicePosts by remember { mutableStateOf<List<Post>?>(null) }
    var page by remember { mutableStateOf(1) }
    var totalPages by remember { mutableStateOf(1) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }
    val loggedIn = store.token != null

    LaunchedEffect(reloadKey, page) {
        if (loggedIn) {
            runCatching { api.communitySaved(page) }
                .onSuccess { res ->
                    val arr = res.optJSONArray("posts")
                    val list = if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.toPost() }
                    accountPosts = if (page == 1) list else (accountPosts ?: emptyList()) + list
                    totalPages = res.optInt("totalPages", 1)
                }
                .onFailure { error = it.message }
        } else {
            val ids = store.deviceSavedIds().toList()
            val list = mutableListOf<Post>()
            for (id in ids) {
                runCatching { api.getPost(id) }.onSuccess { list.add(it) }
            }
            devicePosts = list
        }
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("المفضلة", fontWeight = FontWeight.Bold, fontSize = 19.sp, color = p.foreground)
                    Text(
                        if (loggedIn) "${(accountPosts?.size ?: 0).toArabicDigits()} منشور محفوظ في حسابك"
                        else "${(devicePosts?.size ?: 0).toArabicDigits()} منشور محفوظ على هذا الجهاز",
                        fontSize = 11.sp, color = p.mutedText,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        val posts = if (loggedIn) accountPosts else devicePosts
        when {
            error != null -> item { ErrorBox(error!!) { error = null; reloadKey++ } }
            posts == null -> item { LoadingBox() }
            posts.isEmpty() -> item {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = p.mutedText.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("لا توجد منشورات محفوظة", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.foreground)
                    Text("اضغط على أيقونة الحفظ في أي منشور لإضافته هنا", fontSize = 12.sp, color = p.mutedText)
                }
            }
            else -> {
                items(posts, key = { it.id }) { post ->
                    PostCard(api, store, post, community = loggedIn, onNeedLogin = onNeedLogin)
                    Spacer(Modifier.height(12.dp))
                }
                if (loggedIn && page < totalPages) {
                    item {
                        PrimaryButton("عرض المزيد من المحفوظات", Modifier.fillMaxWidth()) { page++ }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}

// ---------------- الإشعارات ----------------

@Composable
fun NotificationsScreen(api: Api, store: Store, onNeedLogin: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<NotificationItem>?>(null) }
    var unread by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(reloadKey) {
        if (store.token == null) {
            items = emptyList()
            return@LaunchedEffect
        }
        runCatching { api.notifications(50) }
            .onSuccess { (list, count) -> items = list; unread = count }
            .onFailure { error = it.message ?: "لم نتمكن من جلب الإشعارات" }
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(20.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("مَجْتَمَعُ رَاحَة", color = p.gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("الإشعارات", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                            Text("أخبار طيبة من مجتمعك، على مهل.", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                        }
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = p.gold, modifier = Modifier.size(24.dp))
                            if (unread > 0) {
                                Box(
                                    Modifier.size(12.dp).align(Alignment.TopEnd).clip(CircleShape)
                                        .background(p.gold).border(2.dp, p.primary, CircleShape),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.15f)))
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (unread > 0) "${unread.toArabicDigits()} غير مقروء" else "أنت على اطلاع بكل جديد",
                            color = Color.White, fontSize = 13.sp,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "تحديد الكل كمقروء", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable(enabled = unread > 0) {
                                scope.launch {
                                    runCatching { api.markAllNotificationsRead() }
                                        .onSuccess { reloadKey++ }
                                }
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            if (store.token == null) {
                Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("سجّل الدخول لرؤية إشعارات حسابك.", fontSize = 13.sp, color = p.foreground)
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton("تسجيل الدخول") { onNeedLogin() }
                    }
                }
            } else {
                Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("إشعارات الهاتف", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        Text(
                            "إشعارات الهاتف الفورية (FCM) تُفعَّل في المرحلة الثانية؛ إشعارات حسابك داخل التطبيق تعمل الآن.",
                            fontSize = 12.sp, color = p.mutedText, lineHeight = 19.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        when {
            error != null -> item { ErrorBox(error!!) { error = null; reloadKey++ } }
            items == null -> item { LoadingBox() }
            items.orEmpty().isEmpty() -> item {
                if (store.token != null) {
                    Text("مساحتك هادئة الآن", fontSize = 14.sp, color = p.mutedText, modifier = Modifier.fillMaxWidth().padding(20.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            else -> items(items.orEmpty(), key = { it.id }) { n ->
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (!n.isRead) {
                            scope.launch {
                                runCatching { api.markNotificationRead(n.id) }.onSuccess { reloadKey++ }
                            }
                        }
                    },
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(p.surfaceMuted),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                when (n.type) {
                                    "post_like" -> Icons.Filled.Favorite
                                    "post_comment" -> Icons.Filled.Send
                                    "post_share" -> Icons.Filled.Share
                                    "new_follower", "follow_request", "follow_accepted" -> Icons.Filled.PersonAdd
                                    else -> Icons.Filled.Notifications
                                },
                                contentDescription = null, tint = p.primary, modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                n.title, fontSize = 13.sp, color = p.foreground,
                                fontWeight = if (n.isRead) FontWeight.Normal else FontWeight.ExtraBold,
                            )
                            n.body?.let { Text(it, fontSize = 12.sp, color = p.mutedText, lineHeight = 18.sp) }
                            Text(relativeDateAr(n.createdAt), fontSize = 10.sp, color = p.mutedText)
                        }
                        if (!n.isRead) {
                            Box(Modifier.size(9.dp).clip(CircleShape).background(p.gold))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}

// ---------------- الدعم ----------------

@Composable
fun SupportScreen(api: Api, store: Store) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    val types = listOf(
        Triple("bug", "مشكلة تقنية", Icons.Filled.BugReport),
        Triple("suggestion", "اقتراح تحسين", Icons.Filled.Lightbulb),
        Triple("question", "استفسار", Icons.Filled.Help),
        Triple("other", "أخرى", Icons.Filled.MoreHoriz),
    )
    var type by remember { mutableStateOf("bug") }
    var name by remember { mutableStateOf(store.user?.name ?: "") }
    var email by remember { mutableStateOf(store.user?.email ?: "") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    if (sent) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(60.dp))
            Box(
                Modifier.size(80.dp).clip(CircleShape).background(p.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = p.primary, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("تم الإرسال بنجاح", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.foreground)
            Text(
                "شكراً لتواصلك معنا! سنراجع رسالتك ونرد عليك في أقرب وقت ممكن.",
                fontSize = 13.sp, color = p.mutedText, lineHeight = 20.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton("إرسال رسالة أخرى") {
                sent = false
                subject = ""
                message = ""
            }
        }
        return
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.raha_icon),
                        contentDescription = "راحة",
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("تواصل معنا", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        Text("نحن هنا لمساعدتك في أي وقت", color = Color(0xFFFDE68A), fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("نوع الرسالة", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.mutedText)
            Spacer(Modifier.height(10.dp))
            val typeRows = types.chunked(2)
            typeRows.forEach { rowTypes ->
                Row {
                    rowTypes.forEach { (id, label, icon) ->
                        val selected = type == id
                        Row(
                            Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                                .background(if (selected) p.gold.copy(alpha = 0.10f) else p.card)
                                .border(2.dp, if (selected) p.gold else p.border, RoundedCornerShape(16.dp))
                                .clickable { type = id }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
                                    .background(if (id == "other") p.surfaceMuted else p.gold.copy(alpha = 0.10f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = null, tint = if (id == "other") p.mutedText else p.goldDark, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (selected) p.goldDark else p.foreground)
                        }
                        if (id != rowTypes.last().first) Spacer(Modifier.width(10.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text("الاسم", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = p.mutedText)
                            Spacer(Modifier.height(5.dp))
                            RahaTextField(name, { name = it }, "اسمك", Modifier.fillMaxWidth())
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("البريد الإلكتروني", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = p.mutedText)
                            Spacer(Modifier.height(5.dp))
                            RahaTextField(email, { email = it }, "email@example.com", Modifier.fillMaxWidth())
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("الموضوع", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = p.mutedText)
                    Spacer(Modifier.height(5.dp))
                    RahaTextField(subject, { subject = it }, "موضوع رسالتك...", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text("الرسالة", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = p.mutedText)
                    Spacer(Modifier.height(5.dp))
                    RahaTextField(message, { message = it }, "اشرح مشكلتك أو اقتراحك بالتفصيل...", Modifier.fillMaxWidth(), singleLine = false, maxLines = 5)
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(error, color = Color(0xFFB3261E), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        if (busy) "جارٍ الإرسال…" else "إرسال الرسالة",
                        Modifier.fillMaxWidth(),
                        enabled = !busy,
                    ) {
                        if (name.isBlank() || email.isBlank() || subject.isBlank() || message.isBlank()) {
                            error = "يرجى تعبئة جميع الحقول"
                            return@PrimaryButton
                        }
                        busy = true
                        error = ""
                        scope.launch {
                            runCatching { api.sendSupport(name.trim(), email.trim(), type, subject.trim(), message.trim()) }
                                .onSuccess { sent = true }
                                .onFailure { error = it.message ?: "حدث خطأ. يرجى المحاولة مجدداً." }
                            busy = false
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.surfaceMuted.copy(alpha = 0.5f)).padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("نسعى للرد على جميع الرسائل خلال ٢٤ ساعة", fontSize = 12.sp, color = p.mutedText)
            }
            Spacer(Modifier.height(90.dp))
        }
    }
}

// ---------------- البحث الموحد ----------------

@Composable
fun SearchScreen(
    api: Api,
    store: Store,
    onOpenSurah: (Int) -> Unit,
    onOpenLibrarySection: (LibrarySection) -> Unit,
) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("all") }
    var loading by remember { mutableStateOf(false) }
    var communityPosts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var people by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var verses by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }

    fun runSearch() {
        if (query.isBlank()) return
        loading = true
        searched = true
        scope.launch {
            runCatching { api.communitySearch(query.trim()) }.onSuccess { res ->
                val postsArr = res.optJSONArray("posts")
                communityPosts = if (postsArr == null) emptyList() else (0 until postsArr.length()).mapNotNull { postsArr.optJSONObject(it)?.toPost() }
                val usersArr = res.optJSONArray("users") ?: res.optJSONArray("people")
                people = if (usersArr == null) emptyList() else (0 until usersArr.length()).mapNotNull { usersArr.optJSONObject(it) }
            }
            runCatching { api.quranSearch(query.trim()) }.onSuccess { arr ->
                verses = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
            }
            loading = false
        }
    }

    val libraryHits = if (query.isBlank()) emptyList() else LIBRARY_SECTIONS.filter {
        it.title.contains(query) || it.subtitle.contains(query)
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(20.dp),
            ) {
                Column {
                    Text("ابحث عمّا ينفعك", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(12.dp))
                    RahaTextField(query, { query = it }, "اكتب كلمة أو عبارة...", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("بحث", Modifier.fillMaxWidth()) { runSearch() }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row {
                listOf("all" to "الكل", "people" to "الأشخاص", "community" to "المجتمع", "quran" to "القرآن والمكتبة").forEach { (id, label) ->
                    val sel = tab == id
                    Text(
                        label, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        color = if (sel) p.onPrimary else p.foreground,
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(if (sel) p.primary else p.surfaceMuted)
                            .clickable { tab = id }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (loading) {
            item { LoadingBox() }
        } else if (searched) {
            if (tab == "all" || tab == "people") {
                if (people.isNotEmpty()) {
                    item { Text("الأشخاص", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground) }
                    items(people) { person ->
                        Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    (person.optString("name").firstOrNull() ?: "ر").toString(),
                                    fontWeight = FontWeight.Bold, color = p.primary,
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(person.optString("name"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                                    Text(person.optString("username"), fontSize = 11.sp, color = p.mutedText)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            if (tab == "all" || tab == "community") {
                if (communityPosts.isNotEmpty()) {
                    item { Text("منشورات المجتمع", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground) }
                    items(communityPosts, key = { it.id }) { post ->
                        PostCard(api, store, post, community = true, onNeedLogin = { })
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            if (tab == "all" || tab == "quran") {
                if (verses.isNotEmpty()) {
                    item { Text("آيات من القرآن الكريم", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground) }
                    items(verses) { v ->
                        val surahNumber = v.optInt("surahNumber", v.optInt("surah", 0))
                        Surface(
                            color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth().clickable { if (surahNumber > 0) onOpenSurah(surahNumber) },
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(v.optString("text"), fontFamily = Amiri, fontSize = 20.sp, lineHeight = 44.sp, color = p.foreground)
                                Text(
                                    "${v.optString("surahName")} — الآية ${v.optInt("numberInSurah").toArabicDigits()}",
                                    fontSize = 11.sp, color = p.mutedText,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                if (libraryHits.isNotEmpty()) {
                    item { Text("من المكتبة", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground) }
                    items(libraryHits) { s ->
                        Surface(
                            color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth().clickable { onOpenLibrarySection(s) },
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(s.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                                Text(s.subtitle, fontSize = 11.sp, color = p.mutedText)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            if (people.isEmpty() && communityPosts.isEmpty() && verses.isEmpty() && libraryHits.isEmpty()) {
                item {
                    Text("لا توجد نتائج مطابقة.", fontSize = 13.sp, color = p.mutedText, modifier = Modifier.padding(16.dp))
                }
            }
        }
        item {
            Spacer(Modifier.height(10.dp))
            Text(
                "بحثك يبقى على جهازك ولا يُشارك مع أطراف خارجية.",
                fontSize = 11.sp, color = p.mutedText,
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(90.dp))
        }
    }
}

// ---------------- المكتبة ----------------

@Composable
fun LibraryScreen(
    onOpenSection: (LibrarySection) -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenTasbih: () -> Unit,
) {
    val p = LocalRahaPalette.current
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = p.gold, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text("المكتبة الإسلامية", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = p.foreground)
            Text("اختر من المحتوى الإسلامي الشامل", fontSize = 12.sp, color = p.mutedText)
        }
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(LIBRARY_SECTIONS) { s ->
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().clickable { onOpenSection(s) },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = p.goldDark, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(s.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                        Text(s.subtitle, fontSize = 10.sp, color = p.mutedText, lineHeight = 15.sp)
                    }
                }
            }
            item {
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().clickable { onOpenAdhkar() },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("الأذكار", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        Text("أذكار الصباح والمساء والنوم", fontSize = 11.sp, color = p.mutedText)
                    }
                }
            }
            item {
                Surface(
                    color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().clickable { onOpenTasbih() },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("التسبيح", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        Text("المسبحة الإلكترونية", fontSize = 11.sp, color = p.mutedText)
                    }
                }
            }
        }
        Spacer(Modifier.height(90.dp))
    }
}

@Composable
fun LibrarySectionScreen(section: LibrarySection, onBack: () -> Unit) {
    val p = LocalRahaPalette.current
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton2(onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = p.foreground)
            }
            Text(section.title, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = p.foreground)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(p.heroStart, p.heroEnd))).padding(20.dp),
        ) {
            Column {
                Text(section.title, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Color.White)
                Text(section.subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("محتوى هذا القسم", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                Spacer(Modifier.height(6.dp))
                Text(
                    "صفحات محتوى المكتبة التفصيلية (النصوص المحلية الكاملة لهذا القسم كما في النسخة الهجينة) تُنقل إلى التطبيق الأصلي في المرحلة الثانية؛ بنية القسم وتنقّله جاهزان هنا بنفس التصميم.",
                    fontSize = 12.sp, color = p.mutedText, lineHeight = 20.sp,
                )
            }
        }
    }
}

@Composable
private fun IconButton2(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { content() }
}

package com.raha.islamic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raha.islamic.data.Api
import com.raha.islamic.data.AppSettings
import com.raha.islamic.data.LibrarySection
import com.raha.islamic.data.Store
import com.raha.islamic.data.toArabicDigits
import com.raha.islamic.screens.AdhkarScreen
import com.raha.islamic.screens.AuthScreen
import com.raha.islamic.screens.CommunityScreen
import com.raha.islamic.screens.FavoritesScreen
import com.raha.islamic.screens.HomeScreen
import com.raha.islamic.screens.LibraryScreen
import com.raha.islamic.screens.LibrarySectionScreen
import com.raha.islamic.screens.NotificationsScreen
import com.raha.islamic.screens.PrayerScreen
import com.raha.islamic.screens.ProfileScreen
import com.raha.islamic.screens.QiblaScreen
import com.raha.islamic.screens.QuranScreen
import com.raha.islamic.screens.SearchScreen
import com.raha.islamic.screens.SettingsScreen
import com.raha.islamic.screens.SupportScreen
import com.raha.islamic.screens.SurahScreen
import com.raha.islamic.screens.TasbihScreen
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.RahaTextField
import com.raha.islamic.ui.RahaTheme
import kotlinx.coroutines.launch

sealed interface Route {
    data object Home : Route
    data object Quran : Route
    data object Library : Route
    data object Community : Route
    data object Prayer : Route
    data object Profile : Route
    data class Surah(val number: Int) : Route
    data object Qibla : Route
    data object Tasbih : Route
    data object Adhkar : Route
    data object Settings : Route
    data object Favorites : Route
    data object Notifications : Route
    data object Support : Route
    data object Search : Route
    data object Auth : Route
    data class LibrarySectionRoute(val section: LibrarySection) : Route
}

private val TAB_ROUTES = listOf(Route.Home, Route.Quran, Route.Library, Route.Community, Route.Prayer, Route.Profile)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(applicationContext)
        val api = Api(store)
        setContent {
            var settings by remember { mutableStateOf(store.settings) }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                RahaTheme(settings) {
                    RahaApp(
                        api = api,
                        store = store,
                        settings = settings,
                        onSettingsChange = { newSettings ->
                            settings = newSettings
                            store.settings = newSettings
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun RahaApp(
    api: Api,
    store: Store,
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
) {
    val p = LocalRahaPalette.current
    var route by remember { mutableStateOf<Route>(Route.Home) }
    var backStack by remember { mutableStateOf<List<Route>>(emptyList()) }
    var showAsk by remember { mutableStateOf(false) }
    var unread by remember { mutableStateOf(0) }
    var headerNote by remember { mutableStateOf("") }
    var sessionTick by remember { mutableStateOf(0) }

    fun go(r: Route) {
        backStack = backStack + route
        route = r
    }
    fun tab(r: Route) {
        backStack = emptyList()
        route = r
    }
    fun back() {
        if (backStack.isNotEmpty()) {
            route = backStack.last()
            backStack = backStack.dropLast(1)
        } else if (route !in TAB_ROUTES) {
            route = Route.Home
        }
    }

    LaunchedEffect(route, sessionTick) {
        headerNote = ""
        if (store.token != null) {
            runCatching { api.notifications(1) }.onSuccess { unread = it.second }
        } else {
            unread = 0
        }
    }

    androidx.activity.compose.BackHandler(enabled = route !in TAB_ROUTES || backStack.isNotEmpty()) { back() }

    val isAuth = route == Route.Auth

    Box(Modifier.fillMaxSize().background(p.background)) {
        Column(Modifier.fillMaxSize()) {
            if (!isAuth) {
                // الترويسة الزجاجية الثابتة (٦٤dp، حواف سفلية ٢٤dp)
                Surface(
                    color = p.background.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.raha_icon),
                            contentDescription = "راحة",
                            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.width(6.dp))
                        Image(
                            painter = painterResource(if (p.dark) R.drawable.wordmark_light else R.drawable.wordmark_dark),
                            contentDescription = "راحة",
                            modifier = Modifier.width(58.dp).height(30.dp),
                        )
                        Spacer(Modifier.weight(1f))
                        Box {
                            IconButton(onClick = { go(Route.Notifications) }) {
                                Icon(Icons.Filled.Notifications, contentDescription = "الإشعارات", tint = p.foreground)
                            }
                            if (unread > 0) {
                                Surface(
                                    color = p.gold, shape = CircleShape,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp),
                                ) {
                                    Text(
                                        if (unread > 99) "٩٩+" else unread.toArabicDigits(),
                                        color = Color(0xFF0D2321), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                        if (store.user?.isAdmin == true) {
                            IconButton(onClick = { headerNote = "لوحة الإدارة تُستكمل في المرحلة الثانية." }) {
                                Icon(Icons.Filled.Security, contentDescription = "الإدارة", tint = p.foreground)
                            }
                        }
                        IconButton(onClick = { go(Route.Search) }) {
                            Icon(Icons.Filled.Search, contentDescription = "البحث", tint = p.foreground)
                        }
                        IconButton(onClick = { go(Route.Qibla) }) {
                            Icon(Icons.Filled.Explore, contentDescription = "القبلة", tint = p.foreground)
                        }
                        IconButton(onClick = { go(Route.Settings) }) {
                            Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = p.foreground)
                        }
                        IconButton(onClick = {
                            onSettingsChange(settings.copy(appearance = if (p.dark) "light" else "dark"))
                        }) {
                            Icon(
                                if (p.dark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "المظهر", tint = p.foreground,
                            )
                        }
                    }
                }
                if (headerNote.isNotBlank()) {
                    Text(
                        headerNote, fontSize = 11.sp, color = p.goldDark, fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }

            Box(Modifier.weight(1f)) {
                when (val r = route) {
                    Route.Home -> HomeScreen(api, store, onNeedLogin = { go(Route.Auth) })
                    Route.Quran -> QuranScreen(api, onOpenSurah = { go(Route.Surah(it)) })
                    Route.Library -> LibraryScreen(
                        onOpenSection = { go(Route.LibrarySectionRoute(it)) },
                        onOpenAdhkar = { go(Route.Adhkar) },
                        onOpenTasbih = { go(Route.Tasbih) },
                    )
                    Route.Community -> CommunityScreen(api, store, onNeedLogin = { go(Route.Auth) })
                    Route.Prayer -> PrayerScreen(
                        api, store,
                        onOpenQibla = { go(Route.Qibla) },
                        onOpenTasbih = { go(Route.Tasbih) },
                    )
                    Route.Profile -> ProfileScreen(
                        api, store,
                        onOpenAuth = { go(Route.Auth) },
                        onOpenFavorites = { go(Route.Favorites) },
                        onOpenQibla = { go(Route.Qibla) },
                        onOpenSettings = { go(Route.Settings) },
                        onOpenSupport = { go(Route.Support) },
                        onOpenNotifications = { go(Route.Notifications) },
                        onLoggedOut = { sessionTick++; tab(Route.Home) },
                    )
                    is Route.Surah -> SurahScreen(api, store, r.number, onBack = { back() })
                    Route.Qibla -> QiblaScreen(store, onBack = { back() })
                    Route.Tasbih -> TasbihScreen(store, onBack = { back() })
                    Route.Adhkar -> AdhkarScreen(store, onBack = { back() }, onOpenTasbih = { go(Route.Tasbih) })
                    Route.Settings -> SettingsScreen(
                        api, store, settings, onSettingsChange,
                        onOpenSearch = { go(Route.Search) },
                        onOpenQibla = { go(Route.Qibla) },
                        onOpenCommunity = { tab(Route.Community) },
                        onOpenLibrary = { tab(Route.Library) },
                        onOpenSupport = { go(Route.Support) },
                        onLoggedOut = { sessionTick++; tab(Route.Home) },
                    )
                    Route.Favorites -> FavoritesScreen(api, store, onNeedLogin = { go(Route.Auth) })
                    Route.Notifications -> NotificationsScreen(api, store, onNeedLogin = { go(Route.Auth) })
                    Route.Support -> SupportScreen(api, store)
                    Route.Search -> SearchScreen(
                        api, store,
                        onOpenSurah = { go(Route.Surah(it)) },
                        onOpenLibrarySection = { go(Route.LibrarySectionRoute(it)) },
                    )
                    Route.Auth -> AuthScreen(
                        api, store,
                        onAuthenticated = { sessionTick++; back() },
                    )
                    is Route.LibrarySectionRoute -> LibrarySectionScreen(r.section, onBack = { back() })
                }

                if (!isAuth) {
                    // زر «اسأل راحة» العائم — حبة سفلية يسار/بداية كما في العميل
                    Row(
                        Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 20.dp)
                            .height(56.dp).clip(RoundedCornerShape(50)).background(p.primary)
                            .clickable { showAsk = true }
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, tint = p.onPrimary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("اسأل راحة", color = p.onPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            if (!isAuth) {
                // شريط التنقل السفلي — ستة عناصر بنفس ترتيب العميل
                Surface(
                    color = p.background.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        data class TabDef(val route: Route, val label: String, val icon: ImageVector)
                        val tabs = listOf(
                            TabDef(Route.Home, "الرئيسية", Icons.Filled.Home),
                            TabDef(Route.Quran, "القرآن", Icons.Filled.MenuBook),
                            TabDef(Route.Library, "المكتبة", Icons.Filled.LibraryBooks),
                            TabDef(Route.Community, "المجتمع", Icons.Filled.Group),
                            TabDef(Route.Prayer, "الصلاة", Icons.Filled.Schedule),
                            TabDef(Route.Profile, "حسابي", Icons.Filled.Person),
                        )
                        tabs.forEach { t ->
                            val active = when {
                                t.route == Route.Library -> route == Route.Library || route is Route.LibrarySectionRoute
                                t.route == Route.Quran -> route == Route.Quran || route is Route.Surah
                                t.route == Route.Prayer -> route == Route.Prayer || route == Route.Qibla || route == Route.Tasbih
                                t.route == Route.Profile -> route == Route.Profile || route == Route.Settings || route == Route.Favorites
                                else -> route == t.route
                            }
                            Column(
                                Modifier.weight(1f).clickable { tab(t.route) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier.width(18.dp).height(2.dp).clip(RoundedCornerShape(50))
                                        .background(if (active) p.gold else Color.Transparent),
                                )
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    Modifier.size(40.dp).clip(RoundedCornerShape(16.dp))
                                        .background(if (active) p.primary.copy(alpha = 0.10f) else Color.Transparent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        t.icon, contentDescription = t.label,
                                        tint = if (active) p.primary else p.mutedText,
                                        modifier = Modifier.size(if (active) 25.dp else 23.dp),
                                    )
                                }
                                Text(
                                    t.label,
                                    fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                    color = if (active) p.primary else p.mutedText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAsk) {
        AskRahaSheet(api = api, onClose = { showAsk = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskRahaSheet(api: Api, onClose: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var messages by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = p.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(Modifier.fillMaxHeight(0.94f).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(p.gold.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = p.goldDark, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("اسأل راحة", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = p.foreground)
                    Text("رفيقك للتعرّف على القرآن والعبادة", fontSize = 11.sp, color = p.mutedText)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = p.foreground)
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .border(1.dp, p.gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .background(p.gold.copy(alpha = 0.07f)).padding(10.dp),
            ) {
                Text(
                    "إجابات مساعدة بالذكاء الاصطناعي — تحقق من المصادر، وللفتاوى الدقيقة راجع أهل العلم",
                    fontSize = 11.sp, color = p.goldDark,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(Modifier.weight(1f)) {
                if (messages.isEmpty()) {
                    item {
                        Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("مرحباً، كيف أساعدك؟", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "اسأل عن آية أو حديث أو حكم شرعي أو سيرة، وسأجيبك مع ذكر المصادر.",
                                    fontSize = 12.sp, color = p.mutedText, lineHeight = 19.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
                items(messages) { (role, text) ->
                    val isUser = role == "user"
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) androidx.compose.foundation.layout.Arrangement.Start else androidx.compose.foundation.layout.Arrangement.End) {
                        Box(
                            Modifier.fillMaxWidth(0.85f).clip(
                                if (isUser) RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                                else RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
                            )
                                .background(if (isUser) p.primary else p.card)
                                .then(if (isUser) Modifier else Modifier.border(1.dp, p.border, RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)))
                                .padding(12.dp),
                        ) {
                            Text(
                                text, fontSize = 13.sp, lineHeight = 21.sp,
                                color = if (isUser) p.onPrimary else p.foreground,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                if (loading) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("راحة تراجع سؤالك…", fontSize = 12.sp, color = p.mutedText)
                            Spacer(Modifier.width(8.dp))
                            repeat(3) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(p.gold))
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                if (error.isNotBlank()) {
                    item {
                        Text(error, color = Color(0xFFB3261E), fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 10.dp)) {
                RahaTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 1000) draft = it },
                    placeholder = "اكتب سؤالك هنا...",
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val q = draft.trim()
                        if (q.isBlank() || loading) return@IconButton
                        draft = ""
                        error = ""
                        val history = messages
                        messages = messages + ("user" to q)
                        loading = true
                        scope.launch {
                            runCatching { api.askRaha(q, history) }
                                .onSuccess { answer ->
                                    messages = messages + ("assistant" to answer)
                                }
                                .onFailure {
                                    error = it.message ?: "تعذّر الاتصال بخدمة الذكاء الاصطناعي"
                                }
                            loading = false
                        }
                    },
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(p.primary),
                ) {
                    Icon(
                        Icons.Filled.Send, contentDescription = "إرسال", tint = p.onPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

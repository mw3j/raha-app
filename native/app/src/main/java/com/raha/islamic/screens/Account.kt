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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.raha.islamic.R
import com.raha.islamic.data.Api
import com.raha.islamic.data.Post
import com.raha.islamic.data.Store
import com.raha.islamic.data.toPost
import com.raha.islamic.data.todayKey
import com.raha.islamic.ui.AvatarInitial
import com.raha.islamic.ui.ErrorBox
import com.raha.islamic.ui.LoadingBox
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.NetworkImage
import com.raha.islamic.ui.PostCard
import com.raha.islamic.ui.PrimaryButton
import com.raha.islamic.ui.RahaTextField
import kotlinx.coroutines.launch
import org.json.JSONObject

// ---------------- تسجيل الدخول / إنشاء حساب / الاسترداد ----------------

@Composable
fun AuthScreen(
    api: Api,
    store: Store,
    initialMode: String = "login",
    onAuthenticated: () -> Unit,
) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf(initialMode) } // login | register | forgot
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var info by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var googleNote by remember { mutableStateOf(false) }

    val strength = remember(password) {
        var s = 0
        if (password.length >= 8) s++
        if (password.any { it.isDigit() }) s++
        if (password.any { it.isLetter() }) s++
        if (password.any { !it.isLetterOrDigit() }) s++
        s
    }

    Column(Modifier.fillMaxSize()) {
        // الترويسة الكاملة كما في العميل: شعار الكلمة على تدرّج أساسي
        Box(
            Modifier.fillMaxWidth().height(250.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1C1A), Color(0xFF133330)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.wordmark_light),
                contentDescription = "راحة",
                modifier = Modifier.width(224.dp),
            )
        }
        // الورقة المتداخلة
        Surface(
            color = p.background,
            shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = (-40).dp),
        ) {
            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.width(40.dp).height(4.dp).clip(RoundedCornerShape(50)).background(p.border))
                    Spacer(Modifier.height(18.dp))
                    when (mode) {
                        "register" -> {
                            Text("حساب جديد", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.foreground)
                            Text("انضم إلى مجتمع راحة الإسلامي", fontSize = 13.sp, color = p.mutedText)
                        }
                        "forgot" -> {
                            Text("استعادة كلمة المرور", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.foreground)
                            Text("أدخل بريدك وسنرسل لك رابط الاستعادة", fontSize = 13.sp, color = p.mutedText)
                        }
                        else -> {
                            Text("تسجيل الدخول", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.foreground)
                            Text("مرحباً بك مجدداً في تطبيق راحة", fontSize = 13.sp, color = p.mutedText)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    if (mode != "forgot") {
                        // زر Google — في العميل الهجين يعمل بمكوّن أصلي؛ في النسخة الأصلية يُستكمل في المرحلة الثانية
                        Box(
                            Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp))
                                .background(p.card).border(2.dp, p.border, RoundedCornerShape(12.dp))
                                .clickable { googleNote = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("متابعة مع Google", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        }
                        if (googleNote) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "تسجيل الدخول بحساب Google داخل التطبيق الأصلي يُستكمل في المرحلة الثانية؛ استخدم البريد الإلكتروني حالياً.",
                                fontSize = 11.sp, color = p.goldDark, lineHeight = 17.sp,
                            )
                        }
                        if (mode == "register") {
                            Spacer(Modifier.height(6.dp))
                            Text("تسجيل Facebook غير متاح مؤقتًا…", fontSize = 11.sp, color = p.mutedText)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f).height(1.dp).background(p.border))
                            Text("  أو بالبريد الإلكتروني  ", fontSize = 11.sp, color = p.mutedText)
                            Box(Modifier.weight(1f).height(1.dp).background(p.border))
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                    if (mode == "register") {
                        Text("الاسم الكامل", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(5.dp))
                        RahaTextField(name, { name = it }, "محمد أحمد", Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                    }
                    Text("البريد الإلكتروني", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(5.dp))
                    RahaTextField(email, { email = it }, "name@example.com", Modifier.fillMaxWidth())
                    if (mode != "forgot") {
                        Spacer(Modifier.height(12.dp))
                        Text("كلمة المرور", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(5.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            placeholder = { Text("••••••••", color = p.mutedText) },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "إظهار كلمة المرور", tint = p.mutedText,
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = p.primary, unfocusedBorderColor = p.border,
                                focusedContainerColor = p.card, unfocusedContainerColor = p.card,
                                focusedTextColor = p.foreground, unfocusedTextColor = p.foreground,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (mode == "register" && password.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth()) {
                                for (i in 1..4) {
                                    Box(
                                        Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(50))
                                            .background(
                                                if (i <= strength) when (strength) {
                                                    1 -> Color(0xFFDC2626)
                                                    2 -> Color(0xFFF59E0B)
                                                    3 -> Color(0xFF84CC16)
                                                    else -> Color(0xFF16A34A)
                                                } else p.border,
                                            ),
                                    )
                                    if (i < 4) Spacer(Modifier.width(5.dp))
                                }
                            }
                            Text(
                                when (strength) { 0, 1 -> "ضعيفة"; 2 -> "متوسطة"; 3 -> "جيدة"; else -> "قوية" },
                                fontSize = 11.sp, color = p.mutedText, modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(error, color = Color(0xFFB3261E), fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                    }
                    if (info.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(info, color = p.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(
                        text = when {
                            busy -> "جارٍ التنفيذ…"
                            mode == "register" -> "إنشاء حساب"
                            mode == "forgot" -> "إرسال رابط الاستعادة"
                            else -> "دخول"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy && email.isNotBlank() && (mode == "forgot" || password.isNotBlank()) && (mode != "register" || name.isNotBlank()),
                    ) {
                        busy = true
                        error = ""
                        info = ""
                        scope.launch {
                            runCatching {
                                when (mode) {
                                    "register" -> {
                                        val res = api.register(name.trim(), email.trim(), password)
                                        completeAuth(store, res)
                                    }
                                    "forgot" -> {
                                        api.forgotPassword(email.trim())
                                        info = "إن كان البريد مسجلاً، وصلك رابط الاستعادة."
                                    }
                                    else -> {
                                        val res = api.login(email.trim(), password)
                                        completeAuth(store, res)
                                    }
                                }
                            }.onSuccess {
                                if (mode != "forgot") onAuthenticated()
                            }.onFailure {
                                error = it.message ?: "حدث خطأ. حاول مجدداً."
                            }
                            busy = false
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (mode == "login") {
                        Text(
                            "نسيت كلمة المرور؟", color = p.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            modifier = Modifier.clickable { mode = "forgot"; error = ""; info = "" },
                        )
                        Spacer(Modifier.height(10.dp))
                        Row {
                            Text("ليس لديك حساب؟ ", fontSize = 13.sp, color = p.mutedText)
                            Text(
                                "سجل الآن", color = p.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                modifier = Modifier.clickable { mode = "register"; error = "" },
                            )
                        }
                    } else if (mode == "register") {
                        Row {
                            Text("لديك حساب بالفعل؟ ", fontSize = 13.sp, color = p.mutedText)
                            Text(
                                "تسجيل الدخول", color = p.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                                modifier = Modifier.clickable { mode = "login"; error = "" },
                            )
                        }
                    } else {
                        Text(
                            "عودة إلى تسجيل الدخول", color = p.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            modifier = Modifier.clickable { mode = "login"; error = ""; info = "" },
                        )
                    }
                    Spacer(Modifier.height(30.dp))
                }
            }
        }
    }
}

private fun completeAuth(store: Store, res: JSONObject) {
    val token = res.optString("token")
    if (token.isNotBlank()) store.token = token
    val userObj = res.optJSONObject("user")
    if (userObj != null) {
        store.user = com.raha.islamic.data.RahaUser(
            id = userObj.optString("id"),
            name = userObj.optString("name"),
            email = userObj.optString("email"),
            avatar = userObj.optString("avatar").ifBlank { null },
            role = userObj.optString("role", "user"),
        )
    }
}

// ---------------- حسابي ----------------

@Composable
private fun ProfileRow(icon: ImageVector, title: String, description: String?, last: Boolean, onClick: () -> Unit) {
    val p = LocalRahaPalette.current
    Column {
        Row(
            Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(p.surfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = p.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                if (!description.isNullOrBlank()) {
                    Text(description, fontSize = 11.sp, color = p.mutedText)
                }
            }
            Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = p.mutedText, modifier = Modifier.size(16.dp))
        }
        if (!last) Box(Modifier.fillMaxWidth().padding(start = 68.dp).height(1.dp).background(p.border.copy(alpha = 0.5f)))
    }
}

@Composable
fun ProfileScreen(
    api: Api,
    store: Store,
    onOpenAuth: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenNotifications: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    val user = store.user
    var myPosts by remember { mutableStateOf<List<Post>?>(null) }
    var showEdit by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var phase2Note by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(user?.id) {
        if (store.token != null) {
            runCatching { api.myPosts() }.onSuccess { res ->
                val arr = res.optJSONArray("posts")
                myPosts = if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.toPost() }
            }
        }
    }

    if (user == null) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(30.dp))
            Image(painter = painterResource(R.drawable.raha_icon), contentDescription = "راحة", modifier = Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)))
            Spacer(Modifier.height(14.dp))
            Text("حسابي", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = p.foreground)
            Text("سجّل الدخول لمتابعة حسابك ومنشوراتك ومحفوظاتك.", fontSize = 13.sp, color = p.mutedText)
            Spacer(Modifier.height(16.dp))
            PrimaryButton("تسجيل الدخول", Modifier.fillMaxWidth()) { onOpenAuth() }
        }
        return
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(6.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!user.avatar.isNullOrBlank()) {
                        NetworkImage(user.avatar, Modifier.size(56.dp).clip(CircleShape))
                    } else {
                        AvatarInitial(user.name, 56)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(user.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = p.foreground)
                        Text(user.email, fontSize = 12.sp, color = p.mutedText)
                        if (user.isAdmin) {
                            Text("إدارة", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.goldDark)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("٠١ / الحساب", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Text("الحساب والخصوصية", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    ProfileRow(Icons.Filled.Person, "تعديل معلومات الحساب", "الاسم الظاهر في المجتمع", false) { showEdit = true }
                    ProfileRow(Icons.Filled.Settings, "إعدادات ملف المجتمع", "تُستكمل في المرحلة الثانية", false) { phase2Note = "إعدادات ملف المجتمع تُستكمل في المرحلة الثانية." }
                    ProfileRow(Icons.Filled.Bookmark, "طلب توثيق", "يُستكمل في المرحلة الثانية", false) { phase2Note = "طلبات التوثيق تُستكمل في المرحلة الثانية." }
                    ProfileRow(Icons.Filled.Person, "طلبات المتابعة", "تُستكمل في المرحلة الثانية", true) { phase2Note = "طلبات المتابعة تُستكمل في المرحلة الثانية." }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("٠٢ / الأمان", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Text("الأمان", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    ProfileRow(Icons.Filled.Lock, "تغيير كلمة المرور", "مع خيار إنهاء الجلسات الأخرى", false) { showPassword = true }
                    ProfileRow(Icons.Filled.Help, "نسيت كلمة المرور؟", "استعادة عبر البريد الإلكتروني", true) { onOpenAuth() }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("منشوراتي", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
            Spacer(Modifier.height(8.dp))
        }
        when {
            myPosts == null -> item { LoadingBox() }
            myPosts.orEmpty().isEmpty() -> item {
                Text("لا توجد منشورات بعد.", fontSize = 13.sp, color = p.mutedText, modifier = Modifier.padding(8.dp))
            }
            else -> items(myPosts.orEmpty(), key = { it.id }) { post ->
                PostCard(api, store, post, community = true, onNeedLogin = onOpenAuth)
                Spacer(Modifier.height(12.dp))
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Text("٠٤ / المسار اليومي", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Text("مسارك اليومي", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp)) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(store.adhkarDoneCount(todayKey()).toString(), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.primary)
                        Text("أذكار اليوم", fontSize = 11.sp, color = p.mutedText)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(store.tasbihTotal().toString(), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.goldDark)
                        Text("إجمالي التسبيح", fontSize = 11.sp, color = p.mutedText)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("٠٥ / التطبيق", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = p.mutedText)
            Text("التطبيق", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
            Spacer(Modifier.height(8.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column {
                    ProfileRow(Icons.Filled.Bookmark, "المفضلة", "منشوراتك المحفوظة", false) { onOpenFavorites() }
                    ProfileRow(Icons.Filled.Settings, "اتجاه القبلة", "بوصلة مكة المكرمة", false) { onOpenQibla() }
                    ProfileRow(Icons.Filled.Settings, "الإعدادات", "المظهر والتنبيهات والبيانات", false) { onOpenSettings() }
                    ProfileRow(Icons.Filled.Help, "الدعم والمساعدة", "تواصل معنا", true) { onOpenSupport() }
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                color = Color(0xFFFEF2F2), shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable {
                    store.clearSession()
                    onLoggedOut()
                },
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ExitToApp, contentDescription = null, tint = Color(0xFF991B1B), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("تسجيل الخروج", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF991B1B), modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = Color(0xFF991B1B), modifier = Modifier.size(16.dp))
                }
            }
            if (phase2Note != null) {
                Spacer(Modifier.height(10.dp))
                Text(phase2Note!!, fontSize = 12.sp, color = p.goldDark, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(90.dp))
        }
    }

    if (showEdit) {
        EditProfileDialog(api, store) { showEdit = false }
    }
    if (showPassword) {
        ChangePasswordDialog(api) { showPassword = false }
    }
}

@Composable
private fun EditProfileDialog(api: Api, store: Store, onClose: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(store.user?.name ?: "") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onClose) {
        Surface(color = p.background, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("تعديل معلومات الحساب", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.foreground)
                Spacer(Modifier.height(12.dp))
                Text("الاسم الكامل", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground)
                Spacer(Modifier.height(5.dp))
                RahaTextField(name, { name = it }, "", Modifier.fillMaxWidth())
                Text("الصورة الرمزية تُدار من إعدادات ملف المجتمع.", fontSize = 11.sp, color = p.mutedText)
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, color = Color(0xFFB3261E), fontSize = 12.sp)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(if (busy) "جارٍ الحفظ…" else "حفظ التغييرات", Modifier.fillMaxWidth(), enabled = !busy && name.isNotBlank()) {
                    busy = true
                    scope.launch {
                        runCatching { api.updateProfile(name.trim()) }
                            .onSuccess {
                                store.user = store.user?.copy(name = name.trim())
                                onClose()
                            }
                            .onFailure { error = it.message ?: "تعذّر الحفظ" }
                        busy = false
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("إلغاء", color = p.mutedText, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable { onClose() }.padding(6.dp))
            }
        }
    }
}

@Composable
private fun ChangePasswordDialog(api: Api, onClose: () -> Unit) {
    val p = LocalRahaPalette.current
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var done by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onClose) {
        Surface(color = p.background, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("تغيير كلمة المرور", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.foreground)
                Spacer(Modifier.height(12.dp))
                if (done) {
                    Text("تم تغيير كلمة المرور بنجاح.", color = p.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton("تم", Modifier.fillMaxWidth()) { onClose() }
                } else {
                    Text("كلمة المرور الحالية", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground)
                    Spacer(Modifier.height(5.dp))
                    RahaTextField(current, { current = it }, "", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text("كلمة المرور الجديدة", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground)
                    Spacer(Modifier.height(5.dp))
                    RahaTextField(newPass, { newPass = it }, "", Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text("تأكيد كلمة المرور الجديدة", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = p.foreground)
                    Spacer(Modifier.height(5.dp))
                    RahaTextField(confirm, { confirm = it }, "", Modifier.fillMaxWidth())
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = Color(0xFFB3261E), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton(
                        if (busy) "جارٍ التنفيذ…" else "تغيير كلمة المرور",
                        Modifier.fillMaxWidth(),
                        enabled = !busy && current.isNotBlank() && newPass.isNotBlank(),
                    ) {
                        if (newPass != confirm) {
                            error = "كلمتا المرور الجديدتان غير متطابقتين."
                            return@PrimaryButton
                        }
                        busy = true
                        scope.launch {
                            runCatching { api.changePassword(current, newPass) }
                                .onSuccess { done = true }
                                .onFailure { error = it.message ?: "تعذّر تغيير كلمة المرور" }
                            busy = false
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("إلغاء", color = p.mutedText, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable { onClose() }.padding(6.dp))
                }
            }
        }
    }
}

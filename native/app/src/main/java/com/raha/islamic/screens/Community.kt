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
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raha.islamic.data.Api
import com.raha.islamic.data.COMMUNITY_CATEGORIES
import com.raha.islamic.data.Post
import com.raha.islamic.data.Store
import com.raha.islamic.data.toPost
import com.raha.islamic.ui.CreatePostSheet
import com.raha.islamic.ui.ErrorBox
import com.raha.islamic.ui.LoadingBox
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.PostCard
import com.raha.islamic.ui.PrimaryButton

@Composable
fun CommunityScreen(api: Api, store: Store, onNeedLogin: () -> Unit) {
    val p = LocalRahaPalette.current
    var scopeTab by remember { mutableStateOf("public") }
    var category by remember { mutableStateOf("الكل") }
    var categoryOpen by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(1) }
    var totalPages by remember { mutableStateOf(1) }
    var posts by remember { mutableStateOf<List<Post>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(scopeTab, category, page, reloadKey) {
        posts = null
        error = null
        runCatching { api.communityFeed(scopeTab, category, search, page) }
            .onSuccess { res ->
                val arr = res.optJSONArray("posts")
                posts = if (arr == null) emptyList() else (0 until arr.length()).mapNotNull {
                    arr.optJSONObject(it)?.toPost()
                }
                totalPages = res.optInt("totalPages", 1)
            }
            .onFailure { error = it.message ?: "تعذّر تحميل منشورات المجتمع" }
    }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Text("رَاحَة · مَجْلِسُ التَّعَلُّم", color = p.goldDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("مجتمع راحة", color = p.foreground, fontWeight = FontWeight.Bold, fontSize = 26.sp)
            Text(
                "مساحة آمنة لتبادل المعرفة الإسلامية الموثوقة، بحوار هادئ واحترام متبادل.",
                color = p.mutedText, fontSize = 13.sp, lineHeight = 20.sp,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color(0xFF022C22)).padding(20.dp),
            ) {
                Row {
                    Column(Modifier.weight(1f)) {
                        Text("مَعًا نَتَعَلَّم", color = Color(0xFFFCD34D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("كلمةٌ طيبة، وأثرٌ يبقى", color = Color.White, fontFamily = com.raha.islamic.ui.Amiri, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("شارك فائدة موثقة، أو تعلّم من تجارب أهل الخير.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, lineHeight = 19.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("تُراجع البلاغات من فريق بشري", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                    Box(
                        Modifier.size(56.dp).clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFFCD34D).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Book, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(24.dp))
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            // شريط التصفية اللاصق في العميل
            Surface(color = p.background, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.clip(RoundedCornerShape(12.dp)).background(p.primary.copy(alpha = 0.05f)).padding(4.dp),
                        ) {
                            listOf("public" to "الكل", "following" to "أتابعهم").forEach { (id, label) ->
                                val selected = scopeTab == id
                                Text(
                                    label,
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else p.mutedText,
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) Color(0xFF064E3B) else Color.Transparent)
                                        .clickable { scopeTab = id; page = 1 }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        if (store.token != null) {
                            PrimaryButton("اكتب", Modifier.height(38.dp)) { showCreate = true }
                        } else {
                            Text(
                                "سجّل الدخول للنشر", color = p.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                                modifier = Modifier.clickable { onNeedLogin() },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it; page = 1 },
                        placeholder = { Text("ابحث في منشورات المجتمع", color = p.mutedText, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.mutedText) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = p.border, unfocusedBorderColor = p.border,
                            focusedContainerColor = p.card, unfocusedContainerColor = p.card,
                            focusedTextColor = p.foreground, unfocusedTextColor = p.foreground,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Box {
                        Text(
                            "التصنيف: $category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.mutedText,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .background(p.card).border(1.dp, p.border, RoundedCornerShape(8.dp))
                                .clickable { categoryOpen = true }.padding(10.dp),
                        )
                        DropdownMenu(expanded = categoryOpen, onDismissRequest = { categoryOpen = false }) {
                            COMMUNITY_CATEGORIES.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { category = c; page = 1; categoryOpen = false })
                            }
                        }
                    }
                    if (notice.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(notice, fontSize = 12.sp, color = p.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        when {
            scopeTab == "following" && store.token == null -> item {
                Surface(color = Color(0xFFFFFBEB), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("هذا القسم يحتاج إلى حساب", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = p.foreground)
                        Text("سجّل الدخول لمشاهدة المنشورات من الحسابات التي تتابعها.", fontSize = 13.sp, color = p.mutedText)
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton("تسجيل الدخول") { onNeedLogin() }
                    }
                }
            }
            posts == null && error == null -> item { LoadingBox() }
            error != null -> item { ErrorBox(error!!) { reloadKey++ } }
            posts.orEmpty().isEmpty() -> item {
                Text("لا توجد منشورات في هذا القسم بعد.", color = p.mutedText, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
            }
            else -> {
                items(posts.orEmpty(), key = { it.id }) { post ->
                    PostCard(api, store, post, community = true, onNeedLogin = onNeedLogin)
                    Spacer(Modifier.height(14.dp))
                }
                if (totalPages > 1) {
                    item {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PrimaryButton("السابق", Modifier.height(40.dp), enabled = page > 1) { if (page > 1) page-- }
                            Spacer(Modifier.width(12.dp))
                            Text("صفحة ${page} من $totalPages", fontSize = 12.sp, color = p.mutedText)
                            Spacer(Modifier.width(12.dp))
                            PrimaryButton("التالي", Modifier.height(40.dp), enabled = page < totalPages) { if (page < totalPages) page++ }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
    if (showCreate) {
        CreatePostSheet(
            api = api,
            title = "مشاركة معرفة نافعة",
            categories = COMMUNITY_CATEGORIES.drop(1),
            onClose = { showCreate = false },
            onCreated = {
                notice = "تم إرسال المنشور. قد يخضع للمراجعة قبل ظهوره في المجتمع."
                reloadKey++
            },
        )
    }
}

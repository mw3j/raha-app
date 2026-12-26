package com.raha.islamic.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** قاعدة الخادم الحي نفسها التي يستخدمها عميل «راحة» الحالي في الإنتاج. */
const val API_BASE = "https://raha-ezzo.replit.app"

class ApiError(val status: Int, message: String) : Exception(message)

data class Post(
    val id: String,
    val title: String,
    val content: String,
    val category: String,
    val source: String?,
    val imageUrl: String?,
    val authorId: String,
    val authorName: String,
    val authorUsername: String?,
    val authorAvatar: String?,
    val likesCount: Int,
    val sharesCount: Int,
    val savesCount: Int,
    val commentsCount: Int,
    val viewerLiked: Boolean,
    val viewerSaved: Boolean,
    val moderationStatus: String?,
    val createdAt: String,
)

data class Comment(
    val id: String,
    val content: String,
    val userId: String,
    val userName: String,
    val userAvatar: String?,
    val createdAt: String,
)

data class SurahInfo(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
)

data class Verse(
    val number: Int,
    val numberInSurah: Int,
    val text: String,
    val translation: String?,
)

data class PrayerTimes(
    val date: String,
    val location: String?,
    val method: String?,
    val fajr: String, val sunrise: String, val dhuhr: String, val asr: String,
    val sunset: String, val maghrib: String, val isha: String, val midnight: String?,
)

data class PrayerMethod(val id: String, val name: String, val nameAr: String?)

data class NotificationItem(
    val id: String,
    val type: String,
    val title: String,
    val body: String?,
    val isRead: Boolean,
    val createdAt: String,
)

fun JSONObject.toPost(): Post = Post(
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

fun JSONObject.toComment(): Comment = Comment(
    id = optString("id"),
    content = optString("content"),
    userId = optString("userId"),
    userName = optString("userName"),
    userAvatar = optString("userAvatar").ifBlank { null },
    createdAt = optString("createdAt"),
)

fun JSONArray.toPostList(): List<Post> =
    (0 until length()).mapNotNull { optJSONObject(it)?.toPost() }

class Api(private val store: Store) {

    private fun enc(v: String) = URLEncoder.encode(v, "UTF-8")

    suspend fun request(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        auth: Boolean = true,
    ): JSONObject = withContext(Dispatchers.IO) {
        val conn = (URL(API_BASE + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/json")
            if (auth) store.token?.let { setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.let {
            BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
        } ?: ""
        if (code !in 200..299) {
            val msg = runCatching { JSONObject(text).optString("error") }.getOrNull()
                ?.ifBlank { null } ?: "تعذّر تنفيذ الطلب ($code)"
            throw ApiError(code, msg)
        }
        if (text.isBlank()) JSONObject() else JSONObject(text)
    }

    /** جلب نص خام من عنوان مطلق (تفسير/صوتيات من المصادر نفسها التي يستخدمها العميل). */
    suspend fun fetchText(url: String): String = withContext(Dispatchers.IO) {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 30_000
        }
        BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).readText()
    }

    // ---------------- المنشورات (الرئيسية) ----------------
    suspend fun getPosts(page: Int, limit: Int = 20): JSONObject =
        request("/api/posts?page=$page&limit=$limit")

    suspend fun getPost(id: String): Post = request("/api/posts/$id").toPost()

    suspend fun getComments(postId: String, limit: Int = 20, offset: Int = 0): JSONObject =
        request("/api/posts/$postId/comments?limit=$limit&offset=$offset")

    suspend fun addComment(postId: String, content: String) {
        request("/api/posts/$postId/comments", "POST", JSONObject().put("content", content))
    }

    suspend fun likePost(postId: String, action: String) {
        request("/api/posts/$postId/like", "POST", JSONObject().put("action", action))
    }

    suspend fun sharePost(postId: String) {
        request("/api/posts/$postId/share", "POST", JSONObject())
    }

    suspend fun savePost(postId: String) {
        request("/api/posts/$postId/save", "POST", JSONObject())
    }

    suspend fun createPost(title: String, content: String, category: String, source: String?): JSONObject =
        request(
            "/api/posts", "POST",
            JSONObject().put("title", title).put("content", content).put("category", category)
                .apply { if (!source.isNullOrBlank()) put("source", source) },
        )

    // ---------------- المجتمع ----------------
    suspend fun communityFeed(scope: String, category: String?, search: String?, page: Int): JSONObject {
        val sb = StringBuilder("/api/community/feed?scope=$scope&page=$page")
        if (!category.isNullOrBlank() && category != "الكل") sb.append("&category=${enc(category)}")
        if (!search.isNullOrBlank()) sb.append("&search=${enc(search)}")
        return request(sb.toString())
    }

    suspend fun communitySaved(page: Int): JSONObject =
        request("/api/community/saved?page=$page")

    suspend fun communitySearch(q: String): JSONObject =
        request("/api/community/search?q=${enc(q)}")

    suspend fun communityInteraction(postId: String, kind: String, active: Boolean): JSONObject =
        request(
            "/api/community/posts/$postId/interaction", "PUT",
            JSONObject().put("kind", kind).put("active", active),
        )

    suspend fun myPosts(): JSONObject = request("/api/community/me/posts")

    // ---------------- القرآن ----------------
    suspend fun getSurahs(): List<SurahInfo> {
        val arrText = withContext(Dispatchers.IO) {
            val conn = (URL("$API_BASE/api/quran/surahs").openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000; readTimeout = 30_000
                store.token?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).readText()
        }
        val arr = JSONArray(arrText)
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            SurahInfo(
                number = o.optInt("number"),
                name = o.optString("name"),
                englishName = o.optString("englishName"),
                englishNameTranslation = o.optString("englishNameTranslation"),
                revelationType = o.optString("revelationType"),
                numberOfAyahs = o.optInt("numberOfAyahs"),
            )
        }
    }

    suspend fun getSurah(n: Int): Pair<SurahInfo, List<Verse>> {
        val res = request("/api/quran/surahs/$n")
        val info = SurahInfo(
            number = res.optInt("number"),
            name = res.optString("name"),
            englishName = res.optString("englishName"),
            englishNameTranslation = res.optString("englishNameTranslation"),
            revelationType = res.optString("revelationType"),
            numberOfAyahs = res.optInt("numberOfAyahs"),
        )
        val versesArr = res.optJSONArray("verses") ?: JSONArray()
        val verses = (0 until versesArr.length()).map {
            val v = versesArr.getJSONObject(it)
            Verse(
                number = v.optInt("number"),
                numberInSurah = v.optInt("numberInSurah"),
                text = v.optString("text"),
                translation = v.optString("translation").ifBlank { null },
            )
        }
        return info to verses
    }

    suspend fun quranSearch(q: String): JSONArray =
        request("/api/quran/search?q=${enc(q)}").let {
            it.optJSONArray("results") ?: it.optJSONArray("verses") ?: JSONArray()
        }

    suspend fun saveReadingProgress(surah: Int, verse: Int) {
        runCatching {
            request(
                "/api/quran/reading-progress", "PUT",
                JSONObject().put("lastSurah", surah).put("lastVerse", verse),
            )
        }
    }

    // ---------------- الصلاة ----------------
    suspend fun prayerTimes(lat: Double, lon: Double, method: String, date: String): PrayerTimes {
        val res = request(
            "/api/prayer/times?latitude=$lat&longitude=$lon&method=${enc(method)}&date=$date",
            auth = false,
        )
        return PrayerTimes(
            date = res.optString("date"),
            location = res.optString("location").ifBlank { null },
            method = res.optString("method").ifBlank { null },
            fajr = res.optString("fajr"),
            sunrise = res.optString("sunrise"),
            dhuhr = res.optString("dhuhr"),
            asr = res.optString("asr"),
            sunset = res.optString("sunset"),
            maghrib = res.optString("maghrib"),
            isha = res.optString("isha"),
            midnight = res.optString("midnight").ifBlank { null },
        )
    }

    suspend fun prayerMethods(): List<PrayerMethod> {
        val res = request("/api/prayer/methods", auth = false)
        val arr = res.optJSONArray("methods") ?: res.optJSONArray("data") ?: return emptyList()
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            PrayerMethod(
                id = o.optString("id", o.optString("key")),
                name = o.optString("name"),
                nameAr = o.optString("nameAr").ifBlank { null },
            )
        }
    }

    // ---------------- الحساب ----------------
    suspend fun login(email: String, password: String): JSONObject =
        request(
            "/api/auth/login", "POST",
            JSONObject().put("email", email).put("password", password), auth = false,
        )

    suspend fun register(name: String, email: String, password: String): JSONObject =
        request(
            "/api/auth/register", "POST",
            JSONObject().put("name", name).put("email", email).put("password", password),
            auth = false,
        )

    suspend fun me(): RahaUser = request("/api/auth/me").let {
        (it.optJSONObject("user") ?: it).toUser()
    }

    suspend fun updateProfile(name: String) {
        request("/api/auth/update-profile", "PUT", JSONObject().put("name", name))
    }

    suspend fun changePassword(current: String, new: String) {
        request(
            "/api/auth/change-password", "PUT",
            JSONObject().put("currentPassword", current).put("newPassword", new),
        )
    }

    suspend fun forgotPassword(email: String) {
        request("/api/auth/forgot-password", "POST", JSONObject().put("email", email), auth = false)
    }

    suspend fun deleteAccount() {
        request("/api/auth/account", "DELETE")
    }

    // ---------------- اسأل راحة ----------------
    suspend fun askRaha(question: String, history: List<Pair<String, String>>): String {
        val hist = JSONArray()
        history.takeLast(6).forEach { (role, content) ->
            hist.put(JSONObject().put("role", role).put("content", content))
        }
        val res = request(
            "/api/ask-raha", "POST",
            JSONObject().put("question", question).put("history", hist),
        )
        return res.optString("answer")
    }

    // ---------------- الإشعارات والدعم ----------------
    suspend fun notifications(limit: Int = 50): Pair<List<NotificationItem>, Int> {
        val res = request("/api/notifications?limit=$limit")
        val arr = res.optJSONArray("notifications") ?: JSONArray()
        val items = (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            NotificationItem(
                id = o.optString("id"),
                type = o.optString("type"),
                title = o.optString("title"),
                body = o.optString("body").ifBlank { null }
                    ?: o.optString("message").ifBlank { null },
                isRead = o.optBoolean("isRead", o.optBoolean("read")),
                createdAt = o.optString("createdAt"),
            )
        }
        return items to res.optInt("unreadCount")
    }

    suspend fun markNotificationRead(id: String) {
        request("/api/notifications/$id/read", "PATCH", JSONObject())
    }

    suspend fun markAllNotificationsRead() {
        request("/api/notifications/read-all", "POST", JSONObject())
    }

    suspend fun sendSupport(name: String, email: String, type: String, subject: String, message: String) {
        request(
            "/api/support", "POST",
            JSONObject().put("name", name).put("email", email).put("type", type)
                .put("subject", subject).put("message", message),
            auth = false,
        )
    }
}

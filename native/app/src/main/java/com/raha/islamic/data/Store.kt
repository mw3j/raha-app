package com.raha.islamic.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AppSettings(
    val themeId: String = "raha-light",
    val appearance: String = "dark", // system | light | dark — الافتراضي في العميل الحالي: dark
    val fontScale: Float = 1.0f,
    val customPrimary: Long = 0xFF0D2321,
    val customGold: Long = 0xFFD4A373,
)

data class RahaUser(
    val id: String,
    val name: String,
    val email: String,
    val avatar: String?,
    val role: String,
) {
    val isAdmin: Boolean get() = role == "admin" || role == "superadmin"
}

fun JSONObject.toUser(): RahaUser = RahaUser(
    id = optString("id"),
    name = optString("name"),
    email = optString("email"),
    avatar = optString("avatar").ifBlank { null },
    role = optString("role", "user"),
)

/**
 * تخزين محلي يحاكي مفاتيح localStorage في العميل الحالي،
 * مع تشفير رمز الدخول بمفتاح Android Keystore (AES-GCM) — لا يُحفظ نصيًا أبدًا.
 */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("raha_native", Context.MODE_PRIVATE)

    // ---------- الإعدادات ----------
    var settings: AppSettings
        get() = AppSettings(
            themeId = prefs.getString("raha_color_theme", "raha-light") ?: "raha-light",
            appearance = prefs.getString("raha_theme", "dark") ?: "dark",
            fontScale = prefs.getFloat("raha_font_scale", 1.0f),
            customPrimary = prefs.getLong("raha_custom_primary", 0xFF0D2321),
            customGold = prefs.getLong("raha_custom_gold", 0xFFD4A373),
        )
        set(value) {
            prefs.edit()
                .putString("raha_color_theme", value.themeId)
                .putString("raha_theme", value.appearance)
                .putFloat("raha_font_scale", value.fontScale)
                .putLong("raha_custom_primary", value.customPrimary)
                .putLong("raha_custom_gold", value.customGold)
                .apply()
        }

    // ---------- الجلسة ----------
    var user: RahaUser?
        get() = prefs.getString("raha_user", null)?.let {
            runCatching { JSONObject(it).toUser() }.getOrNull()
        }
        set(value) {
            if (value == null) {
                prefs.edit().remove("raha_user").apply()
            } else {
                val json = JSONObject()
                    .put("id", value.id).put("name", value.name).put("email", value.email)
                    .put("avatar", value.avatar ?: "").put("role", value.role)
                prefs.edit().putString("raha_user", json.toString()).apply()
            }
        }

    var token: String?
        get() {
            val blob = prefs.getString("raha_token_enc", null) ?: return null
            return runCatching { decrypt(blob) }.getOrNull()
        }
        set(value) {
            if (value == null) {
                prefs.edit().remove("raha_token_enc").apply()
            } else {
                runCatching { encrypt(value) }.getOrNull()?.let {
                    prefs.edit().putString("raha_token_enc", it).apply()
                }
            }
        }

    fun clearSession() {
        token = null
        user = null
    }

    // ---------- الموقع المحفوظ (raha_location) ----------
    var savedLat: Double
        get() = prefs.getFloat("raha_lat", 21.4225f).toDouble()
        set(v) { prefs.edit().putFloat("raha_lat", v.toFloat()).apply() }
    var savedLon: Double
        get() = prefs.getFloat("raha_lon", 39.8262f).toDouble()
        set(v) { prefs.edit().putFloat("raha_lon", v.toFloat()).apply() }
    var savedPlace: String
        get() = prefs.getString("raha_place", "مكة المكرمة") ?: "مكة المكرمة"
        set(v) { prefs.edit().putString("raha_place", v).apply() }
    var hasLocation: Boolean
        get() = prefs.getBoolean("raha_has_location", false)
        set(v) { prefs.edit().putBoolean("raha_has_location", v).apply() }

    fun clearLocation() {
        prefs.edit().remove("raha_lat").remove("raha_lon").remove("raha_place")
            .putBoolean("raha_has_location", false).apply()
    }

    // ---------- الأذكار: تقدّم يومي ----------
    fun adhkarDone(section: String, day: String): Set<Int> =
        prefs.getStringSet("adhkar_${section}_$day", emptySet())
            ?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()

    fun setAdhkarDone(section: String, day: String, ids: Set<Int>) {
        prefs.edit().putStringSet("adhkar_${section}_$day", ids.map { it.toString() }.toSet()).apply()
    }

    fun adhkarDoneCount(day: String): Int =
        listOf("morning", "evening", "sleep").sumOf { adhkarDone(it, day).size }

    fun clearAdhkar() {
        prefs.edit().apply {
            prefs.all.keys.filter { it.startsWith("adhkar_") }.forEach { remove(it) }
        }.apply()
    }

    // ---------- التسبيح ----------
    fun tasbihCount(dhikr: String): Int = prefs.getInt("tasbih_$dhikr", 0)
    fun setTasbihCount(dhikr: String, value: Int) {
        prefs.edit().putInt("tasbih_$dhikr", value).apply()
    }
    fun tasbihRounds(dhikr: String): Int = prefs.getInt("tasbih_rounds_$dhikr", 0)
    fun setTasbihRounds(dhikr: String, value: Int) {
        prefs.edit().putInt("tasbih_rounds_$dhikr", value).apply()
    }
    fun tasbihTotal(): Int = prefs.getInt("tasbih_total_all", 0)
    fun addTasbihTotal() {
        prefs.edit().putInt("tasbih_total_all", tasbihTotal() + 1).apply()
    }

    // ---------- محفوظات الجهاز (raha_saved_posts) ----------
    fun deviceSavedIds(): Set<String> =
        prefs.getStringSet("raha_saved_posts", emptySet()) ?: emptySet()

    fun setDeviceSavedIds(ids: Set<String>) {
        prefs.edit().putStringSet("raha_saved_posts", ids).apply()
    }

    fun clearFavorites() {
        prefs.edit().remove("raha_saved_posts").apply()
    }

    // ---------- تشفير Keystore ----------
    private fun secretKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey("raha_token_key", null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                "raha_token_key",
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return gen.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val data = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv, Base64.NO_WRAP) + ":" +
            Base64.encodeToString(data, Base64.NO_WRAP)
    }

    private fun decrypt(blob: String): String {
        val parts = blob.split(":")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey(),
            GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)),
        )
        return String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), Charsets.UTF_8)
    }
}

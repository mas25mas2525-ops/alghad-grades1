package com.example.data.remote

import com.example.data.model.SchoolSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

sealed class SyncResult {
    data class Success(val payloadJson: String? = null, val message: String) : SyncResult()
    data class Failure(val message: String) : SyncResult()
}

class SupabaseSyncClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun isConfigured(settings: SchoolSettings): Boolean {
        val url = settings.supabaseUrl.trim().trimEnd('/')
        val key = settings.supabaseKey.trim()
        val code = settings.schoolCode.trim()
        return url.startsWith("http") && key.length > 20 && code.isNotEmpty()
    }

    suspend fun push(settings: SchoolSettings, schoolJson: String): SyncResult =
        withContext(Dispatchers.IO) {
            if (!isConfigured(settings)) {
                return@withContext SyncResult.Failure("أدخل رابط ومفتاح Supabase في الإعدادات أولاً")
            }
            val url = "${settings.supabaseUrl.trim().trimEnd('/')}/rest/v1/school_sync"
            val key = settings.supabaseKey.trim()
            val code = settings.schoolCode.trim().ifBlank { "alghad_dhiqar_01" }
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val bodyJson = JSONObject().apply {
                put("school_code", code)
                put("payload", JSONObject(schoolJson))
                put("updated_at", sdf.format(Date()))
            }
            runCatching {
                val request = Request.Builder()
                    .url(url)
                    .addHeader("apikey", key)
                    .addHeader("Authorization", "Bearer $key")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "resolution=merge-duplicates")
                    .post(bodyJson.toString().toRequestBody(jsonMediaType))
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.isSuccessful) {
                        SyncResult.Success(message = "تم رفع البيانات إلى السحابة بنجاح")
                    } else {
                        SyncResult.Failure("تعذر الرفع للسحابة (رمز ${resp.code}) - تحقق من جدول school_sync")
                    }
                }
            }.getOrElse {
                SyncResult.Failure("خطأ اتصال بالسحابة: تأكد من توفر الإنترنت")
            }
        }

    suspend fun pull(settings: SchoolSettings): SyncResult = withContext(Dispatchers.IO) {
        if (!isConfigured(settings)) {
            return@withContext SyncResult.Failure("أدخل رابط ومفتاح Supabase في الإعدادات أولاً")
        }
        val baseUrl = settings.supabaseUrl.trim().trimEnd('/')
        val key = settings.supabaseKey.trim()
        val code = settings.schoolCode.trim().ifBlank { "alghad_dhiqar_01" }
        val encodedCode = URLEncoder.encode(code, "UTF-8")
        val url = "$baseUrl/rest/v1/school_sync?school_code=eq.$encodedCode&select=payload,updated_at"

        runCatching {
            val request = Request.Builder()
                .url(url)
                .addHeader("apikey", key)
                .addHeader("Authorization", "Bearer $key")
                .get()
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext SyncResult.Failure("تعذر الجلب من السحابة (رمز ${resp.code})")
                }
                val raw = resp.body?.string().orEmpty()
                val arr = JSONArray(raw)
                if (arr.length() > 0) {
                    val payload = arr.getJSONObject(0).optJSONObject("payload")
                    if (payload != null) {
                        return@withContext SyncResult.Success(
                            payloadJson = payload.toString(),
                            message = "تم سحب أحدث البيانات من السحابة"
                        )
                    }
                }
                SyncResult.Failure("لا توجد نسخة محفوظة في السحابة لهذا الرمز بعد")
            }
        }.getOrElse {
            SyncResult.Failure("خطأ اتصال بالسحابة: تأكد من توفر الإنترنت")
        }
    }
}

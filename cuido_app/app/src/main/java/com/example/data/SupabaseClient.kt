package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

data class AuthSessionTokens(
    val userId: String,
    val accessToken: String?,
    val refreshToken: String?
)

class EmailNotConfirmedException(
    val email: String,
    message: String = "Tu correo ($email) aún no está confirmado. Abre el enlace de confirmación que enviamos a tu bandeja o spam, o toca «Reenviar correo»."
) : IllegalStateException(message)

/**
 * Cliente HTTP ligero para Supabase (Auth + PostgREST + Storage) usando SUPABASE_URL y SUPABASE_ANON_KEY.
 * Misma base que la web de Cuido. Si no hay claves configuradas, opera en Modo Demo Local.
 */
class SupabaseClient {

    private val baseUrl: String = normalizeBaseUrl(BuildConfig.SUPABASE_URL)
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY.filter { !it.isWhitespace() }

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") &&
            !baseUrl.contains("tu-proyecto", ignoreCase = true) &&
            !anonKey.startsWith("MY_") &&
            anonKey.length > 20

    private fun normalizeBaseUrl(raw: String): String {
        var url = raw.trim().removeSuffix("/")
        if (url.endsWith("/rest/v1", ignoreCase = true)) {
            url = url.dropLast("/rest/v1".length)
        } else if (url.endsWith("/auth/v1", ignoreCase = true)) {
            url = url.dropLast("/auth/v1".length)
        }
        return url.removeSuffix("/")
    }

    var accessToken: String? = null
        private set
    var refreshToken: String? = null
        private set

    fun restoreSession(access: String?, refresh: String?) {
        accessToken = access?.takeIf { it.isNotBlank() }
        refreshToken = refresh?.takeIf { it.isNotBlank() }
    }

    val hasSession: Boolean
        get() = !accessToken.isNullOrBlank()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun signUp(
        email: String,
        password: String,
        metadata: JSONObject? = null
    ): Result<AuthSessionTokens> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val payload = JSONObject().apply {
                put("email", email)
                put("password", password)
                if (metadata != null) {
                    put("data", metadata)
                }
            }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val lower = body.lowercase()
                    if (resp.code == 422 || lower.contains("already registered") || lower.contains("user already exists") || lower.contains("already been registered")) {
                        throw IllegalStateException("EMAIL_ALREADY_REGISTERED")
                    }
                    if (resp.code == 429 || lower.contains("rate_limit") || lower.contains("rate limit")) {
                        throw IllegalStateException("Demasiados intentos seguidos con correos. Espera un minuto e intenta de nuevo.")
                    }
                    val parsedMsg = runCatching {
                        val errJson = JSONObject(body)
                        errJson.optString("msg").ifBlank { errJson.optString("error_description") }
                    }.getOrNull().orEmpty()
                    throw IllegalStateException(parsedMsg.ifBlank { "Error al crear la cuenta (${resp.code})." })
                }
                val json = JSONObject(body)
                val userObj = json.optJSONObject("user") ?: json
                val sessionObj = json.optJSONObject("session")
                val access = json.optString("access_token")
                    .ifBlank { sessionObj?.optString("access_token").orEmpty() }
                    .takeIf { it.isNotBlank() }
                val refresh = json.optString("refresh_token")
                    .ifBlank { sessionObj?.optString("refresh_token").orEmpty() }
                    .takeIf { it.isNotBlank() }
                val identities = userObj.optJSONArray("identities")
                if (identities != null && identities.length() == 0 && access == null) {
                    throw IllegalStateException("EMAIL_ALREADY_REGISTERED")
                }
                if (access != null) accessToken = access
                if (refresh != null) refreshToken = refresh
                val uid = userObj.optString("id").takeIf { it.isNotBlank() } ?: json.optString("id")
                AuthSessionTokens(uid, access, refresh)
            }
        }
    }

    suspend fun signIn(email: String, password: String): Result<AuthSessionTokens> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val payload = JSONObject().apply {
                put("email", email.trim().lowercase())
                put("password", password)
            }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=password")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val lower = body.lowercase()
                    val errJson = runCatching { JSONObject(body) }.getOrNull()
                    val errCode = errJson?.optString("error_code").orEmpty().lowercase()
                    val msg = errJson?.optString("msg")
                        ?.ifBlank { errJson.optString("error_description") }
                        .orEmpty()
                    when {
                        errCode == "email_not_confirmed" || lower.contains("email not confirmed") -> {
                            throw EmailNotConfirmedException(email.trim().lowercase())
                        }
                        errCode == "invalid_credentials" || lower.contains("invalid login credentials") || lower.contains("invalid_grant") -> {
                            throw IllegalStateException("Correo o contraseña incorrectos.")
                        }
                        resp.code == 429 || lower.contains("rate limit") -> {
                            throw IllegalStateException("Demasiados intentos seguidos. Espera un momento e intenta de nuevo.")
                        }
                        else -> {
                            throw IllegalStateException(msg.ifBlank { "No se pudo iniciar sesión (${resp.code})." })
                        }
                    }
                }
                val json = JSONObject(body)
                val access = json.optString("access_token").takeIf { it.isNotBlank() }
                val refresh = json.optString("refresh_token").takeIf { it.isNotBlank() }
                accessToken = access
                refreshToken = refresh
                val uid = json.optJSONObject("user")?.optString("id") ?: ""
                AuthSessionTokens(uid, access, refresh)
            }
        }
    }

    suspend fun resendConfirmationEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val payload = JSONObject().apply {
                put("type", "signup")
                put("email", email.trim().lowercase())
            }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/resend")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val lower = body.lowercase()
                    if (resp.code == 429 || lower.contains("rate")) {
                        throw IllegalStateException("Espera un minuto antes de volver a reenviar el correo de confirmación.")
                    }
                    throw IllegalStateException("No se pudo reenviar el correo de confirmación (${resp.code}).")
                }
            }
        }
    }

    suspend fun refreshSessionIfNeeded(): Result<AuthSessionTokens> = withContext(Dispatchers.IO) {
        val currentRefresh = refreshToken
        if (!isConfigured || currentRefresh.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("No refresh token"))
        }
        runCatching {
            val payload = JSONObject().apply { put("refresh_token", currentRefresh) }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("Sesión expirada (${resp.code})")
                val json = JSONObject(body)
                val access = json.optString("access_token").takeIf { it.isNotBlank() }
                val refresh = json.optString("refresh_token").takeIf { it.isNotBlank() }
                accessToken = access
                refreshToken = refresh ?: currentRefresh
                val uid = json.optJSONObject("user")?.optString("id") ?: ""
                AuthSessionTokens(uid, access, refreshToken)
            }
        }
    }

    suspend fun sendPasswordRecoveryEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val payload = JSONObject().apply { put("email", email.trim().lowercase()) }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/recover")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    throw IllegalStateException("No se pudo enviar el código de recuperación (${resp.code}): $body")
                }
            }
        }
    }

    suspend fun verifyRecoveryOtpAndResetPassword(
        email: String,
        otpCode: String,
        newPassword: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val verifyPayload = JSONObject().apply {
                put("type", "recovery")
                put("email", email.trim().lowercase())
                put("token", otpCode.trim())
            }
            val verifyReq = Request.Builder()
                .url("$baseUrl/auth/v1/verify")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(verifyPayload.toString().toRequestBody(jsonMedia))
                .build()
            val tokenForUpdate = httpClient.newCall(verifyReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Código inválido o vencido.")
                }
                val json = JSONObject(body)
                json.optString("access_token").takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("No se recibió token de recuperación.")
            }

            val updatePayload = JSONObject().apply { put("password", newPassword) }
            val updateReq = Request.Builder()
                .url("$baseUrl/auth/v1/user")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $tokenForUpdate")
                .addHeader("Content-Type", "application/json")
                .put(updatePayload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(updateReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    throw IllegalStateException("No se pudo actualizar la contraseña: $body")
                }
            }
        }
    }

    suspend fun updateOwnPassword(newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        val token = accessToken?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("Tu sesión expiró. Inicia sesión de nuevo para cambiar la contraseña."))
        runCatching {
            val payload = JSONObject().apply { put("password", newPassword) }
            val req = Request.Builder()
                .url("$baseUrl/auth/v1/user")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .put(payload.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val msg = runCatching { JSONObject(body).optString("msg").ifBlank { JSONObject(body).optString("message") } }
                        .getOrNull().orEmpty()
                    throw IllegalStateException(
                        if (msg.isNotBlank()) msg else "No se pudo actualizar la contraseña (${resp.code})."
                    )
                }
            }
        }
    }

    suspend fun insertRow(table: String, data: JSONObject): Result<JSONArray> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/$table")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer ${accessToken ?: anonKey}")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(data.toString().toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("Supabase insert $table: $body")
                JSONArray(body)
            }
        }
    }

    suspend fun upsertRow(table: String, data: JSONObject, onConflict: String? = null): Result<JSONArray> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
            runCatching {
                val url = if (!onConflict.isNullOrBlank()) {
                    "$baseUrl/rest/v1/$table?on_conflict=$onConflict"
                } else {
                    "$baseUrl/rest/v1/$table"
                }
                val req = Request.Builder()
                    .url(url)
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer ${accessToken ?: anonKey}")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "resolution=merge-duplicates,return=representation")
                    .post(data.toString().toRequestBody(jsonMedia))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) throw IllegalStateException("Supabase upsert $table: $body")
                    JSONArray(body)
                }
            }
        }

    suspend fun updateRow(table: String, filterQuery: String, data: JSONObject): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
            runCatching {
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/$table?$filterQuery")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer ${accessToken ?: anonKey}")
                    .addHeader("Content-Type", "application/json")
                    .patch(data.toString().toRequestBody(jsonMedia))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        throw IllegalStateException("Supabase update $table: $body")
                    }
                }
            }
        }

    suspend fun deleteRow(table: String, filterQuery: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
            runCatching {
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/$table?$filterQuery")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer ${accessToken ?: anonKey}")
                    .delete()
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        throw IllegalStateException("Supabase delete $table: $body")
                    }
                }
            }
        }

    suspend fun fetchRows(table: String, query: String = "select=*"): Result<JSONArray> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
            runCatching {
                val req = Request.Builder()
                    .url("$baseUrl/rest/v1/$table?$query")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer ${accessToken ?: anonKey}")
                    .get()
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) throw IllegalStateException("Supabase select $table: $body")
                    JSONArray(body)
                }
            }
        }

    suspend fun uploadStorageObject(
        bucket: String,
        objectPath: String,
        bytes: ByteArray,
        contentType: String = "image/webp",
        isPublicBucket: Boolean = true
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(IllegalStateException("Demo mode"))
        runCatching {
            val cleanPath = objectPath.trimStart('/')
            val req = Request.Builder()
                .url("$baseUrl/storage/v1/object/$bucket/$cleanPath")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer ${accessToken ?: anonKey}")
                .addHeader("x-upsert", "true")
                .post(bytes.toRequestBody(contentType.toMediaType()))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("Error subiendo archivo a Storage ($bucket): $body")
                }
            }
            if (isPublicBucket) {
                "$baseUrl/storage/v1/object/public/$bucket/$cleanPath"
            } else {
                "$bucket/$cleanPath"
            }
        }
    }

    suspend fun deleteOwnAccount(): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured || accessToken.isNullOrBlank()) {
            return@withContext Result.success(Unit)
        }
        runCatching {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/rpc/delete_own_account")
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post("{}".toRequestBody(jsonMedia))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    throw IllegalStateException("Error al eliminar cuenta en Supabase (${resp.code}): $body")
                }
            }
            accessToken = null
            refreshToken = null
        }
    }

    fun signOut() {
        accessToken = null
        refreshToken = null
    }

    private var realtimeSocket: WebSocket? = null
    private val realtimeRef = AtomicInteger(1)
    private var realtimeScheduler: java.util.concurrent.ScheduledExecutorService? = null
    @Volatile
    private var realtimeWanted: Boolean = false
    private var realtimeCallback: (() -> Unit)? = null

    fun startRealtime(onDatabaseChange: () -> Unit) {
        if (!isConfigured) return
        realtimeWanted = true
        realtimeCallback = onDatabaseChange
        connectRealtimeSocket()
    }

    private fun connectRealtimeSocket() {
        if (!isConfigured || !realtimeWanted) return
        realtimeSocket?.close(1000, "reconnect")
        realtimeSocket = null
        realtimeScheduler?.shutdownNow()
        realtimeScheduler = null

        val wsBase = baseUrl.replaceFirst("https://", "wss://").replaceFirst("http://", "ws://")
        val wsUrl = "$wsBase/realtime/v1/websocket?apikey=$anonKey&vsn=1.0.0"
        val req = Request.Builder().url(wsUrl).build()
        realtimeSocket = httpClient.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val tables = listOf(
                    "profiles",
                    "caregivers",
                    "caregiver_services",
                    "caregiver_verifications",
                    "service_requests",
                    "payments",
                    "payment_settings",
                    "reviews",
                    "community_posts",
                    "post_likes",
                    "post_comments",
                    "conversations",
                    "chat_messages",
                    "stores",
                    "store_products",
                    "store_conversations",
                    "store_chat_messages"
                )
                val changesArr = JSONArray().apply {
                    tables.forEach { t ->
                        put(
                            JSONObject().apply {
                                put("event", "*")
                                put("schema", "public")
                                put("table", t)
                            }
                        )
                    }
                }
                val joinMsg = JSONObject().apply {
                    put("topic", "realtime:public")
                    put("event", "phx_join")
                    put("ref", realtimeRef.getAndIncrement().toString())
                    put("payload", JSONObject().apply {
                        put("config", JSONObject().apply {
                            put("broadcast", JSONObject().put("self", false))
                            put("presence", JSONObject().put("key", ""))
                            put("postgres_changes", changesArr)
                        })
                        accessToken?.takeIf { it.isNotBlank() }?.let { put("access_token", it) }
                    })
                }
                webSocket.send(joinMsg.toString())

                val scheduler = java.util.concurrent.Executors.newSingleThreadScheduledExecutor()
                realtimeScheduler = scheduler
                scheduler.scheduleAtFixedRate({
                    runCatching {
                        val hb = JSONObject().apply {
                            put("topic", "phoenix")
                            put("event", "heartbeat")
                            put("payload", JSONObject())
                            put("ref", realtimeRef.getAndIncrement().toString())
                        }
                        webSocket.send(hb.toString())
                    }
                }, 25, 25, java.util.concurrent.TimeUnit.SECONDS)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching {
                    val json = JSONObject(text)
                    val ev = json.optString("event")
                    if (ev == "postgres_changes") {
                        realtimeCallback?.invoke()
                    } else if (ev == "phx_reply" && json.optString("topic") == "realtime:public") {
                        realtimeCallback?.invoke()
                    }
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                realtimeScheduler?.shutdownNow()
                realtimeScheduler = null
                scheduleRealtimeReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                realtimeScheduler?.shutdownNow()
                realtimeScheduler = null
                scheduleRealtimeReconnect()
            }
        })
    }

    private fun scheduleRealtimeReconnect() {
        if (!realtimeWanted || !isConfigured) return
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor().apply {
            schedule({
                if (realtimeWanted) connectRealtimeSocket()
                shutdown()
            }, 4, java.util.concurrent.TimeUnit.SECONDS)
        }
    }

    fun stopRealtime() {
        realtimeWanted = false
        realtimeCallback = null
        realtimeScheduler?.shutdownNow()
        realtimeScheduler = null
        realtimeSocket?.close(1000, "closed")
        realtimeSocket = null
    }
}

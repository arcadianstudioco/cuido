package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cuido_onboarding_prefs"
)

data class PersistedSession(
    val keepSignedIn: Boolean = true,
    val userEmail: String? = null,
    val userId: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val activeRoleDb: String? = null,
    val cachedProfileJson: String? = null,
    val cachedPetJson: String? = null
)

class OnboardingPreferences(context: Context) {
    private val appContext = context.applicationContext

    val hasCompletedOnboarding: Flow<Boolean> = appContext.onboardingDataStore.data
        .map { prefs -> prefs[KEY_ONBOARDING_COMPLETED] ?: false }

    val profileCompletionCollapsed: Flow<Boolean> = appContext.onboardingDataStore.data
        .map { prefs -> prefs[KEY_PROFILE_COMPLETION_COLLAPSED] ?: true }

    val persistedSession: Flow<PersistedSession> = appContext.onboardingDataStore.data
        .map { prefs ->
            PersistedSession(
                keepSignedIn = prefs[KEY_KEEP_SIGNED_IN] ?: true,
                userEmail = prefs[KEY_SESSION_EMAIL],
                userId = prefs[KEY_SESSION_USER_ID],
                accessToken = prefs[KEY_SESSION_ACCESS_TOKEN],
                refreshToken = prefs[KEY_SESSION_REFRESH_TOKEN],
                activeRoleDb = prefs[KEY_SESSION_ACTIVE_ROLE],
                cachedProfileJson = prefs[KEY_SESSION_PROFILE_JSON],
                cachedPetJson = prefs[KEY_SESSION_PET_JSON]
            )
        }

    suspend fun markOnboardingCompleted() {
        appContext.onboardingDataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setProfileCompletionCollapsed(collapsed: Boolean) {
        appContext.onboardingDataStore.edit { prefs ->
            prefs[KEY_PROFILE_COMPLETION_COLLAPSED] = collapsed
        }
    }

    suspend fun getProfileCompletionCollapsed(): Boolean {
        return appContext.onboardingDataStore.data.first()[KEY_PROFILE_COMPLETION_COLLAPSED] ?: true
    }

    suspend fun saveSession(
        keepSignedIn: Boolean,
        email: String,
        userId: String,
        accessToken: String?,
        refreshToken: String?,
        activeRoleDb: String,
        cachedProfileJson: String? = null,
        cachedPetJson: String? = null
    ) {
        val persistSession = keepSignedIn || email.isNotBlank()
        appContext.onboardingDataStore.edit { prefs ->
            prefs[KEY_KEEP_SIGNED_IN] = persistSession
            if (persistSession) {
                prefs[KEY_SESSION_EMAIL] = email
                prefs[KEY_SESSION_USER_ID] = userId
                if (!accessToken.isNullOrBlank()) prefs[KEY_SESSION_ACCESS_TOKEN] = accessToken
                if (!refreshToken.isNullOrBlank()) prefs[KEY_SESSION_REFRESH_TOKEN] = refreshToken
                prefs[KEY_SESSION_ACTIVE_ROLE] = activeRoleDb
                if (!cachedProfileJson.isNullOrBlank()) prefs[KEY_SESSION_PROFILE_JSON] = cachedProfileJson
                if (!cachedPetJson.isNullOrBlank()) prefs[KEY_SESSION_PET_JSON] = cachedPetJson
            } else {
                prefs.remove(KEY_SESSION_EMAIL)
                prefs.remove(KEY_SESSION_USER_ID)
                prefs.remove(KEY_SESSION_ACCESS_TOKEN)
                prefs.remove(KEY_SESSION_REFRESH_TOKEN)
                prefs.remove(KEY_SESSION_ACTIVE_ROLE)
                prefs.remove(KEY_SESSION_PROFILE_JSON)
                prefs.remove(KEY_SESSION_PET_JSON)
            }
        }
    }

    suspend fun updateActiveRole(roleDb: String, cachedProfileJson: String? = null) {
        appContext.onboardingDataStore.edit { prefs ->
            prefs[KEY_KEEP_SIGNED_IN] = true
            prefs[KEY_SESSION_ACTIVE_ROLE] = roleDb
            if (!cachedProfileJson.isNullOrBlank()) {
                prefs[KEY_SESSION_PROFILE_JSON] = cachedProfileJson
            }
        }
    }

    suspend fun updateCachedProfileAndPet(cachedProfileJson: String?, cachedPetJson: String?) {
        appContext.onboardingDataStore.edit { prefs ->
            if (!cachedProfileJson.isNullOrBlank()) prefs[KEY_SESSION_PROFILE_JSON] = cachedProfileJson
            if (!cachedPetJson.isNullOrBlank()) prefs[KEY_SESSION_PET_JSON] = cachedPetJson
        }
    }

    suspend fun clearSession() {
        appContext.onboardingDataStore.edit { prefs ->
            prefs.remove(KEY_KEEP_SIGNED_IN)
            prefs.remove(KEY_SESSION_EMAIL)
            prefs.remove(KEY_SESSION_USER_ID)
            prefs.remove(KEY_SESSION_ACCESS_TOKEN)
            prefs.remove(KEY_SESSION_REFRESH_TOKEN)
            prefs.remove(KEY_SESSION_ACTIVE_ROLE)
            prefs.remove(KEY_SESSION_PROFILE_JSON)
            prefs.remove(KEY_SESSION_PET_JSON)
        }
    }

    suspend fun loadPersistedAppSnapshot(): String? {
        return appContext.onboardingDataStore.data.first()[KEY_LOCAL_STATE_SNAPSHOT]
    }

    suspend fun savePersistedAppSnapshot(json: String) {
        appContext.onboardingDataStore.edit { prefs ->
            prefs[KEY_LOCAL_STATE_SNAPSHOT] = json
        }
    }

    suspend fun savePendingRegistration(email: String, payloadJson: String) {
        val key = stringPreferencesKey("pending_reg_${email.trim().lowercase()}")
        appContext.onboardingDataStore.edit { prefs ->
            prefs[key] = payloadJson
        }
    }

    suspend fun loadPendingRegistration(email: String): String? {
        val key = stringPreferencesKey("pending_reg_${email.trim().lowercase()}")
        return appContext.onboardingDataStore.data.first()[key]
    }

    suspend fun clearPendingRegistration(email: String) {
        val key = stringPreferencesKey("pending_reg_${email.trim().lowercase()}")
        appContext.onboardingDataStore.edit { prefs ->
            prefs.remove(key)
        }
    }

    val activeAppearanceDb: Flow<String> = appContext.onboardingDataStore.data
        .map { prefs -> prefs[KEY_ACTIVE_APPEARANCE] ?: "light" }

    val activeFontScaleDb: Flow<String> = appContext.onboardingDataStore.data
        .map { prefs -> prefs[KEY_ACTIVE_FONT_SCALE] ?: "normal" }

    suspend fun saveUserSettingsJson(userId: String, json: String, appearanceDb: String, fontScaleDb: String) {
        val key = stringPreferencesKey("user_settings_${userId.trim()}")
        appContext.onboardingDataStore.edit { prefs ->
            prefs[key] = json
            prefs[KEY_ACTIVE_APPEARANCE] = appearanceDb
            prefs[KEY_ACTIVE_FONT_SCALE] = fontScaleDb
        }
    }

    suspend fun loadUserSettingsJson(userId: String): String? {
        val key = stringPreferencesKey("user_settings_${userId.trim()}")
        return appContext.onboardingDataStore.data.first()[key]
    }

    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("has_completed_onboarding")
        private val KEY_PROFILE_COMPLETION_COLLAPSED = booleanPreferencesKey("profile_completion_collapsed")
        private val KEY_KEEP_SIGNED_IN = booleanPreferencesKey("keep_signed_in")
        private val KEY_SESSION_EMAIL = stringPreferencesKey("session_email")
        private val KEY_SESSION_USER_ID = stringPreferencesKey("session_user_id")
        private val KEY_SESSION_ACCESS_TOKEN = stringPreferencesKey("session_access_token")
        private val KEY_SESSION_REFRESH_TOKEN = stringPreferencesKey("session_refresh_token")
        private val KEY_SESSION_ACTIVE_ROLE = stringPreferencesKey("session_active_role")
        private val KEY_SESSION_PROFILE_JSON = stringPreferencesKey("session_profile_json")
        private val KEY_SESSION_PET_JSON = stringPreferencesKey("session_pet_json")
        private val KEY_LOCAL_STATE_SNAPSHOT = stringPreferencesKey("local_state_snapshot")
        private val KEY_ACTIVE_APPEARANCE = stringPreferencesKey("active_appearance_mode")
        private val KEY_ACTIVE_FONT_SCALE = stringPreferencesKey("active_font_scale")
    }
}

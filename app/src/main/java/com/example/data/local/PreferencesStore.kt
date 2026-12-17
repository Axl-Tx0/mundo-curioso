package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "mundo_curioso_prefs")

data class AppPreferences(
    val activeProfileId: String = "esperanza",
    val childName: String = "Esperanza",
    val avatarKey: String = "buho_estrella",
    val soundEnabled: Boolean = true,
    val isDarkTheme: Boolean = true,
    val textScale: Float = 1.0f,
    val remindersEnabled: Boolean = false,
    val momAlertHour: Int = 22, // 12..22 allowed
    val dailyExamEnabled: Boolean = true,
    val dailyExamQuestionCount: Int = 10, // 5..15
    val dailyExamSuggestedHour: Int = 20,
    val dailyExamSuggestedMinute: Int = 30,
    val isPinConfigured: Boolean = false,
    val firstLaunchDate: String = LocalDate.now().toString(),
    val totalMinutesLearned: Long = 0L,
    val completedGuideKeys: Set<String> = emptySet(),
    val linkedMomUid: String = "",
    val configuredGithubRepo: String = ""
)

class PreferencesStore(private val context: Context) {

    companion object {
        fun buildGuideAccountKey(firebaseEmail: String?, username: String?): String {
            val cleanEmail = firebaseEmail?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
            if (cleanEmail != null) return "email:$cleanEmail"
            val cleanUser = username?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
            if (cleanUser != null) return "user:$cleanUser"
            return "guest"
        }
    }

    private object Keys {
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val CHILD_NAME = stringPreferencesKey("child_name")
        val AVATAR_KEY = stringPreferencesKey("avatar_key")
        val JULIET_CHILD_NAME = stringPreferencesKey("juliet_child_name")
        val JULIET_AVATAR_KEY = stringPreferencesKey("juliet_avatar_key")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val MOM_ALERT_HOUR = intPreferencesKey("mom_alert_hour")
        val DAILY_EXAM_ENABLED = booleanPreferencesKey("daily_exam_enabled")
        val DAILY_EXAM_COUNT = intPreferencesKey("daily_exam_count")
        val DAILY_EXAM_HOUR = intPreferencesKey("daily_exam_hour")
        val DAILY_EXAM_MINUTE = intPreferencesKey("daily_exam_minute")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val FIRST_LAUNCH_DATE = stringPreferencesKey("first_launch_date")
        val TOTAL_MINUTES = longPreferencesKey("total_minutes")
        val JULIET_TOTAL_MINUTES = longPreferencesKey("juliet_total_minutes")
        val COMPLETED_GUIDE_KEYS = stringSetPreferencesKey("completed_guide_keys")
        val LINKED_MOM_UID = stringPreferencesKey("linked_mom_uid")
        val CONFIGURED_GITHUB_REPO = stringPreferencesKey("configured_github_repo")
    }

    val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val firstDate = prefs[Keys.FIRST_LAUNCH_DATE] ?: LocalDate.now().toString()
        val profileId = if (prefs[Keys.ACTIVE_PROFILE_ID] == "juliet") "juliet" else "esperanza"
        val resolvedName = if (profileId == "juliet") {
            prefs[Keys.JULIET_CHILD_NAME] ?: "Juliet"
        } else {
            prefs[Keys.CHILD_NAME] ?: "Esperanza"
        }
        val resolvedAvatar = if (profileId == "juliet") {
            prefs[Keys.JULIET_AVATAR_KEY] ?: "libro_magico"
        } else {
            prefs[Keys.AVATAR_KEY] ?: "buho_estrella"
        }
        val resolvedMinutes = if (profileId == "juliet") {
            prefs[Keys.JULIET_TOTAL_MINUTES] ?: 0L
        } else {
            prefs[Keys.TOTAL_MINUTES] ?: 0L
        }
        AppPreferences(
            activeProfileId = profileId,
            childName = resolvedName,
            avatarKey = resolvedAvatar,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            textScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            momAlertHour = (prefs[Keys.MOM_ALERT_HOUR] ?: 22).coerceIn(12, 22),
            dailyExamEnabled = prefs[Keys.DAILY_EXAM_ENABLED] ?: true,
            dailyExamQuestionCount = (prefs[Keys.DAILY_EXAM_COUNT] ?: 10).coerceIn(5, 15),
            dailyExamSuggestedHour = (prefs[Keys.DAILY_EXAM_HOUR] ?: 20).coerceIn(12, 22),
            dailyExamSuggestedMinute = (prefs[Keys.DAILY_EXAM_MINUTE] ?: 30).coerceIn(0, 59),
            isPinConfigured = !prefs[Keys.PIN_HASH].isNullOrEmpty(),
            firstLaunchDate = firstDate,
            totalMinutesLearned = resolvedMinutes,
            completedGuideKeys = prefs[Keys.COMPLETED_GUIDE_KEYS] ?: emptySet(),
            linkedMomUid = prefs[Keys.LINKED_MOM_UID] ?: "",
            configuredGithubRepo = prefs[Keys.CONFIGURED_GITHUB_REPO] ?: ""
        )
    }

    suspend fun ensureInitialized() {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.FIRST_LAUNCH_DATE] == null) {
                prefs[Keys.FIRST_LAUNCH_DATE] = LocalDate.now().toString()
            }
        }
    }

    suspend fun switchActiveProfile(profileId: String) {
        val safeId = if (profileId == "juliet") "juliet" else "esperanza"
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE_ID] = safeId
        }
    }

    suspend fun updateChildProfile(name: String, avatarKey: String) {
        context.dataStore.edit { prefs ->
            val profileId = if (prefs[Keys.ACTIVE_PROFILE_ID] == "juliet") "juliet" else "esperanza"
            if (profileId == "juliet") {
                prefs[Keys.JULIET_CHILD_NAME] = name.trim().ifEmpty { "Juliet" }
                prefs[Keys.JULIET_AVATAR_KEY] = avatarKey
            } else {
                prefs[Keys.CHILD_NAME] = name.trim().ifEmpty { "Esperanza" }
                prefs[Keys.AVATAR_KEY] = avatarKey
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_THEME] = enabled }
    }

    suspend fun setTextScale(scale: Float) {
        context.dataStore.edit { it[Keys.TEXT_SCALE] = scale.coerceIn(0.9f, 1.35f) }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setMomAlertHour(hour: Int) {
        context.dataStore.edit { it[Keys.MOM_ALERT_HOUR] = hour.coerceIn(12, 22) }
    }

    suspend fun updateDailyExamSettings(enabled: Boolean, questionCount: Int, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_EXAM_ENABLED] = enabled
            prefs[Keys.DAILY_EXAM_COUNT] = questionCount.coerceIn(5, 15)
            prefs[Keys.DAILY_EXAM_HOUR] = hour.coerceIn(12, 22)
            prefs[Keys.DAILY_EXAM_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun addLearningMinutes(minutes: Long) {
        if (minutes <= 0) return
        context.dataStore.edit { prefs ->
            val profileId = if (prefs[Keys.ACTIVE_PROFILE_ID] == "juliet") "juliet" else "esperanza"
            val key = if (profileId == "juliet") Keys.JULIET_TOTAL_MINUTES else Keys.TOTAL_MINUTES
            val current = prefs[key] ?: 0L
            prefs[key] = current + minutes
        }
    }

    suspend fun markGuideCompleted(accountKey: String) {
        val clean = accountKey.trim().lowercase().ifBlank { "guest" }
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_GUIDE_KEYS] ?: emptySet()
            prefs[Keys.COMPLETED_GUIDE_KEYS] = current + clean
        }
    }

    suspend fun setLinkedMomUid(momUid: String) {
        val clean = momUid.trim()
        context.dataStore.edit { prefs ->
            prefs[Keys.LINKED_MOM_UID] = clean
        }
    }

    suspend fun setConfiguredGithubRepo(repo: String) {
        val clean = repo.trim()
        context.dataStore.edit { prefs ->
            prefs[Keys.CONFIGURED_GITHUB_REPO] = clean
        }
    }

    suspend fun setConfiguredGithubRepo(repo: String) {
        val clean = repo.trim()
        context.dataStore.edit { prefs ->
            prefs[Keys.CONFIGURED_GITHUB_REPO] = clean
        }
    }

    suspend fun savePin(pin: String) {
        val salt = generateSalt()
        val hash = sha256("$salt:$pin")
        context.dataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.PIN_HASH] = hash
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.dataStore.data.first()
        val salt = prefs[Keys.PIN_SALT] ?: return false
        val expected = prefs[Keys.PIN_HASH] ?: return false
        return sha256("$salt:$pin") == expected
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}

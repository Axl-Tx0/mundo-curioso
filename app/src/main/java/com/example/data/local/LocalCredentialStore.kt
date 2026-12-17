package com.example.data.local

import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.nio.CharBuffer
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

private val Context.credentialDataStore by preferencesDataStore(name = "mundo_curioso_credentials")

data class LocalUsernameAccount(
    val username: String,
    val displayName: String,
    val role: String, // "student" | "mom_tutor" | "admin"
    val status: String, // "ACTIVA" | "SUSPENDIDA"
    val saltHex: String,
    val passwordHashHex: String,
    val selfChangeSaltHex: String = "",
    val adminCapabilitySaltHex: String = "",
    val mustChangePassword: Boolean = true,
    val failedAttempts: Int = 0,
    val lockedUntilEpochMs: Long = 0L,
    val providedByEmail: String = "axeldelvalle737@gmail.com",
    val createdByUsername: String = ""
)

data class ActiveUsernameSession(
    val username: String,
    val displayName: String,
    val role: String,
    val mustChangePassword: Boolean,
    val providedByEmail: String,
    val adminCapabilitySecretHex: String = "",
    val activitySyncSecretHex: String = ""
)

data class ProvisionedCredentialBundle(
    val account: LocalUsernameAccount,
    val selfChangeVerifierHex: String,
    val capabilityVerifierHex: String
)

data class PasswordChangeOutcome(
    val session: ActiveUsernameSession,
    val updatedAccount: LocalUsernameAccount,
    val oldSelfChangeSecretHex: String,
    val newSelfChangeVerifierHex: String,
    val newCapabilityVerifierHex: String
)

sealed interface UsernameAuthResult {
    data class Success(val session: ActiveUsernameSession) : UsernameAuthResult
    data class Failure(val message: String) : UsernameAuthResult
}

class LocalCredentialStore(private val context: Context) {

    private object Keys {
        val ACCOUNTS_JSON = stringPreferencesKey("provisioned_accounts_json")
        val ACTIVE_SESSION_JSON = stringPreferencesKey("active_username_session_json")
    }

    companion object {
        const val PROVIDER_ADMIN_EMAIL = "axeldelvalle737@gmail.com"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val KEY_LENGTH_BITS = 256
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L
        val usernameRegex = Regex("^[a-z0-9._-]{4,24}$")

        fun sha256Hex(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return bytesToHex(digest)
        }

        fun hashPassword(password: CharArray, saltHex: String): String {
            val saltBytes = hexToBytes(saltHex)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    val spec = PBEKeySpec(password, saltBytes, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
                    val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    val encoded = factory.generateSecret(spec).encoded
                    spec.clearPassword()
                    return bytesToHex(encoded)
                } catch (_: NoSuchAlgorithmException) {
                    // Fall through to pure HmacSHA256 RFC 2898 PBKDF2 below
                }
            }
            return hashPasswordWithMacFallback(password, saltBytes)
        }

        internal fun hashPasswordWithMacFallback(password: CharArray, saltBytes: ByteArray): String {
            val charBuf = CharBuffer.wrap(password)
            val byteBuf = Charsets.UTF_8.encode(charBuf)
            val passwordBytes = ByteArray(byteBuf.remaining())
            byteBuf.get(passwordBytes)
            if (byteBuf.hasArray()) {
                byteBuf.array().fill(0)
            }
            return try {
                val mac = Mac.getInstance("HmacSHA256")
                mac.init(SecretKeySpec(passwordBytes, "HmacSHA256"))
                val blockIndex = byteArrayOf(0, 0, 0, 1)
                mac.update(saltBytes)
                var u = mac.doFinal(blockIndex)
                val derived = u.copyOf()
                for (iter in 2..PBKDF2_ITERATIONS) {
                    u = mac.doFinal(u)
                    for (j in derived.indices) {
                        derived[j] = (derived[j].toInt() xor u[j].toInt()).toByte()
                    }
                }
                bytesToHex(derived)
            } finally {
                passwordBytes.fill(0)
            }
        }

        fun generateSaltHex(): String {
            val bytes = ByteArray(16)
            SecureRandom().nextBytes(bytes)
            return bytesToHex(bytes)
        }

        private fun bytesToHex(bytes: ByteArray): String =
            bytes.joinToString("") { "%02x".format(it) }

        private fun hexToBytes(hex: String): ByteArray {
            val clean = hex.trim()
            if (clean.length % 2 != 0) return ByteArray(0)
            return ByteArray(clean.length / 2) { idx ->
                clean.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
            }
        }
    }

    val accountsFlow: Flow<List<LocalUsernameAccount>> = context.credentialDataStore.data.map { prefs ->
        decodeAccounts(prefs[Keys.ACCOUNTS_JSON])
    }

    val activeSessionFlow: Flow<ActiveUsernameSession?> = context.credentialDataStore.data.map { prefs ->
        decodeSession(prefs[Keys.ACTIVE_SESSION_JSON])
    }

    suspend fun provisionAccount(
        rawUsername: String,
        displayName: String,
        rawPassword: String,
        role: String,
        providedByEmail: String = PROVIDER_ADMIN_EMAIL,
        mustChangePassword: Boolean = true,
        createdByUsername: String = ""
    ): Result<LocalUsernameAccount> = provisionAccountWithVerifiers(
        rawUsername = rawUsername,
        displayName = displayName,
        rawPassword = rawPassword,
        role = role,
        providedByEmail = providedByEmail,
        mustChangePassword = mustChangePassword,
        createdByUsername = createdByUsername
    ).map { it.account }

    suspend fun provisionAccountWithVerifiers(
        rawUsername: String,
        displayName: String,
        rawPassword: String,
        role: String,
        providedByEmail: String = PROVIDER_ADMIN_EMAIL,
        mustChangePassword: Boolean = true,
        createdByUsername: String = ""
    ): Result<ProvisionedCredentialBundle> {
        val username = rawUsername.trim().lowercase()
        if (!usernameRegex.matches(username)) {
            return Result.failure(IllegalArgumentException("El usuario debe tener 4 a 24 caracteres (letras minúsculas, números, punto o guion)."))
        }
        if (rawPassword.length < 6 || rawPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres."))
        }
        val cleanName = displayName.trim().ifBlank { username }.take(80)
        val cleanRole = if (role in listOf("student", "mom_tutor", "admin")) role else "student"
        val cleanActor = createdByUsername.trim().lowercase().takeIf { usernameRegex.matches(it) } ?: ""

        val salt = generateSaltHex()
        val hash = hashPassword(rawPassword.toCharArray(), salt)

        val selfChangeSalt = generateSaltHex()
        val selfChangeSecret = hashPassword(rawPassword.toCharArray(), selfChangeSalt)
        val selfChangeVerifier = sha256Hex(selfChangeSecret)

        val adminCapSalt = if (cleanRole == "admin") generateSaltHex() else ""
        val adminCapVerifier = if (cleanRole == "admin") {
            val secret = hashPassword(rawPassword.toCharArray(), adminCapSalt)
            sha256Hex(secret)
        } else {
            ""
        }

        val account = LocalUsernameAccount(
            username = username,
            displayName = cleanName,
            role = cleanRole,
            status = "ACTIVA",
            saltHex = salt,
            passwordHashHex = hash,
            selfChangeSaltHex = selfChangeSalt,
            adminCapabilitySaltHex = adminCapSalt,
            mustChangePassword = mustChangePassword,
            failedAttempts = 0,
            lockedUntilEpochMs = 0L,
            providedByEmail = providedByEmail.ifBlank { PROVIDER_ADMIN_EMAIL },
            createdByUsername = cleanActor
        )

        context.credentialDataStore.edit { prefs ->
            val current = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableList()
            current.removeAll { it.username == username }
            current.add(0, account)
            prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(current)
        }
        return Result.success(
            ProvisionedCredentialBundle(
                account = account,
                selfChangeVerifierHex = selfChangeVerifier,
                capabilityVerifierHex = adminCapVerifier
            )
        )
    }

    suspend fun importOrMergeAccounts(remoteAccounts: List<LocalUsernameAccount>) {
        if (remoteAccounts.isEmpty()) return
        context.credentialDataStore.edit { prefs ->
            val map = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).associateBy { it.username }.toMutableMap()
            remoteAccounts.forEach { remote ->
                if (usernameRegex.matches(remote.username) && remote.saltHex.isNotBlank() && remote.passwordHashHex.isNotBlank()) {
                    val existing = map[remote.username]
                    val keepLock = existing != null && existing.passwordHashHex == remote.passwordHashHex
                    map[remote.username] = remote.copy(
                        failedAttempts = if (keepLock) existing.failedAttempts else 0,
                        lockedUntilEpochMs = if (keepLock) existing.lockedUntilEpochMs else 0L
                    )
                }
            }
            prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(map.values.toList())
            val active = decodeSession(prefs[Keys.ACTIVE_SESSION_JSON])
            if (active != null && map[active.username]?.status == "SUSPENDIDA") {
                prefs.remove(Keys.ACTIVE_SESSION_JSON)
            }
        }
    }

    suspend fun setAccountStatus(username: String, newStatus: String) {
        val norm = username.trim().lowercase()
        val safeStatus = if (newStatus == "SUSPENDIDA") "SUSPENDIDA" else "ACTIVA"
        context.credentialDataStore.edit { prefs ->
            val updated = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).map { acc ->
                if (acc.username == norm) acc.copy(status = safeStatus) else acc
            }
            prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(updated)
            val active = decodeSession(prefs[Keys.ACTIVE_SESSION_JSON])
            if (active?.username == norm && safeStatus == "SUSPENDIDA") {
                prefs.remove(Keys.ACTIVE_SESSION_JSON)
            }
        }
    }

    suspend fun signIn(rawUsername: String, rawPassword: String): UsernameAuthResult {
        val username = rawUsername.trim().lowercase()
        if (username.isBlank() || rawPassword.isEmpty()) {
            return UsernameAuthResult.Failure("Ingresa tu usuario y contraseña.")
        }

        val prefs = context.credentialDataStore.data.first()
        val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableList()
        val idx = accounts.indexOfFirst { it.username == username }
        if (idx < 0) {
            return UsernameAuthResult.Failure(
                "Usuario '@$username' no encontrado. Verifica que esté bien escrito y conectado a internet, o pide al administrador que lo cree."
            )
        }

        val acc = accounts[idx]
        if (acc.status != "ACTIVA") {
            return UsernameAuthResult.Failure("Esta cuenta está suspendida. Consulta con el administrador.")
        }

        val now = System.currentTimeMillis()
        if (acc.lockedUntilEpochMs > now) {
            val remainingSec = ((acc.lockedUntilEpochMs - now) / 1000L).coerceAtLeast(1L)
            return UsernameAuthResult.Failure("Demasiados intentos. Espera $remainingSec segundos para volver a intentar.")
        }

        val candidateHash = hashPassword(rawPassword.toCharArray(), acc.saltHex)
        val matches = MessageDigest.isEqual(
            candidateHash.toByteArray(Charsets.UTF_8),
            acc.passwordHashHex.toByteArray(Charsets.UTF_8)
        )

        if (!matches) {
            val fails = acc.failedAttempts + 1
            val lockUntil = if (fails >= MAX_FAILED_ATTEMPTS) now + LOCKOUT_DURATION_MS else 0L
            accounts[idx] = acc.copy(
                failedAttempts = if (fails >= MAX_FAILED_ATTEMPTS) 0 else fails,
                lockedUntilEpochMs = lockUntil
            )
            context.credentialDataStore.edit { p ->
                p[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
            }
            return if (lockUntil > 0L) {
                UsernameAuthResult.Failure("Contraseña incorrecta. Por seguridad espera 30 segundos antes de intentar otra vez.")
            } else {
                UsernameAuthResult.Failure("Usuario o contraseña incorrectos.")
            }
        }

        val capSecret = if (acc.role == "admin" && acc.adminCapabilitySaltHex.isNotBlank()) {
            hashPassword(rawPassword.toCharArray(), acc.adminCapabilitySaltHex)
        } else {
            ""
        }
        val resolvedSelfSalt = acc.selfChangeSaltHex.ifBlank { acc.saltHex }
        val syncSecret = if (resolvedSelfSalt.isNotBlank()) {
            hashPassword(rawPassword.toCharArray(), resolvedSelfSalt)
        } else {
            ""
        }

        accounts[idx] = acc.copy(failedAttempts = 0, lockedUntilEpochMs = 0L)
        val session = ActiveUsernameSession(
            username = acc.username,
            displayName = acc.displayName,
            role = acc.role,
            mustChangePassword = acc.mustChangePassword,
            providedByEmail = acc.providedByEmail,
            adminCapabilitySecretHex = capSecret,
            activitySyncSecretHex = syncSecret
        )
        context.credentialDataStore.edit { p ->
            p[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
            p[Keys.ACTIVE_SESSION_JSON] = encodeSession(session)
        }
        return UsernameAuthResult.Success(session)
    }

    suspend fun changeOwnPassword(
        username: String,
        currentPassword: String,
        newPassword: String
    ): Result<ActiveUsernameSession> = changeOwnPasswordWithOutcome(
        username = username,
        currentPassword = currentPassword,
        newPassword = newPassword
    ).map { it.session }

    suspend fun changeOwnPasswordWithOutcome(
        username: String,
        currentPassword: String,
        newPassword: String
    ): Result<PasswordChangeOutcome> {
        val norm = username.trim().lowercase()
        if (newPassword.length < 6 || newPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres."))
        }
        val prefs = context.credentialDataStore.data.first()
        val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableList()
        val idx = accounts.indexOfFirst { it.username == norm }
        if (idx < 0) return Result.failure(IllegalStateException("Usuario no encontrado."))

        val acc = accounts[idx]
        val currentHash = hashPassword(currentPassword.toCharArray(), acc.saltHex)
        val matches = MessageDigest.isEqual(
            currentHash.toByteArray(Charsets.UTF_8),
            acc.passwordHashHex.toByteArray(Charsets.UTF_8)
        )
        if (!matches) {
            return Result.failure(IllegalArgumentException("La contraseña actual no coincide."))
        }

        val oldSelfSecret = if (acc.selfChangeSaltHex.isNotBlank()) {
            hashPassword(currentPassword.toCharArray(), acc.selfChangeSaltHex)
        } else {
            ""
        }

        val newSalt = generateSaltHex()
        val newHash = hashPassword(newPassword.toCharArray(), newSalt)
        val newSelfSalt = generateSaltHex()
        val newSelfSecret = hashPassword(newPassword.toCharArray(), newSelfSalt)
        val newSelfVerifier = sha256Hex(newSelfSecret)

        val newCapSalt = if (acc.role == "admin") generateSaltHex() else ""
        val newCapSecret = if (acc.role == "admin") hashPassword(newPassword.toCharArray(), newCapSalt) else ""
        val newCapVerifier = if (acc.role == "admin") sha256Hex(newCapSecret) else ""

        val updatedAcc = acc.copy(
            saltHex = newSalt,
            passwordHashHex = newHash,
            selfChangeSaltHex = newSelfSalt,
            adminCapabilitySaltHex = newCapSalt,
            mustChangePassword = false,
            failedAttempts = 0,
            lockedUntilEpochMs = 0L
        )
        accounts[idx] = updatedAcc
        val newSession = ActiveUsernameSession(
            username = updatedAcc.username,
            displayName = updatedAcc.displayName,
            role = updatedAcc.role,
            mustChangePassword = false,
            providedByEmail = updatedAcc.providedByEmail,
            adminCapabilitySecretHex = newCapSecret,
            activitySyncSecretHex = newSelfSecret
        )
        context.credentialDataStore.edit { p ->
            p[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
            p[Keys.ACTIVE_SESSION_JSON] = encodeSession(newSession)
        }
        return Result.success(
            PasswordChangeOutcome(
                session = newSession,
                updatedAccount = updatedAcc,
                oldSelfChangeSecretHex = oldSelfSecret,
                newSelfChangeVerifierHex = newSelfVerifier,
                newCapabilityVerifierHex = newCapVerifier
            )
        )
    }

    suspend fun resetPasswordByAdminWithVerifiers(
        rawUsername: String,
        newRawPassword: String,
        requireChangeOnNextLogin: Boolean = true
    ): Result<ProvisionedCredentialBundle> {
        val norm = rawUsername.trim().lowercase()
        if (!usernameRegex.matches(norm)) {
            return Result.failure(IllegalArgumentException("Nombre de usuario inválido."))
        }
        if (newRawPassword.length < 6 || newRawPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres."))
        }

        val prefs = context.credentialDataStore.data.first()
        val accounts = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).toMutableList()
        val idx = accounts.indexOfFirst { it.username == norm }
        if (idx < 0) {
            return Result.failure(IllegalStateException("Usuario '@$norm' no encontrado en este dispositivo."))
        }

        val acc = accounts[idx]
        val newSalt = generateSaltHex()
        val newHash = hashPassword(newRawPassword.toCharArray(), newSalt)

        val newSelfSalt = generateSaltHex()
        val newSelfSecret = hashPassword(newRawPassword.toCharArray(), newSelfSalt)
        val newSelfVerifier = sha256Hex(newSelfSecret)

        val newCapSalt = if (acc.role == "admin") generateSaltHex() else ""
        val newCapSecret = if (acc.role == "admin") hashPassword(newRawPassword.toCharArray(), newCapSalt) else ""
        val newCapVerifier = if (acc.role == "admin") sha256Hex(newCapSecret) else ""

        val updatedAcc = acc.copy(
            status = "ACTIVA",
            saltHex = newSalt,
            passwordHashHex = newHash,
            selfChangeSaltHex = newSelfSalt,
            adminCapabilitySaltHex = newCapSalt,
            mustChangePassword = requireChangeOnNextLogin,
            failedAttempts = 0,
            lockedUntilEpochMs = 0L
        )
        accounts[idx] = updatedAcc

        context.credentialDataStore.edit { p ->
            p[Keys.ACCOUNTS_JSON] = encodeAccounts(accounts)
            val active = decodeSession(p[Keys.ACTIVE_SESSION_JSON])
            if (active != null && active.username == norm) {
                p[Keys.ACTIVE_SESSION_JSON] = encodeSession(
                    active.copy(
                        mustChangePassword = requireChangeOnNextLogin,
                        adminCapabilitySecretHex = newCapSecret,
                        activitySyncSecretHex = newSelfSecret
                    )
                )
            }
        }
        return Result.success(
            ProvisionedCredentialBundle(
                account = updatedAcc,
                selfChangeVerifierHex = newSelfVerifier,
                capabilityVerifierHex = newCapVerifier
            )
        )
    }

    suspend fun deleteAccount(rawUsername: String) {
        val norm = rawUsername.trim().lowercase()
        context.credentialDataStore.edit { prefs ->
            val filtered = decodeAccounts(prefs[Keys.ACCOUNTS_JSON]).filterNot { it.username == norm }
            prefs[Keys.ACCOUNTS_JSON] = encodeAccounts(filtered)
            val active = decodeSession(prefs[Keys.ACTIVE_SESSION_JSON])
            if (active?.username == norm) {
                prefs.remove(Keys.ACTIVE_SESSION_JSON)
            }
        }
    }

    suspend fun signOutUsername() {
        context.credentialDataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_SESSION_JSON)
        }
    }

    private fun decodeAccounts(raw: String?): List<LocalUsernameAccount> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val uname = obj.optString("username", "")
                if (uname.isBlank()) return@mapNotNull null
                LocalUsernameAccount(
                    username = uname,
                    displayName = obj.optString("displayName", uname),
                    role = obj.optString("role", "student"),
                    status = obj.optString("status", "ACTIVA"),
                    saltHex = obj.optString("saltHex", ""),
                    passwordHashHex = obj.optString("passwordHashHex", ""),
                    selfChangeSaltHex = obj.optString("selfChangeSaltHex", ""),
                    adminCapabilitySaltHex = obj.optString("adminCapabilitySaltHex", ""),
                    mustChangePassword = obj.optBoolean("mustChangePassword", false),
                    failedAttempts = obj.optInt("failedAttempts", 0),
                    lockedUntilEpochMs = obj.optLong("lockedUntilEpochMs", 0L),
                    providedByEmail = obj.optString("providedByEmail", PROVIDER_ADMIN_EMAIL),
                    createdByUsername = obj.optString("createdByUsername", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeAccounts(list: List<LocalUsernameAccount>): String {
        val arr = JSONArray()
        list.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("username", acc.username)
                    put("displayName", acc.displayName)
                    put("role", acc.role)
                    put("status", acc.status)
                    put("saltHex", acc.saltHex)
                    put("passwordHashHex", acc.passwordHashHex)
                    put("selfChangeSaltHex", acc.selfChangeSaltHex)
                    put("adminCapabilitySaltHex", acc.adminCapabilitySaltHex)
                    put("mustChangePassword", acc.mustChangePassword)
                    put("failedAttempts", acc.failedAttempts)
                    put("lockedUntilEpochMs", acc.lockedUntilEpochMs)
                    put("providedByEmail", acc.providedByEmail)
                    put("createdByUsername", acc.createdByUsername)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeSession(raw: String?): ActiveUsernameSession? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val uname = obj.optString("username", "")
            if (uname.isBlank()) null
            else ActiveUsernameSession(
                username = uname,
                displayName = obj.optString("displayName", uname),
                role = obj.optString("role", "student"),
                mustChangePassword = obj.optBoolean("mustChangePassword", false),
                providedByEmail = obj.optString("providedByEmail", PROVIDER_ADMIN_EMAIL),
                adminCapabilitySecretHex = obj.optString("adminCapabilitySecretHex", ""),
                activitySyncSecretHex = obj.optString("activitySyncSecretHex", "")
            )
        }.getOrNull()
    }

    private fun encodeSession(session: ActiveUsernameSession): String =
        JSONObject().apply {
            put("username", session.username)
            put("displayName", session.displayName)
            put("role", session.role)
            put("mustChangePassword", session.mustChangePassword)
            put("providedByEmail", session.providedByEmail)
            put("adminCapabilitySecretHex", session.adminCapabilitySecretHex)
            put("activitySyncSecretHex", session.activitySyncSecretHex)
        }.toString()
}

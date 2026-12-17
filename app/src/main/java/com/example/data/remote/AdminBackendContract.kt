package com.example.data.remote

/**
 * Integration contracts for optional remote two-phone sync, FCM push notifications,
 * and server-verified role administration (Section 12 SEXIES & 12 NONIES).
 *
 * IMPORTANT: Local-first mode works completely offline on this device.
 * Remote sync & role administration require deploying Firebase Auth, Cloud Firestore,
 * Firebase Cloud Messaging, and Cloud Functions with Firebase Admin SDK (see backend/).
 */
enum class UserRole(val id: String, val label: String, val summary: String) {
    PRINCIPAL_ADMIN(
        "principal_admin",
        "Administrador principal",
        "Control total de configuración, nombramiento y retiro de administradores secundarios, gestión de cuentas y auditoría."
    ),
    ADMIN(
        "admin",
        "Administrador",
        "Gestiona cuentas y permisos delegados; no puede quitar ni reemplazar al administrador principal ni elevar sus propios privilegios."
    ),
    MOM_TUTOR(
        "mom_tutor",
        "Madre / Tutor",
        "Accede al Panel para Mamá únicamente de perfiles infantiles vinculados mediante autorización familiar."
    ),
    STUDENT(
        "student",
        "Alumna",
        "Accede a actividades, juegos, cuentos, retos y su propio progreso. Nunca accede a administración ni solucionarios."
    )
}

enum class AccountStatus(val label: String) {
    ACTIVA("Activa"),
    INVITACION_PENDIENTE("Invitación pendiente"),
    SUSPENDIDA("Suspendida")
}

data class BackendIntegrationStatus(
    val isFirebaseConfigured: Boolean = true,
    val isAdminFunctionsDeployed: Boolean = false,
    val isTwoPhoneFcmReady: Boolean = false,
    val initialPrincipalAdminEmail: String = "axeldelvalle737@gmail.com"
)

data class EmailAccountDraft(
    val email: String,
    val displayName: String,
    val role: UserRole
)

data class UsernameAccountDraft(
    val rawUsername: String,
    val displayName: String,
    val role: UserRole
) {
    val normalizedUsername: String
        get() = rawUsername.trim().lowercase()
}

data class AdminAuditEntry(
    val timestampLabel: String,
    val actor: String,
    val action: String,
    val target: String
)

object AdminInputValidator {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val usernameRegex = Regex("^[a-z0-9._-]{4,24}$")

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isBlank() -> "Ingresa un correo electrónico válido."
            !emailRegex.matches(trimmed) -> "El formato del correo electrónico no es válido."
            else -> null
        }
    }

    fun validateUsername(username: String): String? {
        val norm = username.trim().lowercase()
        return when {
            norm.isBlank() -> "Ingresa un nombre de usuario."
            !usernameRegex.matches(norm) -> "Usa entre 4 y 24 caracteres (letras, números, punto o guion)."
            else -> null
        }
    }
}

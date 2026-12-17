package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.LocalUsernameAccount
import com.example.data.model.CustomMomActivityEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val PRINCIPAL_ADMIN_EMAIL = "axeldelvalle737@gmail.com"
        private val validIdRegex = Regex("^[a-zA-Z0-9_\\-]{1,128}$")

        fun isAuthorizedPrincipalAdminEmail(email: String?, isEmailVerified: Boolean): Boolean {
            return isEmailVerified &&
                email?.trim()?.equals(PRINCIPAL_ADMIN_EMAIL, ignoreCase = true) == true
        }
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google antes de acceder a Firestore.")

    private fun isPrincipalAdminUser(): Boolean {
        val user = auth.currentUser ?: return false
        return isAuthorizedPrincipalAdminEmail(user.email, user.isEmailVerified)
    }

    fun observeUserAccount(uid: String): Flow<UserAccountDoc?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserAccountDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeOwnChildProfile(childUid: String): Flow<ChildProfileSyncDoc?> = flow {
        val path = "child_profiles/$childUid"
        emitAll(
            db.collection("child_profiles").document(childUid)
                .snapshots()
                .map { snap -> snap.toObject(ChildProfileSyncDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == childUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLinkedChildren(momUid: String): Flow<List<ChildProfileSyncDoc>> = flow {
        val path = "child_profiles"
        emitAll(
            db.collection("child_profiles")
                .whereEqualTo("linkedMomUid", momUid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChildProfileSyncDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == momUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMomInvites(momUid: String): Flow<List<FamilyInviteDoc>> = flow {
        val path = "family_invites"
        emitAll(
            db.collection("family_invites")
                .whereEqualTo("momUid", momUid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyInviteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == momUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMomActivitiesForChild(childUid: String): Flow<List<SyncedMomActivityDoc>> = flow {
        val path = "child_profiles/$childUid/mom_activities"
        emitAll(
            db.collection("child_profiles").document(childUid)
                .collection("mom_activities")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SyncedMomActivityDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == childUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminEntry(uid: String): Flow<AdminEntryDoc?> = flow {
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(AdminEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeManagedAccounts(uid: String): Flow<List<ManagedAccountDoc>> = flow {
        val path = "managed_accounts"
        emitAll(
            db.collection("managed_accounts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ManagedAccountDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAdminAuditLogs(uid: String): Flow<List<AdminAuditLogDoc>> = flow {
        val path = "admin_audit_logs"
        emitAll(
            db.collection("admin_audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminAuditLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeApprovedTutorEntry(emailLower: String): Flow<ApprovedTutorDoc?> = flow {
        val clean = emailLower.trim().lowercase()
        val path = "approved_tutors/$clean"
        if (clean.length < 3 || clean.contains('/') || clean.contains(' ')) {
            emit(null)
            return@flow
        }
        emitAll(
            db.collection("approved_tutors").document(clean)
                .snapshots()
                .map { snap ->
                    snap.toObject(ApprovedTutorDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(null)
                }
        )
    }

    fun observeAllStudentActivityReports(): Flow<List<StudentActivityReportDoc>> = flow {
        val path = "student_activity_reports"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentActivityReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLinkedStudentActivityReports(momUid: String): Flow<List<StudentActivityReportDoc>> = flow {
        val path = "student_activity_reports"
        emitAll(
            db.collection(path)
                .whereEqualTo("linkedMomUid", momUid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentActivityReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == momUid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserDocument(preferredRole: String = "student"): Result<UserAccountDoc> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Usuario no autenticado.")
            val uid = user.uid
            require(validIdRegex.matches(uid)) { "UID inválido." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val safeEmail = (user.email ?: "cuenta@mundocurioso.local").trim().take(200).ifBlank { "cuenta@mundocurioso.local" }
            val safeName = (user.displayName ?: "Exploradora").trim().take(100).ifBlank { "Exploradora" }
            val existing = docRef.get().await()

            if (!existing.exists()) {
                val resolvedRole = when {
                    isPrincipalAdminUser() -> "principal_admin"
                    preferredRole in listOf("student", "mom_tutor") -> preferredRole
                    else -> "student"
                }
                val payload = mapOf(
                    "userId" to uid,
                    "email" to safeEmail,
                    "displayName" to safeName,
                    "role" to resolvedRole,
                    "status" to "ACTIVA",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val saved = docRef.get().await().toObject(UserAccountDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserAccountDoc(userId = uid, email = safeEmail, displayName = safeName)
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncChildProfile(
        childUid: String,
        payload: ChildProfileSyncPayload,
        linkedMomUidOverride: String? = null
    ): Result<Unit> {
        var docPath = "child_profiles/$childUid"
        return try {
            val uid = requireUserId()
            check(uid == childUid) { "El usuario autenticado cambió." }
            require(validIdRegex.matches(childUid)) { "UID inválido." }

            val docRef = db.collection("child_profiles").document(childUid)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            val sanitizedName = payload.childName.trim().ifBlank { "Esperanza" }.take(60)
            val sanitizedAvatar = payload.avatarKey.trim().ifBlank { "buho_estrella" }.take(40)
            val sanitizedTopics = payload.reinforcementTopics.take(30).map { it.take(80) }
            val sanitizedBreakdown = payload.subjectBreakdown.take(1000)
            val sanitizedExam = payload.lastExamSummary.take(500)
            val resolvedMomUid = linkedMomUidOverride?.takeIf { validIdRegex.matches(it) }
                ?: existingSnap.getString("linkedMomUid")?.takeIf { validIdRegex.matches(it) }

            if (!existingSnap.exists()) {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to childUid,
                    "childName" to sanitizedName,
                    "avatarKey" to sanitizedAvatar,
                    "linkedMomUid" to resolvedMomUid,
                    "totalStars" to payload.totalStars.coerceIn(0L, 1_000_000L),
                    "storiesCompletedCount" to payload.storiesCompletedCount.coerceIn(0L, 10_000L),
                    "writingEntriesCount" to payload.writingEntriesCount.coerceIn(0L, 10_000L),
                    "badgesUnlockedCount" to payload.badgesUnlockedCount.coerceIn(0L, 100L),
                    "totalMinutesLearned" to payload.totalMinutesLearned.coerceIn(0L, 10_000_000L),
                    "todayChallengesCompleted" to payload.todayChallengesCompleted.coerceIn(0L, 20L),
                    "reinforcementTopics" to sanitizedTopics,
                    "subjectBreakdown" to sanitizedBreakdown,
                    "lastExamSummary" to sanitizedExam,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            } else {
                val updateMap = mutableMapOf<String, Any?>(
                    "childName" to sanitizedName,
                    "avatarKey" to sanitizedAvatar,
                    "linkedMomUid" to resolvedMomUid,
                    "totalStars" to payload.totalStars.coerceIn(0L, 1_000_000L),
                    "storiesCompletedCount" to payload.storiesCompletedCount.coerceIn(0L, 10_000L),
                    "writingEntriesCount" to payload.writingEntriesCount.coerceIn(0L, 10_000L),
                    "badgesUnlockedCount" to payload.badgesUnlockedCount.coerceIn(0L, 100L),
                    "totalMinutesLearned" to payload.totalMinutesLearned.coerceIn(0L, 10_000_000L),
                    "todayChallengesCompleted" to payload.todayChallengesCompleted.coerceIn(0L, 20L),
                    "reinforcementTopics" to sanitizedTopics,
                    "subjectBreakdown" to sanitizedBreakdown,
                    "lastExamSummary" to sanitizedExam,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createFamilyInvite(momUid: String, momDisplayName: String): Result<String> {
        var docPath = "family_invites"
        return try {
            val uid = requireUserId()
            check(uid == momUid) { "El usuario autenticado cambió." }
            val code = "MAMA-${Random.nextInt(1000, 9999)}${Random.nextInt(10, 99)}"
            val docRef = db.collection("family_invites").document(code)
            docPath = docRef.path
            val payload = mapOf(
                "momUid" to momUid,
                "momDisplayName" to momDisplayName.trim().ifBlank { "Mamá" }.take(80),
                "status" to "ACTIVO",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimFamilyInviteAndLinkChild(
        childUid: String,
        rawCode: String,
        childPayload: ChildProfileSyncPayload
    ): Result<String> {
        val code = rawCode.trim().uppercase()
        var docPath = "family_invites/$code"
        return try {
            val uid = requireUserId()
            check(uid == childUid) { "El usuario autenticado cambió." }
            require(validIdRegex.matches(code)) { "Ingresa un código válido (solo letras, números o guion)." }

            val inviteRef = db.collection("family_invites").document(code)
            docPath = inviteRef.path
            val inviteSnap = inviteRef.get().await()
            if (!inviteSnap.exists()) {
                return Result.failure(IllegalArgumentException("No se encontró ese código de invitación."))
            }
            val invite = inviteSnap.toObject(FamilyInviteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Invitación inválida."))
            if (invite.status != "ACTIVO") {
                return Result.failure(IllegalStateException("Este código ya fue utilizado."))
            }

            inviteRef.update(
                mapOf(
                    "childUid" to childUid,
                    "status" to "USADO",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncChildProfile(childUid, childPayload, linkedMomUidOverride = invite.momUid).getOrThrow()
            Result.success(invite.momDisplayName.ifBlank { "Mamá" })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushMomActivityToLinkedChild(
        childUid: String,
        momUid: String,
        activity: CustomMomActivityEntity
    ): Result<String> {
        var docPath = "child_profiles/$childUid/mom_activities"
        return try {
            val uid = requireUserId()
            check(uid == momUid) { "El usuario autenticado cambió." }
            require(validIdRegex.matches(childUid)) { "UID de alumna inválido." }

            val colRef = db.collection("child_profiles").document(childUid).collection("mom_activities")
            val docRef = colRef.document()
            docPath = docRef.path
            val payload = mapOf(
                "childUid" to childUid,
                "momUid" to momUid,
                "title" to activity.title.trim().ifBlank { "Actividad de Mamá" }.take(120),
                "subjectId" to activity.subjectId.trim().ifBlank { "matematicas" }.take(40),
                "topic" to activity.topic.trim().take(120),
                "difficulty" to activity.difficulty.coerceIn(1, 4).toLong(),
                "instructions" to activity.instructions.trim().take(1000),
                "suggestedDate" to activity.suggestedDate.trim().take(20),
                "questionsJson" to activity.questionsJson.take(50_000),
                "childAnswersJson" to activity.childAnswersJson.ifBlank { "{}" }.take(20_000),
                "momReviewJson" to activity.momReviewJson.ifBlank { "[]" }.take(20_000),
                "status" to "PENDIENTE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertManagedAccount(
        identifier: String,
        identifierType: String,
        displayName: String,
        role: UserRole
    ): Result<Unit> {
        var docPath = "managed_accounts"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: "admin@mundocurioso.local"
            val cleanId = identifier.trim().take(200)
            val cleanName = displayName.trim().ifBlank { cleanId }.take(100)
            require(cleanId.length >= 3) { "Identificador demasiado corto." }
            require(identifierType in listOf("EMAIL", "USERNAME")) { "Tipo inválido." }
            if (role == UserRole.PRINCIPAL_ADMIN && !isPrincipalAdminUser()) {
                return Result.failure(IllegalStateException("Solo el administrador principal puede asignar ese rol."))
            }

            val docRef = db.collection("managed_accounts").document()
            docPath = docRef.path
            val payload = mapOf(
                "identifier" to cleanId,
                "identifierType" to identifierType,
                "displayName" to cleanName,
                "role" to role.id,
                "status" to if (identifierType == "EMAIL") "INVITACION_PENDIENTE" else "ACTIVA",
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val emailLower = cleanId.lowercase()
            if (identifierType == "EMAIL" &&
                role == UserRole.MOM_TUTOR &&
                isPrincipalAdminUser() &&
                !emailLower.contains('/') &&
                !emailLower.contains(' ')
            ) {
                val tutorRef = db.collection("approved_tutors").document(emailLower)
                val existingTutor = tutorRef.get().await()
                if (!existingTutor.exists()) {
                    tutorRef.set(
                        mapOf(
                            "email" to emailLower,
                            "displayName" to cleanName,
                            "status" to "ACTIVA",
                            "grantedByUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    tutorRef.update(
                        mapOf(
                            "displayName" to cleanName,
                            "status" to "ACTIVA",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val logRef = db.collection("admin_audit_logs").document()
            logRef.set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "CREATE_${identifierType}_ACCOUNT",
                    "target" to "$cleanId (${role.id})".take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleManagedAccountStatus(account: ManagedAccountDoc, newStatus: String): Result<Unit> {
        var docPath = "managed_accounts/${account.id}"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: "admin@mundocurioso.local"
            require(validIdRegex.matches(account.id)) { "ID de cuenta inválido." }
            require(newStatus in listOf("ACTIVA", "INVITACION_PENDIENTE", "SUSPENDIDA")) { "Estado inválido." }

            val docRef = db.collection("managed_accounts").document(account.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val emailLower = account.identifier.trim().lowercase()
            if (account.identifierType == "EMAIL" &&
                account.role == UserRole.MOM_TUTOR.id &&
                isPrincipalAdminUser() &&
                emailLower.length in 3..200 &&
                !emailLower.contains('/') &&
                !emailLower.contains(' ')
            ) {
                val tutorStatus = if (newStatus == "SUSPENDIDA") "SUSPENDIDA" else "ACTIVA"
                val tutorRef = db.collection("approved_tutors").document(emailLower)
                val existingTutor = tutorRef.get().await()
                if (existingTutor.exists()) {
                    tutorRef.update(
                        mapOf(
                            "status" to tutorStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    tutorRef.set(
                        mapOf(
                            "email" to emailLower,
                            "displayName" to account.displayName.trim().ifBlank { emailLower }.take(100),
                            "status" to tutorStatus,
                            "grantedByUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val logRef = db.collection("admin_audit_logs").document()
            logRef.set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "UPDATE_ACCOUNT_STATUS",
                    "target" to "${account.identifier} -> $newStatus".take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertProvisionedCredential(
        account: LocalUsernameAccount,
        selfChangeVerifierHex: String = "",
        capabilityVerifierHex: String = ""
    ): Result<Unit> {
        var docPath = "admin_provisioned_credentials/${account.username}"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: PRINCIPAL_ADMIN_EMAIL
            val credRef = db.collection("admin_provisioned_credentials").document(account.username)
            val lookupRef = db.collection("login_lookup").document(account.username)
            docPath = credRef.path
            val existingCred = credRef.get().await()
            val existingLookup = lookupRef.get().await()

            val safeSelfSalt = account.selfChangeSaltHex.ifBlank {
                existingCred.getString("selfChangeSaltHex").orEmpty().ifBlank { account.saltHex }
            }
            val safeSelfVerifier = selfChangeVerifierHex.ifBlank {
                existingCred.getString("selfChangeVerifierHex").orEmpty().ifBlank {
                    com.example.data.local.LocalCredentialStore.sha256Hex(account.passwordHashHex)
                }
            }
            val safeCapSalt = if (account.role == "admin") {
                account.adminCapabilitySaltHex.ifBlank { existingCred.getString("adminCapabilitySaltHex").orEmpty() }
            } else {
                ""
            }
            val safeCapVerifier = if (account.role == "admin") {
                capabilityVerifierHex.ifBlank { existingCred.getString("capabilityVerifierHex").orEmpty() }
            } else {
                ""
            }

            val batch = db.batch()
            if (!existingCred.exists()) {
                val credPayload = mapOf(
                    "username" to account.username,
                    "displayName" to account.displayName.take(80),
                    "role" to account.role,
                    "status" to account.status,
                    "saltHex" to account.saltHex,
                    "passwordHashHex" to account.passwordHashHex,
                    "selfChangeSaltHex" to safeSelfSalt,
                    "selfChangeVerifierHex" to safeSelfVerifier,
                    "adminCapabilitySaltHex" to safeCapSalt,
                    "capabilityVerifierHex" to safeCapVerifier,
                    "mustChangePassword" to account.mustChangePassword,
                    "providedByEmail" to account.providedByEmail.take(200),
                    "createdByUid" to uid,
                    "createdByUsername" to "",
                    "lastTxId" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(credRef, credPayload)
            } else {
                batch.update(
                    credRef,
                    mapOf(
                        "displayName" to account.displayName.take(80),
                        "role" to account.role,
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to safeSelfSalt,
                        "selfChangeVerifierHex" to safeSelfVerifier,
                        "adminCapabilitySaltHex" to safeCapSalt,
                        "capabilityVerifierHex" to safeCapVerifier,
                        "mustChangePassword" to account.mustChangePassword,
                        "lastTxId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (!existingLookup.exists()) {
                val lookupPayload = mapOf(
                    "username" to account.username,
                    "displayName" to account.displayName.take(80),
                    "role" to account.role,
                    "status" to account.status,
                    "saltHex" to account.saltHex,
                    "passwordHashHex" to account.passwordHashHex,
                    "selfChangeSaltHex" to safeSelfSalt,
                    "adminCapabilitySaltHex" to safeCapSalt,
                    "mustChangePassword" to account.mustChangePassword,
                    "providedByEmail" to account.providedByEmail.take(200),
                    "createdByUsername" to "",
                    "lastTxId" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(lookupRef, lookupPayload)
            } else {
                batch.update(
                    lookupRef,
                    mapOf(
                        "displayName" to account.displayName.take(80),
                        "role" to account.role,
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to safeSelfSalt,
                        "adminCapabilitySaltHex" to safeCapSalt,
                        "mustChangePassword" to account.mustChangePassword,
                        "lastTxId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "PROVISION_USERNAME_PASSWORD",
                    "target" to "${account.username} (${account.role})".take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateCredentialAsDelegatedAdmin(
        actorSession: com.example.data.local.ActiveUsernameSession,
        account: LocalUsernameAccount,
        selfChangeVerifierHex: String
    ): Result<Unit> {
        val docPath = "login_lookup/${account.username}"
        return try {
            require(actorSession.role == "admin" || actorSession.role == "principal_admin") {
                "Tu usuario no tiene permisos de administrador."
            }
            require(actorSession.adminCapabilitySecretHex.length >= 32) {
                "Vuelve a iniciar sesión con tu usuario de administrador para habilitar la sincronización en la nube."
            }
            require(account.role in listOf("student", "mom_tutor")) {
                "Un administrador delegado solo puede crear cuentas de Alumna o Madre/Tutor para nuevos dispositivos."
            }
            require(selfChangeVerifierHex.length == 64) { "Verificador de clave inválido." }

            val lookupRef = db.collection("login_lookup").document(account.username)
            val credRef = db.collection("admin_provisioned_credentials").document(account.username)
            val existingLookup = lookupRef.get().await()
            if (existingLookup.exists()) {
                val existingRole = existingLookup.getString("role") ?: "student"
                require(existingRole in listOf("student", "mom_tutor")) {
                    "Solo el administrador principal puede modificar cuentas de administrador."
                }
            }

            val txId = "tx_prov_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
            val challengeRef = db.collection("admin_delegation_challenges").document(txId)
            val batch = db.batch()

            batch.set(
                challengeRef,
                mapOf(
                    "txId" to txId,
                    "actorUsername" to actorSession.username,
                    "targetUsername" to account.username,
                    "actionType" to "PROVISION",
                    "proofSecret" to actorSession.adminCapabilitySecretHex,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            if (!existingLookup.exists()) {
                batch.set(
                    credRef,
                    mapOf(
                        "username" to account.username,
                        "displayName" to account.displayName.take(80),
                        "role" to account.role,
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to account.selfChangeSaltHex,
                        "selfChangeVerifierHex" to selfChangeVerifierHex,
                        "adminCapabilitySaltHex" to "",
                        "capabilityVerifierHex" to "",
                        "mustChangePassword" to account.mustChangePassword,
                        "providedByEmail" to account.providedByEmail.take(200),
                        "createdByUid" to "delegated_${actorSession.username}".take(128),
                        "createdByUsername" to actorSession.username,
                        "lastTxId" to txId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    lookupRef,
                    mapOf(
                        "username" to account.username,
                        "displayName" to account.displayName.take(80),
                        "role" to account.role,
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to account.selfChangeSaltHex,
                        "adminCapabilitySaltHex" to "",
                        "mustChangePassword" to account.mustChangePassword,
                        "providedByEmail" to account.providedByEmail.take(200),
                        "createdByUsername" to actorSession.username,
                        "lastTxId" to txId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    credRef,
                    mapOf(
                        "displayName" to account.displayName.take(80),
                        "role" to account.role,
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to account.selfChangeSaltHex,
                        "selfChangeVerifierHex" to selfChangeVerifierHex,
                        "adminCapabilitySaltHex" to "",
                        "capabilityVerifierHex" to "",
                        "mustChangePassword" to account.mustChangePassword,
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    lookupRef,
                    mapOf(
                        "displayName" to account.displayName.take(80),
                        "role" to account.role,
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to account.selfChangeSaltHex,
                        "adminCapabilitySaltHex" to "",
                        "mustChangePassword" to account.mustChangePassword,
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStatusAsDelegatedAdmin(
        actorSession: com.example.data.local.ActiveUsernameSession,
        targetUsername: String,
        newStatus: String
    ): Result<Unit> {
        val normTarget = targetUsername.trim().lowercase()
        val docPath = "login_lookup/$normTarget"
        return try {
            require(actorSession.role == "admin" || actorSession.role == "principal_admin") {
                "Permisos insuficientes."
            }
            require(actorSession.adminCapabilitySecretHex.length >= 32) {
                "Vuelve a iniciar sesión como administrador para sincronizar el estado."
            }
            require(newStatus in listOf("ACTIVA", "SUSPENDIDA")) { "Estado inválido." }

            val lookupRef = db.collection("login_lookup").document(normTarget)
            val credRef = db.collection("admin_provisioned_credentials").document(normTarget)
            val snap = lookupRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("El usuario no existe en Firestore."))
            }
            val targetRole = snap.getString("role") ?: "student"
            require(targetRole in listOf("student", "mom_tutor")) {
                "Solo el administrador principal puede suspender o activar administradores."
            }

            val txId = "tx_st_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
            val challengeRef = db.collection("admin_delegation_challenges").document(txId)
            val batch = db.batch()
            batch.set(
                challengeRef,
                mapOf(
                    "txId" to txId,
                    "actorUsername" to actorSession.username,
                    "targetUsername" to normTarget,
                    "actionType" to "STATUS",
                    "proofSecret" to actorSession.adminCapabilitySecretHex,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                credRef,
                mapOf(
                    "status" to newStatus,
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lookupRef,
                mapOf(
                    "status" to newStatus,
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncSelfPasswordChangeToCloud(
        username: String,
        oldSelfChangeSecretHex: String,
        updatedAccount: LocalUsernameAccount,
        newSelfChangeVerifierHex: String,
        newCapabilityVerifierHex: String
    ): Result<Unit> {
        val norm = username.trim().lowercase()
        val docPath = "login_lookup/$norm"
        return try {
            require(oldSelfChangeSecretHex.length >= 32) { "Sin prueba de contraseña anterior en la nube." }
            val txId = "tx_pwd_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
            val challengeRef = db.collection("admin_delegation_challenges").document(txId)
            val credRef = db.collection("admin_provisioned_credentials").document(norm)
            val lookupRef = db.collection("login_lookup").document(norm)

            val batch = db.batch()
            batch.set(
                challengeRef,
                mapOf(
                    "txId" to txId,
                    "actorUsername" to norm,
                    "targetUsername" to norm,
                    "actionType" to "SELF_PASSWORD",
                    "proofSecret" to oldSelfChangeSecretHex,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                credRef,
                mapOf(
                    "saltHex" to updatedAccount.saltHex,
                    "passwordHashHex" to updatedAccount.passwordHashHex,
                    "selfChangeSaltHex" to updatedAccount.selfChangeSaltHex,
                    "selfChangeVerifierHex" to newSelfChangeVerifierHex,
                    "adminCapabilitySaltHex" to updatedAccount.adminCapabilitySaltHex,
                    "capabilityVerifierHex" to newCapabilityVerifierHex,
                    "mustChangePassword" to false,
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lookupRef,
                mapOf(
                    "saltHex" to updatedAccount.saltHex,
                    "passwordHashHex" to updatedAccount.passwordHashHex,
                    "selfChangeSaltHex" to updatedAccount.selfChangeSaltHex,
                    "adminCapabilitySaltHex" to updatedAccount.adminCapabilitySaltHex,
                    "mustChangePassword" to false,
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchLoginLookup(rawUsername: String): Result<LocalUsernameAccount?> {
        val username = rawUsername.trim().lowercase()
        if (!com.example.data.local.LocalCredentialStore.usernameRegex.matches(username)) {
            return Result.success(null)
        }
        val path = "login_lookup/$username"
        return try {
            val snap = db.collection("login_lookup").document(username).get().await()
            if (!snap.exists()) {
                return Result.success(null)
            }
            val doc = snap.toObject(LoginLookupDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.success(null)
            Result.success(
                LocalUsernameAccount(
                    username = doc.username.ifBlank { username },
                    displayName = doc.displayName.ifBlank { username },
                    role = doc.role,
                    status = doc.status,
                    saltHex = doc.saltHex,
                    passwordHashHex = doc.passwordHashHex,
                    selfChangeSaltHex = doc.selfChangeSaltHex,
                    adminCapabilitySaltHex = doc.adminCapabilitySaltHex,
                    mustChangePassword = doc.mustChangePassword,
                    providedByEmail = doc.providedByEmail,
                    createdByUsername = doc.createdByUsername
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun fetchProvisionedCredentials(): Result<List<LocalUsernameAccount>> {
        val path = "admin_provisioned_credentials"
        return try {
            requireUserId()
            val snaps = db.collection(path).get().await()
            val docs = snaps.toObjects(
                AdminProvisionedCredentialDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).map { doc ->
                LocalUsernameAccount(
                    username = doc.username,
                    displayName = doc.displayName,
                    role = doc.role,
                    status = doc.status,
                    saltHex = doc.saltHex,
                    passwordHashHex = doc.passwordHashHex,
                    selfChangeSaltHex = doc.selfChangeSaltHex,
                    adminCapabilitySaltHex = doc.adminCapabilitySaltHex,
                    mustChangePassword = doc.mustChangePassword,
                    providedByEmail = doc.providedByEmail,
                    createdByUsername = doc.createdByUsername
                )
            }
            Result.success(docs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun ensureManagedUsernameEntry(
        username: String,
        displayName: String,
        role: UserRole,
        status: String
    ): Result<Unit> {
        val norm = username.trim().lowercase()
        val path = "managed_accounts"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: PRINCIPAL_ADMIN_EMAIL
            val existing = db.collection(path)
                .whereEqualTo("identifier", norm)
                .whereEqualTo("identifierType", "USERNAME")
                .limit(1)
                .get()
                .await()
            if (existing.isEmpty) {
                db.collection(path).document().set(
                    mapOf(
                        "identifier" to norm,
                        "identifierType" to "USERNAME",
                        "displayName" to displayName.trim().ifBlank { norm }.take(100),
                        "role" to role.id,
                        "status" to status,
                        "createdByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                db.collection("admin_audit_logs").document().set(
                    mapOf(
                        "actorUid" to uid,
                        "actorEmail" to actorEmail,
                        "action" to "CREATE_USERNAME_ACCOUNT",
                        "target" to "$norm (${role.id})".take(200),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                existing.documents.first().reference.update(
                    mapOf(
                        "displayName" to displayName.trim().ifBlank { norm }.take(100),
                        "role" to role.id,
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProvisionedStatus(username: String, newStatus: String): Result<Unit> {
        val norm = username.trim().lowercase()
        val docPath = "admin_provisioned_credentials/$norm"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: PRINCIPAL_ADMIN_EMAIL
            require(newStatus in listOf("ACTIVA", "SUSPENDIDA")) { "Estado inválido." }

            val credRef = db.collection("admin_provisioned_credentials").document(norm)
            val lookupRef = db.collection("login_lookup").document(norm)
            val batch = db.batch()
            if (credRef.get().await().exists()) {
                batch.update(
                    credRef,
                    mapOf(
                        "status" to newStatus,
                        "lastTxId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (lookupRef.get().await().exists()) {
                batch.update(
                    lookupRef,
                    mapOf(
                        "status" to newStatus,
                        "lastTxId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val managedMatches = db.collection("managed_accounts")
                .whereEqualTo("identifier", norm)
                .whereEqualTo("identifierType", "USERNAME")
                .get()
                .await()
            managedMatches.documents.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "UPDATE_USERNAME_STATUS",
                    "target" to "$norm -> $newStatus".take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetProvisionedPassword(
        bundle: com.example.data.local.ProvisionedCredentialBundle
    ): Result<Unit> {
        val account = bundle.account
        val docPath = "admin_provisioned_credentials/${account.username}"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: PRINCIPAL_ADMIN_EMAIL
            val credRef = db.collection("admin_provisioned_credentials").document(account.username)
            val lookupRef = db.collection("login_lookup").document(account.username)
            val credSnap = credRef.get().await()
            val lookupSnap = lookupRef.get().await()

            if (!credSnap.exists() || !lookupSnap.exists()) {
                upsertProvisionedCredential(
                    account = account,
                    selfChangeVerifierHex = bundle.selfChangeVerifierHex,
                    capabilityVerifierHex = bundle.capabilityVerifierHex
                ).getOrThrow()
            } else {
                val batch = db.batch()
                batch.update(
                    credRef,
                    mapOf(
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to account.selfChangeSaltHex,
                        "selfChangeVerifierHex" to bundle.selfChangeVerifierHex,
                        "adminCapabilitySaltHex" to account.adminCapabilitySaltHex,
                        "capabilityVerifierHex" to bundle.capabilityVerifierHex,
                        "mustChangePassword" to account.mustChangePassword,
                        "lastTxId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    lookupRef,
                    mapOf(
                        "status" to account.status,
                        "saltHex" to account.saltHex,
                        "passwordHashHex" to account.passwordHashHex,
                        "selfChangeSaltHex" to account.selfChangeSaltHex,
                        "adminCapabilitySaltHex" to account.adminCapabilitySaltHex,
                        "mustChangePassword" to account.mustChangePassword,
                        "lastTxId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }

            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "RESET_USERNAME_PASSWORD",
                    "target" to account.username.take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProvisionedCredential(username: String): Result<Unit> {
        val norm = username.trim().lowercase()
        val docPath = "admin_provisioned_credentials/$norm"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: PRINCIPAL_ADMIN_EMAIL
            val credRef = db.collection("admin_provisioned_credentials").document(norm)
            val lookupRef = db.collection("login_lookup").document(norm)

            val batch = db.batch()
            if (credRef.get().await().exists()) {
                batch.delete(credRef)
            }
            if (lookupRef.get().await().exists()) {
                batch.delete(lookupRef)
            }
            val managedMatches = db.collection("managed_accounts")
                .whereEqualTo("identifier", norm)
                .whereEqualTo("identifierType", "USERNAME")
                .get()
                .await()
            managedMatches.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.commit().await()

            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "DELETE_USERNAME_ACCOUNT",
                    "target" to norm.take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteManagedAccount(account: ManagedAccountDoc): Result<Unit> {
        val docPath = "managed_accounts/${account.id}"
        return try {
            val uid = requireUserId()
            val actorEmail = auth.currentUser?.email?.take(200) ?: PRINCIPAL_ADMIN_EMAIL
            require(validIdRegex.matches(account.id)) { "ID de cuenta inválido." }
            if (account.role == UserRole.PRINCIPAL_ADMIN.id && !isPrincipalAdminUser()) {
                return Result.failure(IllegalStateException("No se puede eliminar al administrador principal."))
            }

            val batch = db.batch()
            batch.delete(db.collection("managed_accounts").document(account.id))
            val normUser = account.identifier.trim().lowercase()
            if (account.identifierType == "USERNAME" &&
                com.example.data.local.LocalCredentialStore.usernameRegex.matches(normUser)
            ) {
                val credRef = db.collection("admin_provisioned_credentials").document(normUser)
                val lookupRef = db.collection("login_lookup").document(normUser)
                if (credRef.get().await().exists()) batch.delete(credRef)
                if (lookupRef.get().await().exists()) batch.delete(lookupRef)
            } else if (account.identifierType == "EMAIL" &&
                isPrincipalAdminUser() &&
                normUser.length in 3..200 &&
                !normUser.contains('/') &&
                !normUser.contains(' ')
            ) {
                val tutorRef = db.collection("approved_tutors").document(normUser)
                if (tutorRef.get().await().exists()) batch.delete(tutorRef)
            }
            batch.commit().await()

            db.collection("admin_audit_logs").document().set(
                mapOf(
                    "actorUid" to uid,
                    "actorEmail" to actorEmail,
                    "action" to "DELETE_MANAGED_ACCOUNT",
                    "target" to "${account.identifier} (${account.role})".take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCredentialAsDelegatedAdmin(
        actorSession: com.example.data.local.ActiveUsernameSession,
        targetUsername: String
    ): Result<Unit> {
        val normTarget = targetUsername.trim().lowercase()
        val docPath = "login_lookup/$normTarget"
        return try {
            require(actorSession.role == "admin" || actorSession.role == "principal_admin") {
                "Permisos insuficientes."
            }
            require(actorSession.adminCapabilitySecretHex.length >= 32) {
                "Vuelve a iniciar sesión como administrador para sincronizar en la nube."
            }
            require(normTarget != actorSession.username) {
                "No puedes eliminar tu propia cuenta activa."
            }

            val lookupRef = db.collection("login_lookup").document(normTarget)
            val credRef = db.collection("admin_provisioned_credentials").document(normTarget)
            val snap = lookupRef.get().await()
            if (!snap.exists()) {
                return Result.success(Unit)
            }
            val targetRole = snap.getString("role") ?: "student"
            require(targetRole in listOf("student", "mom_tutor")) {
                "Solo el administrador principal puede eliminar cuentas de administrador."
            }

            val txId = "tx_del_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
            val challengeRef = db.collection("admin_delegation_challenges").document(txId)

            val markBatch = db.batch()
            markBatch.set(
                challengeRef,
                mapOf(
                    "txId" to txId,
                    "actorUsername" to actorSession.username,
                    "targetUsername" to normTarget,
                    "actionType" to "DELETE",
                    "proofSecret" to actorSession.adminCapabilitySecretHex,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            markBatch.update(
                credRef,
                mapOf(
                    "status" to "SUSPENDIDA",
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            markBatch.update(
                lookupRef,
                mapOf(
                    "status" to "SUSPENDIDA",
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            markBatch.commit().await()

            val deleteBatch = db.batch()
            deleteBatch.delete(credRef)
            deleteBatch.delete(lookupRef)
            deleteBatch.commit().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncStudentActivityReport(
        payload: StudentActivityReportPayload,
        activeUsernameSession: com.example.data.local.ActiveUsernameSession?
    ): Result<Unit> {
        val safeProfileId = if (payload.studentProfileId == "juliet") "juliet" else "esperanza"
        var docPath = "student_activity_reports"
        return try {
            val useUsernameProof = activeUsernameSession != null &&
                com.example.data.local.LocalCredentialStore.usernameRegex.matches(activeUsernameSession.username) &&
                activeUsernameSession.activitySyncSecretHex.length in 32..128
            val currentUser = auth.currentUser

            val reportKey: String
            val ownerUid: String
            val accountUsername: String
            val accountRole: String
            val txId: String

            if (useUsernameProof) {
                val session = activeUsernameSession!!
                reportKey = "${session.username}__$safeProfileId"
                ownerUid = ""
                accountUsername = session.username
                accountRole = if (session.role in listOf("student", "mom_tutor", "admin", "principal_admin")) {
                    session.role
                } else {
                    "student"
                }
                txId = "tx_act_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}"
            } else if (currentUser != null && validIdRegex.matches(currentUser.uid)) {
                reportKey = "g_${currentUser.uid}__$safeProfileId"
                ownerUid = currentUser.uid
                accountUsername = ""
                accountRole = if (isPrincipalAdminUser()) "principal_admin" else "student"
                txId = ""
            } else {
                return Result.success(Unit)
            }

            val reportRef = db.collection("student_activity_reports").document(reportKey)
            docPath = reportRef.path
            val existingReport = reportRef.get().await()

            var resolvedMomUid = payload.linkedMomUid.trim().takeIf { validIdRegex.matches(it) } ?: ""
            if (resolvedMomUid.isEmpty() && existingReport.exists()) {
                resolvedMomUid = existingReport.getString("linkedMomUid")?.takeIf { validIdRegex.matches(it) } ?: ""
            }
            if (resolvedMomUid.isEmpty() && ownerUid.isNotEmpty()) {
                val cpSnap = db.collection("child_profiles").document(ownerUid).get().await()
                resolvedMomUid = cpSnap.getString("linkedMomUid")?.takeIf { validIdRegex.matches(it) } ?: ""
            }

            val safeName = payload.childName.trim().ifBlank {
                if (safeProfileId == "juliet") "Juliet" else "Esperanza"
            }.take(60)
            val safeAvatar = payload.avatarKey.trim().ifBlank { "buho_estrella" }.take(40)
            val safeTopics = payload.reinforcementTopics.take(30).map { it.take(80) }.filter { it.isNotBlank() }
            val safeRecent = payload.recentActivities.take(25).map { it.take(180) }.filter { it.isNotBlank() }
            val safeLastActivity = payload.lastActivitySummary.trim().take(300)
            val safeBreakdown = payload.subjectBreakdown.trim().take(1000)
            val safeExam = payload.lastExamSummary.trim().take(500)
            val safeSyncedAt = payload.syncedAtLabel.trim().take(40)

            val batch = db.batch()
            if (useUsernameProof) {
                val challengeRef = db.collection("admin_delegation_challenges").document(txId)
                batch.set(
                    challengeRef,
                    mapOf(
                        "txId" to txId,
                        "actorUsername" to accountUsername,
                        "targetUsername" to accountUsername,
                        "actionType" to "ACTIVITY_SYNC",
                        "proofSecret" to activeUsernameSession!!.activitySyncSecretHex,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (!existingReport.exists()) {
                val createMap = mapOf(
                    "reportKey" to reportKey,
                    "ownerUid" to ownerUid,
                    "accountUsername" to accountUsername,
                    "accountRole" to accountRole,
                    "studentProfileId" to safeProfileId,
                    "childName" to safeName,
                    "avatarKey" to safeAvatar,
                    "linkedMomUid" to resolvedMomUid,
                    "totalStars" to payload.totalStars.coerceIn(0L, 1_000_000L),
                    "storiesCompletedCount" to payload.storiesCompletedCount.coerceIn(0L, 10_000L),
                    "writingEntriesCount" to payload.writingEntriesCount.coerceIn(0L, 10_000L),
                    "badgesUnlockedCount" to payload.badgesUnlockedCount.coerceIn(0L, 100L),
                    "totalMinutesLearned" to payload.totalMinutesLearned.coerceIn(0L, 10_000_000L),
                    "todayChallengesCompleted" to payload.todayChallengesCompleted.coerceIn(0L, 20L),
                    "attemptsTotalCount" to payload.attemptsTotalCount.coerceIn(0L, 100_000L),
                    "attemptsCorrectCount" to payload.attemptsCorrectCount.coerceIn(0L, 100_000L),
                    "lastActivitySummary" to safeLastActivity,
                    "subjectBreakdown" to safeBreakdown,
                    "lastExamSummary" to safeExam,
                    "reinforcementTopics" to safeTopics,
                    "recentActivities" to safeRecent,
                    "syncedAtLabel" to safeSyncedAt,
                    "lastTxId" to txId,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(reportRef, createMap)
            } else {
                val updateMap = mapOf(
                    "accountRole" to accountRole,
                    "childName" to safeName,
                    "avatarKey" to safeAvatar,
                    "linkedMomUid" to resolvedMomUid,
                    "totalStars" to payload.totalStars.coerceIn(0L, 1_000_000L),
                    "storiesCompletedCount" to payload.storiesCompletedCount.coerceIn(0L, 10_000L),
                    "writingEntriesCount" to payload.writingEntriesCount.coerceIn(0L, 10_000L),
                    "badgesUnlockedCount" to payload.badgesUnlockedCount.coerceIn(0L, 100L),
                    "totalMinutesLearned" to payload.totalMinutesLearned.coerceIn(0L, 10_000_000L),
                    "todayChallengesCompleted" to payload.todayChallengesCompleted.coerceIn(0L, 20L),
                    "attemptsTotalCount" to payload.attemptsTotalCount.coerceIn(0L, 100_000L),
                    "attemptsCorrectCount" to payload.attemptsCorrectCount.coerceIn(0L, 100_000L),
                    "lastActivitySummary" to safeLastActivity,
                    "subjectBreakdown" to safeBreakdown,
                    "lastExamSummary" to safeExam,
                    "reinforcementTopics" to safeTopics,
                    "recentActivities" to safeRecent,
                    "syncedAtLabel" to safeSyncedAt,
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.update(reportRef, updateMap)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchAppUpdateConfig(): Result<AppUpdateConfigDoc?> {
        val docPath = "app_config/updates"
        return try {
            val snap = db.collection("app_config").document("updates").get().await()
            val doc = if (snap.exists()) {
                snap.toObject(AppUpdateConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
            Result.success(doc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun publishAppUpdateConfig(
        rawGithubRepo: String,
        latestVersionCode: Int,
        latestVersionName: String,
        downloadUrl: String,
        releaseNotes: String
    ): Result<Unit> {
        val docPath = "app_config/updates"
        return try {
            val uid = requireUserId()
            require(isPrincipalAdminUser()) {
                "Solo el administrador principal puede publicar la configuración de actualización."
            }
            val cleanRepo = if (rawGithubRepo.isBlank()) {
                ""
            } else {
                AppUpdateChecker.normalizeGithubRepo(rawGithubRepo).also {
                    require(it.isNotEmpty()) { "Repositorio GitHub inválido. Usa formato usuario/repositorio." }
                }
            }
            val cleanUrl = downloadUrl.trim()
            if (cleanUrl.isNotEmpty()) {
                require(AppUpdateChecker.isSafeHttpsUrl(cleanUrl)) {
                    "La URL de descarga debe empezar con https://."
                }
            }
            val safeVersionCode = latestVersionCode.coerceIn(0, 1_000_000)
            val safeVersionName = latestVersionName.trim().removePrefix("v").removePrefix("V").take(40)
            val safeNotes = releaseNotes.trim().take(1500)

            val docRef = db.collection("app_config").document("updates")
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "configId" to "updates",
                        "githubRepo" to cleanRepo,
                        "latestVersionCode" to safeVersionCode,
                        "latestVersionName" to safeVersionName,
                        "downloadUrl" to cleanUrl,
                        "releaseNotes" to safeNotes,
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "githubRepo" to cleanRepo,
                        "latestVersionCode" to safeVersionCode,
                        "latestVersionName" to safeVersionName,
                        "downloadUrl" to cleanUrl,
                        "releaseNotes" to safeNotes,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}

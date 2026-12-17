package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CustomMomActivityEntity
import com.example.data.model.SubjectArea
import com.example.data.remote.AdminAuditLogDoc
import com.example.data.remote.ChildProfileSyncDoc
import com.example.data.remote.ChildProfileSyncPayload
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.CloudUiState
import com.example.data.remote.FamilyInviteDoc
import com.example.data.remote.ManagedAccountDoc
import com.example.data.remote.StudentActivityReportDoc
import com.example.data.remote.SyncedMomActivityDoc
import com.example.data.remote.UserAccountDoc
import com.example.data.remote.UserRole
import com.example.data.remote.unwrapFirestoreError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CloudSyncViewModel(
    private val repo: CloudSyncRepository,
    val currentUserId: String,
    val currentEmail: String?,
    private val isEmailVerified: Boolean
) : ViewModel() {

    private companion object {
        const val TAG = "CloudSyncVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureUserDocument().onFailure { err ->
                Log.w(TAG, "ensureUserDocument failed: ${err.message}")
            }
        }
    }

    val userAccountState: StateFlow<CloudUiState<UserAccountDoc?>> =
        repo.observeUserAccount(currentUserId)
            .map<UserAccountDoc?, CloudUiState<UserAccountDoc?>> { CloudUiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "No se pudo cargar tu cuenta."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val ownChildProfileState: StateFlow<CloudUiState<ChildProfileSyncDoc?>> =
        repo.observeOwnChildProfile(currentUserId)
            .map<ChildProfileSyncDoc?, CloudUiState<ChildProfileSyncDoc?>> { CloudUiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "No se pudo leer el perfil en la nube."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val linkedChildrenState: StateFlow<CloudUiState<List<ChildProfileSyncDoc>>> =
        repo.observeLinkedChildren(currentUserId)
            .map<List<ChildProfileSyncDoc>, CloudUiState<List<ChildProfileSyncDoc>>> { CloudUiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "Error al consultar perfiles vinculados."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val momInvitesState: StateFlow<CloudUiState<List<FamilyInviteDoc>>> =
        repo.observeMomInvites(currentUserId)
            .map<List<FamilyInviteDoc>, CloudUiState<List<FamilyInviteDoc>>> { CloudUiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "Error al cargar códigos familiares."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val childCloudMomActivitiesState: StateFlow<CloudUiState<List<SyncedMomActivityDoc>>> =
        repo.observeMomActivitiesForChild(currentUserId)
            .map<List<SyncedMomActivityDoc>, CloudUiState<List<SyncedMomActivityDoc>>> { CloudUiState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "No se pudieron sincronizar actividades de Mamá."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val isPrincipalAdminSession: Boolean =
        CloudSyncRepository.isAuthorizedPrincipalAdminEmail(currentEmail, isEmailVerified)

    val isAdminState: StateFlow<Boolean> =
        MutableStateFlow(isPrincipalAdminSession).asStateFlow()

    val isApprovedTutorState: StateFlow<Boolean> =
        if (isEmailVerified && !currentEmail.isNullOrBlank()) {
            repo.observeApprovedTutorEntry(currentEmail.trim().lowercase())
                .map { doc -> doc?.status == "ACTIVA" }
                .catch { emit(false) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)
        } else {
            MutableStateFlow(false).asStateFlow()
        }

    val studentActivityReportsState: StateFlow<CloudUiState<List<StudentActivityReportDoc>>> =
        combine(isAdminState, isApprovedTutorState) { isAdmin, isTutor ->
            isAdmin || isTutor
        }.flatMapLatest { canSeeAll ->
            val flow = if (canSeeAll) {
                repo.observeAllStudentActivityReports()
            } else {
                repo.observeLinkedStudentActivityReports(currentUserId)
            }
            flow.map<List<StudentActivityReportDoc>, CloudUiState<List<StudentActivityReportDoc>>> { list ->
                CloudUiState.Success(list.sortedByDescending { it.updatedAt?.seconds ?: 0L })
            }.catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "No se pudo leer la actividad en vivo."))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val managedAccountsState: StateFlow<CloudUiState<List<ManagedAccountDoc>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(CloudUiState.Success(emptyList()))
            } else {
                repo.observeManagedAccounts(currentUserId)
                    .map<List<ManagedAccountDoc>, CloudUiState<List<ManagedAccountDoc>>> { CloudUiState.Success(it) }
                    .catch { error ->
                        val fsErr = unwrapFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "Error al cargar directorio."))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    val adminAuditLogsState: StateFlow<CloudUiState<List<AdminAuditLogDoc>>> =
        isAdminState.flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(CloudUiState.Success(emptyList()))
            } else {
                repo.observeAdminAuditLogs(currentUserId)
                    .map<List<AdminAuditLogDoc>, CloudUiState<List<AdminAuditLogDoc>>> { list ->
                        CloudUiState.Success(list.sortedByDescending { it.createdAt?.seconds ?: 0L })
                    }
                    .catch { error ->
                        val fsErr = unwrapFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        emit(CloudUiState.Error((fsErr ?: error).localizedMessage ?: "Error al cargar auditoría."))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CloudUiState.Loading)

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun syncLocalProgress(
        uiState: MundoCuriosoUiState,
        activeUsernameSession: com.example.data.local.ActiveUsernameSession? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.syncChildProfile(currentUserId, buildPayload(uiState))
            repo.syncStudentActivityReport(
                MundoCuriosoViewModel.buildStudentActivityReportPayload(uiState),
                activeUsernameSession
            )
            _isBusy.value = false
            _statusBanner.value = result.fold(
                onSuccess = { "Progreso sincronizado en la nube correctamente." },
                onFailure = { "No se pudo sincronizar: ${it.localizedMessage ?: "intenta de nuevo"}" }
            )
        }
    }

    fun createFamilyInvite(momName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.createFamilyInvite(currentUserId, momName)
            _isBusy.value = false
            _statusBanner.value = result.fold(
                onSuccess = { code -> "Código familiar generado: $code. Ingrésalo en el teléfono de Esperanza." },
                onFailure = { "No se pudo generar el código: ${it.localizedMessage ?: "error"}" }
            )
        }
    }

    fun claimFamilyInvite(rawCode: String, uiState: MundoCuriosoUiState) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.claimFamilyInviteAndLinkChild(currentUserId, rawCode, buildPayload(uiState))
            _isBusy.value = false
            _statusBanner.value = result.fold(
                onSuccess = { momName -> "¡Vinculación exitosa con $momName!" },
                onFailure = { "No se pudo vincular: ${it.localizedMessage ?: "verifica el código"}" }
            )
        }
    }

    fun sendCustomActivityToLinkedChild(childUid: String, activity: CustomMomActivityEntity) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.pushMomActivityToLinkedChild(childUid, currentUserId, activity)
            _isBusy.value = false
            _statusBanner.value = result.fold(
                onSuccess = { "Actividad enviada a la nube para el perfil vinculado." },
                onFailure = { "No se pudo enviar: ${it.localizedMessage ?: "error"}" }
            )
        }
    }

    fun registerManagedAccount(
        identifier: String,
        identifierType: String,
        displayName: String,
        role: UserRole
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.upsertManagedAccount(identifier, identifierType, displayName, role)
            _isBusy.value = false
            _statusBanner.value = result.fold(
                onSuccess = { "Cuenta registrada en Firestore y auditada." },
                onFailure = { "No se pudo registrar: ${it.localizedMessage ?: "verifica permisos"}" }
            )
        }
    }

    fun updateManagedAccountStatus(account: ManagedAccountDoc, newStatus: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.toggleManagedAccountStatus(account, newStatus)
            _isBusy.value = false
            _statusBanner.value = result.fold(
                onSuccess = { "Estado actualizado a $newStatus." },
                onFailure = { "No se pudo actualizar: ${it.localizedMessage ?: "error"}" }
            )
        }
    }

    fun syncProvisionedCredentialToCloud(
        account: com.example.data.local.LocalUsernameAccount,
        selfChangeVerifierHex: String = "",
        capabilityVerifierHex: String = "",
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val roleEnum = UserRole.entries.firstOrNull { it.id == account.role } ?: UserRole.STUDENT
            val managedRes = repo.ensureManagedUsernameEntry(
                username = account.username,
                displayName = account.displayName,
                role = roleEnum,
                status = account.status
            )
            val credRes = repo.upsertProvisionedCredential(
                account = account,
                selfChangeVerifierHex = selfChangeVerifierHex,
                capabilityVerifierHex = capabilityVerifierHex
            )
            _isBusy.value = false
            val msg = if (managedRes.isSuccess && credRes.isSuccess) {
                "Usuario '${account.username}' creado y respaldado en Firestore. Ya puede iniciar sesión en otros dispositivos sin usar tu cuenta de administrador."
            } else {
                "Usuario '${account.username}' guardado en este teléfono. Nota nube: ${credRes.exceptionOrNull()?.localizedMessage ?: "sin permisos de admin en Firestore"}"
            }
            _statusBanner.value = msg
            onComplete(msg)
        }
    }

    fun updateProvisionedStatus(
        username: String,
        newStatus: String,
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.updateProvisionedStatus(username, newStatus)
            _isBusy.value = false
            val msg = res.fold(
                onSuccess = { "Estado de @$username actualizado a $newStatus en Firestore." },
                onFailure = { "No se pudo actualizar estado en la nube: ${it.localizedMessage ?: "error"}" }
            )
            _statusBanner.value = msg
            onComplete(msg)
        }
    }

    fun resetProvisionedPassword(
        bundle: com.example.data.local.ProvisionedCredentialBundle,
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.resetProvisionedPassword(bundle)
            _isBusy.value = false
            val msg = res.fold(
                onSuccess = {
                    val note = if (bundle.account.mustChangePassword) "Se pedirá cambiarla al iniciar sesión." else "Lista para iniciar sesión."
                    "Contraseña de @${bundle.account.username} restablecida en Firestore. $note"
                },
                onFailure = { "Contraseña cambiada localmente, pero falló respaldo en la nube: ${it.localizedMessage ?: "error"}" }
            )
            _statusBanner.value = msg
            onComplete(msg)
        }
    }

    fun deleteProvisionedUser(
        username: String,
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.deleteProvisionedCredential(username)
            _isBusy.value = false
            val msg = res.fold(
                onSuccess = { "Usuario @$username eliminado de este dispositivo y de Firestore." },
                onFailure = { "Eliminado localmente. Error al borrar en Firestore: ${it.localizedMessage ?: "error"}" }
            )
            _statusBanner.value = msg
            onComplete(msg)
        }
    }

    fun deleteManagedAccount(
        account: ManagedAccountDoc,
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.deleteManagedAccount(account)
            _isBusy.value = false
            val msg = res.fold(
                onSuccess = { "Cuenta '${account.identifier}' eliminada del directorio de Firestore." },
                onFailure = { "No se pudo eliminar: ${it.localizedMessage ?: "error"}" }
            )
            _statusBanner.value = msg
            onComplete(msg)
        }
    }

    fun pullProvisionedCredentialsFromCloud(
        credentialStore: com.example.data.local.LocalCredentialStore
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.fetchProvisionedCredentials()
            res.onSuccess { accounts ->
                credentialStore.importOrMergeAccounts(accounts)
                _statusBanner.value = "Se sincronizaron ${accounts.size} credenciales a este dispositivo."
            }.onFailure { err ->
                _statusBanner.value = "No se pudieron descargar credenciales: ${err.localizedMessage ?: "error"}"
            }
            _isBusy.value = false
        }
    }

    private fun buildPayload(uiState: MundoCuriosoUiState): ChildProfileSyncPayload {
        val breakdown = SubjectArea.entries.joinToString(" • ") { area ->
            val list = uiState.attempts.filter { it.subjectId == area.id }
            val ok = list.count { it.isCorrect }
            "${area.label}: $ok/${list.size}"
        }
        val lastExam = uiState.dailyExams.firstOrNull()?.let { ex ->
            "${ex.dateKey}: ${ex.correctCount}/${ex.totalQuestions}"
        } ?: "Sin examen diario aún"

        return ChildProfileSyncPayload(
            childName = uiState.preferences.childName.ifBlank { "Esperanza" },
            avatarKey = uiState.preferences.avatarKey.ifBlank { "buho_estrella" },
            totalStars = uiState.totalStars.toLong(),
            storiesCompletedCount = uiState.completedStories.size.toLong(),
            writingEntriesCount = uiState.writingEntries.size.toLong(),
            badgesUnlockedCount = uiState.badges.count { it.isUnlocked }.toLong(),
            totalMinutesLearned = uiState.preferences.totalMinutesLearned.toLong(),
            todayChallengesCompleted = uiState.todayCompletedSlotHours.size.toLong(),
            reinforcementTopics = uiState.reinforcementSkills.map { it.skillName }.take(20),
            subjectBreakdown = breakdown,
            lastExamSummary = lastExam
        )
    }
}

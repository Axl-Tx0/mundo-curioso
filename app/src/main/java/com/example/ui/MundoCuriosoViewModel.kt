package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.MundoCuriosoApp
import com.example.data.local.ActiveUsernameSession
import com.example.data.local.AppPreferences
import com.example.data.local.LocalUsernameAccount
import com.example.data.local.ProvisionedCredentialBundle
import com.example.data.local.UsernameAuthResult
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.AppUpdateInfo
import com.example.data.remote.AppUpdateUiState
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.StudentActivityReportPayload
import com.example.data.model.ActivityAttemptEntity
import com.example.data.model.BadgeDefinition
import com.example.data.model.CalendarExceptionEntity
import com.example.data.model.CompletedStoryEntity
import com.example.data.model.CustomActivityJsonCodec
import com.example.data.model.CustomMomActivityEntity
import com.example.data.model.CustomQuestionSpec
import com.example.data.model.DailyChallengeProgressEntity
import com.example.data.model.DailyExamEntity
import com.example.data.model.MasteryStatus
import com.example.data.model.PaperQuestionGrade
import com.example.data.model.PrintableTestEntity
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.SubjectArea
import com.example.data.model.WritingEntryEntity
import com.example.domain.AdaptiveLearningEngine
import com.example.domain.DailyExamPlan
import com.example.domain.MasteryUpdateOutcome
import com.example.domain.SchedulePolicyEngine
import com.example.notifications.NotificationScheduler
import com.example.services.TtsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class MundoCuriosoUiState(
    val preferences: AppPreferences = AppPreferences(),
    val masteryList: List<SkillMasteryEntity> = emptyList(),
    val attempts: List<ActivityAttemptEntity> = emptyList(),
    val completedStories: List<CompletedStoryEntity> = emptyList(),
    val writingEntries: List<WritingEntryEntity> = emptyList(),
    val dailyChallenges: List<DailyChallengeProgressEntity> = emptyList(),
    val dailyExams: List<DailyExamEntity> = emptyList(),
    val customMomActivities: List<CustomMomActivityEntity> = emptyList(),
    val printableTests: List<PrintableTestEntity> = emptyList(),
    val calendarExceptions: List<CalendarExceptionEntity> = emptyList(),
    val totalStars: Int = 0,
    val badges: List<BadgeDefinition> = emptyList(),
    val reinforcementSkills: List<SkillMasteryEntity> = emptyList(),
    val todayCompletedSlotHours: Set<Int> = emptySet(),
    val isTodayRestDay: Boolean = false,
    val hasExamToday: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class MundoCuriosoViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MundoCuriosoApp
    private val preferencesStore = app.preferencesStore
    val credentialStore = app.credentialStore
    private val cloudRepo by lazy { CloudSyncRepository(app) }
    val ttsHelper = TtsHelper(application)

    private fun currentRepo() = app.repositoryForProfile(uiState.value.preferences.activeProfileId)

    private val _momUnlocked = MutableStateFlow(false)
    val momUnlocked: StateFlow<Boolean> = _momUnlocked

    private val _appUpdateState = MutableStateFlow(
        AppUpdateUiState(
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            configuredGithubRepo = BuildConfig.DEFAULT_GITHUB_REPO
        )
    )
    val appUpdateState: StateFlow<AppUpdateUiState> = _appUpdateState

    private val autoSyncTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    private val lastSyncedSignatures = ConcurrentHashMap<String, String>()

    companion object {
        private data class ActivityFeedEntry(val timestamp: Long, val summary: String)

        fun buildStudentActivityFeed(uiState: MundoCuriosoUiState): List<String> {
            val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
            val entries = mutableListOf<ActivityFeedEntry>()

            uiState.attempts.forEach { att ->
                val subj = SubjectArea.entries.firstOrNull { it.id == att.subjectId }?.label ?: att.subjectId
                val statusLabel = if (att.isCorrect) "Correcta" else "Por reforzar"
                val stars = if (att.starsEarned > 0) " (+${att.starsEarned}★)" else ""
                val timeStr = fmt.format(Date(att.timestamp.coerceAtLeast(0L)))
                entries.add(
                    ActivityFeedEntry(
                        timestamp = att.timestamp,
                        summary = "$timeStr | $subj | ${att.activityTitle}: ${att.skillName} ($statusLabel$stars)".take(180)
                    )
                )
            }

            uiState.completedStories.forEach { st ->
                val timeStr = fmt.format(Date(st.lastReadTimestamp.coerceAtLeast(0L)))
                entries.add(
                    ActivityFeedEntry(
                        timestamp = st.lastReadTimestamp,
                        summary = "$timeStr | Cuentos | Leyó '${st.title}' (${st.correctAnswers}/${st.totalQuestions} aciertos)".take(180)
                    )
                )
            }

            uiState.writingEntries.forEach { wr ->
                val timeStr = fmt.format(Date(wr.timestamp.coerceAtLeast(0L)))
                entries.add(
                    ActivityFeedEntry(
                        timestamp = wr.timestamp,
                        summary = "$timeStr | Escritura (${wr.type}) | ${wr.prompt}".take(180)
                    )
                )
            }

            uiState.dailyChallenges.filter { it.isCompleted }.forEach { ch ->
                val ts = ch.completedTimestamp
                val timeStr = if (ts > 0L) fmt.format(Date(ts)) else ch.dateKey
                entries.add(
                    ActivityFeedEntry(
                        timestamp = ts,
                        summary = "$timeStr | Reto diario | ${ch.title}".take(180)
                    )
                )
            }

            uiState.dailyExams.forEach { ex ->
                val timeStr = fmt.format(Date(ex.timestamp.coerceAtLeast(0L)))
                entries.add(
                    ActivityFeedEntry(
                        timestamp = ex.timestamp,
                        summary = "$timeStr | Examen diario | ${ex.correctCount}/${ex.totalQuestions} correctas (${ex.dateKey})".take(180)
                    )
                )
            }

            uiState.customMomActivities.filter { it.status != "PENDIENTE" }.forEach { act ->
                val timeStr = fmt.format(Date(act.createdAt.coerceAtLeast(0L)))
                entries.add(
                    ActivityFeedEntry(
                        timestamp = act.createdAt,
                        summary = "$timeStr | Tarea de Mamá | ${act.title} (${act.status})".take(180)
                    )
                )
            }

            return entries
                .sortedByDescending { it.timestamp }
                .take(25)
                .map { it.summary }
        }

        fun buildStudentActivityReportPayload(uiState: MundoCuriosoUiState): StudentActivityReportPayload {
            val recent = buildStudentActivityFeed(uiState)
            val breakdown = SubjectArea.entries.joinToString(" • ") { area ->
                val list = uiState.attempts.filter { it.subjectId == area.id }
                val ok = list.count { it.isCorrect }
                "${area.label}: $ok/${list.size}"
            }
            val lastExam = uiState.dailyExams.firstOrNull()?.let { ex ->
                "${ex.dateKey}: ${ex.correctCount}/${ex.totalQuestions}"
            } ?: "Sin examen diario aún"
            val nowLabel = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())

            return StudentActivityReportPayload(
                studentProfileId = uiState.preferences.activeProfileId,
                childName = uiState.preferences.childName.ifBlank { "Esperanza" },
                avatarKey = uiState.preferences.avatarKey.ifBlank { "buho_estrella" },
                linkedMomUid = uiState.preferences.linkedMomUid,
                totalStars = uiState.totalStars.toLong(),
                storiesCompletedCount = uiState.completedStories.size.toLong(),
                writingEntriesCount = uiState.writingEntries.size.toLong(),
                badgesUnlockedCount = uiState.badges.count { it.isUnlocked }.toLong(),
                totalMinutesLearned = uiState.preferences.totalMinutesLearned.toLong(),
                todayChallengesCompleted = uiState.todayCompletedSlotHours.size.toLong(),
                attemptsTotalCount = uiState.attempts.size.toLong(),
                attemptsCorrectCount = uiState.attempts.count { it.isCorrect }.toLong(),
                lastActivitySummary = recent.firstOrNull() ?: "Inició sesión en la aplicación",
                subjectBreakdown = breakdown,
                lastExamSummary = lastExam,
                reinforcementTopics = uiState.reinforcementSkills.map { it.skillName }.take(20),
                recentActivities = recent,
                syncedAtLabel = nowLabel
            )
        }
    }

    val activeUsernameSession: StateFlow<ActiveUsernameSession?> =
        credentialStore.activeSessionFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val provisionedAccounts: StateFlow<List<LocalUsernameAccount>> =
        credentialStore.accountsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val activeProfileUiFlow = preferencesStore.preferencesFlow
        .map { it.activeProfileId }
        .distinctUntilChanged()
        .flatMapLatest { profileId ->
            val profileRepo = app.repositoryForProfile(profileId)
            val flowA = combine(
                preferencesStore.preferencesFlow,
                profileRepo.allSkillMastery,
                profileRepo.allAttempts,
                profileRepo.completedStories,
                profileRepo.writingEntries
            ) { prefs, mastery, attempts, stories, writing ->
                Tuple5(prefs, mastery, attempts, stories, writing)
            }
            val flowB = combine(
                profileRepo.dailyChallenges,
                profileRepo.dailyExams,
                profileRepo.customMomActivities,
                profileRepo.printableTests,
                profileRepo.calendarExceptions
            ) { challenges, exams, momActs, printTests, calExceptions ->
                Tuple5(challenges, exams, momActs, printTests, calExceptions)
            }
            combine(flowA, flowB) { a, b -> a to b }
        }

    val uiState: StateFlow<MundoCuriosoUiState> = activeProfileUiFlow.map { (a, b) ->
        val prefs = a.first
        val mastery = a.second
        val attempts = a.third
        val stories = a.fourth
        val writing = a.fifth

        val challenges = b.first
        val exams = b.second
        val momActs = b.third
        val printTests = b.fourth
        val calExceptions = b.fifth

        val attemptStars = attempts.sumOf { it.starsEarned }
        val storyStars = stories.sumOf { it.starsAwarded }
        val totalStars = attemptStars + storyStars

        val today = LocalDate.now()
        val todayKey = today.toString()
        val todayException = calExceptions.firstOrNull { it.dateKey == todayKey }
        val isRest = SchedulePolicyEngine.isRestDay(today, todayException)
        val todaySlots = challenges.filter { it.dateKey == todayKey && it.isCompleted }.map { it.slotHour }.toSet()
        val completedChallengesTotal = challenges.count { it.isCompleted }

        val badges = AdaptiveLearningEngine.computeBadges(
            totalStars = totalStars,
            completedStories = stories,
            attempts = attempts,
            mastery = mastery,
            writingEntries = writing,
            challengesCompletedCount = completedChallengesTotal
        )

        val reinforcement = mastery.filter { it.status == MasteryStatus.NECESITA_PRACTICA.code }
        val hasExamToday = exams.any { it.dateKey == todayKey }

        MundoCuriosoUiState(
            preferences = prefs,
            masteryList = mastery,
            attempts = attempts,
            completedStories = stories,
            writingEntries = writing,
            dailyChallenges = challenges,
            dailyExams = exams,
            customMomActivities = momActs,
            printableTests = printTests,
            calendarExceptions = calExceptions,
            totalStars = totalStars,
            badges = badges,
            reinforcementSkills = reinforcement,
            todayCompletedSlotHours = todaySlots,
            isTodayRestDay = isRest,
            hasExamToday = hasExamToday
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MundoCuriosoUiState()
    )

    init {
        viewModelScope.launch {
            autoSyncTrigger
                .debounce(1_500L)
                .collectLatest {
                    withContext(Dispatchers.IO) {
                        performAutoActivitySync()
                    }
                }
        }
        viewModelScope.launch {
            combine(
                uiState.map { st ->
                    "${st.preferences.activeProfileId}|${st.totalStars}|${st.attempts.size}|${st.completedStories.size}|${st.writingEntries.size}|${st.dailyExams.size}|${st.todayCompletedSlotHours.size}|${st.customMomActivities.count { it.status != "PENDIENTE" }}"
                }.distinctUntilChanged(),
                activeUsernameSession.map { it?.username to it?.activitySyncSecretHex }.distinctUntilChanged()
            ) { uiSig, sessionSig ->
                "$uiSig|${sessionSig.first.orEmpty()}"
            }.distinctUntilChanged().collectLatest {
                autoSyncTrigger.tryEmit(Unit)
            }
        }
        viewModelScope.launch {
            checkForAppUpdates(silent = true)
        }
    }

    fun checkForAppUpdates(overrideRepo: String? = null, silent: Boolean = false) {
        viewModelScope.launch {
            val currentPrefs = uiState.value.preferences
            val currentCode = BuildConfig.VERSION_CODE
            val currentName = BuildConfig.VERSION_NAME

            _appUpdateState.value = _appUpdateState.value.copy(
                isChecking = true,
                statusMessage = if (silent) _appUpdateState.value.statusMessage else "Buscando nueva versión..."
            )

            val cloudConfig = withTimeoutOrNull(8_000L) {
                cloudRepo.fetchAppUpdateConfig().getOrNull()
            }

            val overrideClean = overrideRepo?.let { AppUpdateChecker.normalizeGithubRepo(it) }.orEmpty()
            val cloudRepoClean = cloudConfig?.githubRepo?.let { AppUpdateChecker.normalizeGithubRepo(it) }.orEmpty()
            val localRepoClean = AppUpdateChecker.normalizeGithubRepo(currentPrefs.configuredGithubRepo)
            val buildRepoClean = AppUpdateChecker.normalizeGithubRepo(BuildConfig.DEFAULT_GITHUB_REPO)

            val effectiveRepo = listOf(overrideClean, cloudRepoClean, localRepoClean, buildRepoClean)
                .firstOrNull { it.isNotEmpty() }
                .orEmpty()

            if (cloudRepoClean.isNotEmpty() && cloudRepoClean != localRepoClean) {
                preferencesStore.setConfiguredGithubRepo(cloudRepoClean)
            } else if (overrideClean.isNotEmpty() && overrideClean != localRepoClean) {
                preferencesStore.setConfiguredGithubRepo(overrideClean)
            }

            val cloudInfo: AppUpdateInfo? = if (cloudConfig != null &&
                (cloudConfig.latestVersionName.isNotBlank() || cloudConfig.latestVersionCode > 0L) &&
                AppUpdateChecker.isSafeHttpsUrl(cloudConfig.downloadUrl)
            ) {
                val verCode = cloudConfig.latestVersionCode.toInt()
                val verName = cloudConfig.latestVersionName.ifBlank { "v$verCode" }
                val newer = AppUpdateChecker.isRemoteVersionNewer(currentCode, currentName, verCode, verName)
                AppUpdateInfo(
                    source = "Nube",
                    githubRepo = effectiveRepo,
                    versionCode = verCode,
                    versionName = verName,
                    downloadUrl = cloudConfig.downloadUrl,
                    releasePageUrl = cloudConfig.downloadUrl,
                    releaseNotes = cloudConfig.releaseNotes.ifBlank { "Nueva versión disponible para actualizar." },
                    isNewer = newer
                )
            } else {
                null
            }

            var githubError: String? = null
            val githubInfo: AppUpdateInfo? = if (effectiveRepo.isNotEmpty()) {
                val res = withTimeoutOrNull(9_000L) {
                    AppUpdateChecker.fetchLatestFromGithub(effectiveRepo, currentCode, currentName)
                }
                if (res == null) {
                    githubError = "Tiempo de espera agotado al consultar GitHub."
                    null
                } else {
                    res.onFailure { githubError = it.localizedMessage ?: "No se pudo consultar GitHub." }
                    res.getOrNull()
                }
            } else {
                null
            }

            val candidates = listOfNotNull(githubInfo, cloudInfo)
            val newerCandidates = candidates.filter { it.isNewer }
            val chosenUpdate = when {
                newerCandidates.isNotEmpty() -> newerCandidates.firstOrNull { it.source == "GitHub" } ?: newerCandidates.first()
                else -> null
            }
            val latestAny = githubInfo ?: cloudInfo
            val nowLabel = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date())

            val statusMsg = when {
                chosenUpdate != null -> "¡Nueva versión ${chosenUpdate.versionName} lista para descargar!"
                effectiveRepo.isEmpty() && cloudInfo == null -> if (silent) "" else "Aún no hay repositorio GitHub configurado en Administración."
                githubError != null && cloudInfo == null -> if (silent) "" else githubError!!
                latestAny != null -> "Tienes la última versión instalada (v$currentName)."
                else -> if (silent) "" else "No hay actualizaciones pendientes."
            }

            _appUpdateState.value = AppUpdateUiState(
                installedVersionCode = currentCode,
                installedVersionName = currentName,
                configuredGithubRepo = effectiveRepo,
                isChecking = false,
                availableUpdate = chosenUpdate,
                latestKnownVersionName = latestAny?.versionName.orEmpty(),
                latestKnownUrl = latestAny?.downloadUrl.orEmpty(),
                statusMessage = statusMsg,
                lastCheckedLabel = nowLabel
            )
        }
    }

    fun saveConfiguredGithubRepo(rawRepo: String, onDone: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val clean = AppUpdateChecker.normalizeGithubRepo(rawRepo)
            if (clean.isEmpty()) {
                onDone(false, "Ingresa un repositorio válido (ejemplo: usuario/mundo-curioso).")
                return@launch
            }
            preferencesStore.setConfiguredGithubRepo(clean)
            checkForAppUpdates(overrideRepo = clean, silent = false)
            onDone(true, "Repositorio $clean guardado. Buscando última versión...")
        }
    }

    fun publishAppUpdateToCloud(
        rawRepo: String,
        versionCode: Int,
        versionName: String,
        downloadUrl: String,
        releaseNotes: String,
        onDone: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val cleanRepo = AppUpdateChecker.normalizeGithubRepo(rawRepo)
            if (rawRepo.isNotBlank() && cleanRepo.isEmpty()) {
                onDone(false, "Repositorio GitHub inválido (usa formato usuario/repositorio).")
                return@launch
            }
            val res = withContext(Dispatchers.IO) {
                cloudRepo.publishAppUpdateConfig(
                    rawGithubRepo = cleanRepo,
                    latestVersionCode = versionCode,
                    latestVersionName = versionName,
                    downloadUrl = downloadUrl,
                    releaseNotes = releaseNotes
                )
            }
            res.fold(
                onSuccess = {
                    if (cleanRepo.isNotEmpty()) {
                        preferencesStore.setConfiguredGithubRepo(cleanRepo)
                    }
                    checkForAppUpdates(overrideRepo = cleanRepo.ifBlank { null }, silent = false)
                    onDone(true, "Configuración de actualización publicada para todos los dispositivos.")
                },
                onFailure = { err ->
                    onDone(false, err.localizedMessage ?: "No se pudo publicar la actualización.")
                }
            )
        }
    }

    private suspend fun performAutoActivitySync() {
        val state = uiState.value
        val session = activeUsernameSession.value
        val hasUsernameSync = session != null && session.activitySyncSecretHex.length >= 32
        val payload = buildStudentActivityReportPayload(state)
        val identityKey = if (hasUsernameSync) {
            "${session!!.username}__${payload.studentProfileId}"
        } else {
            "google__${payload.studentProfileId}"
        }
        val signature = "${payload.totalStars}|${payload.attemptsTotalCount}|${payload.attemptsCorrectCount}|${payload.storiesCompletedCount}|${payload.writingEntriesCount}|${payload.todayChallengesCompleted}|${payload.lastActivitySummary}|${payload.linkedMomUid}"
        if (lastSyncedSignatures[identityKey] == signature) return

        val res = withTimeoutOrNull(10_000L) {
            cloudRepo.syncStudentActivityReport(payload, session)
        }
        if (res?.isSuccess == true) {
            lastSyncedSignatures[identityKey] = signature
        }
    }

    suspend fun recordAttempt(
        subjectId: String,
        skillId: String,
        skillName: String,
        activityTitle: String,
        questionId: String,
        isCorrect: Boolean,
        levelUsed: Int,
        sourceTag: String = "PRACTICA"
    ): MasteryUpdateOutcome {
        val outcome = currentRepo().recordExerciseAttempt(
            subjectId = subjectId,
            skillId = skillId,
            skillName = skillName,
            activityTitle = activityTitle,
            questionId = questionId,
            isCorrect = isCorrect,
            levelUsed = levelUsed,
            sourceTag = sourceTag
        )
        autoSyncTrigger.tryEmit(Unit)
        return outcome
    }

    fun recordStoryFinished(storyId: String, title: String, correct: Int, total: Int, onDone: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val activeRepo = currentRepo()
            val awarded = activeRepo.recordStoryCompletion(storyId, title, correct, total)
            preferencesStore.addLearningMinutes(3)
            autoSyncTrigger.tryEmit(Unit)
            onDone(awarded)
        }
    }

    fun saveWriting(type: String, prompt: String, content: String, feedbackNote: String) {
        viewModelScope.launch {
            currentRepo().saveWritingEntry(type, prompt, content, feedbackNote)
            preferencesStore.addLearningMinutes(3)
            autoSyncTrigger.tryEmit(Unit)
        }
    }

    fun markChallengeDone(slotHour: Int, title: String, subjectId: String) {
        viewModelScope.launch {
            currentRepo().markDailyChallengeCompleted(slotHour, title, subjectId)
            preferencesStore.addLearningMinutes(2)
            autoSyncTrigger.tryEmit(Unit)
        }
    }

    suspend fun prepareDailyExam(): DailyExamPlan {
        val activeRepo = currentRepo()
        val todayKey = LocalDate.now().toString()
        val todayAttempts = activeRepo.getAttemptsForDate(todayKey)
        val allMastery = activeRepo.getAllMasteryOnce()
        val state = uiState.value
        return AdaptiveLearningEngine.buildDailyExamPlan(
            questionCount = state.preferences.dailyExamQuestionCount,
            todayAttempts = todayAttempts,
            allMastery = allMastery,
            completedStories = state.completedStories
        )
    }

    fun submitDailyExam(
        plan: DailyExamPlan,
        answers: Map<String, String>,
        onFinished: (savedAsOfficial: Boolean, correctCount: Int) -> Unit
    ) {
        viewModelScope.launch {
            val activeRepo = currentRepo()
            val todayKey = LocalDate.now().toString()
            var correctCount = 0
            val subjectCounts = mutableMapOf<String, Pair<Int, Int>>() // correct to total
            val weakNames = mutableSetOf<String>()

            for (q in plan.questions) {
                val chosen = answers[q.id]?.trim().orEmpty()
                val isCorrect = chosen.equals(q.correctAnswer.trim(), ignoreCase = true)
                if (isCorrect) correctCount++ else weakNames.add(q.skillName)

                val prev = subjectCounts[q.subject.label] ?: (0 to 0)
                subjectCounts[q.subject.label] = (prev.first + if (isCorrect) 1 else 0) to (prev.second + 1)

                activeRepo.recordExerciseAttempt(
                    subjectId = q.subject.id,
                    skillId = q.skillId,
                    skillName = q.skillName,
                    activityTitle = "Examen diario de Mimo",
                    questionId = "${q.id}_$todayKey",
                    isCorrect = isCorrect,
                    levelUsed = q.level.level,
                    sourceTag = "EXAMEN"
                )
            }

            val breakdownObj = JSONObject()
            subjectCounts.forEach { (k, v) ->
                breakdownObj.put(k, "${v.first}/${v.second}")
            }
            val weakJson = JSONArray(weakNames.toList()).toString()
            val summary = if (weakNames.isEmpty()) {
                "¡Excelente dedicación hoy! Resolviste todo con calma y claridad."
            } else {
                "Muy buen esfuerzo. Podemos seguir practicando: ${weakNames.joinToString(", ")}."
            }

            val savedOfficial = activeRepo.saveOfficialDailyExamIfNotExists(
                DailyExamEntity(
                    dateKey = todayKey,
                    timestamp = System.currentTimeMillis(),
                    totalQuestions = plan.questions.size,
                    correctCount = correctCount,
                    isGeneralReview = plan.isGeneralReview,
                    subjectBreakdownJson = breakdownObj.toString(),
                    weakSkillsJson = weakJson,
                    feedbackSummary = summary
                )
            )
            preferencesStore.addLearningMinutes(8)
            autoSyncTrigger.tryEmit(Unit)
            onFinished(savedOfficial, correctCount)
        }
    }

    fun switchProfile(profileId: String) {
        viewModelScope.launch {
            preferencesStore.switchActiveProfile(profileId)
            autoSyncTrigger.tryEmit(Unit)
        }
    }

    fun markGuideCompleted(accountKey: String) {
        viewModelScope.launch { preferencesStore.markGuideCompleted(accountKey) }
    }

    fun setLinkedMomUid(momUid: String) {
        viewModelScope.launch {
            preferencesStore.setLinkedMomUid(momUid)
            autoSyncTrigger.tryEmit(Unit)
        }
    }

    fun updateProfile(name: String, avatar: String) {
        viewModelScope.launch { preferencesStore.updateChildProfile(name, avatar) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setSoundEnabled(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setDarkTheme(enabled) }
    }

    fun setTextScale(scale: Float) {
        viewModelScope.launch { preferencesStore.setTextScale(scale) }
    }

    fun setRemindersEnabled(enabled: Boolean, momHour: Int) {
        viewModelScope.launch {
            preferencesStore.setRemindersEnabled(enabled)
            if (enabled) {
                NotificationScheduler.scheduleAll(app, momHour)
            } else {
                NotificationScheduler.cancelAll(app)
            }
        }
    }

    fun setMomAlertHour(hour: Int, remindersEnabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setMomAlertHour(hour)
            if (remindersEnabled) {
                NotificationScheduler.scheduleAll(app, hour)
            }
        }
    }

    fun updateExamSettings(enabled: Boolean, count: Int, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesStore.updateDailyExamSettings(enabled, count, hour, minute)
        }
    }

    fun saveCalendarException(dateKey: String, isRestDay: Boolean, reason: String) {
        viewModelScope.launch {
            currentRepo().setCalendarException(dateKey, isRestDay, reason)
        }
    }

    fun setupOrUpdatePin(pin: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            preferencesStore.savePin(pin)
            _momUnlocked.value = true
            onDone()
        }
    }

    fun verifyAndUnlockMom(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = preferencesStore.verifyPin(pin)
            _momUnlocked.value = ok
            onResult(ok)
        }
    }

    fun lockMomPanel() {
        _momUnlocked.value = false
    }

    fun saveCustomMomActivity(activity: CustomMomActivityEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = currentRepo().saveCustomMomActivity(activity)
            onSaved(id)
        }
    }

    fun deleteCustomMomActivity(id: Long) {
        viewModelScope.launch { currentRepo().deleteCustomMomActivity(id) }
    }

    fun submitChildCustomActivity(
        activity: CustomMomActivityEntity,
        answers: Map<String, String>
    ) {
        viewModelScope.launch {
            val activeRepo = currentRepo()
            val questions = CustomActivityJsonCodec.decodeQuestions(activity.questionsJson)
            val hasOpen = questions.any { it.isOpenEnded }
            questions.forEach { q ->
                if (!q.isOpenEnded && q.correctAnswer.isNotBlank()) {
                    val chosen = answers[q.id]?.trim().orEmpty()
                    val ok = chosen.equals(q.correctAnswer.trim(), ignoreCase = true)
                    activeRepo.recordExerciseAttempt(
                        subjectId = activity.subjectId,
                        skillId = "mama_${activity.subjectId}",
                        skillName = activity.topic.ifBlank { activity.title },
                        activityTitle = activity.title,
                        questionId = "mom_${activity.id}_${q.id}",
                        isCorrect = ok,
                        levelUsed = activity.difficulty,
                        sourceTag = "MAMA"
                    )
                }
            }
            val updated = activity.copy(
                status = if (hasOpen) "COMPLETADA" else "REVISADA",
                childAnswersJson = CustomActivityJsonCodec.encodeStringMap(answers)
            )
            activeRepo.saveCustomMomActivity(updated)
            autoSyncTrigger.tryEmit(Unit)
        }
    }

    fun saveMomOpenReview(
        activity: CustomMomActivityEntity,
        reviewGrades: List<PaperQuestionGrade>
    ) {
        viewModelScope.launch {
            val updated = activity.copy(
                status = "REVISADA",
                momReviewJson = CustomActivityJsonCodec.encodePaperGrades(reviewGrades)
            )
            currentRepo().saveCustomMomActivity(updated)
        }
    }

    fun savePrintableTest(test: PrintableTestEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = currentRepo().savePrintableTest(test)
            onSaved(id)
        }
    }

    fun deletePrintableTest(id: Long) {
        viewModelScope.launch { currentRepo().deletePrintableTest(id) }
    }

    /**
     * Records grades from a paper test without automatically changing adaptive difficulty from a single test.
     */
    fun recordPaperTestGrades(
        test: PrintableTestEntity,
        grades: List<PaperQuestionGrade>,
        notes: String
    ) {
        viewModelScope.launch {
            val activeRepo = currentRepo()
            val questions = CustomActivityJsonCodec.decodeQuestions(test.questionsJson)
            val correctCount = grades.count { it.status == "CORRECTA" }
            val updated = test.copy(
                isGraded = true,
                paperScore = correctCount,
                paperTotal = questions.size,
                paperNotes = notes,
                questionResultsJson = CustomActivityJsonCodec.encodePaperGrades(grades)
            )
            activeRepo.savePrintableTest(updated)

            // Record in progress history tagged explicitly as "Prueba en papel"
            val today = LocalDate.now().toString()
            questions.forEachIndexed { idx, q ->
                val grade = grades.firstOrNull { it.questionIndex == idx }
                val isOk = grade?.status == "CORRECTA"
                activeRepo.recordExerciseAttempt(
                    subjectId = test.subjectId,
                    skillId = "papel_${test.subjectId}",
                    skillName = "${test.title} (Papel)",
                    activityTitle = "${test.title} • Prueba en papel",
                    questionId = "paper_${test.id}_${idx}_$today",
                    isCorrect = isOk,
                    levelUsed = test.difficulty,
                    sourceTag = "PAPEL",
                    awardStarIfFirstCorrect = false
                )
            }
        }
    }

    fun signInWithUsername(
        username: String,
        password: String,
        onResult: (UsernameAuthResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val remoteRes = withTimeoutOrNull(8_000L) {
                    cloudRepo.fetchLoginLookup(username)
                }
                remoteRes?.getOrNull()?.let { remoteAcc ->
                    credentialStore.importOrMergeAccounts(listOf(remoteAcc))
                }
                credentialStore.signIn(username, password)
            }
            if (result is UsernameAuthResult.Success) {
                autoSyncTrigger.tryEmit(Unit)
            }
            onResult(result)
        }
    }

    fun changeUsernamePassword(
        username: String,
        currentPassword: String,
        newPassword: String,
        onResult: (Result<ActiveUsernameSession>) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val outcomeRes = credentialStore.changeOwnPasswordWithOutcome(username, currentPassword, newPassword)
                outcomeRes.onSuccess { outcome ->
                    if (outcome.oldSelfChangeSecretHex.length >= 32) {
                        withTimeoutOrNull(8_000L) {
                            cloudRepo.syncSelfPasswordChangeToCloud(
                                username = outcome.updatedAccount.username,
                                oldSelfChangeSecretHex = outcome.oldSelfChangeSecretHex,
                                updatedAccount = outcome.updatedAccount,
                                newSelfChangeVerifierHex = outcome.newSelfChangeVerifierHex,
                                newCapabilityVerifierHex = outcome.newCapabilityVerifierHex
                            )
                        }
                    }
                }
                outcomeRes.map { it.session }
            }
            onResult(result)
        }
    }

    fun signOutUsername() {
        viewModelScope.launch(Dispatchers.IO) {
            credentialStore.signOutUsername()
        }
    }

    fun provisionUsernameAccountWithVerifiers(
        username: String,
        displayName: String,
        password: String,
        role: String,
        providedByEmail: String,
        createdByUsername: String = "",
        onResult: (Result<ProvisionedCredentialBundle>) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                credentialStore.provisionAccountWithVerifiers(
                    rawUsername = username,
                    displayName = displayName,
                    rawPassword = password,
                    role = role,
                    providedByEmail = providedByEmail,
                    createdByUsername = createdByUsername
                )
            }
            onResult(result)
        }
    }

    fun provisionAsDelegatedAdmin(
        actorSession: ActiveUsernameSession,
        username: String,
        displayName: String,
        password: String,
        role: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val (ok, msg) = withContext(Dispatchers.IO) {
                val localRes = credentialStore.provisionAccountWithVerifiers(
                    rawUsername = username,
                    displayName = displayName,
                    rawPassword = password,
                    role = role,
                    providedByEmail = actorSession.providedByEmail,
                    createdByUsername = actorSession.username
                )
                localRes.fold(
                    onSuccess = { bundle ->
                        val cloudRes = cloudRepo.createOrUpdateCredentialAsDelegatedAdmin(
                            actorSession = actorSession,
                            account = bundle.account,
                            selfChangeVerifierHex = bundle.selfChangeVerifierHex
                        )
                        if (cloudRes.isSuccess) {
                            true to "Usuario '${bundle.account.username}' creado por @${actorSession.username} y listo en Firestore para dispositivos nuevos."
                        } else {
                            false to "Guardado solo localmente en este teléfono. Error nube: ${cloudRes.exceptionOrNull()?.localizedMessage ?: "verifica conexión"}"
                        }
                    },
                    onFailure = { err ->
                        false to (err.message ?: "No se pudo crear el usuario.")
                    }
                )
            }
            onComplete(ok, msg)
        }
    }

    fun toggleStatusAsDelegatedAdmin(
        actorSession: ActiveUsernameSession,
        account: LocalUsernameAccount,
        newStatus: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            val msg = withContext(Dispatchers.IO) {
                credentialStore.setAccountStatus(account.username, newStatus)
                val cloudRes = cloudRepo.updateStatusAsDelegatedAdmin(actorSession, account.username, newStatus)
                cloudRes.fold(
                    onSuccess = { "Estado de @${account.username} actualizado a $newStatus en la nube." },
                    onFailure = { "Estado local actualizado. Nube: ${it.localizedMessage ?: "sin sincronizar"}" }
                )
            }
            onComplete(msg)
        }
    }

    fun setLocalUsernameStatus(username: String, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            credentialStore.setAccountStatus(username, newStatus)
        }
    }

    fun resetPasswordAsPrincipalAdminLocal(
        username: String,
        newPassword: String,
        requireChangeOnNextLogin: Boolean,
        onResult: (Result<ProvisionedCredentialBundle>) -> Unit
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                credentialStore.resetPasswordByAdminWithVerifiers(
                    rawUsername = username,
                    newRawPassword = newPassword,
                    requireChangeOnNextLogin = requireChangeOnNextLogin
                )
            }
            onResult(result)
        }
    }

    fun deleteLocalUsernameAccount(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            credentialStore.deleteAccount(username)
        }
    }

    fun resetPasswordAsDelegatedAdmin(
        actorSession: ActiveUsernameSession,
        targetUsername: String,
        newPassword: String,
        requireChangeOnNextLogin: Boolean,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val (ok, msg) = withContext(Dispatchers.IO) {
                val localRes = credentialStore.resetPasswordByAdminWithVerifiers(
                    rawUsername = targetUsername,
                    newRawPassword = newPassword,
                    requireChangeOnNextLogin = requireChangeOnNextLogin
                )
                localRes.fold(
                    onSuccess = { bundle ->
                        if (bundle.account.role !in listOf("student", "mom_tutor")) {
                            false to "Solo el administrador principal puede restablecer contraseñas de administradores."
                        } else {
                            val cloudRes = cloudRepo.createOrUpdateCredentialAsDelegatedAdmin(
                                actorSession = actorSession,
                                account = bundle.account,
                                selfChangeVerifierHex = bundle.selfChangeVerifierHex
                            )
                            if (cloudRes.isSuccess) {
                                true to "Contraseña de @${bundle.account.username} restablecida en Firestore y activada."
                            } else {
                                false to "Contraseña cambiada localmente. Error nube: ${cloudRes.exceptionOrNull()?.localizedMessage ?: "verifica conexión"}"
                            }
                        }
                    },
                    onFailure = { err ->
                        false to (err.message ?: "No se pudo restablecer la contraseña.")
                    }
                )
            }
            onComplete(ok, msg)
        }
    }

    fun deleteAsDelegatedAdmin(
        actorSession: ActiveUsernameSession,
        targetUsername: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val (ok, msg) = withContext(Dispatchers.IO) {
                val cloudRes = cloudRepo.deleteCredentialAsDelegatedAdmin(actorSession, targetUsername)
                if (cloudRes.isSuccess) {
                    credentialStore.deleteAccount(targetUsername)
                    true to "Usuario @${targetUsername.trim().lowercase()} eliminado de este dispositivo y de Firestore."
                } else {
                    false to "No se pudo eliminar: ${cloudRes.exceptionOrNull()?.localizedMessage ?: "verifica permisos o conexión"}"
                }
            }
            onComplete(ok, msg)
        }
    }

    fun lookupUserInCloudForAdmin(
        rawUsername: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val (ok, msg) = withContext(Dispatchers.IO) {
                val res = cloudRepo.fetchLoginLookup(rawUsername)
                res.fold(
                    onSuccess = { found ->
                        if (found == null) {
                            false to "No se encontró el usuario '@${rawUsername.trim().lowercase()}' en Firestore."
                        } else {
                            credentialStore.importOrMergeAccounts(listOf(found))
                            true to "Usuario @${found.username} (${found.displayName}) cargado desde Firestore."
                        }
                    },
                    onFailure = { err ->
                        false to "Error al buscar en Firestore: ${err.localizedMessage ?: "verifica conexión"}"
                    }
                )
            }
            onComplete(ok, msg)
        }
    }

    fun resetProgress() {
        viewModelScope.launch { currentRepo().resetAllChildProgress() }
    }

    override fun onCleared() {
        ttsHelper.shutdown()
        super.onCleared()
    }
}

private data class Tuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

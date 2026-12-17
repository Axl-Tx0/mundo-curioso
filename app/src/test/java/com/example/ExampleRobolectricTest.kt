package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.bank.LanguageBank
import com.example.data.local.AppDatabase
import com.example.data.local.LocalCredentialStore
import com.example.data.local.PreferencesStore
import com.example.data.local.UsernameAuthResult
import com.example.data.model.ActivityAttemptEntity
import com.example.data.model.CompletedStoryEntity
import com.example.data.model.CustomQuestionSpec
import com.example.data.model.DailyExamEntity
import com.example.data.model.PrintableTestEntity
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.WritingEntryEntity
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.CloudSyncRepository
import com.example.services.PdfAndPrintService
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Mundo Curioso`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mundo Curioso", appName)
    }

    @Test
    fun `room database persists mastery records locally`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.mundoDao()
        dao.upsertSkillMastery(
            SkillMasteryEntity(
                skillId = "math_sumas",
                subjectId = "matematicas",
                skillName = "Sumas",
                level = 2,
                attempts = 10,
                correctCount = 9
            )
        )
        val loaded = dao.getSkillMastery("math_sumas")
        assertEquals(2, loaded?.level)
        assertEquals(9, loaded?.correctCount)
        db.close()
    }

    @Test
    fun `printable A4 student sheet hides solutions and Mom sheet includes them`() {
        val test = PrintableTestEntity(
            id = 1L,
            title = "Prueba de Matemáticas",
            subjectId = "matematicas",
            studentName = "Sofía",
            dateLabel = "2026-12-07",
            instructions = "Resuelve con calma.",
            sizePreset = "CORTA",
            difficulty = 1,
            questionsJson = "[]"
        )
        val questions = listOf(
            CustomQuestionSpec("q1", "¿Cuánto es 14 + 25?", emptyList(), "39", "Sumamos unidades y decenas", false),
            CustomQuestionSpec("q2", "¿Cuánto es 6 × 7?", emptyList(), "42", "Tabla del 6", false)
        )

        val studentHtml = PdfAndPrintService.buildStudentA4Html(test, questions)
        val solutionHtml = PdfAndPrintService.buildSolutionsA4Html(test, questions)

        assertTrue(studentHtml.contains("¿Cuánto es 14 + 25?"))
        assertFalse(studentHtml.contains("39"))
        assertFalse(studentHtml.contains("SOLUCIONARIO"))

        assertTrue(solutionHtml.contains("SOLUCIONARIO"))
        assertTrue(solutionHtml.contains("39"))
        assertTrue(solutionHtml.contains("42"))
    }

    @Test
    fun `provisioned username and password supports sign-in, lockout, password change, and sign-out`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalCredentialStore(context)

        val provisioned = store.provisionAccount(
            rawUsername = "esperanza10",
            displayName = "Esperanza",
            rawPassword = "claveInicial99",
            role = "student",
            providedByEmail = LocalCredentialStore.PROVIDER_ADMIN_EMAIL
        )
        assertTrue(provisioned.isSuccess)
        val account = provisioned.getOrThrow()
        assertTrue(account.saltHex.isNotBlank())
        assertTrue(account.passwordHashHex.isNotBlank())
        assertFalse(account.passwordHashHex.contains("claveInicial99"))

        // Wrong password fails
        val wrong = store.signIn("esperanza10", "otraClave")
        assertTrue(wrong is UsernameAuthResult.Failure)

        // Valid login succeeds
        val ok = store.signIn("esperanza10", "claveInicial99")
        assertTrue(ok is UsernameAuthResult.Success)
        val session = (ok as UsernameAuthResult.Success).session
        assertEquals("esperanza10", session.username)
        assertEquals(LocalCredentialStore.PROVIDER_ADMIN_EMAIL, session.providedByEmail)
        assertTrue(session.mustChangePassword)

        // Password change updates hash and clears mustChangePassword
        val changed = store.changeOwnPassword("esperanza10", "claveInicial99", "nuevaClave2026")
        assertTrue(changed.isSuccess)
        assertFalse(changed.getOrThrow().mustChangePassword)

        // Old password no longer works, new password works
        assertTrue(store.signIn("esperanza10", "claveInicial99") is UsernameAuthResult.Failure)
        assertTrue(store.signIn("esperanza10", "nuevaClave2026") is UsernameAuthResult.Success)

        // Suspending clears active session and blocks sign-in
        store.setAccountStatus("esperanza10", "SUSPENDIDA")
        assertTrue(store.signIn("esperanza10", "nuevaClave2026") is UsernameAuthResult.Failure)
        store.signOutUsername()
    }

    @Test
    fun `legacy API PBKDF2 fallback matches standard SecretKeyFactory hash byte-for-byte`() {
        val saltHex = "00112233445566778899aabbccddeeff"
        val saltBytes = ByteArray(16) { idx ->
            saltHex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
        val password = "ClaveSegura123!".toCharArray()
        val standardHash = LocalCredentialStore.hashPassword(password.copyOf(), saltHex)
        val legacyHash = LocalCredentialStore.hashPasswordWithMacFallback(password.copyOf(), saltBytes)
        assertEquals(standardHash, legacyHash)
        assertEquals(64, legacyHash.length)
    }

    @Test
    fun `switching between Esperanza and Juliet keeps profile names, avatars, minutes, and repositories separate`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = PreferencesStore(context)
        store.ensureInitialized()

        store.switchActiveProfile("esperanza")
        val esperanzaInitial = store.preferencesFlow.first()
        assertEquals("esperanza", esperanzaInitial.activeProfileId)
        assertEquals("Esperanza", esperanzaInitial.childName)
        assertEquals("buho_estrella", esperanzaInitial.avatarKey)
        store.addLearningMinutes(5L)

        store.switchActiveProfile("juliet")
        val julietInitial = store.preferencesFlow.first()
        assertEquals("juliet", julietInitial.activeProfileId)
        assertEquals("Juliet", julietInitial.childName)
        assertEquals("libro_magico", julietInitial.avatarKey)
        assertEquals(0L, julietInitial.totalMinutesLearned)
        store.addLearningMinutes(8L)

        val julietUpdated = store.preferencesFlow.first()
        assertEquals(8L, julietUpdated.totalMinutesLearned)

        store.switchActiveProfile("esperanza")
        val esperanzaAfter = store.preferencesFlow.first()
        assertEquals("Esperanza", esperanzaAfter.childName)
        assertEquals(5L, esperanzaAfter.totalMinutesLearned)

        val app = context.applicationContext as? MundoCuriosoApp
        if (app != null) {
            val esperanzaRepo = app.repositoryForProfile("esperanza")
            val julietRepo = app.repositoryForProfile("juliet")
            assertNotSame(esperanzaRepo, julietRepo)
            assertSame(esperanzaRepo, app.repositoryForProfile("unknown_fallback"))
        }
    }

    @Test
    fun `spanish phonics bank builds P plus A equals PA audio guide and quizzes`() {
        assertEquals(listOf("A", "E", "I", "O", "U"), LanguageBank.vowelLessons.map { it.letter })
        assertEquals(16, LanguageBank.phonicsFamilies.size)
        assertTrue(LanguageBank.phonicsFamilies.all { it.syllables.size == 5 })

        val pFamily = LanguageBank.phonicsFamilies.first { it.consonant == "P" }
        val paSyllable = pFamily.syllables.first { it.vowel == "A" }
        assertEquals("PA", paSyllable.displaySyllable)
        assertEquals("pa", paSyllable.spokenSyllable)
        assertEquals("La pe con la a, suena pa, como en pato.", pFamily.spokenCombo(paSyllable))

        assertTrue(LanguageBank.syllableWordCards.isNotEmpty())
        assertTrue(LanguageBank.phonicsQuizQuestions.isNotEmpty())
        assertTrue(LanguageBank.phonicsQuizQuestions.all { it.correctAnswer in it.options })
    }

    @Test
    fun `provisionAccountWithVerifiers generates capability secret only for admin and rotates salts on password change`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalCredentialStore(context)

        val studentBundle = store.provisionAccountWithVerifiers(
            rawUsername = "juliet_alum",
            displayName = "Juliet",
            rawPassword = "julietClave1",
            role = "student",
            createdByUsername = "subadmin01"
        ).getOrThrow()
        assertTrue(studentBundle.selfChangeVerifierHex.length == 64)
        assertEquals("", studentBundle.capabilityVerifierHex)
        assertEquals("", studentBundle.account.adminCapabilitySaltHex)
        assertEquals("subadmin01", studentBundle.account.createdByUsername)

        val studentSession = (store.signIn("juliet_alum", "julietClave1") as UsernameAuthResult.Success).session
        assertEquals("", studentSession.adminCapabilitySecretHex)

        val adminBundle = store.provisionAccountWithVerifiers(
            rawUsername = "subadmin01",
            displayName = "Sub Admin",
            rawPassword = "adminClave99",
            role = "admin",
            providedByEmail = LocalCredentialStore.PROVIDER_ADMIN_EMAIL
        ).getOrThrow()
        assertTrue(adminBundle.selfChangeVerifierHex.length == 64)
        assertTrue(adminBundle.capabilityVerifierHex.length == 64)
        assertTrue(adminBundle.account.adminCapabilitySaltHex.isNotBlank())

        val adminSession = (store.signIn("subadmin01", "adminClave99") as UsernameAuthResult.Success).session
        assertTrue(adminSession.adminCapabilitySecretHex.isNotBlank())
        assertEquals(
            adminBundle.capabilityVerifierHex,
            LocalCredentialStore.sha256Hex(adminSession.adminCapabilitySecretHex)
        )

        val outcome = store.changeOwnPasswordWithOutcome("subadmin01", "adminClave99", "adminNueva2026").getOrThrow()
        assertEquals(
            adminBundle.selfChangeVerifierHex,
            LocalCredentialStore.sha256Hex(outcome.oldSelfChangeSecretHex)
        )
        assertFalse(outcome.session.mustChangePassword)
        assertTrue(outcome.newSelfChangeVerifierHex != adminBundle.selfChangeVerifierHex)
        assertTrue(outcome.newCapabilityVerifierHex != adminBundle.capabilityVerifierHex)
        assertEquals(
            outcome.newCapabilityVerifierHex,
            LocalCredentialStore.sha256Hex(outcome.session.adminCapabilitySecretHex)
        )

        // Merging a remote SUSPENDIDA update clears active session
        store.importOrMergeAccounts(listOf(outcome.updatedAccount.copy(status = "SUSPENDIDA")))
        assertNull(store.activeSessionFlow.first())
    }

    @Test
    fun `admin password reset clears lockout and rotates verifiers, and deleteAccount removes user and active session`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalCredentialStore(context)

        val initial = store.provisionAccountWithVerifiers(
            rawUsername = "juliet_reset",
            displayName = "Juliet",
            rawPassword = "claveOriginal1",
            role = "student"
        ).getOrThrow()

        // Trigger lockout + suspend account
        repeat(5) {
            store.signIn("juliet_reset", "incorrecta")
        }
        assertTrue(store.signIn("juliet_reset", "claveOriginal1") is UsernameAuthResult.Failure)
        store.setAccountStatus("juliet_reset", "SUSPENDIDA")

        // Admin resets forgotten password
        val resetBundle = store.resetPasswordByAdminWithVerifiers(
            rawUsername = "juliet_reset",
            newRawPassword = "claveTemporal2026",
            requireChangeOnNextLogin = true
        ).getOrThrow()

        assertEquals("ACTIVA", resetBundle.account.status)
        assertTrue(resetBundle.account.mustChangePassword)
        assertEquals(0, resetBundle.account.failedAttempts)
        assertEquals(0L, resetBundle.account.lockedUntilEpochMs)
        assertTrue(resetBundle.selfChangeVerifierHex != initial.selfChangeVerifierHex)

        // Old password fails, new temporary password signs in immediately
        assertTrue(store.signIn("juliet_reset", "claveOriginal1") is UsernameAuthResult.Failure)
        val loginRes = store.signIn("juliet_reset", "claveTemporal2026")
        assertTrue(loginRes is UsernameAuthResult.Success)
        assertEquals("juliet_reset", store.activeSessionFlow.first()?.username)

        // Admin deletes user: active session cleared and future sign-in fails
        store.deleteAccount("juliet_reset")
        assertNull(store.activeSessionFlow.first())
        assertTrue(store.accountsFlow.first().none { it.username == "juliet_reset" })
        assertTrue(store.signIn("juliet_reset", "claveTemporal2026") is UsernameAuthResult.Failure)
    }

    @Test
    fun `only verified axeldelvalle737 gmail email is authorized as principal email admin`() {
        assertTrue(CloudSyncRepository.isAuthorizedPrincipalAdminEmail("axeldelvalle737@gmail.com", true))
        assertTrue(CloudSyncRepository.isAuthorizedPrincipalAdminEmail(" AXELDELVALLE737@gmail.com ", true))
        assertFalse(CloudSyncRepository.isAuthorizedPrincipalAdminEmail("axeldelvalle737@gmail.com", false))
        assertFalse(CloudSyncRepository.isAuthorizedPrincipalAdminEmail("otroadmin@gmail.com", true))
        assertFalse(CloudSyncRepository.isAuthorizedPrincipalAdminEmail("", true))
        assertFalse(CloudSyncRepository.isAuthorizedPrincipalAdminEmail(null, true))
    }

    @Test
    fun `welcome button guide completion is tracked independently per email and username`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = PreferencesStore(context)

        val keyNewEmailA = PreferencesStore.buildGuideAccountKey("NuevoCorreoA@gmail.com", null)
        val keyNewEmailB = PreferencesStore.buildGuideAccountKey("otrocorreo@gmail.com", null)
        val keyUsername = PreferencesStore.buildGuideAccountKey(null, "esperanza10")

        assertEquals("email:nuevocorreoa@gmail.com", keyNewEmailA)
        assertEquals("user:esperanza10", keyUsername)
        assertEquals("guest", PreferencesStore.buildGuideAccountKey(null, null))

        assertFalse(store.preferencesFlow.first().completedGuideKeys.contains(keyNewEmailA))
        store.markGuideCompleted(keyNewEmailA)

        val keysAfterA = store.preferencesFlow.first().completedGuideKeys
        assertTrue(keysAfterA.contains(keyNewEmailA))
        assertFalse(keysAfterA.contains(keyNewEmailB))
        assertFalse(keysAfterA.contains(keyUsername))
    }

    @Test
    fun `username sign-in derives activitySyncSecretHex matching cloud selfChangeVerifier`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalCredentialStore(context)

        val bundle = store.provisionAccountWithVerifiers(
            rawUsername = "esperanza_auto",
            displayName = "Esperanza",
            rawPassword = "claveAuto2026",
            role = "student"
        ).getOrThrow()

        val login = store.signIn("esperanza_auto", "claveAuto2026") as UsernameAuthResult.Success
        assertTrue(login.session.activitySyncSecretHex.length == 64)
        assertEquals(
            bundle.selfChangeVerifierHex,
            LocalCredentialStore.sha256Hex(login.session.activitySyncSecretHex)
        )
    }

    @Test
    fun `student activity feed and automatic report payload summarize attempts, stories, writing, and exams chronologically`() {
        val state = MundoCuriosoUiState(
            attempts = listOf(
                ActivityAttemptEntity(
                    id = 1L,
                    dateKey = "2026-12-17",
                    timestamp = 1_000L,
                    subjectId = "matematicas",
                    skillId = "sumas",
                    skillName = "Sumas",
                    activityTitle = "Práctica de Sumas",
                    questionId = "q1",
                    isCorrect = true,
                    starsEarned = 1,
                    levelUsed = 1
                )
            ),
            completedStories = listOf(
                CompletedStoryEntity(
                    storyId = "st1",
                    title = "El búho curioso",
                    completedDate = "2026-12-17",
                    correctAnswers = 3,
                    totalQuestions = 3,
                    starsAwarded = 3,
                    lastReadTimestamp = 3_000L
                )
            ),
            writingEntries = listOf(
                WritingEntryEntity(
                    id = 1L,
                    dateKey = "2026-12-17",
                    timestamp = 2_000L,
                    type = "DICTADO",
                    prompt = "Palabras con P",
                    content = "pato papa",
                    feedbackNote = "Muy bien"
                )
            ),
            dailyExams = listOf(
                DailyExamEntity(
                    dateKey = "2026-12-17",
                    timestamp = 4_000L,
                    totalQuestions = 5,
                    correctCount = 5,
                    isGeneralReview = false,
                    subjectBreakdownJson = "{}",
                    weakSkillsJson = "[]",
                    feedbackSummary = "Excelente"
                )
            ),
            totalStars = 4
        )

        val feed = MundoCuriosoViewModel.buildStudentActivityFeed(state)
        assertEquals(4, feed.size)
        assertTrue(feed[0].contains("Examen diario") && feed[0].contains("5/5"))
        assertTrue(feed[1].contains("Cuentos") && feed[1].contains("El búho curioso"))
        assertTrue(feed[2].contains("Escritura"))
        assertTrue(feed[3].contains("Práctica de Sumas"))

        val payload = MundoCuriosoViewModel.buildStudentActivityReportPayload(state)
        assertEquals(4L, payload.totalStars)
        assertEquals(1L, payload.attemptsTotalCount)
        assertEquals(1L, payload.attemptsCorrectCount)
        assertTrue(payload.lastActivitySummary.contains("Examen diario"))
        assertTrue(payload.lastExamSummary.contains("2026-12-17: 5/5"))
    }

    @Test
    fun `app update checker normalizes github repo, validates https urls, compares versions, and parses apk assets`() = runBlocking {
        assertEquals(
            "axeldelvalle/mundo-curioso",
            AppUpdateChecker.normalizeGithubRepo("https://github.com/axeldelvalle/mundo-curioso.git")
        )
        assertEquals(
            "axeldelvalle/mundo-curioso",
            AppUpdateChecker.normalizeGithubRepo("axeldelvalle/mundo-curioso")
        )
        assertEquals("", AppUpdateChecker.normalizeGithubRepo("invalid repo"))

        assertTrue(AppUpdateChecker.isSafeHttpsUrl("https://github.com/axel/app/releases/download/v1.3/app.apk"))
        assertFalse(AppUpdateChecker.isSafeHttpsUrl("http://github.com/axel/app.apk"))
        assertFalse(AppUpdateChecker.isSafeHttpsUrl("javascript:alert(1)"))

        assertTrue(AppUpdateChecker.isRemoteVersionNewer(3, "1.2", 0, "v1.3"))
        assertTrue(AppUpdateChecker.isRemoteVersionNewer(3, "1.2", 14, "1.2"))
        assertFalse(AppUpdateChecker.isRemoteVersionNewer(3, "1.2", 3, "1.2"))
        assertFalse(AppUpdateChecker.isRemoteVersionNewer(3, "1.2", 0, "1.1"))

        val releaseJson = """
            {
              "tag_name": "v1.4",
              "html_url": "https://github.com/axel/mundo/releases/tag/v1.4",
              "body": "Nueva versión de Mundo Curioso (v1.4, compilación 15).",
              "assets": [
                {
                  "name": "MundoCurioso-v1.4.apk",
                  "browser_download_url": "https://github.com/axel/mundo/releases/download/v1.4/MundoCurioso-v1.4.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = AppUpdateChecker.parseGithubReleaseJson(releaseJson, 3, "1.2", "axel/mundo")
        assertEquals("1.4", parsed?.versionName)
        assertEquals(15, parsed?.versionCode)
        assertEquals(true, parsed?.isNewer)
        assertEquals(
            "https://github.com/axel/mundo/releases/download/v1.4/MundoCurioso-v1.4.apk",
            parsed?.downloadUrl
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = PreferencesStore(context)
        store.setConfiguredGithubRepo("axel/mundo")
        assertEquals("axel/mundo", store.preferencesFlow.first().configuredGithubRepo)
    }
}

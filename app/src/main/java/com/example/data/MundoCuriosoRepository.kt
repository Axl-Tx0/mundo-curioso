package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.PreferencesStore
import com.example.data.model.ActivityAttemptEntity
import com.example.data.model.CalendarExceptionEntity
import com.example.data.model.CompletedStoryEntity
import com.example.data.model.CustomMomActivityEntity
import com.example.data.model.DailyChallengeProgressEntity
import com.example.data.model.DailyExamEntity
import com.example.data.model.PrintableTestEntity
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.WritingEntryEntity
import com.example.domain.AdaptiveLearningEngine
import com.example.domain.MasteryUpdateOutcome
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class MundoCuriosoRepository(
    private val database: AppDatabase,
    val preferencesStore: PreferencesStore
) {
    private val dao = database.mundoDao()

    val preferences: Flow<AppPreferences> = preferencesStore.preferencesFlow
    val allSkillMastery: Flow<List<SkillMasteryEntity>> = dao.observeAllSkillMastery()
    val allAttempts: Flow<List<ActivityAttemptEntity>> = dao.observeAllAttempts()
    val completedStories: Flow<List<CompletedStoryEntity>> = dao.observeCompletedStories()
    val writingEntries: Flow<List<WritingEntryEntity>> = dao.observeWritingEntries()
    val dailyChallenges: Flow<List<DailyChallengeProgressEntity>> = dao.observeDailyChallenges()
    val dailyExams: Flow<List<DailyExamEntity>> = dao.observeDailyExams()
    val customMomActivities: Flow<List<CustomMomActivityEntity>> = dao.observeCustomMomActivities()
    val printableTests: Flow<List<PrintableTestEntity>> = dao.observePrintableTests()
    val calendarExceptions: Flow<List<CalendarExceptionEntity>> = dao.observeCalendarExceptions()

    suspend fun recordExerciseAttempt(
        subjectId: String,
        skillId: String,
        skillName: String,
        activityTitle: String,
        questionId: String,
        isCorrect: Boolean,
        levelUsed: Int,
        sourceTag: String = "PRACTICA",
        awardStarIfFirstCorrect: Boolean = true
    ): MasteryUpdateOutcome {
        val today = LocalDate.now().toString()
        val now = System.currentTimeMillis()
        val alreadyAwarded = if (isCorrect && awardStarIfFirstCorrect) {
            dao.findCorrectAttemptForQuestion(questionId) != null
        } else true

        val stars = if (isCorrect && awardStarIfFirstCorrect && !alreadyAwarded) 1 else 0

        dao.insertAttempt(
            ActivityAttemptEntity(
                dateKey = today,
                timestamp = now,
                subjectId = subjectId,
                skillId = skillId,
                skillName = skillName,
                activityTitle = activityTitle,
                questionId = questionId,
                isCorrect = isCorrect,
                starsEarned = stars,
                levelUsed = levelUsed,
                sourceTag = sourceTag
            )
        )

        val existingMastery = dao.getSkillMastery(skillId)
        val outcome = AdaptiveLearningEngine.applyAttempt(
            existing = existingMastery,
            subjectId = subjectId,
            skillId = skillId,
            skillName = skillName,
            isCorrect = isCorrect,
            todayKey = today,
            nowMillis = now
        )
        dao.upsertSkillMastery(outcome.updatedEntity)
        return outcome
    }

    suspend fun recordStoryCompletion(
        storyId: String,
        title: String,
        correctAnswers: Int,
        totalQuestions: Int
    ): Int {
        val today = LocalDate.now().toString()
        val now = System.currentTimeMillis()
        val existing = dao.getCompletedStory(storyId)
        // Never duplicate stars for re-reading the same story
        val starsToAward = if (existing == null) correctAnswers.coerceAtLeast(1) else 0
        val bestCorrect = maxOf(existing?.correctAnswers ?: 0, correctAnswers)

        dao.upsertCompletedStory(
            CompletedStoryEntity(
                storyId = storyId,
                title = title,
                completedDate = existing?.completedDate ?: today,
                correctAnswers = bestCorrect,
                totalQuestions = totalQuestions,
                starsAwarded = (existing?.starsAwarded ?: 0) + starsToAward,
                lastReadTimestamp = now
            )
        )
        return starsToAward
    }

    suspend fun saveWritingEntry(type: String, prompt: String, content: String, feedbackNote: String) {
        dao.insertWritingEntry(
            WritingEntryEntity(
                dateKey = LocalDate.now().toString(),
                timestamp = System.currentTimeMillis(),
                type = type,
                prompt = prompt,
                content = content,
                feedbackNote = feedbackNote
            )
        )
    }

    suspend fun markDailyChallengeCompleted(slotHour: Int, title: String, subjectId: String) {
        val today = LocalDate.now().toString()
        val key = "${today}_$slotHour"
        dao.upsertDailyChallenge(
            DailyChallengeProgressEntity(
                challengeKey = key,
                dateKey = today,
                slotHour = slotHour,
                title = title,
                subjectId = subjectId,
                isCompleted = true,
                completedTimestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveOfficialDailyExamIfNotExists(exam: DailyExamEntity): Boolean {
        val existing = dao.getDailyExamForDate(exam.dateKey)
        return if (existing == null) {
            dao.insertDailyExam(exam)
            true
        } else {
            false
        }
    }

    suspend fun getAttemptsForDate(dateKey: String) = dao.getAttemptsForDate(dateKey)

    suspend fun getAllMasteryOnce() = dao.getAllSkillMasteryOnce()

    suspend fun saveCustomMomActivity(activity: CustomMomActivityEntity): Long =
        dao.upsertCustomMomActivity(activity)

    suspend fun deleteCustomMomActivity(id: Long) = dao.deleteCustomMomActivity(id)

    suspend fun savePrintableTest(test: PrintableTestEntity): Long =
        dao.upsertPrintableTest(test)

    suspend fun deletePrintableTest(id: Long) = dao.deletePrintableTest(id)

    suspend fun setCalendarException(dateKey: String, isRestDay: Boolean, reason: String) {
        dao.upsertCalendarException(CalendarExceptionEntity(dateKey, isRestDay, reason))
    }

    suspend fun resetAllChildProgress() {
        dao.clearSkillMastery()
        dao.clearAttempts()
        dao.clearCompletedStories()
        dao.clearWritingEntries()
        dao.clearDailyChallenges()
        dao.clearDailyExams()
        dao.clearNotificationLogs()
    }
}

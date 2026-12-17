package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.data.model.ActivityAttemptEntity
import com.example.data.model.CalendarExceptionEntity
import com.example.data.model.CompletedStoryEntity
import com.example.data.model.CustomMomActivityEntity
import com.example.data.model.DailyChallengeProgressEntity
import com.example.data.model.DailyExamEntity
import com.example.data.model.NotificationDispatchLogEntity
import com.example.data.model.PrintableTestEntity
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.WritingEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MundoCuriosoDao {
    // Skill Mastery
    @Query("SELECT * FROM skill_mastery ORDER BY subjectId, skillName")
    fun observeAllSkillMastery(): Flow<List<SkillMasteryEntity>>

    @Query("SELECT * FROM skill_mastery")
    suspend fun getAllSkillMasteryOnce(): List<SkillMasteryEntity>

    @Query("SELECT * FROM skill_mastery WHERE skillId = :skillId")
    suspend fun getSkillMastery(skillId: String): SkillMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkillMastery(entity: SkillMasteryEntity)

    // Activity Attempts
    @Query("SELECT * FROM activity_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<ActivityAttemptEntity>>

    @Query("SELECT * FROM activity_attempts WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    suspend fun getAttemptsForDate(dateKey: String): List<ActivityAttemptEntity>

    @Query("SELECT * FROM activity_attempts WHERE questionId = :questionId AND isCorrect = 1 LIMIT 1")
    suspend fun findCorrectAttemptForQuestion(questionId: String): ActivityAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ActivityAttemptEntity)

    // Stories
    @Query("SELECT * FROM completed_stories ORDER BY lastReadTimestamp DESC")
    fun observeCompletedStories(): Flow<List<CompletedStoryEntity>>

    @Query("SELECT * FROM completed_stories WHERE storyId = :storyId")
    suspend fun getCompletedStory(storyId: String): CompletedStoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedStory(story: CompletedStoryEntity)

    // Writing
    @Query("SELECT * FROM writing_entries ORDER BY timestamp DESC")
    fun observeWritingEntries(): Flow<List<WritingEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWritingEntry(entry: WritingEntryEntity)

    // Daily Challenges
    @Query("SELECT * FROM daily_challenge_progress ORDER BY dateKey DESC, slotHour ASC")
    fun observeDailyChallenges(): Flow<List<DailyChallengeProgressEntity>>

    @Query("SELECT * FROM daily_challenge_progress WHERE dateKey = :dateKey")
    suspend fun getChallengesForDate(dateKey: String): List<DailyChallengeProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(entity: DailyChallengeProgressEntity)

    // Daily Exams
    @Query("SELECT * FROM daily_exams ORDER BY dateKey DESC")
    fun observeDailyExams(): Flow<List<DailyExamEntity>>

    @Query("SELECT * FROM daily_exams WHERE dateKey = :dateKey")
    suspend fun getDailyExamForDate(dateKey: String): DailyExamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyExam(exam: DailyExamEntity)

    // Custom Mom Activities
    @Query("SELECT * FROM custom_mom_activities ORDER BY createdAt DESC")
    fun observeCustomMomActivities(): Flow<List<CustomMomActivityEntity>>

    @Query("SELECT * FROM custom_mom_activities WHERE id = :id")
    suspend fun getCustomMomActivity(id: Long): CustomMomActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomMomActivity(activity: CustomMomActivityEntity): Long

    @Query("DELETE FROM custom_mom_activities WHERE id = :id")
    suspend fun deleteCustomMomActivity(id: Long)

    // Printable Tests
    @Query("SELECT * FROM printable_tests ORDER BY createdAt DESC")
    fun observePrintableTests(): Flow<List<PrintableTestEntity>>

    @Query("SELECT * FROM printable_tests WHERE id = :id")
    suspend fun getPrintableTest(id: Long): PrintableTestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrintableTest(test: PrintableTestEntity): Long

    @Query("DELETE FROM printable_tests WHERE id = :id")
    suspend fun deletePrintableTest(id: Long)

    // Notification Dispatch Log
    @Query("SELECT * FROM notification_dispatch_log WHERE dispatchKey = :key LIMIT 1")
    suspend fun getNotificationDispatch(key: String): NotificationDispatchLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationDispatch(log: NotificationDispatchLogEntity)

    // Calendar Exceptions
    @Query("SELECT * FROM calendar_exceptions")
    fun observeCalendarExceptions(): Flow<List<CalendarExceptionEntity>>

    @Query("SELECT * FROM calendar_exceptions WHERE dateKey = :dateKey")
    suspend fun getCalendarException(dateKey: String): CalendarExceptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendarException(exception: CalendarExceptionEntity)

    // Clear Progress (Family Zone only)
    @Query("DELETE FROM skill_mastery")
    suspend fun clearSkillMastery()

    @Query("DELETE FROM activity_attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM completed_stories")
    suspend fun clearCompletedStories()

    @Query("DELETE FROM writing_entries")
    suspend fun clearWritingEntries()

    @Query("DELETE FROM daily_challenge_progress")
    suspend fun clearDailyChallenges()

    @Query("DELETE FROM daily_exams")
    suspend fun clearDailyExams()

    @Query("DELETE FROM notification_dispatch_log")
    suspend fun clearNotificationLogs()
}

@Database(
    entities = [
        SkillMasteryEntity::class,
        ActivityAttemptEntity::class,
        CompletedStoryEntity::class,
        WritingEntryEntity::class,
        DailyChallengeProgressEntity::class,
        DailyExamEntity::class,
        CustomMomActivityEntity::class,
        PrintableTestEntity::class,
        NotificationDispatchLogEntity::class,
        CalendarExceptionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mundoDao(): MundoCuriosoDao
}

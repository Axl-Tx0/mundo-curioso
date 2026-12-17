package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SubjectArea(val id: String, val label: String) {
    MATEMATICAS("matematicas", "Matemáticas"),
    LECTURA("lectura", "Lectura"),
    ESCRITURA("escritura", "Escritura"),
    CUENTOS("cuentos", "Cuentos"),
    JUEGOS("juegos", "Juegos y Lógica"),
    DESCUBRE("descubre", "Descubre")
}

enum class DifficultyLevel(val level: Int, val label: String, val description: String) {
    FACIL(1, "Fácil", "Ejemplos guiados, números cómodos y pistas frecuentes"),
    INTERMEDIO(2, "Intermedio", "Mayor variedad y problemas cortos de varios pasos"),
    AVANZADO(3, "Avanzado", "Razonamiento combinado, inferencias y menos pistas"),
    EXPERTO(4, "Experto", "Desafíos integradores apropiados para 10 años");

    companion object {
        fun fromInt(value: Int): DifficultyLevel =
            entries.firstOrNull { it.level == value.coerceIn(1, 4) } ?: FACIL
    }
}

enum class MasteryStatus(val code: String, val childLabel: String, val parentLabel: String) {
    COMPRENDIDO("COMPRENDIDO", "Comprendido", "Muy bien"),
    EN_PROGRESO("EN_PROGRESO", "En progreso", "En práctica"),
    NECESITA_PRACTICA("NECESITA_PRACTICA", "Para practicar", "Puede seguir reforzando");

    companion object {
        fun fromCode(code: String): MasteryStatus =
            entries.firstOrNull { it.code == code } ?: EN_PROGRESO
    }
}

data class ExerciseQuestion(
    val id: String,
    val subject: SubjectArea,
    val skillId: String,
    val skillName: String,
    val level: DifficultyLevel,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val stepByStepExplanation: String,
    val hint: String,
    val isWrittenInput: Boolean = false,
    val isOpenEnded: Boolean = false
)

data class StoryQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val relatedParagraphIndex: Int
)

data class StoryItem(
    val id: String,
    val title: String,
    val category: String,
    val estimatedMinutes: Int,
    val level: DifficultyLevel,
    val paragraphs: List<String>,
    val questions: List<StoryQuestion>,
    val isBonus: Boolean = false
)

data class DiscoverModule(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val sections: List<Pair<String, String>>,
    val curiosities: List<String>,
    val diagramType: String,
    val questions: List<ExerciseQuestion>
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val isUnlocked: Boolean = false
)

// --- Room Entities ---

@Entity(tableName = "skill_mastery")
data class SkillMasteryEntity(
    @PrimaryKey val skillId: String,
    val subjectId: String,
    val skillName: String,
    val level: Int = 1,
    val status: String = MasteryStatus.EN_PROGRESO.code,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val consecutiveCorrect: Int = 0,
    val recentErrors: Int = 0,
    val sessionsCompleted: Int = 0,
    val lastSessionDate: String = "",
    val lastAttemptTimestamp: Long = 0L,
    val nextReviewDate: String = "",
    val levelHistory: String = "" // Pipe-separated concise log: "yyyy-MM-dd:Nv1->Nv2(motivo)"
)

@Entity(tableName = "activity_attempts")
data class ActivityAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String, // yyyy-MM-dd
    val timestamp: Long,
    val subjectId: String,
    val skillId: String,
    val skillName: String,
    val activityTitle: String,
    val questionId: String,
    val isCorrect: Boolean,
    val starsEarned: Int,
    val levelUsed: Int,
    val sourceTag: String = "PRACTICA" // PRACTICA, REFUERZO, RETO, EXAMEN, PAPEL, MAMA
)

@Entity(tableName = "completed_stories")
data class CompletedStoryEntity(
    @PrimaryKey val storyId: String,
    val title: String,
    val completedDate: String,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val starsAwarded: Int,
    val lastReadTimestamp: Long
)

@Entity(tableName = "writing_entries")
data class WritingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val timestamp: Long,
    val type: String, // REDACCION, DICTADO, ORTOGRAFIA
    val prompt: String,
    val content: String,
    val feedbackNote: String
)

@Entity(tableName = "daily_challenge_progress")
data class DailyChallengeProgressEntity(
    @PrimaryKey val challengeKey: String, // yyyy-MM-dd_slot
    val dateKey: String,
    val slotHour: Int, // 0 for main daily, or 12,15,18,21
    val title: String,
    val subjectId: String,
    val isCompleted: Boolean,
    val completedTimestamp: Long = 0L
)

@Entity(tableName = "daily_exams")
data class DailyExamEntity(
    @PrimaryKey val dateKey: String, // One official exam per day
    val timestamp: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val isGeneralReview: Boolean,
    val subjectBreakdownJson: String,
    val weakSkillsJson: String,
    val feedbackSummary: String
)

@Entity(tableName = "custom_mom_activities")
data class CustomMomActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectId: String,
    val topic: String,
    val difficulty: Int,
    val instructions: String,
    val suggestedDate: String,
    val questionsJson: String, // JSON array of CustomQuestionSpec
    val status: String = "PENDIENTE", // PENDIENTE, INICIADA, COMPLETADA, REVISADA
    val childAnswersJson: String = "[]",
    val momReviewJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "printable_tests")
data class PrintableTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectId: String,
    val studentName: String,
    val dateLabel: String,
    val instructions: String,
    val sizePreset: String, // CORTA, MEDIANA, LARGA
    val difficulty: Int,
    val questionsJson: String,
    val isGraded: Boolean = false,
    val paperScore: Int = 0,
    val paperTotal: Int = 0,
    val paperNotes: String = "",
    val questionResultsJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notification_dispatch_log")
data class NotificationDispatchLogEntity(
    @PrimaryKey val dispatchKey: String, // yyyy-MM-dd_hour_recipient
    val dateKey: String,
    val slotHour: Int,
    val recipient: String, // CHILD or MOM
    val message: String,
    val dispatchedAt: Long
)

@Entity(tableName = "calendar_exceptions")
data class CalendarExceptionEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val isRestDay: Boolean,
    val reason: String
)

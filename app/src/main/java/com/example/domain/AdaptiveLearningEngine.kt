package com.example.domain

import com.example.data.bank.DiscoverAndGamesBank
import com.example.data.bank.LanguageBank
import com.example.data.bank.MathGenerator
import com.example.data.bank.MathTopic
import com.example.data.bank.StoryBank
import com.example.data.model.ActivityAttemptEntity
import com.example.data.model.BadgeDefinition
import com.example.data.model.CompletedStoryEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExerciseQuestion
import com.example.data.model.MasteryStatus
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.SubjectArea
import com.example.data.model.WritingEntryEntity
import java.time.LocalDate
import kotlin.random.Random

data class MasteryUpdateOutcome(
    val updatedEntity: SkillMasteryEntity,
    val levelChanged: Int, // +1 up, -1 down, 0 unchanged
    val mimoMessage: String
)

data class DailyExamPlan(
    val questions: List<ExerciseQuestion>,
    val isGeneralReview: Boolean,
    val coveredSubjects: List<SubjectArea>
)

object AdaptiveLearningEngine {

    const val MIMO_UP = "¡Lo lograste! Ya estás preparada para un desafío nuevo."
    const val MIMO_KEEP = "¡Vas muy bien! Sigamos practicando para afianzar lo aprendido."
    const val MIMO_REINFORCE = "No pasa nada, cada intento te ayuda a aprender. Vamos paso a paso."
    const val MIMO_ERROR_ENCOURAGE = "¡No pasa nada! Aprender también es practicar. Vamos a verlo juntas."

    /**
     * Evaluates a single attempt without ever punishing isolated errors or deducting stars.
     */
    fun applyAttempt(
        existing: SkillMasteryEntity?,
        subjectId: String,
        skillId: String,
        skillName: String,
        isCorrect: Boolean,
        todayKey: String = LocalDate.now().toString(),
        nowMillis: Long = System.currentTimeMillis()
    ): MasteryUpdateOutcome {
        val current = existing ?: SkillMasteryEntity(
            skillId = skillId,
            subjectId = subjectId,
            skillName = skillName,
            level = 1,
            status = MasteryStatus.EN_PROGRESO.code,
            lastSessionDate = todayKey
        )

        val isNewSession = current.lastSessionDate != todayKey || current.sessionsCompleted == 0
        val newSessions = if (isNewSession) current.sessionsCompleted + 1 else current.sessionsCompleted
        val newAttempts = current.attempts + 1
        val newCorrect = current.correctCount + if (isCorrect) 1 else 0
        val newConsecutive = if (isCorrect) current.consecutiveCorrect + 1 else 0
        val newRecentErrors = if (isCorrect) (current.recentErrors - 1).coerceAtLeast(0) else current.recentErrors + 1

        // Single isolated error NEVER marks "Necesita práctica"
        val accuracy = if (newAttempts > 0) newCorrect.toFloat() / newAttempts.toFloat() else 0f

        var newLevel = current.level
        var levelChange = 0
        var history = current.levelHistory
        var newStatus = current.status

        // Criteria to level UP: >= 80% accuracy, >= 8 attempts, >= 2 sessions, consecutive >= 3, not already max
        val canLevelUp = isCorrect &&
            current.level < 4 &&
            newAttempts >= 8 &&
            accuracy >= 0.80f &&
            newSessions >= 2 &&
            newConsecutive >= 3

        // Criteria to temporarily step DOWN: repeated errors (>= 4 recent errors, >= 6 attempts, < 45% accuracy, >= 2 sessions)
        val shouldStepDown = !isCorrect &&
            current.level > 1 &&
            newRecentErrors >= 4 &&
            newAttempts >= 6 &&
            accuracy < 0.45f &&
            newSessions >= 2

        if (canLevelUp) {
            newLevel = current.level + 1
            levelChange = 1
            newStatus = MasteryStatus.EN_PROGRESO.code
            val entry = "$todayKey:Nv${current.level}->Nv$newLevel(Dominio consistente)"
            history = listOf(history, entry).filter { it.isNotBlank() }.joinToString("|")
        } else if (shouldStepDown) {
            newLevel = current.level - 1
            levelChange = -1
            newStatus = MasteryStatus.NECESITA_PRACTICA.code
            val entry = "$todayKey:Nv${current.level}->Nv$newLevel(Refuerzo paso a paso)"
            history = listOf(history, entry).filter { it.isNotBlank() }.joinToString("|")
        } else {
            // Update mastery status carefully
            newStatus = when {
                newRecentErrors >= 2 -> MasteryStatus.NECESITA_PRACTICA.code
                newCorrect >= 5 && newSessions >= 2 && accuracy >= 0.80f && newRecentErrors == 0 ->
                    MasteryStatus.COMPRENDIDO.code
                else -> MasteryStatus.EN_PROGRESO.code
            }
        }

        val nextReview = if (newStatus == MasteryStatus.NECESITA_PRACTICA.code) {
            LocalDate.parse(todayKey).plusDays(1).toString()
        } else {
            LocalDate.parse(todayKey).plusDays(3).toString()
        }

        val updated = current.copy(
            subjectId = subjectId,
            skillName = skillName,
            level = newLevel,
            status = newStatus,
            attempts = newAttempts,
            correctCount = newCorrect,
            consecutiveCorrect = if (canLevelUp) 0 else newConsecutive,
            recentErrors = if (shouldStepDown) 1 else newRecentErrors,
            sessionsCompleted = newSessions,
            lastSessionDate = todayKey,
            lastAttemptTimestamp = nowMillis,
            nextReviewDate = nextReview,
            levelHistory = history
        )

        val message = when {
            levelChange > 0 -> MIMO_UP
            levelChange < 0 || newStatus == MasteryStatus.NECESITA_PRACTICA.code -> MIMO_REINFORCE
            else -> MIMO_KEEP
        }

        return MasteryUpdateOutcome(updated, levelChange, message)
    }

    /**
     * Generates fresh reinforcement exercises (different numbers/prompts) for a skill that needs practice.
     */
    fun generateReinforcementSet(
        skill: SkillMasteryEntity,
        count: Int = 3,
        seedOffset: Int = 0
    ): List<ExerciseQuestion> {
        val level = DifficultyLevel.fromInt((skill.level - 1).coerceAtLeast(1)) // start gentler!
        val mathTopic = MathTopic.entries.firstOrNull { it.skillId == skill.skillId }
        if (mathTopic != null) {
            return MathGenerator.generateBatch(mathTopic, level, count, seedOffset = seedOffset + 77)
        }
        return when (skill.subjectId) {
            SubjectArea.ESCRITURA.id -> {
                val matching = LanguageBank.spellingQuestions.filter { it.skillId == skill.skillId }
                (matching.ifEmpty { LanguageBank.spellingQuestions }).shuffled(Random(System.nanoTime() + seedOffset)).take(count)
            }
            SubjectArea.LECTURA.id -> {
                val allReading = LanguageBank.syllableExercises + LanguageBank.readingTexts.flatMap { it.questions }
                allReading.shuffled(Random(System.nanoTime() + seedOffset)).take(count)
            }
            SubjectArea.DESCUBRE.id -> {
                DiscoverAndGamesBank.discoverModules.flatMap { it.questions }
                    .shuffled(Random(System.nanoTime() + seedOffset)).take(count)
            }
            else -> {
                (DiscoverAndGamesBank.worldQuiz + DiscoverAndGamesBank.scienceQuiz)
                    .shuffled(Random(System.nanoTime() + seedOffset)).take(count)
            }
        }
    }

    /**
     * Builds the Daily Exam strictly from skills practiced today (or previously learned skills if none today),
     * generating fresh question variations rather than copying today's exact questions.
     */
    fun buildDailyExamPlan(
        questionCount: Int,
        todayAttempts: List<ActivityAttemptEntity>,
        allMastery: List<SkillMasteryEntity>,
        completedStories: List<CompletedStoryEntity>
    ): DailyExamPlan {
        val targetCount = questionCount.coerceIn(5, 15)
        val practicedTodaySkillIds = todayAttempts.map { it.skillId }.distinct()
        val seenQuestionIds = todayAttempts.map { it.questionId }.toSet()

        val isGeneralReview = practicedTodaySkillIds.isEmpty() && completedStories.isEmpty()

        val sourceSkills = when {
            practicedTodaySkillIds.isNotEmpty() -> {
                val todaySet = allMastery.filter { it.skillId in practicedTodaySkillIds }
                val weakPrior = allMastery.filter {
                    it.status == MasteryStatus.NECESITA_PRACTICA.code && it.skillId !in practicedTodaySkillIds
                }.take(2)
                (todaySet + weakPrior).distinctBy { it.skillId }
            }
            allMastery.isNotEmpty() -> allMastery
            else -> listOf(
                SkillMasteryEntity(MathTopic.SUMAS.skillId, SubjectArea.MATEMATICAS.id, MathTopic.SUMAS.label, 1),
                SkillMasteryEntity(MathTopic.TABLAS.skillId, SubjectArea.MATEMATICAS.id, MathTopic.TABLAS.label, 1),
                SkillMasteryEntity("lec_comprension", SubjectArea.LECTURA.id, "Comprensión lectora", 1),
                SkillMasteryEntity("esc_ortografia_bv", SubjectArea.ESCRITURA.id, "Ortografía B y V", 1),
                SkillMasteryEntity("disc_espacio", SubjectArea.DESCUBRE.id, "Sistema solar", 1)
            )
        }

        val pool = mutableListOf<ExerciseQuestion>()
        var seed = 100

        for (skill in sourceSkills) {
            val level = DifficultyLevel.fromInt(skill.level)
            val mathTopic = MathTopic.entries.firstOrNull { it.skillId == skill.skillId }
            if (mathTopic != null) {
                pool += MathGenerator.generateBatch(mathTopic, level, count = 3, seedOffset = seed++)
                    .filterNot { it.id in seenQuestionIds }
            } else if (skill.subjectId == SubjectArea.LECTURA.id) {
                pool += (LanguageBank.syllableExercises + LanguageBank.readingTexts.flatMap { it.questions })
                    .filterNot { it.id in seenQuestionIds }
            } else if (skill.subjectId == SubjectArea.ESCRITURA.id) {
                pool += LanguageBank.spellingQuestions.filterNot { it.id in seenQuestionIds }
            } else if (skill.subjectId == SubjectArea.DESCUBRE.id) {
                pool += DiscoverAndGamesBank.discoverModules.flatMap { it.questions }
                    .filterNot { it.id in seenQuestionIds }
            } else {
                pool += (DiscoverAndGamesBank.worldQuiz + DiscoverAndGamesBank.scienceQuiz)
                    .filterNot { it.id in seenQuestionIds }
            }
        }

        // Also include comprehension from completed stories if practiced
        for (completed in completedStories.take(3)) {
            val story = StoryBank.stories.firstOrNull { it.id == completed.storyId }
            if (story != null) {
                pool += story.questions.map { sq ->
                    ExerciseQuestion(
                        id = "exam_${sq.id}",
                        subject = SubjectArea.CUENTOS,
                        skillId = "cuento_${story.id}",
                        skillName = story.title,
                        level = story.level,
                        prompt = "Sobre «${story.title}»: ${sq.prompt}",
                        options = sq.options,
                        correctAnswer = sq.correctAnswer,
                        stepByStepExplanation = sq.explanation,
                        hint = "Recuerda la parte del cuento relacionada con esta pregunta."
                    )
                }
            }
        }

        // Guarantee enough balanced questions from practiced areas (without inventing untaught subjects unless general review)
        val distinct = pool.distinctBy { it.prompt }.shuffled(Random(System.nanoTime())).toMutableList()
        var extraSeed = 500
        while (distinct.size < targetCount) {
            val fallbackTopic = sourceSkills
                .mapNotNull { s -> MathTopic.entries.firstOrNull { it.skillId == s.skillId } }
                .firstOrNull() ?: MathTopic.SUMAS
            val extra = MathGenerator.generateOne(fallbackTopic, DifficultyLevel.FACIL, Random(System.nanoTime() + extraSeed), extraSeed)
            extraSeed++
            if (distinct.none { it.prompt == extra.prompt }) {
                distinct.add(extra)
            }
        }

        val selected = distinct.take(targetCount)
        return DailyExamPlan(
            questions = selected,
            isGeneralReview = isGeneralReview,
            coveredSubjects = selected.map { it.subject }.distinct()
        )
    }

    fun computeBadges(
        totalStars: Int,
        completedStories: List<CompletedStoryEntity>,
        attempts: List<ActivityAttemptEntity>,
        mastery: List<SkillMasteryEntity>,
        writingEntries: List<WritingEntryEntity>,
        challengesCompletedCount: Int
    ): List<BadgeDefinition> {
        val mathCorrect = attempts.count { it.subjectId == SubjectArea.MATEMATICAS.id && it.isCorrect }
        val tablesPracticed = attempts.count { it.skillId == MathTopic.TABLAS.skillId }
        val discoverDone = attempts.count { it.subjectId == SubjectArea.DESCUBRE.id && it.isCorrect }
        val understoodCount = mastery.count { it.status == MasteryStatus.COMPRENDIDO.code }

        return listOf(
            BadgeDefinition("b_first_read", "Primera Lectura", "Completa tu primer cuento en la biblioteca.", "book", completedStories.isNotEmpty()),
            BadgeDefinition("b_5_stories", "Amiga de los Cuentos", "Lee y comprende 5 cuentos completos.", "stories", completedStories.size >= 5),
            BadgeDefinition("b_tables", "Guardiana de las Tablas", "Practica al menos 10 ejercicios de tablas.", "calculate", tablesPracticed >= 10),
            BadgeDefinition("b_math_20", "Mente Matemática", "Resuelve 20 ejercicios de matemáticas con esfuerzo.", "math", mathCorrect >= 20),
            BadgeDefinition("b_writer", "Pequeña Escritora", "Guarda 3 prácticas de escritura o dictado.", "edit", writingEntries.size >= 3),
            BadgeDefinition("b_discover", "Exploradora Curiosa", "Completa 5 preguntas de ciencia y cultura.", "science", discoverDone >= 5),
            BadgeDefinition("b_challenges", "Estrella Constante", "Completa 10 retos diarios.", "star", challengesCompletedCount >= 10),
            BadgeDefinition("b_mastery", "Aprendiz Valiente", "Domina 3 habilidades diferentes.", "trophy", understoodCount >= 3 || totalStars >= 50)
        )
    }
}

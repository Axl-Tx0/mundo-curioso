package com.example

import com.example.data.bank.MathGenerator
import com.example.data.bank.MathTopic
import com.example.data.bank.StoryBank
import com.example.data.local.AppPreferences
import com.example.data.model.ActivityAttemptEntity
import com.example.data.model.DailyChallengeProgressEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.MasteryStatus
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.SubjectArea
import com.example.data.remote.AdminInputValidator
import com.example.domain.AdaptiveLearningEngine
import com.example.domain.SchedulePolicyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {

    @Test
    fun `schedule enforces Mon-Fri 12-15-18-21 and Sat-Sun complete rest`() {
        val monday = LocalDate.of(2026, 12, 7) // Monday
        val saturday = LocalDate.of(2026, 12, 5) // Saturday
        val sunday = LocalDate.of(2026, 12, 6) // Sunday

        assertFalse(SchedulePolicyEngine.isRestDay(monday))
        assertTrue(SchedulePolicyEngine.isRestDay(saturday))
        assertTrue(SchedulePolicyEngine.isRestDay(sunday))

        // Allowed child hours on Mon-Fri: ONLY 12, 15, 18, 21
        assertTrue(SchedulePolicyEngine.isChildSlotAllowed(monday, 12))
        assertTrue(SchedulePolicyEngine.isChildSlotAllowed(monday, 15))
        assertTrue(SchedulePolicyEngine.isChildSlotAllowed(monday, 18))
        assertTrue(SchedulePolicyEngine.isChildSlotAllowed(monday, 21))
        assertFalse(SchedulePolicyEngine.isChildSlotAllowed(monday, 11))
        assertFalse(SchedulePolicyEngine.isChildSlotAllowed(monday, 22))
        assertFalse(SchedulePolicyEngine.isChildSlotAllowed(monday, 23))

        // Weekend: zero notifications allowed
        assertFalse(SchedulePolicyEngine.isChildSlotAllowed(saturday, 12))
        assertFalse(SchedulePolicyEngine.isChildSlotAllowed(sunday, 15))
        assertFalse(SchedulePolicyEngine.isMomAlertAllowed(saturday, 22))
        assertFalse(SchedulePolicyEngine.isMomAlertAllowed(sunday, 22))

        // Allowed Mom hours on Mon-Fri: 12..22, never 23 or 11
        assertTrue(SchedulePolicyEngine.isMomAlertAllowed(monday, 22))
        assertFalse(SchedulePolicyEngine.isMomAlertAllowed(monday, 23))
        assertFalse(SchedulePolicyEngine.isMomAlertAllowed(monday, 11))
    }

    @Test
    fun `mom summary triggers only when incomplete activities exist on weekday`() {
        val monday = LocalDate.of(2026, 12, 7)
        val saturday = LocalDate.of(2026, 12, 5)
        val slots = SchedulePolicyEngine.buildDailySlotsForDate(monday)

        // All completed -> null (no alert)
        val allCompleted = slots.map {
            DailyChallengeProgressEntity("${monday}_${it.slotHour}", monday.toString(), it.slotHour, it.title, it.subject.id, true)
        }
        val nonePendingMsg = SchedulePolicyEngine.buildMomPendingSummaryMessage(
            date = monday,
            scheduledSlots = slots,
            progressForDate = allCompleted,
            hasCompletedExamToday = true,
            dailyExamEnabled = true
        )
        assertNull(nonePendingMsg)

        // One slot missing -> single concise summary mentioning the missing item
        val partial = allCompleted.drop(1)
        val pendingMsg = SchedulePolicyEngine.buildMomPendingSummaryMessage(
            date = monday,
            scheduledSlots = slots,
            progressForDate = partial,
            hasCompletedExamToday = true,
            dailyExamEnabled = true
        )
        assertNotNull(pendingMsg)
        assertTrue(pendingMsg!!.contains(slots.first().title))

        // Weekend -> always null
        assertNull(
            SchedulePolicyEngine.buildMomPendingSummaryMessage(
                date = saturday,
                scheduledSlots = slots,
                progressForDate = emptyList(),
                hasCompletedExamToday = false,
                dailyExamEnabled = true
            )
        )
    }

    @Test
    fun `adaptive engine does not punish single error and requires multi-session consistency to level up`() {
        val skillId = MathTopic.MULTIPLICACIONES.skillId
        var mastery: SkillMasteryEntity? = null

        // 1 isolated error does NOT mark NECESITA_PRACTICA
        val firstErr = AdaptiveLearningEngine.applyAttempt(mastery, SubjectArea.MATEMATICAS.id, skillId, "Multiplicaciones", false, "2026-12-07")
        mastery = firstErr.updatedEntity
        assertEquals(MasteryStatus.EN_PROGRESO.code, mastery.status)
        assertEquals(1, mastery.level)

        // 2 consecutive errors marks NECESITA_PRACTICA without lowering below level 1
        val secondErr = AdaptiveLearningEngine.applyAttempt(mastery, SubjectArea.MATEMATICAS.id, skillId, "Multiplicaciones", false, "2026-12-07")
        mastery = secondErr.updatedEntity
        assertEquals(MasteryStatus.NECESITA_PRACTICA.code, mastery.status)
        assertEquals(1, mastery.level)

        // Generate fresh reinforcement exercises
        val reinforcement = AdaptiveLearningEngine.generateReinforcementSet(mastery, count = 3)
        assertEquals(3, reinforcement.size)

        // Practice well across 2 different sessions until level up criteria (>= 8 attempts, >= 80%, >= 2 sessions)
        var current: SkillMasteryEntity? = null
        repeat(6) {
            current = AdaptiveLearningEngine.applyAttempt(current, SubjectArea.MATEMATICAS.id, skillId, "Multiplicaciones", true, "2026-12-07").updatedEntity
        }
        // Still 1 session -> must stay level 1
        assertEquals(1, current!!.level)

        // Second session answers -> levels up to 2
        repeat(3) {
            current = AdaptiveLearningEngine.applyAttempt(current, SubjectArea.MATEMATICAS.id, skillId, "Multiplicaciones", true, "2026-12-08").updatedEntity
        }
        assertEquals(2, current!!.level)
    }

    @Test
    fun `daily exam evaluates practiced skills without inventing untaught ones`() {
        val attempts = listOf(
            ActivityAttemptEntity(
                dateKey = "2026-12-07",
                timestamp = 1L,
                subjectId = SubjectArea.MATEMATICAS.id,
                skillId = MathTopic.SUMAS.skillId,
                skillName = MathTopic.SUMAS.label,
                activityTitle = "Sumas",
                questionId = "q_seen_1",
                isCorrect = true,
                starsEarned = 1,
                levelUsed = 1
            )
        )
        val mastery = listOf(
            SkillMasteryEntity(MathTopic.SUMAS.skillId, SubjectArea.MATEMATICAS.id, "Sumas", level = 1)
        )
        val plan = AdaptiveLearningEngine.buildDailyExamPlan(
            questionCount = 6,
            todayAttempts = attempts,
            allMastery = mastery,
            completedStories = emptyList()
        )
        assertFalse(plan.isGeneralReview)
        assertEquals(6, plan.questions.size)
        assertTrue(plan.questions.all { it.subject == SubjectArea.MATEMATICAS })
    }

    @Test
    fun `all 100 stories and math generator answers are valid`() {
        assertEquals(100, StoryBank.stories.size)
        assertEquals(100, StoryBank.stories.map { it.id }.distinct().size)
        assertEquals(100, StoryBank.stories.map { it.title }.distinct().size)

        StoryBank.stories.forEach { story ->
            assertTrue("Missing paragraphs for ${story.id}", story.paragraphs.size >= 3)
            assertTrue("Missing questions for ${story.id}", story.questions.size >= 2)
            story.questions.forEach { q ->
                assertTrue("Answer missing in options for ${story.id}/${q.id}", q.correctAnswer in q.options)
                assertTrue("Duplicate options for ${story.id}/${q.id}", q.options.distinct().size == q.options.size)
                assertTrue("Invalid paragraph index for ${story.id}/${q.id}", q.relatedParagraphIndex in story.paragraphs.indices)
                assertTrue("Empty explanation for ${story.id}/${q.id}", q.explanation.isNotBlank())
            }
        }

        val defaults = AppPreferences()
        assertEquals("Esperanza", defaults.childName)
        assertTrue(defaults.isDarkTheme)

        MathTopic.entries.forEach { topic ->
            val batch = MathGenerator.generateBatch(topic, DifficultyLevel.INTERMEDIO, count = 5)
            assertEquals(5, batch.size)
            batch.forEach { q ->
                assertTrue(q.correctAnswer.isNotBlank())
                assertTrue(q.correctAnswer in q.options)
            }
        }
    }

    @Test
    fun `admin input validators accept valid email and normalized username`() {
        assertNull(AdminInputValidator.validateEmail("axeldelvalle737@gmail.com"))
        assertNotNull(AdminInputValidator.validateEmail("invalido"))
        assertNull(AdminInputValidator.validateUsername("Sofia_10"))
        assertNotNull(AdminInputValidator.validateUsername("ab"))
    }
}

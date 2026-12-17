package com.example.domain

import com.example.data.model.CalendarExceptionEntity
import com.example.data.model.DailyChallengeProgressEntity
import com.example.data.model.SubjectArea
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class DailyChallengeSlot(
    val slotHour: Int,
    val title: String,
    val subject: SubjectArea,
    val notificationMessage: String,
    val route: String
)

object SchedulePolicyEngine {

    // Exact allowed hours for child reminders: 12:00, 15:00, 18:00, 21:00
    val CHILD_REMINDER_HOURS = listOf(12, 15, 18, 21)
    const val ALLOWED_WINDOW_START_HOUR = 12
    const val ALLOWED_WINDOW_END_EXCLUSIVE_HOUR = 23 // Strictly before 23:00

    fun isRestDay(date: LocalDate, exception: CalendarExceptionEntity? = null): Boolean {
        if (exception != null) return exception.isRestDay
        return date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
    }

    fun isHourAllowed(hour: Int): Boolean {
        return hour in ALLOWED_WINDOW_START_HOUR until ALLOWED_WINDOW_END_EXCLUSIVE_HOUR
    }

    fun isChildSlotAllowed(date: LocalDate, hour: Int, exception: CalendarExceptionEntity? = null): Boolean {
        if (isRestDay(date, exception)) return false
        return hour in CHILD_REMINDER_HOURS
    }

    fun isMomAlertAllowed(date: LocalDate, configuredHour: Int, exception: CalendarExceptionEntity? = null): Boolean {
        if (isRestDay(date, exception)) return false
        return isHourAllowed(configuredHour)
    }

    fun buildDispatchKey(date: LocalDate, hour: Int, recipient: String): String {
        return "${date}_${hour}_$recipient"
    }

    fun buildDailySlotsForDate(date: LocalDate): List<DailyChallengeSlot> {
        val daySeed = date.dayOfYear % 4
        return when (daySeed) {
            0 -> listOf(
                DailyChallengeSlot(12, "Reto de Matemáticas", SubjectArea.MATEMATICAS, "¡Hola! Mimo tiene un reto de matemáticas preparado para ti. ¿Te animas?", "matematicas"),
                DailyChallengeSlot(15, "Aventura de Lectura", SubjectArea.CUENTOS, "¡Nueva aventura! Lee una historia y responde sus preguntas.", "cuentos"),
                DailyChallengeSlot(18, "Acertijo Curioso", SubjectArea.JUEGOS, "¡Hora de entrenar tu mente! Resuelve un acertijo de Mundo Curioso.", "juegos"),
                DailyChallengeSlot(21, "Última Misión y Examen", SubjectArea.DESCUBRE, "¡Último reto del día! Completa una pequeña misión y tu examen diario si aún está pendiente.", "retos")
            )
            1 -> listOf(
                DailyChallengeSlot(12, "Tablas y Cálculo", SubjectArea.MATEMATICAS, "¡Hola! Mimo preparó un desafío rápido de cálculo mental para ti.", "matematicas"),
                DailyChallengeSlot(15, "Taller de Escritura", SubjectArea.ESCRITURA, "¡Momento creativo! Practica ortografía y escritura con Mimo.", "escritura"),
                DailyChallengeSlot(18, "Misión Científica", SubjectArea.DESCUBRE, "¡Descubre algo asombroso hoy en Ciencias y Cultura!", "descubre"),
                DailyChallengeSlot(21, "Cierre del Día", SubjectArea.LECTURA, "¡Último reto del día! Completa una lectura breve o tu examen diario de Mimo.", "retos")
            )
            2 -> listOf(
                DailyChallengeSlot(12, "Lectura Comprensiva", SubjectArea.LECTURA, "¡Hola! Mimo tiene un texto corto y curioso esperando por ti.", "lectura"),
                DailyChallengeSlot(15, "Problemas Cotidianos", SubjectArea.MATEMATICAS, "¡Desafío de la tarde! Resuelve un problema cotidiano con ayuda de Mimo.", "matematicas"),
                DailyChallengeSlot(18, "Detective de Secuencias", SubjectArea.JUEGOS, "¡Hora de entrenar tu mente! Descubre el patrón secreto en Juegos.", "juegos"),
                DailyChallengeSlot(21, "Misión Nocturna", SubjectArea.CUENTOS, "¡Último reto del día! Lee un cuento breve o finaliza tu día con Mimo.", "retos")
            )
            else -> listOf(
                DailyChallengeSlot(12, "Exploración del Mundo", SubjectArea.DESCUBRE, "¡Hola! Mimo te invita a explorar el universo y la naturaleza hoy.", "descubre"),
                DailyChallengeSlot(15, "Cuento y Comprensión", SubjectArea.CUENTOS, "¡Nueva aventura! Abre un cuento de la biblioteca y gana estrellas.", "cuentos"),
                DailyChallengeSlot(18, "Ortografía Divertida", SubjectArea.ESCRITURA, "¡Hora de practicar palabras! Completa un ejercicio de escritura.", "escritura"),
                DailyChallengeSlot(21, "Resumen de Hoy", SubjectArea.MATEMATICAS, "¡Último reto del día! Completa una misión rápida y el examen de Mimo.", "retos")
            )
        }
    }

    /**
     * Evaluates whether a 22:00 summary alert should be sent to Mom.
     * Returns null if NO alert should be sent (e.g., rest day, all completed, or duplicate).
     */
    fun buildMomPendingSummaryMessage(
        date: LocalDate,
        scheduledSlots: List<DailyChallengeSlot>,
        progressForDate: List<DailyChallengeProgressEntity>,
        hasCompletedExamToday: Boolean,
        dailyExamEnabled: Boolean,
        exception: CalendarExceptionEntity? = null
    ): String? {
        if (isRestDay(date, exception)) return null

        val completedSlotHours = progressForDate.filter { it.isCompleted }.map { it.slotHour }.toSet()
        val pendingTitles = scheduledSlots
            .filter { it.slotHour !in completedSlotHours }
            .map { it.title }
            .toMutableList()

        if (dailyExamEnabled && !hasCompletedExamToday) {
            pendingTitles.add("el examen diario")
        }

        if (pendingTitles.isEmpty()) return null

        val listSummary = when (pendingTitles.size) {
            1 -> pendingTitles.first()
            2 -> "${pendingTitles[0]} y ${pendingTitles[1]}"
            else -> pendingTitles.dropLast(1).joinToString(", ") + " y " + pendingTitles.last()
        }
        return "Mundo Curioso: hoy quedaron pendientes $listSummary. Entra al Panel para Mamá para consultar el resumen."
    }

    fun nextOccurrenceMillis(
        hour: Int,
        minute: Int = 0,
        now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())
    ): Long {
        var candidate = now.toLocalDate().atTime(LocalTime.of(hour.coerceIn(12, 22), minute.coerceIn(0, 59)))
            .atZone(now.zone)
        if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1)
        }
        // Skip weekend rest days by default so alarms land on valid Mon-Fri slots
        while (candidate.dayOfWeek == DayOfWeek.SATURDAY || candidate.dayOfWeek == DayOfWeek.SUNDAY) {
            candidate = candidate.plusDays(1)
        }
        return candidate.toInstant().toEpochMilli()
    }
}

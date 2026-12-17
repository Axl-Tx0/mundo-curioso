package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import com.example.ui.icons.filled.EmojiEvents
import com.example.ui.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomActivityJsonCodec
import com.example.data.model.CustomMomActivityEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExerciseQuestion
import com.example.data.model.MasteryStatus
import com.example.data.model.SkillMasteryEntity
import com.example.data.model.SubjectArea
import com.example.domain.AdaptiveLearningEngine
import com.example.domain.DailyExamPlan
import com.example.domain.SchedulePolicyEngine
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.GentleFeedbackCard
import com.example.ui.components.MimoSpeechCard
import com.example.ui.components.MundoTopBar
import com.example.ui.components.OptionChoiceCard
import com.example.ui.components.SimpleProgressBarChart
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.VioletContainer
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProgressScreen(
    uiState: MundoCuriosoUiState,
    onOpenReinforcement: () -> Unit,
    onBack: () -> Unit
) {
    val subjectStats = remember(uiState.attempts) {
        SubjectArea.entries.map { area ->
            val list = uiState.attempts.filter { it.subjectId == area.id }
            val ratio = if (list.isEmpty()) 0f else list.count { it.isCorrect }.toFloat() / list.size.toFloat()
            area.label.take(7) to ratio
        }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Mi Progreso",
                stars = uiState.totalStars,
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    MimoSpeechCard(
                        title = "¡Mira todo lo que lograste, ${uiState.preferences.childName}!",
                        message = "Tienes ${uiState.totalStars} estrellas, ${uiState.completedStories.size} cuentos leídos y ${uiState.attempts.size} ejercicios practicados."
                    )
                }

                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Tu avance por materia", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(10.dp))
                            SimpleProgressBarChart(items = subjectStats)
                        }
                    }
                }

                item {
                    Button(
                        onClick = onOpenReinforcement,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ir a Mis temas para practicar (${uiState.reinforcementSkills.size})")
                    }
                }

                item {
                    Text("Tus medallas", style = MaterialTheme.typography.headlineSmall)
                }

                items(uiState.badges, key = { it.id }) { badge ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (badge.isUnlocked) SunnyYellowContainer else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (badge.isUnlocked) Color(0xFF451A03) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (badge.isUnlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (badge.isUnlocked) SunnyYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(badge.title, style = MaterialTheme.typography.titleMedium)
                                Text(badge.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                if (uiState.masteryList.isNotEmpty()) {
                    item {
                        Text("Niveles por habilidad", style = MaterialTheme.typography.headlineSmall)
                    }
                    items(uiState.masteryList, key = { it.skillId }) { skill ->
                        val status = MasteryStatus.fromCode(skill.status)
                        Card(shape = RoundedCornerShape(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skill.skillName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Nivel ${skill.level} (${DifficultyLevel.fromInt(skill.level).label}) • ${skill.correctCount}/${skill.attempts} aciertos",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when (status) {
                                        MasteryStatus.COMPRENDIDO -> EmeraldContainer
                                        MasteryStatus.EN_PROGRESO -> VioletContainer
                                        MasteryStatus.NECESITA_PRACTICA -> AmberContainer
                                    },
                                    contentColor = Color(0xFF1E1B2E)
                                ) {
                                    Text(
                                        text = status.childLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF1E1B2E),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengesAndCalendarScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onNavigate: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val today = LocalDate.now()
    val slots = remember(today) { SchedulePolicyEngine.buildDailySlotsForDate(today) }
    val weekDates = remember(today) {
        val monday = today.minusDays(((today.dayOfWeek.value - 1).toLong()))
        (0L..6L).map { monday.plusDays(it) }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Retos y Calendario",
                stars = uiState.totalStars,
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Esta semana (Lunes a Viernes)", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                weekDates.forEach { d ->
                                    val key = d.toString()
                                    val isRest = SchedulePolicyEngine.isRestDay(d, uiState.calendarExceptions.firstOrNull { it.dateKey == key })
                                    val doneCount = uiState.dailyChallenges.count { it.dateKey == key && it.isCompleted }
                                    val dayLabel = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("es", "419")).take(3)
                                    val dayBg = when {
                                        d == today -> MaterialTheme.colorScheme.primaryContainer
                                        isRest -> MaterialTheme.colorScheme.secondaryContainer
                                        doneCount > 0 -> EmeraldContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    val dayFg = when {
                                        d == today -> MaterialTheme.colorScheme.onPrimaryContainer
                                        isRest -> MaterialTheme.colorScheme.onSecondaryContainer
                                        doneCount > 0 -> Color(0xFF064E3B)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = dayBg,
                                        contentColor = dayFg
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(dayLabel, style = MaterialTheme.typography.labelMedium, color = dayFg)
                                            Text("${d.dayOfMonth}", style = MaterialTheme.typography.titleMedium, color = dayFg)
                                            Text(
                                                text = if (isRest) "Libre" else "$doneCount/4",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = dayFg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.isTodayRestDay) {
                    item {
                        MimoSpeechCard(
                            title = "Fin de semana: día de descanso",
                            message = "Los sábados y domingos son para descansar, jugar y leer libremente si te dan ganas. No hay retos obligatorios ni avisos pendientes.",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Weekend, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Las secciones siguen abiertas si quieres explorar por gusto.")
                            }
                        }
                    }
                } else {
                    item {
                        Text("Misiones de hoy", style = MaterialTheme.typography.headlineSmall)
                    }
                    items(slots, key = { it.slotHour }) { slot ->
                        val isDone = slot.slotHour in uiState.todayCompletedSlotHours
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDone) EmeraldContainer else MaterialTheme.colorScheme.surface,
                                contentColor = if (isDone) Color(0xFF064E3B) else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${slot.slotHour}:00 • ${slot.title}", style = MaterialTheme.typography.titleMedium)
                                    if (isDone) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Completado", tint = EmeraldSuccess)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(slot.notificationMessage, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onNavigate(slot.route) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ir a practicar")
                                    }
                                    if (!isDone) {
                                        OutlinedButton(onClick = {
                                            viewModel.markChallengeDone(slot.slotHour, slot.title, slot.subject.id)
                                        }) {
                                            Text("Marcar hecho")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.preferences.dailyExamEnabled) {
                    item {
                        Button(
                            onClick = { onNavigate("examen_diario") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(if (uiState.hasExamToday) "Ver o repasar Examen diario de Mimo" else "Finalizar mi día (Examen diario de Mimo)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReinforcementScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: () -> Unit
) {
    var activeSkill by remember { mutableStateOf<SkillMasteryEntity?>(null) }
    var questions by remember { mutableStateOf<List<ExerciseQuestion>>(emptyList()) }
    var idx by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var isOk by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Mis temas para practicar",
                stars = uiState.totalStars,
                onBack = {
                    if (activeSkill != null) activeSkill = null else onBack()
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeSkill == null) {
                    item {
                        MimoSpeechCard(
                            title = "Repasamos juntas a tu ritmo",
                            message = if (uiState.reinforcementSkills.isEmpty()) {
                                "¡Por ahora no tienes temas pendientes para reforzar! Cuando un tema necesite un poquito más de práctica, aparecerá aquí con ejemplos nuevos."
                            } else {
                                "Aquí reunimos los temas que vale la pena practicar un poco más con ejercicios nuevos y pistas claras."
                            }
                        )
                    }
                    items(uiState.reinforcementSkills, key = { it.skillId }) { skill ->
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(skill.skillName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Nivel ${skill.level} • ${skill.correctCount}/${skill.attempts} aciertos",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Button(onClick = {
                                    activeSkill = skill
                                    questions = AdaptiveLearningEngine.generateReinforcementSet(skill, count = 3)
                                    idx = 0
                                    chosen = ""
                                    checked = false
                                }) {
                                    Text("Practicar")
                                }
                            }
                        }
                    }
                } else {
                    val q = questions.getOrNull(idx)
                    if (q != null) {
                        item {
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Refuerzo ${idx + 1} de ${questions.size} • ${activeSkill!!.skillName}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                                    q.options.forEach { opt ->
                                        OptionChoiceCard(text = opt, selected = chosen == opt, enabled = !checked, onClick = { chosen = opt })
                                    }
                                    if (!checked) {
                                        Button(
                                            enabled = chosen.isNotBlank(),
                                            onClick = {
                                                isOk = chosen.equals(q.correctAnswer, ignoreCase = true)
                                                checked = true
                                                scope.launch {
                                                    viewModel.recordAttempt(
                                                        subjectId = q.subject.id,
                                                        skillId = activeSkill!!.skillId,
                                                        skillName = activeSkill!!.skillName,
                                                        activityTitle = "Refuerzo: ${activeSkill!!.skillName}",
                                                        questionId = "${q.id}_ref",
                                                        isCorrect = isOk,
                                                        levelUsed = q.level.level,
                                                        sourceTag = "REFUERZO"
                                                    )
                                                }
                                            }
                                        ) { Text("Comprobar") }
                                    }
                                    GentleFeedbackCard(
                                        visible = checked,
                                        isCorrect = isOk,
                                        headline = if (isOk) "¡Eso es! Cada práctica te fortalece" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                                        explanation = q.stepByStepExplanation,
                                        extraHint = q.hint
                                    )
                                    if (checked) {
                                        Button(onClick = {
                                            if (idx < questions.lastIndex) {
                                                idx++
                                                chosen = ""
                                                checked = false
                                            } else {
                                                activeSkill = null
                                            }
                                        }) {
                                            Text(if (idx < questions.lastIndex) "Siguiente ejercicio" else "Terminar repaso")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyExamScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: () -> Unit
) {
    var plan by remember { mutableStateOf<DailyExamPlan?>(null) }
    var currentIdx by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<String, String>() }
    var reviewMode by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var savedOfficial by remember { mutableStateOf(true) }
    var finalCorrect by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        plan = viewModel.prepareDailyExam()
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Examen diario de Mimo",
                stars = uiState.totalStars,
                onBack = onBack
            )
        }
    ) { padding ->
        val currentPlan = plan
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (currentPlan == null) {
                Text("Preparando tus preguntas de hoy...", modifier = Modifier.padding(24.dp))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (submitted) {
                        item {
                            val pct = if (currentPlan.questions.isNotEmpty()) (finalCorrect * 100) / currentPlan.questions.size else 0
                            MimoSpeechCard(
                                title = "¡Gracias por completar tu examen diario!",
                                message = "Respondiste $finalCorrect de ${currentPlan.questions.size} correctamente ($pct% como referencia). ¡Felicitaciones por tu esfuerzo!" +
                                    if (!savedOfficial) "\n(Nota: ya habías guardado el examen oficial de hoy; este intento quedó como práctica adicional)." else ""
                            ) {
                                Button(onClick = onBack) { Text("Volver al inicio") }
                            }
                        }
                        items(currentPlan.questions, key = { it.id }) { q ->
                            val chosen = answers[q.id].orEmpty()
                            val isOk = chosen.equals(q.correctAnswer, ignoreCase = true)
                            GentleFeedbackCard(
                                visible = true,
                                isCorrect = isOk,
                                headline = "${q.skillName}: ${if (isOk) "Correcto" else "Para seguir practicando"}",
                                explanation = "${q.prompt}\nTu respuesta: ${chosen.ifBlank { "Sin responder" }} • Correcta: ${q.correctAnswer}\n${q.stepByStepExplanation}"
                            )
                        }
                    } else if (reviewMode) {
                        item {
                            Text("Revisa tus respuestas antes de entregar", style = MaterialTheme.typography.headlineSmall)
                        }
                        items(currentPlan.questions.indices.toList()) { i ->
                            val q = currentPlan.questions[i]
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${i + 1}. ${q.prompt}", style = MaterialTheme.typography.bodyMedium)
                                        Text("Elegiste: ${answers[q.id]?.ifBlank { "Sin responder" } ?: "Sin responder"}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    }
                                    OutlinedButton(onClick = { currentIdx = i; reviewMode = false }) {
                                        Text("Editar")
                                    }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = {
                                    viewModel.submitDailyExam(currentPlan, answers.toMap()) { isOff, correct ->
                                        savedOfficial = isOff
                                        finalCorrect = correct
                                        submitted = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("submit_daily_exam_button")
                            ) {
                                Text("Entregar examen y ver explicaciones")
                            }
                        }
                    } else {
                        val q = currentPlan.questions[currentIdx]
                        item {
                            if (currentPlan.isGeneralReview) {
                                MimoSpeechCard(
                                    title = "¿Cuánto aprendiste hoy? (Repaso general)",
                                    message = "Como hoy aún no practicaste actividades, preparamos un repaso general breve y tranquilo."
                                )
                            } else {
                                Text(
                                    text = "Pregunta ${currentIdx + 1} de ${currentPlan.questions.size} • ${q.subject.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (currentIdx + 1).toFloat() / currentPlan.questions.size.toFloat() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                                    val chosen = answers[q.id].orEmpty()
                                    if (q.options.isNotEmpty()) {
                                        q.options.forEach { opt ->
                                            OptionChoiceCard(
                                                text = opt,
                                                selected = chosen == opt,
                                                enabled = true,
                                                onClick = { answers[q.id] = opt }
                                            )
                                        }
                                    } else {
                                        OutlinedTextField(
                                            value = chosen,
                                            onValueChange = { answers[q.id] = it },
                                            label = { Text("Escribe tu respuesta") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        OutlinedButton(
                                            enabled = currentIdx > 0,
                                            onClick = { currentIdx-- }
                                        ) { Text("Anterior") }
                                        if (currentIdx < currentPlan.questions.lastIndex) {
                                            Button(onClick = { currentIdx++ }) { Text("Siguiente") }
                                        } else {
                                            Button(onClick = { reviewMode = true }) { Text("Revisar respuestas") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChildMomActivitiesScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: () -> Unit
) {
    var activeActivity by remember { mutableStateOf<CustomMomActivityEntity?>(null) }
    val answers = remember { mutableStateMapOf<String, String>() }

    if (activeActivity != null) {
        val act = activeActivity!!
        val questions = remember(act.id) { CustomActivityJsonCodec.decodeQuestions(act.questionsJson) }
        val isFinished = act.status == "COMPLETADA" || act.status == "REVISADA"
        val savedChildAnswers = remember(act.childAnswersJson) { CustomActivityJsonCodec.decodeStringMap(act.childAnswersJson) }

        Scaffold(
            topBar = {
                MundoTopBar(
                    title = act.title,
                    stars = uiState.totalStars,
                    onBack = { activeActivity = null }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (act.instructions.isNotBlank()) {
                        item {
                            MimoSpeechCard(title = "Instrucciones de Mamá", message = act.instructions)
                        }
                    }
                    items(questions, key = { it.id }) { q ->
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                                if (isFinished) {
                                    val given = savedChildAnswers[q.id].orEmpty()
                                    Text("Tu respuesta: ${given.ifBlank { "Sin respuesta" }}", style = MaterialTheme.typography.bodyLarge)
                                    if (!q.isOpenEnded && q.correctAnswer.isNotBlank()) {
                                        val ok = given.equals(q.correctAnswer, ignoreCase = true)
                                        GentleFeedbackCard(
                                            visible = true,
                                            isCorrect = ok,
                                            headline = if (ok) "¡Correcto!" else "Para revisar juntas",
                                            explanation = "Respuesta esperada: ${q.correctAnswer}"
                                        )
                                    }
                                } else if (q.options.isNotEmpty() && !q.isOpenEnded) {
                                    q.options.forEach { opt ->
                                        OptionChoiceCard(
                                            text = opt,
                                            selected = answers[q.id] == opt,
                                            enabled = true,
                                            onClick = { answers[q.id] = opt }
                                        )
                                    }
                                } else {
                                    OutlinedTextField(
                                        value = answers[q.id].orEmpty(),
                                        onValueChange = { answers[q.id] = it },
                                        label = { Text("Escribe tu respuesta") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    if (!isFinished) {
                        item {
                            Button(
                                onClick = {
                                    viewModel.submitChildCustomActivity(act, answers.toMap())
                                    activeActivity = null
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text("Enviar actividad")
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Actividades de Mamá",
                stars = uiState.totalStars,
                onBack = onBack
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.customMomActivities.isEmpty()) {
                    item {
                        MimoSpeechCard(
                            title = "Aún no hay actividades asignadas",
                            message = "Cuando mamá prepare ejercicios personalizados desde la Zona Familiar, aparecerán aquí."
                        )
                    }
                } else {
                    items(uiState.customMomActivities, key = { it.id }) { act ->
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(act.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${act.topic} • Estado: ${act.status}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Button(onClick = {
                                    answers.clear()
                                    activeActivity = act
                                }) {
                                    Text(if (act.status == "PENDIENTE") "Resolver" else "Ver")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

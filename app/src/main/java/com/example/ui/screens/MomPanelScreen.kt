package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import com.example.ui.icons.filled.ContentCopy
import com.example.ui.icons.filled.PictureAsPdf
import com.example.ui.icons.filled.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.bank.LanguageBank
import com.example.data.bank.MathGenerator
import com.example.data.bank.MathTopic
import com.example.data.model.CustomActivityJsonCodec
import com.example.data.model.CustomMomActivityEntity
import com.example.data.model.CustomQuestionSpec
import com.example.data.model.DifficultyLevel
import com.example.data.model.MasteryStatus
import com.example.data.model.PaperQuestionGrade
import com.example.data.model.PrintableTestEntity
import com.example.data.model.SubjectArea
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.CloudUiState
import com.example.services.PdfAndPrintService
import com.example.ui.CloudSyncViewModel
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.MundoTopBar
import com.example.ui.components.SimpleProgressBarChart
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.VioletContainer
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MomPanelScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    cloudViewModel: CloudSyncViewModel? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val tabs = listOf("Resumen", "Actividad reciente", "Refuerzo", "Exámenes", "Crear actividades", "Pruebas A4")
    var selectedTab by remember { mutableIntStateOf(0) }
    var periodFilter by remember { mutableStateOf("Todo") } // Hoy, Semana, Mes, Todo
    var subjectFilter by remember { mutableStateOf("Todas") }
    var showResetDialog by remember { mutableStateOf(false) }

    val filteredAttempts = remember(uiState.attempts, periodFilter, subjectFilter) {
        val today = LocalDate.now()
        uiState.attempts.filter { att ->
            val dateOk = when (periodFilter) {
                "Hoy" -> att.dateKey == today.toString()
                "Semana" -> runCatching { !LocalDate.parse(att.dateKey).isBefore(today.minusDays(7)) }.getOrDefault(true)
                "Mes" -> runCatching { !LocalDate.parse(att.dateKey).isBefore(today.minusDays(30)) }.getOrDefault(true)
                else -> true
            }
            val subjOk = subjectFilter == "Todas" || att.subjectId == subjectFilter
            dateOk && subjOk
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("¿Reiniciar progreso infantil?") },
            text = {
                Text("Se borrarán estrellas, medallas, historial de ejercicios y exámenes de este dispositivo. Puedes exportar el informe PDF antes si lo deseas.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetProgress()
                        showResetDialog = false
                        Toast.makeText(context, "Progreso reiniciado", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Sí, reiniciar") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val file = buildAndSaveReportPdf(context, uiState)
                        PdfAndPrintService.sharePdfFile(context, file, "Exportar informe antes de reiniciar")
                    }) { Text("Exportar PDF") }
                    TextButton(onClick = { showResetDialog = false }) { Text("Cancelar") }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Panel para Mamá",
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
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        tabs.forEachIndexed { idx, label ->
                            FilterChip(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        // Resumen general
                        item {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Hoy", "Semana", "Mes", "Todo").forEach { p ->
                                    FilterChip(selected = periodFilter == p, onClick = { periodFilter = p }, label = { Text(p) })
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(selected = subjectFilter == "Todas", onClick = { subjectFilter = "Todas" }, label = { Text("Todas") })
                                SubjectArea.entries.forEach { area ->
                                    FilterChip(selected = subjectFilter == area.id, onClick = { subjectFilter = area.id }, label = { Text(area.label) })
                                }
                            }
                        }

                        item {
                            val totalAtt = filteredAttempts.size
                            val correctAtt = filteredAttempts.count { it.isCorrect }
                            val pct = if (totalAtt == 0) 0 else (correctAtt * 100) / totalAtt
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Resumen general de ${uiState.preferences.childName}", style = MaterialTheme.typography.titleLarge)
                                    Text("Inicio de uso: ${uiState.preferences.firstLaunchDate}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Tiempo aproximado de aprendizaje: ${uiState.preferences.totalMinutesLearned} minutos", style = MaterialTheme.typography.bodyMedium)
                                    Text("Estrellas: ${uiState.totalStars} • Medallas: ${uiState.badges.count { it.isUnlocked }}/${uiState.badges.size}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Actividades en filtro: $totalAtt • Aciertos: $correctAtt ($pct%)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    Text("Cuentos leídos: ${uiState.completedStories.size} • Escritos guardados: ${uiState.writingEntries.size}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        if (cloudViewModel != null) {
                            item {
                                val linkedKidsState by cloudViewModel.linkedChildrenState.collectAsStateWithLifecycle()
                                val liveReportsState by cloudViewModel.studentActivityReportsState.collectAsStateWithLifecycle()
                                val liveReports = (liveReportsState as? CloudUiState.Success)?.data.orEmpty()
                                if (liveReports.isNotEmpty()) {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = EmeraldContainer,
                                            contentColor = Color(0xFF0F2F2C)
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Lo que hizo la alumna (automático en vivo)", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F2F2C))
                                            liveReports.forEach { rep ->
                                                val idLabel = if (rep.accountUsername.isNotBlank()) "@${rep.accountUsername}" else "Google"
                                                Text(
                                                    "• ${rep.childName} ($idLabel): ${rep.totalStars}★ • ${rep.lastActivitySummary}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color(0xFF134E4A)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                if (linkedKidsState is CloudUiState.Success) {
                                    val kids = (linkedKidsState as CloudUiState.Success).data
                                    if (kids.isNotEmpty()) {
                                        Card(
                                            shape = RoundedCornerShape(20.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = TurquoiseContainer,
                                                contentColor = Color(0xFF0F2F2C)
                                            )
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("Perfiles vinculados en la nube", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F2F2C))
                                                kids.forEach { kid ->
                                                    Text(
                                                        "• ${kid.childName}: ${kid.totalStars} estrellas • ${kid.storiesCompletedCount} cuentos • ${kid.lastExamSummary}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = Color(0xFF134E4A)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            val chartItems = SubjectArea.entries.map { area ->
                                val list = filteredAttempts.filter { it.subjectId == area.id }
                                val ratio = if (list.isEmpty()) 0f else list.count { it.isCorrect }.toFloat() / list.size.toFloat()
                                area.label.take(7) to ratio
                            }
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Desempeño por materia", style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    SimpleProgressBarChart(items = chartItems)
                                }
                            }
                        }

                        item {
                            // Export / Print / Change PIN / Reset
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Informes y gestión", style = MaterialTheme.typography.titleMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            val pdf = buildAndSaveReportPdf(context, uiState)
                                            PdfAndPrintService.sharePdfFile(context, pdf, "Compartir informe de progreso")
                                        }) {
                                            Icon(Icons.Filled.Share, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Exportar informe PDF")
                                        }
                                        OutlinedButton(onClick = {
                                            val pdf = buildAndSaveReportPdf(context, uiState)
                                            PdfAndPrintService.printPdfFile(context, pdf, "Informe Mundo Curioso")
                                        }) {
                                            Icon(Icons.Filled.Print, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Imprimir")
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { showResetDialog = true },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text("Reiniciar historial infantil")
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Actividad reciente (remota automática en vivo + historial local)
                        if (cloudViewModel != null) {
                            item {
                                val reportsState by cloudViewModel.studentActivityReportsState.collectAsStateWithLifecycle()
                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = EmeraldContainer,
                                        contentColor = Color(0xFF0F2F2C)
                                    ),
                                    modifier = Modifier.testTag("mom_live_activity_card")
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Actividad remota automática (en vivo)",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color(0xFF0F2F2C)
                                        )
                                        Text(
                                            text = "Cada vez que la alumna hace un ejercicio, lee o termina un examen, se actualiza automáticamente sin que ella tenga que sincronizar.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF134E4A)
                                        )
                                        when (val rst = reportsState) {
                                            CloudUiState.Loading -> Text("Consultando actividad...", style = MaterialTheme.typography.bodyMedium)
                                            is CloudUiState.Error -> Text(rst.message, color = MaterialTheme.colorScheme.error)
                                            is CloudUiState.Success -> {
                                                if (rst.data.isEmpty()) {
                                                    Text(
                                                        "Aún no hay reportes remotos visibles para esta cuenta. Si entras con un correo autorizado de Tutor o vinculas tu código familiar, verás aquí todo lo que haga la alumna.",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = Color(0xFF134E4A)
                                                    )
                                                } else {
                                                    rst.data.forEach { rep ->
                                                        Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.85f)) {
                                                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                val acct = if (rep.accountUsername.isNotBlank()) "@${rep.accountUsername}" else "Google"
                                                                Text("${rep.childName} ($acct) • ${rep.syncedAtLabel}", style = MaterialTheme.typography.titleSmall, color = Color(0xFF0F2F2C))
                                                                Text(
                                                                    "${rep.totalStars}★ • ${rep.attemptsCorrectCount}/${rep.attemptsTotalCount} aciertos • ${rep.storiesCompletedCount} cuentos",
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = Color(0xFF134E4A)
                                                                )
                                                                rep.recentActivities.take(10).forEach { entry ->
                                                                    Text("• $entry", style = MaterialTheme.typography.bodySmall, color = Color(0xFF0F2F2C))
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
                        item {
                            val localFeed = remember(
                                uiState.attempts,
                                uiState.completedStories,
                                uiState.writingEntries,
                                uiState.dailyChallenges,
                                uiState.dailyExams,
                                uiState.customMomActivities
                            ) {
                                MundoCuriosoViewModel.buildStudentActivityFeed(uiState)
                            }
                            Card(shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Historial en este dispositivo (${uiState.preferences.childName})", style = MaterialTheme.typography.titleLarge)
                                    if (localFeed.isEmpty()) {
                                        Text("Aún no se registran actividades en este perfil.", style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        localFeed.forEach { line ->
                                            Text("• $line", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Temas que necesita reforzar + Niveles adaptativos
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = TurquoiseContainer,
                                    contentColor = Color(0xFF134E4A)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Temas que necesita reforzar", style = MaterialTheme.typography.titleLarge, color = Color(0xFF134E4A))
                                    val recs = uiState.reinforcementSkills
                                    if (recs.isEmpty()) {
                                        Text("¡Muy bien! Por ahora no hay temas marcados para refuerzo prioritario.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF134E4A))
                                    } else {
                                        recs.forEach { s ->
                                            Text("• Recomendar: Practicar ${s.skillName} (Nivel ${s.level}, ${s.correctCount}/${s.attempts} aciertos)", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF134E4A))
                                        }
                                    }
                                }
                            }
                        }
                        items(uiState.masteryList, key = { it.skillId }) { skill ->
                            val status = MasteryStatus.fromCode(skill.status)
                            Card(shape = RoundedCornerShape(18.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(skill.skillName, style = MaterialTheme.typography.titleMedium)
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
                                                text = status.parentLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF1E1B2E),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Text("Nivel ${skill.level} (${DifficultyLevel.fromInt(skill.level).label}) • Sesiones: ${skill.sessionsCompleted} • Última práctica: ${skill.lastSessionDate}", style = MaterialTheme.typography.bodyMedium)
                                    if (skill.levelHistory.isNotBlank()) {
                                        Text("Evolución: ${skill.levelHistory.replace("|", " → ")}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Exámenes diarios + configuración
                        item {
                            var examEnabled by remember(uiState.preferences.dailyExamEnabled) { mutableStateOf(uiState.preferences.dailyExamEnabled) }
                            var examCount by remember(uiState.preferences.dailyExamQuestionCount) { mutableIntStateOf(uiState.preferences.dailyExamQuestionCount) }
                            var examHour by remember(uiState.preferences.dailyExamSuggestedHour) { mutableIntStateOf(uiState.preferences.dailyExamSuggestedHour) }

                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Configuración del Examen diario de Mimo", style = MaterialTheme.typography.titleLarge)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Habilitar examen diario", style = MaterialTheme.typography.titleMedium)
                                        Switch(checked = examEnabled, onCheckedChange = {
                                            examEnabled = it
                                            viewModel.updateExamSettings(it, examCount, examHour, 30)
                                        })
                                    }
                                    Text("Cantidad de preguntas (5 a 15): $examCount", style = MaterialTheme.typography.labelLarge)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(5, 8, 10, 12, 15).forEach { c ->
                                            FilterChip(
                                                selected = examCount == c,
                                                onClick = {
                                                    examCount = c
                                                    viewModel.updateExamSettings(examEnabled, c, examHour, 30)
                                                },
                                                label = { Text("$c") }
                                            )
                                        }
                                    }
                                    Text("Hora sugerida (entre 12:00 y 22:00):", style = MaterialTheme.typography.labelLarge)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(18, 19, 20, 21).forEach { hr ->
                                            FilterChip(
                                                selected = examHour == hr,
                                                onClick = {
                                                    examHour = hr
                                                    viewModel.updateExamSettings(examEnabled, examCount, hr, 30)
                                                },
                                                label = { Text("$hr:30") }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(uiState.dailyExams, key = { it.dateKey }) { exam ->
                            val pct = if (exam.totalQuestions > 0) (exam.correctCount * 100) / exam.totalQuestions else 0
                            Card(shape = RoundedCornerShape(18.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Fecha: ${exam.dateKey} • Resultado: ${exam.correctCount}/${exam.totalQuestions} ($pct%)", style = MaterialTheme.typography.titleMedium)
                                    Text(exam.feedbackSummary, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    4 -> {
                        // Crear actividades personalizadas
                        item {
                            CustomActivityCreatorCard(
                                uiState = uiState,
                                viewModel = viewModel,
                                cloudViewModel = cloudViewModel
                            )
                        }
                        items(uiState.customMomActivities, key = { it.id }) { act ->
                            CustomActivityAdminRow(activity = act, viewModel = viewModel)
                        }
                    }

                    else -> {
                        // Pruebas A4 imprimibles y corrección en papel
                        item {
                            PrintableTestCreatorCard(uiState = uiState, viewModel = viewModel)
                        }
                        items(uiState.printableTests, key = { it.id }) { test ->
                            PrintableTestRowCard(test = test, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomActivityCreatorCard(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    cloudViewModel: CloudSyncViewModel? = null
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(SubjectArea.MATEMATICAS) }
    var difficulty by remember { mutableIntStateOf(1) }

    var qPrompt by remember { mutableStateOf("") }
    var qOptA by remember { mutableStateOf("") }
    var qOptB by remember { mutableStateOf("") }
    var qCorrect by remember { mutableStateOf("") }
    var isOpenEnded by remember { mutableStateOf(false) }
    val draftQuestions = remember { mutableStateListOf<CustomQuestionSpec>() }

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Crear actividades personalizadas", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título de la actividad") },
                modifier = Modifier.fillMaxWidth().testTag("custom_activity_title")
            )
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Tema (ej. Tabla del 6, Uso de B/V)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Instrucciones para ${uiState.preferences.childName}") },
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(SubjectArea.MATEMATICAS, SubjectArea.ESCRITURA, SubjectArea.LECTURA, SubjectArea.DESCUBRE).forEach { s ->
                    FilterChip(selected = selectedSubject == s, onClick = { selectedSubject = s }, label = { Text(s.label) })
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DifficultyLevel.entries.forEach { d ->
                    FilterChip(selected = difficulty == d.level, onClick = { difficulty = d.level }, label = { Text(d.label) })
                }
            }

            Text("Agregar pregunta (${draftQuestions.size} agregadas):", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("Enunciado de la pregunta") }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isOpenEnded, onCheckedChange = { isOpenEnded = it })
                Text("Respuesta abierta (la revisa mamá)")
            }
            if (!isOpenEnded) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qOptA, onValueChange = { qOptA = it }, label = { Text("Opción A (correcta o texto)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = qOptB, onValueChange = { qOptB = it }, label = { Text("Opción B") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = qCorrect, onValueChange = { qCorrect = it }, label = { Text("Respuesta correcta exacta") }, modifier = Modifier.fillMaxWidth())
            }
            OutlinedButton(
                enabled = qPrompt.isNotBlank(),
                onClick = {
                    val opts = listOf(qOptA.trim(), qOptB.trim()).filter { it.isNotBlank() }
                    draftQuestions.add(
                        CustomQuestionSpec(
                            id = "cq_${System.currentTimeMillis()}_${draftQuestions.size}",
                            prompt = qPrompt.trim(),
                            options = if (isOpenEnded) emptyList() else opts,
                            correctAnswer = if (isOpenEnded) "" else qCorrect.trim().ifBlank { qOptA.trim() },
                            isOpenEnded = isOpenEnded
                        )
                    )
                    qPrompt = ""
                    qOptA = ""
                    qOptB = ""
                    qCorrect = ""
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Añadir pregunta")
            }

            val linkedKids = if (cloudViewModel != null) {
                val st by cloudViewModel.linkedChildrenState.collectAsStateWithLifecycle()
                (st as? CloudUiState.Success)?.data.orEmpty()
            } else emptyList()

            Button(
                enabled = title.isNotBlank() && draftQuestions.isNotEmpty(),
                onClick = {
                    val entity = CustomMomActivityEntity(
                        title = title.trim(),
                        subjectId = selectedSubject.id,
                        topic = topic.trim().ifBlank { selectedSubject.label },
                        difficulty = difficulty,
                        instructions = instructions.trim(),
                        suggestedDate = LocalDate.now().toString(),
                        questionsJson = CustomActivityJsonCodec.encodeQuestions(draftQuestions.toList()),
                        status = "PENDIENTE"
                    )
                    viewModel.saveCustomMomActivity(entity) {
                        linkedKids.firstOrNull()?.let { kid ->
                            cloudViewModel?.sendCustomActivityToLinkedChild(kid.userId, entity)
                        }
                        Toast.makeText(context, "Actividad asignada a ${uiState.preferences.childName}", Toast.LENGTH_SHORT).show()
                        title = ""
                        topic = ""
                        instructions = ""
                        draftQuestions.clear()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("assign_custom_activity_button")
            ) {
                Text("Guardar y asignar a ${uiState.preferences.childName}")
            }
        }
    }
}

@Composable
private fun CustomActivityAdminRow(
    activity: CustomMomActivityEntity,
    viewModel: MundoCuriosoViewModel
) {
    val context = LocalContext.current
    var showReview by remember { mutableStateOf(false) }
    val questions = remember(activity.questionsJson) { CustomActivityJsonCodec.decodeQuestions(activity.questionsJson) }
    val childAnswers = remember(activity.childAnswersJson) { CustomActivityJsonCodec.decodeStringMap(activity.childAnswersJson) }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(activity.title, style = MaterialTheme.typography.titleMedium)
                    Text("${activity.topic} • ${questions.size} preguntas • Estado: ${activity.status}", style = MaterialTheme.typography.bodyMedium)
                }
                Row {
                    IconButton(onClick = {
                        viewModel.saveCustomMomActivity(
                            activity.copy(id = 0, title = "${activity.title} (Copia)", status = "PENDIENTE", childAnswersJson = "[]", momReviewJson = "[]")
                        )
                        Toast.makeText(context, "Actividad duplicada", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Duplicar actividad")
                    }
                    IconButton(onClick = { viewModel.deleteCustomMomActivity(activity.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar actividad")
                    }
                }
            }
            if (activity.status == "COMPLETADA" || activity.status == "REVISADA") {
                OutlinedButton(onClick = { showReview = !showReview }) {
                    Text(if (showReview) "Ocultar respuestas" else "Revisar respuestas")
                }
            }
            if (showReview) {
                questions.forEachIndexed { idx, q ->
                    Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.labelLarge)
                    Text("Respuesta de la niña: ${childAnswers[q.id]?.ifBlank { "Sin respuesta" } ?: "Sin respuesta"}", style = MaterialTheme.typography.bodyMedium)
                }
                if (activity.status == "COMPLETADA") {
                    Button(onClick = {
                        val grades = questions.indices.map { PaperQuestionGrade(it, "CORRECTA", "Revisado con cariño") }
                        viewModel.saveMomOpenReview(activity, grades)
                    }) { Text("Marcar como revisada") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrintableTestCreatorCard(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("Práctica semanal de Mundo Curioso") }
    var instructions by remember { mutableStateOf("Lee con calma cada consigna y muestra tu procedimiento en los espacios.") }
    var subject by remember { mutableStateOf(SubjectArea.MATEMATICAS) }
    var sizePreset by remember { mutableStateOf("CORTA") } // CORTA (5), MEDIANA (8), LARGA (12)
    var difficulty by remember { mutableIntStateOf(1) }

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Crear prueba para imprimir (A4 PDF)", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título de la prueba") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instrucciones") }, modifier = Modifier.fillMaxWidth())
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(SubjectArea.MATEMATICAS, SubjectArea.ESCRITURA, SubjectArea.LECTURA, SubjectArea.DESCUBRE).forEach { s ->
                    FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s.label) })
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("CORTA" to "Corta (5)", "MEDIANA" to "Mediana (8)", "LARGA" to "Larga (12)").forEach { (id, lbl) ->
                    FilterChip(selected = sizePreset == id, onClick = { sizePreset = id }, label = { Text(lbl) })
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DifficultyLevel.entries.forEach { lvl ->
                    FilterChip(selected = difficulty == lvl.level, onClick = { difficulty = lvl.level }, label = { Text(lvl.label) })
                }
            }
            Button(
                onClick = {
                    val count = when (sizePreset) {
                        "MEDIANA" -> 8
                        "LARGA" -> 12
                        else -> 5
                    }
                    val lvl = DifficultyLevel.fromInt(difficulty)
                    val generated: List<CustomQuestionSpec> = when (subject) {
                        SubjectArea.MATEMATICAS -> {
                            val list = MathGenerator.generateBatch(MathTopic.SUMAS, lvl, count / 2 + 1) +
                                MathGenerator.generateBatch(MathTopic.MULTIPLICACIONES, lvl, count / 2)
                            list.take(count).map {
                                CustomQuestionSpec(it.id, it.prompt, emptyList(), it.correctAnswer, it.stepByStepExplanation, false)
                            }
                        }
                        SubjectArea.ESCRITURA -> {
                            LanguageBank.spellingQuestions.take(count).map {
                                CustomQuestionSpec(it.id, it.prompt, it.options, it.correctAnswer, it.stepByStepExplanation, false)
                            }
                        }
                        else -> {
                            LanguageBank.readingTexts.flatMap { it.questions }.take(count).map {
                                CustomQuestionSpec(it.id, it.prompt, it.options, it.correctAnswer, it.stepByStepExplanation, false)
                            }
                        }
                    }

                    viewModel.savePrintableTest(
                        PrintableTestEntity(
                            title = title.trim().ifBlank { "Prueba Mundo Curioso" },
                            subjectId = subject.id,
                            studentName = uiState.preferences.childName,
                            dateLabel = LocalDate.now().toString(),
                            instructions = instructions.trim(),
                            sizePreset = sizePreset,
                            difficulty = difficulty,
                            questionsJson = CustomActivityJsonCodec.encodeQuestions(generated)
                        )
                    ) {
                        Toast.makeText(context, "Prueba A4 creada y lista para imprimir", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("create_printable_test_button")
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Crear prueba A4 y solucionario")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrintableTestRowCard(
    test: PrintableTestEntity,
    viewModel: MundoCuriosoViewModel
) {
    val context = LocalContext.current
    val questions = remember(test.questionsJson) { CustomActivityJsonCodec.decodeQuestions(test.questionsJson) }
    var showGrading by remember { mutableStateOf(false) }
    var notes by remember(test.paperNotes) { mutableStateOf(test.paperNotes) }
    val statusPerQ = remember(test.id) {
        mutableStateListOf<String>().apply {
            val saved = CustomActivityJsonCodec.decodePaperGrades(test.questionResultsJson)
            questions.indices.forEach { idx ->
                add(saved.firstOrNull { it.questionIndex == idx }?.status ?: "CORRECTA")
            }
        }
    }

    Card(shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(test.title, style = MaterialTheme.typography.titleMedium)
                    Text("${questions.size} preguntas • ${test.dateLabel}" + if (test.isGraded) " • Calificada: ${test.paperScore}/${test.paperTotal}" else "", style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { viewModel.deletePrintableTest(test.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar prueba")
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = {
                    val file = PdfAndPrintService.generateStudentA4Pdf(context, test, questions)
                    PdfAndPrintService.printPdfFile(context, file, "${test.title} (Alumna)")
                }) {
                    Icon(Icons.Filled.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Imprimir hoja alumna")
                }
                OutlinedButton(onClick = {
                    val file = PdfAndPrintService.generateStudentA4Pdf(context, test, questions)
                    PdfAndPrintService.sharePdfFile(context, file, "Guardar/Compartir PDF Alumna")
                }) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF Alumna")
                }
                OutlinedButton(onClick = {
                    val file = PdfAndPrintService.generateSolutionsA4Pdf(context, test, questions)
                    PdfAndPrintService.sharePdfFile(context, file, "Solucionario para Mamá")
                }) {
                    Text("Solucionario Mamá")
                }
                OutlinedButton(onClick = { showGrading = !showGrading }) {
                    Text(if (showGrading) "Cerrar corrección" else "Registrar resultado en papel")
                }
            }

            if (showGrading) {
                Text("Registra cómo le fue en papel (no cambia niveles automáticamente por una sola prueba):", style = MaterialTheme.typography.labelLarge)
                questions.forEachIndexed { idx, q ->
                    Text("${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CORRECTA" to "Correcta", "PARCIAL" to "Parcial", "PRACTICAR" to "Practicar").forEach { (code, lbl) ->
                            FilterChip(
                                selected = statusPerQ.getOrNull(idx) == code,
                                onClick = { if (idx < statusPerQ.size) statusPerQ[idx] = code },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Comentarios respetuosos de Mamá") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    val grades = statusPerQ.mapIndexed { idx, st -> PaperQuestionGrade(idx, st, "") }
                    viewModel.recordPaperTestGrades(test, grades, notes)
                    showGrading = false
                    Toast.makeText(context, "Resultado guardado como Prueba en papel", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Guardar calificación en papel")
                }
            }
        }
    }
}

private fun buildAndSaveReportPdf(context: android.content.Context, uiState: MundoCuriosoUiState): java.io.File {
    val lines = mutableListOf<String>()
    lines.add("Alumna: ${uiState.preferences.childName}")
    lines.add("Inicio de uso: ${uiState.preferences.firstLaunchDate} | Tiempo estimado: ${uiState.preferences.totalMinutesLearned} min")
    lines.add("Estrellas totales: ${uiState.totalStars} | Medallas: ${uiState.badges.count { it.isUnlocked }}/${uiState.badges.size}")
    lines.add("Cuentos completados: ${uiState.completedStories.size}")
    lines.add("")
    lines.add("--- Niveles y habilidades ---")
    if (uiState.masteryList.isEmpty()) {
        lines.add("Aún no hay habilidades registradas.")
    } else {
        uiState.masteryList.forEach { s ->
            val st = MasteryStatus.fromCode(s.status).parentLabel
            lines.add("• ${s.skillName}: Nivel ${s.level} (${DifficultyLevel.fromInt(s.level).label}) | $st | ${s.correctCount}/${s.attempts} aciertos")
        }
    }
    lines.add("")
    lines.add("--- Exámenes diarios recientes ---")
    uiState.dailyExams.take(10).forEach { ex ->
        lines.add("• ${ex.dateKey}: ${ex.correctCount}/${ex.totalQuestions} | ${ex.feedbackSummary}")
    }
    return PdfAndPrintService.generateProgressReportPdf(context, "Informe Educativo — Mundo Curioso", lines)
}

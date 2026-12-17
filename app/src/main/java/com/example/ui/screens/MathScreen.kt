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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import com.example.ui.icons.filled.Calculate
import com.example.ui.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.bank.MathGenerator
import com.example.data.bank.MathTopic
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExerciseQuestion
import com.example.data.model.SubjectArea
import com.example.domain.AdaptiveLearningEngine
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.GentleFeedbackCard
import com.example.ui.components.MimoSpeechCard
import com.example.ui.components.MundoTopBar
import com.example.ui.components.OptionChoiceCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: () -> Unit
) {
    var selectedTopic by remember { mutableStateOf(MathTopic.SUMAS) }
    var selectedLevel by remember { mutableStateOf<DifficultyLevel?>(null) } // null = adaptive
    var specificTable by remember { mutableIntStateOf(6) }
    var batchSeed by remember { mutableIntStateOf(0) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf("") }
    var writtenAnswer by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var lastIsCorrect by remember { mutableStateOf(false) }
    var mimoFeedback by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val adaptiveLevel = remember(uiState.masteryList, selectedTopic) {
        val m = uiState.masteryList.firstOrNull { it.skillId == selectedTopic.skillId }
        DifficultyLevel.fromInt(m?.level ?: 1)
    }
    val effectiveLevel = selectedLevel ?: adaptiveLevel

    val questions: List<ExerciseQuestion> = remember(selectedTopic, effectiveLevel, specificTable, batchSeed) {
        MathGenerator.generateBatch(
            topic = selectedTopic,
            level = effectiveLevel,
            count = 5,
            seedOffset = batchSeed,
            specificTable = if (selectedTopic == MathTopic.TABLAS) specificTable else null
        )
    }

    LaunchedEffect(selectedTopic, effectiveLevel, specificTable, batchSeed) {
        currentIndex = 0
        selectedOption = ""
        writtenAnswer = ""
        showHint = false
        checked = false
        mimoFeedback = ""
    }

    val currentQ = questions.getOrNull(currentIndex)
    val masteryForTopic = uiState.masteryList.firstOrNull { it.skillId == selectedTopic.skillId }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Matemáticas",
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
                    .widthIn(max = 700.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    // Topic selector
                    Text("Elige qué quieres practicar:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MathTopic.entries.forEach { topic ->
                            FilterChip(
                                selected = selectedTopic == topic,
                                onClick = { selectedTopic = topic },
                                label = { Text(topic.label) }
                            )
                        }
                    }
                }

                item {
                    // Level selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nivel actual: ${effectiveLevel.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (masteryForTopic != null) {
                            Text(
                                text = "Aciertos: ${masteryForTopic.correctCount}/${masteryForTopic.attempts}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("Adaptativo (Nv.${adaptiveLevel.level})") }
                        )
                        listOf(DifficultyLevel.FACIL, DifficultyLevel.INTERMEDIO, DifficultyLevel.AVANZADO).forEach { lvl ->
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = { selectedLevel = lvl },
                                label = { Text(lvl.label) }
                            )
                        }
                    }
                }

                if (selectedTopic == MathTopic.TABLAS) {
                    item {
                        Text("Elige una tabla del 1 al 12:", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..12).forEach { num ->
                                FilterChip(
                                    selected = specificTable == num,
                                    onClick = { specificTable = num },
                                    label = { Text("$num") }
                                )
                            }
                        }
                    }
                }

                if (currentQ != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ejercicio ${currentIndex + 1} de ${questions.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Calculate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = currentQ.prompt,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                if (currentQ.isWrittenInput) {
                                    OutlinedTextField(
                                        value = writtenAnswer,
                                        onValueChange = { if (!checked) writtenAnswer = it },
                                        label = { Text("Escribe tu respuesta") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("math_written_input")
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        currentQ.options.forEach { opt ->
                                            OptionChoiceCard(
                                                text = opt,
                                                selected = selectedOption == opt,
                                                enabled = !checked,
                                                onClick = { selectedOption = opt }
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { showHint = !showHint }) {
                                        Icon(Icons.Filled.Lightbulb, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (showHint) "Ocultar pista" else "Pista de Mimo")
                                    }

                                    if (!checked) {
                                        val canCheck = if (currentQ.isWrittenInput) writtenAnswer.isNotBlank() else selectedOption.isNotBlank()
                                        Button(
                                            enabled = canCheck,
                                            onClick = {
                                                val chosen = if (currentQ.isWrittenInput) writtenAnswer.trim() else selectedOption
                                                val isOk = chosen.equals(currentQ.correctAnswer.trim(), ignoreCase = true)
                                                lastIsCorrect = isOk
                                                checked = true
                                                scope.launch {
                                                    val outcome = viewModel.recordAttempt(
                                                        subjectId = SubjectArea.MATEMATICAS.id,
                                                        skillId = currentQ.skillId,
                                                        skillName = currentQ.skillName,
                                                        activityTitle = selectedTopic.label,
                                                        questionId = currentQ.id,
                                                        isCorrect = isOk,
                                                        levelUsed = effectiveLevel.level
                                                    )
                                                    mimoFeedback = if (isOk) outcome.mimoMessage else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE
                                                }
                                            },
                                            modifier = Modifier.testTag("math_check_button")
                                        ) {
                                            Text("Comprobar")
                                        }
                                    }
                                }

                                if (showHint && !checked) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    MimoSpeechCard(
                                        title = "Pista de Mimo",
                                        message = currentQ.hint
                                    )
                                }

                                GentleFeedbackCard(
                                    visible = checked,
                                    isCorrect = lastIsCorrect,
                                    headline = if (lastIsCorrect) "¡Excelente trabajo! Ganaste 1 estrella" else mimoFeedback.ifBlank { AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE },
                                    explanation = currentQ.stepByStepExplanation,
                                    extraHint = currentQ.hint
                                )

                                if (checked) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (!lastIsCorrect) {
                                            OutlinedButton(
                                                onClick = {
                                                    checked = false
                                                    selectedOption = ""
                                                    writtenAnswer = ""
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Intentar de nuevo")
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                if (currentIndex < questions.lastIndex) {
                                                    currentIndex++
                                                    selectedOption = ""
                                                    writtenAnswer = ""
                                                    showHint = false
                                                    checked = false
                                                } else {
                                                    batchSeed++
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(if (currentIndex < questions.lastIndex) "Siguiente ejercicio" else "Nuevos ejercicios")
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

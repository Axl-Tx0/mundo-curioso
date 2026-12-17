package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import com.example.ui.icons.automirrored.VolumeOff
import com.example.ui.icons.automirrored.VolumeUp
import com.example.ui.icons.filled.RecordVoiceOver
import com.example.ui.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.bank.LanguageBank
import com.example.data.bank.PhonicsConsonantFamily
import com.example.data.bank.PhonicsQuizQuestion
import com.example.data.bank.PhonicsSyllable
import com.example.data.model.SubjectArea
import com.example.domain.AdaptiveLearningEngine
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.GentleFeedbackCard
import com.example.ui.components.MimoSpeechCard
import com.example.ui.components.OptionChoiceCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.VioletContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.learnToReadItems(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    ttsAvailable: Boolean,
    ttsSpeaking: Boolean,
    selectedConsonantIdx: Int,
    onSelectConsonantIdx: (Int) -> Unit,
    selectedVowelIdx: Int,
    onSelectVowelIdx: (Int) -> Unit,
    quizIdx: Int,
    onNextQuiz: () -> Unit,
    selectedQuizChoice: String,
    onSelectQuizChoice: (String) -> Unit,
    quizChecked: Boolean,
    onSetQuizChecked: (Boolean) -> Unit,
    scope: CoroutineScope,
    isPreviewMode: Boolean = false,
    onOpenLogin: () -> Unit = {}
) {
    val soundOn = uiState.preferences.soundEnabled
    val families = LanguageBank.phonicsFamilies
    val effectiveConsonantIdx = if (isPreviewMode) 0 else selectedConsonantIdx.coerceIn(0, families.lastIndex)
    val currentFamily: PhonicsConsonantFamily = families[effectiveConsonantIdx]
    val currentSyllable: PhonicsSyllable = currentFamily.syllables[selectedVowelIdx.coerceIn(0, currentFamily.syllables.lastIndex)]
    val quizQuestions = LanguageBank.phonicsQuizQuestions
    val currentQuiz: PhonicsQuizQuestion = quizQuestions[quizIdx % quizQuestions.size]

    fun speakIfEnabled(phrase: String, forceEnableAudio: Boolean = false) {
        if (forceEnableAudio && !soundOn) {
            viewModel.setSoundEnabled(true)
        }
        if ((soundOn || forceEnableAudio) && ttsAvailable) {
            viewModel.ttsHelper.speak(phrase)
        }
    }

    item {
        MimoSpeechCard(
            title = "¡Aprendamos a leer juntos, ${uiState.preferences.childName}!",
            message = "Toca el botón de audio y escucha cómo se juntan las letras: por ejemplo, «La P con la A suena PA»."
        )
    }

    // Audio Activation Banner
    item {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (ttsAvailable && soundOn) EmeraldContainer else AmberContainer,
                contentColor = Color(0xFF1E1B2E)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (soundOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = null,
                        tint = Color(0xFF1E1B2E)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (!ttsAvailable) {
                                "Modo visual (sin voz disponible)"
                            } else if (soundOn) {
                                "Audio de lectura activado"
                            } else {
                                "Audio de lectura silenciado"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF1E1B2E)
                        )
                        Text(
                            text = if (!ttsAvailable) {
                                "Puedes ver todas las combinaciones y sílabas en pantalla."
                            } else if (soundOn) {
                                "Toca cualquier letra, vocal o botón para escuchar."
                            } else {
                                "Activa el interruptor para escuchar cada sílaba."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF1E1B2E)
                        )
                    }
                }
                if (ttsAvailable) {
                    Switch(
                        checked = soundOn,
                        onCheckedChange = { enabled ->
                            viewModel.setSoundEnabled(enabled)
                            if (!enabled) viewModel.ttsHelper.stop()
                        },
                        modifier = Modifier.testTag("phonics_audio_switch")
                    )
                }
            }
        }
    }

    // Paso 1: Las 5 Vocales
    item {
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Paso 1: Las 5 vocales", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Toca cada vocal para escuchar su sonido y una palabra de ejemplo.",
                    style = MaterialTheme.typography.bodyMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageBank.vowelLessons.forEachIndexed { idx, vowel ->
                        Surface(
                            onClick = {
                                onSelectVowelIdx(idx)
                                speakIfEnabled(vowel.spokenPhrase, forceEnableAudio = true)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selectedVowelIdx == idx) VioletContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selectedVowelIdx == idx) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.testTag("vowel_lesson_${vowel.letter}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = vowel.letter,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedVowelIdx == idx) Color(0xFF1E1B2E) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = vowel.exampleWord,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedVowelIdx == idx) Color(0xFF3B2870) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Paso 2: Constructor interactivo Consonante + Vocal = Sílaba
    item {
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Paso 2: Junta dos letras y escucha cómo suenan", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Elige una consonante y una vocal para formar su sílaba:",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text("Elige la consonante:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    families.forEachIndexed { idx, fam ->
                        val isConsonantLocked = isPreviewMode && idx > 0
                        FilterChip(
                            selected = effectiveConsonantIdx == idx,
                            onClick = {
                                if (isConsonantLocked) {
                                    onOpenLogin()
                                } else {
                                    onSelectConsonantIdx(idx)
                                    val syl = fam.syllables[selectedVowelIdx.coerceIn(0, fam.syllables.lastIndex)]
                                    speakIfEnabled(fam.spokenCombo(syl))
                                }
                            },
                            label = {
                                Text(
                                    text = if (isConsonantLocked) "🔒 ${fam.consonant}" else fam.consonant,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            modifier = Modifier.testTag("consonant_chip_${fam.consonant}")
                        )
                    }
                }

                Text("Elige la vocal:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LanguageBank.alphabetVowels.forEachIndexed { idx, v ->
                        FilterChip(
                            selected = selectedVowelIdx == idx,
                            onClick = {
                                onSelectVowelIdx(idx)
                                val syl = currentFamily.syllables[idx]
                                speakIfEnabled(currentFamily.spokenCombo(syl))
                            },
                            label = { Text(v, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("vowel_chip_$v")
                        )
                    }
                }

                // Visual formula: P + A = PA
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VioletContainer,
                    contentColor = Color(0xFF1E1B2E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LetterEquationTile(
                                text = currentFamily.consonant,
                                containerColor = Color.White,
                                onClick = { speakIfEnabled("Letra ${currentFamily.spokenLetter}", forceEnableAudio = true) },
                                modifier = Modifier.testTag("phonics_consonant_tile")
                            )
                            Text("+", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF1E1B2E))
                            LetterEquationTile(
                                text = currentSyllable.vowel,
                                containerColor = Color.White,
                                onClick = { speakIfEnabled("Vocal ${currentSyllable.vowel.lowercase()}", forceEnableAudio = true) },
                                modifier = Modifier.testTag("phonics_vowel_tile")
                            )
                            Text("=", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF1E1B2E))
                            LetterEquationTile(
                                text = currentSyllable.displaySyllable,
                                containerColor = EmeraldContainer,
                                onClick = { speakIfEnabled(currentFamily.spokenCombo(currentSyllable), forceEnableAudio = true) },
                                modifier = Modifier.testTag("phonics_result_tile")
                            )
                        }

                        Text(
                            text = "La ${currentFamily.consonant} con la ${currentSyllable.vowel} = ${currentSyllable.displaySyllable}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1B2E)
                        )
                        Text(
                            text = "Ejemplo: ${currentSyllable.splitWord}  →  ${currentSyllable.exampleWord}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF3B2870)
                        )
                        if (currentSyllable.pronunciationNote.isNotBlank()) {
                            Text(
                                text = currentSyllable.pronunciationNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF1E1B2E)
                            )
                        }

                        if (ttsAvailable) {
                            Button(
                                onClick = { speakIfEnabled(currentFamily.spokenCombo(currentSyllable), forceEnableAudio = true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phonics_listen_combo_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Escuchar: La ${currentFamily.consonant} con la ${currentSyllable.vowel} = ${currentSyllable.displaySyllable}")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val allSpoken = currentFamily.syllables.joinToString(", ") { it.spokenSyllable }
                                        speakIfEnabled(
                                            "Con la ${currentFamily.spokenLetter} formamos: $allSpoken",
                                            forceEnableAudio = true
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("phonics_listen_family_button")
                                ) {
                                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Escuchar las 5 sílabas", maxLines = 1)
                                }
                                if (ttsSpeaking) {
                                    TextButton(onClick = { viewModel.ttsHelper.stop() }) {
                                        Icon(Icons.Filled.Stop, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Parar")
                                    }
                                }
                            }
                        }
                    }
                }

                Text("Toca cualquier sílaba de la familia ${currentFamily.consonant}:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentFamily.syllables.forEachIndexed { idx, syl ->
                        Surface(
                            onClick = {
                                onSelectVowelIdx(idx)
                                speakIfEnabled(currentFamily.spokenCombo(syl), forceEnableAudio = true)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selectedVowelIdx == idx) TurquoiseContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (selectedVowelIdx == idx) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("family_syllable_${syl.displaySyllable}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = syl.displaySyllable,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedVowelIdx == idx) Color(0xFF134E4A) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Paso 3: Leer palabras por sílabas
    item {
        Text(
            text = "Paso 3: Lee palabras uniendo sílabas",
            style = MaterialTheme.typography.titleLarge
        )
    }

    val visibleWordCards = if (isPreviewMode) {
        LanguageBank.syllableWordCards.take(2)
    } else {
        LanguageBank.syllableWordCards
    }
    items(visibleWordCards, key = { it.id }) { card ->
        Card(shape = RoundedCornerShape(18.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        card.syllables.forEach { piece ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = TurquoiseContainer,
                                contentColor = Color(0xFF134E4A)
                            ) {
                                Text(
                                    text = piece,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF134E4A),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Palabra: ${card.word}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (ttsAvailable) {
                    OutlinedButton(onClick = { speakIfEnabled(card.spokenSlow, forceEnableAudio = true) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar ${card.word}")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Escuchar")
                    }
                }
            }
        }
    }

    // Paso 4: Juego interactivo con audio
    item {
        if (isPreviewMode) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = VioletContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phonics_preview_lock_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF1E1B2E))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Desbloquea todas las consonantes y el juego",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF1E1B2E)
                        )
                    }
                    Text(
                        text = "Inicia sesión con tu usuario y contraseña para practicar las ${families.size} consonantes, las ${LanguageBank.syllableWordCards.size} palabras por sílabas y el juego interactivo de lectura.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3B2870)
                    )
                    Button(
                        onClick = onOpenLogin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Iniciar sesión con usuario y contraseña")
                    }
                }
            }
        } else {
        val isOk = selectedQuizChoice == currentQuiz.correctAnswer
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Paso 4: ¡Juega y demuestra lo que aprendiste!", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Pregunta ${(quizIdx % quizQuestions.size) + 1} de ${quizQuestions.size}: ${currentQuiz.prompt}",
                    style = MaterialTheme.typography.titleMedium
                )
                if (ttsAvailable) {
                    OutlinedButton(
                        onClick = { speakIfEnabled(currentQuiz.spokenPrompt, forceEnableAudio = true) },
                        modifier = Modifier.testTag("phonics_quiz_listen_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Escuchar pregunta")
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    currentQuiz.options.forEach { opt ->
                        OptionChoiceCard(
                            text = opt,
                            selected = selectedQuizChoice == opt,
                            enabled = !quizChecked,
                            onClick = { onSelectQuizChoice(opt) }
                        )
                    }
                }
                if (!quizChecked) {
                    Button(
                        enabled = selectedQuizChoice.isNotBlank(),
                        onClick = {
                            onSetQuizChecked(true)
                            if (ttsAvailable && soundOn) {
                                val feedbackSpeech = if (isOk) {
                                    "¡Muy bien! ${currentQuiz.explanation}"
                                } else {
                                    "Casi. ${currentQuiz.explanation}"
                                }
                                viewModel.ttsHelper.speak(feedbackSpeech)
                            }
                            scope.launch {
                                viewModel.recordAttempt(
                                    subjectId = SubjectArea.LECTURA.id,
                                    skillId = "lec_lectura_inicial",
                                    skillName = "Lectura inicial y sílabas",
                                    activityTitle = "Aprender a leer con audio",
                                    questionId = currentQuiz.id,
                                    isCorrect = isOk,
                                    levelUsed = 1
                                )
                            }
                        },
                        modifier = Modifier.testTag("phonics_quiz_check_button")
                    ) {
                        Text("Comprobar")
                    }
                }
                GentleFeedbackCard(
                    visible = quizChecked,
                    isCorrect = isOk,
                    headline = if (isOk) "¡Muy bien, ${uiState.preferences.childName}!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                    explanation = currentQuiz.explanation,
                    extraHint = "Prueba decir en voz alta: la ${currentQuiz.consonant} con la ${currentQuiz.vowel}."
                )
                if (quizChecked) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!isOk) {
                            TextButton(onClick = {
                                onSetQuizChecked(false)
                                onSelectQuizChoice("")
                            }) { Text("Intentar otra vez") }
                        }
                        Button(
                            onClick = {
                                onNextQuiz()
                                onSetQuizChecked(false)
                                onSelectQuizChoice("")
                            },
                            modifier = Modifier.testTag("phonics_quiz_next_button")
                        ) {
                            Text("Siguiente sílaba")
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun LetterEquationTile(
    text: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = Color(0xFF1E1B2E),
        border = BorderStroke(1.5.dp, Color(0xFF6C4DF6)),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E1B2E),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

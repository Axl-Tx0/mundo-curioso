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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import com.example.ui.icons.automirrored.VolumeUp
import com.example.ui.icons.filled.BookmarkAdded
import com.example.ui.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.sp
import com.example.data.bank.LanguageBank
import com.example.data.model.SubjectArea
import com.example.domain.AdaptiveLearningEngine
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.GentleFeedbackCard
import com.example.ui.components.MimoSpeechCard
import com.example.ui.components.MundoTopBar
import com.example.ui.components.OptionChoiceCard
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.VioletContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    initialTab: Int = 0,
    isPreviewMode: Boolean = false,
    onOpenLogin: () -> Unit = {},
    onBack: () -> Unit
) {
    val tabs = listOf("Aprender a leer", "Textos cortos", "Sílabas", "Vocabulario", "Abecedario")
    var selectedTab by remember(initialTab, isPreviewMode) {
        mutableIntStateOf(if (isPreviewMode) 0 else initialTab.coerceIn(0, tabs.lastIndex))
    }
    var textSizeSp by remember { mutableIntStateOf(17) }
    val ttsAvailable by viewModel.ttsHelper.isAvailable.collectAsState()
    val ttsSpeaking by viewModel.ttsHelper.isSpeaking.collectAsState()
    val selectedAnswers = remember { mutableStateMapOf<String, String>() }
    val checkedQuestions = remember { mutableStateMapOf<String, Boolean>() }
    var selectedConsonantIdx by remember { mutableIntStateOf(0) }
    var selectedVowelIdx by remember { mutableIntStateOf(0) }
    var phonicsQuizIdx by remember { mutableIntStateOf(0) }
    var selectedPhonicsChoice by remember { mutableStateOf("") }
    var phonicsQuizChecked by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        onDispose { viewModel.ttsHelper.stop() }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Lectura",
                stars = uiState.totalStars,
                onBack = {
                    viewModel.ttsHelper.stop()
                    onBack()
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
                if (isPreviewMode) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = VioletContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF1E1B2E))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Modo Vista Previa",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF1E1B2E)
                                    )
                                }
                                Text(
                                    text = "Explora gratis las vocales y la letra P. Inicia sesión para desbloquear todas las pestañas y consonantes.",
                                    style = MaterialTheme.typography.bodySmall,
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
                    }
                }

                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tabs.forEachIndexed { idx, label ->
                            val lockedTab = isPreviewMode && idx > 0
                            FilterChip(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                label = { Text(if (lockedTab) "🔒 $label" else label) }
                            )
                        }
                    }
                }

                when {
                    selectedTab == 0 -> {
                        learnToReadItems(
                            uiState = uiState,
                            viewModel = viewModel,
                            ttsAvailable = ttsAvailable,
                            ttsSpeaking = ttsSpeaking,
                            selectedConsonantIdx = selectedConsonantIdx,
                            onSelectConsonantIdx = { selectedConsonantIdx = it },
                            selectedVowelIdx = selectedVowelIdx,
                            onSelectVowelIdx = { selectedVowelIdx = it },
                            quizIdx = phonicsQuizIdx,
                            onNextQuiz = { phonicsQuizIdx++ },
                            selectedQuizChoice = selectedPhonicsChoice,
                            onSelectQuizChoice = { selectedPhonicsChoice = it },
                            quizChecked = phonicsQuizChecked,
                            onSetQuizChecked = { phonicsQuizChecked = it },
                            scope = scope,
                            isPreviewMode = isPreviewMode,
                            onOpenLogin = onOpenLogin
                        )
                    }
                    isPreviewMode -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = VioletContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reading_tab_preview_lock")
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF1E1B2E))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "«${tabs[selectedTab]}» requiere iniciar sesión",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFF1E1B2E)
                                        )
                                    }
                                    Text(
                                        text = "En el modo vista previa solo está abierta la lección de muestra (Vocales y letra P). Inicia sesión con tu usuario y contraseña para desbloquear esta sección.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF3B2870)
                                    )
                                    Button(
                                        onClick = onOpenLogin,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Iniciar sesión con usuario y contraseña")
                                    }
                                    OutlinedButton(
                                        onClick = { selectedTab = 0 },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Volver a la muestra de Aprender a leer")
                                    }
                                }
                            }
                        }
                    }
                    else -> when (selectedTab) {
                    1 -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tamaño del texto:", style = MaterialTheme.typography.labelLarge)
                                Row {
                                    TextButton(onClick = { textSizeSp = (textSizeSp - 2).coerceAtLeast(15) }) { Text("A-") }
                                    TextButton(onClick = { textSizeSp = (textSizeSp + 2).coerceAtMost(24) }) { Text("A+") }
                                }
                            }
                        }
                        items(LanguageBank.readingTexts, key = { it.id }) { item ->
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = VioletContainer,
                                            contentColor = Color(0xFF1E1B2E)
                                        ) {
                                            Text(
                                                item.level.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF1E1B2E),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = item.text,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = textSizeSp.sp,
                                            lineHeight = (textSizeSp + 8).sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    if (ttsAvailable) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { viewModel.ttsHelper.speak("${item.title}. ${item.text}") }) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (ttsSpeaking) "Repetir lectura" else "Escuchar")
                                            }
                                            if (ttsSpeaking) {
                                                TextButton(onClick = { viewModel.ttsHelper.stop() }) {
                                                    Icon(Icons.Filled.Stop, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Detener")
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    item.questions.forEach { q ->
                                        val chosen = selectedAnswers[q.id].orEmpty()
                                        val isChecked = checkedQuestions[q.id] == true
                                        val isOk = chosen == q.correctAnswer
                                        Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            q.options.forEach { opt ->
                                                OptionChoiceCard(
                                                    text = opt,
                                                    selected = chosen == opt,
                                                    enabled = !isChecked,
                                                    onClick = { selectedAnswers[q.id] = opt }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (!isChecked) {
                                            Button(
                                                enabled = chosen.isNotBlank(),
                                                onClick = {
                                                    checkedQuestions[q.id] = true
                                                    scope.launch {
                                                        viewModel.recordAttempt(
                                                            subjectId = SubjectArea.LECTURA.id,
                                                            skillId = q.skillId,
                                                            skillName = q.skillName,
                                                            activityTitle = item.title,
                                                            questionId = q.id,
                                                            isCorrect = isOk,
                                                            levelUsed = item.level.level
                                                        )
                                                    }
                                                }
                                            ) {
                                                Text("Comprobar")
                                            }
                                        }
                                        GentleFeedbackCard(
                                            visible = isChecked,
                                            isCorrect = isOk,
                                            headline = if (isOk) "¡Lectura muy bien comprendida!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                                            explanation = q.stepByStepExplanation,
                                            extraHint = q.hint
                                        )
                                        if (isChecked && !isOk) {
                                            TextButton(onClick = {
                                                checkedQuestions[q.id] = false
                                                selectedAnswers.remove(q.id)
                                            }) {
                                                Text("Intentar otra vez")
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        items(LanguageBank.syllableExercises, key = { it.id }) { q ->
                            val chosen = selectedAnswers[q.id].orEmpty()
                            val isChecked = checkedQuestions[q.id] == true
                            val isOk = chosen == q.correctAnswer
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        q.options.forEach { opt ->
                                            OptionChoiceCard(
                                                text = opt,
                                                selected = chosen == opt,
                                                enabled = !isChecked,
                                                onClick = { selectedAnswers[q.id] = opt }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (!isChecked) {
                                        Button(
                                            enabled = chosen.isNotBlank(),
                                            onClick = {
                                                checkedQuestions[q.id] = true
                                                scope.launch {
                                                    viewModel.recordAttempt(
                                                        subjectId = SubjectArea.LECTURA.id,
                                                        skillId = q.skillId,
                                                        skillName = q.skillName,
                                                        activityTitle = "Sílabas y palabras",
                                                        questionId = q.id,
                                                        isCorrect = isOk,
                                                        levelUsed = q.level.level
                                                    )
                                                }
                                            }
                                        ) { Text("Comprobar") }
                                    }
                                    GentleFeedbackCard(
                                        visible = isChecked,
                                        isCorrect = isOk,
                                        headline = if (isOk) "¡Muy bien!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                                        explanation = q.stepByStepExplanation,
                                        extraHint = q.hint
                                    )
                                }
                            }
                        }
                    }
                    3 -> {
                        items(LanguageBank.vocabularyWords, key = { it.id }) { word ->
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(word.word, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                        if (ttsAvailable) {
                                            TextButton(onClick = { viewModel.ttsHelper.speak("${word.word}. ${word.definition}. Por ejemplo: ${word.example}") }) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar palabra")
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Escuchar")
                                            }
                                        }
                                    }
                                    Text(word.definition, style = MaterialTheme.typography.bodyLarge)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = TurquoiseContainer,
                                        contentColor = Color(0xFF134E4A)
                                    ) {
                                        Text(
                                            text = "Ejemplo: ${word.example}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF134E4A),
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        item {
                            MimoSpeechCard(
                                title = "Repaso opcional del abecedario",
                                message = if (ttsAvailable) "Toca cualquier vocal o consonante para escuchar su sonido." else "Repasa las 5 vocales y las 22 consonantes del español."
                            )
                        }
                        item {
                            Text("Vocales", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LanguageBank.alphabetVowels.forEach { v ->
                                    AssistChip(
                                        onClick = { if (ttsAvailable) viewModel.ttsHelper.speak("Vocal $v") },
                                        label = { Text(v, style = MaterialTheme.typography.titleMedium) }
                                    )
                                }
                            }
                        }
                        item {
                            Text("Consonantes", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LanguageBank.alphabetConsonants.forEach { c ->
                                    AssistChip(
                                        onClick = { if (ttsAvailable) viewModel.ttsHelper.speak(c) },
                                        label = { Text(c, style = MaterialTheme.typography.titleMedium) }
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WritingScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: () -> Unit
) {
    val tabs = listOf("Ortografía", "Ordenar oraciones", "Dictados", "Redacción libre")
    var selectedTab by remember { mutableIntStateOf(0) }
    val ttsAvailable by viewModel.ttsHelper.isAvailable.collectAsState()
    val scope = rememberCoroutineScope()

    val selectedSpelling = remember { mutableStateMapOf<String, String>() }
    val checkedSpelling = remember { mutableStateMapOf<String, Boolean>() }

    // Order sentence state
    var orderIdx by remember { mutableIntStateOf(0) }
    val builtWords = remember { mutableStateListOf<String>() }
    var orderChecked by remember { mutableStateOf(false) }
    var orderCorrect by remember { mutableStateOf(false) }

    // Dictation state
    var dictIdx by remember { mutableIntStateOf(0) }
    var dictInput by remember { mutableStateOf("") }
    var dictChecked by remember { mutableStateOf(false) }

    // Free writing state
    val prompts = listOf(
        "Describe tu lugar favorito para leer o imaginar aventuras (1 a 5 oraciones).",
        "Cuenta qué harías si encontraras un mapa antiguo en un libro (1 a 5 oraciones).",
        "Escribe un mensaje amable agradeciendo a alguien que te ayudó esta semana (1 a 5 oraciones)."
    )
    var promptIdx by remember { mutableIntStateOf(0) }
    var freeText by remember { mutableStateOf("") }
    var savedMsg by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        onDispose { viewModel.ttsHelper.stop() }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Escritura",
                stars = uiState.totalStars,
                onBack = {
                    viewModel.ttsHelper.stop()
                    onBack()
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
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        items(LanguageBank.spellingQuestions, key = { it.id }) { q ->
                            val chosen = selectedSpelling[q.id].orEmpty()
                            val isChecked = checkedSpelling[q.id] == true
                            val isOk = chosen == q.correctAnswer
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(q.skillName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        q.options.forEach { opt ->
                                            OptionChoiceCard(
                                                text = opt,
                                                selected = chosen == opt,
                                                enabled = !isChecked,
                                                onClick = { selectedSpelling[q.id] = opt }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (!isChecked) {
                                        Button(
                                            enabled = chosen.isNotBlank(),
                                            onClick = {
                                                checkedSpelling[q.id] = true
                                                scope.launch {
                                                    viewModel.recordAttempt(
                                                        subjectId = SubjectArea.ESCRITURA.id,
                                                        skillId = q.skillId,
                                                        skillName = q.skillName,
                                                        activityTitle = "Ortografía",
                                                        questionId = q.id,
                                                        isCorrect = isOk,
                                                        levelUsed = q.level.level
                                                    )
                                                }
                                            }
                                        ) { Text("Comprobar") }
                                    }
                                    GentleFeedbackCard(
                                        visible = isChecked,
                                        isCorrect = isOk,
                                        headline = if (isOk) "¡Excelente ortografía!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                                        explanation = q.stepByStepExplanation,
                                        extraHint = q.hint
                                    )
                                    if (isChecked && !isOk) {
                                        TextButton(onClick = {
                                            checkedSpelling[q.id] = false
                                            selectedSpelling.remove(q.id)
                                        }) { Text("Intentar de nuevo") }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        val item = LanguageBank.orderSentences[orderIdx % LanguageBank.orderSentences.size]
                        item {
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Toca las palabras en orden para armar la oración:", style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (builtWords.isEmpty()) "(Tu oración aparecerá aquí)" else builtWords.joinToString(" "),
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        item.shuffledWords.forEach { w ->
                                            val used = w in builtWords
                                            AssistChip(
                                                onClick = {
                                                    if (!orderChecked) {
                                                        if (used) builtWords.remove(w) else builtWords.add(w)
                                                    }
                                                },
                                                label = { Text(w) },
                                                enabled = !used && !orderChecked
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            builtWords.clear()
                                            orderChecked = false
                                        }) { Text("Limpiar") }
                                        Button(
                                            enabled = builtWords.size == item.shuffledWords.size && !orderChecked,
                                            onClick = {
                                                val formed = builtWords.joinToString(" ").trim()
                                                orderCorrect = formed == item.correctSentence
                                                orderChecked = true
                                                scope.launch {
                                                    viewModel.recordAttempt(
                                                        subjectId = SubjectArea.ESCRITURA.id,
                                                        skillId = item.skillId,
                                                        skillName = item.skillName,
                                                        activityTitle = "Ordenar oraciones",
                                                        questionId = item.id,
                                                        isCorrect = orderCorrect,
                                                        levelUsed = item.level.level
                                                    )
                                                }
                                            }
                                        ) { Text("Comprobar") }
                                    }
                                    GentleFeedbackCard(
                                        visible = orderChecked,
                                        isCorrect = orderCorrect,
                                        headline = if (orderCorrect) "¡Oración perfecta!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                                        explanation = "Oración esperada: «${item.correctSentence}».",
                                        extraHint = item.hint
                                    )
                                    if (orderChecked) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(onClick = {
                                            orderIdx++
                                            builtWords.clear()
                                            orderChecked = false
                                        }) { Text("Siguiente oración") }
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        val dict = LanguageBank.dictations[dictIdx % LanguageBank.dictations.size]
                        item {
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(dict.title, style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Foco de práctica: ${dict.focusRule}", style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    if (ttsAvailable) {
                                        Button(onClick = { viewModel.ttsHelper.speak(dict.sentence) }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Escuchar dictado")
                                        }
                                    } else {
                                        MimoSpeechCard(
                                            title = "Modo lectura guiada",
                                            message = "El audio del sistema no está disponible aquí. Pide a un adulto que te dicte: «${dict.sentence}»."
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = dictInput,
                                        onValueChange = { dictInput = it; dictChecked = false },
                                        label = { Text("Escribe lo que escuchaste") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        enabled = dictInput.isNotBlank(),
                                        onClick = {
                                            dictChecked = true
                                            val ok = dictInput.trim().equals(dict.sentence.trim(), ignoreCase = false)
                                            viewModel.saveWriting("DICTADO", dict.title, dictInput.trim(), if (ok) "Escritura exacta" else "Revisión de signos/tildes")
                                            scope.launch {
                                                viewModel.recordAttempt(
                                                    subjectId = SubjectArea.ESCRITURA.id,
                                                    skillId = "esc_dictado",
                                                    skillName = "Dictados cortos",
                                                    activityTitle = dict.title,
                                                    questionId = dict.id,
                                                    isCorrect = ok,
                                                    levelUsed = dict.level.level
                                                )
                                            }
                                        }
                                    ) { Text("Revisar y guardar dictado") }

                                    if (dictChecked) {
                                        val ok = dictInput.trim() == dict.sentence.trim()
                                        GentleFeedbackCard(
                                            visible = true,
                                            isCorrect = ok,
                                            headline = if (ok) "¡Dictado impecable!" else "¡Muy buen intento! Comparemos detalles",
                                            explanation = "Texto modelo: «${dict.sentence}». Recuerda revisar mayúsculas, signos y tildes.",
                                            extraHint = dict.focusRule
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TextButton(onClick = {
                                        dictIdx++
                                        dictInput = ""
                                        dictChecked = false
                                    }) { Text("Cambiar de dictado") }
                                }
                            }
                        }
                    }
                    else -> {
                        item {
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Redacción libre (1 a 5 oraciones)", style = MaterialTheme.typography.titleLarge)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(prompts[promptIdx % prompts.size], style = MaterialTheme.typography.bodyLarge)
                                    TextButton(onClick = { promptIdx++; savedMsg = "" }) { Text("Cambiar consigna") }
                                    OutlinedTextField(
                                        value = freeText,
                                        onValueChange = { freeText = it; savedMsg = "" },
                                        label = { Text("Escribe tus oraciones aquí...") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("free_writing_input"),
                                        minLines = 4
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        enabled = freeText.trim().length >= 8,
                                        onClick = {
                                            val text = freeText.trim()
                                            val startsCap = text.firstOrNull()?.isUpperCase() == true
                                            val endsPunct = text.lastOrNull() in listOf('.', '!', '?')
                                            val tip = buildString {
                                                append("¡Qué buena idea compartiste! ")
                                                if (!startsCap) append("Sugerencia: recuerda comenzar con letra mayúscula. ")
                                                if (!endsPunct) append("Sugerencia: recuerda cerrar con punto final.")
                                                if (startsCap && endsPunct) append("Usaste muy bien la mayúscula inicial y el cierre con puntuación.")
                                            }
                                            viewModel.saveWriting("REDACCION", prompts[promptIdx % prompts.size], text, tip)
                                            savedMsg = tip
                                            freeText = ""
                                        },
                                        modifier = Modifier.testTag("save_writing_button")
                                    ) {
                                        Icon(Icons.Filled.BookmarkAdded, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Guardar mi texto")
                                    }
                                    if (savedMsg.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        MimoSpeechCard(title = "Comentario de Mimo", message = savedMsg)
                                    }
                                }
                            }
                        }
                        if (uiState.writingEntries.isNotEmpty()) {
                            item {
                                Text("Tus textos guardados", style = MaterialTheme.typography.titleMedium)
                            }
                            items(uiState.writingEntries, key = { it.id }) { entry ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("${entry.type} • ${entry.dateKey}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(entry.content, style = MaterialTheme.typography.bodyLarge)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(entry.feedbackNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

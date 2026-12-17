package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import com.example.ui.icons.filled.Calculate
import com.example.ui.icons.filled.GridView
import com.example.ui.icons.filled.HelpCenter
import com.example.ui.icons.filled.Lightbulb
import com.example.ui.icons.filled.Psychology
import com.example.ui.icons.filled.Public
import com.example.ui.icons.filled.Science
import com.example.ui.icons.filled.Spellcheck
import com.example.ui.icons.filled.Timeline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.bank.DiscoverAndGamesBank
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
import com.example.ui.components.SectionShortcutCard
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class GameType(val title: String, val instructions: String) {
    MEMORIA("Memoria", "Voltea dos tarjetas por turno para encontrar todas las parejas."),
    FORMA_PALABRAS("Forma palabras", "Ordena las letras desordenadas para descubrir la palabra secreta."),
    DESAFIO_MATE("Desafío matemático", "Resuelve sumas, restas, multiplicaciones y divisiones variadas."),
    SECUENCIAS("Detective de secuencias", "Observa el patrón numérico y descubre cuál número sigue."),
    ADIVINANZAS("Adivinanzas", "Lee con atención cada pista y elige la respuesta correcta."),
    EXPLORA_MUNDO("Explora el mundo", "Pon a prueba tus conocimientos de geografía y mapas."),
    MISION_CIENTIFICA("Misión científica", "Responde preguntas curiosas sobre naturaleza, cuerpo y espacio."),
    LOGICA("Rompecabezas de lógica", "Usa pistas y deducción paso a paso para resolver el acertijo.")
}

@Composable
fun GamesScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: (() -> Unit)? = null
) {
    var activeGame by remember { mutableStateOf<GameType?>(null) }
    var gameStarted by remember { mutableStateOf(false) }

    if (activeGame != null) {
        Scaffold(
            topBar = {
                MundoTopBar(
                    title = activeGame!!.title,
                    stars = uiState.totalStars,
                    onBack = {
                        activeGame = null
                        gameStarted = false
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
                    if (!gameStarted) {
                        item {
                            MimoSpeechCard(
                                title = "¿Cómo se juega ${activeGame!!.title}?",
                                message = activeGame!!.instructions
                            ) {
                                Button(
                                    onClick = { gameStarted = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("¡Comenzar a jugar!")
                                }
                            }
                        }
                    } else {
                        item {
                            when (activeGame!!) {
                                GameType.MEMORIA -> MemoryGameView(viewModel)
                                GameType.FORMA_PALABRAS -> WordBuilderGameView(viewModel)
                                GameType.DESAFIO_MATE -> QuizGameView(
                                    skillId = "game_mate",
                                    skillName = "Desafío matemático",
                                    questions = remember {
                                        listOf(
                                            MathGenerator.generateOne(MathTopic.SUMAS, DifficultyLevel.INTERMEDIO, index = 1),
                                            MathGenerator.generateOne(MathTopic.RESTAS, DifficultyLevel.INTERMEDIO, index = 2),
                                            MathGenerator.generateOne(MathTopic.MULTIPLICACIONES, DifficultyLevel.FACIL, index = 3),
                                            MathGenerator.generateOne(MathTopic.DIVISIONES, DifficultyLevel.FACIL, index = 4)
                                        )
                                    },
                                    viewModel = viewModel
                                )
                                GameType.SECUENCIAS -> SequenceGameView(viewModel)
                                GameType.ADIVINANZAS -> RiddleGameView(viewModel)
                                GameType.EXPLORA_MUNDO -> QuizGameView(
                                    skillId = "game_mundo",
                                    skillName = "Explora el mundo",
                                    questions = DiscoverAndGamesBank.worldQuiz,
                                    viewModel = viewModel
                                )
                                GameType.MISION_CIENTIFICA -> QuizGameView(
                                    skillId = "game_ciencia",
                                    skillName = "Misión científica",
                                    questions = DiscoverAndGamesBank.scienceQuiz,
                                    viewModel = viewModel
                                )
                                GameType.LOGICA -> LogicGameView(viewModel)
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
                title = "Zona de Juegos",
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
                        title = "¡Juega y entrena tu mente!",
                        message = "Todos los juegos son interactivos, sin prisas y te ayudan a ganar estrellas."
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionShortcutCard("Memoria", "Encuentra parejas", Icons.Filled.GridView, VioletContainer, VioletPrimary, { activeGame = GameType.MEMORIA }, Modifier.weight(1f))
                            SectionShortcutCard("Forma palabras", "Ordena letras con pistas", Icons.Filled.Spellcheck, TurquoiseContainer, TurquoiseSecondary, { activeGame = GameType.FORMA_PALABRAS }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionShortcutCard("Desafío mate", "Operaciones variadas", Icons.Filled.Calculate, SunnyYellowContainer, SunnyYellow, { activeGame = GameType.DESAFIO_MATE }, Modifier.weight(1f))
                            SectionShortcutCard("Secuencias", "Descubre el patrón", Icons.Filled.Timeline, CoralContainer, CoralTertiary, { activeGame = GameType.SECUENCIAS }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionShortcutCard("Adivinanzas", "Pistas divertidas", Icons.Filled.HelpCenter, TurquoiseContainer, TurquoiseSecondary, { activeGame = GameType.ADIVINANZAS }, Modifier.weight(1f))
                            SectionShortcutCard("Explora mundo", "Geografía y mapas", Icons.Filled.Public, VioletContainer, VioletPrimary, { activeGame = GameType.EXPLORA_MUNDO }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionShortcutCard("Misión ciencia", "Naturaleza y espacio", Icons.Filled.Science, SunnyYellowContainer, SunnyYellow, { activeGame = GameType.MISION_CIENTIFICA }, Modifier.weight(1f))
                            SectionShortcutCard("Lógica", "Acertijos de ingenio", Icons.Filled.Psychology, CoralContainer, CoralTertiary, { activeGame = GameType.LOGICA }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class MemoryCardTile(
    val uid: Int,
    val pairId: String,
    val text: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryGameView(viewModel: MundoCuriosoViewModel) {
    var category by remember { mutableStateOf("Animales") }
    var round by remember { mutableIntStateOf(0) }
    val cards = remember(category, round) {
        val pairs = DiscoverAndGamesBank.memorySets[category].orEmpty()
        pairs.flatMapIndexed { idx, p ->
            listOf(
                MemoryCardTile(idx * 2, p.pairId, p.labelA),
                MemoryCardTile(idx * 2 + 1, p.pairId, p.labelB)
            )
        }.shuffled()
    }
    var flippedIndices by remember(category, round) { mutableStateOf(listOf<Int>()) }
    var matchedIds by remember(category, round) { mutableStateOf(setOf<String>()) }
    var moves by remember(category, round) { mutableIntStateOf(0) }
    var savedVictory by remember(category, round) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DiscoverAndGamesBank.memorySets.keys.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) }
                )
            }
        }
        Text("Intentos: $moves • Parejas encontradas: ${matchedIds.size}/6", style = MaterialTheme.typography.titleMedium)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cards.chunked(3).forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEachIndexed { colIdx, tile ->
                        val flatIdx = rowIdx * 3 + colIdx
                        val isMatched = tile.pairId in matchedIds
                        val isFlipped = flatIdx in flippedIndices || isMatched
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = 1.5.dp,
                                    color = if (isMatched) TurquoiseSecondary else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = !isFlipped && flippedIndices.size < 2) {
                                    val next = flippedIndices + flatIdx
                                    flippedIndices = next
                                    if (next.size == 2) {
                                        moves++
                                        val first = cards[next[0]]
                                        val second = cards[next[1]]
                                        if (first.pairId == second.pairId) {
                                            val newMatched = matchedIds + first.pairId
                                            matchedIds = newMatched
                                            flippedIndices = emptyList()
                                            if (newMatched.size == 6 && !savedVictory) {
                                                savedVictory = true
                                                scope.launch {
                                                    viewModel.recordAttempt(
                                                        subjectId = SubjectArea.JUEGOS.id,
                                                        skillId = "game_memoria",
                                                        skillName = "Memoria",
                                                        activityTitle = "Memoria ($category)",
                                                        questionId = "mem_${category}_$round",
                                                        isCorrect = true,
                                                        levelUsed = 1
                                                    )
                                                }
                                            }
                                        } else {
                                            scope.launch {
                                                delay(750)
                                                flippedIndices = emptyList()
                                            }
                                        }
                                    }
                                },
                            color = when {
                                isMatched -> TurquoiseContainer
                                isFlipped -> VioletContainer
                                else -> MaterialTheme.colorScheme.primary
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                                Text(
                                    text = if (isFlipped) tile.text else "?",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    color = if (isFlipped) Color(0xFF1E1B2E) else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        if (matchedIds.size == 6) {
            MimoSpeechCard(
                title = "¡Completaste la memoria!",
                message = "Encontraste las 6 parejas en $moves intentos. ¡Tu atención es genial!"
            ) {
                Button(onClick = { round++ }) { Text("Jugar otra partida") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordBuilderGameView(viewModel: MundoCuriosoViewModel) {
    var idx by remember { mutableIntStateOf(0) }
    val challenge = DiscoverAndGamesBank.wordBuilders[idx % DiscoverAndGamesBank.wordBuilders.size]
    val scrambled = remember(challenge.id) { challenge.targetWord.toList().shuffled() }
    val pickedIndices = remember(challenge.id) { mutableStateListOf<Int>() }
    var checked by remember(challenge.id) { mutableStateOf(false) }
    var showHint by remember(challenge.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val builtWord = pickedIndices.map { scrambled[it] }.joinToString("")
    val isOk = builtWord == challenge.targetWord

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Palabra ${idx + 1}: toca las letras en orden", style = MaterialTheme.typography.titleMedium)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = builtWord.ifBlank { "_ ".repeat(challenge.targetWord.length) },
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                scrambled.forEachIndexed { letterIdx, ch ->
                    val used = letterIdx in pickedIndices
                    AssistChip(
                        onClick = { if (!checked && !used) pickedIndices.add(letterIdx) },
                        enabled = !used && !checked,
                        label = { Text(ch.toString(), style = MaterialTheme.typography.titleMedium) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { showHint = !showHint }) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pista")
                }
                OutlinedButton(onClick = { pickedIndices.clear(); checked = false }) { Text("Reiniciar") }
                Button(
                    enabled = builtWord.length == challenge.targetWord.length && !checked,
                    onClick = {
                        checked = true
                        scope.launch {
                            viewModel.recordAttempt(
                                subjectId = SubjectArea.JUEGOS.id,
                                skillId = "game_forma_palabras",
                                skillName = "Forma palabras",
                                activityTitle = "Forma palabras",
                                questionId = challenge.id,
                                isCorrect = isOk,
                                levelUsed = challenge.level.level
                            )
                        }
                    }
                ) { Text("Comprobar") }
            }
            if (showHint) {
                MimoSpeechCard(title = "Pista de Mimo", message = challenge.hint)
            }
            GentleFeedbackCard(
                visible = checked,
                isCorrect = isOk,
                headline = if (isOk) "¡Palabra descubierta!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                explanation = "La palabra correcta es ${challenge.targetWord}: ${challenge.hint}"
            )
            if (checked) {
                Button(onClick = { idx++ }) { Text("Siguiente palabra") }
            }
        }
    }
}

@Composable
private fun QuizGameView(
    skillId: String,
    skillName: String,
    questions: List<ExerciseQuestion>,
    viewModel: MundoCuriosoViewModel
) {
    var index by remember(skillId) { mutableIntStateOf(0) }
    var chosen by remember(index) { mutableStateOf("") }
    var checked by remember(index) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val q = questions[index % questions.size]
    val isOk = chosen == q.correctAnswer

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Pregunta ${(index % questions.size) + 1} de ${questions.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
            q.options.forEach { opt ->
                OptionChoiceCard(
                    text = opt,
                    selected = chosen == opt,
                    enabled = !checked,
                    onClick = { chosen = opt }
                )
            }
            if (!checked) {
                Button(
                    enabled = chosen.isNotBlank(),
                    onClick = {
                        checked = true
                        scope.launch {
                            viewModel.recordAttempt(
                                subjectId = SubjectArea.JUEGOS.id,
                                skillId = skillId,
                                skillName = skillName,
                                activityTitle = skillName,
                                questionId = q.id,
                                isCorrect = isOk,
                                levelUsed = q.level.level
                            )
                        }
                    }
                ) { Text("Comprobar") }
            }
            GentleFeedbackCard(
                visible = checked,
                isCorrect = isOk,
                headline = if (isOk) "¡Misión cumplida!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                explanation = q.stepByStepExplanation,
                extraHint = q.hint
            )
            if (checked) {
                Button(onClick = { index++ }) { Text("Siguiente desafío") }
            }
        }
    }
}

@Composable
private fun SequenceGameView(viewModel: MundoCuriosoViewModel) {
    var index by remember { mutableIntStateOf(0) }
    var chosen by remember(index) { mutableStateOf("") }
    var checked by remember(index) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val seq = DiscoverAndGamesBank.sequences[index % DiscoverAndGamesBank.sequences.size]
    val isOk = chosen == seq.answer.toString()

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("¿Qué número sigue en la secuencia?", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (seq.sequence.map { it.toString() } + "?").forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (item == "?") SunnyYellowContainer else VioletContainer,
                        contentColor = Color(0xFF1E1B2E)
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF1E1B2E),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            seq.options.forEach { opt ->
                OptionChoiceCard(text = opt, selected = chosen == opt, enabled = !checked, onClick = { chosen = opt })
            }
            if (!checked) {
                Button(
                    enabled = chosen.isNotBlank(),
                    onClick = {
                        checked = true
                        scope.launch {
                            viewModel.recordAttempt(
                                subjectId = SubjectArea.JUEGOS.id,
                                skillId = "game_secuencias",
                                skillName = "Detective de secuencias",
                                activityTitle = "Secuencias",
                                questionId = seq.id,
                                isCorrect = isOk,
                                levelUsed = seq.level.level
                            )
                        }
                    }
                ) { Text("Comprobar") }
            }
            GentleFeedbackCard(
                visible = checked,
                isCorrect = isOk,
                headline = if (isOk) "¡Gran detective!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                explanation = seq.explanation
            )
            if (checked) {
                Button(onClick = { index++ }) { Text("Siguiente secuencia") }
            }
        }
    }
}

@Composable
private fun RiddleGameView(viewModel: MundoCuriosoViewModel) {
    var index by remember { mutableIntStateOf(0) }
    var chosen by remember(index) { mutableStateOf("") }
    var checked by remember(index) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val r = DiscoverAndGamesBank.riddles[index % DiscoverAndGamesBank.riddles.size]
    val isOk = chosen == r.answer

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Adivinanza ${(index % DiscoverAndGamesBank.riddles.size) + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text(r.riddle, style = MaterialTheme.typography.titleLarge)
            r.options.forEach { opt ->
                OptionChoiceCard(text = opt, selected = chosen == opt, enabled = !checked, onClick = { chosen = opt })
            }
            if (!checked) {
                Button(
                    enabled = chosen.isNotBlank(),
                    onClick = {
                        checked = true
                        scope.launch {
                            viewModel.recordAttempt(
                                subjectId = SubjectArea.JUEGOS.id,
                                skillId = "game_adivinanzas",
                                skillName = "Adivinanzas",
                                activityTitle = "Adivinanzas",
                                questionId = r.id,
                                isCorrect = isOk,
                                levelUsed = 1
                            )
                        }
                    }
                ) { Text("Comprobar") }
            }
            GentleFeedbackCard(
                visible = checked,
                isCorrect = isOk,
                headline = if (isOk) "¡Adivinaste!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                explanation = r.explanation
            )
            if (checked) {
                Button(onClick = { index++ }) { Text("Siguiente adivinanza") }
            }
        }
    }
}

@Composable
private fun LogicGameView(viewModel: MundoCuriosoViewModel) {
    var index by remember { mutableIntStateOf(0) }
    var chosen by remember(index) { mutableStateOf("") }
    var checked by remember(index) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val p = DiscoverAndGamesBank.logicPuzzles[index % DiscoverAndGamesBank.logicPuzzles.size]
    val isOk = chosen == p.answer

    Card(shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(p.title, style = MaterialTheme.typography.titleLarge)
            Text(p.prompt, style = MaterialTheme.typography.bodyLarge)
            p.options.forEach { opt ->
                OptionChoiceCard(text = opt, selected = chosen == opt, enabled = !checked, onClick = { chosen = opt })
            }
            if (!checked) {
                Button(
                    enabled = chosen.isNotBlank(),
                    onClick = {
                        checked = true
                        scope.launch {
                            viewModel.recordAttempt(
                                subjectId = SubjectArea.JUEGOS.id,
                                skillId = "game_logica",
                                skillName = "Rompecabezas de lógica",
                                activityTitle = p.title,
                                questionId = p.id,
                                isCorrect = isOk,
                                levelUsed = p.level.level
                            )
                        }
                    }
                ) { Text("Comprobar") }
            }
            GentleFeedbackCard(
                visible = checked,
                isCorrect = isOk,
                headline = if (isOk) "¡Razonamiento brillante!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                explanation = p.explanation
            )
            if (checked) {
                Button(onClick = { index++ }) { Text("Siguiente rompecabezas") }
            }
        }
    }
}

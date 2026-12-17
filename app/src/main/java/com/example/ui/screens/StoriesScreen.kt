package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import com.example.ui.icons.automirrored.VolumeUp
import com.example.ui.icons.filled.AccessTime
import com.example.ui.icons.filled.AutoStories
import com.example.ui.icons.filled.Stop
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.bank.StoryBank
import com.example.data.model.StoryItem
import com.example.data.model.SubjectArea
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.GentleFeedbackCard
import com.example.ui.components.MimoSpeechCard
import com.example.ui.components.MundoTopBar
import com.example.ui.components.OptionChoiceCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.VioletContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: (() -> Unit)? = null,
    isPreviewMode: Boolean = false,
    onOpenLogin: () -> Unit = {}
) {
    val previewAllowedIds = remember { StoryBank.stories.take(2).map { it.id }.toSet() }
    var selectedStory by remember { mutableStateOf<StoryItem?>(null) }

    if (selectedStory != null) {
        StoryReaderView(
            story = selectedStory!!,
            alreadyCompleted = uiState.completedStories.any { it.storyId == selectedStory!!.id },
            uiState = uiState,
            viewModel = viewModel,
            onClose = {
                viewModel.ttsHelper.stop()
                selectedStory = null
            }
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todas") }
    var maxDurationFilter by remember { mutableIntStateOf(0) } // 0 = all, 3 = <=3min, 4 = >=4min

    val filteredStories = remember(searchQuery, selectedCategory, maxDurationFilter) {
        StoryBank.stories.filter { story ->
            val matchesQuery = searchQuery.isBlank() ||
                story.title.contains(searchQuery, ignoreCase = true) ||
                story.category.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "Todas" || story.category == selectedCategory
            val matchesDuration = when (maxDurationFilter) {
                3 -> story.estimatedMinutes <= 3
                4 -> story.estimatedMinutes >= 4
                else -> true
            }
            matchesQuery && matchesCategory && matchesDuration
        }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Biblioteca de Cuentos",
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
                    Image(
                        painter = painterResource(id = R.drawable.img_story_banner),
                        contentDescription = "Rincón mágico de lectura",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                if (isPreviewMode) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = VioletContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stories_preview_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF1E1B2E))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Modo Vista Previa: 2 cuentos de muestra",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF1E1B2E)
                                    )
                                }
                                Text(
                                    text = "Inicia sesión con tu usuario y contraseña para leer todos los cuentos de la biblioteca.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF3B2870)
                                )
                                Button(
                                    onClick = onOpenLogin,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Iniciar sesión para desbloquear todos")
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar un cuento o tema...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_search_input"),
                        shape = RoundedCornerShape(18.dp)
                    )
                }

                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = maxDurationFilter == 0,
                            onClick = { maxDurationFilter = 0 },
                            label = { Text("Cualquier duración") }
                        )
                        FilterChip(
                            selected = maxDurationFilter == 3,
                            onClick = { maxDurationFilter = 3 },
                            label = { Text("Cortos (3 min)") }
                        )
                        FilterChip(
                            selected = maxDurationFilter == 4,
                            onClick = { maxDurationFilter = 4 },
                            label = { Text("Medianos (4–6 min)") }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StoryBank.categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "${filteredStories.size} de ${StoryBank.stories.size} cuentos disponibles",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                if (filteredStories.isEmpty()) {
                    item {
                        MimoSpeechCard(
                            title = "Sin resultados",
                            message = "No encontramos cuentos con ese filtro. Prueba borrar la búsqueda para ver los ${StoryBank.stories.size} cuentos disponibles."
                        )
                    }
                } else {
                    items(filteredStories, key = { it.id }) { story ->
                        val completed = uiState.completedStories.firstOrNull { it.storyId == story.id }
                        val isLocked = isPreviewMode && story.id !in previewAllowedIds
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    if (isLocked) {
                                        onOpenLogin()
                                    } else {
                                        selectedStory = story
                                    }
                                }
                                .testTag("story_card_${story.id}"),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ) {
                                        Text(
                                            text = story.category,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (isLocked) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = VioletContainer,
                                            contentColor = Color(0xFF1E1B2E)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "Cuento bloqueado",
                                                    tint = Color(0xFF3B2870),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Solo con usuario",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFF1E1B2E)
                                                )
                                            }
                                        }
                                    } else if (isPreviewMode) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldContainer,
                                            contentColor = Color(0xFF065F46)
                                        ) {
                                            Text(
                                                text = "Muestra gratis",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF065F46),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    } else if (completed != null) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldContainer,
                                            contentColor = Color(0xFF065F46)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Cuento completado",
                                                    tint = EmeraldSuccess,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Leído (${completed.correctAnswers}/${completed.totalQuestions})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFF065F46)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = story.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = story.paragraphs.first(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.AccessTime,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${story.estimatedMinutes} min • ${story.questions.size} preguntas • Nivel ${story.level.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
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
private fun StoryReaderView(
    story: StoryItem,
    alreadyCompleted: Boolean,
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onClose: () -> Unit
) {
    val ttsAvailable by viewModel.ttsHelper.isAvailable.collectAsState()
    val ttsSpeaking by viewModel.ttsHelper.isSpeaking.collectAsState()
    var readerFontSize by remember { mutableIntStateOf(18) }
    var highlightParagraph by remember { mutableIntStateOf(-1) }
    val selectedAnswers = remember { mutableStateMapOf<String, String>() }
    val checkedQuestions = remember { mutableStateMapOf<String, Boolean>() }
    var storyFinishedAwarded by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    DisposableEffect(story.id) {
        onDispose { viewModel.ttsHelper.stop() }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = story.title,
                stars = uiState.totalStars,
                onBack = onClose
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
                    // Metadata + Audio & Text size controls
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${story.category} • ${story.estimatedMinutes} min",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { readerFontSize = (readerFontSize - 2).coerceAtLeast(15) }) {
                                        Text("A-")
                                    }
                                    TextButton(onClick = { readerFontSize = (readerFontSize + 2).coerceAtMost(26) }) {
                                        Text("A+")
                                    }
                                }
                            }
                            if (ttsAvailable) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            val fullText = story.title + ". " + story.paragraphs.joinToString(" ")
                                            viewModel.ttsHelper.speak(fullText)
                                        },
                                        enabled = !ttsSpeaking
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Escuchar cuento")
                                    }
                                    if (ttsSpeaking) {
                                        OutlinedButton(onClick = { viewModel.ttsHelper.stop() }) {
                                            Icon(Icons.Filled.Stop, contentDescription = null)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Detener")
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Lectura en voz alta no disponible en este dispositivo; disfruta la lectura tranquila del texto.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Story paragraphs
                items(story.paragraphs.indices.toList()) { idx ->
                    val isHighlighted = idx == highlightParagraph
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isHighlighted) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surface,
                        contentColor = if (isHighlighted) Color(0xFF1E1B2E) else MaterialTheme.colorScheme.onSurface
                    ) {
                        Text(
                            text = story.paragraphs[idx],
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = readerFontSize.sp,
                                lineHeight = (readerFontSize + 9).sp
                            ),
                            color = if (isHighlighted) Color(0xFF1E1B2E) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                item {
                    Text(
                        text = "Preguntas de comprensión",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(story.questions, key = { it.id }) { q ->
                    val chosen = selectedAnswers[q.id].orEmpty()
                    val isChecked = checkedQuestions[q.id] == true
                    val isCorrect = chosen == q.correctAnswer

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = q.prompt, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                q.options.forEach { opt ->
                                    OptionChoiceCard(
                                        text = opt,
                                        selected = chosen == opt,
                                        enabled = !isChecked,
                                        onClick = { selectedAnswers[q.id] = opt }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            if (!isChecked) {
                                Button(
                                    enabled = chosen.isNotBlank(),
                                    onClick = {
                                        checkedQuestions[q.id] = true
                                        if (!isCorrect) {
                                            highlightParagraph = q.relatedParagraphIndex
                                        }
                                        scope.launch {
                                            viewModel.recordAttempt(
                                                subjectId = SubjectArea.CUENTOS.id,
                                                skillId = "cuento_${story.id}",
                                                skillName = story.title,
                                                activityTitle = story.title,
                                                questionId = q.id,
                                                isCorrect = isCorrect,
                                                levelUsed = story.level.level,
                                                sourceTag = "CUENTO"
                                            )
                                        }
                                    }
                                ) {
                                    Text("Responder")
                                }
                            }
                            GentleFeedbackCard(
                                visible = isChecked,
                                isCorrect = isCorrect,
                                headline = if (isCorrect) "¡Muy bien comprendido!" else "¡No pasa nada! Vamos a revisar el cuento juntas.",
                                explanation = q.explanation,
                                extraHint = "Relee el párrafo ${q.relatedParagraphIndex + 1} resaltado arriba y vuelve a intentarlo."
                            )
                            if (isChecked && !isCorrect) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = {
                                    checkedQuestions[q.id] = false
                                    selectedAnswers.remove(q.id)
                                }) {
                                    Text("Volver a leer e intentar")
                                }
                            }
                        }
                    }
                }

                item {
                    val allAnswered = story.questions.all { checkedQuestions[it.id] == true }
                    val correctTotal = story.questions.count { selectedAnswers[it.id] == it.correctAnswer }
                    if (allAnswered && storyFinishedAwarded == null) {
                        Button(
                            onClick = {
                                viewModel.recordStoryFinished(
                                    storyId = story.id,
                                    title = story.title,
                                    correct = correctTotal,
                                    total = story.questions.size
                                ) { awarded ->
                                    storyFinishedAwarded = awarded
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("story_complete_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("Guardar lectura completada")
                        }
                    }
                    if (storyFinishedAwarded != null) {
                        val msg = if (alreadyCompleted || storyFinishedAwarded == 0) {
                            "¡Qué lindo volver a disfrutar «${story.title}»! Tu lectura quedó registrada (las estrellas de este cuento ya habían sido otorgadas antes)."
                        } else {
                            "¡Felicitaciones! Completaste «${story.title}» y sumaste $storyFinishedAwarded estrellas nuevas."
                        }
                        MimoSpeechCard(
                            title = "¡Cuento terminado!",
                            message = msg
                        ) {
                            Button(onClick = onClose) {
                                Text("Volver a la biblioteca")
                            }
                        }
                    }
                }
            }
        }
    }
}

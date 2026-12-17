package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.bank.DiscoverAndGamesBank
import com.example.data.model.DiscoverModule
import com.example.data.model.SubjectArea
import com.example.domain.AdaptiveLearningEngine
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.GentleFeedbackCard
import com.example.ui.components.MundoTopBar
import com.example.ui.components.OptionChoiceCard
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary
import kotlinx.coroutines.launch

@Composable
fun DiscoverScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onBack: () -> Unit
) {
    var selectedModule by remember { mutableStateOf<DiscoverModule?>(null) }

    if (selectedModule != null) {
        DiscoverDetailView(
            module = selectedModule!!,
            uiState = uiState,
            viewModel = viewModel,
            onClose = { selectedModule = null }
        )
        return
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Descubre: Ciencias y Cultura",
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
                        painter = painterResource(id = R.drawable.img_science_world),
                        contentDescription = "Ciencias, planeta Tierra y universo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                items(DiscoverAndGamesBank.discoverModules, key = { it.id }) { module ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { selectedModule = module },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = TurquoiseContainer,
                                contentColor = Color(0xFF134E4A)
                            ) {
                                Text(
                                    text = module.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF134E4A),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(module.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(module.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverDetailView(
    module: DiscoverModule,
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    onClose: () -> Unit
) {
    val selected = remember { mutableStateMapOf<String, String>() }
    val checked = remember { mutableStateMapOf<String, Boolean>() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            MundoTopBar(
                title = module.title,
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
                    DiscoverDiagramCanvas(module.diagramType)
                }

                items(module.sections) { (heading, body) ->
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(heading, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(body, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = SunnyYellowContainer,
                            contentColor = Color(0xFF78350F)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("¿Sabías que...?", style = MaterialTheme.typography.titleMedium, color = Color(0xFF78350F))
                            Spacer(modifier = Modifier.height(6.dp))
                            module.curiosities.forEach { fact ->
                                Text("• $fact", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF78350F))
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }

                item {
                    Text("Comprueba lo que descubriste", style = MaterialTheme.typography.headlineSmall)
                }

                items(module.questions, key = { it.id }) { q ->
                    val chosen = selected[q.id].orEmpty()
                    val isChecked = checked[q.id] == true
                    val isOk = chosen == q.correctAnswer
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(q.prompt, style = MaterialTheme.typography.titleMedium)
                            q.options.forEach { opt ->
                                OptionChoiceCard(text = opt, selected = chosen == opt, enabled = !isChecked, onClick = { selected[q.id] = opt })
                            }
                            if (!isChecked) {
                                Button(
                                    enabled = chosen.isNotBlank(),
                                    onClick = {
                                        checked[q.id] = true
                                        scope.launch {
                                            viewModel.recordAttempt(
                                                subjectId = SubjectArea.DESCUBRE.id,
                                                skillId = q.skillId,
                                                skillName = q.skillName,
                                                activityTitle = module.title,
                                                questionId = q.id,
                                                isCorrect = isOk,
                                                levelUsed = q.level.level
                                            )
                                        }
                                    }
                                ) { Text("Responder") }
                            }
                            GentleFeedbackCard(
                                visible = isChecked,
                                isCorrect = isOk,
                                headline = if (isOk) "¡Gran descubrimiento!" else AdaptiveLearningEngine.MIMO_ERROR_ENCOURAGE,
                                explanation = q.stepByStepExplanation,
                                extraHint = q.hint
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverDiagramCanvas(type: String) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VioletContainer,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (type) {
                "SOLAR" -> {
                    // Sun + orbits + planets
                    drawCircle(color = SunnyYellow, radius = 26.dp.toPx(), center = Offset(w * 0.2f, h * 0.5f))
                    drawCircle(color = VioletPrimary.copy(alpha = 0.25f), radius = 52.dp.toPx(), center = Offset(w * 0.2f, h * 0.5f), style = Stroke(2.dp.toPx()))
                    drawCircle(color = TurquoiseSecondary, radius = 14.dp.toPx(), center = Offset(w * 0.52f, h * 0.42f))
                    drawCircle(color = Color(0xFFE11D48), radius = 10.dp.toPx(), center = Offset(w * 0.7f, h * 0.6f))
                    drawCircle(color = SunnyYellow.copy(alpha = 0.85f), radius = 18.dp.toPx(), center = Offset(w * 0.85f, h * 0.38f))
                }
                "WATER" -> {
                    // Sea, cloud, rain drops
                    drawRect(color = TurquoiseSecondary.copy(alpha = 0.55f), topLeft = Offset(0f, h * 0.72f), size = androidx.compose.ui.geometry.Size(w, h * 0.28f))
                    drawCircle(color = Color.White, radius = 22.dp.toPx(), center = Offset(w * 0.45f, h * 0.28f))
                    drawCircle(color = Color.White, radius = 26.dp.toPx(), center = Offset(w * 0.54f, h * 0.26f))
                    drawCircle(color = Color.White, radius = 20.dp.toPx(), center = Offset(w * 0.62f, h * 0.3f))
                    drawCircle(color = SunnyYellow, radius = 18.dp.toPx(), center = Offset(w * 0.18f, h * 0.26f))
                    for (i in 0..4) {
                        val x = w * (0.42f + i * 0.05f)
                        drawLine(color = VioletPrimary, start = Offset(x, h * 0.46f), end = Offset(x - 6f, h * 0.62f), strokeWidth = 3.dp.toPx())
                    }
                }
                else -> {
                    // Clean geometric science emblem
                    drawCircle(color = TurquoiseSecondary.copy(alpha = 0.22f), radius = 48.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
                    drawCircle(color = VioletPrimary, radius = 24.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
                    drawCircle(color = SunnyYellow, radius = 10.dp.toPx(), center = Offset(w * 0.3f, h * 0.35f))
                    drawCircle(color = Color(0xFFFB7185), radius = 12.dp.toPx(), center = Offset(w * 0.72f, h * 0.62f))
                }
            }
        }
    }
}

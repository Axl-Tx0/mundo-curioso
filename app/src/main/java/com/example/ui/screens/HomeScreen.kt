package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import com.example.ui.icons.automirrored.Login
import com.example.ui.icons.automirrored.VolumeUp
import com.example.ui.icons.filled.AdminPanelSettings
import com.example.ui.icons.filled.Assignment
import com.example.ui.icons.filled.AutoStories
import com.example.ui.icons.filled.Calculate
import com.example.ui.icons.filled.CalendarMonth
import com.example.ui.icons.filled.EditNote
import com.example.ui.icons.filled.EmojiEvents
import com.example.ui.icons.filled.Extension
import com.example.ui.icons.filled.FamilyRestroom
import com.example.ui.icons.filled.MenuBook
import com.example.ui.icons.filled.Public
import com.example.ui.icons.filled.Replay
import com.example.ui.icons.filled.School
import com.example.ui.icons.filled.TaskAlt
import com.example.ui.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.bank.StoryBank
import com.example.data.local.ActiveUsernameSession
import com.example.data.remote.AppUpdateUiState
import com.example.ui.MundoCuriosoUiState
import com.example.ui.components.AppUpdateBannerCard
import com.example.ui.components.InteractiveButtonGuideCard
import com.example.ui.components.MimoSpeechCard
import com.example.ui.components.SectionShortcutCard
import com.example.ui.components.StarsPill
import com.example.ui.components.buildHomeGuideSteps
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralTertiary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowContainer
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: MundoCuriosoUiState,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    activeUsernameSession: ActiveUsernameSession? = null,
    isGooglePrincipalAdmin: Boolean = false,
    adminEmail: String? = null,
    guideAccountKey: String = "guest",
    appUpdateState: AppUpdateUiState = AppUpdateUiState(),
    onMarkGuideCompleted: (String) -> Unit = {},
    onOpenUsernameLogin: () -> Unit = {},
    onSwitchProfile: (String) -> Unit = {}
) {
    val unlockedBadges = uiState.badges.count { it.isUnlocked }
    val pendingMomActivities = uiState.customMomActivities.count { it.status == "PENDIENTE" || it.status == "INICIADA" }
    val dailyProgress = if (uiState.isTodayRestDay) 1f else (uiState.todayCompletedSlotHours.size / 4f).coerceIn(0f, 1f)
    val isPreviewMode = activeUsernameSession == null && !isGooglePrincipalAdmin
    val isUsernameAdmin = activeUsernameSession?.role in listOf("admin", "principal_admin")
    val hasAdminShortcut = isUsernameAdmin || isGooglePrincipalAdmin
    val availableUpdate = appUpdateState.availableUpdate

    val guideSteps = remember(hasAdminShortcut, pendingMomActivities > 0, availableUpdate != null) {
        buildHomeGuideSteps(
            hasAdminCard = hasAdminShortcut,
            hasPendingMomBanner = pendingMomActivities > 0,
            hasUpdateBanner = availableUpdate != null
        )
    }
    val hasCompletedGuideForAccount = uiState.preferences.completedGuideKeys.contains(guideAccountKey)
    var guideReplayRequested by remember(guideAccountKey) { mutableStateOf(false) }
    var guideDismissedThisAccount by remember(guideAccountKey) { mutableStateOf(false) }
    var guideStepIndex by remember(guideAccountKey) { mutableIntStateOf(0) }
    val showGuide = (!hasCompletedGuideForAccount && !guideDismissedThisAccount) || guideReplayRequested
    val activeStep = if (showGuide) guideSteps.getOrNull(guideStepIndex.coerceIn(0, guideSteps.lastIndex)) else null
    val highlightedKey = activeStep?.targetKey

    val listState = rememberLazyListState()
    LaunchedEffect(showGuide, guideStepIndex) {
        if (showGuide && activeStep != null) {
            runCatching { listState.animateScrollToItem(activeStep.listItemIndex) }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = if (showGuide) 235.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Header with Title, Phrase, Stars & Medals
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MUNDO CURIOSO",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Aprende, juega y descubre",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = TurquoiseContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Medallas desbloqueadas",
                                    tint = TurquoiseSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$unlockedBadges",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF134E4A)
                                )
                            }
                        }
                        StarsPill(stars = uiState.totalStars)
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (highlightedKey == "profile_selector") {
                                Modifier
                                    .border(2.dp, SunnyYellow, RoundedCornerShape(16.dp))
                                    .padding(6.dp)
                            } else {
                                Modifier
                            }
                        ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "¿Quién aprende hoy?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    FilterChip(
                        selected = uiState.preferences.activeProfileId == "esperanza",
                        onClick = { onSwitchProfile("esperanza") },
                        label = { Text("🦉 Esperanza") },
                        modifier = Modifier.testTag("profile_chip_esperanza")
                    )
                    FilterChip(
                        selected = uiState.preferences.activeProfileId == "juliet",
                        onClick = { onSwitchProfile("juliet") },
                        label = { Text("🦋 Juliet") },
                        modifier = Modifier.testTag("profile_chip_juliet")
                    )
                    AssistChip(
                        onClick = {
                            guideStepIndex = 0
                            guideDismissedThisAccount = false
                            guideReplayRequested = true
                        },
                        label = { Text("Guía de botones") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Ver guía de botones",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("open_guide_button")
                    )
                }
            }

            item {
                val sessionBorder = if (highlightedKey == "session_access") BorderStroke(3.dp, SunnyYellow) else null
                if (isPreviewMode) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        border = sessionBorder,
                        colors = CardDefaults.cardColors(containerColor = VioletContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_preview_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF1E1B2E)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Modo Vista Previa (acceso limitado)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF1E1B2E)
                                )
                            }
                            Text(
                                text = "Puedes explorar las vocales, la letra P y 2 cuentos de muestra. Inicia sesión con tu usuario y contraseña para desbloquear toda la app.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF3B2870)
                            )
                            Button(
                                onClick = onOpenUsernameLogin,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_username_login_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Iniciar sesión con usuario y contraseña")
                            }
                            OutlinedButton(
                                onClick = { onNavigate("administracion") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_preview_admin_button")
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Administración (crear usuarios)")
                            }
                        }
                    }
                } else {
                    Surface(
                        onClick = onOpenUsernameLogin,
                        shape = RoundedCornerShape(16.dp),
                        border = sessionBorder,
                        color = EmeraldContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_username_login_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFF1E1B2E)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                val sessionLabel = if (activeUsernameSession != null) {
                                    "Sesión iniciada: ${activeUsernameSession.displayName} (@${activeUsernameSession.username})"
                                } else {
                                    "Administrador principal: ${adminEmail ?: "axeldelvalle737@gmail.com"}"
                                }
                                Text(
                                    text = sessionLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF1E1B2E)
                                )
                            }
                            Text(
                                text = "Ver",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF3B2870)
                            )
                        }
                    }
                }
            }

            if (availableUpdate != null) {
                item {
                    AppUpdateBannerCard(
                        updateInfo = availableUpdate,
                        installedVersionName = appUpdateState.installedVersionName
                    )
                }
            }

            if (isUsernameAdmin || isGooglePrincipalAdmin) {
                item {
                    Card(
                        onClick = { onNavigate("administracion") },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = VioletContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_admin_shortcut")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Administración",
                                tint = Color(0xFF3B2870)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Panel Administrador: crear usuarios",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF1E1B2E)
                                )
                                Text(
                                    text = "Crea usuario y contraseña para dispositivos nuevos desde este celular.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF3B2870)
                                )
                            }
                        }
                    }
                }
            }

            item {
                // Hero Illustration Banner
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_home),
                            contentDescription = "Mundo de aventuras educativas",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            item {
                val greetingMsg = if (uiState.isTodayRestDay) {
                    "¡Hola, ${uiState.preferences.childName}! Hoy es fin de semana: día de descanso. Si quieres leer un cuento o jugar libremente, ¡adelante!"
                } else {
                    "¡Hola, ${uiState.preferences.childName}! Qué alegría verte hoy. Elige una aventura para aprender paso a paso."
                }
                MimoSpeechCard(
                    title = "Mimo te da la bienvenida",
                    message = greetingMsg
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (uiState.isTodayRestDay) "Fin de semana libre" else "Retos de hoy",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (uiState.isTodayRestDay) "Descanso" else "${uiState.todayCompletedSlotHours.size} de 4",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { dailyProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            item {
                Card(
                    onClick = { onNavigate("aprender_leer") },
                    shape = RoundedCornerShape(20.dp),
                    border = if (highlightedKey == "learn_to_read") BorderStroke(3.dp, SunnyYellow) else null,
                    colors = CardDefaults.cardColors(containerColor = TurquoiseContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_learn_to_read_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Aprender a leer con audio",
                            tint = Color(0xFF134E4A),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aprender a leer con audio",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF134E4A)
                            )
                            Text(
                                text = if (isPreviewMode) {
                                    "Vista previa gratuita: Vocales y letra P («La P con la A suena PA»)."
                                } else {
                                    "Escucha paso a paso: «La P con la A suena PA» y forma palabras."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF134E4A)
                            )
                        }
                    }
                }
            }

            // Priority Actions: Finalizar mi día + Reinforcement + Mom's activities
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.preferences.dailyExamEnabled) {
                        Button(
                            onClick = { onNavigate("examen_diario") },
                            border = if (highlightedKey == "finish_day") BorderStroke(3.dp, SunnyYellow) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("finish_day_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                        ) {
                            Icon(Icons.Filled.TaskAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.hasExamToday) "Repasar examen" else "Finalizar mi día",
                                maxLines = 1
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onNavigate("refuerzo") },
                        border = if (highlightedKey == "reinforcement") {
                            BorderStroke(3.dp, SunnyYellow)
                        } else {
                            ButtonDefaults.outlinedButtonBorder(true)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("reinforcement_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Para practicar (${uiState.reinforcementSkills.size})",
                            maxLines = 1
                        )
                    }
                }
            }

            if (pendingMomActivities > 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mom_activities_banner"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SunnyYellowContainer),
                        onClick = { onNavigate("actividades_mama") }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Assignment,
                                contentDescription = "Actividades de Mamá",
                                tint = SunnyYellow,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Actividades de Mamá ($pendingMomActivities)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF78350F)
                                )
                                Text(
                                    text = "Tienes actividades especiales preparadas para ti.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Explora tus secciones",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            // Grid of all 10 sections (2 columns, each row as a LazyColumn item for smooth guide scrolling)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionShortcutCard(
                        title = "Matemáticas",
                        subtitle = "Sumas, tablas y problemas",
                        icon = Icons.Filled.Calculate,
                        containerColor = VioletContainer,
                        iconTint = VioletPrimary,
                        onClick = { onNavigate("matematicas") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_matematicas",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_matematicas"
                    )
                    SectionShortcutCard(
                        title = "Lectura",
                        subtitle = if (isPreviewMode) "Vista previa: vocales y letra P" else "Aprender a leer, sílabas y textos",
                        icon = Icons.Filled.MenuBook,
                        containerColor = TurquoiseContainer,
                        iconTint = TurquoiseSecondary,
                        onClick = { onNavigate("lectura") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_lectura",
                        badgeText = if (isPreviewMode) "Muestra" else null,
                        isHighlighted = highlightedKey == "nav_lectura"
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionShortcutCard(
                        title = "Escritura",
                        subtitle = "Ortografía, dictado y redacción",
                        icon = Icons.Filled.EditNote,
                        containerColor = SunnyYellowContainer,
                        iconTint = SunnyYellow,
                        onClick = { onNavigate("escritura") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_escritura",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_escritura"
                    )
                    SectionShortcutCard(
                        title = "Cuentos",
                        subtitle = if (isPreviewMode) "Vista previa: 2 cuentos gratis" else "${uiState.completedStories.size}/${StoryBank.stories.size} historias leídas",
                        icon = Icons.Filled.AutoStories,
                        containerColor = CoralContainer,
                        iconTint = CoralTertiary,
                        onClick = { onNavigate("cuentos") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_cuentos",
                        badgeText = if (isPreviewMode) "2 gratis" else null,
                        isHighlighted = highlightedKey == "nav_cuentos"
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionShortcutCard(
                        title = "Juegos",
                        subtitle = "Memoria, lógica y adivinanzas",
                        icon = Icons.Filled.Extension,
                        containerColor = TurquoiseContainer,
                        iconTint = TurquoiseSecondary,
                        onClick = { onNavigate("juegos") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_juegos",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_juegos"
                    )
                    SectionShortcutCard(
                        title = "Descubre",
                        subtitle = "Ciencias, espacio y mapas",
                        icon = Icons.Filled.Public,
                        containerColor = VioletContainer,
                        iconTint = VioletPrimary,
                        onClick = { onNavigate("descubre") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_descubre",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_descubre"
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionShortcutCard(
                        title = "Mi progreso",
                        subtitle = "Estrellas, medallas y niveles",
                        icon = Icons.Filled.School,
                        containerColor = SunnyYellowContainer,
                        iconTint = SunnyYellow,
                        onClick = { onNavigate("progreso") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_progreso",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_progreso"
                    )
                    SectionShortcutCard(
                        title = "Retos y calendario",
                        subtitle = "Misiones diarias y examen",
                        icon = Icons.Filled.CalendarMonth,
                        containerColor = CoralContainer,
                        iconTint = CoralTertiary,
                        onClick = { onNavigate("retos") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_retos",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_retos"
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionShortcutCard(
                        title = "Actividades de Mamá",
                        subtitle = "Ejercicios asignados para ti",
                        icon = Icons.Filled.Assignment,
                        containerColor = VioletContainer,
                        iconTint = VioletPrimary,
                        onClick = { onNavigate("actividades_mama") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_actividades_mama",
                        badgeText = if (isPreviewMode) "Usuario" else null,
                        isLocked = isPreviewMode,
                        isHighlighted = highlightedKey == "nav_actividades_mama"
                    )
                    SectionShortcutCard(
                        title = "Zona Familiar",
                        subtitle = if (isPreviewMode) "Iniciar sesión y administración" else "Ajustes y Panel para Mamá",
                        icon = Icons.Filled.FamilyRestroom,
                        containerColor = TurquoiseContainer,
                        iconTint = TurquoiseSecondary,
                        onClick = { onNavigate("familia") },
                        modifier = Modifier.weight(1f),
                        testTag = "nav_familia",
                        badgeText = if (isPreviewMode) "Acceso" else null,
                        isHighlighted = highlightedKey == "nav_familia"
                    )
                }
            }
        }

        if (showGuide && activeStep != null) {
            InteractiveButtonGuideCard(
                step = activeStep,
                stepIndex = guideStepIndex,
                totalSteps = guideSteps.size,
                onAcceptNext = {
                    if (guideStepIndex < guideSteps.lastIndex) {
                        guideStepIndex += 1
                    } else {
                        guideReplayRequested = false
                        guideDismissedThisAccount = true
                        onMarkGuideCompleted(guideAccountKey)
                    }
                },
                onSkip = {
                    guideReplayRequested = false
                    guideDismissedThisAccount = true
                    onMarkGuideCompleted(guideAccountKey)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

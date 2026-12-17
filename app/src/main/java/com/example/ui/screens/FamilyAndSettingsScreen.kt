package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import com.example.ui.icons.filled.AdminPanelSettings
import com.example.ui.icons.filled.CloudDownload
import com.example.ui.icons.filled.Key
import com.example.ui.icons.filled.SupervisorAccount
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalCredentialStore
import com.example.data.remote.CloudSyncRepository
import com.example.ui.CloudSyncViewModel
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.AppUpdateBannerCard
import com.example.ui.components.CloudSyncSectionCard
import com.example.ui.components.MundoTopBar
import com.example.ui.components.launchUpdateDownloadUrl
import com.example.ui.theme.AmberContainer
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyAndSettingsScreen(
    uiState: MundoCuriosoUiState,
    momUnlocked: Boolean,
    viewModel: MundoCuriosoViewModel,
    currentFirebaseUser: FirebaseUser? = null,
    cloudViewModel: CloudSyncViewModel? = null,
    onOpenMomPanel: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenUsernameLogin: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activeUsernameSession by viewModel.activeUsernameSession.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val isGooglePrincipalAdmin = CloudSyncRepository.isAuthorizedPrincipalAdminEmail(
        currentFirebaseUser?.email,
        currentFirebaseUser?.isEmailVerified == true
    )
    val isApprovedTutor = if (cloudViewModel != null) {
        cloudViewModel.isApprovedTutorState.collectAsStateWithLifecycle().value
    } else {
        false
    }
    val isPreviewMode = activeUsernameSession == null && !isGooglePrincipalAdmin && !isApprovedTutor
    var childNameInput by remember(uiState.preferences.activeProfileId, uiState.preferences.childName) {
        mutableStateOf(uiState.preferences.childName)
    }
    var selectedAvatar by remember(uiState.preferences.activeProfileId, uiState.preferences.avatarKey) {
        mutableStateOf(uiState.preferences.avatarKey)
    }
    var pinInput by remember { mutableStateOf("") }
    var pinConfirmInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            viewModel.setRemindersEnabled(true, uiState.preferences.momAlertHour)
        } else {
            permissionDeniedNote = true
            viewModel.setRemindersEnabled(false, uiState.preferences.momAlertHour)
        }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Ajustes y Zona Familiar",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Inicio de sesión con usuario y contraseña
                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Inicio de sesión con usuario y contraseña", style = MaterialTheme.typography.titleLarge)
                            }
                            val currentUserSession = activeUsernameSession
                            Text(
                                text = if (currentUserSession != null) {
                                    "Sesión iniciada: ${currentUserSession.displayName} (@${currentUserSession.username}). Proporcionado por ${currentUserSession.providedByEmail}."
                                } else {
                                    "Inicia sesión con el usuario y contraseña creados desde Administración para desbloquear toda la aplicación."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = onOpenUsernameLogin,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_username_login_button")
                            ) {
                                Text(
                                    if (currentUserSession != null) {
                                        "Gestionar sesión (@${currentUserSession.username})"
                                    } else {
                                        "Iniciar sesión con usuario y contraseña"
                                    }
                                )
                            }
                        }
                    }
                }

                if (isPreviewMode) {
                    item {
                        Card(shape = RoundedCornerShape(22.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Zona Familiar bloqueada en Vista Previa", style = MaterialTheme.typography.titleLarge)
                                }
                                Text(
                                    text = "Inicia sesión con un usuario y contraseña para gestionar los perfiles de Esperanza y Juliet, abrir el Panel para Mamá, configurar recordatorios o sincronizar en la nube.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Tema oscuro", style = MaterialTheme.typography.titleMedium)
                                        Text("Cambia entre modo oscuro y claro.", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Switch(
                                        checked = uiState.preferences.isDarkTheme,
                                        onCheckedChange = { viewModel.setDarkTheme(it) },
                                        modifier = Modifier.testTag("theme_switch")
                                    )
                                }
                            }
                        }
                    }
                } else {
                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Perfil y accesibilidad", style = MaterialTheme.typography.titleLarge)
                            Text("Perfil activo de aprendizaje:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = uiState.preferences.activeProfileId == "esperanza",
                                    onClick = { viewModel.switchProfile("esperanza") },
                                    label = { Text("🦉 Esperanza") }
                                )
                                FilterChip(
                                    selected = uiState.preferences.activeProfileId == "juliet",
                                    onClick = { viewModel.switchProfile("juliet") },
                                    label = { Text("🦋 Juliet") }
                                )
                            }
                            OutlinedTextField(
                                value = childNameInput,
                                onValueChange = { childNameInput = it },
                                label = { Text("Nombre o apodo de la exploradora") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Elige un ícono de aventura:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "buho_estrella" to "🦉 Búho",
                                    "cohete_azul" to "🚀 Cohete",
                                    "libro_magico" to "📚 Libro",
                                    "planeta_verde" to "🌍 Planeta"
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = selectedAvatar == key,
                                        onClick = { selectedAvatar = key },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Button(onClick = { viewModel.updateProfile(childNameInput, selectedAvatar) }) {
                                Text("Guardar perfil")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tema oscuro", style = MaterialTheme.typography.titleMedium)
                                    Text("Cambia entre modo oscuro (recomendado) y modo claro.", style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = uiState.preferences.isDarkTheme,
                                    onCheckedChange = { viewModel.setDarkTheme(it) },
                                    modifier = Modifier.testTag("theme_switch")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sonidos y lectura en voz alta", style = MaterialTheme.typography.titleMedium)
                                    Text("Activa o silencia los efectos de voz cuando lo prefieras.", style = MaterialTheme.typography.bodyMedium)
                                }
                                Switch(
                                    checked = uiState.preferences.soundEnabled,
                                    onCheckedChange = { viewModel.setSoundEnabled(it) }
                                )
                            }

                            Text("Tamaño de letra en toda la app:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1.0f to "Normal", 1.15f to "Grande", 1.3f to "Extra grande").forEach { (scale, label) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(uiState.preferences.textScale - scale) < 0.05f,
                                        onClick = { viewModel.setTextScale(scale) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Panel para Mamá (PIN Protected) - Fondo negro con alto contraste
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF0B0B10),
                            contentColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.SupervisorAccount, contentDescription = null, tint = Color(0xFFB7A6FF))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Panel para Mamá (Zona Adulta)", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Text(
                                text = "Consulta progreso, temas para reforzar, exámenes diarios, crea ejercicios y genera pruebas A4 imprimibles. El PIN evita ingresos accidentales.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E0F0)
                            )

                            val blackCardFieldColors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = Color(0xFFB7A6FF),
                                focusedLabelColor = Color(0xFFB7A6FF),
                                unfocusedLabelColor = Color(0xFFD9D3EE),
                                focusedBorderColor = Color(0xFFB7A6FF),
                                unfocusedBorderColor = Color(0xFF6B6588)
                            )

                            if (momUnlocked) {
                                Button(
                                    onClick = onOpenMomPanel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("open_mom_panel_button")
                                ) {
                                    Text("Entrar al Panel para Mamá")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.lockMomPanel() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color(0xFF8B84A8)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bloquear zona adulta", color = Color.White)
                                }
                            } else if (!uiState.preferences.isPinConfigured) {
                                Text(
                                    "Configura un PIN familiar (4 a 6 dígitos):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                OutlinedTextField(
                                    value = pinInput,
                                    onValueChange = { if (it.length <= 6) pinInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Nuevo PIN") },
                                    colors = blackCardFieldColors,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("setup_pin_input")
                                )
                                OutlinedTextField(
                                    value = pinConfirmInput,
                                    onValueChange = { if (it.length <= 6) pinConfirmInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Confirmar PIN") },
                                    colors = blackCardFieldColors,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("confirm_pin_input")
                                )
                                if (pinError.isNotBlank()) {
                                    Text(pinError, color = Color(0xFFFF8A9D), style = MaterialTheme.typography.labelLarge)
                                }
                                Button(
                                    onClick = {
                                        when {
                                            pinInput.length < 4 -> pinError = "El PIN debe tener al menos 4 dígitos."
                                            pinInput != pinConfirmInput -> pinError = "Los PIN ingresados no coinciden."
                                            else -> {
                                                pinError = ""
                                                viewModel.setupOrUpdatePin(pinInput) {
                                                    pinInput = ""
                                                    pinConfirmInput = ""
                                                    onOpenMomPanel()
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("save_pin_button")
                                ) {
                                    Text("Guardar PIN y abrir Panel para Mamá")
                                }
                            } else {
                                OutlinedTextField(
                                    value = pinInput,
                                    onValueChange = { if (it.length <= 6) pinInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Ingresa tu PIN familiar") },
                                    colors = blackCardFieldColors,
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("enter_pin_input")
                                )
                                if (pinError.isNotBlank()) {
                                    Text(pinError, color = Color(0xFFFF8A9D), style = MaterialTheme.typography.labelLarge)
                                }
                                Button(
                                    onClick = {
                                        viewModel.verifyAndUnlockMom(pinInput) { ok ->
                                            if (ok) {
                                                pinError = ""
                                                pinInput = ""
                                                onOpenMomPanel()
                                            } else {
                                                pinError = "PIN incorrecto. Intenta nuevamente."
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("unlock_mom_button")
                                ) {
                                    Text("Desbloquear Panel para Mamá")
                                }
                            }
                        }
                    }
                }

                // Reminders and Notification Permissions (adult-controlled, never asked on startup!)
                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Recordatorios programados (Lunes a Viernes)", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                text = "Horarios de la niña: 12:00, 15:00, 18:00 y 21:00 (hora local). Sábados y domingos son descanso completo sin avisos. " +
                                    "Resumen opcional para mamá a las ${uiState.preferences.momAlertHour}:00 solo si quedaron retos pendientes.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Activar recordatorios en este dispositivo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = uiState.preferences.remindersEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.POST_NOTIFICATIONS
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) {
                                                    permissionDeniedNote = false
                                                    viewModel.setRemindersEnabled(true, uiState.preferences.momAlertHour)
                                                } else {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                }
                                            } else {
                                                viewModel.setRemindersEnabled(true, uiState.preferences.momAlertHour)
                                            }
                                        } else {
                                            viewModel.setRemindersEnabled(false, uiState.preferences.momAlertHour)
                                        }
                                    },
                                    modifier = Modifier.testTag("reminders_switch")
                                )
                            }

                            if (permissionDeniedNote) {
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = AmberContainer,
                                        contentColor = Color(0xFF1E1B2E)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            "El permiso de notificaciones fue denegado. Puedes activarlo desde los ajustes de Android; mientras tanto los retos siguen disponibles dentro de la app.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF1E1B2E)
                                        )
                                        OutlinedButton(onClick = {
                                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                            }
                                            context.startActivity(intent)
                                        }) {
                                            Text("Abrir ajustes de Android")
                                        }
                                    }
                                }
                            }

                            Text("Hora del resumen para Mamá (entre 12:00 y 22:00):", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(20, 21, 22).forEach { hr ->
                                    FilterChip(
                                        selected = uiState.preferences.momAlertHour == hr,
                                        onClick = { viewModel.setMomAlertHour(hr, uiState.preferences.remindersEnabled) },
                                        label = { Text("$hr:00") }
                                    )
                                }
                            }
                        }
                    }
                }

                } // end !isPreviewMode

                // Firebase Auth + Firestore access & sync card (always accessible so new emails/tutors can sign in)
                item {
                    CloudSyncSectionCard(
                        uiState = uiState,
                        currentFirebaseUser = currentFirebaseUser,
                        cloudViewModel = cloudViewModel,
                        activeUsernameSession = activeUsernameSession
                    )
                }

                // In-app updates card (accessible to all phones)
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.testTag("settings_app_update_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Actualizaciones desde la aplicación", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                text = "Versión instalada: v${appUpdateState.installedVersionName} (compilación ${appUpdateState.installedVersionCode})" +
                                    if (appUpdateState.configuredGithubRepo.isNotBlank()) "\nRepositorio GitHub: ${appUpdateState.configuredGithubRepo}" else "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (appUpdateState.statusMessage.isNotBlank()) {
                                Text(
                                    text = appUpdateState.statusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (appUpdateState.availableUpdate != null) {
                                AppUpdateBannerCard(
                                    updateInfo = appUpdateState.availableUpdate!!,
                                    installedVersionName = appUpdateState.installedVersionName
                                )
                            } else if (appUpdateState.latestKnownUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { launchUpdateDownloadUrl(context, appUpdateState.latestKnownUrl) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Abrir descargas en GitHub (v${appUpdateState.latestKnownVersionName})")
                                }
                            }
                            OutlinedButton(
                                enabled = !appUpdateState.isChecking,
                                onClick = { viewModel.checkForAppUpdates(silent = false) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("check_app_updates_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (appUpdateState.isChecking) "Buscando..." else "Buscar actualización")
                            }
                        }
                    }
                }

                // In-app updates card (accessible to all phones)
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.testTag("settings_app_update_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Actualizaciones desde la aplicación", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                text = "Versión instalada: v${appUpdateState.installedVersionName} (compilación ${appUpdateState.installedVersionCode})" +
                                    if (appUpdateState.configuredGithubRepo.isNotBlank()) "\nRepositorio GitHub: ${appUpdateState.configuredGithubRepo}" else "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (appUpdateState.statusMessage.isNotBlank()) {
                                Text(
                                    text = appUpdateState.statusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (appUpdateState.availableUpdate != null) {
                                AppUpdateBannerCard(
                                    updateInfo = appUpdateState.availableUpdate!!,
                                    installedVersionName = appUpdateState.installedVersionName
                                )
                            } else if (appUpdateState.latestKnownUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { launchUpdateDownloadUrl(context, appUpdateState.latestKnownUrl) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Abrir descargas en GitHub (v${appUpdateState.latestKnownVersionName})")
                                }
                            }
                            OutlinedButton(
                                enabled = !appUpdateState.isChecking,
                                onClick = { viewModel.checkForAppUpdates(silent = false) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("check_app_updates_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (appUpdateState.isChecking) "Buscando..." else "Buscar actualización")
                            }
                        }
                    }
                }

                // Separate Administration access
                item {
                    Card(shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Administración", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                "Área separada del Panel para Mamá para gestionar roles, cuentas con correo o usuario y contratos de backend seguro.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedButton(
                                onClick = onOpenAdmin,
                                modifier = Modifier.fillMaxWidth().testTag("open_admin_button")
                            ) {
                                Text("Abrir Administración y Roles")
                            }
                        }
                    }
                }
            }
        }
    }
}

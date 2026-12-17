package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import com.example.ui.icons.automirrored.Login
import com.example.ui.icons.automirrored.Logout
import com.example.ui.icons.filled.AdminPanelSettings
import com.example.ui.icons.filled.Key
import com.example.ui.icons.filled.VerifiedUser
import com.example.ui.icons.filled.Visibility
import com.example.ui.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalCredentialStore
import com.example.data.local.UsernameAuthResult
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.GoogleSignInButton
import com.example.data.remote.signOutFromGoogle
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.MundoTopBar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.VioletContainer

@Composable
fun UsernameLoginScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    isGooglePrincipalAdmin: Boolean = false,
    currentAdminEmail: String? = null,
    onOpenAdmin: () -> Unit,
    onBack: () -> Unit
) {
    val activeSession by viewModel.activeUsernameSession.collectAsStateWithLifecycle()
    val provisionedAccounts by viewModel.provisionedAccounts.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    var adminGoogleError by remember { mutableStateOf("") }

    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf("") }

    var currentPasswordInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var changePasswordsVisible by remember { mutableStateOf(false) }
    var isChangingPassword by remember { mutableStateOf(false) }
    var passwordChangeMsg by remember { mutableStateOf("") }
    var passwordChangeIsError by remember { mutableStateOf(false) }

    fun submitLogin() {
        if (isAuthenticating) return
        authError = ""
        isAuthenticating = true
        viewModel.signInWithUsername(usernameInput, passwordInput) { result ->
            isAuthenticating = false
            when (result) {
                is UsernameAuthResult.Success -> {
                    passwordInput = ""
                    authError = ""
                }
                is UsernameAuthResult.Failure -> {
                    authError = result.message
                }
            }
        }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Inicio de sesión",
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
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = VioletContainer,
                            contentColor = Color(0xFF1E1B2E)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = Color(0xFF3B2870))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Acceso con usuario y contraseña",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFF1E1B2E)
                                )
                            }
                            Text(
                                text = "Ingresa con el usuario y contraseña que creó el administrador para desbloquear toda la aplicación. No necesitas agregar la cuenta de administrador en este celular.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF1E1B2E)
                            )
                        }
                    }
                }

                val session = activeSession
                if (session != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = EmeraldContainer,
                                contentColor = Color(0xFF0F2F2C)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Color(0xFF0F524C))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sesión activa: ${session.displayName}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color(0xFF0F2F2C)
                                    )
                                }
                                Text(
                                    text = "Usuario: @${session.username} • Rol: ${roleLabelSpanish(session.role)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF0F2F2C)
                                )
                                Text(
                                    text = "Acceso proporcionado por: ${session.providedByEmail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF1A433E)
                                )
                                if (session.role in listOf("admin", "principal_admin")) {
                                    Button(
                                        onClick = onOpenAdmin,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("open_delegated_admin_button")
                                    ) {
                                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Crear usuarios para dispositivos nuevos")
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.signOutUsername()
                                        passwordChangeMsg = ""
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sign_out_username_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cerrar sesión de @${session.username}")
                                }
                            }
                        }
                    }

                    if (session.mustChangePassword) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = AmberContainer,
                                    contentColor = Color(0xFF1E1B2E)
                                )
                            ) {
                                Text(
                                    text = "Estás usando una contraseña inicial asignada por el administrador. Cámbiala abajo por una contraseña personal para proteger tu cuenta.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1E1B2E),
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    item {
                        Card(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium)
                                val vis = if (changePasswordsVisible) VisualTransformation.None else PasswordVisualTransformation()
                                OutlinedTextField(
                                    value = currentPasswordInput,
                                    onValueChange = { currentPasswordInput = it; passwordChangeMsg = "" },
                                    label = { Text("Contraseña actual") },
                                    visualTransformation = vis,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    trailingIcon = {
                                        IconButton(onClick = { changePasswordsVisible = !changePasswordsVisible }) {
                                            Icon(
                                                imageVector = if (changePasswordsVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "Mostrar u ocultar contraseñas"
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("current_password_input")
                                )
                                OutlinedTextField(
                                    value = newPasswordInput,
                                    onValueChange = { newPasswordInput = it; passwordChangeMsg = "" },
                                    label = { Text("Nueva contraseña (mín. 6 caracteres)") },
                                    visualTransformation = vis,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("new_password_input")
                                )
                                OutlinedTextField(
                                    value = confirmPasswordInput,
                                    onValueChange = { confirmPasswordInput = it; passwordChangeMsg = "" },
                                    label = { Text("Confirmar nueva contraseña") },
                                    visualTransformation = vis,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("confirm_new_password_input")
                                )
                                if (passwordChangeMsg.isNotBlank()) {
                                    Text(
                                        text = passwordChangeMsg,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (passwordChangeIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Button(
                                    enabled = !isChangingPassword,
                                    onClick = {
                                        when {
                                            currentPasswordInput.isEmpty() -> {
                                                passwordChangeIsError = true
                                                passwordChangeMsg = "Ingresa tu contraseña actual."
                                            }
                                            newPasswordInput.length < 6 -> {
                                                passwordChangeIsError = true
                                                passwordChangeMsg = "La nueva contraseña debe tener al menos 6 caracteres."
                                            }
                                            newPasswordInput != confirmPasswordInput -> {
                                                passwordChangeIsError = true
                                                passwordChangeMsg = "La confirmación de contraseña no coincide."
                                            }
                                            else -> {
                                                isChangingPassword = true
                                                viewModel.changeUsernamePassword(
                                                    username = session.username,
                                                    currentPassword = currentPasswordInput,
                                                    newPassword = newPasswordInput
                                                ) { res ->
                                                    isChangingPassword = false
                                                    res.onSuccess {
                                                        currentPasswordInput = ""
                                                        newPasswordInput = ""
                                                        confirmPasswordInput = ""
                                                        passwordChangeIsError = false
                                                        passwordChangeMsg = "Contraseña actualizada correctamente."
                                                    }.onFailure { err ->
                                                        passwordChangeIsError = true
                                                        passwordChangeMsg = err.message ?: "No se pudo cambiar la contraseña."
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("change_password_button")
                                ) {
                                    Text(if (isChangingPassword) "Actualizando..." else "Guardar nueva contraseña")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Card(shape = RoundedCornerShape(22.dp)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Entrar a tu cuenta", style = MaterialTheme.typography.titleLarge)
                                OutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = { usernameInput = it; authError = "" },
                                    label = { Text("Usuario") },
                                    placeholder = { Text("ej. esperanza10") },
                                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Ascii,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("username_login_input")
                                )
                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it; authError = "" },
                                    label = { Text("Contraseña") },
                                    leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
                                    singleLine = true,
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (passwordVisible) "Ocultar contraseña" else "Ver contraseña"
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("password_login_input")
                                )

                                if (authError.isNotBlank()) {
                                    Text(
                                        text = authError,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.testTag("username_login_error")
                                    )
                                }

                                Button(
                                    enabled = !isAuthenticating,
                                    onClick = { submitLogin() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("username_login_submit_button")
                                ) {
                                    if (isAuthenticating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Verificando...")
                                    } else {
                                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Iniciar sesión")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isGooglePrincipalAdmin) EmeraldContainer else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = Color(0xFF1E1B2E)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isGooglePrincipalAdmin) Icons.Filled.VerifiedUser else Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color(0xFF3B2870)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isGooglePrincipalAdmin) {
                                        "Administrador principal conectado"
                                    } else {
                                        "Acceso exclusivo de Administrador principal"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF1E1B2E)
                                )
                            }
                            if (isGooglePrincipalAdmin) {
                                Text(
                                    text = "Sesión autorizada: ${currentAdminEmail ?: CloudSyncRepository.PRINCIPAL_ADMIN_EMAIL}. Toda la app y la gestión de usuarios están desbloqueadas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF0F2F2C)
                                )
                                Button(
                                    onClick = onOpenAdmin,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("open_principal_admin_button")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ir al Panel Administrador")
                                }
                                OutlinedButton(
                                    onClick = {
                                        signOutFromGoogle(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_admin_google_sign_out_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Cerrar sesión de Google")
                                }
                            } else {
                                Text(
                                    text = "Solo el correo autorizado ${CloudSyncRepository.PRINCIPAL_ADMIN_EMAIL} puede iniciar sesión con Google como administrador. Cualquier otro correo será rechazado automáticamente.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1E1B2E)
                                )
                                GoogleSignInButton(
                                    label = "Entrar con correo de Admin (${CloudSyncRepository.PRINCIPAL_ADMIN_EMAIL})",
                                    requiredAdminEmail = CloudSyncRepository.PRINCIPAL_ADMIN_EMAIL,
                                    onAuthSuccess = { adminGoogleError = "" },
                                    onAuthError = { adminGoogleError = it },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (adminGoogleError.isNotBlank()) {
                                    Text(
                                        text = adminGoogleError,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.testTag("admin_google_login_error")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val activeCount = provisionedAccounts.count { it.status == "ACTIVA" }
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("¿Cómo obtener tu usuario y contraseña?", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = if (activeCount == 0) {
                                    "Si te dieron un usuario y contraseña desde otro celular, ingrésalos arriba con internet activo y se verificarán automáticamente."
                                } else {
                                    "Hay $activeCount cuenta(s) guardada(s) en este dispositivo. También puedes iniciar sesión con cualquier cuenta nueva creada desde otro teléfono."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            TextButton(
                                onClick = onOpenAdmin,
                                modifier = Modifier.testTag("go_to_admin_from_login_button")
                            ) {
                                Text("Abrir panel de Administración")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun roleLabelSpanish(role: String): String = when (role) {
    "admin", "principal_admin" -> "Administrador"
    "mom_tutor" -> "Madre / Tutor"
    else -> "Alumna"
}

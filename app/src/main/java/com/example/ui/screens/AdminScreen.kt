package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import com.example.ui.icons.filled.CloudDone
import com.example.ui.icons.filled.CloudDownload
import com.example.ui.icons.filled.History
import com.example.ui.icons.filled.Key
import com.example.ui.icons.filled.Security
import com.example.ui.icons.filled.Visibility
import com.example.ui.icons.filled.VisibilityOff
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalCredentialStore
import com.example.data.local.LocalUsernameAccount
import com.example.data.remote.AdminInputValidator
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.BackendIntegrationStatus
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.CloudUiState
import com.example.data.remote.GoogleSignInButton
import com.example.data.remote.ManagedAccountDoc
import com.example.data.remote.UserRole
import com.example.data.remote.signOutFromGoogle
import com.example.ui.CloudSyncViewModel
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.MundoTopBar
import com.example.ui.icons.automirrored.Logout
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.VioletContainer
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    uiState: MundoCuriosoUiState,
    viewModel: MundoCuriosoViewModel,
    currentFirebaseUser: FirebaseUser? = null,
    cloudViewModel: CloudSyncViewModel? = null,
    onOpenUsernameLogin: () -> Unit = {},
    onBack: () -> Unit
) {
    val backendStatus = remember { BackendIntegrationStatus() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val provisionedAccounts by viewModel.provisionedAccounts.collectAsStateWithLifecycle()
    val activeUsernameSession by viewModel.activeUsernameSession.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val isUsernameAdmin = activeUsernameSession?.role in listOf("admin", "principal_admin")

    var updateRepoInput by remember(appUpdateState.configuredGithubRepo) {
        mutableStateOf(appUpdateState.configuredGithubRepo)
    }
    var updateVersionNameInput by remember { mutableStateOf("") }
    var updateVersionCodeInput by remember { mutableStateOf("") }
    var updateDownloadUrlInput by remember { mutableStateOf("") }
    var updateNotesInput by remember { mutableStateOf("") }
    var updateStatusMsg by remember { mutableStateOf("") }
    var isUpdatingRelease by remember { mutableStateOf(false) }

    var emailInput by remember { mutableStateOf("") }
    var emailNameInput by remember { mutableStateOf("") }
    var emailRole by remember { mutableStateOf(UserRole.MOM_TUTOR) }
    var emailValidationMsg by remember { mutableStateOf("") }

    var usernameInput by remember { mutableStateOf("") }
    var usernameNameInput by remember { mutableStateOf("") }
    var usernamePasswordInput by remember { mutableStateOf("") }
    var usernamePasswordVisible by remember { mutableStateOf(false) }
    var usernameRole by remember { mutableStateOf(UserRole.STUDENT) }
    var usernameValidationMsg by remember { mutableStateOf("") }
    var usernameSuccessMsg by remember { mutableStateOf("") }
    var isProvisioning by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf("") }

    var delegatedLookupInput by remember { mutableStateOf("") }
    var delegatedMgmtMsg by remember { mutableStateOf("") }

    var resetTargetAccount by remember { mutableStateOf<LocalUsernameAccount?>(null) }
    var resetPasswordInput by remember { mutableStateOf("") }
    var resetPasswordVisible by remember { mutableStateOf(false) }
    var resetRequireChange by remember { mutableStateOf(true) }
    var resetErrorMsg by remember { mutableStateOf("") }

    var deleteTargetAccount by remember { mutableStateOf<LocalUsernameAccount?>(null) }
    var deleteTargetManaged by remember { mutableStateOf<ManagedAccountDoc?>(null) }

    val isGoogleAdminState = if (cloudViewModel != null) {
        cloudViewModel.isAdminState.collectAsStateWithLifecycle().value
    } else {
        false
    }
    val isGoogleAdmin = currentFirebaseUser != null && cloudViewModel != null && isGoogleAdminState

    LaunchedEffect(isGoogleAdmin) {
        if (isGoogleAdmin && cloudViewModel != null) {
            cloudViewModel.pullProvisionedCredentialsFromCloud(viewModel.credentialStore)
        }
    }

    Scaffold(
        topBar = {
            MundoTopBar(
                title = "Administración y Roles",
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
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = AmberContainer,
                            contentColor = Color(0xFF1E1B2E)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudDone, contentDescription = null, tint = Color(0xFF0F524C))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Estado de Firebase Administrativo", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1E1B2E))
                            }
                            Text(
                                "• Firebase Auth (Google) + Cloud Firestore: Configurado y activo en la nube\n" +
                                    "• Administrador principal autorizado: ${backendStatus.initialPrincipalAdminEmail}\n" +
                                    "• Cuentas multi-dispositivo: Al crear un usuario y contraseña aquí, cualquier teléfono nuevo puede iniciar sesión sin usar tu cuenta principal.\n" +
                                    "• Administradores delegados: Un usuario creado con rol «Administrador» puede crear usuarios y contraseñas para dispositivos nuevos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF1E1B2E)
                            )
                        }
                    }
                }

                // 1. Delegated Username Admin session banner + creation (no Google account needed!)
                if (!isGoogleAdmin && isUsernameAdmin && activeUsernameSession != null) {
                    val session = activeUsernameSession!!
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = EmeraldContainer,
                                contentColor = Color(0xFF0F2F2C)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Sesión de Administrador Delegado activa",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF0F2F2C)
                                )
                                Text(
                                    text = "Conectado como ${session.displayName} (@${session.username}). Puedes crear usuarios y contraseñas para dispositivos nuevos directamente en Firestore sin usar la cuenta de Google principal.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF0F2F2C)
                                )
                                if (session.adminCapabilitySecretHex.length < 32) {
                                    Text(
                                        text = "Nota: Cierra sesión y vuelve a iniciar con tu contraseña en este teléfono para activar la sincronización en la nube.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF78350F)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Crear usuario y contraseña para dispositivo nuevo", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    "Crea cuentas de Alumna o Madre/Tutor. Quedarán listas en la nube para iniciar sesión en otros celulares.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = { usernameInput = it; usernameValidationMsg = ""; usernameSuccessMsg = "" },
                                    label = { Text("Nombre de usuario único (minúsculas)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_username_input")
                                )
                                OutlinedTextField(
                                    value = usernameNameInput,
                                    onValueChange = { usernameNameInput = it },
                                    label = { Text("Nombre visible") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_display_name_input")
                                )
                                OutlinedTextField(
                                    value = usernamePasswordInput,
                                    onValueChange = { usernamePasswordInput = it; usernameValidationMsg = ""; usernameSuccessMsg = "" },
                                    label = { Text("Contraseña inicial (mín. 6 caracteres)") },
                                    singleLine = true,
                                    visualTransformation = if (usernamePasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    trailingIcon = {
                                        IconButton(onClick = { usernamePasswordVisible = !usernamePasswordVisible }) {
                                            Icon(
                                                imageVector = if (usernamePasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = "Ver u ocultar contraseña"
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_password_input")
                                )
                                val delegatedRoles = listOf(UserRole.STUDENT, UserRole.MOM_TUTOR)
                                val safeRole = if (usernameRole in delegatedRoles) usernameRole else UserRole.STUDENT
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    delegatedRoles.forEach { r ->
                                        FilterChip(selected = safeRole == r, onClick = { usernameRole = r }, label = { Text(r.label) })
                                    }
                                }
                                Button(
                                    enabled = !isProvisioning,
                                    onClick = {
                                        val err = AdminInputValidator.validateUsername(usernameInput)
                                        when {
                                            err != null -> usernameValidationMsg = err
                                            usernamePasswordInput.length < 6 || usernamePasswordInput.isBlank() -> {
                                                usernameValidationMsg = "Ingresa una contraseña inicial de al menos 6 caracteres."
                                            }
                                            else -> {
                                                val normalized = usernameInput.trim().lowercase()
                                                val display = usernameNameInput.ifBlank { normalized }
                                                val rawPass = usernamePasswordInput
                                                usernameValidationMsg = ""
                                                usernameSuccessMsg = ""
                                                isProvisioning = true
                                                viewModel.provisionAsDelegatedAdmin(
                                                    actorSession = session,
                                                    username = normalized,
                                                    displayName = display,
                                                    password = rawPass,
                                                    role = safeRole.id
                                                ) { ok, msg ->
                                                    isProvisioning = false
                                                    if (ok) {
                                                        usernameInput = ""
                                                        usernameNameInput = ""
                                                        usernamePasswordInput = ""
                                                        usernameSuccessMsg = msg
                                                    } else {
                                                        usernameValidationMsg = msg
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("admin_create_user_password_button")
                                ) {
                                    Text(if (isProvisioning) "Creando y subiendo..." else "Crear usuario para nuevo dispositivo")
                                }
                                if (usernameValidationMsg.isNotBlank()) {
                                    Text(usernameValidationMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                }
                                if (usernameSuccessMsg.isNotBlank()) {
                                    Text(usernameSuccessMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    item {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Gestionar usuarios (suspender, restablecer clave o eliminar)", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = delegatedLookupInput,
                                        onValueChange = { delegatedLookupInput = it; delegatedMgmtMsg = "" },
                                        label = { Text("Buscar usuario en la nube") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        enabled = !isProvisioning && delegatedLookupInput.isNotBlank(),
                                        onClick = {
                                            isProvisioning = true
                                            viewModel.lookupUserInCloudForAdmin(delegatedLookupInput) { _, msg ->
                                                isProvisioning = false
                                                delegatedMgmtMsg = msg
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Filled.Search, contentDescription = "Buscar", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Buscar")
                                    }
                                }
                                if (delegatedMgmtMsg.isNotBlank()) {
                                    Text(delegatedMgmtMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                val manageableAccounts = provisionedAccounts.filter { it.role in listOf("student", "mom_tutor") }
                                if (manageableAccounts.isEmpty()) {
                                    Text("Aún no has creado o buscado cuentas de alumna o mamá desde este teléfono.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    manageableAccounts.forEach { acc ->
                                        Card(shape = RoundedCornerShape(14.dp)) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text("${acc.displayName} (@${acc.username})", style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    "${acc.role} • ${acc.status} • " +
                                                        if (acc.mustChangePassword) "Clave temporal" else "Clave personal",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                val nextStatus = if (acc.status == "SUSPENDIDA") "ACTIVA" else "SUSPENDIDA"
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    OutlinedButton(
                                                        enabled = !isProvisioning,
                                                        onClick = {
                                                            isProvisioning = true
                                                            viewModel.toggleStatusAsDelegatedAdmin(session, acc, nextStatus) { msg ->
                                                                isProvisioning = false
                                                                delegatedMgmtMsg = msg
                                                            }
                                                        }
                                                    ) {
                                                        Text(if (acc.status == "SUSPENDIDA") "Activar" else "Suspender")
                                                    }
                                                    OutlinedButton(
                                                        enabled = !isProvisioning,
                                                        onClick = {
                                                            resetTargetAccount = acc
                                                            resetPasswordInput = ""
                                                            resetPasswordVisible = false
                                                            resetRequireChange = true
                                                            resetErrorMsg = ""
                                                        }
                                                    ) {
                                                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Restablecer clave")
                                                    }
                                                    OutlinedButton(
                                                        enabled = !isProvisioning && acc.username != session.username,
                                                        onClick = { deleteTargetAccount = acc }
                                                    ) {
                                                        Icon(
                                                            Icons.Filled.Delete,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.error,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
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

                if (currentFirebaseUser == null || cloudViewModel == null) {
                    item {
                        Card(shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isUsernameAdmin) "Cuenta principal con Google (opcional)" else "Acceso Administrativo",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = if (isUsernameAdmin) {
                                        "Ya tienes sesión como Administrador Delegado. Solo inicia sesión con ${backendStatus.initialPrincipalAdminEmail} si necesitas nombrar otros administradores o revisar auditoría completa."
                                    } else {
                                        "Inicia sesión con tu cuenta de Google autorizada (${backendStatus.initialPrincipalAdminEmail}) o entra con un usuario con rol Administrador."
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                GoogleSignInButton(
                                    label = "Entrar con correo de Admin (${backendStatus.initialPrincipalAdminEmail})",
                                    requiredAdminEmail = CloudSyncRepository.PRINCIPAL_ADMIN_EMAIL,
                                    onAuthSuccess = { authError = "" },
                                    onAuthError = { authError = it },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (!isUsernameAdmin) {
                                    OutlinedButton(
                                        onClick = onOpenUsernameLogin,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_open_username_login_button")
                                    ) {
                                        Text("Entrar con usuario y contraseña de Administrador")
                                    }
                                }
                                if (authError.isNotBlank()) {
                                    Text(authError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    item {
                        val isAdmin = isGoogleAdminState
                        val isBusy by cloudViewModel.isBusy.collectAsStateWithLifecycle()
                        val statusBanner by cloudViewModel.statusBanner.collectAsStateWithLifecycle()

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAdmin) EmeraldContainer else MaterialTheme.colorScheme.errorContainer,
                                contentColor = Color(0xFF1E1B2E)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isAdmin) "Sesión de Administrador principal verificada" else "Correo no autorizado para Administración",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF1E1B2E)
                                )
                                Text(
                                    text = "Sesión Google actual: ${currentFirebaseUser.email ?: currentFirebaseUser.uid}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1E1B2E)
                                )
                                if (!isAdmin) {
                                    Text(
                                        text = "Por seguridad, solo el correo ${backendStatus.initialPrincipalAdminEmail} puede iniciar sesión como administrador por correo. Cierra esta cuenta si deseas entrar con ${backendStatus.initialPrincipalAdminEmail}.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF1E1B2E)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        signOutFromGoogle(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onBeforeSignOut = { cloudViewModel.clearStatusBanner() }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_google_sign_out_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (isAdmin) {
                                            "Cerrar sesión de Administrador principal"
                                        } else {
                                            "Cambiar o cerrar cuenta de Google"
                                        }
                                    )
                                }
                                if (!statusBanner.isNullOrBlank()) {
                                    Text(statusBanner!!, style = MaterialTheme.typography.labelLarge, color = Color(0xFF0F2F2C))
                                }
                            }
                        }

                        if (isAdmin) {
                            Spacer(modifier = Modifier.padding(top = 8.dp))
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Registrar cuenta con correo en Firestore", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Text(
                                        "Si eliges «Madre / Tutor», ese correo podrá ver automáticamente en vivo lo que hicieron Esperanza y Juliet sin necesidad de sincronizar.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedTextField(
                                        value = emailInput,
                                        onValueChange = { emailInput = it; emailValidationMsg = "" },
                                        label = { Text("Correo electrónico") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = emailNameInput,
                                        onValueChange = { emailNameInput = it },
                                        label = { Text("Nombre para mostrar") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(UserRole.MOM_TUTOR, UserRole.STUDENT).forEach { r ->
                                            FilterChip(selected = emailRole == r, onClick = { emailRole = r }, label = { Text(r.label) })
                                        }
                                    }
                                    Button(
                                        enabled = !isBusy,
                                        onClick = {
                                            val err = AdminInputValidator.validateEmail(emailInput)
                                            if (err != null) {
                                                emailValidationMsg = err
                                            } else {
                                                emailValidationMsg = ""
                                                cloudViewModel.registerManagedAccount(
                                                    identifier = emailInput.trim(),
                                                    identifierType = "EMAIL",
                                                    displayName = emailNameInput.ifBlank { emailInput.trim() },
                                                    role = emailRole
                                                )
                                                emailInput = ""
                                                emailNameInput = ""
                                            }
                                        }
                                    ) { Text("Guardar en Firestore") }
                                    if (emailValidationMsg.isNotBlank()) {
                                        Text(emailValidationMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.padding(top = 8.dp))
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Asignar usuario y contraseña", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Text(
                                        "Crea el usuario y la contraseña inicial proporcionados por ${currentFirebaseUser.email ?: LocalCredentialStore.PROVIDER_ADMIN_EMAIL}. Si eliges «Administrador», ese usuario también podrá crear cuentas para otros dispositivos.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    OutlinedTextField(
                                        value = usernameInput,
                                        onValueChange = { usernameInput = it; usernameValidationMsg = ""; usernameSuccessMsg = "" },
                                        label = { Text("Nombre de usuario único (minúsculas)") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_username_input")
                                    )
                                    OutlinedTextField(
                                        value = usernameNameInput,
                                        onValueChange = { usernameNameInput = it },
                                        label = { Text("Nombre visible") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_display_name_input")
                                    )
                                    OutlinedTextField(
                                        value = usernamePasswordInput,
                                        onValueChange = { usernamePasswordInput = it; usernameValidationMsg = ""; usernameSuccessMsg = "" },
                                        label = { Text("Contraseña inicial (mín. 6 caracteres)") },
                                        singleLine = true,
                                        visualTransformation = if (usernamePasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                        trailingIcon = {
                                            IconButton(onClick = { usernamePasswordVisible = !usernamePasswordVisible }) {
                                                Icon(
                                                    imageVector = if (usernamePasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                    contentDescription = "Ver u ocultar contraseña"
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_password_input")
                                    )
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(UserRole.STUDENT, UserRole.MOM_TUTOR, UserRole.ADMIN).forEach { r ->
                                            FilterChip(selected = usernameRole == r, onClick = { usernameRole = r }, label = { Text(r.label) })
                                        }
                                    }
                                    Button(
                                        enabled = !isBusy && !isProvisioning,
                                        onClick = {
                                            val err = AdminInputValidator.validateUsername(usernameInput)
                                            when {
                                                err != null -> usernameValidationMsg = err
                                                usernamePasswordInput.length < 6 || usernamePasswordInput.isBlank() -> {
                                                    usernameValidationMsg = "Ingresa una contraseña inicial de al menos 6 caracteres."
                                                }
                                                else -> {
                                                    val normalized = usernameInput.trim().lowercase()
                                                    val display = usernameNameInput.ifBlank { normalized }
                                                    val rawPass = usernamePasswordInput
                                                    usernameValidationMsg = ""
                                                    usernameSuccessMsg = ""
                                                    isProvisioning = true
                                                    viewModel.provisionUsernameAccountWithVerifiers(
                                                        username = normalized,
                                                        displayName = display,
                                                        password = rawPass,
                                                        role = usernameRole.id,
                                                        providedByEmail = currentFirebaseUser.email ?: LocalCredentialStore.PROVIDER_ADMIN_EMAIL
                                                    ) { result ->
                                                        result.onSuccess { bundle ->
                                                            usernameInput = ""
                                                            usernameNameInput = ""
                                                            usernamePasswordInput = ""
                                                            cloudViewModel.syncProvisionedCredentialToCloud(
                                                                account = bundle.account,
                                                                selfChangeVerifierHex = bundle.selfChangeVerifierHex,
                                                                capabilityVerifierHex = bundle.capabilityVerifierHex
                                                            ) { msg ->
                                                                isProvisioning = false
                                                                usernameSuccessMsg = msg
                                                            }
                                                        }.onFailure { failure ->
                                                            isProvisioning = false
                                                            usernameValidationMsg = failure.message ?: "No se pudo crear el usuario."
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("admin_create_user_password_button")
                                    ) {
                                        Text(if (isProvisioning) "Creando..." else "Crear usuario y contraseña")
                                    }
                                    if (usernameValidationMsg.isNotBlank()) {
                                        Text(usernameValidationMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                    if (usernameSuccessMsg.isNotBlank()) {
                                        Text(usernameSuccessMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.padding(top = 8.dp))
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Credenciales de inicio de sesión en este teléfono", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Descarga las credenciales guardadas por ${LocalCredentialStore.PROVIDER_ADMIN_EMAIL} en Firestore para habilitar el acceso por usuario y contraseña en este dispositivo.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    OutlinedButton(
                                        enabled = !isBusy,
                                        onClick = { cloudViewModel.pullProvisionedCredentialsFromCloud(viewModel.credentialStore) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_pull_credentials_button")
                                    ) {
                                        Icon(Icons.Filled.CloudDownload, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sincronizar usuarios de Firestore a este teléfono")
                                    }
                                    if (provisionedAccounts.isEmpty()) {
                                        Text(
                                            "Todavía no hay usuarios con contraseña guardados en este dispositivo.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    } else {
                                        provisionedAccounts.forEach { acc ->
                                            Card(shape = RoundedCornerShape(14.dp)) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text("${acc.displayName} (@${acc.username})", style = MaterialTheme.typography.titleSmall)
                                                    Text(
                                                        "${acc.role} • ${acc.status} • " +
                                                            if (acc.mustChangePassword) "Clave inicial" else "Clave personal",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                    val nextStatus = if (acc.status == "SUSPENDIDA") "ACTIVA" else "SUSPENDIDA"
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        OutlinedButton(
                                                            enabled = !isBusy,
                                                            onClick = {
                                                                viewModel.setLocalUsernameStatus(acc.username, nextStatus)
                                                                cloudViewModel.updateProvisionedStatus(acc.username, nextStatus)
                                                            }
                                                        ) {
                                                            Text(if (acc.status == "SUSPENDIDA") "Activar" else "Suspender")
                                                        }
                                                        OutlinedButton(
                                                            enabled = !isBusy,
                                                            onClick = {
                                                                resetTargetAccount = acc
                                                                resetPasswordInput = ""
                                                                resetPasswordVisible = false
                                                                resetRequireChange = true
                                                                resetErrorMsg = ""
                                                            }
                                                        ) {
                                                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Restablecer clave")
                                                        }
                                                        OutlinedButton(
                                                            enabled = !isBusy && acc.username != activeUsernameSession?.username,
                                                            onClick = { deleteTargetAccount = acc }
                                                        ) {
                                                            Icon(
                                                                Icons.Filled.Delete,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.error,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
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
                        if (isGoogleAdmin) {
                            val accountsState by cloudViewModel.managedAccountsState.collectAsStateWithLifecycle()
                            val logsState by cloudViewModel.adminAuditLogsState.collectAsStateWithLifecycle()
                            val reportsState by cloudViewModel.studentActivityReportsState.collectAsStateWithLifecycle()

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_app_updates_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Actualizaciones desde GitHub y desde la App", style = MaterialTheme.typography.titleLarge)
                                        }
                                        Text(
                                            text = "Versión actual en este teléfono: v${appUpdateState.installedVersionName} (compilación ${appUpdateState.installedVersionCode}). Ingresa tu repositorio de GitHub (ejemplo: usuario/mundo-curioso) y publícalo para que todos los celulares reciban las actualizaciones.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        OutlinedTextField(
                                            value = updateRepoInput,
                                            onValueChange = { updateRepoInput = it; updateStatusMsg = "" },
                                            label = { Text("Repositorio GitHub (usuario/repositorio)") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_github_repo_input")
                                        )
                                        OutlinedButton(
                                            enabled = !isUpdatingRelease,
                                            onClick = {
                                                val cleanRepo = AppUpdateChecker.normalizeGithubRepo(updateRepoInput)
                                                if (cleanRepo.isEmpty()) {
                                                    updateStatusMsg = "Ingresa un repositorio válido (ejemplo: tuusuario/mundo-curioso)."
                                                    return@OutlinedButton
                                                }
                                                isUpdatingRelease = true
                                                updateStatusMsg = "Consultando último Release en GitHub..."
                                                scope.launch {
                                                    val res = AppUpdateChecker.fetchLatestFromGithub(
                                                        rawRepo = cleanRepo,
                                                        currentCode = appUpdateState.installedVersionCode,
                                                        currentName = appUpdateState.installedVersionName
                                                    )
                                                    isUpdatingRelease = false
                                                    res.onSuccess { info ->
                                                        updateRepoInput = info.githubRepo
                                                        updateVersionNameInput = info.versionName
                                                        if (info.versionCode > 0) {
                                                            updateVersionCodeInput = info.versionCode.toString()
                                                        }
                                                        updateDownloadUrlInput = info.downloadUrl
                                                        updateNotesInput = info.releaseNotes
                                                        updateStatusMsg = "Release v${info.versionName} encontrado en GitHub. Presiona «Publicar» para enviarlo a todos los teléfonos."
                                                    }.onFailure { err ->
                                                        updateStatusMsg = err.localizedMessage ?: "No se pudo consultar GitHub."
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_fetch_github_release_button")
                                        ) {
                                            Text(if (isUpdatingRelease) "Consultando..." else "Detectar último Release en GitHub")
                                        }
                                        OutlinedTextField(
                                            value = updateVersionNameInput,
                                            onValueChange = { updateVersionNameInput = it },
                                            label = { Text("Versión disponible (ej. 1.3)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = updateVersionCodeInput,
                                            onValueChange = { updateVersionCodeInput = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Número de compilación (opcional)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = updateDownloadUrlInput,
                                            onValueChange = { updateDownloadUrlInput = it },
                                            label = { Text("Enlace HTTPS del APK o Release") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = updateNotesInput,
                                            onValueChange = { updateNotesInput = it },
                                            label = { Text("Novedades de la versión") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            enabled = !isUpdatingRelease,
                                            onClick = {
                                                isUpdatingRelease = true
                                                viewModel.publishAppUpdateToCloud(
                                                    rawRepo = updateRepoInput,
                                                    versionCode = updateVersionCodeInput.toIntOrNull() ?: 0,
                                                    versionName = updateVersionNameInput,
                                                    downloadUrl = updateDownloadUrlInput,
                                                    releaseNotes = updateNotesInput
                                                ) { _, msg ->
                                                    isUpdatingRelease = false
                                                    updateStatusMsg = msg
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_publish_update_button")
                                        ) {
                                            Text("Publicar actualización para todos los teléfonos")
                                        }
                                        if (updateStatusMsg.isNotBlank()) {
                                            Text(updateStatusMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }

                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_app_updates_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Actualizaciones desde GitHub y desde la App", style = MaterialTheme.typography.titleLarge)
                                        }
                                        Text(
                                            text = "Versión actual en este teléfono: v${appUpdateState.installedVersionName} (compilación ${appUpdateState.installedVersionCode}). Ingresa tu repositorio de GitHub (ejemplo: usuario/mundo-curioso) y publícalo para que todos los celulares reciban las actualizaciones.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        OutlinedTextField(
                                            value = updateRepoInput,
                                            onValueChange = { updateRepoInput = it; updateStatusMsg = "" },
                                            label = { Text("Repositorio GitHub (usuario/repositorio)") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_github_repo_input")
                                        )
                                        OutlinedButton(
                                            enabled = !isUpdatingRelease,
                                            onClick = {
                                                val cleanRepo = AppUpdateChecker.normalizeGithubRepo(updateRepoInput)
                                                if (cleanRepo.isEmpty()) {
                                                    updateStatusMsg = "Ingresa un repositorio válido (ejemplo: tuusuario/mundo-curioso)."
                                                    return@OutlinedButton
                                                }
                                                isUpdatingRelease = true
                                                updateStatusMsg = "Consultando último Release en GitHub..."
                                                scope.launch {
                                                    val res = AppUpdateChecker.fetchLatestFromGithub(
                                                        rawRepo = cleanRepo,
                                                        currentCode = appUpdateState.installedVersionCode,
                                                        currentName = appUpdateState.installedVersionName
                                                    )
                                                    isUpdatingRelease = false
                                                    res.onSuccess { info ->
                                                        updateRepoInput = info.githubRepo
                                                        updateVersionNameInput = info.versionName
                                                        if (info.versionCode > 0) {
                                                            updateVersionCodeInput = info.versionCode.toString()
                                                        }
                                                        updateDownloadUrlInput = info.downloadUrl
                                                        updateNotesInput = info.releaseNotes
                                                        updateStatusMsg = "Release v${info.versionName} encontrado en GitHub. Presiona «Publicar» para enviarlo a todos los teléfonos."
                                                    }.onFailure { err ->
                                                        updateStatusMsg = err.localizedMessage ?: "No se pudo consultar GitHub."
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_fetch_github_release_button")
                                        ) {
                                            Text(if (isUpdatingRelease) "Consultando..." else "Detectar último Release en GitHub")
                                        }
                                        OutlinedTextField(
                                            value = updateVersionNameInput,
                                            onValueChange = { updateVersionNameInput = it },
                                            label = { Text("Versión disponible (ej. 1.3)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = updateVersionCodeInput,
                                            onValueChange = { updateVersionCodeInput = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Número de compilación (opcional)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = updateDownloadUrlInput,
                                            onValueChange = { updateDownloadUrlInput = it },
                                            label = { Text("Enlace HTTPS del APK o Release") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = updateNotesInput,
                                            onValueChange = { updateNotesInput = it },
                                            label = { Text("Novedades de la versión") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            enabled = !isUpdatingRelease,
                                            onClick = {
                                                isUpdatingRelease = true
                                                viewModel.publishAppUpdateToCloud(
                                                    rawRepo = updateRepoInput,
                                                    versionCode = updateVersionCodeInput.toIntOrNull() ?: 0,
                                                    versionName = updateVersionNameInput,
                                                    downloadUrl = updateDownloadUrlInput,
                                                    releaseNotes = updateNotesInput
                                                ) { _, msg ->
                                                    isUpdatingRelease = false
                                                    updateStatusMsg = msg
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_publish_update_button")
                                        ) {
                                            Text("Publicar actualización para todos los teléfonos")
                                        }
                                        if (updateStatusMsg.isNotBlank()) {
                                            Text(updateStatusMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }

                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = EmeraldContainer,
                                        contentColor = Color(0xFF0F2F2C)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_live_student_reports_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Lo que hicieron las alumnas (automático en vivo)",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color(0xFF0F2F2C)
                                        )
                                        Text(
                                            text = "Se actualiza automáticamente cuando las alumnas estudian o inician sesión, sin que tengan que presionar Sincronizar.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF134E4A)
                                        )
                                        when (val rst = reportsState) {
                                            CloudUiState.Loading -> Text("Cargando actividad en vivo...", style = MaterialTheme.typography.bodyMedium)
                                            is CloudUiState.Error -> Text(rst.message, color = MaterialTheme.colorScheme.error)
                                            is CloudUiState.Success -> {
                                                if (rst.data.isEmpty()) {
                                                    Text(
                                                        "Aún no llegan reportes en la nube. En cuanto Esperanza o Juliet realicen un ejercicio o cuento, aparecerán aquí solos.",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = Color(0xFF0F2F2C)
                                                    )
                                                } else {
                                                    rst.data.forEach { rep ->
                                                        Card(shape = RoundedCornerShape(14.dp)) {
                                                            Column(
                                                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                val accountLabel = if (rep.accountUsername.isNotBlank()) {
                                                                    "@${rep.accountUsername}"
                                                                } else {
                                                                    "Cuenta Google"
                                                                }
                                                                Text(
                                                                    text = "${rep.childName} (${rep.studentProfileId}) • $accountLabel",
                                                                    style = MaterialTheme.typography.titleMedium
                                                                )
                                                                Text(
                                                                    text = "${rep.totalStars}★ • ${rep.attemptsCorrectCount}/${rep.attemptsTotalCount} aciertos • ${rep.storiesCompletedCount} cuentos • ${rep.writingEntriesCount} escritos • ${rep.totalMinutesLearned} min",
                                                                    style = MaterialTheme.typography.bodySmall
                                                                )
                                                                Text(
                                                                    text = "Última acción (${rep.syncedAtLabel}): ${rep.lastActivitySummary}",
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    color = MaterialTheme.colorScheme.primary
                                                                )
                                                                if (rep.subjectBreakdown.isNotBlank()) {
                                                                    Text("Materias: ${rep.subjectBreakdown}", style = MaterialTheme.typography.bodySmall)
                                                                }
                                                                if (rep.recentActivities.isNotEmpty()) {
                                                                    rep.recentActivities.take(6).forEach { act ->
                                                                        Text("• $act", style = MaterialTheme.typography.bodySmall)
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

                                Text("Directorio en Firestore", style = MaterialTheme.typography.titleLarge)
                                when (val st = accountsState) {
                                    CloudUiState.Loading -> Text("Cargando cuentas...", style = MaterialTheme.typography.bodyMedium)
                                    is CloudUiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error)
                                    is CloudUiState.Success -> {
                                        if (st.data.isEmpty()) {
                                            Text("Aún no hay cuentas registradas en Firestore.", style = MaterialTheme.typography.bodyMedium)
                                        } else {
                                            st.data.forEach { acc ->
                                                Card(shape = RoundedCornerShape(16.dp)) {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(acc.displayName, style = MaterialTheme.typography.titleMedium)
                                                        Text("${acc.identifier} (${acc.identifierType}) • ${acc.role} • ${acc.status}", style = MaterialTheme.typography.bodySmall)
                                                        val nextStatus = if (acc.status == "SUSPENDIDA") "ACTIVA" else "SUSPENDIDA"
                                                        FlowRow(
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            OutlinedButton(onClick = { cloudViewModel.updateManagedAccountStatus(acc, nextStatus) }) {
                                                                Text(if (acc.status == "SUSPENDIDA") "Reactivar" else "Suspender")
                                                            }
                                                            if (acc.role != UserRole.PRINCIPAL_ADMIN.id) {
                                                                OutlinedButton(onClick = { deleteTargetManaged = acc }) {
                                                                    Icon(
                                                                        Icons.Filled.Delete,
                                                                        contentDescription = null,
                                                                        tint = MaterialTheme.colorScheme.error,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(4.dp))
                                                                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Auditoría administrativa", style = MaterialTheme.typography.titleLarge)
                                }
                                when (val lst = logsState) {
                                    CloudUiState.Loading -> Text("Cargando auditoría...", style = MaterialTheme.typography.bodyMedium)
                                    is CloudUiState.Error -> Text(lst.message, color = MaterialTheme.colorScheme.error)
                                    is CloudUiState.Success -> {
                                        if (lst.data.isEmpty()) {
                                            Text("Sin eventos recientes.", style = MaterialTheme.typography.bodyMedium)
                                        } else {
                                            lst.data.take(10).forEach { log ->
                                                Card(shape = RoundedCornerShape(14.dp)) {
                                                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                                        Text("${log.action} → ${log.target}", style = MaterialTheme.typography.labelLarge)
                                                        Text("Por: ${log.actorEmail}", style = MaterialTheme.typography.bodySmall)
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
                    Text("Jerarquía de roles y separación de privacidad", style = MaterialTheme.typography.headlineSmall)
                }

                items(UserRole.entries) { role ->
                    Card(shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VioletContainer,
                                    contentColor = Color(0xFF1E1B2E)
                                ) {
                                    Text(
                                        text = role.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF1E1B2E),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(role.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    resetTargetAccount?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!isProvisioning) resetTargetAccount = null },
            title = { Text("Restablecer contraseña") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Asigna una nueva contraseña para ${target.displayName} (@${target.username}). Si la cuenta estaba suspendida o bloqueada, quedará activa de inmediato.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = resetPasswordInput,
                        onValueChange = { resetPasswordInput = it; resetErrorMsg = "" },
                        label = { Text("Nueva contraseña (mín. 6 caracteres)") },
                        singleLine = true,
                        visualTransformation = if (resetPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { resetPasswordVisible = !resetPasswordVisible }) {
                                Icon(
                                    imageVector = if (resetPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Ver u ocultar contraseña"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reset_password_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { resetRequireChange = !resetRequireChange }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = resetRequireChange,
                            onCheckedChange = { resetRequireChange = it }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pedir cambiarla al iniciar sesión", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (resetErrorMsg.isNotBlank()) {
                        Text(resetErrorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isProvisioning,
                    onClick = {
                        if (resetPasswordInput.length < 6 || resetPasswordInput.isBlank()) {
                            resetErrorMsg = "La contraseña debe tener al menos 6 caracteres."
                            return@Button
                        }
                        val passToSet = resetPasswordInput
                        val requireChange = resetRequireChange
                        isProvisioning = true
                        if (isGoogleAdmin && cloudViewModel != null) {
                            viewModel.resetPasswordAsPrincipalAdminLocal(
                                username = target.username,
                                newPassword = passToSet,
                                requireChangeOnNextLogin = requireChange
                            ) { res ->
                                res.onSuccess { bundle ->
                                    cloudViewModel.resetProvisionedPassword(bundle) { msg ->
                                        isProvisioning = false
                                        usernameSuccessMsg = msg
                                        resetTargetAccount = null
                                    }
                                }.onFailure { err ->
                                    isProvisioning = false
                                    resetErrorMsg = err.message ?: "No se pudo restablecer la contraseña."
                                }
                            }
                        } else if (isUsernameAdmin && activeUsernameSession != null) {
                            viewModel.resetPasswordAsDelegatedAdmin(
                                actorSession = activeUsernameSession!!,
                                targetUsername = target.username,
                                newPassword = passToSet,
                                requireChangeOnNextLogin = requireChange
                            ) { ok, msg ->
                                isProvisioning = false
                                if (ok) {
                                    delegatedMgmtMsg = msg
                                    resetTargetAccount = null
                                } else {
                                    resetErrorMsg = msg
                                }
                            }
                        } else {
                            isProvisioning = false
                            resetErrorMsg = "Inicia sesión como administrador para restablecer la contraseña."
                        }
                    },
                    modifier = Modifier.testTag("admin_reset_password_confirm_button")
                ) {
                    Text(if (isProvisioning) "Guardando..." else "Guardar nueva clave")
                }
            },
            dismissButton = {
                TextButton(enabled = !isProvisioning, onClick = { resetTargetAccount = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    deleteTargetAccount?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!isProvisioning) deleteTargetAccount = null },
            title = { Text("Eliminar usuario") },
            text = {
                Text(
                    "¿Seguro que deseas eliminar la cuenta @${target.username} (${target.displayName})? Ya no podrá iniciar sesión en ningún dispositivo.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    enabled = !isProvisioning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = {
                        isProvisioning = true
                        if (isGoogleAdmin && cloudViewModel != null) {
                            viewModel.deleteLocalUsernameAccount(target.username)
                            cloudViewModel.deleteProvisionedUser(target.username) { msg ->
                                isProvisioning = false
                                usernameSuccessMsg = msg
                                deleteTargetAccount = null
                            }
                        } else if (isUsernameAdmin && activeUsernameSession != null) {
                            viewModel.deleteAsDelegatedAdmin(
                                actorSession = activeUsernameSession!!,
                                targetUsername = target.username
                            ) { _, msg ->
                                isProvisioning = false
                                delegatedMgmtMsg = msg
                                deleteTargetAccount = null
                            }
                        } else {
                            isProvisioning = false
                            deleteTargetAccount = null
                        }
                    },
                    modifier = Modifier.testTag("admin_delete_user_confirm_button")
                ) {
                    Text(if (isProvisioning) "Eliminando..." else "Eliminar usuario")
                }
            },
            dismissButton = {
                TextButton(enabled = !isProvisioning, onClick = { deleteTargetAccount = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    deleteTargetManaged?.let { managed ->
        AlertDialog(
            onDismissRequest = { deleteTargetManaged = null },
            title = { Text("Eliminar cuenta del directorio") },
            text = {
                Text(
                    "¿Eliminar ${managed.identifier} (${managed.role}) de Firestore? Si tiene credenciales de usuario, también se borrarán.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = {
                        if (managed.identifierType == "USERNAME") {
                            viewModel.deleteLocalUsernameAccount(managed.identifier)
                        }
                        cloudViewModel?.deleteManagedAccount(managed)
                        deleteTargetManaged = null
                    },
                    modifier = Modifier.testTag("admin_delete_managed_confirm_button")
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetManaged = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

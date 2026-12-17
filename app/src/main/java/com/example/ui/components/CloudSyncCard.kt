package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.example.ui.icons.automirrored.Logout
import com.example.ui.icons.filled.CloudDone
import com.example.ui.icons.filled.CloudUpload
import com.example.ui.icons.filled.Link
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ActiveUsernameSession
import com.example.data.remote.CloudUiState
import com.example.data.remote.GoogleSignInButton
import com.example.data.remote.signOutFromGoogle
import com.example.ui.CloudSyncViewModel
import com.example.ui.MundoCuriosoUiState
import com.example.ui.theme.TurquoiseContainer
import com.example.ui.theme.VioletContainer
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudSyncSectionCard(
    uiState: MundoCuriosoUiState,
    currentFirebaseUser: FirebaseUser?,
    cloudViewModel: CloudSyncViewModel?,
    activeUsernameSession: ActiveUsernameSession? = null,
    onSyncError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var authError by remember { mutableStateOf("") }
    var roleMode by remember { mutableStateOf("ALUMNA") } // "ALUMNA" o "MAMA"
    var inviteCodeInput by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = TurquoiseContainer,
            contentColor = Color(0xFF0F2F2C)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CloudDone,
                    contentDescription = null,
                    tint = Color(0xFF0F524C)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Respaldo y sincronización familiar (Firebase)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF0F2F2C)
                )
            }

            if (currentFirebaseUser == null || cloudViewModel == null) {
                Text(
                    text = "Modo local activo en este teléfono. Esperanza puede aprender sin cuenta. " +
                        "Si desean respaldo en Cloud Firestore o vincular el teléfono de Mamá, inicien sesión con Google.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF134E4A)
                )
                GoogleSignInButton(
                    label = "Iniciar sesión con Google",
                    onAuthSuccess = { authError = "" },
                    onAuthError = { msg ->
                        authError = msg
                        onSyncError(msg)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (authError.isNotBlank()) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF881337)
                    )
                }
            } else {
                val isBusy by cloudViewModel.isBusy.collectAsStateWithLifecycle()
                val statusBanner by cloudViewModel.statusBanner.collectAsStateWithLifecycle()
                val linkedChildrenState by cloudViewModel.linkedChildrenState.collectAsStateWithLifecycle()
                val momInvitesState by cloudViewModel.momInvitesState.collectAsStateWithLifecycle()
                val ownChildState by cloudViewModel.ownChildProfileState.collectAsStateWithLifecycle()
                val liveReportsState by cloudViewModel.studentActivityReportsState.collectAsStateWithLifecycle()
                val isApprovedTutor by cloudViewModel.isApprovedTutorState.collectAsStateWithLifecycle()
                val isAdmin by cloudViewModel.isAdminState.collectAsStateWithLifecycle()

                Text(
                    text = "Conectado como: ${currentFirebaseUser.displayName ?: "Cuenta Google"} (${currentFirebaseUser.email ?: "sin correo"})",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0F2F2C)
                )
                Text(
                    text = "Sincronización automática activa: lo que hagan Esperanza y Juliet se guarda solo para Administrador y Tutor sin tener que sincronizar manualmente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF134E4A)
                )
                if (isApprovedTutor || isAdmin) {
                    val liveReports = (liveReportsState as? CloudUiState.Success)?.data.orEmpty()
                    Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.78f)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isAdmin) "Tutor/Admin: actividad en vivo (${liveReports.size})" else "Tutor autorizado: actividad en vivo (${liveReports.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF0F2F2C)
                            )
                            if (liveReports.isEmpty()) {
                                Text(
                                    text = "Cuando la alumna practique o abra su sesión, verás aquí su actividad automáticamente.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF134E4A)
                                )
                            } else {
                                liveReports.take(4).forEach { rep ->
                                    Text(
                                        text = "• ${rep.childName} (${if (rep.accountUsername.isNotBlank()) "@${rep.accountUsername}" else "Google"}): ${rep.totalStars}★ • ${rep.lastActivitySummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF134E4A)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { cloudViewModel.syncLocalProgress(uiState, activeUsernameSession) },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_progress_button")
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sincronizar respaldo de ${uiState.preferences.childName} ahora")
                }

                when (val own = ownChildState) {
                    is CloudUiState.Success -> {
                        val doc = own.data
                        if (doc != null) {
                            Text(
                                text = "Último respaldo en la nube: ${doc.totalStars} estrellas • ${doc.storiesCompletedCount} cuentos • ${doc.totalMinutesLearned} min" +
                                    if (!doc.linkedMomUid.isNullOrBlank()) " • Mamá vinculada" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF134E4A)
                            )
                        }
                    }
                    is CloudUiState.Error -> {
                        Text(own.message, style = MaterialTheme.typography.labelMedium, color = Color(0xFF881337))
                    }
                    CloudUiState.Loading -> Unit
                }

                Text(
                    text = "Vincular dos teléfonos (opcional):",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0F2F2C)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = roleMode == "ALUMNA",
                        onClick = { roleMode = "ALUMNA" },
                        label = { Text("Teléfono de Esperanza") }
                    )
                    FilterChip(
                        selected = roleMode == "MAMA",
                        onClick = { roleMode = "MAMA" },
                        label = { Text("Teléfono de Mamá") }
                    )
                }

                if (roleMode == "ALUMNA") {
                    OutlinedTextField(
                        value = inviteCodeInput,
                        onValueChange = { inviteCodeInput = it.uppercase() },
                        label = { Text("Código familiar de Mamá (ej. MAMA-123456)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        enabled = inviteCodeInput.isNotBlank() && !isBusy,
                        onClick = { cloudViewModel.claimFamilyInvite(inviteCodeInput, uiState) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = Color(0xFF0F2F2C))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Vincular este teléfono con Mamá", color = Color(0xFF0F2F2C))
                    }
                } else {
                    OutlinedButton(
                        enabled = !isBusy,
                        onClick = {
                            cloudViewModel.createFamilyInvite(currentFirebaseUser.displayName ?: "Mamá")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = Color(0xFF0F2F2C))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generar código para el teléfono de Esperanza", color = Color(0xFF0F2F2C))
                    }

                    if (momInvitesState is CloudUiState.Success) {
                        val activeCodes = (momInvitesState as CloudUiState.Success).data.filter { it.status == "ACTIVO" }
                        if (activeCodes.isNotEmpty()) {
                            Surface(shape = RoundedCornerShape(12.dp), color = VioletContainer) {
                                Text(
                                    text = "Códigos activos: ${activeCodes.joinToString(", ") { it.id }}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF1E1B2E),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    if (linkedChildrenState is CloudUiState.Success) {
                        val kids = (linkedChildrenState as CloudUiState.Success).data
                        if (kids.isEmpty()) {
                            Text(
                                text = "Aún no hay perfiles vinculados a esta cuenta de Mamá.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF134E4A)
                            )
                        } else {
                            kids.forEach { kid ->
                                Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.72f)) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${kid.childName} • ${kid.totalStars} estrellas", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F2F2C))
                                        Text("${kid.storiesCompletedCount} cuentos • ${kid.badgesUnlockedCount} medallas • ${kid.totalMinutesLearned} min", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF134E4A))
                                        if (kid.subjectBreakdown.isNotBlank()) {
                                            Text(kid.subjectBreakdown, style = MaterialTheme.typography.labelMedium, color = Color(0xFF134E4A))
                                        }
                                        if (kid.reinforcementTopics.isNotEmpty()) {
                                            Text("Reforzar: ${kid.reinforcementTopics.joinToString(", ")}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF7C2D12))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!statusBanner.isNullOrBlank()) {
                    Text(
                        text = statusBanner!!,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF0F2F2C)
                    )
                }

                Text(
                    text = "Nota: Firebase Auth y Cloud Firestore están activos. Los avisos push automáticos (FCM) entre teléfonos requieren configurar Firebase Cloud Messaging y desplegar backend/functions/index.js en Firebase Console.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF134E4A)
                )

                OutlinedButton(
                    onClick = {
                        signOutFromGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onBeforeSignOut = { cloudViewModel.clearStatusBanner() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("google_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFF0F2F2C))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cerrar sesión de Google", color = Color(0xFF0F2F2C))
                }
            }
        }
    }
}

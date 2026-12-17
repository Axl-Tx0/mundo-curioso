package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import com.example.ui.icons.automirrored.Login
import com.example.ui.icons.filled.AdminPanelSettings
import com.example.ui.icons.filled.AutoStories
import com.example.ui.icons.filled.CalendarMonth
import com.example.ui.icons.filled.Extension
import com.example.ui.icons.filled.FamilyRestroom
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.PreferencesStore
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.authStateFlow
import com.example.notifications.NotificationScheduler
import com.example.ui.CloudSyncViewModel
import com.example.ui.MundoCuriosoUiState
import com.example.ui.MundoCuriosoViewModel
import com.example.ui.components.MundoTopBar
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ChallengesAndCalendarScreen
import com.example.ui.screens.ChildMomActivitiesScreen
import com.example.ui.screens.DailyExamScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FamilyAndSettingsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MathScreen
import com.example.ui.screens.MomPanelScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReadingScreen
import com.example.ui.screens.ReinforcementScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.UsernameLoginScreen
import com.example.ui.screens.WritingScreen
import com.example.ui.theme.MundoCuriosoTheme
import com.example.ui.theme.VioletContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class TopTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val PrimaryTabs = listOf(
    TopTabItem("inicio", "Inicio", Icons.Filled.Home),
    TopTabItem("cuentos", "Cuentos", Icons.Filled.AutoStories),
    TopTabItem("juegos", "Juegos", Icons.Filled.Extension),
    TopTabItem("retos", "Retos", Icons.Filled.CalendarMonth),
    TopTabItem("familia", "Familia", Icons.Filled.FamilyRestroom)
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = intent?.getStringExtra(NotificationScheduler.EXTRA_ROUTE)

        setContent {
            val viewModel: MundoCuriosoViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val momUnlocked by viewModel.momUnlocked.collectAsStateWithLifecycle()

            val context = LocalContext.current
            val credentialManager = remember(context) {
                runCatching { CredentialManager.create(context) }.getOrNull()
            }
            val currentUser by Firebase.auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {},
                    onUnauthenticated = {},
                    scope = this
                )
            }

            MundoCuriosoTheme(
                darkTheme = uiState.preferences.isDarkTheme,
                textScale = uiState.preferences.textScale
            ) {
                val user = currentUser
                if (user == null) {
                    // Local-first mode: zero Firestore queries or listeners instantiated when signed out
                    MundoCuriosoAppShell(
                        initialRoute = initialRoute,
                        uiState = uiState,
                        momUnlocked = momUnlocked,
                        viewModel = viewModel,
                        currentFirebaseUser = null,
                        cloudViewModel = null
                    )
                } else {
                    val uid = user.uid
                    key(uid) {
                        val cloudViewModel: CloudSyncViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val databaseId = app.getString(R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(databaseId)
                                    CloudSyncViewModel(
                                        repo = CloudSyncRepository(db),
                                        currentUserId = uid,
                                        currentEmail = user.email,
                                        isEmailVerified = user.isEmailVerified
                                    )
                                }
                            }
                        )
                        MundoCuriosoAppShell(
                            initialRoute = initialRoute,
                            uiState = uiState,
                            momUnlocked = momUnlocked,
                            viewModel = viewModel,
                            currentFirebaseUser = user,
                            cloudViewModel = cloudViewModel
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
fun MundoCuriosoAppShell(
    initialRoute: String?,
    uiState: MundoCuriosoUiState,
    momUnlocked: Boolean,
    viewModel: MundoCuriosoViewModel,
    currentFirebaseUser: FirebaseUser? = null,
    cloudViewModel: CloudSyncViewModel? = null
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "inicio"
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
    val guideAccountKey = PreferencesStore.buildGuideAccountKey(
        firebaseEmail = currentFirebaseUser?.email,
        username = activeUsernameSession?.username
    )
    val isPreviewMode = activeUsernameSession == null && !isGooglePrincipalAdmin
    val canAccessFamilyAdultPanels = !isPreviewMode || isApprovedTutor

    LaunchedEffect(initialRoute) {
        if (!initialRoute.isNullOrBlank() && initialRoute != "inicio") {
            navController.navigate(initialRoute) {
                launchSingleTop = true
            }
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            if (route in PrimaryTabs.map { it.route }) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                restoreState = true
            }
            launchSingleTop = true
        }
    }

    val isTopLevel = currentRoute in PrimaryTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar {
                        PrimaryTabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateTo(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("bottom_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useRail) {
                    NavigationRail {
                        PrimaryTabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateTo(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "inicio",
                    modifier = Modifier.weight(1f)
                ) {
                    composable("inicio") {
                        HomeScreen(
                            uiState = uiState,
                            onNavigate = { navigateTo(it) },
                            activeUsernameSession = activeUsernameSession,
                            isGooglePrincipalAdmin = isGooglePrincipalAdmin,
                            adminEmail = currentFirebaseUser?.email,
                            guideAccountKey = guideAccountKey,
                            appUpdateState = appUpdateState,
                            onMarkGuideCompleted = { key -> viewModel.markGuideCompleted(key) },
                            onOpenUsernameLogin = { navigateTo("login_usuario") },
                            onSwitchProfile = { viewModel.switchProfile(it) }
                        )
                    }
                    composable("matematicas") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Matemáticas",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            MathScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("lectura") {
                        ReadingScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            initialTab = 0,
                            isPreviewMode = isPreviewMode,
                            onOpenLogin = { navigateTo("login_usuario") },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("aprender_leer") {
                        ReadingScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            initialTab = 0,
                            isPreviewMode = isPreviewMode,
                            onOpenLogin = { navigateTo("login_usuario") },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("escritura") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Escritura",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            WritingScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("cuentos") {
                        StoriesScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = null,
                            isPreviewMode = isPreviewMode,
                            onOpenLogin = { navigateTo("login_usuario") }
                        )
                    }
                    composable("juegos") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Juegos",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = null
                            )
                        } else {
                            GamesScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = null
                            )
                        }
                    }
                    composable("descubre") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Descubre",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            DiscoverScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("progreso") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Mi progreso",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            ProgressScreen(
                                uiState = uiState,
                                onOpenReinforcement = { navigateTo("refuerzo") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("retos") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Retos y calendario",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = null
                            )
                        } else {
                            ChallengesAndCalendarScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigate = { navigateTo(it) },
                                onBack = null
                            )
                        }
                    }
                    composable("refuerzo") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Para practicar",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            ReinforcementScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("examen_diario") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Examen diario",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            DailyExamScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("actividades_mama") {
                        if (isPreviewMode) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Actividades de Mamá",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            ChildMomActivitiesScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("familia") {
                        FamilyAndSettingsScreen(
                            uiState = uiState,
                            momUnlocked = momUnlocked,
                            viewModel = viewModel,
                            currentFirebaseUser = currentFirebaseUser,
                            cloudViewModel = cloudViewModel,
                            onOpenMomPanel = { navigateTo("panel_mama") },
                            onOpenAdmin = { navigateTo("administracion") },
                            onOpenUsernameLogin = { navigateTo("login_usuario") },
                            onBack = null
                        )
                    }
                    composable("panel_mama") {
                        if (!canAccessFamilyAdultPanels) {
                            PreviewRestrictedScreen(
                                sectionTitle = "Panel para Mamá",
                                stars = uiState.totalStars,
                                onOpenLogin = { navigateTo("login_usuario") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onGoHome = { navigateTo("inicio") },
                                onBack = { navController.popBackStack() }
                            )
                        } else if (momUnlocked) {
                            MomPanelScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                cloudViewModel = cloudViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            FamilyAndSettingsScreen(
                                uiState = uiState,
                                momUnlocked = false,
                                viewModel = viewModel,
                                currentFirebaseUser = currentFirebaseUser,
                                cloudViewModel = cloudViewModel,
                                onOpenMomPanel = { navigateTo("panel_mama") },
                                onOpenAdmin = { navigateTo("administracion") },
                                onOpenUsernameLogin = { navigateTo("login_usuario") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("administracion") {
                        AdminScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            currentFirebaseUser = currentFirebaseUser,
                            cloudViewModel = cloudViewModel,
                            onOpenUsernameLogin = { navigateTo("login_usuario") },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("login_usuario") {
                        UsernameLoginScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            isGooglePrincipalAdmin = isGooglePrincipalAdmin,
                            currentAdminEmail = currentFirebaseUser?.email,
                            onOpenAdmin = { navigateTo("administracion") },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewRestrictedScreen(
    sectionTitle: String,
    stars: Int,
    onOpenLogin: () -> Unit,
    onOpenAdmin: () -> Unit,
    onGoHome: () -> Unit,
    onBack: (() -> Unit)?
) {
    Scaffold(
        topBar = {
            MundoTopBar(
                title = sectionTitle,
                stars = stars,
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = VioletContainer),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("preview_restricted_card")
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Sección bloqueada en vista previa",
                        tint = Color(0xFF3B2870),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Modo Vista Previa",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF1E1B2E)
                    )
                    Text(
                        text = "«$sectionTitle» está disponible al iniciar sesión con tu usuario y contraseña. Sin iniciar sesión solo puedes usar la vista previa de vocales, la letra P y 2 cuentos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF3B2870)
                    )
                    Button(
                        onClick = onOpenLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("preview_gate_login_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Iniciar sesión con usuario y contraseña")
                    }
                    OutlinedButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ir a Administración (crear usuarios)")
                    }
                    TextButton(onClick = onGoHome) {
                        Text("Volver al inicio (Vista Previa)", color = Color(0xFF3B2870))
                    }
                }
            }
        }
    }
}

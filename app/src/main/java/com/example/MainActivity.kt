package com.example

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import android.widget.Toast
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.requestAccountEmailUpdate
import com.example.auth.signOut
import com.example.core.NotificationHelper
import com.example.core.configureAppCheck
import com.example.data.AfricanForensicCatalog
import com.example.data.ForensicRepository
import com.example.data.PolicyPreferences
import com.example.forensic.ForensicAiEngine
import com.example.forensic.VoiceResultSpeaker
import com.example.model.AppLanguage
import com.example.ui.components.CharlyzonShieldBadge
import com.example.ui.components.ForensicLabBackground
import com.example.ui.screens.ForensicLabScreen
import com.example.ui.screens.HelperChatSheet
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OfflineChecklistScreen
import com.example.ui.screens.PolicyConsentScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ScamDatabaseScreen
import com.example.ui.screens.ScanLabScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.screens.WhatsAppAndSettingsScreen
import com.example.ui.theme.CharlyzonTheme
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.LabNavySurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CharlyzonViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private object NavRoutes {
    const val SCAN = "scan_lab"
    const val SCAM_DB = "scam_database"
    const val OFFLINE = "offline_checklist"
    const val HISTORY = "scan_history"
    const val BOT_HUB = "whatsapp_bot_hub"
    const val PRIVACY_POLICY = "privacy_policy"
    const val FORENSIC_LAB = "forensic_lab"
}

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val NAV_TABS = listOf(
    NavTab(NavRoutes.SCAN, "Detector", Icons.Default.Shield, "nav_tab_scan"),
    NavTab(NavRoutes.SCAM_DB, "Scam DB", Icons.Default.Public, "nav_tab_scam_db"),
    NavTab(NavRoutes.OFFLINE, "Offline 36", Icons.Default.CloudOff, "nav_tab_offline"),
    NavTab(NavRoutes.HISTORY, "History", Icons.Default.History, "nav_tab_history"),
    NavTab(NavRoutes.BOT_HUB, "Bot & Pro", Icons.Default.SmartToy, "nav_tab_bot")
)

class MainActivity : ComponentActivity() {
    private var latestIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure App Check with launch intent BEFORE setContent, ViewModels, or Firebase ops
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        latestIntent = intent

        setContent {
            CharlyzonTheme {
                CharlyzonEntryGate(
                    pendingShareIntent = latestIntent,
                    onShareIntentConsumed = { latestIntent = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        latestIntent = intent
    }
}

@Composable
private fun CharlyzonEntryGate(
    pendingShareIntent: Intent?,
    onShareIntentConsumed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val consentState by remember(context) {
        PolicyPreferences.observeConsentState(context)
    }.collectAsStateWithLifecycle(initialValue = null)

    when (val current = consentState) {
        null -> {
            ForensicLabBackground {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CharlyzonShieldBadge(size = 92.dp)
                }
            }
        }

        else -> {
            if (!current.policyAccepted) {
                PolicyConsentScreen(
                    selectedLanguage = current.preferredLanguage,
                    onSelectLanguage = { lang ->
                        scope.launch { PolicyPreferences.saveLanguage(context, lang) }
                    },
                    onAcceptAndContinue = {
                        scope.launch {
                            PolicyPreferences.acceptPolicy(context, current.preferredLanguage)
                        }
                    }
                )
            } else if (!current.tutorialSeen) {
                TutorialScreen(
                    selectedLanguage = current.preferredLanguage,
                    onSkip = {
                        scope.launch { PolicyPreferences.markTutorialSeen(context) }
                    },
                    onGotIt = {
                        scope.launch { PolicyPreferences.markTutorialSeen(context) }
                    }
                )
            } else {
                CharlyzonAppRoot(
                    initialLanguage = current.preferredLanguage,
                    mediaAccessGranted = current.mediaAccessGranted,
                    selectedPaymentMode = current.preferredPaymentMode,
                    isProUnlocked = current.proUnlocked,
                    pendingPayoneerCheckout = current.pendingPayoneerCheckout,
                    scanSoundEnabled = current.scanSoundEnabled,
                    saveHistoryEnabled = current.saveHistoryEnabled,
                    freeChecksUsedToday = current.freeChecksUsedToday,
                    dailyCaseSolvedToday = current.dailyCaseSolvedToday,
                    dailyCaseStreak = current.dailyCaseStreak,
                    pendingShareIntent = pendingShareIntent,
                    onShareIntentConsumed = onShareIntentConsumed
                )
            }
        }
    }
}

@Composable
private fun CharlyzonAppRoot(
    initialLanguage: AppLanguage,
    mediaAccessGranted: Boolean,
    selectedPaymentMode: com.example.model.PaymentMode,
    isProUnlocked: Boolean,
    pendingPayoneerCheckout: Boolean,
    scanSoundEnabled: Boolean,
    saveHistoryEnabled: Boolean,
    freeChecksUsedToday: Int,
    dailyCaseSolvedToday: Boolean,
    dailyCaseStreak: Int,
    pendingShareIntent: Intent?,
    onShareIntentConsumed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val uid = currentUser?.uid
    val userEmail = currentUser?.email
    val displayName = currentUser?.displayName ?: userEmail ?: "Charlyzon User"

    key(uid ?: "guest") {
        CharlyzonShell(
            currentUserId = uid,
            currentUserEmail = userEmail,
            initialDisplayName = displayName,
            initialLanguage = initialLanguage,
            mediaAccessGranted = mediaAccessGranted,
            selectedPaymentMode = selectedPaymentMode,
            isProUnlocked = isProUnlocked,
            pendingPayoneerCheckout = pendingPayoneerCheckout,
            scanSoundEnabled = scanSoundEnabled,
            saveHistoryEnabled = saveHistoryEnabled,
            freeChecksUsedToday = freeChecksUsedToday,
            dailyCaseSolvedToday = dailyCaseSolvedToday,
            dailyCaseStreak = dailyCaseStreak,
            pendingShareIntent = pendingShareIntent,
            onShareIntentConsumed = onShareIntentConsumed
        )
    }
}

@Composable
private fun CharlyzonShell(
    currentUserId: String?,
    currentUserEmail: String?,
    initialDisplayName: String,
    initialLanguage: AppLanguage,
    mediaAccessGranted: Boolean,
    selectedPaymentMode: com.example.model.PaymentMode,
    isProUnlocked: Boolean,
    pendingPayoneerCheckout: Boolean,
    scanSoundEnabled: Boolean,
    saveHistoryEnabled: Boolean,
    freeChecksUsedToday: Int,
    dailyCaseSolvedToday: Boolean,
    dailyCaseStreak: Int,
    pendingShareIntent: Intent?,
    onShareIntentConsumed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val vmKey = currentUserId ?: "guest"

    val viewModel: CharlyzonViewModel = viewModel(
        key = vmKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CharlyzonViewModel(
                    context = app,
                    repository = ForensicRepository(db),
                    aiEngine = ForensicAiEngine(),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialLanguage = initialLanguage,
                    initialSaveHistoryEnabled = saveHistoryEnabled,
                    initialFreeChecksUsed = freeChecksUsedToday
                )
            }
        }
    )

    val speaker = remember(context) { VoiceResultSpeaker(context) }
    DisposableEffect(speaker) {
        onDispose { speaker.shutdown() }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        NotificationHelper.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedRegion by viewModel.selectedRegion.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val pendingOfflineSyncCount by viewModel.pendingOfflineSyncCount.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val historyState by viewModel.scanHistoryState.collectAsStateWithLifecycle()
    val communityWarningsState by viewModel.communityWarningsState.collectAsStateWithLifecycle()
    val humanReviewsState by viewModel.humanReviewsState.collectAsStateWithLifecycle()
    val botReplyState by viewModel.botReplyState.collectAsStateWithLifecycle()
    val helperChatMessages by viewModel.helperChatMessages.collectAsStateWithLifecycle()
    val isHelperChatStreaming by viewModel.isHelperChatStreaming.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isSpeaking by speaker.isSpeaking.collectAsStateWithLifecycle()
    val remainingFreeChecks by viewModel.remainingFreeChecks.collectAsStateWithLifecycle()
    val showProBar by viewModel.showProBar.collectAsStateWithLifecycle()
    var showHelperChat by remember { mutableStateOf(false) }
    var showProWelcomeDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isProUnlocked) {
        viewModel.setProUnlocked(isProUnlocked)
    }

    LaunchedEffect(saveHistoryEnabled) {
        viewModel.syncSaveHistoryPreference(saveHistoryEnabled)
    }

    LaunchedEffect(freeChecksUsedToday) {
        viewModel.syncLocalFreeChecksUsed(freeChecksUsedToday)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoutes.SCAN

    LaunchedEffect(pendingShareIntent) {
        val incoming = pendingShareIntent ?: return@LaunchedEffect
        val dataUri = incoming.data
        when {
            incoming.action == Intent.ACTION_SEND -> {
                navController.navigate(NavRoutes.SCAN) {
                    launchSingleTop = true
                    popUpTo(NavRoutes.SCAN) { inclusive = false }
                }
                viewModel.handleIncomingShareIntent(context, incoming)
                onShareIntentConsumed()
            }
            incoming.action == Intent.ACTION_VIEW &&
                dataUri != null &&
                dataUri.scheme == AfricanForensicCatalog.PAYONEER_RETURN_SCHEME &&
                dataUri.host == AfricanForensicCatalog.PAYONEER_RETURN_HOST &&
                dataUri.path?.startsWith("/payoneer") == true -> {
                val statusParam = dataUri.getQueryParameter("status")?.lowercase()
                val isSuccess = (dataUri.path == AfricanForensicCatalog.PAYONEER_RETURN_SUCCESS_PATH || statusParam == "success") &&
                    statusParam != "failed" && statusParam != "cancelled" && statusParam != "canceled"
                if (isSuccess && pendingPayoneerCheckout) {
                    PolicyPreferences.unlockProAccess(context)
                    viewModel.setProUnlocked(true)
                    showProWelcomeDialog = true
                    Toast.makeText(context, "Payment Successful! Welcome to PRO!", Toast.LENGTH_LONG).show()
                    navController.navigate(NavRoutes.SCAN) {
                        launchSingleTop = true
                        popUpTo(NavRoutes.SCAN) { inclusive = false }
                    }
                } else if (!isSuccess) {
                    PolicyPreferences.setPendingPayoneerCheckout(context, false)
                    snackbarHostState.showSnackbar("Payoneer payment was cancelled. No charge was made.")
                } else {
                    snackbarHostState.showSnackbar("Start checkout from 'Pay with Payoneer' in Bot & Pro first.")
                }
                onShareIntentConsumed()
            }
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true
            popUpTo(NavRoutes.SCAN) { saveState = true }
        }
    }

    val triggerGoogleSignIn: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { },
            onAuthError = { msg ->
                scope.launchSignInError(snackbarHostState, msg)
            },
            scope = scope
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = DeepSpaceNavy,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = LabNavySurface,
                        tonalElevation = 8.dp
                    ) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = DeepCyanContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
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
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = LabNavySurface
                    ) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonGreen,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = DeepCyanContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = NavRoutes.SCAN
                    ) {
                        composable(NavRoutes.SCAN) {
                            ScanLabScreen(
                                userProfile = userProfile,
                                isSignedIn = viewModel.isSignedIn,
                                selectedLanguage = selectedLanguage,
                                selectedRegion = selectedRegion,
                                scanState = scanState,
                                isSpeaking = isSpeaking,
                                remainingFreeChecks = remainingFreeChecks,
                                mediaAccessGranted = mediaAccessGranted,
                                isOnline = isOnline,
                                pendingOfflineSyncCount = pendingOfflineSyncCount,
                                selectedPaymentMode = selectedPaymentMode,
                                isProUnlocked = isProUnlocked,
                                onSelectLanguage = { lang ->
                                    viewModel.setLanguage(lang)
                                    scope.launch { PolicyPreferences.saveLanguage(context, lang) }
                                },
                                onPickMediaUri = { uri, type ->
                                    viewModel.analyzePickedUri(context, uri, type)
                                },
                                onPickAnyFileUri = { uri ->
                                    viewModel.analyzeAnyPickedUri(context, uri)
                                },
                                onAllowAllMedia = {
                                    scope.launch { PolicyPreferences.grantMediaAccess(context) }
                                },
                                onSubmitTextOrLink = { text, type ->
                                    viewModel.analyzeTextOrLink(text, type)
                                },
                                onSpeakText = { text, lang -> speaker.speak(text, lang) },
                                onStopSpeak = { speaker.stop() },
                                onReportWrongAndHumanReview = viewModel::reportVerdictWrongAndRequestHumanReview,
                                onReportToCommunity = viewModel::reportToCommunityWarning,
                                onResetScan = {
                                    speaker.stop()
                                    viewModel.resetScanToIdle()
                                },
                                onOpenAccountSync = {
                                    if (!viewModel.isSignedIn) triggerGoogleSignIn()
                                    else navigateToTab(NavRoutes.BOT_HUB)
                                },
                                onOpenPaymentModes = {
                                    viewModel.dismissProBar()
                                    navigateToTab(NavRoutes.BOT_HUB)
                                },
                                onSelectMpesaPayment = {
                                    scope.launch {
                                        PolicyPreferences.savePaymentMode(
                                            context,
                                            com.example.model.PaymentMode.M_PESA
                                        )
                                    }
                                    viewModel.dismissProBar()
                                    navigateToTab(NavRoutes.BOT_HUB)
                                },
                                onSelectPayoneerPayment = {
                                    scope.launch {
                                        PolicyPreferences.savePaymentMode(
                                            context,
                                            com.example.model.PaymentMode.PAYONEER
                                        )
                                    }
                                    viewModel.dismissProBar()
                                    navigateToTab(NavRoutes.BOT_HUB)
                                },
                                onOpenHelperChat = {
                                    showHelperChat = true
                                },
                                onOpenOfflineChecklist = {
                                    navigateToTab(NavRoutes.OFFLINE)
                                },
                                showFreeAttemptsDialog = showProBar,
                                onShowFreeAttemptsDialog = { viewModel.openProBar() },
                                onDismissFreeAttemptsDialog = { viewModel.dismissProBar() },
                                scanSoundEnabled = scanSoundEnabled,
                                onToggleScanSound = {
                                    scope.launch {
                                        PolicyPreferences.setScanSoundEnabled(context, !scanSoundEnabled)
                                    }
                                },
                                onOpenForensicLab = {
                                    navController.navigate(NavRoutes.FORENSIC_LAB) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(NavRoutes.SCAM_DB) {
                            BackHandler { navigateToTab(NavRoutes.SCAN) }
                            ScamDatabaseScreen(
                                communityWarningsState = communityWarningsState,
                                onConfirmCommunityWarning = viewModel::confirmCommunityWarning
                            )
                        }

                        composable(NavRoutes.OFFLINE) {
                            BackHandler { navigateToTab(NavRoutes.SCAN) }
                            OfflineChecklistScreen(showBackButton = false)
                        }

                        composable(NavRoutes.HISTORY) {
                            BackHandler { navigateToTab(NavRoutes.SCAN) }
                            HistoryScreen(
                                historyState = historyState,
                                humanReviewsState = humanReviewsState,
                                onSpeakText = { text, lang -> speaker.speak(text, lang) },
                                onScanAgain = { navigateToTab(NavRoutes.SCAN) }
                            )
                        }

                        composable(NavRoutes.BOT_HUB) {
                            BackHandler { navigateToTab(NavRoutes.SCAN) }
                            WhatsAppAndSettingsScreen(
                                userProfile = userProfile,
                                isSignedIn = viewModel.isSignedIn,
                                currentUserEmail = currentUserEmail,
                                selectedLanguage = selectedLanguage,
                                selectedRegion = selectedRegion,
                                selectedPaymentMode = selectedPaymentMode,
                                isProUnlocked = isProUnlocked,
                                botReplyState = botReplyState,
                                onSelectPaymentMode = { mode ->
                                    scope.launch { PolicyPreferences.savePaymentMode(context, mode) }
                                },
                                onStartPayoneerCheckout = {
                                    scope.launch { PolicyPreferences.setPendingPayoneerCheckout(context, true) }
                                },
                                onTestBotAutoReply = viewModel::testWhatsAppAutoReply,
                                onSaveProfileSettings = viewModel::updateProfileSettings,
                                onUpdateAccountEmail = { newEmail, onResult ->
                                    requestAccountEmailUpdate(
                                        newEmail = newEmail,
                                        scope = scope,
                                        onSuccess = { verifiedTarget ->
                                            val msg = "Verification link sent to $verifiedTarget. Confirm it to complete the email change."
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                            onResult(true, msg)
                                        },
                                        onError = { err ->
                                            onResult(false, err)
                                        }
                                    )
                                },
                                onSignInWithGoogle = triggerGoogleSignIn,
                                onSignOut = {
                                    speaker.stop()
                                    signOut(credentialManager, scope)
                                },
                                onReplayTutorial = {
                                    scope.launch { PolicyPreferences.resetTutorial(context) }
                                },
                                saveHistoryEnabled = saveHistoryEnabled,
                                onToggleSaveHistory = { enabled ->
                                    scope.launch {
                                        PolicyPreferences.setSaveHistoryEnabled(context, enabled)
                                    }
                                    viewModel.setSaveHistoryEnabled(enabled)
                                },
                                onDeleteAllHistory = { onDone ->
                                    viewModel.deleteAllScanHistory(onDone)
                                },
                                onOpenPrivacyPolicy = {
                                    navController.navigate(NavRoutes.PRIVACY_POLICY) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(NavRoutes.PRIVACY_POLICY) {
                            PrivacyPolicyScreen(
                                selectedLanguage = selectedLanguage,
                                onSelectLanguage = { lang ->
                                    viewModel.setLanguage(lang)
                                    scope.launch { PolicyPreferences.saveLanguage(context, lang) }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(NavRoutes.FORENSIC_LAB) {
                            ForensicLabScreen(
                                historyState = historyState,
                                scanState = scanState,
                                selectedLanguage = selectedLanguage,
                                isSignedIn = viewModel.isSignedIn,
                                isSpeaking = isSpeaking,
                                scanSoundEnabled = scanSoundEnabled,
                                dailyCaseSolvedToday = dailyCaseSolvedToday,
                                dailyCaseStreak = dailyCaseStreak,
                                onToggleScanSound = {
                                    scope.launch {
                                        PolicyPreferences.setScanSoundEnabled(context, !scanSoundEnabled)
                                    }
                                },
                                onPickMediaUri = { uri, type ->
                                    viewModel.analyzePickedUri(context, uri, type)
                                },
                                onSubmitTextOrLink = { text, type ->
                                    viewModel.analyzeTextOrLink(text, type)
                                },
                                onSpeakText = { text, lang -> speaker.speak(text, lang) },
                                onStopSpeak = { speaker.stop() },
                                onMarkDailyCaseSolved = {
                                    scope.launch {
                                        PolicyPreferences.recordDailyCaseSolved(context)
                                    }
                                },
                                onOpenOfflineChecklist = {
                                    navigateToTab(NavRoutes.OFFLINE)
                                },
                                onOpenAccountSync = {
                                    if (!viewModel.isSignedIn) triggerGoogleSignIn()
                                    else navigateToTab(NavRoutes.BOT_HUB)
                                },
                                onOpenHelperChat = {
                                    showHelperChat = true
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHelperChat) {
        HelperChatSheet(
            messages = helperChatMessages,
            isStreaming = isHelperChatStreaming,
            isSpeaking = isSpeaking,
            selectedLanguage = selectedLanguage,
            onDismiss = {
                speaker.stop()
                showHelperChat = false
            },
            onSendMessage = { question ->
                viewModel.sendHelperChatMessage(question) { q, reply ->
                    val sent = launchAdminEmail(context, q, reply)
                    if (!sent) {
                        scope.launchSignInError(
                            snackbarHostState,
                            "Admin escalation ready for ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}."
                        )
                    }
                }
            },
            onClearChat = viewModel::clearHelperChat,
            onSpeakText = { text, lang -> speaker.speak(text, lang) },
            onStopSpeak = { speaker.stop() },
            onEmailAdmin = { messageId, question, aiReply ->
                val launched = launchAdminEmail(context, question, aiReply)
                viewModel.markAdminEmailSent(messageId)
                if (!launched) {
                    scope.launchSignInError(
                        snackbarHostState,
                        "No email app configured; escalate to ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}."
                    )
                }
            }
        )
    }

    if (showProWelcomeDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showProWelcomeDialog = false },
            containerColor = com.example.ui.theme.LabCardSurface,
            title = {
                Text(
                    text = "Payment Successful! Welcome to PRO!",
                    color = NeonGreen,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your PRO access (Ksh ${AfricanForensicCatalog.PRO_PRICE_KES_MONTHLY}/month) is now active. You have unlimited AI Detector checks.",
                    color = com.example.ui.theme.TextPrimary
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showProWelcomeDialog = false }
                ) {
                    Text(
                        text = "Start Unlimited Checks",
                        color = NeonGreen,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
        )
    }
}

private fun launchAdminEmail(
    context: Context,
    userQuestion: String,
    aiReply: String
): Boolean {
    val subject = "CHARLYZON AI Admin Help Request"
    val body = buildString {
        appendLine("Forwarded from CHARLYZON AI HELPER CHAT:")
        appendLine()
        appendLine("User Question:")
        appendLine(userQuestion.ifBlank { "(Escalated from helper chat)" })
        appendLine()
        appendLine("AI Assistant Reply:")
        appendLine(aiReply)
    }
    val mailUri = Uri.parse(
        "mailto:${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}" +
            "?subject=${Uri.encode(subject)}" +
            "&body=${Uri.encode(body)}"
    )
    val intent = Intent(Intent.ACTION_SENDTO, mailUri)
    return try {
        context.startActivity(Intent.createChooser(intent, "Send Question to Admin"))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

private fun CoroutineScope.launchSignInError(
    snackbarHostState: SnackbarHostState,
    message: String
) {
    launch {
        snackbarHostState.showSnackbar(message)
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.runtime.setValue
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
import com.example.ai.BacAiService
import com.example.data.BacRepository
import com.example.data.CloudBacDataStore
import com.example.data.LocalBacDataStore
import com.example.data.UserProfile
import com.example.firebase.configureAppCheck
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutUser
import com.example.ui.components.AuroraBackground
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamsFlashcardsScreen
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.PlanPomodoroScreen
import com.example.ui.screens.TeacherScreen
import com.example.ui.screens.WorkshopScreen
import com.example.ui.theme.AccentThemePreset
import com.example.ui.theme.AuroraMidnight
import com.example.ui.theme.BacAssistantTheme
import com.example.viewmodel.BacViewModel
import com.example.viewmodel.DataUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class BacDestination(
    val route: String,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    PLAN("plan", "اليوم", Icons.Rounded.EventNote, Icons.Outlined.EventNote),
    LESSONS("lessons", "الدروس", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    TEACHER("teacher", "الأستاذ", Icons.Rounded.School, Icons.Outlined.School),
    EXAMS("exams", "المواضيع", Icons.Rounded.Assignment, Icons.Outlined.Assignment),
    WORKSHOP("workshop", "الورشة", Icons.Rounded.Build, Icons.Outlined.Build)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModel, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            BacAssistantRoot()
        }
    }
}

@Composable
private fun BacAssistantRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var useLocalMode by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                useLocalMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            // Authenticated Google user: full Firestore cloud sync
            key("cloud_${user.uid}") {
                BacAssistantShell(
                    sessionKey = "cloud_${user.uid}",
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName ?: "طالب بكالوريا",
                    useCloud = true,
                    onExitLocalToAuth = { useLocalMode = false }
                )
            }
        }
        useLocalMode -> {
            // Local device mode: zero Firestore calls, full lessons/AI/plan/exams/flashcards
            key("local_guest") {
                BacAssistantShell(
                    sessionKey = "local_guest",
                    currentUserId = "local_guest",
                    initialDisplayName = "طالب بكالوريا (محلي)",
                    useCloud = false,
                    onExitLocalToAuth = { useLocalMode = false }
                )
            }
        }
        else -> {
            BacAssistantTheme {
                AuthScreen(
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onContinueLocal = { useLocalMode = true }
                )
            }
        }
    }
}

@Composable
private fun BacAssistantShell(
    sessionKey: String,
    currentUserId: String,
    initialDisplayName: String,
    useCloud: Boolean,
    onExitLocalToAuth: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val bacViewModel: BacViewModel = viewModel(
        key = sessionKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dataStore = if (useCloud) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    CloudBacDataStore(BacRepository(db))
                } else {
                    LocalBacDataStore(app)
                }
                BacViewModel(
                    repository = dataStore,
                    aiService = BacAiService(),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val profileState by bacViewModel.profileState.collectAsStateWithLifecycle()
    val tasksState by bacViewModel.tasksState.collectAsStateWithLifecycle()
    val progressState by bacViewModel.lessonProgressState.collectAsStateWithLifecycle()
    val flashcardsState by bacViewModel.flashcardsState.collectAsStateWithLifecycle()
    val sessionsState by bacViewModel.pomodoroSessionsState.collectAsStateWithLifecycle()
    val examAttemptsState by bacViewModel.examAttemptsState.collectAsStateWithLifecycle()
    val studySitesState by bacViewModel.studySitesState.collectAsStateWithLifecycle()
    val leaderboardState by bacViewModel.leaderboardState.collectAsStateWithLifecycle()
    val personasState by bacViewModel.tutorPersonasState.collectAsStateWithLifecycle()
    val characterDataState by bacViewModel.characterState.collectAsStateWithLifecycle()
    val serverLoungeDataState by bacViewModel.serverLoungeState.collectAsStateWithLifecycle()
    val selectedPersonaId by bacViewModel.selectedPersonaId.collectAsStateWithLifecycle()
    val activePersonaModeId by bacViewModel.activePersonaModeId.collectAsStateWithLifecycle()

    val teacherHistory by bacViewModel.teacherHistory.collectAsStateWithLifecycle()
    val teacherUiState by bacViewModel.teacherUiState.collectAsStateWithLifecycle()
    val interactiveEvaluations by bacViewModel.interactiveEvaluations.collectAsStateWithLifecycle()
    val diagnosticState by bacViewModel.diagnosticState.collectAsStateWithLifecycle()
    val diagnosticSubject by bacViewModel.diagnosticSubject.collectAsStateWithLifecycle()
    val quizUiState by bacViewModel.lessonQuizState.collectAsStateWithLifecycle()
    val generatedHtmlState by bacViewModel.generatedHtmlState.collectAsStateWithLifecycle()
    val workshopDiffState by bacViewModel.workshopDiffState.collectAsStateWithLifecycle()
    val timerState by bacViewModel.timerState.collectAsStateWithLifecycle()
    val bannerMessage by bacViewModel.bannerMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
        ?: UserProfile(userId = currentUserId, displayName = initialDisplayName)
    val tasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
    val progressList = (progressState as? DataUiState.Success)?.data.orEmpty()
    val flashcards = (flashcardsState as? DataUiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? DataUiState.Success)?.data.orEmpty()
    val examAttempts = (examAttemptsState as? DataUiState.Success)?.data.orEmpty()
    val studySites = (studySitesState as? DataUiState.Success)?.data.orEmpty()
    val leaderboard = (leaderboardState as? DataUiState.Success)?.data.orEmpty()
    val personas = (personasState as? DataUiState.Success)?.data.orEmpty()
    val character = (characterDataState as? DataUiState.Success)?.data ?: bacViewModel.currentCharacterOrDefault()
    val serverLounge = (serverLoungeDataState as? DataUiState.Success)?.data.orEmpty()
    val activePersona = remember(personas, selectedPersonaId) {
        personas.firstOrNull { it.id == selectedPersonaId }
            ?: personas.firstOrNull()
            ?: bacViewModel.activePersonaOrDefault()
    }
    val badges = remember(profile, progressList, examAttempts, personas) {
        bacViewModel.computeBadges(profile, progressList, examAttempts, personas)
    }

    val accentPreset = AccentThemePreset.fromId(profile.accentTheme)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BacDestination.PLAN.route
    val snackbarHostState = remember { SnackbarHostState() }
    var prefilledTeacherQuestion by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            bacViewModel.clearBanner()
        }
    }

    BacAssistantTheme(accentPreset = accentPreset) {
        AuroraBackground(showStarfield = timerState.focusMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                val navigateTo: (BacDestination) -> Unit = { dest ->
                    navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavRail && !timerState.focusMode) {
                            NavigationBar(
                                containerColor = AuroraMidnight.copy(alpha = 0.94f),
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                BacDestination.entries.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.labelAr
                                            )
                                        },
                                        label = { Text(dest.labelAr, style = MaterialTheme.typography.labelMedium) },
                                        modifier = Modifier.testTag("nav_${dest.route}")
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
                        if (useNavRail && !timerState.focusMode) {
                            NavigationRail(
                                containerColor = AuroraMidnight.copy(alpha = 0.92f)
                            ) {
                                BacDestination.entries.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.labelAr
                                            )
                                        },
                                        label = { Text(dest.labelAr) },
                                        modifier = Modifier.testTag("rail_${dest.route}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = BacDestination.PLAN.route,
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxSize()
                            ) {
                                composable(BacDestination.PLAN.route) {
                                    PlanPomodoroScreen(
                                        profile = profile,
                                        tasks = tasks,
                                        sessions = sessions,
                                        leaderboard = leaderboard,
                                        examAttempts = examAttempts,
                                        lessonProgress = progressList,
                                        badges = badges,
                                        character = character,
                                        serverLounge = serverLounge,
                                        isCloudSynced = bacViewModel.isCloudSynced,
                                        timerState = timerState,
                                        onSetEnergyMode = bacViewModel::setEnergyMode,
                                        onAddTask = bacViewModel::addTask,
                                        onToggleTask = bacViewModel::toggleTask,
                                        onCarryOverTasks = bacViewModel::carryOverUnfinishedTasks,
                                        onDeleteTask = bacViewModel::deleteTask,
                                        onSetDuration = bacViewModel::setPomodoroDuration,
                                        onSetPomodoroSubject = bacViewModel::setPomodoroSubject,
                                        onToggleTimer = bacViewModel::togglePomodoroRunning,
                                        onResetTimer = bacViewModel::resetPomodoro,
                                        onFinishSessionNow = bacViewModel::completePomodoroSession,
                                        onToggleFocusMode = bacViewModel::toggleFocusMode,
                                        onBuyOrEquipSkin = bacViewModel::buyOrEquipSkin,
                                        onSaveCharacterCustomization = bacViewModel::saveCharacterCustomization,
                                        onSetLoungeStatus = bacViewModel::setLoungeStatus,
                                        onCheerServerMember = bacViewModel::cheerServerMember,
                                        onSignInGoogle = {
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("تم ربط حساب Google والانضمام إلى السيرفر المباشر!")
                                                    }
                                                },
                                                onAuthError = { msg ->
                                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    scope.launch { snackbarHostState.showSnackbar("تم إلغاء تسجيل الدخول.") }
                                                }
                                            )
                                        }
                                    )
                                }

                                composable(BacDestination.LESSONS.route) {
                                    LessonsScreen(
                                        profile = profile,
                                        progressList = progressList,
                                        quizState = quizUiState,
                                        onSelectStream = bacViewModel::selectStream,
                                        onToggleNightBefore = bacViewModel::toggleNightBeforeMode,
                                        onSaveProgress = bacViewModel::updateLessonProgress,
                                        onGenerateQuiz = bacViewModel::generateQuizForLesson,
                                        onResetQuiz = bacViewModel::resetLessonQuiz,
                                        onAddFlashcardFromLesson = bacViewModel::addFlashcard,
                                        onAskTeacherAboutLesson = { q, sub ->
                                            prefilledTeacherQuestion = q to sub
                                            navigateTo(BacDestination.TEACHER)
                                        }
                                    )
                                }

                                composable(BacDestination.TEACHER.route) {
                                    TeacherScreen(
                                        profile = profile,
                                        personas = personas,
                                        activePersona = activePersona,
                                        activeModeId = activePersonaModeId,
                                        history = teacherHistory,
                                        teacherState = teacherUiState,
                                        interactiveEvaluations = interactiveEvaluations,
                                        diagnosticState = diagnosticState,
                                        diagnosticSubject = diagnosticSubject,
                                        prefilledQuestion = prefilledTeacherQuestion,
                                        onConsumePrefill = { prefilledTeacherQuestion = null },
                                        onSelectPersona = bacViewModel::selectPersona,
                                        onSelectPersonaMode = bacViewModel::selectPersonaMode,
                                        onCreatePersona = bacViewModel::createPersona,
                                        onUpdatePersona = bacViewModel::updatePersona,
                                        onDeletePersona = bacViewModel::deletePersona,
                                        onStartDiagnostic = bacViewModel::startQuickDiagnostic,
                                        onCompleteDiagnostic = bacViewModel::completeQuickDiagnostic,
                                        onDismissDiagnostic = bacViewModel::dismissDiagnostic,
                                        onAskTeacher = bacViewModel::askTeacher,
                                        onSubmitInteractiveAnswer = bacViewModel::submitInteractiveAnswer,
                                        onAppendMemoryNote = bacViewModel::appendNoteToPersonaMemory,
                                        onSaveFlashcard = bacViewModel::addFlashcard
                                    )
                                }

                                composable(BacDestination.EXAMS.route) {
                                    ExamsFlashcardsScreen(
                                        profile = profile,
                                        flashcards = flashcards,
                                        examAttempts = examAttempts,
                                        lessonProgress = progressList,
                                        onAddFlashcard = bacViewModel::addFlashcard,
                                        onReviewFlashcard = bacViewModel::reviewFlashcard,
                                        onDeleteFlashcard = bacViewModel::deleteFlashcard,
                                        onSubmitExamAttempt = bacViewModel::submitExamAttempt
                                    )
                                }

                                composable(BacDestination.WORKSHOP.route) {
                                    WorkshopScreen(
                                        profile = profile,
                                        isCloudSynced = bacViewModel.isCloudSynced,
                                        studySites = studySites,
                                        generatedHtmlState = generatedHtmlState,
                                        workshopDiffState = workshopDiffState,
                                        onGenerateSite = bacViewModel::generateStudySite,
                                        onSaveSite = bacViewModel::saveGeneratedSite,
                                        onDeleteSite = bacViewModel::deleteStudySite,
                                        onSelectAccentTheme = bacViewModel::setAccentTheme,
                                        onRequestWorkshopDiff = bacViewModel::requestWorkshopDiff,
                                        onApplyWorkshopDiff = bacViewModel::applyWorkshopProposal,
                                        onSignInGoogle = {
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("تم ربط حساب Google وتفعيل المزامنة السحابية!")
                                                    }
                                                },
                                                onAuthError = { msg ->
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(msg)
                                                    }
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("تم إلغاء ربط حساب Google.")
                                                    }
                                                }
                                            )
                                        },
                                        onSignOut = {
                                            if (useCloud) {
                                                signOutUser(
                                                    credentialManager = credentialManager,
                                                    scope = scope
                                                )
                                            } else {
                                                onExitLocalToAuth()
                                            }
                                        }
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

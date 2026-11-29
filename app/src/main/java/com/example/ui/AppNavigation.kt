package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.R
import com.example.audio.SpeechHelper
import com.example.data.firebase.AiTutorRepository
import com.example.data.firebase.ProgressRepository
import com.example.data.local.CurriculumDatabase
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.InteractiveQuizView
import com.example.ui.components.SectionTopBar
import com.example.ui.components.sectionArabicTitle
import com.example.ui.screens.ConversationsSectionScreen
import com.example.ui.screens.GrammarSectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LettersSectionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ReadingSectionScreen
import com.example.ui.screens.ReviewWordsScreen
import com.example.ui.screens.SpeakingSectionScreen
import com.example.ui.screens.StoriesSectionScreen
import com.example.ui.screens.TestHubScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.screens.WordsSectionScreen
import com.example.ui.screens.WritingSectionScreen
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_LEARN = "learn"
const val ROUTE_TUTOR = "tutor"
const val ROUTE_PROGRESS = "progress"
const val ROUTE_SECTION = "section/{sectionId}"

@Composable
fun AppNavigation(
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "طالب إنجليزي",
                themeMode = themeMode,
                onToggleTheme = onToggleTheme
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    themeMode: ThemeMode,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val speechHelper = remember(context) { SpeechHelper(context) }

    DisposableEffect(speechHelper) {
        onDispose { speechHelper.release() }
    }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val progressRepo = ProgressRepository(db)
                val curriculumDb = CurriculumDatabase.getInstance(app)
                MainViewModel(
                    progressRepo = progressRepo,
                    aiTutorRepo = AiTutorRepository(),
                    curriculumDao = curriculumDb.curriculumDao(),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val selectedLevel by viewModel.selectedLevel.collectAsStateWithLifecycle()
    val levelVocab by viewModel.currentVocab.collectAsStateWithLifecycle()
    val allVocab by viewModel.allVocab.collectAsStateWithLifecycle()
    val levelGrammar by viewModel.currentGrammar.collectAsStateWithLifecycle()
    val levelConversations by viewModel.currentConversations.collectAsStateWithLifecycle()
    val levelReadings by viewModel.currentReadings.collectAsStateWithLifecycle()
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val levelWriting by viewModel.currentWritingPrompts.collectAsStateWithLifecycle()
    val tutorMessagesState by viewModel.tutorMessagesState.collectAsStateWithLifecycle()
    val aiStreamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
    val evaluationState by viewModel.evaluationState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionError) {
        actionError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val isTopLevel = currentRoute in setOf(ROUTE_HOME, ROUTE_LEARN, ROUTE_TUTOR, ROUTE_PROGRESS)

    val navItems = listOf(
        Triple(ROUTE_HOME, "الرئيسية", Icons.Filled.Home),
        Triple(ROUTE_LEARN, "الدروس", Icons.AutoMirrored.Filled.MenuBook),
        Triple(ROUTE_TUTOR, "المدرس", Icons.Filled.AutoAwesome),
        Triple(ROUTE_PROGRESS, "إنجازاتي", Icons.Filled.EmojiEvents)
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openSection: (String) -> Unit = { sectionId ->
        navController.navigate("section/$sectionId")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar {
                        navItems.forEach { (route, label, icon) ->
                            NavigationBarItem(
                                selected = currentRoute == route,
                                onClick = { navigateTab(route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_$route")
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
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        navItems.forEach { (route, label, icon) ->
                            NavigationRailItem(
                                selected = currentRoute == route,
                                onClick = { navigateTab(route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_$route")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val dash = dashboardState) {
                        is UiState.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> {
                            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(dash.message, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        is UiState.Success -> {
                            val snapshot = dash.data
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_HOME
                            ) {
                                composable(ROUTE_HOME) {
                                    HomeScreen(
                                        snapshot = snapshot,
                                        selectedLevel = selectedLevel,
                                        levelVocab = levelVocab,
                                        themeMode = themeMode,
                                        todayIso = viewModel.todayIso(),
                                        onToggleTheme = onToggleTheme,
                                        onSelectLevel = viewModel::selectLevel,
                                        onStartLearning = { navigateTab(ROUTE_LEARN) },
                                        onContinueLastLesson = { sectionId -> openSection(sectionId) },
                                        onOpenTutor = { navigateTab(ROUTE_TUTOR) },
                                        onOpenPlacement = { openSection("place") },
                                        onOpenDailyChallenge = { openSection("daily") },
                                        onOpenReview = { openSection("review") },
                                        onSpeak = { txt, rate -> speechHelper.speak(txt, rate) }
                                    )
                                }

                                composable(ROUTE_LEARN) {
                                    LearnScreen(
                                        selectedLevel = selectedLevel,
                                        completions = snapshot.completions,
                                        onSelectLevel = viewModel::selectLevel,
                                        onOpenSection = openSection
                                    )
                                }

                                composable(ROUTE_TUTOR) {
                                    TutorScreen(
                                        selectedLevel = selectedLevel,
                                        messagesState = tutorMessagesState,
                                        aiStreamState = aiStreamState,
                                        evaluationState = evaluationState,
                                        onSendPrompt = viewModel::sendTutorPrompt,
                                        onEvaluateLevel = viewModel::evaluateMyLevelWithAi,
                                        onDismissEvaluation = viewModel::dismissEvaluation,
                                        onClearError = viewModel::clearError,
                                        onSpeak = { txt, rate -> speechHelper.speak(txt, rate) }
                                    )
                                }

                                composable(ROUTE_PROGRESS) {
                                    ProgressScreen(
                                        snapshot = snapshot,
                                        onResetProgress = viewModel::resetProgress,
                                        onSignOut = {
                                            signOutUser(credentialManager, scope)
                                        }
                                    )
                                }

                                composable(ROUTE_SECTION) { entry ->
                                    val sectionId = entry.arguments?.getString("sectionId") ?: "letters"
                                    val title = sectionArabicTitle(sectionId)
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        SectionTopBar(
                                            title = title,
                                            onBack = { navController.popBackStack() }
                                        )
                                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                            when (sectionId) {
                                                "letters" -> LettersSectionScreen(
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("letters", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "words" -> WordsSectionScreen(
                                                    levelIndex = selectedLevel,
                                                    vocabList = levelVocab,
                                                    learnedWords = snapshot.learnedWords,
                                                    buildQuiz = { list -> viewModel.buildVocabQuiz(list, false, 6) },
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onSaveWord = { vocab -> viewModel.markWordLearned(vocab) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("words", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "conv" -> ConversationsSectionScreen(
                                                    lines = levelConversations,
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("conv", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "gram" -> GrammarSectionScreen(
                                                    lessons = levelGrammar,
                                                    parseQuestions = viewModel::parseGrammarQuestions,
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("gram", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "listen" -> {
                                                    val qs = remember(levelVocab) { viewModel.buildVocabQuiz(levelVocab, true, 6) }
                                                    InteractiveQuizView(
                                                        title = "تدريب الاستماع",
                                                        questions = qs,
                                                        onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                        onFinished = { ok, total, _ ->
                                                            val pct = if (total > 0) ((ok.toFloat() / total) * 100).toInt() else 100
                                                            viewModel.recordCompletion("listen", pct, 10 + ok * 5)
                                                        },
                                                        onBack = { navController.popBackStack() }
                                                    )
                                                }
                                                "speak" -> SpeakingSectionScreen(
                                                    lines = levelConversations,
                                                    speechHelper = speechHelper,
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("speak", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "read" -> ReadingSectionScreen(
                                                    readings = levelReadings,
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("read", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "write" -> WritingSectionScreen(
                                                    prompts = levelWriting,
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("write", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "story" -> StoriesSectionScreen(
                                                    stories = allStories,
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onComplete = { pct, xp -> viewModel.recordCompletion("story", pct, xp) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "review" -> ReviewWordsScreen(
                                                    learnedWords = snapshot.learnedWords,
                                                    onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                    onReviewWord = { word, mastered ->
                                                        viewModel.markLearnedWordReviewed(word, mastered)
                                                    },
                                                    onBack = { navController.popBackStack() }
                                                )
                                                "test", "daily", "weekly", "place" -> {
                                                    val initialMode = if (sectionId == "test") "hub" else sectionId
                                                    TestHubScreen(
                                                        initialMode = initialMode,
                                                        selectedLevel = selectedLevel,
                                                        levelVocab = levelVocab,
                                                        allVocab = allVocab,
                                                        levelGrammar = levelGrammar,
                                                        buildVocabQuiz = viewModel::buildVocabQuiz,
                                                        buildPlacementQuiz = viewModel::buildPlacementQuiz,
                                                        parseGrammarQuestions = viewModel::parseGrammarQuestions,
                                                        onSpeak = { txt, rate -> speechHelper.speak(txt, rate) },
                                                        onQuizCompleted = { mode, pct, xp ->
                                                            viewModel.recordCompletion(
                                                                sectionId = if (mode == "daily") "test" else "test",
                                                                scorePercent = pct,
                                                                xpEarned = xp,
                                                                isDailyChallenge = mode == "daily",
                                                                isWeeklyQuiz = mode == "weekly"
                                                            )
                                                        },
                                                        onPlacementCompleted = { lvl, xp ->
                                                            viewModel.applyPlacementLevel(lvl, xp)
                                                        },
                                                        onBack = { navController.popBackStack() }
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
            }
        }
    }
}

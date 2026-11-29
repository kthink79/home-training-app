package com.homet.trainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Challenge
import com.homet.trainer.data.ChallengeCatalog
import com.homet.trainer.data.ChallengeStore
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseCatalog
import com.homet.trainer.data.Routine
import com.homet.trainer.data.RoutineStore
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainerCharacters
import com.homet.trainer.data.TrainingSettings
import com.homet.trainer.data.WorkoutRecords
import com.homet.trainer.session.ResumeState
import com.homet.trainer.session.ResumeStore
import com.homet.trainer.ui.ChallengeScreen
import com.homet.trainer.ui.CoursePlayerScreen
import com.homet.trainer.ui.CourseSummaryScreen
import com.homet.trainer.ui.HomeScreen
import com.homet.trainer.ui.HomeTab
import com.homet.trainer.ui.RecordsScreen
import com.homet.trainer.ui.RoutineEditorSheet
import com.homet.trainer.ui.RoutineScreen
import com.homet.trainer.ui.RoutineStartSheet
import com.homet.trainer.ui.Screen
import com.homet.trainer.ui.SettingsSheet
import com.homet.trainer.ui.SetupSheet
import com.homet.trainer.ui.SummaryScreen
import com.homet.trainer.ui.TrainingScreen
import com.homet.trainer.ui.VideoManagerScreen
import com.homet.trainer.ui.theme.AppBg
import com.homet.trainer.ui.theme.HomeTrainerTheme
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.TextMuted

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeTrainerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HomeTrainerApp()
                }
            }
        }
    }
}

@Composable
fun HomeTrainerApp() {
    val context = LocalContext.current
    val records = remember { WorkoutRecords(context) }
    val routines = remember { RoutineStore(context) }
    val settings = remember { TrainingSettings(context) }
    val challenges = remember { ChallengeStore(context) }
    val resumeStore = remember { ResumeStore(context) }

    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var tabName by rememberSaveable { mutableStateOf(HomeTab.HOME.name) }
    var quietMode by rememberSaveable { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var videoToken by remember { mutableIntStateOf(0) }

    var setupExercise by remember { mutableStateOf<Exercise?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var startRoutine by remember { mutableStateOf<Routine?>(null) }
    var startChallenge by remember { mutableStateOf<Challenge?>(null) }
    var editingRoutine by remember { mutableStateOf<Routine?>(null) }
    var creatingRoutine by remember { mutableStateOf(false) }

    val tab = runCatching { HomeTab.valueOf(tabName) }.getOrDefault(HomeTab.HOME)
    // 홈으로 돌아올 때마다 '이어하기' 상태를 다시 읽는다.
    val resume = remember(refreshKey, screen) { resumeStore.load() }

    /** 저장된 '이어하기' 상태를 실제 화면으로 되살린다. */
    fun screenForResume(state: ResumeState): Screen? {
        val character: TrainerCharacter = TrainerCharacters.byId(state.characterId)
        if (state.isCourse) {
            val snapshot = state.course ?: return null
            val routine = ChallengeCatalog.byId(state.challengeId)?.routine
                ?: ChallengeCatalog.byRoutineId(state.routineId)?.routine
                ?: routines.byId(state.routineId)
                ?: return null
            val challengeId = state.challengeId.takeIf { it.isNotBlank() }
                ?: ChallengeCatalog.byRoutineId(routine.id)?.id
            return Screen.Course(routine, character, challengeId = challengeId, resume = snapshot)
        }
        val exercise = ExerciseCatalog.byId(state.exerciseId) ?: return null
        val config = state.config ?: return null
        return Screen.Workout(
            exercise = exercise,
            character = character,
            config = config,
            resume = state.session,
            resumeElapsedMillis = state.elapsedMillis
        )
    }

    BackHandler(enabled = screen != Screen.Home || tab != HomeTab.HOME) {
        when {
            screen is Screen.Summary -> screen = Screen.Home
            screen is Screen.CourseSummary -> screen = Screen.Home
            screen is Screen.VideoManager -> screen = Screen.Home
            screen is Screen.Workout -> Unit // 운동 중에는 종료 버튼으로만 나간다(기록 보존)
            screen is Screen.Course -> Unit
            tab != HomeTab.HOME -> tabName = HomeTab.HOME.name
        }
    }

    when (val current = screen) {
        Screen.Home -> {
            HomeTabs(
                tab = tab,
                onTab = { tabName = it.name },
                records = records,
                routines = routines,
                challenges = challenges,
                quietMode = quietMode,
                onQuietModeChange = { quietMode = it },
                refreshKey = refreshKey,
                resume = resume,
                onResume = {
                    resume?.let { state ->
                        screenForResume(state)?.let { restored ->
                            resumeStore.clear()
                            screen = restored
                        }
                    }
                },
                onDiscardResume = {
                    resumeStore.clear()
                    refreshKey++
                },
                onOpenChallenges = { tabName = HomeTab.CHALLENGES.name },
                onPickExercise = { setupExercise = it },
                onOpenSettings = { showSettings = true },
                onOpenVideoManager = { screen = Screen.VideoManager },
                onStartRoutine = { startRoutine = it },
                onCreateRoutine = { creatingRoutine = true },
                onEditRoutine = { editingRoutine = it },
                onDeleteRoutine = {
                    routines.delete(it.id)
                    refreshKey++
                },
                onStartChallenge = { challenge ->
                    challenges.start(challenge.id)
                    startChallenge = challenge
                }
            )

            setupExercise?.let { exercise ->
                SetupSheet(
                    exercise = exercise,
                    quietMode = quietMode,
                    videoVersion = videoToken,
                    onDismiss = { setupExercise = null },
                    onStart = { character, config ->
                        setupExercise = null
                        screen = Screen.Workout(exercise, character, config)
                    }
                )
            }

            if (showSettings) {
                SettingsSheet(
                    settings = settings,
                    onDismiss = { showSettings = false },
                    onOpenVideoManager = { screen = Screen.VideoManager }
                )
            }

            startRoutine?.let { routine ->
                RoutineStartSheet(
                    routine = routine,
                    onDismiss = { startRoutine = null },
                    onStart = { character ->
                        startRoutine = null
                        screen = Screen.Course(routine, character)
                    }
                )
            }

            startChallenge?.let { challenge ->
                RoutineStartSheet(
                    routine = challenge.routine,
                    onDismiss = { startChallenge = null },
                    onStart = { character ->
                        startChallenge = null
                        screen = Screen.Course(
                            routine = challenge.routine,
                            character = character,
                            challengeId = challenge.id
                        )
                    }
                )
            }

            if (creatingRoutine || editingRoutine != null) {
                RoutineEditorSheet(
                    initial = editingRoutine,
                    onDismiss = {
                        creatingRoutine = false
                        editingRoutine = null
                    },
                    onSave = { routine ->
                        routines.save(routine)
                        creatingRoutine = false
                        editingRoutine = null
                        refreshKey++
                    }
                )
            }
        }

        is Screen.Workout -> {
            TrainingScreen(
                exercise = current.exercise,
                character = current.character,
                config = current.config,
                settings = settings,
                refreshToken = videoToken,
                resumeSnapshot = current.resume,
                resumeElapsedMillis = current.resumeElapsedMillis,
                resumeStore = resumeStore,
                onDone = { result ->
                    if (result.completedSets > 0) {
                        records.addCompletion(
                            exerciseId = result.exercise.id,
                            sets = result.completedSets,
                            kcal = result.kcal,
                            minutes = result.workMinutes
                        )
                    }
                    refreshKey++
                    screen = Screen.Summary(result)
                },
                onQuit = { screen = Screen.Home }
            )
        }

        is Screen.Summary -> {
            SummaryScreen(
                result = current.result,
                todaySummary = records.daySummary(),
                onHome = { screen = Screen.Home },
                onAgain = {
                    screen = Screen.Workout(
                        exercise = current.result.exercise,
                        character = current.result.character,
                        config = current.result.config
                    )
                }
            )
        }

        is Screen.Course -> {
            CoursePlayerScreen(
                routine = current.routine,
                character = current.character,
                settings = settings,
                refreshToken = videoToken,
                challengeId = current.challengeId,
                resumeSnapshot = current.resume,
                resumeStore = resumeStore,
                onDone = { result ->
                    if (result.totalSets > 0) {
                        records.addCourse(
                            setsByExercise = result.setsByExercise,
                            kcal = result.kcal,
                            minutes = result.workMinutes
                        )
                        current.challengeId?.let { id -> challenges.stamp(id) }
                    }
                    refreshKey++
                    screen = Screen.CourseSummary(result)
                },
                onQuit = { screen = Screen.Home }
            )
        }

        is Screen.CourseSummary -> {
            CourseSummaryScreen(
                result = current.result,
                todaySummary = records.daySummary(),
                onHome = { screen = Screen.Home },
                onAgain = {
                    screen = Screen.Course(current.result.routine, current.result.character)
                }
            )
        }

        Screen.VideoManager -> {
            VideoManagerScreen(
                refreshToken = videoToken,
                onBack = { screen = Screen.Home },
                onChanged = { videoToken++ }
            )
        }
    }
}

@Composable
private fun HomeTabs(
    tab: HomeTab,
    onTab: (HomeTab) -> Unit,
    records: WorkoutRecords,
    routines: RoutineStore,
    challenges: ChallengeStore,
    quietMode: Boolean,
    onQuietModeChange: (Boolean) -> Unit,
    refreshKey: Int,
    resume: ResumeState?,
    onResume: () -> Unit,
    onDiscardResume: () -> Unit,
    onOpenChallenges: () -> Unit,
    onPickExercise: (Exercise) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVideoManager: () -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onCreateRoutine: () -> Unit,
    onEditRoutine: (Routine) -> Unit,
    onDeleteRoutine: (Routine) -> Unit,
    onStartChallenge: (Challenge) -> Unit
) {
    Scaffold(
        containerColor = AppBg,
        bottomBar = {
            NavigationBar(containerColor = Surface1) {
                HomeTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { onTab(item) },
                        icon = { Text(item.emoji, fontSize = 20.sp) },
                        label = { Text(item.label, fontSize = 12.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Mint,
                            selectedTextColor = Mint,
                            indicatorColor = Mint.copy(alpha = 0.18f),
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (tab) {
            HomeTab.HOME -> HomeScreen(
                records = records,
                quietMode = quietMode,
                onQuietModeChange = onQuietModeChange,
                refreshKey = refreshKey,
                contentPadding = padding,
                resume = resume,
                onResume = onResume,
                onDiscardResume = onDiscardResume,
                onOpenChallenges = onOpenChallenges,
                onPickExercise = onPickExercise,
                onOpenSettings = onOpenSettings,
                onOpenVideoManager = onOpenVideoManager
            )

            HomeTab.ROUTINES -> RoutineScreen(
                store = routines,
                refreshKey = refreshKey,
                contentPadding = padding,
                onStart = onStartRoutine,
                onCreate = onCreateRoutine,
                onEdit = onEditRoutine,
                onDelete = onDeleteRoutine
            )

            HomeTab.CHALLENGES -> ChallengeScreen(
                store = challenges,
                refreshKey = refreshKey,
                contentPadding = padding,
                onStart = onStartChallenge
            )

            HomeTab.RECORDS -> RecordsScreen(
                records = records,
                refreshKey = refreshKey,
                contentPadding = padding
            )
        }
    }
}

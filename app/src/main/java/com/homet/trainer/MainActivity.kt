package com.homet.trainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.WorkoutRecords
import com.homet.trainer.ui.HomeScreen
import com.homet.trainer.ui.Screen
import com.homet.trainer.ui.SetupSheet
import com.homet.trainer.ui.SummaryScreen
import com.homet.trainer.ui.TrainingScreen
import com.homet.trainer.ui.theme.HomeTrainerTheme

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

    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var setupExercise by remember { mutableStateOf<Exercise?>(null) }
    var quietMode by rememberSaveable { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    BackHandler(enabled = screen != Screen.Home) {
        when (screen) {
            is Screen.Summary -> screen = Screen.Home
            is Screen.Workout -> Unit // 운동 중에는 종료 버튼으로만 나간다(기록 보존)
            else -> Unit
        }
    }

    when (val current = screen) {
        Screen.Home -> {
            HomeScreen(
                records = records,
                quietMode = quietMode,
                onQuietModeChange = { quietMode = it },
                refreshKey = refreshKey,
                onPickExercise = { setupExercise = it }
            )

            setupExercise?.let { exercise ->
                SetupSheet(
                    exercise = exercise,
                    quietMode = quietMode,
                    onDismiss = { setupExercise = null },
                    onStart = { character, config ->
                        setupExercise = null
                        screen = Screen.Workout(exercise, character, config)
                    }
                )
            }
        }

        is Screen.Workout -> {
            TrainingScreen(
                exercise = current.exercise,
                character = current.character,
                config = current.config,
                onDone = { result ->
                    if (result.completedSets > 0) {
                        records.addCompletion(result.exercise.id, result.completedSets)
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
    }
}

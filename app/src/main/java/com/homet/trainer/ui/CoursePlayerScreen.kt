package com.homet.trainer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.audio.Metronome
import com.homet.trainer.audio.VoiceCoach
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainingSettings
import com.homet.trainer.data.VideoSource
import com.homet.trainer.session.CourseEngine
import com.homet.trainer.session.CourseEvent
import com.homet.trainer.session.CoursePhase
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor
import kotlinx.coroutines.delay

/**
 * 연속 루틴(코스) 실행 화면.
 * 운동 A → 세트 휴식 → 다음 세트 → (전환 휴식) → 운동 B … 를 끊김 없이 진행한다.
 */
@Composable
fun CoursePlayerScreen(
    routine: Routine,
    character: TrainerCharacter,
    settings: TrainingSettings,
    refreshToken: Int = 0,
    onDone: (CourseResult) -> Unit,
    onQuit: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val view = LocalView.current
    val engine = remember(routine.id) { CourseEngine(routine) }
    val voice = remember { VoiceCoach(context) }
    val metronome = remember { Metronome() }
    val accent = accentColor(character.accent)

    val prepSeconds = remember { settings.prepCountdownSeconds }
    var prepLeft by rememberSaveable { mutableIntStateOf(prepSeconds) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var metronomeOn by rememberSaveable { mutableStateOf(settings.metronomeEnabled) }
    var frame by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<CourseResult?>(null) }
    var showQuitDialog by remember { mutableStateOf(false) }

    // 현재 항목이 바뀌면 그 운동의 영상을 다시 찾는다.
    val currentExercise = engine.currentExercise
    val source: VideoSource = remember(engine.itemIndex, character.id, refreshToken) {
        currentExercise?.let {
            ExerciseVideoRegistry.resolveSource(context, character.id, it.id)
        } ?: VideoSource.Motion
    }

    DisposableEffect(Unit) {
        voice.init()
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = false
            voice.release()
            metronome.release()
        }
    }
    LaunchedEffect(muted) { voice.muted = muted }

    LaunchedEffect(prepSeconds) {
        if (prepSeconds <= 0) {
            prepLeft = 0
            return@LaunchedEffect
        }
        voice.speak("${routine.name}, ${prepSeconds}초 뒤에 시작합니다", flush = true)
        delay(700)
        for (remaining in prepSeconds downTo 1) {
            prepLeft = remaining
            voice.speak(VoiceCoach.koreanCount(remaining), flush = true)
            delay(1000)
        }
        prepLeft = 0
        voice.speak("시작!", flush = true)
    }

    fun speak(events: List<CourseEvent>) {
        events.forEach { event ->
            when (event) {
                is CourseEvent.RepCounted -> {
                    voice.speak(VoiceCoach.koreanCount(event.count), flush = true)
                    if (metronomeOn) metronome.beep()
                }

                is CourseEvent.TimeMilestone -> {
                    voice.speak("${event.remainingSeconds}초 남았어요")
                    if (metronomeOn) metronome.beep(emphasis = true)
                }

                is CourseEvent.ItemStarted -> {
                    val exercise = engine.entries.getOrNull(event.itemIndex)?.exercise
                    voice.speak(
                        "${event.itemIndex + 1}번째 운동 ${exercise?.name ?: ""}, ${event.sets}세트 시작합니다",
                        flush = false
                    )
                }

                is CourseEvent.HalfwayPoint -> voice.speak(
                    character.voice.pick(character.voice.halfway, event.itemIndex + 1)
                )

                is CourseEvent.SetCompleted -> voice.speak(
                    character.voice.pick(character.voice.setDone, event.set)
                )

                is CourseEvent.RestStarted -> {
                    if (event.isNewExercise) {
                        val nextName = engine.entries.getOrNull(event.nextItemIndex)?.exercise?.name ?: "다음 운동"
                        voice.speak("${event.seconds}초 쉬어요. 다음은 $nextName 입니다")
                    } else {
                        voice.speak("${event.seconds}초 쉬어요. " + character.voice.pick(character.voice.restStart, event.seconds))
                    }
                }

                is CourseEvent.RestEnded -> voice.speak(
                    character.voice.pick(character.voice.restEnd, event.set),
                    flush = true
                )

                is CourseEvent.CourseFinished -> Unit
            }
        }
    }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        var lastUiNanos = 0L
        var lastSecond = -1L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val delta = ((now - lastNanos) / 1_000_000L).coerceIn(0L, 100L)
                    if (prepLeft <= 0 && !engine.paused && engine.phase != CoursePhase.FINISHED) {
                        val events = engine.advance(delta)
                        if (events.isNotEmpty()) speak(events)
                        if (metronomeOn && engine.phase == CoursePhase.WORK &&
                            engine.currentConfig?.moveType == MoveType.TIME
                        ) {
                            val second = engine.totalElapsedMillis / 1000
                            if (second != lastSecond) {
                                lastSecond = second
                                metronome.beep(emphasis = engine.remainingSecondsInSet % 10 == 0)
                            }
                        }
                        events.filterIsInstance<CourseEvent.CourseFinished>().lastOrNull()?.let {
                            result = CourseResult.from(routine, character, engine, isComplete = true)
                        }
                    }
                }
                lastNanos = now
                if (now - lastUiNanos > 33_000_000L) {
                    frame = now
                    lastUiNanos = now
                }
            }
        }
    }

    LaunchedEffect(result) {
        val finished = result ?: return@LaunchedEffect
        voice.speak(character.voice.pick(character.voice.finish, finished.totalSets))
        delay(1500)
        onDone(finished)
    }

    @Suppress("UNUSED_VARIABLE")
    val frameTick = frame

    val exercise = engine.currentExercise
    val config = engine.currentConfig
    val item = engine.currentItem

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${character.name} · ${engine.totalItems}개 운동 · ${engine.totalSets}세트",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Surface(
                    onClick = { metronomeOn = !metronomeOn },
                    shape = CircleShape,
                    color = if (metronomeOn) accent.copy(alpha = 0.22f) else Surface1,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (metronomeOn) "🎵" else "🎶", fontSize = 19.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(onClick = { muted = !muted }, shape = CircleShape, color = Surface1, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (muted) "🔇" else "🔊", fontSize = 20.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(onClick = { showQuitDialog = true }, shape = CircleShape, color = Surface2, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✕", fontSize = 20.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (exercise != null) {
                // 가운데 영역만 스크롤해 조작 버튼이 항상 화면 아래에 남게 한다.
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                    ExerciseStage(
                        exercise = exercise,
                        character = character,
                        accent = accent,
                        source = source,
                        speed = config?.speed ?: 1f,
                        playing = prepLeft <= 0 && !engine.paused && engine.phase != CoursePhase.FINISHED,
                        cycleFraction = engine.cycleFraction,
                        paused = engine.paused && prepLeft <= 0,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (prepLeft > 0) {
                        CountdownOverlay(number = prepLeft, label = "곧 시작합니다", accent = accent)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = accent.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                        Text(
                            text = "${engine.itemIndex + 1} / ${engine.totalItems}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${engine.setIndex} / ${engine.setsInCurrentItem} 세트",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextMuted
                    )
                }

                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(text = exercise.targets, color = TextMuted)
                    Pill(text = exercise.defaultGoalLabel.let { "목표 $it" }, color = Mint)
                    if (item?.exercise?.lowBackFriendly == true) Pill(text = "🩺 허리 부담 적음", color = WarnAmber)
                    if (exercise.isDumbbell) Pill(text = "🏋️ 아령", color = accent)
                }

                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { engine.totalProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = accent,
                    trackColor = Surface2
                )

                Spacer(Modifier.height(18.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (engine.phase == CoursePhase.REST) {
                        CourseRestPanel(engine = engine, accent = accent, onSkip = { speak(engine.skipRest()) })
                    } else {
                        WorkCounter(
                            exercise = exercise,
                            targetReps = config?.reps ?: 0,
                            reps = engine.repsInSet,
                            remainingSeconds = engine.remainingSecondsInSet,
                            accent = accent
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                TipCard(exercise = exercise)
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { engine.togglePause() },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF06231C))
                ) {
                    Text(
                        text = if (engine.paused) "계속하기" else "일시정지",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { speak(engine.skipToNextSet()) },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Surface1, contentColor = MaterialTheme.colorScheme.onSurface)
                    ) {
                        Text("다음", style = MaterialTheme.typography.titleSmall)
                    }
                    Button(
                        onClick = { showQuitDialog = true },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Surface1, contentColor = TextMuted)
                    ) {
                        Text("종료", style = MaterialTheme.typography.titleSmall)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            containerColor = Surface1,
            title = { Text("코스를 끝낼까요?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = if (engine.completedSetsTotal > 0) {
                        "지금까지 ${engine.completedSetsTotal}세트는 기록에 남겨요."
                    } else {
                        "아직 완료한 세트가 없어요."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    if (engine.completedSetsTotal > 0) {
                        result = CourseResult.from(routine, character, engine, isComplete = false)
                    } else {
                        onQuit()
                    }
                }) { Text("그만하기", color = WarnAmber) }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) { Text("계속하기", color = Mint) }
            }
        )
    }
}

@Composable
private fun CourseRestPanel(engine: CourseEngine, accent: Color, onSkip: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (engine.isTransitionRest) "다음 운동 준비" else "휴식",
            style = MaterialTheme.typography.labelLarge,
            color = WarnAmber
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${engine.remainingRestSeconds}",
            style = MaterialTheme.typography.displayLarge,
            color = WarnAmber
        )
        Text(
            text = "다음: ${engine.nextExerciseName} · ${engine.upcomingSet}세트째",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Spacer(Modifier.height(10.dp))
        Surface(onClick = onSkip, shape = RoundedCornerShape(50), color = Surface2) {
            Text(
                "휴식 건너뛰기",
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
        }
    }
}

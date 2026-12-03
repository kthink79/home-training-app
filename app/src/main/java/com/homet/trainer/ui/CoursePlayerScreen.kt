package com.homet.trainer.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.homet.trainer.audio.Metronome
import com.homet.trainer.audio.VoiceCoach
import com.homet.trainer.audio.VoiceCues
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainingSettings
import com.homet.trainer.data.VideoSource
import com.homet.trainer.session.CourseEngine
import com.homet.trainer.session.CourseEvent
import com.homet.trainer.session.CoursePhase
import com.homet.trainer.session.CourseSnapshot
import com.homet.trainer.session.ResumeState
import com.homet.trainer.session.ResumeStore
import com.homet.trainer.timer.TimerPhase
import com.homet.trainer.timer.WorkoutClock
import com.homet.trainer.timer.WorkoutNotificationInfo
import com.homet.trainer.timer.WorkoutTimerCommand
import com.homet.trainer.timer.WorkoutTimerHub
import com.homet.trainer.timer.WorkoutTimerService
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
 *
 * 타이머는 벽시계 기준으로 흐르고 포그라운드 서비스가 함께 떠서 화면이 꺼져도 이어진다.
 */
@Composable
fun CoursePlayerScreen(
    routine: Routine,
    character: TrainerCharacter,
    settings: TrainingSettings,
    refreshToken: Int = 0,
    challengeId: String? = null,
    resumeSnapshot: CourseSnapshot? = null,
    resumeStore: ResumeStore? = null,
    onDone: (CourseResult) -> Unit,
    onQuit: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val engine = remember(routine.id) {
        CourseEngine(routine).also { engine -> resumeSnapshot?.let { engine.restoreFrom(it) } }
    }
    val voice = remember { VoiceCoach(context) }
    val metronome = remember { Metronome() }
    val accent = accentColor(character.accent)
    val restored = resumeSnapshot != null

    val prepSeconds = remember { if (restored) 0 else settings.prepCountdownSeconds }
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
    // 9:16 세로 영상이면 세로 카드로 크게 보여 준다.
    val portraitVideo = (source as? VideoSource.Raw)
        ?.let { ExerciseVideoRegistry.isPortraitResource(context, it.resId) } == true

    /** 휴식이 끝나면 할 다음 동작 문구(알림·음성 공용). */
    fun upcomingMoveLabel(): String {
        val entry = engine.entries.getOrNull(engine.upcomingItemIndex) ?: return ""
        val config = entry.config
        val name = entry.exercise?.name ?: entry.exerciseId
        return VoiceCues.moveLabel(name, config.moveType, config.reps, config.seconds)
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun notificationInfo(): WorkoutNotificationInfo {
        val phase = when {
            engine.phase == CoursePhase.FINISHED -> TimerPhase.FINISHED
            engine.phase == CoursePhase.REST -> TimerPhase.REST
            else -> TimerPhase.WORK
        }
        // 휴식 중에는 '다음에 할 운동·세트'를 알림에 보여 준다.
        val upcoming = engine.entries.getOrNull(engine.upcomingItemIndex)
        val config = if (phase == TimerPhase.REST) upcoming?.config else engine.currentConfig
        val moveName = if (phase == TimerPhase.REST) {
            upcoming?.exercise?.name ?: upcoming?.exerciseId ?: routine.name
        } else {
            currentExercise?.name ?: routine.name
        }
        val setIndex = if (phase == TimerPhase.REST) engine.upcomingSet else engine.setIndex
        val totalSets = if (phase == TimerPhase.REST) (upcoming?.config?.sets ?: 0) else engine.setsInCurrentItem
        val secondsLeft = if (phase == TimerPhase.REST) engine.remainingRestSeconds else engine.remainingSecondsInSet
        return WorkoutNotificationInfo(
            moveName = moveName,
            setIndex = setIndex,
            totalSets = totalSets,
            phase = phase,
            reps = if (phase == TimerPhase.REST) 0 else engine.repsInSet,
            targetReps = if (config?.moveType == MoveType.REPS) config.reps else 0,
            secondsLeft = secondsLeft,
            nextMoveLabel = upcomingMoveLabel(),
            paused = engine.paused || prepLeft > 0,
            progressPercent = (engine.totalProgress * 100).toInt()
        )
    }

    fun speak(events: List<CourseEvent>) {
        events.forEach { event ->
            when (event) {
                is CourseEvent.RepCounted -> {
                    // 횟수 카운트 구간에는 숫자만 읽는다(남은 횟수 멘트는 박자를 밀리게 한다).
                    voice.speak(VoiceCoach.koreanCount(event.count), flush = true)
                    if (metronomeOn) metronome.beep()
                }

                is CourseEvent.TimeMilestone -> {
                    voice.speak("${event.remainingSeconds}초 남았어요")
                    if (metronomeOn) metronome.beep(emphasis = true)
                }

                is CourseEvent.ItemStarted -> {
                    val entry = engine.entries.getOrNull(event.itemIndex)
                    val config = entry?.config
                    val label = if (entry != null && config != null) {
                        VoiceCues.moveLabel(entry.exercise?.name ?: entry.exerciseId, config.moveType, config.reps, config.seconds)
                    } else {
                        ""
                    }
                    voice.speak("${event.itemIndex + 1}번째 운동, 다음 동작은 $label 입니다. ${event.sets}세트 시작합니다", flush = false)
                }

                // 횟수 카운트 사이에 응원 멘트를 넣지 않는다(카운트 타이밍 유지).
                is CourseEvent.HalfwayPoint -> Unit

                is CourseEvent.SetCompleted -> voice.speak(
                    character.voice.pick(character.voice.setDone, event.set)
                )

                is CourseEvent.RestStarted -> {
                    voice.speak(VoiceCues.restStartAnnouncement(event.seconds, upcomingMoveLabel()))
                }

                is CourseEvent.RestEnded -> voice.speak(
                    VoiceCues.restEndAnnouncement(upcomingMoveLabel()),
                    flush = true
                )

                is CourseEvent.CourseFinished -> Unit
            }
        }
    }

    DisposableEffect(Unit) {
        voice.init()
        view.keepScreenOn = true
        WorkoutTimerHub.publish(notificationInfo())
        WorkoutTimerService.start(context)
        onDispose {
            view.keepScreenOn = false
            WorkoutTimerService.stop(context)
            voice.release()
            metronome.release()
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(muted) { voice.muted = muted }

    // 알림의 [일시정지/계속]·[다음] 버튼.
    LaunchedEffect(engine) {
        WorkoutTimerHub.commands.collect { command ->
            when (command) {
                WorkoutTimerCommand.TOGGLE_PAUSE -> engine.togglePause()
                WorkoutTimerCommand.SKIP -> if (prepLeft <= 0) speak(engine.skipToNextSet())
            }
        }
    }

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
        voice.speak(VoiceCues.restEndAnnouncement(upcomingMoveLabel()), flush = true)
    }

    // 벽시계 기준 타이머.
    LaunchedEffect(engine) {
        val clock = WorkoutClock()
        clock.mark(SystemClock.elapsedRealtime())
        var lastSecond = -1L
        var lastRestCue = -1
        var lastNotifySecond = -1L
        while (true) {
            delay(100L)
            val now = SystemClock.elapsedRealtime()
            val running = prepLeft <= 0 && !engine.paused && engine.phase != CoursePhase.FINISHED
            val tick = clock.tick(now, running)
            if (running && tick.deltaMillis > 0L) {
                val events = engine.advance(tick.deltaMillis)
                if (events.isNotEmpty()) speak(events)
                if (engine.phase == CoursePhase.REST) {
                    val restLeft = engine.remainingRestSeconds
                    val cue = VoiceCues.restCountdownCue(restLeft)
                    if (cue != null && lastRestCue != restLeft) {
                        lastRestCue = restLeft
                        voice.speak(cue, flush = true)
                    }
                } else if (engine.phase == CoursePhase.FINISHED) {
                    lastRestCue = -1
                } else {
                    lastRestCue = -1
                    val second = engine.totalElapsedMillis / 1000
                    if (metronomeOn && engine.currentConfig?.moveType == MoveType.TIME && second != lastSecond) {
                        lastSecond = second
                        metronome.beep(emphasis = engine.remainingSecondsInSet % 10 == 0)
                    }
                }
                events.filterIsInstance<CourseEvent.CourseFinished>().lastOrNull()?.let {
                    result = CourseResult.from(routine, character, engine, isComplete = true)
                }
            }
            frame = now
            val second = now / 1000
            if (second != lastNotifySecond) {
                lastNotifySecond = second
                WorkoutTimerHub.publish(notificationInfo())
            }
        }
    }

    // 운동 중 상태를 3초마다 저장(이어하기).
    LaunchedEffect(engine) {
        val store = resumeStore ?: return@LaunchedEffect
        while (true) {
            delay(3000L)
            if (prepLeft > 0 || engine.phase == CoursePhase.FINISHED || result != null) continue
            store.save(
                ResumeState(
                    kind = ResumeState.KIND_COURSE,
                    characterId = character.id,
                    routineId = routine.id,
                    challengeId = challengeId.orEmpty(),
                    course = engine.snapshot(),
                    elapsedMillis = engine.totalElapsedMillis,
                    savedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    LaunchedEffect(result) {
        val finished = result ?: return@LaunchedEffect
        resumeStore?.clear()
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

            if (restored && engine.paused && prepLeft <= 0) {
                Spacer(Modifier.height(6.dp))
                Surface(color = Surface2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "🍵 이어하기 · ${engine.itemIndex + 1}번째 운동 ${engine.setIndex}세트 지점에서 멈춰 있어요. '계속하기'를 누르면 이어집니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Mint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (exercise != null) {
                // 가운데 영역만 스크롤해 조작 버튼이 항상 화면 아래에 남게 한다.
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ExerciseStage(
                            exercise = exercise,
                            character = character,
                            accent = accent,
                            source = source,
                            speed = config?.speed ?: 1f,
                            playing = StagePlayback.isPlaying(
                                prepLeft = prepLeft,
                                paused = engine.paused,
                                resting = engine.phase == CoursePhase.REST,
                                finished = engine.phase == CoursePhase.FINISHED
                            ),
                            cycleFraction = engine.cycleFraction,
                            paused = engine.paused && prepLeft <= 0 && engine.phase != CoursePhase.REST,
                            portraitVideo = portraitVideo,
                            resting = engine.phase == CoursePhase.REST,
                            restTitle = if (engine.isTransitionRest) "다음 운동 준비" else "휴식",
                            restSubtitle = upcomingMoveLabel().let { if (it.isBlank()) "" else "다음 동작 · $it" },
                            modifier = Modifier.fillMaxWidth()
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
                    resumeStore?.clear()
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

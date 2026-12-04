package com.homet.trainer.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainingSettings
import com.homet.trainer.data.VideoSource
import com.homet.trainer.session.ResumeState
import com.homet.trainer.session.ResumeStore
import com.homet.trainer.session.SessionConfig
import com.homet.trainer.session.SessionEngine
import com.homet.trainer.session.SessionEvent
import com.homet.trainer.session.SessionPhase
import com.homet.trainer.session.SessionSnapshot
import com.homet.trainer.timer.TimerPhase
import com.homet.trainer.timer.WorkoutClock
import com.homet.trainer.timer.WorkoutNotificationInfo
import com.homet.trainer.timer.WorkoutTimerCommand
import com.homet.trainer.timer.WorkoutTimerHub
import com.homet.trainer.timer.WorkoutTimerService
import com.homet.trainer.ui.motion.DanceStep
import com.homet.trainer.ui.motion.DanceSteps
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor
import kotlinx.coroutines.delay

/**
 * 트레이닝 실행 화면.
 * 준비 카운트다운 → 영상(또는 모션 가이드) + 자동 카운트/타이머 + 음성 응원 + 메트로놈
 * + 화면 꺼짐 방지 + 자세·호흡 가이드.
 *
 * 타이머는 벽시계(`SystemClock.elapsedRealtime`) 기준으로 흐르고, 화면이 꺼지거나 다른 앱으로
 * 가도 이어지도록 포그라운드 서비스([WorkoutTimerService])가 함께 뜬다(알림에서 일시정지·다음).
 */
@Composable
fun TrainingScreen(
    exercise: Exercise,
    character: TrainerCharacter,
    config: SessionConfig,
    settings: TrainingSettings,
    refreshToken: Int = 0,
    resumeSnapshot: SessionSnapshot? = null,
    resumeElapsedMillis: Long = 0L,
    resumeStore: ResumeStore? = null,
    onDone: (TrainingResult) -> Unit,
    onQuit: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val engine = remember(exercise.id, config) {
        SessionEngine(config).also { engine -> resumeSnapshot?.let { engine.restoreFrom(it) } }
    }
    val voice = remember { VoiceCoach(context) }
    val metronome = remember { Metronome() }
    val accent = accentColor(character.accent)
    val weightKg = settings.bodyWeightKg.toDouble()
    val restored = resumeSnapshot != null

    val source = remember(character.id, exercise.id, refreshToken) {
        ExerciseVideoRegistry.resolveSource(context, character.id, exercise.id)
    }
    // 9:16 세로 영상이면 세로 카드로 크게 보여 준다.
    val portraitVideo = (source as? VideoSource.Raw)
        ?.let { ExerciseVideoRegistry.isPortraitResource(context, it.resId) } == true

    val prepSeconds = remember { if (restored) 0 else settings.prepCountdownSeconds }
    var prepLeft by rememberSaveable { mutableIntStateOf(prepSeconds) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var metronomeOn by rememberSaveable { mutableStateOf(settings.metronomeEnabled) }
    var frame by remember { mutableLongStateOf(0L) }
    var elapsedTotal by remember { mutableLongStateOf(resumeElapsedMillis) }
    var result by remember { mutableStateOf<TrainingResult?>(null) }
    var showQuitDialog by remember { mutableStateOf(false) }

    // 댄스 기본 동작 분할 연습 — null이면 '전체' 동작.
    val danceSteps = remember(exercise.id) { DanceSteps.forExercise(exercise.id) }
    var stepId by rememberSaveable(exercise.id) { mutableStateOf<String?>(null) }
    val selectedStep: DanceStep? = danceSteps.firstOrNull { it.id == stepId }
    // 스텝 칩은 접어 두고, 펼쳤을 때만 카운터 아래에 붙는다(한눈 조작 우선).
    var showSteps by rememberSaveable(exercise.id) { mutableStateOf(false) }

    // 손을 쓰지 않고도 이어서 할 수 있게 다음 세트 안내 문구를 미리 만들어 둔다.
    val nextSetLabel = VoiceCues.moveLabel(exercise.name, config.moveType, config.reps, config.seconds)

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun notificationInfo(): WorkoutNotificationInfo {
        val phase = when {
            engine.phase == SessionPhase.FINISHED -> TimerPhase.FINISHED
            engine.phase == SessionPhase.REST -> TimerPhase.REST
            else -> TimerPhase.WORK
        }
        val repsDone = if (config.moveType == MoveType.REPS) engine.repsInSet else 0
        val secondsLeft = if (phase == TimerPhase.REST) engine.remainingRestSeconds else engine.remainingSecondsInSet
        return WorkoutNotificationInfo(
            moveName = exercise.name,
            setIndex = engine.currentSet,
            totalSets = config.sets,
            phase = phase,
            reps = repsDone,
            targetReps = if (config.moveType == MoveType.REPS) config.reps else 0,
            secondsLeft = secondsLeft,
            nextMoveLabel = nextSetLabel,
            paused = engine.paused || prepLeft > 0,
            progressPercent = (engine.totalProgress * 100).toInt()
        )
    }

    fun speak(events: List<SessionEvent>) {
        events.forEach { event ->
            when (event) {
                is SessionEvent.RepCounted -> {
                    // 횟수 카운트 구간에는 숫자만 읽는다. 사이에 다른 멘트를 끼우면
                    // TTS 대기열 때문에 다음 숫자가 밀려서 카운트 타이밍이 틀어진다.
                    voice.speak(VoiceCoach.koreanCount(event.count), flush = true)
                    if (metronomeOn) metronome.beep()
                }

                is SessionEvent.TimeMilestone -> {
                    voice.speak("${event.remainingSeconds}초 남았어요")
                    if (metronomeOn) metronome.beep(emphasis = true)
                }

                // 절반·마지막 두 개 응원은 횟수 카운트 사이에 끼어들어 박자를 밀리게 하므로
                // 음성으로 읽지 않는다(세트 완료·휴식 안내는 그대로 유지).
                SessionEvent.HalfwayPoint -> Unit
                SessionEvent.LastTwo -> Unit
                is SessionEvent.SetCompleted -> voice.speak(character.voice.pick(character.voice.setDone, event.set))
                is SessionEvent.RestStarted -> voice.speak(
                    VoiceCues.restStartAnnouncement(event.seconds, nextSetLabel)
                )
                is SessionEvent.RestEnded -> voice.speak(VoiceCues.restEndAnnouncement(nextSetLabel), flush = true)
                is SessionEvent.SessionFinished -> Unit
            }
        }
    }

    // 트레이닝 화면이 떠 있는 동안 화면이 꺼지지 않게 하고, 타이머는 포그라운드 서비스로 살려 둔다.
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

    // 알림의 [일시정지/계속]·[다음] 버튼이 엔진을 조작한다.
    LaunchedEffect(engine) {
        WorkoutTimerHub.commands.collect { command ->
            when (command) {
                WorkoutTimerCommand.TOGGLE_PAUSE -> engine.togglePause()
                WorkoutTimerCommand.SKIP -> if (prepLeft <= 0) speak(engine.skipToNextSet())
            }
        }
    }

    // 시작 전 준비 카운트다운(끄기 가능). 이어하기는 바로 이어 간다.
    LaunchedEffect(prepSeconds) {
        if (prepSeconds <= 0) {
            prepLeft = 0
            return@LaunchedEffect
        }
        voice.speak("${prepSeconds}초 뒤에 시작합니다. 자세를 준비하세요", flush = true)
        delay(700)
        for (remaining in prepSeconds downTo 1) {
            prepLeft = remaining
            voice.speak(VoiceCoach.koreanCount(remaining), flush = true)
            delay(1000)
        }
        prepLeft = 0
        voice.speak(VoiceCues.restEndAnnouncement(nextSetLabel), flush = true)
    }

    // 벽시계 기준 타이머 — 화면이 꺼져도 포그라운드 서비스가 프로세스를 살려 두어 계속 흐른다.
    LaunchedEffect(engine) {
        val clock = WorkoutClock()
        clock.mark(SystemClock.elapsedRealtime())
        var lastRestCue = -1
        var lastNotifySecond = -1L
        while (true) {
            delay(100L)
            val now = SystemClock.elapsedRealtime()
            val running = prepLeft <= 0 && !engine.paused && engine.phase != SessionPhase.FINISHED
            val tick = clock.tick(now, running)
            if (running && tick.deltaMillis > 0L) {
                elapsedTotal += tick.deltaMillis
                val events = engine.advance(tick.deltaMillis)
                if (events.isNotEmpty()) speak(events)
                if (engine.phase == SessionPhase.REST) {
                    val restLeft = engine.remainingRestSeconds
                    val cue = VoiceCues.restCountdownCue(restLeft)
                    if (cue != null && lastRestCue != restLeft) {
                        lastRestCue = restLeft
                        voice.speak(cue, flush = true)
                    }
                } else if (engine.phase == SessionPhase.WORK) {
                    lastRestCue = -1
                    // 시간형은 1초마다 메트로놈 박자를 준다.
                    if (metronomeOn && config.moveType == MoveType.TIME &&
                        (elapsedTotal / 1000) != ((elapsedTotal - tick.deltaMillis) / 1000)
                    ) {
                        metronome.beep(emphasis = engine.remainingSecondsInSet % 10 == 0)
                    }
                }
                events.filterIsInstance<SessionEvent.SessionFinished>().lastOrNull()?.let { fin ->
                    result = TrainingResult(
                        exercise = exercise,
                        character = character,
                        config = config,
                        completedSets = fin.completedSets,
                        elapsedMillis = elapsedTotal,
                        isComplete = true
                    )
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

    // 운동 중 상태를 3초마다 저장한다(앱이 꺼져도 '이어하기'로 살아난다).
    LaunchedEffect(engine) {
        val store = resumeStore ?: return@LaunchedEffect
        while (true) {
            delay(3000L)
            if (prepLeft > 0 || engine.phase == SessionPhase.FINISHED || result != null) continue
            store.save(
                ResumeState(
                    kind = ResumeState.KIND_WORKOUT,
                    characterId = character.id,
                    exerciseId = exercise.id,
                    config = config,
                    session = engine.snapshot(),
                    elapsedMillis = elapsedTotal,
                    savedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    LaunchedEffect(result) {
        val finished = result ?: return@LaunchedEffect
        resumeStore?.clear()
        voice.speak(character.voice.pick(character.voice.finish, finished.completedSets))
        delay(1500)
        onDone(finished)
    }

    @Suppress("UNUSED_VARIABLE")
    val frameTick = frame

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {
            TrainingTopBar(
                title = exercise.name,
                subtitle = "${character.name} · ${exercise.defaultGoalLabel} 기준",
                accent = accent,
                muted = muted,
                metronomeOn = metronomeOn,
                onToggleMute = { muted = !muted },
                onToggleMetronome = { metronomeOn = !metronomeOn },
                onClose = { showQuitDialog = true }
            )

            if (restored && engine.paused && prepLeft <= 0) {
                Surface(color = Surface2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "🍵 이어하기 · ${engine.currentSet}세트 ${engine.repsInSet}회 지점에서 멈춰 있어요. 아래 '계속하기'를 누르면 이어집니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Mint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            // 내용이 길어도 하단 조작 버튼은 항상 보이도록 가운데 영역만 스크롤한다.
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    ExerciseStage(
                        exercise = exercise,
                        character = character,
                        accent = accent,
                        source = source,
                        speed = config.speed,
                        playing = StagePlayback.isPlaying(
                            prepLeft = prepLeft,
                            paused = engine.paused,
                            resting = engine.phase == SessionPhase.REST,
                            finished = engine.phase == SessionPhase.FINISHED
                        ),
                        cycleFraction = engine.cycleFraction,
                        paused = engine.paused && prepLeft <= 0 && engine.phase != SessionPhase.REST,
                        portraitVideo = portraitVideo,
                        resting = engine.phase == SessionPhase.REST,
                        restTitle = "휴식",
                        restSubtitle = if (nextSetLabel.isBlank()) "" else "다음 동작 · $nextSetLabel",
                        motionScript = selectedStep?.script,
                        motionCaption = selectedStep?.rhythm,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (prepLeft > 0) {
                        CountdownOverlay(number = prepLeft, label = "곧 시작합니다", accent = accent)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 카운터는 무대 바로 아래에 둔다 — 스텝 칩을 펼쳐도 숫자가 화면에서 밀리지 않는다.
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (engine.phase == SessionPhase.REST) {
                        RestPanel(
                            remainingSeconds = engine.remainingRestSeconds,
                            nextSet = (engine.currentSet + 1).coerceAtMost(config.sets),
                            totalSets = config.sets,
                            accent = accent,
                            onSkip = { speak(engine.skipRest()) }
                        )
                    } else {
                        WorkCounter(
                            exercise = exercise,
                            targetReps = config.reps,
                            reps = engine.repsInSet,
                            remainingSeconds = engine.remainingSecondsInSet,
                            accent = accent
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${engine.currentSet} / ${config.sets} 세트",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = SessionConfig.speedLabel(config.speed),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { engine.totalProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = accent,
                    trackColor = Surface2
                )

                if (danceSteps.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    DanceStepPractice(
                        steps = danceSteps,
                        selected = selectedStep,
                        speed = config.speed,
                        accent = accent,
                        expanded = showSteps,
                        onToggle = { showSteps = !showSteps },
                        onSelect = { step ->
                            stepId = step?.id
                            if (step != null) voice.speak("${step.name} 스텝만 연습합니다", flush = true)
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))
                TipCard(exercise = exercise, step = selectedStep)
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(10.dp))

            TrainingControls(
                paused = engine.paused,
                accent = accent,
                onTogglePause = { engine.togglePause() },
                onNextSet = { speak(engine.skipToNextSet()) }
            )

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showQuitDialog) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            containerColor = Surface1,
            title = { Text("운동을 끝낼까요?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = if (engine.completedSets > 0) "지금까지 한 ${engine.completedSets}세트는 기록에 남겨요." else "아직 완료한 세트가 없어요.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    resumeStore?.clear()
                    val done = engine.completedSets
                    if (done > 0) {
                        result = TrainingResult(
                            exercise = exercise,
                            character = character,
                            config = config,
                            completedSets = done,
                            elapsedMillis = elapsedTotal,
                            isComplete = false
                        )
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
private fun TrainingTopBar(
    title: String,
    subtitle: String,
    accent: Color,
    muted: Boolean,
    metronomeOn: Boolean,
    onToggleMute: () -> Unit,
    onToggleMetronome: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        RoundIconButton(onClick = onToggleMetronome, background = if (metronomeOn) accent.copy(alpha = 0.22f) else Surface1) {
            Text(if (metronomeOn) "🎵" else "🎶", fontSize = 19.sp)
        }
        Spacer(Modifier.width(8.dp))
        RoundIconButton(onClick = onToggleMute) {
            Text(if (muted) "🔇" else "🔊", fontSize = 20.sp)
        }
        Spacer(Modifier.width(8.dp))
        RoundIconButton(onClick = onClose, background = Surface2) {
            Text("✕", fontSize = 20.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RoundIconButton(
    onClick: () -> Unit,
    background: Color = Surface1,
    content: @Composable () -> Unit
) {
    Surface(onClick = onClick, shape = CircleShape, color = background, modifier = Modifier.size(48.dp)) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

/** 자세 팁 + 호흡법 한 줄 가이드. 댄스 스텝을 골랐으면 그 스텝의 박자·자세 팁을 보여 준다. */
@Composable
fun TipCard(exercise: Exercise, modifier: Modifier = Modifier, step: DanceStep? = null) {
    Surface(color = Surface1, shape = RoundedCornerShape(18.dp), modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            if (step != null) {
                Text(
                    text = "🥁 ${step.name} · ${step.rhythm}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Mint
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• ${step.tip}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "• " + (exercise.formPoints.firstOrNull() ?: "천천히, 자세를 유지하며 따라 해 보세요"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "🫁 " + exercise.breathingTip.ifBlank { "숨을 참지 말고 편하게 호흡하세요" },
                style = MaterialTheme.typography.bodyMedium,
                color = Mint
            )
            if (!exercise.lowBackNote.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "🩺 " + exercise.lowBackNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarnAmber
                )
            }
        }
    }
}

/**
 * 댄스 기본 동작 분할 연습 칩 줄('전체' + 스텝별).
 * 스텝을 고르면 무대가 그 스텝의 모션 가이드로 바뀌고, 고른 속도(0.75x / 1.0x / 1.25x)로 계속 반복한다.
 */
@Composable
private fun DanceStepPractice(
    steps: List<DanceStep>,
    selected: DanceStep?,
    speed: Float,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (DanceStep?) -> Unit
) {
    Surface(color = Surface1, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💃 기본 동작 연습",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (expanded) "접기 ▴" else "${steps.size}단계 ▾",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
            }
            if (!expanded) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (selected != null) "${selected.name} 스텝만 반복 중" else "스텝을 골라 그 동작만 반복하며 익혀요",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                return@Column
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    StepChip(
                        label = "전체 동작",
                        selected = selected == null,
                        accent = accent,
                        onClick = { onSelect(null) }
                    )
                }
                items(steps, key = { it.id }) { step ->
                    StepChip(
                        label = step.name,
                        selected = selected?.id == step.id,
                        accent = accent,
                        onClick = { onSelect(step) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (selected != null) {
                Text(
                    text = "🥁 ${selected.rhythm}",
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "• ${selected.tip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "${SessionConfig.speedLabel(speed)} 속도로 계속 반복해요",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun StepChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) accent else Surface2
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color(0xFF06231C) else TextMuted,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
internal fun WorkCounter(
    exercise: Exercise,
    targetReps: Int,
    reps: Int,
    remainingSeconds: Int,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (exercise.moveType == MoveType.REPS) "현재 횟수" else "남은 시간",
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = if (exercise.moveType == MoveType.REPS) "$reps" else "$remainingSeconds",
                style = MaterialTheme.typography.displayLarge,
                color = accent
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (exercise.moveType == MoveType.REPS) "/ $targetReps 회" else "초",
                style = MaterialTheme.typography.headlineSmall,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }
    }
}

@Composable
internal fun RestPanel(
    remainingSeconds: Int,
    nextSet: Int,
    totalSets: Int,
    accent: Color,
    onSkip: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("휴식", style = MaterialTheme.typography.labelLarge, color = WarnAmber)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "$remainingSeconds",
            style = MaterialTheme.typography.displayLarge,
            color = WarnAmber
        )
        Text(
            text = "다음은 $nextSet / $totalSets 세트",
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

@Composable
private fun TrainingControls(
    paused: Boolean,
    accent: Color,
    onTogglePause: () -> Unit,
    onNextSet: () -> Unit
) {
    Column {
        Button(
            onClick = onTogglePause,
            modifier = Modifier.fillMaxWidth().height(62.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF06231C))
        ) {
            Text(
                text = if (paused) "계속하기" else "일시정지",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onNextSet,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Surface1, contentColor = MaterialTheme.colorScheme.onSurface)
        ) {
            Text("다음 세트로 넘어가기", style = MaterialTheme.typography.titleSmall)
        }
    }
}

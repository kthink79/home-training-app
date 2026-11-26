package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.audio.VoiceCoach
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.session.SessionConfig
import com.homet.trainer.session.SessionEngine
import com.homet.trainer.session.SessionEvent
import com.homet.trainer.session.SessionPhase
import com.homet.trainer.ui.motion.MotionGuide
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor
import kotlinx.coroutines.delay

/**
 * 트레이닝 실행 화면.
 * 영상(또는 모션 가이드) + 자동 카운트/타이머 + 음성 응원 + 일시정지·다음 세트·종료.
 */
@Composable
fun TrainingScreen(
    exercise: Exercise,
    character: TrainerCharacter,
    config: SessionConfig,
    onDone: (TrainingResult) -> Unit,
    onQuit: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val engine = remember(exercise.id, config) { SessionEngine(config) }
    val voice = remember { VoiceCoach(context) }
    val accent = accentColor(character.accent)
    val rawResId = remember(character.id, exercise.id) {
        ExerciseVideoRegistry.rawResId(context, character.id, exercise.id)
    }

    var muted by rememberSaveable { mutableStateOf(false) }
    var frame by remember { mutableLongStateOf(0L) }
    var elapsedTotal by remember { mutableLongStateOf(0L) }
    var result by remember { mutableStateOf<TrainingResult?>(null) }
    var showQuitDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        voice.init()
        onDispose { voice.release() }
    }
    LaunchedEffect(muted) { voice.muted = muted }

    fun speak(events: List<SessionEvent>) {
        events.forEach { event ->
            when (event) {
                is SessionEvent.RepCounted -> voice.speak(VoiceCoach.koreanCount(event.count), flush = true)
                is SessionEvent.TimeMilestone -> voice.speak("${event.remainingSeconds}초 남았어요")
                SessionEvent.HalfwayPoint -> voice.speak(character.voice.pick(character.voice.halfway, engine.currentSet))
                SessionEvent.LastTwo -> voice.speak(character.voice.pick(character.voice.lastTwo, engine.currentSet))
                is SessionEvent.SetCompleted -> voice.speak(character.voice.pick(character.voice.setDone, event.set))
                is SessionEvent.RestStarted -> voice.speak("${event.seconds}초 쉬어요. " + character.voice.pick(character.voice.restStart, event.seconds))
                is SessionEvent.RestEnded -> voice.speak(character.voice.pick(character.voice.restEnd, event.nextSet))
                is SessionEvent.SessionFinished -> Unit
            }
        }
    }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        var lastUiNanos = 0L
        var lastRestCue = -1
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val delta = ((now - lastNanos) / 1_000_000L).coerceIn(0L, 100L)
                    if (!engine.paused && engine.phase != SessionPhase.FINISHED) {
                        elapsedTotal += delta
                        val events = engine.advance(delta)
                        if (events.isNotEmpty()) speak(events)
                        if (engine.phase == SessionPhase.REST) {
                            val restLeft = engine.remainingRestSeconds
                            if (restLeft == 10 && lastRestCue != 10) {
                                lastRestCue = 10
                                voice.speak("10초 남았어요")
                            } else if (restLeft == 3 && lastRestCue != 3) {
                                lastRestCue = 3
                                voice.speak("곧 시작해요")
                            }
                        } else if (engine.phase == SessionPhase.WORK) {
                            lastRestCue = -1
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
        voice.speak(character.voice.pick(character.voice.finish, finished.completedSets))
        delay(1500)
        onDone(finished)
    }

    // frame 을 읽어 매 프레임 화면을 갱신한다.
    @Suppress("UNUSED_VARIABLE")
    val frameTick = frame

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
        ) {
            TrainingTopBar(
                title = exercise.name,
                subtitle = character.name,
                accent = accent,
                muted = muted,
                onToggleMute = { muted = !muted },
                onClose = { showQuitDialog = true }
            )

            Spacer(Modifier.height(8.dp))

            TrainingStage(
                exercise = exercise,
                character = character,
                accent = accent,
                rawResId = rawResId,
                speed = config.speed,
                playing = !engine.paused && engine.phase != SessionPhase.FINISHED,
                cycleFraction = engine.cycleFraction,
                paused = engine.paused
            )

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${engine.currentSet} / ${config.sets} 세트",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = SessionConfig.speedLabel(config.speed),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { engine.totalProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = Surface2
            )

            Spacer(Modifier.height(20.dp))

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

            Spacer(Modifier.weight(1f))

            Surface(color = Surface1, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = exercise.formPoints.firstOrNull() ?: "천천히, 자세를 유지하며 따라 해 보세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            TrainingControls(
                paused = engine.paused,
                accent = accent,
                onTogglePause = { engine.togglePause() },
                onNextSet = { speak(engine.skipToNextSet()) },
                onQuit = { showQuitDialog = true }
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
    onToggleMute: () -> Unit,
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
        RoundIconButton(onClick = onToggleMute) {
            Text(if (muted) "🔇" else "🔊", fontSize = 20.sp)
        }
        Spacer(Modifier.width(10.dp))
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

@Composable
private fun TrainingStage(
    exercise: Exercise,
    character: TrainerCharacter,
    accent: Color,
    rawResId: Int,
    speed: Float,
    playing: Boolean,
    cycleFraction: Float,
    paused: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(listOf(Surface2, Color(0xFF0A1014)))
            )
    ) {
        if (rawResId != 0) {
            LoopVideo(
                rawResId = rawResId,
                speed = speed,
                playing = playing,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            MotionGuide(
                exerciseId = exercise.id,
                accent = accent,
                phase = cycleFraction,
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Pill(
                text = "${character.emoji} ${character.name}",
                color = accent,
                filled = true
            )
            Pill(
                text = if (rawResId != 0) "영상 ${"%.2f".format(speed).trimEnd('0').trimEnd('.')}x" else "모션 가이드",
                color = if (rawResId != 0) Mint else TextMuted
            )
        }

        if (paused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "일시정지",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }
        }

        if (rawResId == 0) {
            Text(
                text = exercise.formPoints.firstOrNull().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WorkCounter(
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
private fun RestPanel(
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
    onNextSet: () -> Unit,
    onQuit: () -> Unit
) {
    Column {
        Button(
            onClick = onTogglePause,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF06231C))
        ) {
            Text(
                text = if (paused) "계속하기" else "일시정지",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onNextSet,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface1, contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text("다음 세트", style = MaterialTheme.typography.titleSmall)
            }
            Button(
                onClick = onQuit,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface1, contentColor = TextMuted)
            ) {
                Text("종료", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

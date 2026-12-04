package com.homet.trainer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.TrainerCharacters
import com.homet.trainer.session.SessionConfig
import com.homet.trainer.ui.motion.DanceSteps
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor

/**
 * 운동 & 캐릭터 설정 시트.
 * 캐릭터 · 세트/횟수(시간) · 속도 · 휴식을 정하고 시작한다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupSheet(
    exercise: Exercise,
    quietMode: Boolean,
    videoVersion: Int = 0,
    onDismiss: () -> Unit,
    onStart: (TrainerCharacter, SessionConfig) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = androidx.compose.ui.platform.LocalContext.current
    // 이 종목 영상이 들어 있는 캐릭터를 먼저 보여 준다(예: 셔플 댄스 → 루미나 영상).
    var characterId by remember {
        mutableStateOf(ExerciseVideoRegistry.defaultCharacterFor(exercise.id) ?: TrainerCharacters.mint.id)
    }
    var sets by remember { mutableIntStateOf(3) }
    var reps by remember { mutableIntStateOf(exercise.defaultReps.coerceIn(SessionConfig.MIN_REPS, SessionConfig.MAX_REPS)) }
    var seconds by remember { mutableIntStateOf(exercise.defaultSeconds.coerceIn(SessionConfig.MIN_SECONDS, SessionConfig.MAX_SECONDS)) }
    var restSeconds by remember { mutableIntStateOf(30) }
    var speedIndex by remember { mutableIntStateOf(1) }

    val character = TrainerCharacters.byId(characterId)
    val videoSource = remember(character.id, exercise.id, videoVersion) {
        ExerciseVideoRegistry.resolveSource(context, character.id, exercise.id)
    }
    val hasVideo = videoSource.hasVideo
    val accent = accentColor(character.accent)
    val danceSteps = remember(exercise.id) { DanceSteps.forExercise(exercise.id) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface1,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 46.dp, height = 5.dp)
                    .background(Surface2, RoundedCornerShape(50))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 18.dp)
                .navigationBarsPadding()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.name, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${exercise.group.label} · ${exercise.equipment.label} · ${exercise.targets} · ${exercise.moveType.label}형",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
                Pill(text = exercise.defaultGoalLabel)
            }

            Spacer(Modifier.height(16.dp))

            Surface(color = Surface2, shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("자세 포인트", style = MaterialTheme.typography.titleSmall, color = Mint)
                    Spacer(Modifier.height(6.dp))
                    exercise.formPoints.take(3).forEach { point ->
                        Text(
                            text = "• $point",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "🫁 " + exercise.breathingTip.ifBlank { "숨을 참지 말고 편하게 호흡하세요" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Mint
                    )
                    if (!exercise.lowBackNote.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "🩺 " + exercise.lowBackNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarnAmber
                        )
                    }
                }
            }

            if (quietMode && exercise.quietAlternative != null) {
                Spacer(Modifier.height(10.dp))
                Surface(color = WarnAmber.copy(alpha = 0.12f), shape = RoundedCornerShape(18.dp)) {
                    Text(
                        text = "🤫 무소음 대체: ${exercise.quietAlternative}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarnAmber,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (danceSteps.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Surface(color = Mint.copy(alpha = 0.10f), shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "💃 기본 동작 ${danceSteps.size}단계 · 트레이닝 화면에서 스텝별 반복 연습",
                            style = MaterialTheme.typography.titleSmall,
                            color = Mint
                        )
                        Spacer(Modifier.height(6.dp))
                        danceSteps.forEachIndexed { index, step ->
                            Text(
                                text = "${index + 1}. ${step.name} — ${step.rhythm}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionLabel("코치 캐릭터")
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(TrainerCharacters.all, key = { it.id }) { c ->
                    CharacterCard(
                        character = c,
                        selected = c.id == character.id,
                        onClick = { characterId = c.id }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Surface(
                color = if (hasVideo) Mint.copy(alpha = 0.12f) else Surface2,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (hasVideo) {
                        "${character.name}의 ${exercise.name} ${ExerciseVideoRegistry.sourceLabel(videoSource)}으로 진행해요 (속도에 맞춰 재생)"
                    } else {
                        "${character.name} 영상은 준비 중이에요. 지금은 움직이는 모션 가이드로 진행해요."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasVideo) Mint else TextMuted,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionLabel("운동 설정")
            Spacer(Modifier.height(6.dp))

            BigStepper(
                label = "세트 수",
                value = "$sets 세트",
                onMinus = { if (sets > SessionConfig.MIN_SETS) sets-- },
                onPlus = { if (sets < SessionConfig.MAX_SETS) sets++ },
                minusEnabled = sets > SessionConfig.MIN_SETS,
                plusEnabled = sets < SessionConfig.MAX_SETS,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            if (exercise.moveType == MoveType.REPS) {
                BigStepper(
                    label = "세트당 횟수",
                    value = "$reps 회",
                    onMinus = { if (reps > SessionConfig.MIN_REPS) reps-- },
                    onPlus = { if (reps < SessionConfig.MAX_REPS) reps++ },
                    minusEnabled = reps > SessionConfig.MIN_REPS,
                    plusEnabled = reps < SessionConfig.MAX_REPS,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                BigStepper(
                    label = "버티기 시간",
                    value = "$seconds 초",
                    onMinus = { if (seconds > SessionConfig.MIN_SECONDS) seconds -= 5 },
                    onPlus = { if (seconds < SessionConfig.MAX_SECONDS) seconds += 5 },
                    minusEnabled = seconds > SessionConfig.MIN_SECONDS,
                    plusEnabled = seconds < SessionConfig.MAX_SECONDS,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            Text("동작 속도", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SessionConfig.SPEED_OPTIONS.forEachIndexed { index, speed ->
                    val selected = index == speedIndex
                    Surface(
                        onClick = { speedIndex = index },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) Mint else Surface2,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "%.2fx".format(speed).replace(".00", ""),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) Color(0xFF06231C) else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when (index) {
                                    0 -> "느리게"
                                    1 -> "보통"
                                    else -> "빠르게"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) Color(0xFF06231C) else TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            BigStepper(
                label = "세트 간 휴식",
                value = "$restSeconds 초",
                onMinus = { if (restSeconds > 10) restSeconds -= 5 },
                onPlus = { if (restSeconds < SessionConfig.MAX_REST) restSeconds += 5 },
                minusEnabled = restSeconds > 10,
                plusEnabled = restSeconds < SessionConfig.MAX_REST,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface2, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("예상 소요", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                Text(
                    text = estimateDuration(exercise, sets, reps, seconds, speedIndex, restSeconds),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    onStart(
                        character,
                        SessionConfig(
                            moveType = exercise.moveType,
                            sets = sets,
                            reps = reps,
                            seconds = seconds,
                            speed = SessionConfig.SPEED_OPTIONS[speedIndex],
                            restSeconds = restSeconds
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(62.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF06231C)
                )
            ) {
                Text(
                    text = "${character.name}와 ${exercise.name} 시작",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CharacterCard(character: TrainerCharacter, selected: Boolean, onClick: () -> Unit) {
    val accent = accentColor(character.accent)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else Surface2,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else Color.Transparent),
        modifier = Modifier.width(132.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier.size(44.dp).background(accent.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(character.emoji, fontSize = 22.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(character.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = character.role,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1
            )
            Spacer(Modifier.height(8.dp))
            if (character.hasVideo) {
                Pill(text = "영상 있음", color = accent)
            } else {
                Pill(text = "영상 준비중", color = TextMuted)
            }
        }
    }
}

/** 대략적인 총 소요 시간 문자열. */
private fun estimateDuration(
    exercise: Exercise,
    sets: Int,
    reps: Int,
    seconds: Int,
    speedIndex: Int,
    restSeconds: Int
): String {
    val speed = SessionConfig.SPEED_OPTIONS[speedIndex]
    val workMillis = if (exercise.moveType == MoveType.REPS) {
        sets * reps * (SessionConfig.BASE_REP_CYCLE_MILLIS / speed).toLong()
    } else {
        sets * seconds * 1000L
    }
    val restMillis = (sets - 1).coerceAtLeast(0) * restSeconds * 1000L
    val totalSeconds = ((workMillis + restMillis) / 1000).toInt()
    val minutes = totalSeconds / 60
    val rest = totalSeconds % 60
    return if (minutes > 0) "${minutes}분 ${rest}초" else "${rest}초"
}

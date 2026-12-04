package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Equipment
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseCatalog
import com.homet.trainer.data.MuscleGroup
import com.homet.trainer.data.WorkoutRecords
import com.homet.trainer.data.WorkoutStats
import com.homet.trainer.session.ResumeState
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.MintDark
import com.homet.trainer.ui.theme.OutlineSoft
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber

/**
 * 홈: 오늘 현황 + 부위/장비/허리 필터 + 운동 카드.
 */
@Composable
fun HomeScreen(
    records: WorkoutRecords,
    quietMode: Boolean,
    onQuietModeChange: (Boolean) -> Unit,
    refreshKey: Int,
    contentPadding: PaddingValues,
    resume: ResumeState? = null,
    onResume: () -> Unit = {},
    onDiscardResume: () -> Unit = {},
    onOpenChallenges: () -> Unit = {},
    onPickExercise: (Exercise) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVideoManager: () -> Unit
) {
    var groupName by rememberSaveable { mutableStateOf<String?>(null) }
    var equipmentName by rememberSaveable { mutableStateOf<String?>(null) }
    var lowBackOnly by rememberSaveable { mutableStateOf(false) }

    val selectedGroup = groupName?.let { runCatching { MuscleGroup.valueOf(it) }.getOrNull() }
    val selectedEquipment = equipmentName?.let { runCatching { Equipment.valueOf(it) }.getOrNull() }
    val exercises = remember(selectedGroup, selectedEquipment, lowBackOnly) {
        ExerciseCatalog.filtered(selectedGroup, selectedEquipment, lowBackOnly)
    }

    val summary = remember(refreshKey) { records.daySummary() }
    val streak = remember(refreshKey) { WorkoutStats.streak(records.allDates()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HomeHeader(onOpenSettings = onOpenSettings) }

        item {
            TodayCard(
                exerciseCount = summary.exerciseCount,
                totalSets = summary.totalSets,
                kcal = summary.kcal,
                streak = streak
            )
        }

        if (resume != null) {
            item {
                ResumeCard(resume = resume, onResume = onResume, onDiscard = onDiscardResume)
            }
        }

        item {
            Surface(
                onClick = onOpenChallenges,
                shape = RoundedCornerShape(22.dp),
                color = Surface1,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏅", fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("30일 챌린지", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "허리·코어 10분 · 직장인 어깨·목 풀기 · 전신 근력 30일",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Text("›", style = MaterialTheme.typography.headlineSmall, color = TextMuted)
                }
            }
        }

        item {
            QuietModeCard(quietMode = quietMode, onQuietModeChange = onQuietModeChange)
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GroupChip(
                        label = "전체 부위",
                        selected = selectedGroup == null,
                        onClick = { groupName = null }
                    )
                }
                items(MuscleGroup.entries.toList()) { group ->
                    GroupChip(
                        label = "${group.emoji} ${group.label}",
                        selected = selectedGroup == group,
                        onClick = { groupName = group.name }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GroupChip(
                        label = "전체 장비",
                        selected = selectedEquipment == null,
                        onClick = { equipmentName = null }
                    )
                }
                items(Equipment.entries.toList()) { equipment ->
                    GroupChip(
                        label = "${equipment.emoji} ${equipment.label}",
                        selected = selectedEquipment == equipment,
                        onClick = { equipmentName = equipment.name }
                    )
                }
                item {
                    GroupChip(
                        label = "🩺 허리 부담 적은",
                        selected = lowBackOnly,
                        onClick = { lowBackOnly = !lowBackOnly },
                        selectedColor = WarnAmber
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("${exercises.size}종 운동 · 전체 ${ExerciseCatalog.totalCount}종")
                Text(
                    text = when {
                        quietMode -> "무소음 대체 동작 표시 중"
                        lowBackOnly -> "허리 부담 적은 종목만"
                        selectedEquipment != null -> "${selectedEquipment.label} 운동만"
                        else -> "카드를 눌러 시작"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (quietMode || lowBackOnly) Mint else TextMuted
                )
            }
        }

        if (exercises.isEmpty()) {
            item {
                Surface(color = Surface1, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "이 조합에 맞는 운동이 없어요. 필터를 하나 풀어 보세요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        }

        items(exercises, key = { it.id }) { exercise ->
            ExerciseCard(
                exercise = exercise,
                quietMode = quietMode,
                onClick = { onPickExercise(exercise) }
            )
        }

        item {
            Surface(
                onClick = onOpenVideoManager,
                shape = RoundedCornerShape(20.dp),
                color = Surface1,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎬", fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("영상 관리", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "폰의 .mp4 를 {캐릭터}_{운동}.mp4 이름으로 바로 연결",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Text("›", style = MaterialTheme.typography.headlineSmall, color = TextMuted)
                }
            }
        }

        item {
            Text(
                text = "영상 파일명 규칙은 {캐릭터ID}_{운동ID}.mp4 (예: mint_squat.mp4) 이에요. " +
                    "Game Video Studio 에서 만든 파일을 그대로 가져올 수 있어요.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ResumeCard(resume: ResumeState, onResume: () -> Unit, onDiscard: () -> Unit) {
    val title = if (resume.isCourse) "코스 이어하기" else "운동 이어하기"
    val detail = if (resume.isCourse) {
        val snapshot = resume.course
        "${snapshot?.itemIndex?.plus(1) ?: 1}번째 운동 ${snapshot?.setIndex ?: 1}세트 지점에서 멈췄어요"
    } else {
        val snapshot = resume.session
        "${snapshot?.currentSet ?: 1}세트 ${snapshot?.repsInSet ?: 0}회 지점에서 멈췄어요"
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(Mint.copy(alpha = 0.22f), Surface1)),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(18.dp)
    ) {
        Column {
            Text("⏱ $title", style = MaterialTheme.typography.titleMedium, color = Mint)
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onResume,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Mint,
                        contentColor = Color(0xFF06231C)
                    )
                ) {
                    Text("이어서 하기", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = onDiscard) { Text("지우기", color = TextMuted) }
            }
        }
    }
}

@Composable
private fun HomeHeader(onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "홈트 코치",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "맨몸 ${ExerciseCatalog.byEquipment(Equipment.BODYWEIGHT).size}종 + 아령 ${ExerciseCatalog.dumbbells.size}종 + 댄스 4종",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        Surface(onClick = onOpenSettings, shape = CircleShape, color = Surface1, modifier = Modifier.size(52.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text("⚙️", fontSize = 22.sp)
            }
        }
    }
}

@Composable
private fun TodayCard(exerciseCount: Int, totalSets: Int, kcal: Int, streak: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(MintDark, Surface1)),
                shape = RoundedCornerShape(26.dp)
            )
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("오늘 완료", style = MaterialTheme.typography.labelMedium, color = Mint)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (totalSets == 0) "아직 기록이 없어요" else "$exerciseCount 개 운동 · $totalSets 세트",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (totalSets == 0) {
                        "첫 운동을 가볍게 시작해 볼까요?"
                    } else {
                        "예상 ${kcal} kcal · 연속 ${streak}일째"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .background(Mint.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (streak > 0) "🔥" else "$exerciseCount",
                        style = if (streak > 0) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
                        color = Mint
                    )
                    Text(
                        text = if (streak > 0) "${streak}일 연속" else "운동",
                        style = MaterialTheme.typography.labelSmall,
                        color = Mint.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuietModeCard(quietMode: Boolean, onQuietModeChange: (Boolean) -> Unit) {
    Surface(color = Surface1, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp).background(Surface2, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🤫", fontSize = 22.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("층간 소음 안심 모드", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "뛰는 동작에는 무소음 대체 동작을 함께 알려 드려요",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = quietMode,
                onCheckedChange = onQuietModeChange,
                thumbContent = null
            )
        }
    }
}

@Composable
private fun GroupChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color = Mint
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Surface1,
            labelColor = TextMuted,
            selectedContainerColor = selectedColor,
            selectedLabelColor = Color(0xFF06231C)
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = OutlineSoft,
            selectedBorderColor = selectedColor
        )
    )
}

@Composable
private fun ExerciseCard(exercise: Exercise, quietMode: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = Surface1,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        (if (exercise.isDumbbell) WarnAmber else Mint).copy(alpha = 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(exercise.group.emoji, fontSize = 27.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${exercise.targets} · ${exercise.moveType.label}형",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Pill(text = exercise.defaultGoalLabel)
                    if (exercise.isDumbbell) {
                        Pill(text = "🏋️ 아령", color = WarnAmber)
                    }
                    when {
                        quietMode && exercise.quietAlternative != null ->
                            Pill(text = "🤫 무소음", color = WarnAmber)

                        exercise.hasSampleVideo ->
                            Pill(text = "영상", color = Mint, filled = true)

                        else ->
                            Pill(text = "모션 가이드", color = TextMuted)
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.size(44.dp).background(Surface2, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "${exercise.name} 시작",
                    tint = Mint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Equipment
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseCatalog
import com.homet.trainer.data.MuscleGroup
import com.homet.trainer.data.TrainerCharacters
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
 * 운동 탭(홈): 오늘 현황 → 이어하기 → 부위 필터 → 운동 카드 그리드.
 *
 * v0.4.6 개편: 챌린지 카드·영상 관리 카드·파일 이름 안내처럼 다른 탭/설정으로 가는 중복 입구를
 * 걷어 내고, 한 화면에서 '부위 고르기 → 카드 누르기' 두 동작만 남겼다.
 * 운동 목록은 두 줄 카드 그리드로 바꿔 이름과 부위가 한눈에 들어온다.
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
    onPickExercise: (Exercise) -> Unit,
    onOpenSettings: () -> Unit
) {
    var groupName by rememberSaveable { mutableStateOf<String?>(null) }
    var dumbbellOnly by rememberSaveable { mutableStateOf(false) }
    var lowBackOnly by rememberSaveable { mutableStateOf(false) }

    val selectedGroup = groupName?.let { runCatching { MuscleGroup.valueOf(it) }.getOrNull() }
    val exercises = remember(selectedGroup, dumbbellOnly, lowBackOnly) {
        ExerciseCatalog.filtered(
            group = selectedGroup,
            equipment = if (dumbbellOnly) Equipment.DUMBBELL else null,
            lowBackOnly = lowBackOnly
        )
    }

    val summary = remember(refreshKey) { records.daySummary() }
    val streak = remember(refreshKey) { WorkoutStats.streak(records.allDates()) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        fullWidthItem {
            TabHeader(
                title = "홈트 코치",
                subtitle = "부위별 ${ExerciseCatalog.totalCount}종 · 코치 ${TrainerCharacters.selectable.size}명",
                onOpenSettings = onOpenSettings
            )
        }

        fullWidthItem {
            TodayStrip(
                exerciseCount = summary.exerciseCount,
                totalSets = summary.totalSets,
                kcal = summary.kcal,
                streak = streak
            )
        }

        if (resume != null) {
            fullWidthItem {
                ResumeCard(resume = resume, onResume = onResume, onDiscard = onDiscardResume)
            }
        }

        fullWidthItem {
            GroupChipRow(selected = selectedGroup, onSelect = { groupName = it?.name })
        }

        fullWidthItem {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ToggleChip(
                    label = "🏋️ 아령",
                    selected = dumbbellOnly,
                    onClick = { dumbbellOnly = !dumbbellOnly }
                )
                ToggleChip(
                    label = "🩺 허리 편한",
                    selected = lowBackOnly,
                    onClick = { lowBackOnly = !lowBackOnly },
                    selectedColor = WarnAmber
                )
                ToggleChip(
                    label = "🤫 무소음",
                    selected = quietMode,
                    onClick = { onQuietModeChange(!quietMode) },
                    selectedColor = WarnAmber
                )
            }
        }

        fullWidthItem {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (exercises.size == ExerciseCatalog.totalCount) {
                        "운동 ${exercises.size}종"
                    } else {
                        "운동 ${exercises.size}종 / 전체 ${ExerciseCatalog.totalCount}종"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "카드를 누르면 시작",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        if (exercises.isEmpty()) {
            fullWidthItem {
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
            ExerciseTile(exercise = exercise, quietMode = quietMode, onClick = { onPickExercise(exercise) })
        }
    }
}

/** 그리드에서 한 줄을 다 쓰는 항목. */
private fun androidx.compose.foundation.lazy.grid.LazyGridScope.fullWidthItem(
    content: @Composable () -> Unit
) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun TodayStrip(exerciseCount: Int, totalSets: Int, kcal: Int, streak: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(MintDark, Surface1)),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("오늘 완료", style = MaterialTheme.typography.labelMedium, color = Mint)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (totalSets == 0) "아직 기록이 없어요" else "$exerciseCount 개 운동 · $totalSets 세트",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (streak > 0) "🔥 ${streak}일 연속" else "첫 운동",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (streak > 0) Mint else TextMuted
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (totalSets == 0) "가볍게 시작" else "예상 ${kcal} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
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
            Text(text = detail, style = MaterialTheme.typography.bodySmall, color = TextMuted)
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

/** 부위 필터 한 줄(전체 + 5개 부위). */
@Composable
private fun GroupChipRow(selected: MuscleGroup?, onSelect: (MuscleGroup?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            GroupChip(label = "전체", selected = selected == null, onClick = { onSelect(null) })
        }
        items(MuscleGroup.entries.toList()) { group ->
            GroupChip(
                label = "${group.emoji} ${group.label}",
                selected = selected == group,
                onClick = { onSelect(group) }
            )
        }
    }
}

@Composable
private fun GroupChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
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
            selectedContainerColor = Mint,
            selectedLabelColor = Color(0xFF06231C)
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = OutlineSoft,
            selectedBorderColor = Mint
        )
    )
}

/** 켜고 끄는 보조 필터(아령·허리·무소음). */
@Composable
private fun ToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color = Mint
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) selectedColor.copy(alpha = 0.18f) else Surface1,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) selectedColor else OutlineSoft
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) selectedColor else TextMuted,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

/** 운동 카드(2열 그리드) — 큰 이모지 + 이름 + 부위·목표. */
@Composable
private fun ExerciseTile(exercise: Exercise, quietMode: Boolean, onClick: () -> Unit) {
    val accent = if (exercise.isDumbbell) WarnAmber else Mint
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Surface1,
        modifier = Modifier.fillMaxWidth().height(162.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(accent.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(exercise.group.emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.weight(1f))
                when {
                    quietMode && exercise.quietAlternative != null ->
                        Text("🤫", fontSize = 17.sp)

                    exercise.hasSampleVideo ->
                        Text("▶", fontSize = 15.sp, color = Mint)

                    else -> Unit
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = exercise.targets,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exercise.defaultGoalLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                Spacer(Modifier.weight(1f))
                if (exercise.isDumbbell) {
                    Text("🏋️", fontSize = 13.sp)
                } else if (exercise.lowBackFriendly) {
                    Text("🩺", fontSize = 13.sp)
                }
            }
        }
    }
}

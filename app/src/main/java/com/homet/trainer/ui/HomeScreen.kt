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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseCatalog
import com.homet.trainer.data.MuscleGroup
import com.homet.trainer.data.WorkoutRecords
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.MintDark
import com.homet.trainer.ui.theme.OutlineSoft
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber

/**
 * 홈: 부위 필터 + 층간 소음 모드 + 운동 카드.
 */
@Composable
fun HomeScreen(
    records: WorkoutRecords,
    quietMode: Boolean,
    onQuietModeChange: (Boolean) -> Unit,
    refreshKey: Int,
    onPickExercise: (Exercise) -> Unit
) {
    var groupName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedGroup = groupName?.let { runCatching { MuscleGroup.valueOf(it) }.getOrNull() }
    val exercises = remember(selectedGroup) { ExerciseCatalog.byGroup(selectedGroup) }
    val summary = remember(refreshKey) { records.daySummary() }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HomeHeader() }

            item {
                TodayCard(
                    exerciseCount = summary.exerciseCount,
                    totalSets = summary.totalSets
                )
            }

            item {
                QuietModeCard(quietMode = quietMode, onQuietModeChange = onQuietModeChange)
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        GroupChip(
                            label = "전체",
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
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel("${exercises.size}종 맨몸 운동")
                    Text(
                        text = if (quietMode) "무소음 대체 동작 표시 중" else "카드를 눌러 시작",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (quietMode) Mint else TextMuted
                    )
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
                Text(
                    text = "영상은 res/raw 에 {캐릭터}_{운동}.mp4 를 넣으면 자동으로 재생됩니다.\n지금은 스쿼트에 민트 코치 샘플 영상이 들어 있어요.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeHeader() {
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
                text = "매일 조금씩, 집에서 하는 맨몸 운동",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
        Box(
            modifier = Modifier
                .size(58.dp)
                .background(Mint.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🏋️", fontSize = 28.sp)
        }
    }
}

@Composable
private fun TodayCard(exerciseCount: Int, totalSets: Int) {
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
                    text = if (totalSets == 0) "첫 운동을 가볍게 시작해 볼까요?" else "잘하고 있어요! 한 번 더 해 볼까요?",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Mint.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$exerciseCount",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Mint
                    )
                    Text("운동", style = MaterialTheme.typography.labelSmall, color = Mint.copy(alpha = 0.8f))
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
private fun GroupChip(label: String, selected: Boolean, onClick: () -> Unit) {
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
                    .background(Mint.copy(alpha = 0.12f), CircleShape),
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pill(text = exercise.defaultGoalLabel)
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

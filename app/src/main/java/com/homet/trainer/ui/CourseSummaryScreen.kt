package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.DaySummary
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import com.homet.trainer.ui.theme.accentColor

/** 코스(루틴) 완료 요약. */
@Composable
fun CourseSummaryScreen(
    result: CourseResult,
    todaySummary: DaySummary,
    onHome: () -> Unit,
    onAgain: () -> Unit
) {
    val accent = accentColor(result.character.accent)

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .background(
                        Brush.radialGradient(listOf(accent.copy(alpha = 0.45f), Color.Transparent)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(result.character.emoji, fontSize = 50.sp)
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = if (result.isComplete) "코스 완료!" else "여기까지!",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${result.routine.name} · ${result.character.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    label = "완료 운동",
                    value = "${result.completedItems}/${result.routine.exerciseCount}",
                    modifier = Modifier.weight(1f),
                    accent = accent
                )
                StatTile(
                    label = "총 세트",
                    value = "${result.totalSets}",
                    modifier = Modifier.weight(1f),
                    accent = accent
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    label = "총 횟수",
                    value = if (result.totalReps > 0) "${result.totalReps}" else "${result.totalHoldSeconds}초",
                    modifier = Modifier.weight(1f),
                    accent = accent
                )
                StatTile(
                    label = "예상 소모",
                    value = "${result.kcal} kcal",
                    modifier = Modifier.weight(1f),
                    accent = Mint
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    label = "총 운동 시간",
                    value = if (result.elapsedMinutes > 0) "${result.elapsedMinutes}분" else "${result.elapsedSeconds}초",
                    modifier = Modifier.weight(1f),
                    accent = accent
                )
                StatTile(
                    label = "움직인 시간",
                    value = "${result.workMinutes}분",
                    modifier = Modifier.weight(1f),
                    accent = accent
                )
            }

            Spacer(Modifier.height(16.dp))

            Surface(color = Surface1, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("오늘 누적", style = MaterialTheme.typography.labelMedium, color = Mint)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${todaySummary.exerciseCount}개 운동 · ${todaySummary.totalSets}세트 · ${todaySummary.kcal} kcal",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = result.character.voice.pick(result.character.voice.finish, result.totalSets),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Surface(color = Surface2, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("운동별 완료 세트", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    result.routine.items.forEachIndexed { index, item ->
                        val sets = result.completedSetsByItem.getOrElse(index) { 0 }
                        if (sets <= 0) return@forEachIndexed
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.exercise?.name ?: item.exerciseId,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$sets / ${item.sets} 세트",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (sets >= item.sets) Mint else WarnAmber
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = onAgain,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF06231C))
            ) {
                Text("한 번 더", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onHome,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface1, contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text("홈으로", style = MaterialTheme.typography.titleSmall)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

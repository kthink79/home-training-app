package com.homet.trainer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.DaySummary
import com.homet.trainer.data.WorkoutRecords
import com.homet.trainer.data.WorkoutStats
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber
import java.time.LocalDate
import java.time.YearMonth

/**
 * 기록 탭: 주간/월간 출석 캘린더 · 연속 운동 일수 · 부위별 밸런스 · 칼로리.
 */
@Composable
fun RecordsScreen(
    records: WorkoutRecords,
    refreshKey: Int,
    contentPadding: PaddingValues
) {
    val today = LocalDate.now()
    var shownMonth by remember { mutableStateOf(YearMonth.from(today)) }

    val dates = remember(refreshKey) { records.allDates() }
    val setsByDate = remember(refreshKey) { records.setsByDate() }
    val kcalByDate = remember(refreshKey) { records.kcalByDate() }

    val todaySummary: DaySummary = remember(refreshKey) { records.daySummary() }
    val streak = remember(refreshKey) { WorkoutStats.streak(dates, today) }
    val week = remember(refreshKey) { WorkoutStats.weekAttendance(dates, today) }
    val balance = remember(refreshKey) { WorkoutStats.balance(setsByDate, today, 30) }
    val balanceMax = balance.values.maxOrNull()?.coerceAtLeast(1) ?: 1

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
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text("기록", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "출석 캘린더와 부위별 밸런스, 예상 칼로리",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    label = "연속 운동",
                    value = "${streak}일",
                    modifier = Modifier.weight(1f),
                    accent = if (streak > 0) Mint else TextMuted
                )
                StatTile(
                    label = "이번 주 출석",
                    value = "${week.count { it.second }}/7",
                    modifier = Modifier.weight(1f),
                    accent = Mint
                )
                StatTile(
                    label = "이번 달",
                    value = "${WorkoutStats.monthWorkoutDays(dates, today.year, today.monthValue)}일",
                    modifier = Modifier.weight(1f),
                    accent = Mint
                )
            }
        }

        item {
            Surface(color = Surface1, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("오늘", style = MaterialTheme.typography.labelMedium, color = Mint)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (todaySummary.totalSets == 0) {
                            "아직 오늘 기록이 없어요"
                        } else {
                            "${todaySummary.exerciseCount}개 운동 · ${todaySummary.totalSets}세트"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "예상 ${todaySummary.kcal} kcal · 움직인 시간 ${todaySummary.minutes}분",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        week.forEach { (date, attended) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = weekdayLetter(date),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (date == today) Mint else TextMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(
                                            if (attended) Mint else Surface2,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${date.dayOfMonth}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (attended) Color(0xFF06231C) else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(color = Surface1, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { shownMonth = shownMonth.minusMonths(1) },
                            shape = CircleShape,
                            color = Surface2,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("‹", style = MaterialTheme.typography.titleLarge, color = TextMuted)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${shownMonth.year}년 ${shownMonth.monthValue}월",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.weight(1f))
                        Surface(
                            onClick = { shownMonth = shownMonth.plusMonths(1) },
                            shape = CircleShape,
                            color = Surface2,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("›", style = MaterialTheme.typography.titleLarge, color = TextMuted)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("일", "월", "화", "수", "목", "금", "토").forEachIndexed { index, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (index) {
                                    0 -> WarnAmber
                                    6 -> Mint
                                    else -> TextMuted
                                },
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    val cells = remember(shownMonth) {
                        WorkoutStats.monthCells(shownMonth.year, shownMonth.monthValue)
                    }
                    cells.chunked(7).forEach { weekCells ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekCells.forEach { date ->
                                Box(
                                    modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (date != null) {
                                        val attended = date.toString() in dates
                                        val isToday = date == today
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        attended -> Mint
                                                        isToday -> Surface2
                                                        else -> Color.Transparent
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${date.dayOfMonth}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = when {
                                                    attended -> Color(0xFF06231C)
                                                    isToday -> Mint
                                                    else -> TextMuted
                                                },
                                                fontWeight = if (attended || isToday) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "이번 달 예상 소모 ${WorkoutStats.monthKcal(kcalByDate, shownMonth.year, shownMonth.monthValue)} kcal · 누적 ${WorkoutStats.totalKcal(kcalByDate)} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        item {
            Surface(color = Surface1, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("부위별 밸런스 (최근 30일)", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "아령 운동은 '아령'으로 따로 세요",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(12.dp))
                    balance.forEach { (label, sets) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(84.dp)
                            )
                            LinearProgressIndicator(
                                progress = { sets.toFloat() / balanceMax },
                                modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(50)),
                                color = if (label == "아령") WarnAmber else Mint,
                                trackColor = Surface2
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${sets}세트",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                modifier = Modifier.width(52.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "전체 ${WorkoutStats.balanceTotal(balance)}세트 · 총 출석 ${dates.size}일",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        item {
            Text(
                text = "칼로리는 MET 공식과 기본 체중 65kg으로 계산한 예상치예요. 설정에서 체중을 바꾸면 더 가까워져요.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
    }
}

private fun weekdayLetter(date: LocalDate): String = when (date.dayOfWeek.value) {
    7 -> "일"
    1 -> "월"
    2 -> "화"
    3 -> "수"
    4 -> "목"
    5 -> "금"
    else -> "토"
}

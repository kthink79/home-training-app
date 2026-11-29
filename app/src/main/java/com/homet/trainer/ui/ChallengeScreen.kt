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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Challenge
import com.homet.trainer.data.ChallengeCatalog
import com.homet.trainer.data.ChallengeRecord
import com.homet.trainer.data.ChallengeStats
import com.homet.trainer.data.ChallengeStore
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.MintDark
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber

/**
 * 챌린지 탭: 목적별 30일 챌린지 4종.
 * 하루 한 번 루틴을 끝내면 출석 도장이 찍히고, 진행률·연속 출석이 카드에 쌓인다.
 */
@Composable
fun ChallengeScreen(
    store: ChallengeStore,
    refreshKey: Int,
    contentPadding: PaddingValues,
    onStart: (Challenge) -> Unit
) {
    val records = remember(refreshKey) { store.records().associateBy { it.challengeId } }
    val today = remember(refreshKey) { ChallengeStats.today() }
    var pendingReset by remember { mutableStateOf<Challenge?>(null) }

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
                Text(
                    text = "30일 챌린지",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "목적을 하나 고르고, 하루 한 번만 끝내면 출석 도장이 쌓여요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }

        item {
            Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("이렇게 진행돼요", style = MaterialTheme.typography.titleSmall, color = Mint)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "• 챌린지를 시작하면 오늘이 1일차로 잡혀요.\n" +
                            "• 그날 코스를 끝까지 마치면 도장이 하나 찍혀요(하루 한 번).\n" +
                            "• 화면을 꺼도 타이머가 이어지고, 중간에 끊기면 '이어하기'로 다시 시작할 수 있어요.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        items(ChallengeCatalog.all, key = { it.id }) { challenge ->
            val record = records[challenge.id]
            ChallengeCard(
                challenge = challenge,
                record = record,
                today = today,
                onStart = { onStart(challenge) },
                onReset = { pendingReset = challenge }
            )
        }
    }

    pendingReset?.let { challenge ->
        AlertDialog(
            onDismissRequest = { pendingReset = null },
            containerColor = Surface1,
            title = { Text("챌린지를 처음부터 다시 할까요?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "${challenge.name} 의 출석 도장이 모두 지워져요.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.reset(challenge.id)
                    pendingReset = null
                }) { Text("초기화", color = WarnAmber) }
            },
            dismissButton = {
                TextButton(onClick = { pendingReset = null }) { Text("취소", color = Mint) }
            }
        )
    }
}

@Composable
private fun ChallengeCard(
    challenge: Challenge,
    record: ChallengeRecord?,
    today: String,
    onStart: () -> Unit,
    onReset: () -> Unit
) {
    val completed = record?.completedDays ?: 0
    val doneToday = record?.isCompletedOn(today) == true
    val progress = ChallengeStats.progress(completed, challenge.days)
    val streak = record?.let { ChallengeStats.currentStreak(it.completedDates, today) } ?: 0
    val remaining = record?.let { ChallengeStats.remainingDays(it.startedOn, challenge.days, today) } ?: challenge.days

    Surface(color = Surface1, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Brush.linearGradient(listOf(MintDark, Surface2)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(challenge.emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${challenge.focus} · ${challenge.level} · ${challenge.goalLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Pill(
                    text = if (doneToday) "오늘 완료" else if (completed > 0) "진행 중" else "시작 전",
                    color = when {
                        doneToday -> Mint
                        completed > 0 -> WarnAmber
                        else -> TextMuted
                    }
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "루틴: ${challenge.itemSummary} (${challenge.totalSets}세트)",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$completed / ${challenge.days}일",
                    style = MaterialTheme.typography.titleSmall,
                    color = Mint
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = when {
                        completed == 0 -> "오늘 시작해 보세요"
                        doneToday -> "🔥 ${streak}일 연속"
                        else -> "남은 ${remaining}일"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (doneToday) Mint else TextMuted
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                color = Mint,
                trackColor = Surface2
            )

            Spacer(Modifier.height(12.dp))
            StampGrid(
                days = challenge.days,
                completedDates = record?.completedDates.orEmpty(),
                startedOn = record?.startedOn,
                today = today
            )

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (doneToday) Surface2 else Mint,
                    contentColor = if (doneToday) TextMuted else Color(0xFF06231C)
                )
            ) {
                Text(
                    text = if (doneToday) {
                        "오늘 도장 완료 · 한 번 더 하기"
                    } else if (completed > 0) {
                        "오늘 ${record?.let { ChallengeStats.dayNumber(it.startedOn, today, challenge.days) } ?: 1}일차 시작"
                    } else {
                        "챌린지 시작하기"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (completed > 0) {
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onReset) {
                        Text("기록 초기화", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                }
            }
        }
    }
}

/** 30일 출석 도장(10개씩 3줄). */
@Composable
private fun StampGrid(
    days: Int,
    completedDates: List<String>,
    startedOn: String?,
    today: String
) {
    val completedSet = completedDates.toSet()
    val todayNumber = startedOn?.let { ChallengeStats.dayNumber(it, today, days) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (0 until days step 10).forEach { rowStart ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (rowStart until (rowStart + 10).coerceAtMost(days)).forEach { index ->
                    val dayNumber = index + 1
                    val date = startedOn?.let { start ->
                        ChallengeStats.parse(start)?.plusDays(index.toLong())
                            ?.format(ChallengeStats.DATE_FORMAT)
                    }
                    val done = date != null && completedSet.contains(date)
                    val isToday = todayNumber == dayNumber
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(
                                color = when {
                                    done -> Mint
                                    isToday -> Mint.copy(alpha = 0.25f)
                                    else -> Surface2
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                done -> "✓"
                                else -> "$dayNumber"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                done -> Color(0xFF06231C)
                                isToday -> Mint
                                else -> TextMuted
                            }
                        )
                    }
                }
            }
        }
    }
}

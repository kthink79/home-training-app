package com.homet.trainer.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.TrainingSettings
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface1
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted

/** 설정 시트: 준비 카운트다운 · 메트로놈 기본값 · 체중(칼로리 추정) · 영상 관리. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: TrainingSettings,
    onDismiss: () -> Unit,
    onOpenVideoManager: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var countdown by remember { mutableIntStateOf(settings.prepCountdownSeconds) }
    var metronomeDefault by remember { mutableStateOf(settings.metronomeEnabled) }
    var weight by remember { mutableIntStateOf(settings.bodyWeightKg) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface1,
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
            Text("설정", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(4.dp))
            Text("운동 기본값과 영상 관리를 한곳에서", style = MaterialTheme.typography.bodyMedium, color = TextMuted)

            Spacer(Modifier.height(20.dp))
            SectionLabel("시작 전 준비 카운트다운")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TrainingSettings.COUNTDOWN_OPTIONS.forEach { option ->
                    val selected = option == countdown
                    Surface(
                        onClick = {
                            countdown = option
                            settings.prepCountdownSeconds = option
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) Mint else Surface2,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = TrainingSettings.countdownLabel(option),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) Color(0xFF06231C) else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (option == 0) "바로 시작" else "준비",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) Color(0xFF06231C) else TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("박자 신호음(메트로놈)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "새 트레이닝을 시작할 때 켜 둘지 정해요",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = metronomeDefault,
                        onCheckedChange = {
                            metronomeDefault = it
                            settings.metronomeEnabled = it
                        },
                        thumbContent = null
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel("체중 (칼로리 추정)")
            Spacer(Modifier.height(8.dp))
            Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MiniStepper(
                        label = "몸무게",
                        value = "${weight}kg",
                        onMinus = {
                            weight = (weight - 1).coerceAtLeast(TrainingSettings.MIN_WEIGHT)
                            settings.bodyWeightKg = weight
                        },
                        onPlus = {
                            weight = (weight + 1).coerceAtMost(TrainingSettings.MAX_WEIGHT)
                            settings.bodyWeightKg = weight
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "MET 공식(칼로리/분 = MET × 3.5 × kg ÷ 200)으로 예상 소모량을 계산해요",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Surface(
                onClick = {
                    onDismiss()
                    onOpenVideoManager()
                },
                color = Surface2,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎬", fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("영상 관리", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "폰의 .mp4 를 운동별로 연결",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Text("›", style = MaterialTheme.typography.headlineSmall, color = TextMuted)
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "홈트 코치 v0.4.29 · 운동 34종(맨몸 27 · 아령 7) · 영상 103종 · 코치 2명(민트·테오)",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.size(0.dp))
        }
    }
}

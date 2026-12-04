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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.ExerciseVideoRegistry
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.data.VideoSource
import com.homet.trainer.ui.motion.MotionGuide
import com.homet.trainer.ui.motion.MotionScript
import com.homet.trainer.ui.theme.Mint
import com.homet.trainer.ui.theme.Surface2
import com.homet.trainer.ui.theme.TextMuted
import com.homet.trainer.ui.theme.WarnAmber

/**
 * 트레이닝·코스 화면이 함께 쓰는 운동 무대.
 * 영상(사용자 영상 → 앱 영상)이 있으면 반복 재생하고, 없으면 모션 가이드를 보여 준다.
 *
 * 9:16 세로로 찍힌 영상([portraitVideo])은 가로 카드에 넣으면 인물이 작아지므로
 * 화면 높이의 45%만큼 세로 카드로 크게 보여 준다(가로 영상·모션 가이드는 기존 16:9).
 *
 * 휴식([resting]) 중에는 영상을 아예 화면에서 내린다. VideoView/MediaPlayer가 남아 있으면
 * 재생 상태 바인딩이 어긋나는 순간 영상이 계속 움직이므로, 휴식에는 움직이지 않는
 * 정적 안내 카드(캐릭터 이모지·다음 동작·호흡 안내)만 보여 준다(v0.4.3).
 *
 * 댄스 기본 동작을 고른 분할 연습([motionScript])에서는 영상 대신 그 스텝의 모션 가이드를
 * 반복 재생한다(영상은 화면에서 내려간다).
 */
@Composable
fun ExerciseStage(
    exercise: Exercise,
    character: TrainerCharacter,
    accent: Color,
    source: VideoSource,
    speed: Float,
    playing: Boolean,
    cycleFraction: Float,
    paused: Boolean,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 9f,
    portraitVideo: Boolean = false,
    overlayText: String? = null,
    resting: Boolean = false,
    restTitle: String = "휴식",
    restSubtitle: String = "",
    restHint: String = "길게 들이마시고 천천히 내쉬어요",
    motionScript: MotionScript? = null,
    motionCaption: String? = null
) {
    val portraitHeight = (LocalConfiguration.current.screenHeightDp * 0.45f).dp
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .then(
                    if (portraitVideo) {
                        Modifier.height(portraitHeight).aspectRatio(9f / 16f)
                    } else {
                        Modifier.fillMaxWidth().aspectRatio(aspectRatio)
                    }
                )
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Surface2, if (resting) Color(0xFF12202A) else Color(0xFF0A1014))))
        ) {
            if (resting) {
                RestStage(
                    character = character,
                    accent = accent,
                    title = restTitle,
                    subtitle = restSubtitle,
                    hint = restHint
                )
            } else {
                if (motionScript != null) {
                    // 댄스 기본 동작 분할 연습 — 고른 스텝만 계속 반복한다.
                    MotionGuide(
                        exerciseId = exercise.id,
                        accent = accent,
                        phase = cycleFraction,
                        modifier = Modifier.fillMaxSize(),
                        scriptOverride = motionScript
                    )
                } else {
                    when (source) {
                        is VideoSource.Custom -> LoopVideo(
                            file = source.file,
                            speed = speed,
                            playing = playing,
                            modifier = Modifier.fillMaxSize()
                        )

                        is VideoSource.Raw -> LoopVideo(
                            rawResId = source.resId,
                            speed = speed,
                            playing = playing,
                            modifier = Modifier.fillMaxSize()
                        )

                        VideoSource.Motion -> MotionGuide(
                            exerciseId = exercise.id,
                            accent = accent,
                            phase = cycleFraction,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Pill(text = "${character.emoji} ${character.name}", color = accent, filled = true)
                Pill(
                    text = when {
                        resting -> "⏸ 영상 정지"
                        motionScript != null -> "🧩 스텝 연습"
                        source.hasVideo ->
                            "${ExerciseVideoRegistry.sourceLabel(source)} ${"%.2f".format(speed).trimEnd('0').trimEnd('.')}x"
                        else -> "모션 가이드"
                    },
                    color = when {
                        resting -> WarnAmber
                        motionScript != null -> Mint
                        source.hasVideo -> Mint
                        else -> TextMuted
                    }
                )
            }

            if (paused && !resting) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("일시정지", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
            }

            if (overlayText != null) {
                Text(
                    text = overlayText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.38f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            } else if (!resting && (motionScript != null || source is VideoSource.Motion)) {
                Text(
                    text = motionCaption?.takeIf { it.isNotBlank() }
                        ?: exercise.formPoints.firstOrNull().orEmpty(),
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
}

/** 휴식 중 무대 — 영상 대신 움직이지 않는 정적 안내 카드를 보여 준다. */
@Composable
private fun RestStage(
    character: TrainerCharacter,
    accent: Color,
    title: String,
    subtitle: String,
    hint: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 46.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = character.emoji,
            fontSize = 34.sp
        )
        Spacer4()
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = WarnAmber
        )
        if (subtitle.isNotBlank()) {
            Spacer4()
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )
        }
        Spacer4()
        Text(
            text = "🫁 $hint",
            style = MaterialTheme.typography.bodySmall,
            color = accent.copy(alpha = 0.95f),
            textAlign = TextAlign.Center
        )
        Spacer4()
        Text(
            text = "영상은 잠시 멈춰 있어요",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

/** RestStage 안에서 쓰는 작은 고정 간격. */
@Composable
private fun Spacer4() {
    Spacer(Modifier.height(6.dp))
}

/** 준비 카운트다운·일시정지 위에 겹치는 큰 숫자. */
@Composable
fun CountdownOverlay(number: Int, label: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = "$number",
                style = MaterialTheme.typography.displayLarge,
                color = accent,
                fontSize = 96.sp
            )
            Text(
                text = "자세를 잡고 호흡을 고르세요",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

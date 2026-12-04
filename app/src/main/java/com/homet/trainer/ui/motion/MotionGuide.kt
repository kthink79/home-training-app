package com.homet.trainer.ui.motion

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.min

/**
 * 영상이 아직 없는 운동을 리듬에 맞춰 움직이는 스틱 피겨 가이드로 보여 준다.
 *
 * @param phase 0~1. 한 번의 동작 주기 안에서의 진행률(SessionEngine.cycleFraction)
 * @param scriptOverride 이 자세로 그린다(댄스 기본 동작 분할 연습). null이면 운동 기본 동작.
 */
@Composable
fun MotionGuide(
    exerciseId: String,
    accent: Color,
    phase: Float,
    modifier: Modifier = Modifier,
    scriptOverride: MotionScript? = null
) {
    val script = remember(exerciseId, scriptOverride) {
        scriptOverride ?: ExerciseMotions.forExercise(exerciseId)
    }
    val groundNorm = remember(script) { Skeleton.groundLevel(script) }

    Canvas(modifier = modifier) {
        val unit = min(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height * 0.54f
        val scale = unit * 1.05f

        fun map(p: Pt): Offset = Offset(
            x = cx + (p.x - 0.5f) * scale,
            y = cy + (p.y - 0.5f) * scale
        )

        // 바닥
        val groundY = map(Pt(0.5f, groundNorm)).y
        drawLine(
            color = accent.copy(alpha = 0.18f),
            start = Offset(size.width * 0.06f, groundY),
            end = Offset(size.width * 0.94f, groundY),
            strokeWidth = unit * 0.006f,
            cap = StrokeCap.Round
        )

        // 동작 진행: 0 → 1 → 0 (왕복)
        val raw = if (phase < 0.5f) phase * 2f else (1f - phase) * 2f
        val t = Skeleton.ease(raw)
        val pose = Skeleton.blend(script.from, script.to, t)
        val fig = Skeleton.figure(pose)

        // 바닥 그림자
        val shadowCenter = map(Pt(fig.hip.x, groundNorm))
        drawOval(
            color = Color.Black.copy(alpha = 0.35f),
            topLeft = Offset(shadowCenter.x - unit * 0.13f, shadowCenter.y - unit * 0.022f),
            size = Size(unit * 0.26f, unit * 0.044f)
        )

        val stroke = unit * 0.021f
        val dim = accent.copy(alpha = 0.45f)
        val bright = accent

        fun limb(a: Offset, b: Offset, color: Color = bright) {
            drawLine(color, a, b, strokeWidth = stroke, cap = StrokeCap.Round)
        }

        // 뒤쪽 다리·팔(살짝 흐리게)
        limb(map(fig.hip), map(fig.kneeL), dim)
        limb(map(fig.kneeL), map(fig.footL), dim)
        limb(map(fig.shoulder), map(fig.elbowL), dim)
        limb(map(fig.elbowL), map(fig.handL), dim)

        // 몸통
        limb(map(fig.hip), map(fig.shoulder), bright)

        // 앞쪽 다리·팔
        limb(map(fig.hip), map(fig.kneeR))
        limb(map(fig.kneeR), map(fig.footR))
        limb(map(fig.shoulder), map(fig.elbowR))
        limb(map(fig.elbowR), map(fig.handR))

        // 머리
        val headCenter = map(fig.head)
        val headRadius = Skeleton.HEAD_RADIUS * scale * 1.15f
        drawCircle(color = accent.copy(alpha = 0.22f), radius = headRadius * 1.5f, center = headCenter)
        drawCircle(color = accent, radius = headRadius, center = headCenter)
        drawCircle(
            color = Color.Black.copy(alpha = 0.8f),
            radius = headRadius * 0.34f,
            center = Offset(headCenter.x + headRadius * 0.45f, headCenter.y - headRadius * 0.12f)
        )

        // 관절 포인트
        listOf(fig.hip, fig.shoulder, fig.kneeR, fig.elbowR, fig.footR, fig.handR).forEach { p ->
            drawCircle(color = accent.copy(alpha = 0.9f), radius = stroke * 0.42f, center = map(p))
        }
        drawCircle(
            color = accent.copy(alpha = 0.25f),
            radius = stroke * 1.6f,
            center = map(fig.hip),
            style = Stroke(width = stroke * 0.4f)
        )
    }
}

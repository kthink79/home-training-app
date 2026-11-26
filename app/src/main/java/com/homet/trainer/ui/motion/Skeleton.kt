package com.homet.trainer.ui.motion

import kotlin.math.cos
import kotlin.math.sin

/** 정규화 좌표(0~1, y는 아래로) 위의 한 점. */
data class Pt(val x: Float, val y: Float)

/**
 * 스틱 피겨 자세. 모든 각도는 "아래쪽"을 0도로 하고 앞(화면 오른쪽)을 +로 잰다.
 * 값 하나하나를 만지면 포즈가 바뀌므로, 운동별 시작/끝 자세만 정의하면 된다.
 */
data class Pose(
    val hipX: Float = 0.5f,
    val hipY: Float = 0.58f,
    val lean: Float = 0f,
    val thighL: Float = -4f,
    val shinL: Float = 3f,
    val thighR: Float = 4f,
    val shinR: Float = -3f,
    val armL: Float = -10f,
    val foreL: Float = -8f,
    val armR: Float = 10f,
    val foreR: Float = 8f,
    /** 몸 전체를 위로 띄우는 값(점프). */
    val lift: Float = 0f
)

data class Figure(
    val hip: Pt,
    val shoulder: Pt,
    val head: Pt,
    val kneeL: Pt,
    val footL: Pt,
    val kneeR: Pt,
    val footR: Pt,
    val elbowL: Pt,
    val handL: Pt,
    val elbowR: Pt,
    val handR: Pt
)

/** 운동 하나의 반복 동작: A 자세 ↔ B 자세. */
data class MotionScript(val from: Pose, val to: Pose, val note: String = "")

/** 관절 위치 계산. Compose 캔버스와 테스트(PNG 미리보기)가 같은 수식을 쓰도록 분리했다. */
object Skeleton {

    const val TORSO = 0.22f
    const val NECK = 0.095f
    const val THIGH = 0.155f
    const val SHIN = 0.155f
    const val UPPER_ARM = 0.125f
    const val FOREARM = 0.125f
    const val HEAD_RADIUS = 0.048f

    private fun step(deg: Float, len: Float): Pt {
        val rad = Math.toRadians(deg.toDouble())
        return Pt((sin(rad) * len).toFloat(), (cos(rad) * len).toFloat())
    }

    fun figure(p: Pose): Figure {
        val hip = Pt(p.hipX, p.hipY + p.lift)
        val shoulder = Pt(
            hip.x + sin(Math.toRadians(p.lean.toDouble())).toFloat() * TORSO,
            hip.y - cos(Math.toRadians(p.lean.toDouble())).toFloat() * TORSO
        )
        val head = Pt(
            shoulder.x + sin(Math.toRadians(p.lean.toDouble())).toFloat() * NECK,
            shoulder.y - cos(Math.toRadians(p.lean.toDouble())).toFloat() * NECK
        )
        val kneeL = hip + step(p.thighL, THIGH)
        val footL = kneeL + step(p.shinL, SHIN)
        val kneeR = hip + step(p.thighR, THIGH)
        val footR = kneeR + step(p.shinR, SHIN)
        val elbowL = shoulder + step(p.armL, UPPER_ARM)
        val handL = elbowL + step(p.foreL, FOREARM)
        val elbowR = shoulder + step(p.armR, UPPER_ARM)
        val handR = elbowR + step(p.foreR, FOREARM)
        return Figure(hip, shoulder, head, kneeL, footL, kneeR, footR, elbowL, handL, elbowR, handR)
    }

    /** 0~1 진행률을 부드럽게(가속·감속) 만든다. */
    fun ease(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }

    fun blend(a: Pose, b: Pose, t: Float): Pose {
        val e = ease(t)
        fun mix(x: Float, y: Float) = x + (y - x) * e
        return Pose(
            hipX = mix(a.hipX, b.hipX),
            hipY = mix(a.hipY, b.hipY),
            lean = mix(a.lean, b.lean),
            thighL = mix(a.thighL, b.thighL),
            shinL = mix(a.shinL, b.shinL),
            thighR = mix(a.thighR, b.thighR),
            shinR = mix(a.shinR, b.shinR),
            armL = mix(a.armL, b.armL),
            foreL = mix(a.foreL, b.foreL),
            armR = mix(a.armR, b.armR),
            foreR = mix(a.foreR, b.foreR),
            lift = mix(a.lift, b.lift)
        )
    }

    /**
     * 이 동작에서 발·손이 닿는 바닥 높이(정규화 y). 자세마다 몸 높이가 달라도
     * 항상 바닥에 발을 딛고 서 있는 것처럼 보이도록 한다.
     */
    fun groundLevel(script: MotionScript): Float {
        var lowest = 0f
        listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { t ->
            val f = figure(blend(script.from, script.to, t))
            lowest = maxOf(lowest, f.footL.y, f.footR.y, f.handL.y, f.handR.y, f.hip.y)
        }
        return (lowest + 0.012f).coerceIn(0.6f, 0.98f)
    }

    private operator fun Pt.plus(o: Pt) = Pt(x + o.x, y + o.y)
}

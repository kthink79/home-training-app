package com.homet.trainer.ui.motion

import com.homet.trainer.data.ExerciseCatalog
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 모션 가이드 포즈 검증 + 미리보기용 데이터 추출.
 *
 * - 모든 관절 좌표가 화면(0~1 정규화) 안에 있는지 확인한다.
 * - build/motion-preview/poses.json 에 시작·끝 자세를 내보내
 *   미리보기 이미지(도구 스크립트)로 눈으로 확인할 수 있게 한다.
 */
class MotionPreviewTest {

    private val exercises = ExerciseCatalog.all.map { it.id to it.name }

    @Test
    fun `모든 운동에 전용 모션 스크립트가 있다`() {
        val missing = exercises.filter { (id, _) -> !ExerciseMotions.has(id) }.map { it.second }
        assertTrue("모션 가이드가 빠진 운동: $missing", missing.isEmpty())
        assertTrue(
            "운동 수와 스크립트 수가 다름",
            ExerciseMotions.scriptedCount >= ExerciseCatalog.totalCount
        )
    }

    @Test
    fun `모든 운동의 관절이 화면 안에 있다`() {
        exercises.forEach { (id, name) ->
            val script = ExerciseMotions.forExercise(id)
            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { phase ->
                val pose = Skeleton.blend(script.from, script.to, phase)
                val fig = Skeleton.figure(pose)
                val points = listOf(
                    fig.hip, fig.shoulder, fig.head,
                    fig.kneeL, fig.footL, fig.kneeR, fig.footR,
                    fig.elbowL, fig.handL, fig.elbowR, fig.handR
                )
                points.forEach { p ->
                    assertTrue(
                        "$name 포즈($phase) 관절이 화면 밖: (${p.x}, ${p.y})",
                        p.x in -0.05f..1.05f && p.y in -0.05f..1.05f
                    )
                }
                assertTrue(
                    "$name 다리 길이가 0",
                    kotlin.math.abs(fig.footR.x - fig.hip.x) + kotlin.math.abs(fig.footR.y - fig.hip.y) > 0.1f
                )
            }
        }
    }

    @Test
    fun `포즈 데이터를 미리보기용으로 내보낸다`() {
        val outDir = File("build/motion-preview").apply { mkdirs() }
        val json = buildString {
            append("[")
            exercises.forEachIndexed { index, (id, name) ->
                val script = ExerciseMotions.forExercise(id)
                if (index > 0) append(",")
                append("{\"id\":\"$id\",\"name\":\"$name\",\"note\":\"${script.note}\",")
                append("\"from\":${poseJson(script.from)},\"to\":${poseJson(script.to)}}")
            }
            append("]")
        }
        File(outDir, "poses.json").writeText(json)
        assertTrue(File(outDir, "poses.json").length() > 100)
    }

    private fun poseJson(p: Pose): String = buildString {
        append("{")
        append("\"hipX\":${p.hipX},\"hipY\":${p.hipY},\"lean\":${p.lean},")
        append("\"thighL\":${p.thighL},\"shinL\":${p.shinL},\"thighR\":${p.thighR},\"shinR\":${p.shinR},")
        append("\"armL\":${p.armL},\"foreL\":${p.foreL},\"armR\":${p.armR},\"foreR\":${p.foreR},")
        append("\"lift\":${p.lift}")
        append("}")
    }
}

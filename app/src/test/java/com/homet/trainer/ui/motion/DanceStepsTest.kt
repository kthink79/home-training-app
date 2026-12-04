package com.homet.trainer.ui.motion

import com.homet.trainer.data.ExerciseCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 댄스 기본 동작 분할 연습(v0.4.5) 검증.
 *
 * - 댄스 4종마다 3~4단계 기본 스텝이 있고, 스텝 id가 중복되지 않는다
 * - 스텝마다 박자·자세 팁 문구와 전용 모션 스크립트가 있다
 * - 스텝 스크립트의 관절 좌표가 운동과 같은 방식으로 화면 안에 들어온다
 * - 미리보기용으로 스텝 자세를 build/dance-preview/steps.json 에 내보낸다
 */
class DanceStepsTest {

    private val danceIds = ExerciseCatalog.dances.map { it.id }

    @Test
    fun `댄스 4종 모두 기본 동작이 3~4단계 있다`() {
        assertEquals(4, DanceSteps.exerciseCount)
        danceIds.forEach { id ->
            val steps = DanceSteps.forExercise(id)
            assertTrue("$id 스텝 수 ${steps.size}", steps.size in 3..4)
            assertTrue("$id 댄스로 등록되어야 함", DanceSteps.has(id))
        }
        assertEquals(DanceSteps.totalSteps, danceIds.sumOf { DanceSteps.forExercise(it).size })
    }

    @Test
    fun `셔플 댄스는 러닝맨 T스텝 킥앤슬라이드 연결콤보 순서다`() {
        assertEquals(
            listOf("running_man", "t_step", "kick_slide", "shuffle_combo"),
            DanceSteps.forExercise("shuffle_dance").map { it.id }
        )
        assertEquals(
            listOf("러닝맨", "T스텝", "킥&슬라이드", "연결콤보"),
            DanceSteps.forExercise("shuffle_dance").map { it.name }
        )
    }

    @Test
    fun `스텝 id는 운동 안에서 중복되지 않고 이름과 팁이 채워져 있다`() {
        danceIds.forEach { exerciseId ->
            val steps = DanceSteps.forExercise(exerciseId)
            assertEquals("$exerciseId 스텝 id 중복", steps.size, steps.map { it.id }.toSet().size)
            steps.forEach { step ->
                assertTrue("${step.id} id 형식", step.id.isNotBlank() && step.id.none { it.isWhitespace() })
                assertTrue("${step.name} 이름 없음", step.name.isNotBlank())
                assertTrue("${step.name} 박자 안내 없음", step.rhythm.isNotBlank())
                assertTrue("${step.name} 자세 팁 없음", step.tip.isNotBlank())
                assertTrue("${step.name} 모션 노트 없음", step.script.note.isNotBlank())
                assertNotNull(DanceSteps.step(exerciseId, step.id))
            }
        }
        assertNull(DanceSteps.step("shuffle_dance", "없는스텝"))
    }

    @Test
    fun `댄스가 아닌 운동에는 기본 동작이 없다`() {
        listOf("squat", "plank", "dumbbell_curl").forEach { id ->
            assertTrue("$id 는 댄스가 아님", DanceSteps.forExercise(id).isEmpty())
            assertEquals(false, DanceSteps.has(id))
        }
    }

    @Test
    fun `스텝 모션은 시작과 끝 자세가 다르고 관절이 화면 안에 있다`() {
        danceIds.forEach { exerciseId ->
            DanceSteps.forExercise(exerciseId).forEach { step ->
                val script = step.script
                assertTrue(
                    "${step.name} 시작·끝 자세가 같음",
                    script.from != script.to
                )
                listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { phase ->
                    val fig = Skeleton.figure(Skeleton.blend(script.from, script.to, phase))
                    val points = listOf(
                        fig.hip, fig.shoulder, fig.head,
                        fig.kneeL, fig.footL, fig.kneeR, fig.footR,
                        fig.elbowL, fig.handL, fig.elbowR, fig.handR
                    )
                    points.forEach { p ->
                        assertTrue(
                            "${step.name} 포즈($phase) 관절이 화면 밖: (${p.x}, ${p.y})",
                            p.x in -0.05f..1.05f && p.y in -0.05f..1.05f
                        )
                    }
                    assertTrue(
                        "${step.name} 다리 길이가 0",
                        kotlin.math.abs(fig.footR.x - fig.hip.x) + kotlin.math.abs(fig.footR.y - fig.hip.y) > 0.1f
                    )
                }
                val ground = Skeleton.groundLevel(script)
                assertTrue("${step.name} 바닥 높이 $ground", ground in 0.6f..0.98f)
            }
        }
    }

    @Test
    fun `스텝 자세를 미리보기용으로 내보낸다`() {
        val outDir = File("build/dance-preview").apply { mkdirs() }
        val json = buildString {
            append("[")
            var first = true
            danceIds.forEach { exerciseId ->
                val exerciseName = ExerciseCatalog.byId(exerciseId)?.name ?: exerciseId
                DanceSteps.forExercise(exerciseId).forEach { step ->
                    if (!first) append(",")
                    first = false
                    append("{\"id\":\"${step.id}\",\"name\":\"$exerciseName · ${step.name}\",")
                    append("\"note\":\"${step.rhythm}\",")
                    append("\"from\":${poseJson(step.script.from)},\"to\":${poseJson(step.script.to)}}")
                }
            }
            append("]")
        }
        File(outDir, "steps.json").writeText(json)
        assertTrue(File(outDir, "steps.json").length() > 100)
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

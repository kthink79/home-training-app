package com.homet.trainer.data

import com.homet.trainer.session.SessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 프리셋 코스 4종 + 나만의 루틴 저장 형식 검증. */
class RoutineTest {

    @Test
    fun `추천 프리셋은 4종이고 id가 겹치지 않는다`() {
        assertEquals(4, RoutineCatalog.presets.size)
        assertEquals(4, RoutineCatalog.presets.map { it.id }.toSet().size)
        assertEquals(
            listOf("preset_lower", "preset_upper_dumbbell", "preset_cardio", "preset_lowback"),
            RoutineCatalog.presets.map { it.id }
        )
        assertTrue(RoutineCatalog.presets.all { it.preset })
    }

    @Test
    fun `프리셋 이름과 설명이 채워져 있고 운동이 3개 이상이다`() {
        RoutineCatalog.presets.forEach { routine ->
            assertTrue(routine.name.isNotBlank())
            assertTrue(routine.description.isNotBlank())
            assertTrue("${routine.name} 운동 수", routine.items.size >= 3)
            assertTrue(routine.totalSets > 0)
            assertTrue(routine.estimatedMinutes >= 1)
        }
    }

    @Test
    fun `프리셋의 모든 운동은 카탈로그에 있고 설정 범위를 지킨다`() {
        RoutineCatalog.presets.forEach { routine ->
            routine.items.forEach { item ->
                val exercise = item.exercise
                assertNotNull("없는 운동: ${item.exerciseId}", exercise)
                assertTrue("${item.exerciseId} 세트", item.sets in SessionConfig.MIN_SETS..SessionConfig.MAX_SETS)
                assertTrue("${item.exerciseId} 횟수", item.reps in SessionConfig.MIN_REPS..SessionConfig.MAX_REPS)
                assertTrue("${item.exerciseId} 시간", item.seconds in SessionConfig.MIN_SECONDS..SessionConfig.MAX_SECONDS)
                assertTrue("${item.exerciseId} 휴식", item.restSeconds in 0..SessionConfig.MAX_REST)
                val config = item.toConfig()
                assertEquals(exercise!!.moveType, config.moveType)
                assertEquals(item.sets, config.sets)
            }
        }
    }

    @Test
    fun `상체 아령 코스에는 아령 운동이 들어 있다`() {
        val upper = RoutineCatalog.upperDumbbell
        assertTrue(upper.usesDumbbell)
        assertTrue(upper.items.count { it.exercise?.isDumbbell == true } >= 3)
    }

    @Test
    fun `하체 집중 코스는 하체 운동만으로 구성된다`() {
        val lower = RoutineCatalog.lowerFocus
        assertTrue(lower.items.all { it.exercise?.group == MuscleGroup.LOWER })
    }

    @Test
    fun `시간형 운동은 toConfig에서 시간형으로 유지된다`() {
        val plankItem = RoutineItem("plank", sets = 3, seconds = 40, restSeconds = 30)
        val config = plankItem.toConfig()
        assertEquals(MoveType.TIME, config.moveType)
        assertEquals(40, config.seconds)
        assertEquals(120, plankItem.workSeconds())
    }

    @Test
    fun `루틴 예상 시간은 동작 시간과 휴식을 더한다`() {
        val routine = Routine(
            id = "t", name = "테스트",
            items = listOf(
                RoutineItem("squat", sets = 2, reps = 10, restSeconds = 30),
                RoutineItem("plank", sets = 1, seconds = 30, restSeconds = 30)
            )
        )
        // squat 2×10×3초=60초 + 세트 휴식 30초 + 전환 휴식 30초 + plank 30초 = 150초
        assertEquals(150, routine.estimatedSeconds())
        assertEquals(3, routine.estimatedMinutes)
    }

    @Test
    fun `저장 형식은 왕복 변환된다`() {
        val routine = Routine(
            id = "my_1",
            name = "아침 코스",
            description = "가볍게",
            items = listOf(
                RoutineItem("squat", 3, 12, 30, 40, 1.0f),
                RoutineItem("plank", 2, 10, 30, 30, 0.75f)
            )
        )
        val decoded = RoutineCodec.decode(RoutineCodec.encode(routine))
        assertEquals(routine, decoded)
    }

    @Test
    fun `여러 루틴도 한 번에 왕복 변환된다`() {
        val list = listOf(
            Routine("a", "첫째", "설명", listOf(RoutineItem("squat")), preset = false),
            Routine("b", "둘째", "", listOf(RoutineItem("burpee"), RoutineItem("plank")), preset = true)
        )
        assertEquals(list, RoutineCodec.decodeAll(RoutineCodec.encodeAll(list)))
    }

    @Test
    fun `이름에 구분자가 있어도 안전하게 저장된다`() {
        val routine = Routine("x", "상체|하체", "줄바꿈\n포함", listOf(RoutineItem("squat")))
        val decoded = RoutineCodec.decode(RoutineCodec.encode(routine))
        assertNotNull(decoded)
        assertEquals("x", decoded!!.id)
        assertTrue(decoded.name.contains("상체"))
        assertTrue(decoded.description.isNotBlank())
    }

    @Test
    fun `깨진 문자열은 무시한다`() {
        assertNull(RoutineCodec.decode(null))
        assertNull(RoutineCodec.decode("   "))
        assertNull(RoutineCodec.decode("id만있음"))
        assertNull(RoutineCodec.decode("id|이름\nsquat|3|999|30|30"))
        assertEquals(0, RoutineCodec.decodeAll("garbage").size)
    }

    @Test
    fun `프리셋 조회가 맞는다`() {
        assertEquals("하체 집중", RoutineCatalog.byId("preset_lower")?.name)
        assertNull(RoutineCatalog.byId("없는루틴"))
        assertEquals("허리 부담 적은 코어·스트레칭", RoutineCatalog.byId("preset_lowback")?.name)
    }
}

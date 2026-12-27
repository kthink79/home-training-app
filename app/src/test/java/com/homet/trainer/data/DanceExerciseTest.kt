package com.homet.trainer.data

import com.homet.trainer.session.SessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v0.4.5 댄스 유산소 4종 검증.
 *
 * - 요청한 id·이름·45초 시간형·댄스 탭 배정
 * - 층간 소음 대체 동작·호흡법·MET·허리 안내
 * - 홈 필터(댄스 탭 / 맨몸)와 칼로리 추정이 일반 유산소처럼 동작하는지
 */
class DanceExerciseTest {

    private val danceIds = listOf(
        "shuffle_dance",
        "rhythm_step_touch",
        "grapevine_step",
        "bounce_cardio_dance"
    )

    private val danceNames = listOf(
        "셔플 댄스",
        "리듬 스텝 터치",
        "그래이프바인 스텝",
        "바운스 카디오 댄스"
    )

    @Test
    fun `댄스 4종이 요청한 id와 이름으로 들어 있다`() {
        assertEquals(danceIds, ExerciseCatalog.dances.map { it.id })
        assertEquals(danceNames, ExerciseCatalog.dances.map { it.name })
        assertEquals(4, ExerciseCatalog.dances.size)
        danceIds.forEach { id -> assertNotNull("댄스 누락: $id", ExerciseCatalog.byId(id)) }
    }

    @Test
    fun `댄스 4종은 모두 45초 시간형 유산소다`() {
        ExerciseCatalog.dances.forEach { dance ->
            assertEquals("${dance.name} 부위", MuscleGroup.DANCE, dance.group)
            assertEquals("${dance.name} 유형", MoveType.TIME, dance.moveType)
            assertTrue("${dance.name} 시간형이어야 함", dance.isTimeBased)
            assertEquals("${dance.name} 기본 시간", 45, dance.defaultSeconds)
            assertEquals("${dance.name} 목표 문구", "45초", dance.defaultGoalLabel)
            assertEquals("${dance.name} 장비", Equipment.BODYWEIGHT, dance.equipment)
            assertTrue("${dance.name} 자세 포인트 3개", dance.formPoints.size >= 3)
            assertTrue("${dance.name} 자세 포인트가 비어 있음", dance.formPoints.none { it.isBlank() })
            assertTrue("${dance.name} 목표 부위", dance.targets.isNotBlank())
        }
    }

    @Test
    fun `댄스에는 층간 소음 대체 동작과 호흡법이 있다`() {
        ExerciseCatalog.dances.forEach { dance ->
            val alternative = dance.quietAlternative
            assertNotNull("${dance.name} 무소음 대체 동작 필요", alternative)
            assertTrue("${dance.name} 대체 동작이 비어 있음", !alternative.isNullOrBlank())
            assertTrue("${dance.name} 호흡 팁", dance.breathingTip.isNotBlank())
        }
        assertTrue(ExerciseCatalog.quietFriendly.containsAll(ExerciseCatalog.dances))
    }

    @Test
    fun `댄스 MET는 유산소 수준이고 세션 설정을 만들 수 있다`() {
        ExerciseCatalog.dances.forEach { dance ->
            assertTrue("${dance.name} MET ${dance.met}", dance.met in 5.0f..8.0f)
            assertTrue(dance.defaultSeconds in SessionConfig.MIN_SECONDS..SessionConfig.MAX_SECONDS)
            val config = SessionConfig(
                moveType = dance.moveType,
                sets = 3,
                seconds = dance.defaultSeconds
            )
            assertEquals(3 * 45 * 1000L, config.setDurationMillis * 3)
        }
    }

    @Test
    fun `댄스 칼로리는 같은 시간의 플랭크보다 많다`() {
        val dance = CalorieEstimator.kcal(ExerciseCatalog.shuffleDance, 3, 10, 45)
        val plank = CalorieEstimator.kcal(ExerciseCatalog.plank, 3, 10, 45)
        assertTrue("댄스 $dance kcal, 플랭크 $plank kcal", dance > plank)
        assertEquals(
            CalorieEstimator.workMinutes(ExerciseCatalog.plank, 3, 10, 45),
            CalorieEstimator.workMinutes(ExerciseCatalog.shuffleDance, 3, 10, 45),
            0.0001
        )
    }

    @Test
    fun `홈 댄스 탭 필터는 댄스 4종만 보여 준다`() {
        val danceOnly = ExerciseCatalog.filtered(group = MuscleGroup.DANCE)
        assertEquals(4, danceOnly.size)
        assertTrue(danceOnly.all { it.group == MuscleGroup.DANCE })
        assertEquals(4, ExerciseCatalog.filtered(MuscleGroup.DANCE, Equipment.BODYWEIGHT).size)
        assertEquals(0, ExerciseCatalog.filtered(MuscleGroup.DANCE, Equipment.DUMBBELL).size)
        assertEquals(34, ExerciseCatalog.filtered().size)
        assertEquals(27, ExerciseCatalog.filtered(equipment = Equipment.BODYWEIGHT).size)
    }

    @Test
    fun `댄스는 허리 부담 필터를 켜면 빠진다`() {
        val lowBack = ExerciseCatalog.filtered(lowBackOnly = true)
        assertFalse(lowBack.any { it.group == MuscleGroup.DANCE })
        ExerciseCatalog.dances.filter { it.lowBackNote != null }.forEach {
            assertTrue("${it.name} 허리 안내가 비어 있음", it.lowBackNote!!.isNotBlank())
        }
    }

    @Test
    fun `댄스 4종 모두 영상 배지를 가지고 네 댄스 모두 민트·테오·루미나 영상이 있다`() {
        assertTrue(ExerciseCatalog.dances.all { it.hasSampleVideo })
        // 기본 캐릭터는 노출 코치 목록(민트·테오, v0.4.29부터)에서 영상이 가진 첫 캐릭터다.
        // v0.4.24부터 민트도 댄스 4종(바운스 카디오·그래이프바인·리듬 스텝 터치·셔플)을 가져 기본이 민트다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("shuffle_dance"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("bounce_cardio_dance"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("grapevine_step"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("rhythm_step_touch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "shuffle_dance"))
        assertEquals(
            "mint_shuffle_dance",
            ExerciseVideoRegistry.resolve("mint", "shuffle_dance", ExerciseVideoRegistry.shippedNames)
        )
        assertEquals(
            "lumina_shuffle_dance",
            ExerciseVideoRegistry.resolve("lumina", "shuffle_dance", ExerciseVideoRegistry.shippedNames)
        )
        assertEquals(
            "theo_shuffle_dance",
            ExerciseVideoRegistry.resolve("theo", "shuffle_dance", ExerciseVideoRegistry.shippedNames)
        )
    }
}

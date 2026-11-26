package com.homet.trainer.data

import com.homet.trainer.session.SessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 14종 맨몸 운동 목록의 무결성 검증. */
class ExerciseCatalogTest {

    private val requiredNames = listOf(
        "스쿼트", "런지", "글루트 브릿지", "카프 레이즈",
        "푸시업", "파이크 푸시업", "슈퍼맨 등운동",
        "크런치·윗몸일으키기", "레그 레이즈", "플랭크", "바이시클 크런치",
        "팔벌려뛰기", "마운틴 클라이머", "버피"
    )

    @Test
    fun `운동은 정확히 14종`() {
        assertEquals(14, ExerciseCatalog.all.size)
    }

    @Test
    fun `요청한 14종 이름이 모두 들어 있다`() {
        val names = ExerciseCatalog.all.map { it.name }
        requiredNames.forEach { required ->
            assertTrue("빠진 운동: $required", names.contains(required))
        }
    }

    @Test
    fun `id는 중복 없이 비어 있지 않다`() {
        val ids = ExerciseCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() && it.none { ch -> ch.isWhitespace() } })
    }

    @Test
    fun `부위별 구성은 하체 4 상체 3 코어 4 전신 3`() {
        assertEquals(4, ExerciseCatalog.all.count { it.group == MuscleGroup.LOWER })
        assertEquals(3, ExerciseCatalog.all.count { it.group == MuscleGroup.UPPER })
        assertEquals(4, ExerciseCatalog.all.count { it.group == MuscleGroup.CORE })
        assertEquals(3, ExerciseCatalog.all.count { it.group == MuscleGroup.FULL_BODY })
    }

    @Test
    fun `시간형은 플랭크 하나이고 나머지는 횟수형`() {
        val timeBased = ExerciseCatalog.all.filter { it.moveType == MoveType.TIME }
        assertEquals(listOf("plank"), timeBased.map { it.id })
        assertEquals("플랭크", timeBased.first().name)
    }

    @Test
    fun `층간 소음 대체 동작은 유산소 운동에 안내된다`() {
        listOf("jumping_jack", "mountain_climber", "burpee").forEach { id ->
            val exercise = ExerciseCatalog.byId(id)
            assertNotNull(exercise)
            assertNotNull("$id 무소음 대체 동작 필요", exercise!!.quietAlternative)
        }
    }

    @Test
    fun `모든 운동은 자세 포인트를 2개 이상 가진다`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue("${exercise.name} 자세 포인트 부족", exercise.formPoints.size >= 2)
            assertTrue("${exercise.name} 자세 포인트가 비어 있음", exercise.formPoints.none { it.isBlank() })
        }
    }

    @Test
    fun `기본값은 설정 가능 범위 안에 있다`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue(exercise.defaultReps in SessionConfig.MIN_REPS..SessionConfig.MAX_REPS)
            assertTrue(exercise.defaultSeconds in SessionConfig.MIN_SECONDS..SessionConfig.MAX_SECONDS)
            assertNotNull(exercise.targets)
        }
    }

    @Test
    fun `스쿼트에만 샘플 영상 표시가 붙는다`() {
        assertEquals(listOf("squat"), ExerciseCatalog.all.filter { it.hasSampleVideo }.map { it.id })
    }

    @Test
    fun `byId와 byGroup 조회가 맞는다`() {
        assertEquals("스쿼트", ExerciseCatalog.byId("squat")?.name)
        assertNull(ExerciseCatalog.byId("없는운동"))
        assertEquals(4, ExerciseCatalog.byGroup(MuscleGroup.LOWER).size)
        assertEquals(14, ExerciseCatalog.byGroup(null).size)
    }
}

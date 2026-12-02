package com.homet.trainer.data

import com.homet.trainer.session.SessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 맨몸 14종 + 아령 5종 = 19종 운동 목록의 무결성 검증. */
class ExerciseCatalogTest {

    private val bodyweightNames = listOf(
        "스쿼트", "런지", "글루트 브릿지", "카프 레이즈",
        "푸시업", "파이크 푸시업", "슈퍼맨 등운동",
        "크런치·윗몸일으키기", "레그 레이즈", "플랭크", "바이시클 크런치",
        "팔벌려뛰기", "마운틴 클라이머", "버피"
    )

    private val dumbbellNames = listOf(
        "덤벨 고블릿 스쿼트", "덤벨 숄더프레스", "덤벨 바이셉스 컬",
        "덤벨 벤트오버 로우", "덤벨 루마니안 데드리프트"
    )

    @Test
    fun `운동은 정확히 19종`() {
        assertEquals(19, ExerciseCatalog.all.size)
        assertEquals(19, ExerciseCatalog.totalCount)
    }

    @Test
    fun `요청한 19종 이름이 모두 들어 있다`() {
        val names = ExerciseCatalog.all.map { it.name }
        (bodyweightNames + dumbbellNames).forEach { required ->
            assertTrue("빠진 운동: $required", names.contains(required))
        }
    }

    @Test
    fun `아령 5종의 id가 요청대로다`() {
        assertEquals(
            listOf(
                "dumbbell_squat",
                "dumbbell_shoulder_press",
                "dumbbell_curl",
                "dumbbell_bent_over_row",
                "dumbbell_deadlift"
            ),
            ExerciseCatalog.dumbbells.map { it.id }
        )
    }

    @Test
    fun `id는 중복 없이 비어 있지 않다`() {
        val ids = ExerciseCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() && it.none { ch -> ch.isWhitespace() } })
    }

    @Test
    fun `부위별 구성은 하체 6 상체 6 코어 4 전신 3`() {
        assertEquals(6, ExerciseCatalog.all.count { it.group == MuscleGroup.LOWER })
        assertEquals(6, ExerciseCatalog.all.count { it.group == MuscleGroup.UPPER })
        assertEquals(4, ExerciseCatalog.all.count { it.group == MuscleGroup.CORE })
        assertEquals(3, ExerciseCatalog.all.count { it.group == MuscleGroup.FULL_BODY })
    }

    @Test
    fun `장비 구성은 맨몸 14 아령 5`() {
        assertEquals(14, ExerciseCatalog.all.count { it.equipment == Equipment.BODYWEIGHT })
        assertEquals(5, ExerciseCatalog.all.count { it.equipment == Equipment.DUMBBELL })
        assertEquals(5, ExerciseCatalog.dumbbells.size)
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
    fun `모든 운동은 자세 포인트 2개 이상과 호흡 가이드를 가진다`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue("${exercise.name} 자세 포인트 부족", exercise.formPoints.size >= 2)
            assertTrue("${exercise.name} 자세 포인트가 비어 있음", exercise.formPoints.none { it.isBlank() })
            assertTrue("${exercise.name} 호흡 팁 없음", exercise.breathingTip.isNotBlank())
        }
    }

    @Test
    fun `기본값은 설정 가능 범위 안에 있고 MET가 0보다 크다`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue(exercise.defaultReps in SessionConfig.MIN_REPS..SessionConfig.MAX_REPS)
            assertTrue(exercise.defaultSeconds in SessionConfig.MIN_SECONDS..SessionConfig.MAX_SECONDS)
            assertTrue("${exercise.name} MET", exercise.met in 2.0f..12.0f)
            assertNotNull(exercise.targets)
        }
    }

    @Test
    fun `영상이 들어 있는 네 종목에만 샘플 영상 표시가 붙는다`() {
        assertEquals(
            listOf("squat", "lunge", "glute_bridge", "calf_raise"),
            ExerciseCatalog.all.filter { it.hasSampleVideo }.map { it.id }
        )
    }

    @Test
    fun `허리 부담 적은 운동은 필터와 배지에 쓰인다`() {
        assertTrue(ExerciseCatalog.lowBackFriendly.size >= 6)
        assertTrue(ExerciseCatalog.lowBackFriendly.all { it.lowBackFriendly })
        ExerciseCatalog.all.filter { it.lowBackNote != null }.forEach {
            assertTrue("${it.name} 허리 안내가 비어 있음", it.lowBackNote!!.isNotBlank())
        }
        // 허리 부담 적은 종목에는 하나 이상의 안내가 붙는다.
        assertTrue(ExerciseCatalog.lowBackFriendly.any { it.lowBackNote != null })
        // 허리 부담 적은 프리셋 코스가 실제로 필터 결과만으로 만들어질 수 있어야 한다.
        RoutineCatalog.lowBackCore.items.forEach { item ->
            assertTrue(
                "${item.exerciseId} 는 허리 부담 적은 종목이 아님",
                ExerciseCatalog.byId(item.exerciseId)?.lowBackFriendly == true
            )
        }
    }

    @Test
    fun `장비와 허리 필터를 조합할 수 있다`() {
        assertEquals(5, ExerciseCatalog.byEquipment(Equipment.DUMBBELL).size)
        assertEquals(14, ExerciseCatalog.byEquipment(Equipment.BODYWEIGHT).size)
        assertEquals(19, ExerciseCatalog.byEquipment(null).size)

        val dumbbellOnly = ExerciseCatalog.filtered(equipment = Equipment.DUMBBELL)
        assertEquals(5, dumbbellOnly.size)
        assertTrue(dumbbellOnly.all { it.isDumbbell })

        val lowBack = ExerciseCatalog.filtered(lowBackOnly = true)
        assertTrue(lowBack.isNotEmpty())
        assertTrue(lowBack.all { it.lowBackFriendly })

        val lowerDumbbell = ExerciseCatalog.filtered(MuscleGroup.LOWER, Equipment.DUMBBELL)
        assertTrue(lowerDumbbell.all { it.group == MuscleGroup.LOWER && it.isDumbbell })
        assertEquals(2, lowerDumbbell.size)

        assertEquals(19, ExerciseCatalog.filtered().size)
    }

    @Test
    fun `byId와 byGroup 조회가 맞는다`() {
        assertEquals("스쿼트", ExerciseCatalog.byId("squat")?.name)
        assertEquals("덤벨 고블릿 스쿼트", ExerciseCatalog.byId("dumbbell_squat")?.name)
        assertNull(ExerciseCatalog.byId("없는운동"))
        assertEquals(6, ExerciseCatalog.byGroup(MuscleGroup.LOWER).size)
        assertEquals(19, ExerciseCatalog.byGroup(null).size)
    }

    @Test
    fun `아령 종목에는 장비 배지가 필요하다`() {
        ExerciseCatalog.dumbbells.forEach { exercise ->
            assertEquals(Equipment.DUMBBELL, exercise.equipment)
            assertTrue("${exercise.name} 는 소음이 적어야 한다", exercise.quietAlternative != null)
            assertFalse(exercise.hasSampleVideo)
        }
    }
}

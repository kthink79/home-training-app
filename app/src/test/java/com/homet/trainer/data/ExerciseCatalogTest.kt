package com.homet.trainer.data

import com.homet.trainer.session.SessionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 맨몸 27종(댄스 4종 포함) + 아령 7종 = 34종 운동 목록의 무결성 검증. */
class ExerciseCatalogTest {

    private val bodyweightNames = listOf(
        "스쿼트", "런지", "글루트 브릿지", "카프 레이즈",
        "와이드 스쿼트", "사이드 런지", "월 싯",
        "푸시업", "파이크 푸시업", "슈퍼맨 등운동", "체어 딥스", "플랭크 숄더 탭",
        "크런치·윗몸일으키기", "레그 레이즈", "플랭크", "바이시클 크런치",
        "버드독", "데드버그", "사이드 플랭크",
        "팔벌려뛰기", "마운틴 클라이머", "버피", "하이 니즈",
        "셔플 댄스", "리듬 스텝 터치", "그래이프바인 스텝", "바운스 카디오 댄스"
    )

    private val dumbbellNames = listOf(
        "덤벨 고블릿 스쿼트", "덤벨 숄더프레스", "덤벨 바이셉스 컬",
        "덤벨 벤트오버 로우", "덤벨 루마니안 데드리프트",
        "덤벨 레터럴 레이즈", "덤벨 러시안 트위스트"
    )

    @Test
    fun `운동은 정확히 34종`() {
        assertEquals(34, ExerciseCatalog.all.size)
        assertEquals(34, ExerciseCatalog.totalCount)
    }

    @Test
    fun `요청한 34종 이름이 모두 들어 있다`() {
        val names = ExerciseCatalog.all.map { it.name }
        (bodyweightNames + dumbbellNames).forEach { required ->
            assertTrue("빠진 운동: $required", names.contains(required))
        }
        assertEquals(bodyweightNames.size, 27)
        assertEquals(dumbbellNames.size, 7)
    }

    @Test
    fun `v0_4_4 신규 11종의 id가 요청대로다`() {
        val newIds = listOf(
            "wide_squat", "wall_sit", "side_lunge",
            "chair_dips", "shoulder_tap",
            "bird_dog", "dead_bug", "side_plank",
            "high_knees",
            "dumbbell_lateral_raise", "dumbbell_russian_twist"
        )
        newIds.forEach { id ->
            val exercise = ExerciseCatalog.byId(id)
            assertNotNull("신규 운동 누락: $id", exercise)
            assertTrue("${exercise!!.name} 자세 포인트는 3개", exercise.formPoints.size >= 3)
            assertTrue("${exercise.name} 호흡 팁 없음", exercise.breathingTip.isNotBlank())
            assertTrue("${exercise.name} 목표 부위 없음", exercise.targets.isNotBlank())
        }
        assertEquals("와이드 스쿼트", ExerciseCatalog.byId("wide_squat")?.name)
        assertEquals("월 싯", ExerciseCatalog.byId("wall_sit")?.name)
        assertEquals("사이드 런지", ExerciseCatalog.byId("side_lunge")?.name)
        assertEquals("체어 딥스", ExerciseCatalog.byId("chair_dips")?.name)
        assertEquals("플랭크 숄더 탭", ExerciseCatalog.byId("shoulder_tap")?.name)
        assertEquals("버드독", ExerciseCatalog.byId("bird_dog")?.name)
        assertEquals("데드버그", ExerciseCatalog.byId("dead_bug")?.name)
        assertEquals("사이드 플랭크", ExerciseCatalog.byId("side_plank")?.name)
        assertEquals("하이 니즈", ExerciseCatalog.byId("high_knees")?.name)
        assertEquals("덤벨 레터럴 레이즈", ExerciseCatalog.byId("dumbbell_lateral_raise")?.name)
        assertEquals("덤벨 러시안 트위스트", ExerciseCatalog.byId("dumbbell_russian_twist")?.name)
    }

    @Test
    fun `신규 11종은 부위와 장비가 요청대로 배정된다`() {
        fun groupOf(id: String) = ExerciseCatalog.byId(id)!!.group
        assertEquals(MuscleGroup.LOWER, groupOf("wide_squat"))
        assertEquals(MuscleGroup.LOWER, groupOf("wall_sit"))
        assertEquals(MuscleGroup.LOWER, groupOf("side_lunge"))
        assertEquals(MuscleGroup.UPPER, groupOf("chair_dips"))
        assertEquals(MuscleGroup.UPPER, groupOf("shoulder_tap"))
        assertEquals(MuscleGroup.CORE, groupOf("bird_dog"))
        assertEquals(MuscleGroup.CORE, groupOf("dead_bug"))
        assertEquals(MuscleGroup.CORE, groupOf("side_plank"))
        assertEquals(MuscleGroup.FULL_BODY, groupOf("high_knees"))
        assertEquals(MuscleGroup.UPPER, groupOf("dumbbell_lateral_raise"))
        assertEquals(MuscleGroup.CORE, groupOf("dumbbell_russian_twist"))

        listOf("dumbbell_lateral_raise", "dumbbell_russian_twist").forEach { id ->
            assertEquals(Equipment.DUMBBELL, ExerciseCatalog.byId(id)!!.equipment)
        }
        assertEquals(Equipment.BODYWEIGHT, ExerciseCatalog.byId("bird_dog")!!.equipment)
    }

    @Test
    fun `아령 7종의 id가 요청대로다`() {
        assertEquals(
            listOf(
                "dumbbell_squat",
                "dumbbell_shoulder_press",
                "dumbbell_curl",
                "dumbbell_bent_over_row",
                "dumbbell_deadlift",
                "dumbbell_lateral_raise",
                "dumbbell_russian_twist"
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
    fun `부위별 구성은 하체 9 상체 9 코어 8 전신 4 댄스 4`() {
        assertEquals(9, ExerciseCatalog.all.count { it.group == MuscleGroup.LOWER })
        assertEquals(9, ExerciseCatalog.all.count { it.group == MuscleGroup.UPPER })
        assertEquals(8, ExerciseCatalog.all.count { it.group == MuscleGroup.CORE })
        assertEquals(4, ExerciseCatalog.all.count { it.group == MuscleGroup.FULL_BODY })
        assertEquals(4, ExerciseCatalog.all.count { it.group == MuscleGroup.DANCE })
        assertEquals(5, MuscleGroup.entries.size)
        assertEquals("댄스", MuscleGroup.DANCE.label)
        assertEquals("💃", MuscleGroup.DANCE.emoji)
    }

    @Test
    fun `장비 구성은 맨몸 27 아령 7`() {
        assertEquals(27, ExerciseCatalog.all.count { it.equipment == Equipment.BODYWEIGHT })
        assertEquals(7, ExerciseCatalog.all.count { it.equipment == Equipment.DUMBBELL })
        assertEquals(7, ExerciseCatalog.dumbbells.size)
    }

    @Test
    fun `시간형은 플랭크 계열 세 종과 댄스 네 종이고 나머지는 횟수형`() {
        val timeBased = ExerciseCatalog.all.filter { it.moveType == MoveType.TIME }
        assertEquals(
            listOf(
                "wall_sit", "plank", "side_plank",
                "shuffle_dance", "rhythm_step_touch", "grapevine_step", "bounce_cardio_dance"
            ),
            timeBased.map { it.id }
        )
        assertEquals("플랭크", ExerciseCatalog.byId("plank")?.name)
        assertEquals(7, timeBased.size)
    }

    @Test
    fun `층간 소음 대체 동작은 유산소 운동에 안내된다`() {
        listOf(
            "jumping_jack", "mountain_climber", "burpee", "high_knees",
            "shuffle_dance", "rhythm_step_touch", "grapevine_step", "bounce_cardio_dance"
        ).forEach { id ->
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
    fun `34종 운동 모두 샘플 영상 표시가 붙는다`() {
        assertEquals(
            listOf(
                "squat", "lunge", "wide_squat", "side_lunge", "wall_sit", "glute_bridge", "calf_raise",
                "push_up", "pike_push_up", "superman", "chair_dips", "shoulder_tap", "crunch",
                "leg_raise", "plank", "bicycle_crunch", "bird_dog", "dead_bug", "side_plank",
                "jumping_jack", "mountain_climber", "burpee", "high_knees", "shuffle_dance",
                "rhythm_step_touch", "grapevine_step", "bounce_cardio_dance",
                "dumbbell_squat", "dumbbell_shoulder_press", "dumbbell_curl", "dumbbell_bent_over_row",
                "dumbbell_deadlift", "dumbbell_lateral_raise", "dumbbell_russian_twist"
            ),
            ExerciseCatalog.all.filter { it.hasSampleVideo }.map { it.id }
        )
        assertTrue(ExerciseCatalog.all.all { it.hasSampleVideo })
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
    fun `허리 부담 적은 신규 종목이 배지와 안내를 가진다`() {
        listOf("wide_squat", "wall_sit", "bird_dog", "dead_bug").forEach { id ->
            val exercise = ExerciseCatalog.byId(id)!!
            assertTrue("$id 허리 부담 적은 종목이어야 함", exercise.lowBackFriendly)
            assertNotNull("$id 허리 안내 필요", exercise.lowBackNote)
        }
    }

    @Test
    fun `장비와 허리 필터를 조합할 수 있다`() {
        assertEquals(7, ExerciseCatalog.byEquipment(Equipment.DUMBBELL).size)
        assertEquals(27, ExerciseCatalog.byEquipment(Equipment.BODYWEIGHT).size)
        assertEquals(34, ExerciseCatalog.byEquipment(null).size)

        val dumbbellOnly = ExerciseCatalog.filtered(equipment = Equipment.DUMBBELL)
        assertEquals(7, dumbbellOnly.size)
        assertTrue(dumbbellOnly.all { it.isDumbbell })

        val lowBack = ExerciseCatalog.filtered(lowBackOnly = true)
        assertTrue(lowBack.isNotEmpty())
        assertTrue(lowBack.all { it.lowBackFriendly })

        val lowerDumbbell = ExerciseCatalog.filtered(MuscleGroup.LOWER, Equipment.DUMBBELL)
        assertTrue(lowerDumbbell.all { it.group == MuscleGroup.LOWER && it.isDumbbell })
        assertEquals(2, lowerDumbbell.size)

        val coreDumbbell = ExerciseCatalog.filtered(MuscleGroup.CORE, Equipment.DUMBBELL)
        assertEquals(listOf("dumbbell_russian_twist"), coreDumbbell.map { it.id })

        assertEquals(34, ExerciseCatalog.filtered().size)
    }

    @Test
    fun `byId와 byGroup 조회가 맞는다`() {
        assertEquals("스쿼트", ExerciseCatalog.byId("squat")?.name)
        assertEquals("덤벨 고블릿 스쿼트", ExerciseCatalog.byId("dumbbell_squat")?.name)
        assertEquals("버드독", ExerciseCatalog.byId("bird_dog")?.name)
        assertNull(ExerciseCatalog.byId("없는운동"))
        assertEquals(9, ExerciseCatalog.byGroup(MuscleGroup.LOWER).size)
        assertEquals(34, ExerciseCatalog.byGroup(null).size)
        assertEquals(4, ExerciseCatalog.byGroup(MuscleGroup.DANCE).size)
        assertEquals(ExerciseCatalog.dances, ExerciseCatalog.byGroup(MuscleGroup.DANCE))
    }

    @Test
    fun `아령 종목에는 장비 배지가 필요하다`() {
        ExerciseCatalog.dumbbells.forEach { exercise ->
            assertEquals(Equipment.DUMBBELL, exercise.equipment)
            assertTrue("${exercise.name} 는 소음이 적어야 한다", exercise.quietAlternative != null)
            // v0.4.11: 아령 7종 모두 테오 영상이 들어와 전부 샘플 영상이 있다.
            assertEquals(
                "${exercise.name} 샘플 영상 여부",
                exercise.id in setOf(
                    "dumbbell_squat", "dumbbell_shoulder_press", "dumbbell_curl",
                    "dumbbell_bent_over_row", "dumbbell_deadlift", "dumbbell_lateral_raise",
                    "dumbbell_russian_twist"
                ),
                exercise.hasSampleVideo
            )
        }
    }
}

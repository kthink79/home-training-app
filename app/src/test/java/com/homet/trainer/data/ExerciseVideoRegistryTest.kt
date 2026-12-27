package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseVideoRegistryTest {

    private val shipped = setOf("mint_squat")

    @Test
    fun `캐릭터 전용 영상이 있으면 그것을 고른다`() {
        val available = setOf("mint_squat", "squat")
        assertEquals("mint_squat", ExerciseVideoRegistry.resolve("mint", "squat", available))
    }

    @Test
    fun `캐릭터 전용이 없으면 공용 영상으로 떨어진다`() {
        val available = setOf("mint_squat", "squat")
        assertEquals("squat", ExerciseVideoRegistry.resolve("luna", "squat", available))
    }

    @Test
    fun `영상이 전혀 없으면 null`() {
        assertNull(ExerciseVideoRegistry.resolve("luna", "burpee", shipped))
        assertNull(ExerciseVideoRegistry.resolve("mint", "plank", shipped))
    }

    @Test
    fun `후보 이름 규칙은 캐릭터_운동 다음 공용`() {
        assertEquals(
            listOf("theo_push_up", "push_up"),
            ExerciseVideoRegistry.candidates("theo", "push_up")
        )
    }

    @Test
    fun `빌드에 들어 있는 영상은 네 캐릭터 103종`() {
        assertEquals(
            setOf(
                "mint_squat", "mint_lunge", "mint_glute_bridge", "mint_calf_raise",
                "mint_wide_squat", "mint_jumping_jack",
                "mint_side_lunge", "mint_high_knees", "mint_wall_sit", "mint_dumbbell_squat",
                "mint_dumbbell_curl", "mint_dumbbell_shoulder_press", "mint_dumbbell_lateral_raise",
                "mint_dumbbell_bent_over_row", "mint_dumbbell_deadlift", "mint_dumbbell_russian_twist",
                "mint_push_up", "mint_pike_push_up", "mint_chair_dips", "mint_plank", "mint_side_plank",
                "mint_shoulder_tap", "mint_crunch", "mint_bicycle_crunch", "mint_leg_raise", "mint_dead_bug",
                "mint_bird_dog", "mint_superman", "mint_burpee", "mint_mountain_climber",
                "mint_bounce_cardio_dance", "mint_grapevine_step", "mint_rhythm_step_touch", "mint_shuffle_dance",
                "luna_squat",
                "theo_squat", "theo_lunge", "theo_glute_bridge", "theo_calf_raise",
                "theo_push_up", "theo_wide_squat", "theo_jumping_jack",
                "theo_side_lunge", "theo_high_knees", "theo_dumbbell_curl",
                "theo_dumbbell_shoulder_press", "theo_dumbbell_lateral_raise", "theo_mountain_climber",
                "theo_dumbbell_squat", "theo_dumbbell_bent_over_row", "theo_dumbbell_deadlift",
                "theo_dumbbell_russian_twist", "theo_burpee", "theo_wall_sit", "theo_pike_push_up",
                "theo_superman", "theo_shoulder_tap", "theo_crunch",
                "theo_chair_dips", "theo_leg_raise", "theo_plank", "theo_bicycle_crunch",
                "theo_bird_dog", "theo_dead_bug", "theo_side_plank", "theo_shuffle_dance",
                "theo_rhythm_step_touch", "theo_grapevine_step", "theo_bounce_cardio_dance",
                "lumina_squat", "lumina_lunge", "lumina_glute_bridge", "lumina_calf_raise",
                "lumina_shuffle_dance", "lumina_wide_squat", "lumina_side_lunge",
                "lumina_jumping_jack", "lumina_dumbbell_curl",
                "lumina_dumbbell_squat", "lumina_dumbbell_shoulder_press",
                "lumina_dumbbell_lateral_raise", "lumina_high_knees",
                "lumina_rhythm_step_touch", "lumina_bounce_cardio_dance", "lumina_wall_sit",
                "lumina_dumbbell_bent_over_row", "lumina_dumbbell_deadlift",
                "lumina_dumbbell_russian_twist", "lumina_plank",
                "lumina_crunch", "lumina_leg_raise", "lumina_bicycle_crunch", "lumina_bird_dog",
                "lumina_burpee", "lumina_chair_dips", "lumina_dead_bug", "lumina_grapevine_step",
                "lumina_mountain_climber", "lumina_pike_push_up", "lumina_push_up",
                "lumina_shoulder_tap", "lumina_side_plank", "lumina_superman"
            ),
            ExerciseVideoRegistry.shippedNames
        )
        assertEquals(103, ExerciseVideoRegistry.shippedNames.size)
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "wide_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "jumping_jack"))
        // v0.4.19 민트 1차 10종.
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "side_lunge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "high_knees"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "wall_sit"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_curl"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_shoulder_press"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_lateral_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_bent_over_row"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_deadlift"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dumbbell_russian_twist"))
        // v0.4.20 민트 2차 10종.
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "push_up"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "pike_push_up"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "chair_dips"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "plank"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "side_plank"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "shoulder_tap"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "crunch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "bicycle_crunch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "leg_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "dead_bug"))
        // v0.4.24 민트 마지막 미제작 8종 — 이제 민트 34/34(모든 종목) 영상이 있다.
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "bird_dog"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "superman"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "burpee"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "mountain_climber"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "bounce_cardio_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "grapevine_step"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "rhythm_step_touch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("luna", "squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "calf_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "push_up"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "wide_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "jumping_jack"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "side_lunge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "high_knees"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_curl"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_shoulder_press"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_lateral_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "mountain_climber"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_bent_over_row"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_deadlift"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dumbbell_russian_twist"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "burpee"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "wall_sit"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "pike_push_up"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "superman"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "shoulder_tap"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "crunch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "chair_dips"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "leg_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "plank"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "bicycle_crunch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "bird_dog"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "dead_bug"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "side_plank"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "rhythm_step_touch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "grapevine_step"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "bounce_cardio_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "lunge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "glute_bridge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "calf_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "wide_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "side_lunge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "jumping_jack"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_curl"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_shoulder_press"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_lateral_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "high_knees"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "rhythm_step_touch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "bounce_cardio_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "wall_sit"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_bent_over_row"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_deadlift"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dumbbell_russian_twist"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "plank"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "crunch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "leg_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "bicycle_crunch"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "bird_dog"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "burpee"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "chair_dips"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "dead_bug"))
        // v0.4.18에서 탱크탑+핫팬츠 복장으로 그래이프바인 스텝 영상을 채워 루미나도 가지게 됐다.
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "grapevine_step"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "mountain_climber"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "pike_push_up"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "push_up"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "shoulder_tap"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "side_plank"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "superman"))
        // 버피·마운틴 클라이머 등은 v0.4.18부터 루미나도 갖지만 루나에는 아직 영상이 없다.
        // v0.4.24에서 민트가 남은 8종을 모두 가져 민트는 34/34종 전부 영상을 가진다.
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "chair_dips"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "plank"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "lunge"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "burpee"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "bird_dog"))
        // 셔플 댄스 영상은 루미나·테오에 더해 v0.4.24부터 민트도 가진다.
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("theo", "shuffle_dance"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "shuffle_dance"))
    }

    @Test
    fun `셔플 댄스 영상은 코치별로 연결되고 기본 캐릭터는 테오다`() {
        assertEquals(
            "lumina_shuffle_dance",
            ExerciseVideoRegistry.resolve("lumina", "shuffle_dance", ExerciseVideoRegistry.shippedNames)
        )
        assertEquals(
            "theo_shuffle_dance",
            ExerciseVideoRegistry.resolve("theo", "shuffle_dance", ExerciseVideoRegistry.shippedNames)
        )
        // 기본 캐릭터는 노출 코치 목록(민트·테오, v0.4.29부터)에서 영상이 있는 첫 캐릭터다.
        // v0.4.24부터 민트가 먼저 영상을 가져 기본은 민트다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("shuffle_dance"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("squat"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("plank"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("burpee"))
        // v0.4.13 루미나 추가 4종도 목록 순서상 앞선 캐릭터(민트·테오)가 기본으로 남는다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("wide_squat"))
        // v0.4.19 민트가 사이드 런지·하이 니즈·덤벨 5종·월 싯·덤벨 스쿼트를 가지면서
        // 목록 첫 캐릭터(민트)가 기본이 된다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("side_lunge"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("jumping_jack"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_curl"))
        // v0.4.14 루미나 추가 4종은 테오가 앞선 캐릭터였지만, 이제 민트가 먼저 영상을 가진다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_squat"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_shoulder_press"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_lateral_raise"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("high_knees"))
        // v0.4.15 루미나 추가 3종도 v0.4.24부터 민트가 먼저 영상을 가진다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("rhythm_step_touch"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("bounce_cardio_dance"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("wall_sit"))
        // v0.4.16 루미나 추가 4종 중 덤벨 3종은 민트, 플랭크도 v0.4.20부터 민트가 먼저다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_bent_over_row"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_deadlift"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dumbbell_russian_twist"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("plank"))
        // v0.4.17 루미나 복부·코어 4종도 v0.4.24부터 모두 민트가 먼저다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("crunch"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("leg_raise"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("bicycle_crunch"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("bird_dog"))
        // v0.4.18 루미나 남은 10종도 v0.4.24부터 모두 민트가 먼저다.
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("burpee"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("chair_dips"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("dead_bug"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("grapevine_step"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("mountain_climber"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("pike_push_up"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("push_up"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("shoulder_tap"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("side_plank"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("superman"))
        assertNull(ExerciseVideoRegistry.defaultCharacterFor("없는운동"))
    }

    @Test
    fun `기본 캐릭터는 노출 코치 민트·테오 중에서만 고른다`() {
        ExerciseCatalog.all.forEach { exercise ->
            val id = ExerciseVideoRegistry.defaultCharacterFor(exercise.id)
            assertTrue("${exercise.id} 기본 캐릭터=$id", id == null || id == "mint" || id == "theo")
        }
        // 루나·루미나는 영상이 남아 있어도 기본 캐릭터로 뽑지 않는다.
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "squat"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("squat"))
    }

    @Test
    fun `세로 영상 이름은 실제로 들어 있는 영상과 같다`() {
        assertTrue(ExerciseVideoRegistry.portraitNames.all { it in ExerciseVideoRegistry.shippedNames })
        assertEquals(103, ExerciseVideoRegistry.portraitNames.size)
        // v0.4.21부터 민트 스쿼트도 720×1280 세로(6초)라 95종 전부 세로 목록에 들어간다.
        assertTrue("mint_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_wide_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_jumping_jack" in ExerciseVideoRegistry.portraitNames)
        // v0.4.19 민트 1차 10종은 모두 세로(720×1280)다.
        assertTrue("mint_side_lunge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_high_knees" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_wall_sit" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_curl" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_shoulder_press" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_lateral_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_bent_over_row" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_deadlift" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dumbbell_russian_twist" in ExerciseVideoRegistry.portraitNames)
        // v0.4.20 민트 2차 10종도 모두 세로(720×1280)다.
        assertTrue("mint_push_up" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_pike_push_up" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_chair_dips" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_plank" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_side_plank" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_shoulder_tap" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_crunch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_bicycle_crunch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_leg_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_dead_bug" in ExerciseVideoRegistry.portraitNames)
        // v0.4.24 민트 마지막 8종도 모두 세로(720×1280)다.
        assertTrue("mint_bird_dog" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_superman" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_burpee" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_mountain_climber" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_bounce_cardio_dance" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_grapevine_step" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_rhythm_step_touch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_shuffle_dance" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_push_up" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_wide_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_jumping_jack" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_side_lunge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_high_knees" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_curl" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_shoulder_press" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_lateral_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_mountain_climber" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_bent_over_row" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_deadlift" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dumbbell_russian_twist" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_burpee" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_wall_sit" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_pike_push_up" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_superman" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_shoulder_tap" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_crunch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_chair_dips" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_leg_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_plank" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_bicycle_crunch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_bird_dog" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_dead_bug" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_side_plank" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_shuffle_dance" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_rhythm_step_touch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_grapevine_step" in ExerciseVideoRegistry.portraitNames)
        assertTrue("theo_bounce_cardio_dance" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_lunge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_glute_bridge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_calf_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_shuffle_dance" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_wide_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_side_lunge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_jumping_jack" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_curl" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_shoulder_press" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_lateral_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_high_knees" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_rhythm_step_touch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_bounce_cardio_dance" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_wall_sit" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_bent_over_row" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_deadlift" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dumbbell_russian_twist" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_plank" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_crunch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_leg_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_bicycle_crunch" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_bird_dog" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_burpee" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_chair_dips" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_dead_bug" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_grapevine_step" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_mountain_climber" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_pike_push_up" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_push_up" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_shoulder_tap" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_side_plank" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_superman" in ExerciseVideoRegistry.portraitNames)
    }

    @Test
    fun `새 영상 파일을 추가하면 코드 수정 없이 매핑된다`() {
        val withLuna = ExerciseVideoRegistry.shippedNames + "luna_burpee"
        assertEquals("luna_burpee", ExerciseVideoRegistry.resolve("luna", "burpee", withLuna))
    }
}

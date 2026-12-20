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
    fun `빌드에 들어 있는 영상은 네 캐릭터 35종`() {
        assertEquals(
            setOf(
                "mint_squat", "mint_lunge", "mint_glute_bridge", "mint_calf_raise",
                "mint_wide_squat", "mint_jumping_jack",
                "luna_squat",
                "theo_squat", "theo_lunge", "theo_glute_bridge", "theo_calf_raise",
                "theo_push_up", "theo_wide_squat", "theo_jumping_jack",
                "theo_side_lunge", "theo_high_knees", "theo_dumbbell_curl",
                "theo_dumbbell_shoulder_press", "theo_dumbbell_lateral_raise", "theo_mountain_climber",
                "theo_dumbbell_squat", "theo_dumbbell_bent_over_row", "theo_dumbbell_deadlift",
                "theo_dumbbell_russian_twist", "theo_burpee", "theo_wall_sit", "theo_pike_push_up",
                "theo_superman", "theo_shoulder_tap", "theo_crunch",
                "lumina_squat", "lumina_lunge", "lumina_glute_bridge", "lumina_calf_raise",
                "lumina_shuffle_dance"
            ),
            ExerciseVideoRegistry.shippedNames
        )
        assertEquals(35, ExerciseVideoRegistry.shippedNames.size)
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "wide_squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "jumping_jack"))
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
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "squat"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "lunge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "glute_bridge"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "calf_raise"))
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("lumina", "shuffle_dance"))
        // 버피·체어 딥스 등은 테오 전용이라 다른 캐릭터에는 아직 영상이 없다.
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("mint", "burpee"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("theo", "chair_dips"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "lunge"))
        // 셔플 댄스 영상은 루미나 전용이다.
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("mint", "shuffle_dance"))
    }

    @Test
    fun `셔플 댄스 영상은 루미나로 연결되고 기본 캐릭터도 루미나다`() {
        assertEquals(
            "lumina_shuffle_dance",
            ExerciseVideoRegistry.resolve("lumina", "shuffle_dance", ExerciseVideoRegistry.shippedNames)
        )
        assertEquals("lumina", ExerciseVideoRegistry.defaultCharacterFor("shuffle_dance"))
        assertEquals("mint", ExerciseVideoRegistry.defaultCharacterFor("squat"))
        assertNull(ExerciseVideoRegistry.defaultCharacterFor("plank"))
    }

    @Test
    fun `세로 영상 이름은 실제로 들어 있는 영상과 같다`() {
        assertTrue(ExerciseVideoRegistry.portraitNames.all { it in ExerciseVideoRegistry.shippedNames })
        assertEquals(34, ExerciseVideoRegistry.portraitNames.size)
        // 민트 스쿼트만 가로 16:9라 세로 목록에서 제외된다.
        assertFalse("mint_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_wide_squat" in ExerciseVideoRegistry.portraitNames)
        assertTrue("mint_jumping_jack" in ExerciseVideoRegistry.portraitNames)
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
        assertTrue("lumina_lunge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_glute_bridge" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_calf_raise" in ExerciseVideoRegistry.portraitNames)
        assertTrue("lumina_shuffle_dance" in ExerciseVideoRegistry.portraitNames)
    }

    @Test
    fun `새 영상 파일을 추가하면 코드 수정 없이 매핑된다`() {
        val withLuna = ExerciseVideoRegistry.shippedNames + "luna_burpee"
        assertEquals("luna_burpee", ExerciseVideoRegistry.resolve("luna", "burpee", withLuna))
    }
}

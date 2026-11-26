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
    fun `빌드에 들어 있는 영상은 민트 코치 스쿼트 한 개`() {
        assertEquals(setOf("mint_squat"), ExerciseVideoRegistry.shippedNames)
        assertTrue(ExerciseVideoRegistry.hasShippedVideo("mint", "squat"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("luna", "squat"))
        assertFalse(ExerciseVideoRegistry.hasShippedVideo("mint", "burpee"))
    }

    @Test
    fun `새 영상 파일을 추가하면 코드 수정 없이 매핑된다`() {
        val withLuna = ExerciseVideoRegistry.shippedNames + "luna_burpee"
        assertEquals("luna_burpee", ExerciseVideoRegistry.resolve("luna", "burpee", withLuna))
    }
}

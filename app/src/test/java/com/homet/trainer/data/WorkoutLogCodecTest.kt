package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutLogCodecTest {

    @Test
    fun `저장 형식은 왕복 변환된다`() {
        val entries = mapOf("squat" to 3, "push_up" to 2)
        val encoded = WorkoutLogCodec.encode(entries)
        assertEquals("push_up:2,squat:3", encoded)
        assertEquals(entries, WorkoutLogCodec.decode(encoded))
    }

    @Test
    fun `빈 값과 0세트는 저장하지 않는다`() {
        assertEquals("", WorkoutLogCodec.encode(emptyMap()))
        assertEquals("squat:3", WorkoutLogCodec.encode(mapOf("squat" to 3, "lunge" to 0, " " to 2)))
    }

    @Test
    fun `깨진 문자열은 무시한다`() {
        assertEquals(emptyMap<String, Int>(), WorkoutLogCodec.decode(null))
        assertEquals(emptyMap<String, Int>(), WorkoutLogCodec.decode(""))
        assertEquals(mapOf("squat" to 2), WorkoutLogCodec.decode("squat:2,broken,,lunge:x,:4"))
    }

    @Test
    fun `같은 운동이 두 번 있으면 세트를 합친다`() {
        assertEquals(mapOf("squat" to 5), WorkoutLogCodec.decode("squat:2,squat:3"))
    }

    @Test
    fun `요약은 운동 수와 총 세트를 센다`() {
        val summary = WorkoutLogCodec.summarize(mapOf("squat" to 3, "plank" to 2))
        assertEquals(2, summary.exerciseCount)
        assertEquals(5, summary.totalSets)
        assertFalse(summary.isEmpty)
    }

    @Test
    fun `빈 기록은 빈 요약`() {
        val summary = WorkoutLogCodec.summarize(emptyMap())
        assertTrue(summary.isEmpty)
        assertEquals(0, summary.totalSets)
        assertEquals(DaySummary.EMPTY, summary)
    }
}

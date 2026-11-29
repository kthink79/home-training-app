package com.homet.trainer.timer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 벽시계 기준 타이머 계산 검증 — 화면이 밀리거나 잠깐 얼어도 시간이 어긋나지 않아야 한다. */
class WorkoutClockTest {

    @Test
    fun `틱을 이어 붙이면 실제 경과와 같다`() {
        val clock = WorkoutClock()
        clock.mark(1_000L)
        var total = 0L
        listOf(1_100L, 1_250L, 1_600L, 2_000L).forEach { now ->
            total += clock.tick(now, running = true).deltaMillis
        }
        // 100 + 150 + 350 + 400 = 1,000ms
        assertEquals(1_000L, total)
    }

    @Test
    fun `프레임이 100ms 보다 크게 밀려도 그대로 센다`() {
        val clock = WorkoutClock()
        clock.mark(0L)
        val tick = clock.tick(1_500L, running = true)
        assertEquals(1_500L, tick.deltaMillis)
        assertFalse(tick.starved)
    }

    @Test
    fun `일시정지 중에는 시간이 흐르지 않는다`() {
        val clock = WorkoutClock()
        clock.mark(0L)
        assertEquals(0L, clock.tick(5_000L, running = false).deltaMillis)
        // 기준만 옮겨졌으므로 다시 달리면 새 구간만큼만 흐른다.
        assertEquals(200L, clock.tick(5_200L, running = true).deltaMillis)
    }

    @Test
    fun `긴 공백은 최대 간격까지만 진행하고 starved 로 알린다`() {
        val clock = WorkoutClock(maxGapMillis = 3_000L)
        clock.mark(0L)
        val tick = clock.tick(60_000L, running = true)
        assertEquals(3_000L, tick.deltaMillis)
        assertTrue(tick.starved)
    }

    @Test
    fun `처음 틱은 0에서 시작한다`() {
        val clock = WorkoutClock()
        assertEquals(0L, clock.tick(10_000L, running = true).deltaMillis)
        assertEquals(100L, clock.tick(10_100L, running = true).deltaMillis)
    }

    @Test
    fun `리셋하면 다시 기준을 잡는다`() {
        val clock = WorkoutClock()
        clock.mark(0L)
        clock.reset()
        assertEquals(0L, clock.tick(9_000L, running = true).deltaMillis)
        assertEquals(50L, clock.tick(9_050L, running = true).deltaMillis)
    }
}

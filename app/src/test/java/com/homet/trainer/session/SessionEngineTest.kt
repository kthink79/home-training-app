package com.homet.trainer.session

import com.homet.trainer.data.MoveType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 운동 카운터 상태 머신 검증.
 * 시간을 ms 단위로 밀어 세트·횟수·휴식 전환을 확인한다.
 */
class SessionEngineTest {

    private fun repConfig(
        sets: Int = 3,
        reps: Int = 10,
        speed: Float = 1.0f,
        rest: Int = 30
    ) = SessionConfig(MoveType.REPS, sets = sets, reps = reps, speed = speed, restSeconds = rest)

    private fun timeConfig(sets: Int = 2, seconds: Int = 30, rest: Int = 10) =
        SessionConfig(MoveType.TIME, sets = sets, seconds = seconds, restSeconds = rest)

    private fun eventsOfType(events: List<SessionEvent>, type: Class<out SessionEvent>): List<SessionEvent> =
        events.filter { type.isInstance(it) }

    @Test
    fun `보통 속도는 3초에 한 번 카운트된다`() {
        val engine = SessionEngine(repConfig())
        assertEquals(0, engine.repsInSet)

        assertEquals(0, engine.advance(2_900).count { it is SessionEvent.RepCounted })
        assertEquals(1, engine.advance(100).count { it is SessionEvent.RepCounted })
        assertEquals(1, engine.repsInSet)

        engine.advance(2_900)
        assertEquals(1, engine.repsInSet)
        engine.advance(100)
        assertEquals(2, engine.repsInSet)
    }

    @Test
    fun `느리게 0_75배는 4초에 한 번`() {
        val engine = SessionEngine(repConfig(speed = 0.75f))
        assertEquals(4_000L, engine.config.repCycleMillis)
        engine.advance(3_900)
        assertEquals(0, engine.repsInSet)
        engine.advance(100)
        assertEquals(1, engine.repsInSet)
    }

    @Test
    fun `빠르게 1_25배는 2_4초에 한 번`() {
        val engine = SessionEngine(repConfig(speed = 1.25f))
        assertEquals(2_400L, engine.config.repCycleMillis)
        engine.advance(2_400)
        assertEquals(1, engine.repsInSet)
    }

    @Test
    fun `절반과 마지막 두 개 응원 시점이 한 번씩 나온다`() {
        val engine = SessionEngine(repConfig(reps = 10))
        val events = engine.advance(15_000) // 5회 = 절반
        assertEquals(5, engine.repsInSet)
        assertEquals(1, events.count { it == SessionEvent.HalfwayPoint })

        val rest = engine.advance(15_000) // 10회 도달 → 세트 완료 + 마지막 두 개
        assertTrue(rest.any { it == SessionEvent.LastTwo })
        assertEquals(0, rest.count { it == SessionEvent.HalfwayPoint })
    }

    @Test
    fun `세트를 마치면 휴식으로 넘어가고 끝나면 다음 세트가 자동 시작된다`() {
        val engine = SessionEngine(repConfig(sets = 3, reps = 10, rest = 30))

        val setEvents = engine.advance(30_000)
        assertTrue(setEvents.any { it is SessionEvent.SetCompleted })
        assertTrue(setEvents.any { it is SessionEvent.RestStarted })
        assertEquals(SessionPhase.REST, engine.phase)
        assertEquals(1, engine.completedSets)
        assertEquals(1, engine.currentSet)

        val restEvents = engine.advance(30_000)
        assertTrue(restEvents.any { it is SessionEvent.RestEnded })
        assertEquals(SessionPhase.WORK, engine.phase)
        assertEquals(2, engine.currentSet)
        assertEquals(0, engine.repsInSet)
    }

    @Test
    fun `마지막 세트를 끝내면 종료된다`() {
        val engine = SessionEngine(repConfig(sets = 2, reps = 5, rest = 5))
        engine.advance(15_000) // 1세트
        engine.advance(5_000) // 휴식
        val events = engine.advance(15_000) // 2세트
        assertTrue(events.any { it is SessionEvent.SessionFinished })
        assertEquals(SessionPhase.FINISHED, engine.phase)
        assertTrue(engine.isFinished)
        assertEquals(2, engine.completedSets)
    }

    @Test
    fun `일시정지 중에는 시간이 흘러도 카운트되지 않는다`() {
        val engine = SessionEngine(repConfig())
        engine.advance(3_000)
        assertEquals(1, engine.repsInSet)

        engine.pause()
        assertTrue(engine.paused)
        assertEquals(0, engine.advance(30_000).size)
        assertEquals(1, engine.repsInSet)

        engine.resume()
        assertFalse(engine.paused)
        assertEquals(1, engine.advance(3_000).count { it is SessionEvent.RepCounted })
    }

    @Test
    fun `시간형 운동은 초 단위로 줄고 10초 단위로 안내한다`() {
        val engine = SessionEngine(timeConfig(seconds = 30))
        assertEquals(30, engine.remainingSecondsInSet)

        val events = engine.advance(10_000)
        assertEquals(20, engine.remainingSecondsInSet)
        assertEquals(listOf(20), events.filterIsInstance<SessionEvent.TimeMilestone>().map { it.remainingSeconds })
        assertEquals(0, events.count { it is SessionEvent.RepCounted })

        val second = engine.advance(10_000)
        assertEquals(listOf(10), second.filterIsInstance<SessionEvent.TimeMilestone>().map { it.remainingSeconds })
    }

    @Test
    fun `시간형 세트가 끝나면 휴식 후 다음 세트`() {
        val engine = SessionEngine(timeConfig(sets = 2, seconds = 15, rest = 10))
        val events = engine.advance(15_000)
        assertTrue(events.any { it is SessionEvent.SetCompleted })
        assertEquals(SessionPhase.REST, engine.phase)
        assertEquals(10, engine.remainingRestSeconds)

        engine.advance(10_000)
        assertEquals(SessionPhase.WORK, engine.phase)
        assertEquals(2, engine.currentSet)
    }

    @Test
    fun `다음 세트 버튼은 현재 세트를 완료로 넘긴다`() {
        val engine = SessionEngine(repConfig(sets = 3, reps = 10, rest = 30))
        engine.advance(6_000)
        assertEquals(2, engine.repsInSet)

        val events = engine.skipToNextSet()
        assertTrue(events.any { it is SessionEvent.SetCompleted })
        assertEquals(1, engine.completedSets)
        assertEquals(SessionPhase.REST, engine.phase)
    }

    @Test
    fun `휴식 건너뛰기는 바로 다음 세트를 시작한다`() {
        val engine = SessionEngine(repConfig())
        engine.advance(30_000)
        assertEquals(SessionPhase.REST, engine.phase)

        engine.skipRest()
        assertEquals(SessionPhase.WORK, engine.phase)
        assertEquals(2, engine.currentSet)
        assertEquals(0, engine.elapsedInSetMillis)
    }

    @Test
    fun `종료는 남은 세트를 버리고 완료 세트를 확정한다`() {
        val engine = SessionEngine(repConfig())
        engine.advance(30_000)
        val events = engine.finish()
        assertTrue(events.any { it is SessionEvent.SessionFinished })
        assertEquals(1, engine.completedSets)
        assertEquals(SessionPhase.FINISHED, engine.phase)
    }

    @Test
    fun `전체 진행률은 휴식을 빼고 계산된다`() {
        val engine = SessionEngine(repConfig(sets = 3, reps = 10, rest = 30))
        assertEquals(0f, engine.totalProgress, 0.001f)

        engine.advance(15_000)
        assertEquals(0.5f / 3f, engine.totalProgress, 0.001f)

        engine.advance(15_000) // 1세트 완료
        assertEquals(1f / 3f, engine.totalProgress, 0.001f)

        engine.advance(30_000) // 휴식은 진행률을 올리지 않는다
        assertEquals(1f / 3f, engine.totalProgress, 0.001f)
    }

    @Test
    fun `세트 진행률과 사이클 진행률이 0과 1 사이에 있다`() {
        val engine = SessionEngine(repConfig())
        repeat(120) {
            engine.advance(250)
            assertTrue(engine.setProgress in 0f..1f)
            assertTrue(engine.cycleFraction in 0f..1f)
            assertTrue(engine.totalProgress in 0f..1f)
        }
    }

    @Test
    fun `설정 범위를 벗어나면 예외`() {
        val failures = runCatching { SessionConfig(MoveType.REPS, sets = 0) }.isFailure &&
            runCatching { SessionConfig(MoveType.REPS, reps = 4) }.isFailure &&
            runCatching { SessionConfig(MoveType.TIME, seconds = 10) }.isFailure &&
            runCatching { SessionConfig(MoveType.TIME, seconds = 30, speed = 3f) }.isFailure
        assertTrue(failures)
    }

    @Test
    fun `예상 소요 시간이 설정과 맞는다`() {
        val config = repConfig(sets = 3, reps = 10, speed = 1.0f, rest = 30)
        assertEquals(90_000L, config.totalWorkMillis)
        assertEquals(30_000L, config.setDurationMillis)
        assertEquals(3_000L, config.repCycleMillis)
    }
}

package com.homet.trainer.session

import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.RoutineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 운동 중 상태 저장(이어하기) 직렬화·복원 검증. */
class ResumeStateTest {

    private val repConfig = SessionConfig(MoveType.REPS, sets = 3, reps = 10, speed = 0.75f, restSeconds = 30)

    private val routine = Routine(
        id = "challenge_lowback_core30",
        name = "허리·코어 10분",
        items = listOf(
            RoutineItem("glute_bridge", sets = 3, reps = 12, restSeconds = 25),
            RoutineItem("plank", sets = 2, seconds = 30, restSeconds = 25)
        )
    )

    private fun workoutState() = ResumeState(
        kind = ResumeState.KIND_WORKOUT,
        characterId = "mint",
        exerciseId = "squat",
        config = repConfig,
        session = SessionSnapshot(
            phase = "REST",
            currentSet = 2,
            repsInSet = 10,
            elapsedInSetMillis = 9_000L,
            completedSets = 1,
            restElapsedMillis = 4_500L
        ),
        elapsedMillis = 42_000L,
        savedAtMillis = 1_763_000_000_000L
    )

    private fun courseState() = ResumeState(
        kind = ResumeState.KIND_COURSE,
        characterId = "luna",
        routineId = routine.id,
        challengeId = "ch_lowback_core30",
        course = CourseSnapshot(
            phase = "WORK",
            itemIndex = 1,
            setIndex = 2,
            elapsedInSetMillis = 12_500L,
            repsInSet = 0,
            completedSetsByItem = listOf(3, 1),
            restElapsedMillis = 0L,
            totalElapsedMillis = 210_000L,
            nextItemIndex = 1,
            nextSet = 2
        ),
        elapsedMillis = 210_000L,
        savedAtMillis = 1_763_000_000_000L
    )

    @Test
    fun `운동 상태는 문자열로 왕복해도 같다`() {
        val state = workoutState()
        val decoded = ResumeCodec.decode(ResumeCodec.encode(state))
        assertEquals(state, decoded)
    }

    @Test
    fun `코스 상태는 문자열로 왕복해도 같다`() {
        val state = courseState()
        val decoded = ResumeCodec.decode(ResumeCodec.encode(state))
        assertEquals(state, decoded)
        assertTrue(decoded!!.isCourse)
        assertEquals(listOf(3, 1), decoded.course!!.completedSetsByItem)
    }

    @Test
    fun `빈 값과 깨진 값은 null 이다`() {
        assertNull(ResumeCodec.decode(null))
        assertNull(ResumeCodec.decode(""))
        assertNull(ResumeCodec.decode("v9;kind=workout;char=mint"))
        // 운동 id 없이 workout 은 복원할 수 없다.
        assertNull(ResumeCodec.decode("v1;kind=workout;char=mint;ex=;snap="))
    }

    @Test
    fun `12시간이 지난 저장은 이어하기로 쓰지 않는다`() {
        val state = workoutState()
        val now = state.savedAtMillis + 60_000L
        assertTrue(ResumeState.isFresh(state, now))
        val old = state.savedAtMillis + ResumeState.MAX_AGE_MILLIS + 1
        assertFalse(ResumeState.isFresh(state, old))
    }

    @Test
    fun `단일 운동은 스냅샷으로 되돌리면 같은 지점에서 멈춰 있다`() {
        val engine = SessionEngine(repConfig)
        engine.advance(engine.config.setDurationMillis + 5_000L) // 1세트 끝 + 휴식 5초
        val snapshot = engine.snapshot()
        assertEquals(SessionPhase.REST, engine.phase)

        val restored = SessionEngine(repConfig)
        restored.restoreFrom(snapshot)
        assertEquals(SessionPhase.REST, restored.phase)
        assertEquals(1, restored.completedSets)
        // 휴식 중에는 아직 1세트에 머물고, 다음 세트는 2세트다.
        assertEquals(1, restored.currentSet)
        assertEquals(engine.remainingRestSeconds, restored.remainingRestSeconds)
        // 이어하기는 사용자가 시작할 때까지 멈춰 있다.
        assertTrue(restored.paused)
        val before = restored.remainingRestSeconds
        assertTrue(restored.advance(1_000L).isEmpty())
        restored.resume()
        restored.advance(1_000L)
        assertEquals(before - 1, restored.remainingRestSeconds)
    }

    @Test
    fun `코스는 항목·세트·완료 수까지 되살아난다`() {
        val engine = CourseEngine(routine)
        engine.advance(3 * 12 * 3_000L + 25_000L + 40_000L) // 글루트 브릿지 3세트 + 휴식 + 플랭크 일부
        val snapshot = engine.snapshot()

        val restored = CourseEngine(routine)
        restored.restoreFrom(snapshot)
        assertEquals(engine.itemIndex, restored.itemIndex)
        assertEquals(engine.setIndex, restored.setIndex)
        assertEquals(engine.completedSetsByItem(), restored.completedSetsByItem())
        assertEquals(engine.totalElapsedMillis, restored.totalElapsedMillis)
        assertTrue(restored.paused)
    }

    @Test
    fun `범위를 벗어난 스냅샷도 안전하게 다듬어진다`() {
        val restored = CourseEngine(routine)
        restored.restoreFrom(
            CourseSnapshot(
                phase = "이상한단계",
                itemIndex = 99,
                setIndex = 99,
                elapsedInSetMillis = -5L,
                repsInSet = 999,
                completedSetsByItem = listOf(99, 99),
                restElapsedMillis = -1L,
                totalElapsedMillis = -1L,
                nextItemIndex = 99,
                nextSet = 99
            )
        )
        assertTrue(restored.itemIndex in 0..1)
        assertTrue(restored.completedSetsByItem().all { it <= 3 })
        assertEquals(0L, restored.totalElapsedMillis)
        assertEquals(CoursePhase.WORK, restored.phase)
    }
}

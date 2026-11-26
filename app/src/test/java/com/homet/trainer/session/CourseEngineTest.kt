package com.homet.trainer.session

import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.RoutineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 연속 루틴(코스) 상태 머신 검증.
 * 운동 A → 세트 휴식 → 다음 세트 → 전환 휴식 → 운동 B → 종료 순서를 시간을 밀어 확인한다.
 */
class CourseEngineTest {

    private fun twoItemRoutine(): Routine = Routine(
        id = "test",
        name = "테스트 코스",
        items = listOf(
            RoutineItem("squat", sets = 2, reps = 10, restSeconds = 10),
            RoutineItem("plank", sets = 1, seconds = 20, restSeconds = 10)
        )
    )

    @Test
    fun `코스는 첫 운동 첫 세트부터 시작한다`() {
        val engine = CourseEngine(twoItemRoutine())
        assertEquals(CoursePhase.WORK, engine.phase)
        assertEquals(0, engine.itemIndex)
        assertEquals(1, engine.setIndex)
        assertEquals(2, engine.totalItems)
        assertEquals(3, engine.totalSets)
        assertEquals("squat", engine.currentExercise?.id)
        assertEquals(2, engine.setsInCurrentItem)
        assertEquals(0f, engine.totalProgress, 0.0001f)
    }

    @Test
    fun `한 세트를 마치면 같은 운동의 휴식으로 넘어간다`() {
        val engine = CourseEngine(twoItemRoutine())
        val events = engine.advance(30_000)

        assertEquals(10, events.count { it is CourseEvent.RepCounted })
        assertTrue(events.any { it is CourseEvent.SetCompleted })
        val rest = events.filterIsInstance<CourseEvent.RestStarted>().single()
        assertEquals(10, rest.seconds)
        assertEquals(0, rest.nextItemIndex)
        assertFalse(rest.isNewExercise)
        assertEquals(CoursePhase.REST, engine.phase)
        assertEquals(1, engine.completedSetsTotal)
        assertEquals(0, engine.itemIndex)
    }

    @Test
    fun `휴식이 끝나면 다음 세트가 자동 시작된다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.advance(30_000)
        val events = engine.advance(10_000)

        assertEquals(CoursePhase.WORK, engine.phase)
        assertEquals(2, engine.setIndex)
        assertEquals(0, engine.repsInSet)
        assertTrue(events.any { it is CourseEvent.RestEnded })
    }

    @Test
    fun `운동이 바뀌는 전환 휴식은 다음 운동을 안내한다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.advance(30_000)
        engine.advance(10_000)
        val events = engine.advance(30_000)

        val rest = events.filterIsInstance<CourseEvent.RestStarted>().single()
        assertEquals(20, rest.seconds) // max(현재 휴식 10초, 전환 최소 20초)
        assertEquals(1, rest.nextItemIndex)
        assertEquals("plank", rest.nextExerciseId)
        assertTrue(rest.isNewExercise)
        assertTrue(engine.isTransitionRest)
        assertEquals("플랭크", engine.nextExerciseName)

        val startEvents = engine.advance(20_000)
        assertEquals(1, engine.itemIndex)
        assertEquals("plank", engine.currentExercise?.id)
        assertEquals(MoveType.TIME, engine.currentConfig?.moveType)
        assertEquals(1, startEvents.count { it is CourseEvent.ItemStarted })
    }

    @Test
    fun `마지막 세트를 마치면 코스가 끝난다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.advance(30_000)
        engine.advance(10_000)
        engine.advance(30_000)
        engine.advance(20_000)
        val events = engine.advance(20_000)

        assertEquals(CoursePhase.FINISHED, engine.phase)
        val finished = events.filterIsInstance<CourseEvent.CourseFinished>().single()
        assertEquals(listOf(2, 1), finished.completedSets)
        assertEquals(3, engine.completedSetsTotal)
        assertEquals(1f, engine.totalProgress, 0.0001f)
        // 30 + 10 + 30 + 20 + 20 = 110초
        assertEquals(110_000L, engine.totalElapsedMillis)
    }

    @Test
    fun `종료를 누르면 지금까지 완료한 세트만 확정된다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.advance(15_000)
        val events = engine.finish()

        assertEquals(CoursePhase.FINISHED, engine.phase)
        assertEquals(listOf(0, 0), events.filterIsInstance<CourseEvent.CourseFinished>().single().completedSets)
        assertEquals(0, engine.completedSetsTotal)
        assertTrue(engine.finish().isEmpty())
        assertTrue(engine.advance(10_000).isEmpty())
    }

    @Test
    fun `휴식 건너뛰기가 즉시 다음 세트를 시작한다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.advance(30_000)
        val events = engine.skipRest()

        assertEquals(CoursePhase.WORK, engine.phase)
        assertEquals(2, engine.setIndex)
        assertTrue(events.any { it is CourseEvent.RestEnded })
    }

    @Test
    fun `다음 버튼은 현재 세트를 완료로 넘긴다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.advance(5_000)
        val events = engine.skipToNextSet()

        assertEquals(1, engine.completedSetsTotal)
        assertTrue(events.any { it is CourseEvent.SetCompleted })
        assertEquals(CoursePhase.REST, engine.phase)
    }

    @Test
    fun `일시정지 중에는 시간이 흐르지 않는다`() {
        val engine = CourseEngine(twoItemRoutine())
        engine.pause()
        assertTrue(engine.advance(30_000).isEmpty())
        assertEquals(0, engine.completedSetsTotal)
        engine.resume()
        assertEquals(10, engine.advance(30_000).count { it is CourseEvent.RepCounted })
    }

    @Test
    fun `시간형 운동은 10초 단위로 알려 준다`() {
        val routine = Routine(
            id = "time",
            name = "시간형",
            items = listOf(RoutineItem("plank", sets = 1, seconds = 20, restSeconds = 0))
        )
        val engine = CourseEngine(routine)
        val events = engine.advance(10_500)
        assertEquals(listOf(10), events.filterIsInstance<CourseEvent.TimeMilestone>().map { it.remainingSeconds })
    }

    @Test
    fun `휴식이 0이면 같은 운동의 다음 세트로 바로 이어진다`() {
        val routine = Routine(
            id = "no-rest",
            name = "휴식 없음",
            items = listOf(
                RoutineItem("squat", sets = 2, reps = 10, restSeconds = 0),
                RoutineItem("lunge", sets = 1, reps = 10, restSeconds = 0)
            )
        )
        val engine = CourseEngine(routine)
        val first = engine.advance(30_000)
        assertEquals(CoursePhase.WORK, engine.phase)
        assertEquals(2, engine.setIndex)
        assertFalse(first.any { it is CourseEvent.RestStarted })

        // 운동이 바뀔 때는 최소 20초 전환 휴식을 준다.
        val second = engine.advance(30_000)
        assertEquals(CoursePhase.REST, engine.phase)
        val rest = second.filterIsInstance<CourseEvent.RestStarted>().single()
        assertEquals(20, rest.seconds)
        assertTrue(rest.isNewExercise)

        val afterRest = engine.advance(20_000)
        assertEquals(1, engine.itemIndex)
        assertEquals(CoursePhase.WORK, engine.phase)
        assertTrue(afterRest.any { it is CourseEvent.ItemStarted })
    }

    @Test
    fun `운동이 없는 루틴은 바로 종료 상태`() {
        val engine = CourseEngine(Routine("empty", "빈 루틴", items = emptyList()))
        assertEquals(CoursePhase.FINISHED, engine.phase)
        assertTrue(engine.completedSetsByItem().isEmpty())
        assertTrue(engine.advance(1_000).isEmpty())
        assertEquals(0f, engine.totalProgress, 0.0001f)
    }

    @Test
    fun `완료 세트는 설정 세트 수를 넘지 않는다`() {
        val routine = Routine(
            id = "one",
            name = "한 세트",
            items = listOf(RoutineItem("squat", sets = 1, reps = 5, restSeconds = 30))
        )
        val engine = CourseEngine(routine)
        engine.advance(15_000)
        assertEquals(listOf(1), engine.completedSetsByItem())
        assertTrue(engine.skipToNextSet().isEmpty())
        assertEquals(listOf(1), engine.completedSetsByItem())
    }
}

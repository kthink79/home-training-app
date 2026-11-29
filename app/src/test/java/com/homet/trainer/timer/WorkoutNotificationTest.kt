package com.homet.trainer.timer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 백그라운드 알림 문구 검증 — 잠금 화면만 봐도 지금 무엇을 하는지 알 수 있어야 한다. */
class WorkoutNotificationTest {

    private fun work(
        reps: Int = 4,
        target: Int = 10,
        paused: Boolean = false,
        set: Int = 2,
        total: Int = 3
    ) = WorkoutNotificationInfo(
        moveName = "스쿼트",
        setIndex = set,
        totalSets = total,
        phase = TimerPhase.WORK,
        reps = reps,
        targetReps = target,
        paused = paused,
        progressPercent = 40
    )

    @Test
    fun `운동 중 제목에는 운동 이름과 세트가 나온다`() {
        assertEquals("🏋️ 스쿼트 · 2/3세트", work().title)
    }

    @Test
    fun `운동 중 내용에는 횟수가 나온다`() {
        assertEquals("4/10회 진행 중", work().body)
    }

    @Test
    fun `일시정지하면 제목과 내용이 바뀐다`() {
        val info = work(paused = true)
        assertTrue(info.title.startsWith("⏸ "))
        assertEquals("일시정지됨 · 알림의 계속 버튼으로 이어서 하세요", info.body)
    }

    @Test
    fun `휴식 중에는 남은 초와 다음 동작을 보여 준다`() {
        val info = WorkoutNotificationInfo(
            moveName = "플랭크",
            setIndex = 1,
            totalSets = 2,
            phase = TimerPhase.REST,
            secondsLeft = 12,
            nextMoveLabel = "스쿼트 12회",
            progressPercent = 55
        )
        assertEquals("휴식 12초 · 다음은 스쿼트 12회", info.body)
    }

    @Test
    fun `시간형은 남은 초를 보여 준다`() {
        val info = WorkoutNotificationInfo(
            moveName = "플랭크",
            setIndex = 1,
            totalSets = 2,
            phase = TimerPhase.WORK,
            secondsLeft = 18,
            progressPercent = 10
        )
        assertEquals("18초 남음", info.body)
    }

    @Test
    fun `끝나면 완료 문구가 나온다`() {
        val info = WorkoutNotificationInfo(
            moveName = "스쿼트",
            setIndex = 3,
            totalSets = 3,
            phase = TimerPhase.FINISHED
        )
        assertEquals("마지막 세트까지 완료했어요", info.body)
        assertTrue(info.title.contains("완료"))
    }

    @Test
    fun `진행률은 0에서 100 사이로 다듬어진다`() {
        val info = work().copy(progressPercent = 140)
        assertEquals(100, info.progress)
        assertFalse(info.progress < 0)
    }
}

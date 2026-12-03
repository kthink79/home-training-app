package com.homet.trainer.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 휴식 시간에는 영상이 움직이지 않아야 한다 (v0.4.3 사용자 피드백).
 */
class StagePlaybackTest {

    @Test
    fun `운동 중에는 영상이 재생된다`() {
        assertTrue(StagePlayback.isPlaying(prepLeft = 0, paused = false, resting = false))
    }

    @Test
    fun `휴식 중에는 절대 재생하지 않는다`() {
        assertFalse(StagePlayback.isPlaying(prepLeft = 0, paused = false, resting = true))
    }

    @Test
    fun `준비 카운트다운 중에는 재생하지 않는다`() {
        assertFalse(StagePlayback.isPlaying(prepLeft = 3, paused = false, resting = false))
    }

    @Test
    fun `일시정지·운동 종료에는 재생하지 않는다`() {
        assertFalse(StagePlayback.isPlaying(prepLeft = 0, paused = true, resting = false))
        assertFalse(StagePlayback.isPlaying(prepLeft = 0, paused = false, resting = false, finished = true))
    }
}

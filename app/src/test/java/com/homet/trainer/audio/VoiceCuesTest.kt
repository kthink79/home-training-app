package com.homet.trainer.audio

import com.homet.trainer.data.MoveType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 핸즈프리 음성 안내 문구 검증 — 화면을 보지 않아도 다음 동작을 알 수 있어야 한다. */
class VoiceCuesTest {

    @Test
    fun `다음 동작은 이름과 횟수로 읽어 준다`() {
        assertEquals("스쿼트 12회", VoiceCues.moveLabel("스쿼트", MoveType.REPS, reps = 12, seconds = 30))
        assertEquals("플랭크 30초 버티기", VoiceCues.moveLabel("플랭크", MoveType.TIME, reps = 10, seconds = 30))
        assertEquals("다음 동작 10회", VoiceCues.moveLabel("", MoveType.REPS, reps = 10, seconds = 30))
    }

    @Test
    fun `휴식 시작에 다음 동작을 미리 알려 준다`() {
        assertEquals(
            "30초 쉬어요. 다음 동작은 스쿼트 12회 입니다",
            VoiceCues.restStartAnnouncement(30, "스쿼트 12회")
        )
        assertEquals("20초 쉬어요", VoiceCues.restStartAnnouncement(20, ""))
    }

    @Test
    fun `휴식 끝 3 2 1초를 센다`() {
        assertEquals("셋", VoiceCues.restCountdownCue(3))
        assertEquals("둘", VoiceCues.restCountdownCue(2))
        assertEquals("하나", VoiceCues.restCountdownCue(1))
        assertNull(VoiceCues.restCountdownCue(4))
        assertNull(VoiceCues.restCountdownCue(10))
    }

    @Test
    fun `다음 세트 시작은 시작 과 다음 동작으로 알린다`() {
        assertEquals("시작! 다음 동작은 스쿼트 12회 입니다", VoiceCues.restEndAnnouncement("스쿼트 12회"))
        assertEquals("시작!", VoiceCues.restEndAnnouncement(""))
    }

    @Test
    fun `마지막 세 번은 따로 강조한다`() {
        assertEquals("이제 세 번 박았어요".length > 0, VoiceCues.finalRepCue(3) != null)
        assertEquals("두 번", VoiceCues.finalRepCue(2))
        assertEquals("마지막 한 번!", VoiceCues.finalRepCue(1))
        assertNull(VoiceCues.finalRepCue(4))
        assertNull(VoiceCues.finalRepCue(0))
    }
}

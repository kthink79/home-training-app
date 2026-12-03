package com.homet.trainer.audio

import com.homet.trainer.data.MoveType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun `남은 횟수 멘트는 더 이상 만들지 않는다`() {
        // v0.4.3 — "이제 세 번 남았어요" 같은 멘트가 카운트 사이에 끼어들어 박자를 밀리게 했다.
        val cueMethods = VoiceCues::class.java.methods.map { it.name }
        assertFalse("남은 횟수 멘트 API가 다시 생겼습니다", cueMethods.any { it.contains("finalRep", ignoreCase = true) })
    }

    @Test
    fun `음성 안내 문구에는 남은 개수 표현이 섮이지 않는다`() {
        val cues = listOf(
            VoiceCues.moveLabel("스쿼트", MoveType.REPS, reps = 12, seconds = 30),
            VoiceCues.nextMoveAnnouncement("스쿼트 12회"),
            VoiceCues.restStartAnnouncement(30, "스쿼트 12회"),
            VoiceCues.restStartAnnouncement(20, ""),
            VoiceCues.restEndAnnouncement("스쿼트 12회"),
            VoiceCues.restEndAnnouncement("")
        ) + listOf(3, 2, 1).mapNotNull { VoiceCues.restCountdownCue(it) }

        cues.forEach { cue ->
            assertTrue("남은 개수 멘트가 섮였습니다: $cue", cue.isNotBlank())
            assertFalse("남은 개수 멘트가 섮였습니다: $cue", VoiceCues.mentionsRemainingCount(cue))
        }
        assertTrue(VoiceCues.mentionsRemainingCount("이제 세 번 남았어요"))
        assertTrue(VoiceCues.mentionsRemainingCount("마지막 한 번!"))
    }
}

package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 30일 챌린지 출석·진행률 계산과 저장 형식 검증. */
class ChallengeProgressTest {

    @Test
    fun `시작일이 1일차고 기간을 벗어나면 null 이다`() {
        assertEquals(1, ChallengeStats.dayNumber("2026-11-29", "2026-11-29", 30))
        assertEquals(2, ChallengeStats.dayNumber("2026-11-29", "2026-11-30", 30))
        assertEquals(30, ChallengeStats.dayNumber("2026-11-29", "2026-12-28", 30))
        assertNull(ChallengeStats.dayNumber("2026-11-29", "2026-12-29", 30))
        assertNull(ChallengeStats.dayNumber("2026-11-29", "2026-11-28", 30))
        assertNull(ChallengeStats.dayNumber("깨진날짜", "2026-11-28", 30))
    }

    @Test
    fun `연속 출석은 오늘까지 이어지면 세고 아니면 0 이다`() {
        val dates = listOf("2026-11-27", "2026-11-28", "2026-11-29")
        assertEquals(3, ChallengeStats.currentStreak(dates, "2026-11-29"))
        // 어제까지만 했어도 오늘 아직 안 했으면 어제까지 이어진 연속으로 센다.
        assertEquals(3, ChallengeStats.currentStreak(dates, "2026-11-30"))
        // 이틀 이상 비면 끊긴다.
        assertEquals(0, ChallengeStats.currentStreak(dates, "2026-12-02"))
        assertEquals(0, ChallengeStats.currentStreak(emptyList(), "2026-11-29"))
    }

    @Test
    fun `진행률과 남은 날짜`() {
        assertEquals(0f, ChallengeStats.progress(0, 30), 0.0001f)
        assertEquals(0.5f, ChallengeStats.progress(15, 30), 0.0001f)
        assertEquals(1f, ChallengeStats.progress(40, 30), 0.0001f)
        assertEquals(0f, ChallengeStats.progress(3, 0), 0.0001f)

        assertEquals(30, ChallengeStats.remainingDays("2026-11-29", 30, "2026-11-29"))
        assertEquals(29, ChallengeStats.remainingDays("2026-11-29", 30, "2026-11-30"))
        assertEquals(0, ChallengeStats.remainingDays("2026-11-29", 30, "2027-01-10"))
    }

    @Test
    fun `기록은 문자열로 왕복해도 같다`() {
        val record = ChallengeRecord(
            challengeId = "ch_lowback_core30",
            startedOn = "2026-11-29",
            completedDates = listOf("2026-11-29", "2026-12-01")
        )
        val decoded = ChallengeCodec.decode(ChallengeCodec.encode(record))
        assertEquals(record, decoded)
    }

    @Test
    fun `여러 챌린지를 한 칸에 저장하고 다시 읽는다`() {
        val a = ChallengeRecord("ch_lowback_core30", "2026-11-29", listOf("2026-11-29"))
        val b = ChallengeRecord("ch_office_neck30", "2026-11-28", listOf("2026-11-28", "2026-11-29"))
        val decoded = ChallengeCodec.decodeAll(ChallengeCodec.encodeAll(listOf(a, b)))
        assertEquals(listOf(a, b), decoded)
    }

    @Test
    fun `깨진 값과 날짜는 걸러진다`() {
        assertNull(ChallengeCodec.decode(null))
        assertNull(ChallengeCodec.decode(""))
        assertNull(ChallengeCodec.decode("ch|깨진날짜|"))
        assertNull(ChallengeCodec.decode("challengeonly"))
        val decoded = ChallengeCodec.decode("ch_x|2026-11-29|2026-11-29,이상한날짜,2026-11-29")
        assertEquals(listOf("2026-11-29"), decoded?.completedDates)
        assertTrue(ChallengeCodec.decodeAll("").isEmpty())
    }

    @Test
    fun `오늘 도장 여부와 완료 판정`() {
        val record = ChallengeRecord("ch_x", "2026-11-29", listOf("2026-11-29"))
        assertTrue(record.isDoneToday("2026-11-29"))
        assertTrue(!record.isDoneToday("2026-11-30"))
        assertTrue(!record.isFinished(30))
        assertTrue(record.copy(completedDates = List(30) { "2026-12-01" }).isFinished(30))
    }
}

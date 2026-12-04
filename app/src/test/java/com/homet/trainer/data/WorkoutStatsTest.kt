package com.homet.trainer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

/** 캘린더·스트릭·부위 밸런스 집계 검증. */
class WorkoutStatsTest {

    private val today = LocalDate.of(2026, 11, 27) // 금요일

    private fun d(day: Int): String = "2026-11-%02d".format(day)

    @Test
    fun `오늘까지 이어진 연속 일수를 센다`() {
        assertEquals(3, WorkoutStats.streak(setOf(d(25), d(26), d(27)), today))
        assertEquals(1, WorkoutStats.streak(setOf(d(27)), today))
        assertEquals(0, WorkoutStats.streak(emptySet(), today))
    }

    @Test
    fun `오늘 아직 안 했으면 어제까지를 스트릭으로 본다`() {
        assertEquals(2, WorkoutStats.streak(setOf(d(25), d(26)), today))
        assertEquals(0, WorkoutStats.streak(setOf(d(25)), today))
    }

    @Test
    fun `중간에 빠진 날이 있으면 거기서 끊긴다`() {
        assertEquals(2, WorkoutStats.streak(setOf(d(24), d(26), d(27)), today))
        assertEquals(0, WorkoutStats.streak(setOf(d(24), d(25)), today))
    }

    @Test
    fun `주간 출석은 일요일부터 토요일까지 7칸`() {
        val week = WorkoutStats.weekAttendance(setOf(d(22), d(24), d(27)), today)
        assertEquals(7, week.size)
        assertEquals(DayOfWeek.SUNDAY, week.first().first.dayOfWeek)
        assertEquals(DayOfWeek.SATURDAY, week.last().first.dayOfWeek)
        assertEquals(listOf(true, false, true, false, false, true, false), week.map { it.second })
        assertEquals(3, WorkoutStats.weekWorkoutDays(setOf(d(22), d(24), d(27)), today))
    }

    @Test
    fun `월간 캘린더는 일요일 시작 7열로 맞춘다`() {
        val cells = WorkoutStats.monthCells(2026, 11)
        assertEquals(0, cells.size % 7)
        assertEquals(LocalDate.of(2026, 11, 1), cells.first())
        assertEquals(30, cells.count { it != null })
        assertEquals(LocalDate.of(2026, 11, 30), cells.filterNotNull().last())
        // 2026-11-01 은 일요일이라 앞쪽 빈 칸이 없다.
        assertEquals(DayOfWeek.SUNDAY, (cells.first() as LocalDate).dayOfWeek)
    }

    @Test
    fun `월 시작이 일요일이 아니면 앞에 빈 칸을 둔다`() {
        val cells = WorkoutStats.monthCells(2026, 12) // 12월 1일 화요일
        assertEquals(2, cells.takeWhile { it == null }.size)
        assertEquals(LocalDate.of(2026, 12, 1), cells[2])
        assertEquals(0, cells.size % 7)
    }

    @Test
    fun `부위별 밸런스는 아령과 댄스를 따로 센다`() {
        val sets = mapOf(
            d(26) to mapOf("squat" to 3, "plank" to 2),
            d(27) to mapOf("dumbbell_curl" to 4, "dumbbell_squat" to 2, "burpee" to 1, "shuffle_dance" to 2)
        )
        val balance = WorkoutStats.balance(sets, today, days = 30)
        assertEquals(
            listOf("하체", "상체", "코어", "전신·유산소", "댄스", "아령"),
            balance.keys.toList()
        )
        assertEquals(3, balance["하체"])
        assertEquals(0, balance["상체"])
        assertEquals(2, balance["코어"])
        assertEquals(1, balance["전신·유산소"])
        assertEquals(2, balance["댄스"])
        assertEquals(6, balance["아령"])
        assertEquals(14, WorkoutStats.balanceTotal(balance))
    }

    @Test
    fun `기간 밖 기록은 밸런스에서 빠진다`() {
        val old = LocalDate.of(2026, 10, 1).toString()
        val balance = WorkoutStats.balance(mapOf(old to mapOf("squat" to 9)), today, days = 30)
        assertEquals(0, WorkoutStats.balanceTotal(balance))
    }

    @Test
    fun `칼로리는 전체와 이번 달을 따로 합한다`() {
        val kcal = mapOf(d(1) to 20, d(26) to 30, "2026-10-31" to 50)
        assertEquals(100, WorkoutStats.totalKcal(kcal))
        assertEquals(50, WorkoutStats.monthKcal(kcal, 2026, 11))
    }

    @Test
    fun `이번 달 출석 일수를 센다`() {
        assertEquals(3, WorkoutStats.monthWorkoutDays(setOf(d(1), d(26), d(27), "2026-10-31"), 2026, 11))
    }

    @Test
    fun `날짜 문자열 파싱`() {
        assertEquals(LocalDate.of(2026, 11, 27), WorkoutStats.parseDate("2026-11-27"))
        assertNull(WorkoutStats.parseDate("2026/11/27"))
        assertFalse(WorkoutStats.streak(emptySet(), today) > 0)
        assertTrue(WorkoutStats.recentAttendance(setOf(d(27)), today, days = 3).last().second)
    }
}

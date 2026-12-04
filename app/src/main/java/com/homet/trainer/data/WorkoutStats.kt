package com.homet.trainer.data

import java.time.LocalDate
import java.time.YearMonth

/**
 * 출석 캘린더 · 연속 운동 일수 · 부위 밸런스 · 칼로리 집계.
 *
 * 화면(Compose)과 단위 테스트가 같은 계산식을 쓰도록 Android에 의존하지 않는 순수 함수로 둔다.
 * 날짜 키는 `yyyy-MM-dd` 문자열이다.
 */
object WorkoutStats {

    /** 캘린더 한 주의 시작 요일(일요일). */
    val WEEK_START = java.time.DayOfWeek.SUNDAY

    /**
     * 연속 운동 일수.
     * 오늘 이미 운동했으면 오늘까지, 아직 안 했으면 어제까지 이어진 날을 센다
     * (오늘 하루가 아직 지나지 않았으므로 스트릭이 끊긴 것으로 보지 않는다).
     */
    fun streak(workoutDates: Set<String>, today: LocalDate = LocalDate.now()): Int {
        if (workoutDates.isEmpty()) return 0
        var cursor = if (today.toString() in workoutDates) today else today.minusDays(1)
        if (cursor.toString() !in workoutDates) return 0
        var count = 0
        while (cursor.toString() in workoutDates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    /** 이번 주 출석(일요일 시작). 오늘 이후는 false로 채운다. */
    fun weekAttendance(
        workoutDates: Set<String>,
        today: LocalDate = LocalDate.now()
    ): List<Pair<LocalDate, Boolean>> {
        val start = today.minusDays((today.dayOfWeek.value % 7).toLong())
        return (0..6).map { offset ->
            val date = start.plusDays(offset.toLong())
            date to (date.toString() in workoutDates)
        }
    }

    /** 최근 N일 출석(오래된 순, 마지막이 오늘). */
    fun recentAttendance(
        workoutDates: Set<String>,
        today: LocalDate = LocalDate.now(),
        days: Int = 7
    ): List<Pair<LocalDate, Boolean>> = (days - 1 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        date to (date.toString() in workoutDates)
    }

    /**
     * 월간 캘린더 셀 목록. 앞쪽 빈 칸은 null, 이후 그 달의 날짜가 하루씩.
     * 일요일 시작 7열 그리드에 그대로 넣을 수 있다.
     */
    fun monthCells(year: Int, month: Int): List<LocalDate?> {
        val ym = YearMonth.of(year, month)
        val leading = ym.atDay(1).dayOfWeek.value % 7
        val cells = MutableList<LocalDate?>(leading) { null }
        for (day in 1..ym.lengthOfMonth()) cells.add(ym.atDay(day))
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }

    /** 부위 밸런스 분류(아령은 별도 항목으로 센다). */
    val BALANCE_LABELS: List<String> = listOf("하체", "상체", "코어", "전신·유산소", "댄스", "아령")

    /**
     * 최근 N일 부위별 세트 합계.
     * @param setsByDate 날짜 → (운동 id → 세트)
     */
    fun balance(
        setsByDate: Map<String, Map<String, Int>>,
        today: LocalDate = LocalDate.now(),
        days: Int = 30
    ): Map<String, Int> {
        val from = today.minusDays((days - 1).toLong()).toString()
        val until = today.toString()
        val totals = linkedMapOf<String, Int>().apply {
            BALANCE_LABELS.forEach { put(it, 0) }
        }
        setsByDate.forEach { (date, entries) ->
            if (date < from || date > until) return@forEach
            entries.forEach { (id, sets) ->
                val exercise = ExerciseCatalog.byId(id) ?: return@forEach
                val label = if (exercise.isDumbbell) "아령" else exercise.group.label
                totals[label] = (totals[label] ?: 0) + sets
            }
        }
        return totals
    }

    /** 기간 내 총 세트(부위 밸런스 막대 비율 계산용). */
    fun balanceTotal(balance: Map<String, Int>): Int = balance.values.sum()

    /** 날짜별 칼로리 합계. */
    fun totalKcal(kcalByDate: Map<String, Int>): Int = kcalByDate.values.sum()

    /** 이번 달 칼로리 합계. */
    fun monthKcal(kcalByDate: Map<String, Int>, year: Int, month: Int): Int {
        val prefix = "%04d-%02d-".format(year, month)
        return kcalByDate.filterKeys { it.startsWith(prefix) }.values.sum()
    }

    /** 이번 달 출석 일수. */
    fun monthWorkoutDays(workoutDates: Set<String>, year: Int, month: Int): Int {
        val prefix = "%04d-%02d-".format(year, month)
        return workoutDates.count { it.startsWith(prefix) }
    }

    /** 이번 주 출석 일수. */
    fun weekWorkoutDays(workoutDates: Set<String>, today: LocalDate = LocalDate.now()): Int =
        weekAttendance(workoutDates, today).count { it.second }

    /** `yyyy-MM-dd` → (년, 월, 일). 잘못된 문자열이면 null. */
    fun parseDate(key: String): LocalDate? = runCatching { LocalDate.parse(key) }.getOrNull()
}

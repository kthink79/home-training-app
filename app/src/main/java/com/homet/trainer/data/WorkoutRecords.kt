package com.homet.trainer.data

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** 하루 운동 기록 요약. */
data class DaySummary(
    val exerciseCount: Int,
    val totalSets: Int,
    val byExercise: Map<String, Int>,
    val kcal: Int = 0,
    val minutes: Int = 0
) {
    val isEmpty: Boolean get() = totalSets == 0

    companion object {
        val EMPTY = DaySummary(0, 0, emptyMap())
    }
}

/**
 * SharedPreferences 한 칸에 "squat:3,push_up:2" 형태로 저장한다.
 * 형식 변환은 순수 함수로 분리해 단위 테스트한다.
 */
object WorkoutLogCodec {
    fun encode(entries: Map<String, Int>): String =
        entries.entries
            .filter { it.key.isNotBlank() && it.value > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }

    fun decode(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = linkedMapOf<String, Int>()
        raw.split(",").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val key = parts[0].trim()
                val value = parts[1].trim().toIntOrNull()
                if (key.isNotEmpty() && value != null && value > 0) {
                    result[key] = (result[key] ?: 0) + value
                }
            }
        }
        return result
    }

    fun summarize(entries: Map<String, Int>): DaySummary = DaySummary(
        exerciseCount = entries.count { it.value > 0 },
        totalSets = entries.values.sum(),
        byExercise = entries.filterValues { it > 0 }
    )

    /** 세트 기록에서 예상 소모 칼로리를 계산한다(기록에 칼로리가 따로 없을 때 보정용). */
    fun summarizeWithEstimate(entries: Map<String, Int>, kcal: Int, minutes: Int): DaySummary =
        summarize(entries).copy(kcal = kcal, minutes = minutes)
}

/** 날짜별 완료 운동·세트 수 + 예상 칼로리·운동 시간 저장소. */
class WorkoutRecords(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun todayKey(): String = LocalDate.now().format(DATE_FORMAT)

    fun keyOf(date: LocalDate): String = date.format(DATE_FORMAT)

    /**
     * 운동 완료를 기록한다.
     * @param kcal 이번에 소모한 예상 칼로리(추정치) — 누적된다
     * @param minutes 이번에 움직인 시간(분) — 누적된다
     */
    fun addCompletion(
        exerciseId: String,
        sets: Int,
        kcal: Int = 0,
        minutes: Int = 0,
        date: String = todayKey()
    ) {
        if (exerciseId.isBlank() || sets <= 0) return
        val current = WorkoutLogCodec.decode(prefs.getString(key(date), null)).toMutableMap()
        current[exerciseId] = (current[exerciseId] ?: 0) + sets
        prefs.edit()
            .putString(key(date), WorkoutLogCodec.encode(current))
            .putInt(kcalKey(date), prefs.getInt(kcalKey(date), 0) + kcal.coerceAtLeast(0))
            .putInt(minKey(date), prefs.getInt(minKey(date), 0) + minutes.coerceAtLeast(0))
            .apply()
    }

    /** 코스(루틴) 한 판의 결과를 종목별 세트로 한 번에 기록한다. */
    fun addCourse(
        setsByExercise: Map<String, Int>,
        kcal: Int,
        minutes: Int,
        date: String = todayKey()
    ) {
        if (setsByExercise.isEmpty()) return
        val current = WorkoutLogCodec.decode(prefs.getString(key(date), null)).toMutableMap()
        setsByExercise.forEach { (id, sets) ->
            if (id.isNotBlank() && sets > 0) current[id] = (current[id] ?: 0) + sets
        }
        prefs.edit()
            .putString(key(date), WorkoutLogCodec.encode(current))
            .putInt(kcalKey(date), prefs.getInt(kcalKey(date), 0) + kcal.coerceAtLeast(0))
            .putInt(minKey(date), prefs.getInt(minKey(date), 0) + minutes.coerceAtLeast(0))
            .apply()
    }

    private fun dayEntries(date: String): Map<String, Int> =
        WorkoutLogCodec.decode(prefs.getString(key(date), null))

    fun daySummary(date: String = todayKey()): DaySummary =
        WorkoutLogCodec.summarize(dayEntries(date)).copy(
            kcal = prefs.getInt(kcalKey(date), 0),
            minutes = prefs.getInt(minKey(date), 0)
        )

    /** 최근 며칠 요약(오늘 포함, 최신이 마지막). */
    fun recentDays(days: Int = 7): List<Pair<String, DaySummary>> {
        val today = LocalDate.now()
        return (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong()).format(DATE_FORMAT)
            date to daySummary(date)
        }
    }

    /** 기록이 있는 모든 날짜(출석 캘린더·스트릭 계산용). */
    fun allDates(): Set<String> = prefs.all.keys
        .filter { it.startsWith(DAY_PREFIX) }
        .map { it.removePrefix(DAY_PREFIX) }
        .filter { WorkoutLogCodec.decode(prefs.getString(key(it), null)).isNotEmpty() }
        .toSet()

    /** 날짜별 세트 기록 전체(부위 밸런스 계산용). */
    fun setsByDate(): Map<String, Map<String, Int>> = prefs.all.keys
        .filter { it.startsWith(DAY_PREFIX) }
        .associate { storageKey ->
            val date = storageKey.removePrefix(DAY_PREFIX)
            date to WorkoutLogCodec.decode(prefs.getString(storageKey, null))
        }
        .filterValues { it.isNotEmpty() }

    /** 날짜별 예상 칼로리 전체. */
    fun kcalByDate(): Map<String, Int> = prefs.all.keys
        .filter { it.startsWith(DAY_PREFIX) }
        .associate { storageKey ->
            val date = storageKey.removePrefix(DAY_PREFIX)
            date to prefs.getInt(kcalKey(date), 0)
        }
        .filterValues { it > 0 }

    fun kcalFor(date: String): Int = prefs.getInt(kcalKey(date), 0)

    fun minutesFor(date: String): Int = prefs.getInt(minKey(date), 0)

    private fun key(date: String) = "$DAY_PREFIX$date"

    private fun kcalKey(date: String) = "kcal_$date"

    private fun minKey(date: String) = "min_$date"

    companion object {
        private const val PREFS_NAME = "workout_records"
        private const val DAY_PREFIX = "day_"
        private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }
}

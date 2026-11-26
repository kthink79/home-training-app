package com.homet.trainer.data

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** 하루 운동 기록 요약. */
data class DaySummary(
    val exerciseCount: Int,
    val totalSets: Int,
    val byExercise: Map<String, Int>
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
}

/** 날짜별 완료 운동·세트 수 저장소. */
class WorkoutRecords(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun todayKey(): String = LocalDate.now().format(DATE_FORMAT)

    fun addCompletion(exerciseId: String, sets: Int, date: String = todayKey()) {
        if (exerciseId.isBlank() || sets <= 0) return
        val current = WorkoutLogCodec.decode(prefs.getString(key(date), null)).toMutableMap()
        current[exerciseId] = (current[exerciseId] ?: 0) + sets
        prefs.edit().putString(key(date), WorkoutLogCodec.encode(current)).apply()
    }

    fun daySummary(date: String = todayKey()): DaySummary =
        WorkoutLogCodec.summarize(WorkoutLogCodec.decode(prefs.getString(key(date), null)))

    /** 최근 며칠 요약(오늘 포함, 최신이 마지막). */
    fun recentDays(days: Int = 7): List<Pair<String, DaySummary>> {
        val today = LocalDate.now()
        return (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong()).format(DATE_FORMAT)
            date to daySummary(date)
        }
    }

    private fun key(date: String) = "day_$date"

    companion object {
        private const val PREFS_NAME = "workout_records"
        private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }
}

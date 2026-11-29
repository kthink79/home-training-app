package com.homet.trainer.data

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * 한 챌린지의 진행 기록.
 * @param startedOn 시작한 날(yyyy-MM-dd)
 * @param completedDates 운동을 마친 날들(yyyy-MM-dd, 중복 없이 오름차순)
 */
data class ChallengeRecord(
    val challengeId: String,
    val startedOn: String,
    val completedDates: List<String>
) {
    val completedDays: Int get() = completedDates.size

    fun isCompletedOn(date: String): Boolean = completedDates.contains(date)

    /** 시작일 기준 며칠째(1부터). 챌린지 기간을 벗어나면 null. */
    fun dayNumber(date: String, days: Int): Int? =
        ChallengeStats.dayNumber(startedOn, date, days)

    /** 오늘 출석 도장을 찍었는지. */
    fun isDoneToday(today: String = ChallengeStats.today()): Boolean = isCompletedOn(today)

    fun isFinished(days: Int): Boolean = completedDays >= days
}

/** 챌린지 진행률·연속 출석 계산(순수 함수). */
object ChallengeStats {

    val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun today(): String = LocalDate.now().format(DATE_FORMAT)

    fun parse(date: String): LocalDate? = runCatching { LocalDate.parse(date, DATE_FORMAT) }.getOrNull()

    /**
     * 시작일 기준 며칠째인지 1부터 세어 돌려준다.
     * 시작일보다 이르거나 기간(1~days)을 벗어나면 null.
     */
    fun dayNumber(startedOn: String, date: String, days: Int): Int? {
        val start = parse(startedOn) ?: return null
        val target = parse(date) ?: return null
        if (target.isBefore(start)) return null
        val index = ChronoUnit.DAYS.between(start, target).toInt() + 1
        return if (index in 1..days) index else null
    }

    /** 오늘(또는 어제)까지 며칠 연속으로 출석했는지. */
    fun currentStreak(completedDates: Collection<String>, today: String): Int {
        val set = completedDates.toSet()
        var cursor = parse(today) ?: return 0
        if (!set.contains(cursor.format(DATE_FORMAT))) {
            cursor = cursor.minusDays(1)
            if (!set.contains(cursor.format(DATE_FORMAT))) return 0
        }
        var streak = 0
        while (set.contains(cursor.format(DATE_FORMAT))) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun progress(completedDays: Int, days: Int): Float {
        if (days <= 0) return 0f
        return (completedDays.toFloat() / days).coerceIn(0f, 1f)
    }

    /** 남은 기간(일). 오늘이 마지막 날이면 1, 끝났으면 0. */
    fun remainingDays(startedOn: String, days: Int, today: String): Int {
        val start = parse(startedOn) ?: return days
        val now = parse(today) ?: return days
        val passed = ChronoUnit.DAYS.between(start, now).toInt() + 1
        return (days - passed + 1).coerceIn(0, days)
    }
}

/**
 * 챌린지 진행 기록 저장 형식.
 *
 * ```
 * ch_lowback_core30|2026-11-29|2026-11-29,2026-11-30
 * ```
 * 챌린지별로 한 줄, 챌린지 사이는 `@@@` 로 나눈다. 날짜 사이는 `,`.
 */
object ChallengeCodec {

    private const val FIELD = "|"
    private const val SEPARATOR = "\n@@@\n"
    private const val DATE_SEPARATOR = ","

    fun encode(record: ChallengeRecord): String = buildString {
        append(record.challengeId.trim())
        append(FIELD).append(record.startedOn.trim())
        append(FIELD).append(
            record.completedDates
                .filter { ChallengeStats.parse(it) != null }
                .distinct()
                .sorted()
                .joinToString(DATE_SEPARATOR)
        )
    }

    fun decode(raw: String?): ChallengeRecord? {
        val line = raw?.trim().orEmpty()
        if (line.isBlank()) return null
        val parts = line.split(FIELD)
        if (parts.size < 3) return null
        val id = parts[0].trim()
        val startedOn = parts[1].trim()
        if (id.isEmpty() || ChallengeStats.parse(startedOn) == null) return null
        val dates = parts[2].split(DATE_SEPARATOR)
            .map { it.trim() }
            .filter { it.isNotEmpty() && ChallengeStats.parse(it) != null }
            .distinct()
            .sorted()
        return ChallengeRecord(id, startedOn, dates)
    }

    fun encodeAll(records: Collection<ChallengeRecord>): String =
        records.sortedBy { it.challengeId }.joinToString(SEPARATOR) { encode(it) }

    fun decodeAll(raw: String?): List<ChallengeRecord> {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return emptyList()
        return text.split(SEPARATOR).mapNotNull { decode(it) }
    }
}

/** 챌린지 출석 도장·시작일 저장소. */
class ChallengeStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun records(): List<ChallengeRecord> = ChallengeCodec.decodeAll(prefs.getString(KEY_ALL, null))

    fun record(challengeId: String): ChallengeRecord? = records().firstOrNull { it.challengeId == challengeId }

    /** 아직 시작하지 않았으면 오늘 시작일을 등록한다. */
    fun start(challengeId: String, date: String = ChallengeStats.today()): ChallengeRecord {
        val existing = record(challengeId)
        if (existing != null) return existing
        val created = ChallengeRecord(challengeId, date, emptyList())
        persist(records() + created)
        return created
    }

    /** 오늘 운동을 마쳤을 때 출석 도장을 찍는다(하루 한 번). */
    fun stamp(challengeId: String, date: String = ChallengeStats.today()): ChallengeRecord {
        val base = start(challengeId, date)
        if (base.isCompletedOn(date)) return base
        val updated = base.copy(completedDates = (base.completedDates + date).distinct().sorted())
        persist(records().map { if (it.challengeId == challengeId) updated else it })
        return updated
    }

    fun reset(challengeId: String) {
        persist(records().filterNot { it.challengeId == challengeId })
    }

    private fun persist(list: List<ChallengeRecord>) {
        prefs.edit().putString(KEY_ALL, ChallengeCodec.encodeAll(list)).apply()
    }

    companion object {
        private const val PREFS_NAME = "challenge_progress"
        private const val KEY_ALL = "progress_all"
    }
}

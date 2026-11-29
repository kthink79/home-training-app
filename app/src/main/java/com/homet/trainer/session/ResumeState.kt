package com.homet.trainer.session

import android.content.Context
import com.homet.trainer.data.MoveType

/**
 * 운동 중 상태 저장(이어하기) 한 건.
 *
 * 단일 운동(`workout`)과 코스(`course`)를 같은 형식으로 담는다.
 * 화면(`Screen`)을 복원하려면 운동 id·루틴 id·캐릭터 id와 엔진 스냅샷이면 충분하다.
 */
data class ResumeState(
    val kind: String,
    val characterId: String,
    val exerciseId: String = "",
    val routineId: String = "",
    val challengeId: String = "",
    val config: SessionConfig? = null,
    val session: SessionSnapshot? = null,
    val course: CourseSnapshot? = null,
    val elapsedMillis: Long = 0L,
    val savedAtMillis: Long = 0L
) {
    val isCourse: Boolean get() = kind == KIND_COURSE

    val isValid: Boolean
        get() = if (isCourse) {
            course != null && (routineId.isNotBlank() || challengeId.isNotBlank())
        } else {
            session != null && exerciseId.isNotBlank() && config != null
        }

    companion object {
        const val KIND_WORKOUT = "workout"
        const val KIND_COURSE = "course"

        /** 이 시간이 지난 저장은 '이어하기'로 보여 주지 않는다(12시간). */
        const val MAX_AGE_MILLIS = 12L * 60 * 60 * 1000

        fun isFresh(state: ResumeState, nowMillis: Long, maxAgeMillis: Long = MAX_AGE_MILLIS): Boolean {
            if (state.savedAtMillis <= 0L) return true
            val age = nowMillis - state.savedAtMillis
            return age in 0..maxAgeMillis
        }
    }
}

/**
 * [ResumeState] 문자열 변환.
 *
 * ```
 * v1;kind=course;char=mint;ex=squat;routine=challenge_lowback_core30;challenge=ch_lowback_core30;
 * cfg=REPS,3,10,30,1.00,30;snap=;csnap=WORK,0,1,5000,3,0-0-0-0,0,5000,0,1;elapsed=5000;at=1732...
 * ```
 * 값에는 `;`·`=`이 들어가지 않으므로 왕복 변환이 안전하다.
 */
object ResumeCodec {

    private const val VERSION = "v1"
    private const val FIELD = ";"
    private const val SEP = "="
    private const val ITEM = ","
    private const val LIST = "-"

    fun encode(state: ResumeState): String = listOf(
        VERSION,
        "kind${SEP}${state.kind}",
        "char${SEP}${clean(state.characterId)}",
        "ex${SEP}${clean(state.exerciseId)}",
        "routine${SEP}${clean(state.routineId)}",
        "challenge${SEP}${clean(state.challengeId)}",
        "cfg${SEP}${encodeConfig(state.config)}",
        "snap${SEP}${encodeSession(state.session)}",
        "csnap${SEP}${encodeCourse(state.course)}",
        "elapsed${SEP}${state.elapsedMillis.coerceAtLeast(0L)}",
        "at${SEP}${state.savedAtMillis.coerceAtLeast(0L)}"
    ).joinToString(FIELD)

    fun decode(raw: String?): ResumeState? {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return null
        val tokens = text.split(FIELD)
        if (tokens.firstOrNull() != VERSION) return null
        val map = tokens.drop(1).mapNotNull { token ->
            val index = token.indexOf(SEP)
            if (index <= 0) null else token.substring(0, index) to token.substring(index + 1)
        }.toMap()

        val kind = map["kind"].orEmpty()
        if (kind != ResumeState.KIND_WORKOUT && kind != ResumeState.KIND_COURSE) return null
        val state = ResumeState(
            kind = kind,
            characterId = map["char"].orEmpty(),
            exerciseId = map["ex"].orEmpty(),
            routineId = map["routine"].orEmpty(),
            challengeId = map["challenge"].orEmpty(),
            config = decodeConfig(map["cfg"]),
            session = decodeSession(map["snap"]),
            course = decodeCourse(map["csnap"]),
            elapsedMillis = map["elapsed"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
            savedAtMillis = map["at"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        )
        return if (state.characterId.isBlank() || !state.isValid) null else state
    }

    private fun encodeConfig(config: SessionConfig?): String {
        val c = config ?: return ""
        return listOf(
            c.moveType.name,
            c.sets.toString(),
            c.reps.toString(),
            c.seconds.toString(),
            formatSpeed(c.speed),
            c.restSeconds.toString()
        ).joinToString(ITEM)
    }

    private fun decodeConfig(raw: String?): SessionConfig? {
        val parts = raw?.split(ITEM).orEmpty()
        if (parts.size < 6) return null
        val moveType = runCatching { MoveType.valueOf(parts[0].trim()) }.getOrNull() ?: return null
        return runCatching {
            SessionConfig(
                moveType = moveType,
                sets = parts[1].trim().toInt(),
                reps = parts[2].trim().toInt(),
                seconds = parts[3].trim().toInt(),
                speed = parts[4].trim().toFloat(),
                restSeconds = parts[5].trim().toInt()
            )
        }.getOrNull()
    }

    private fun encodeSession(snapshot: SessionSnapshot?): String {
        val s = snapshot ?: return ""
        return listOf(
            s.phase,
            s.currentSet.toString(),
            s.repsInSet.toString(),
            s.elapsedInSetMillis.toString(),
            s.completedSets.toString(),
            s.restElapsedMillis.toString()
        ).joinToString(ITEM)
    }

    private fun decodeSession(raw: String?): SessionSnapshot? {
        val parts = raw?.split(ITEM).orEmpty()
        if (parts.size < 6) return null
        val phase = parts[0].trim().ifBlank { "WORK" }
        val numbers = parts.drop(1).map { it.trim().toLongOrNull() }
        if (numbers.any { it == null }) return null
        return SessionSnapshot(
            phase = phase,
            currentSet = numbers[0]!!.toInt().coerceAtLeast(1),
            repsInSet = numbers[1]!!.toInt().coerceAtLeast(0),
            elapsedInSetMillis = numbers[2]!!.coerceAtLeast(0L),
            completedSets = numbers[3]!!.toInt().coerceAtLeast(0),
            restElapsedMillis = numbers[4]!!.coerceAtLeast(0L)
        )
    }

    private fun encodeCourse(snapshot: CourseSnapshot?): String {
        val c = snapshot ?: return ""
        return listOf(
            c.phase,
            c.itemIndex.toString(),
            c.setIndex.toString(),
            c.elapsedInSetMillis.toString(),
            c.repsInSet.toString(),
            c.completedSetsByItem.joinToString(LIST),
            c.restElapsedMillis.toString(),
            c.totalElapsedMillis.toString(),
            c.nextItemIndex.toString(),
            c.nextSet.toString()
        ).joinToString(ITEM)
    }

    private fun decodeCourse(raw: String?): CourseSnapshot? {
        val parts = raw?.split(ITEM).orEmpty()
        if (parts.size < 10) return null
        val numbers = listOf(1, 2, 3, 4, 6, 7, 8, 9).map { parts[it].trim().toLongOrNull() }
        if (numbers.any { it == null }) return null
        val completed = parts[5].split(LIST)
            .map { it.trim().toIntOrNull() }
        if (completed.any { it == null }) return null
        return CourseSnapshot(
            phase = parts[0].trim().ifBlank { "WORK" },
            itemIndex = numbers[0]!!.toInt().coerceAtLeast(0),
            setIndex = numbers[1]!!.toInt().coerceAtLeast(1),
            elapsedInSetMillis = numbers[2]!!.coerceAtLeast(0L),
            repsInSet = numbers[3]!!.toInt().coerceAtLeast(0),
            completedSetsByItem = completed.map { it!!.coerceAtLeast(0) },
            restElapsedMillis = numbers[4]!!.coerceAtLeast(0L),
            totalElapsedMillis = numbers[5]!!.coerceAtLeast(0L),
            nextItemIndex = numbers[6]!!.toInt().coerceAtLeast(0),
            nextSet = numbers[7]!!.toInt().coerceAtLeast(1)
        )
    }

    private fun formatSpeed(speed: Float): String {
        val value = speed.coerceIn(0.5f, 2.0f)
        val hundredths = Math.round(value * 100f)
        return "${hundredths / 100}.${(hundredths % 100).toString().padStart(2, '0')}"
    }

    private fun clean(value: String): String =
        value.replace(FIELD, " ").replace(SEP, " ").replace(ITEM, " ").replace(LIST, " ").trim()
}

/** '운동 중 상태' 한 칸 저장소. 앱을 다시 열었을 때 '이어하기' 카드로 보여 준다. */
class ResumeStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 저장된 상태. 12시간이 지났거나 깨진 값이면 null. */
    fun load(nowMillis: Long = System.currentTimeMillis()): ResumeState? {
        val state = ResumeCodec.decode(prefs.getString(KEY_STATE, null)) ?: return null
        return if (ResumeState.isFresh(state, nowMillis)) state else null
    }

    fun save(state: ResumeState) {
        prefs.edit().putString(KEY_STATE, ResumeCodec.encode(state)).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    companion object {
        private const val PREFS_NAME = "resume_state"
        private const val KEY_STATE = "current"
    }
}

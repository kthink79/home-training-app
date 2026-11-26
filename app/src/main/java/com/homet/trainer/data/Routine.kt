package com.homet.trainer.data

import android.content.Context
import com.homet.trainer.session.SessionConfig

/**
 * 루틴(코스)의 한 운동 항목.
 * 세트 수·횟수(또는 버티기 시간)·휴식·속도를 운동마다 따로 정한다.
 */
data class RoutineItem(
    val exerciseId: String,
    val sets: Int = 3,
    val reps: Int = 10,
    val seconds: Int = 30,
    val restSeconds: Int = 30,
    val speed: Float = 1.0f
) {
    val exercise: Exercise? get() = ExerciseCatalog.byId(exerciseId)

    /** 실제 실행에 쓰는 세션 설정. 종목을 모르면 횟수형 기본값으로 만든다. */
    fun toConfig(): SessionConfig {
        val ex = exercise
        return SessionConfig(
            moveType = ex?.moveType ?: MoveType.REPS,
            sets = sets.coerceIn(SessionConfig.MIN_SETS, SessionConfig.MAX_SETS),
            reps = reps.coerceIn(SessionConfig.MIN_REPS, SessionConfig.MAX_REPS),
            seconds = seconds.coerceIn(SessionConfig.MIN_SECONDS, SessionConfig.MAX_SECONDS),
            speed = speed.coerceIn(0.5f, 2.0f),
            restSeconds = restSeconds.coerceIn(0, SessionConfig.MAX_REST)
        )
    }

    /** 이 항목의 예상 동작 시간(초, 휴식 제외). */
    fun workSeconds(): Int {
        val ex = exercise ?: return 0
        return if (ex.moveType == MoveType.REPS) {
            (sets * reps * (SessionConstants.BASE_REP_CYCLE_MILLIS / speed.coerceAtLeast(0.5f)) / 1000).toInt()
        } else {
            sets * seconds
        }
    }

    companion object {
        /** 카탈로그의 기본값으로 항목을 만든다. */
        fun of(exercise: Exercise, sets: Int = 3, restSeconds: Int = 30): RoutineItem = RoutineItem(
            exerciseId = exercise.id,
            sets = sets,
            reps = exercise.defaultReps,
            seconds = exercise.defaultSeconds,
            restSeconds = restSeconds
        )
    }
}

/** 하나의 루틴(코스). */
data class Routine(
    val id: String,
    val name: String,
    val description: String = "",
    val items: List<RoutineItem>,
    val preset: Boolean = false
) {
    val exerciseCount: Int get() = items.size
    val totalSets: Int get() = items.sumOf { it.sets }

    /**
     * 휴식 포함 예상 소요(초).
     * 세트 사이 휴식 + 운동이 바뀌는 전환 휴식(최소 20초)을 더한다(코스 엔진과 같은 규칙).
     */
    fun estimatedSeconds(): Int {
        val work = items.sumOf { it.workSeconds() }
        var rests = 0
        items.forEachIndexed { index, item ->
            rests += (item.sets - 1).coerceAtLeast(0) * item.restSeconds
            if (index < items.size - 1) rests += maxOf(item.restSeconds, MIN_TRANSITION_SECONDS)
        }
        return work + rests
    }

    val estimatedMinutes: Int get() = (estimatedSeconds() + 59) / 60

    val muscleGroups: List<MuscleGroup>
        get() = items.mapNotNull { it.exercise?.group }.distinct()

    val usesDumbbell: Boolean get() = items.any { it.exercise?.isDumbbell == true }

    companion object {
        /** 운동이 바뀌는 전환 휴식 최소 시간(초) — CourseEngine 과 같은 값. */
        const val MIN_TRANSITION_SECONDS = 20
    }
}

/** 추천 프리셋 코스 4종. */
object RoutineCatalog {

    val lowerFocus = Routine(
        id = "preset_lower",
        name = "하체 집중",
        description = "스쿼트·런지·브릿지·카프레이즈로 허벅지와 엉덩이를 집중 공략",
        items = listOf(
            RoutineItem("squat", sets = 3, reps = 12, restSeconds = 40),
            RoutineItem("lunge", sets = 3, reps = 10, restSeconds = 40),
            RoutineItem("glute_bridge", sets = 3, reps = 15, restSeconds = 30),
            RoutineItem("calf_raise", sets = 3, reps = 15, restSeconds = 30)
        ),
        preset = true
    )

    val upperDumbbell = Routine(
        id = "preset_upper_dumbbell",
        name = "상체·아령",
        description = "푸시업에 덤벨 프레스·컬·로우를 더해 상체 전체를 자극",
        items = listOf(
            RoutineItem("push_up", sets = 3, reps = 10, restSeconds = 40),
            RoutineItem("dumbbell_shoulder_press", sets = 3, reps = 10, restSeconds = 45),
            RoutineItem("dumbbell_bent_over_row", sets = 3, reps = 10, restSeconds = 45),
            RoutineItem("dumbbell_curl", sets = 3, reps = 12, restSeconds = 30),
            RoutineItem("superman", sets = 2, reps = 10, restSeconds = 30)
        ),
        preset = true
    )

    val fullBodyCardio = Routine(
        id = "preset_cardio",
        name = "전신 유산소",
        description = "팔벌려뛰기·마운틴클라이머·버피·고블릿 스쿼트로 심폐를 끌어올리기",
        items = listOf(
            RoutineItem("jumping_jack", sets = 3, reps = 20, restSeconds = 25),
            RoutineItem("mountain_climber", sets = 3, reps = 20, restSeconds = 25),
            RoutineItem("burpee", sets = 3, reps = 8, restSeconds = 35),
            RoutineItem("dumbbell_squat", sets = 2, reps = 12, restSeconds = 30)
        ),
        preset = true
    )

    val lowBackCore = Routine(
        id = "preset_lowback",
        name = "허리 부담 적은 코어·스트레칭",
        description = "허리를 중립으로 지키는 코어·둔근 위주로 부담 없이",
        items = listOf(
            RoutineItem("glute_bridge", sets = 3, reps = 12, restSeconds = 30),
            RoutineItem("plank", sets = 3, seconds = 30, restSeconds = 30),
            RoutineItem("calf_raise", sets = 3, reps = 15, restSeconds = 25),
            RoutineItem("squat", sets = 2, reps = 10, restSeconds = 30)
        ),
        preset = true
    )

    val presets: List<Routine> = listOf(lowerFocus, upperDumbbell, fullBodyCardio, lowBackCore)

    fun byId(id: String): Routine? = presets.firstOrNull { it.id == id }
}

/**
 * 루틴 저장 형식(SharedPreferences 한 칸에 문자열로).
 *
 * ```
 * id|이름|설명|preset(0/1)
 * squat|3|12|30|40|1.0
 * ```
 * 이름·설명의 `|`와 줄바꿈은 공백으로 바꿔 저장하므로 왕복 변환이 안전하다.
 */
object RoutineCodec {

    private const val FIELD = "|"
    private const val SEPARATOR = "\n@@@\n"

    fun encode(routine: Routine): String = buildString {
        append(routine.id.clean())
        append(FIELD).append(routine.name.clean())
        append(FIELD).append(routine.description.clean())
        append(FIELD).append(if (routine.preset) "1" else "0")
        routine.items.forEach { item ->
            append('\n')
            append(item.exerciseId.clean())
            append(FIELD).append(item.sets)
            append(FIELD).append(item.reps)
            append(FIELD).append(item.seconds)
            append(FIELD).append(item.restSeconds)
            append(FIELD).append(formatSpeed(item.speed))
        }
    }

    fun decode(raw: String?): Routine? {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return null
        val lines = text.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return null
        val head = lines.first().split(FIELD)
        if (head.size < 2) return null
        val id = head[0].trim()
        val name = head.getOrElse(1) { "" }.trim()
        if (id.isEmpty() || name.isEmpty()) return null
        val description = head.getOrElse(2) { "" }.trim()
        val preset = head.getOrElse(3) { "0" }.trim() == "1"
        val items = lines.drop(1).mapNotNull { line -> decodeItem(line) }
        if (items.isEmpty()) return null
        return Routine(id = id, name = name, description = description, items = items, preset = preset)
    }

    private fun decodeItem(line: String): RoutineItem? {
        val parts = line.split(FIELD)
        if (parts.size < 5) return null
        val exerciseId = parts[0].trim()
        if (exerciseId.isEmpty()) return null
        val sets = parts[1].trim().toIntOrNull() ?: return null
        val reps = parts[2].trim().toIntOrNull() ?: return null
        val seconds = parts[3].trim().toIntOrNull() ?: return null
        val rest = parts[4].trim().toIntOrNull() ?: return null
        val speed = parts.getOrNull(5)?.trim()?.toFloatOrNull() ?: 1.0f
        if (sets !in SessionConfig.MIN_SETS..SessionConfig.MAX_SETS) return null
        if (reps !in SessionConfig.MIN_REPS..SessionConfig.MAX_REPS) return null
        if (seconds !in SessionConfig.MIN_SECONDS..SessionConfig.MAX_SECONDS) return null
        if (rest !in 0..SessionConfig.MAX_REST) return null
        return RoutineItem(exerciseId, sets, reps, seconds, rest, speed.coerceIn(0.5f, 2.0f))
    }

    fun encodeAll(routines: List<Routine>): String =
        routines.joinToString(SEPARATOR) { encode(it) }

    fun decodeAll(raw: String?): List<Routine> {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return emptyList()
        return text.split(SEPARATOR).mapNotNull { decode(it) }
    }

    private fun formatSpeed(speed: Float): String {
        val value = speed.coerceIn(0.5f, 2.0f)
        return if (value == value.toInt().toFloat()) "${value.toInt()}.0" else value.toString()
    }

    private fun String.clean(): String = replace(FIELD, " ").replace("\n", " ").trim()
}

/** '나만의 루틴' 저장소. 프리셋 4종 + 사용자가 만든 루틴을 함께 돌려준다. */
class RoutineStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 사용자가 저장한 루틴(만든 순서 유지). */
    fun customRoutines(): List<Routine> =
        RoutineCodec.decodeAll(prefs.getString(KEY_CUSTOM, null))

    fun all(): List<Routine> = RoutineCatalog.presets + customRoutines()

    fun byId(id: String): Routine? = all().firstOrNull { it.id == id }

    /** 새 루틴을 저장한다. id가 비어 있으면 새로 만든다. */
    fun save(routine: Routine): Routine {
        val id = routine.id.ifBlank { "my_${System.currentTimeMillis()}" }
        val stored = routine.copy(id = id, preset = false)
        val list = customRoutines().toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index >= 0) list[index] = stored else list.add(stored)
        persist(list)
        return stored
    }

    fun delete(id: String) {
        val list = customRoutines().filterNot { it.id == id }
        persist(list)
    }

    private fun persist(list: List<Routine>) {
        prefs.edit().putString(KEY_CUSTOM, RoutineCodec.encodeAll(list)).apply()
    }

    companion object {
        private const val PREFS_NAME = "routines"
        private const val KEY_CUSTOM = "custom_all"
    }
}

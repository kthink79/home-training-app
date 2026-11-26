package com.homet.trainer.data

/**
 * 예상 소모 칼로리(kcal) 계산.
 *
 * 표준 MET 공식(kcal/분 = MET × 3.5 × 체중kg ÷ 200)을 쓴다.
 * 운동 시간은 실제로 움직인 시간(세트×횟수×동작주기 또는 세트×버티기)만 세고 휴식은 뺀다.
 * 체중을 모르므로 기본 65kg으로 계산한 **추정치**이며 화면에 '예상'으로 표시한다.
 */
object CalorieEstimator {

    const val DEFAULT_WEIGHT_KG: Double = 65.0

    /** 분당 칼로리. */
    fun kcalPerMinute(met: Float, weightKg: Double = DEFAULT_WEIGHT_KG): Double =
        met * 3.5 * weightKg / 200.0

    /** 한 세션의 실제 동작 시간(분). */
    fun workMinutes(
        exercise: Exercise,
        sets: Int,
        reps: Int,
        seconds: Int,
        speed: Float = 1.0f
    ): Double {
        if (sets <= 0) return 0.0
        val perSetSeconds = if (exercise.moveType == MoveType.REPS) {
            reps * (SessionConstants.BASE_REP_CYCLE_MILLIS / speed.coerceAtLeast(0.5f)) / 1000.0
        } else {
            seconds.toDouble()
        }
        return sets * perSetSeconds / 60.0
    }

    /** 한 종목·한 설정의 예상 소모 칼로리(정수). */
    fun kcal(
        exercise: Exercise,
        sets: Int,
        reps: Int,
        seconds: Int,
        speed: Float = 1.0f,
        weightKg: Double = DEFAULT_WEIGHT_KG
    ): Int {
        val minutes = workMinutes(exercise, sets, reps, seconds, speed)
        return Math.round(kcalPerMinute(exercise.met, weightKg) * minutes).toInt()
    }

    /**
     * 루틴(코스) 전체의 예상 소모 칼로리.
     * @param completedSetsByItem 아이템 순서대로 실제 완료한 세트 수(중간에 그만둔 경우 반영)
     */
    fun routineKcal(
        routine: Routine,
        completedSetsByItem: List<Int>,
        weightKg: Double = DEFAULT_WEIGHT_KG
    ): Int = routine.items.mapIndexed { index, item ->
        val exercise = item.exercise ?: return@mapIndexed 0
        val sets = completedSetsByItem.getOrElse(index) { 0 }
        kcal(exercise, sets, item.reps, item.seconds, item.speed, weightKg)
    }.sum()

    /** 목록 전체(부위 밸런스 등)에 쓰는 하루 합계. */
    fun kcalOfSets(entries: Map<String, Int>): Int = entries.entries.sumOf { (id, sets) ->
        val exercise = ExerciseCatalog.byId(id) ?: return@sumOf 0
        kcal(exercise, sets, exercise.defaultReps, exercise.defaultSeconds)
    }
}

/** 세션 설정과 칼로리 계산이 함께 쓰는 기본값. */
object SessionConstants {
    const val BASE_REP_CYCLE_MILLIS: Long = 3_000L
}

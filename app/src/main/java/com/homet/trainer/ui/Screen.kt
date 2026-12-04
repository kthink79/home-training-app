package com.homet.trainer.ui

import com.homet.trainer.data.CalorieEstimator
import com.homet.trainer.data.Exercise
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.session.CourseSnapshot
import com.homet.trainer.session.SessionConfig
import com.homet.trainer.session.SessionSnapshot

/** 화면 이동 상태. */
sealed interface Screen {
    /** 운동·루틴·챌린지·기록 탭을 담는 첫 화면. */
    data object Home : Screen

    data class Workout(
        val exercise: Exercise,
        val character: TrainerCharacter,
        val config: SessionConfig,
        /** '이어하기'로 들어왔을 때 복원할 엔진 스냅샷. */
        val resume: SessionSnapshot? = null,
        val resumeElapsedMillis: Long = 0L
    ) : Screen

    data class Summary(val result: TrainingResult) : Screen

    /** 루틴(코스) 실행. */
    data class Course(
        val routine: Routine,
        val character: TrainerCharacter,
        /** 30일 챌린지 코스면 챌린지 id(끝나면 출석 도장). */
        val challengeId: String? = null,
        val resume: CourseSnapshot? = null
    ) : Screen

    data class CourseSummary(val result: CourseResult) : Screen

    /** 폰 영상 가져오기·매칭 화면. */
    data object VideoManager : Screen
}

/** 첫 화면의 하단 탭 — 운동 / 루틴 · 챌린지 · 기록 네 축. */
enum class HomeTab(val label: String, val emoji: String) {
    HOME("운동", "🏋️"),
    ROUTINES("루틴", "📋"),
    CHALLENGES("챌린지", "🏅"),
    RECORDS("기록", "📅")
}

/** 트레이닝 한 판의 결과(완료·중단 모두). */
data class TrainingResult(
    val exercise: Exercise,
    val character: TrainerCharacter,
    val config: SessionConfig,
    val completedSets: Int,
    val elapsedMillis: Long,
    val isComplete: Boolean
) {
    val totalReps: Int
        get() = if (config.moveType == MoveType.REPS) completedSets * config.reps else 0

    val totalHoldSeconds: Int
        get() = if (config.moveType == MoveType.TIME) completedSets * config.seconds else 0

    val elapsedMinutes: Int get() = (elapsedMillis / 60_000L).toInt()
    val elapsedSeconds: Int get() = ((elapsedMillis / 1000L) % 60L).toInt()

    /** 예상 소모 칼로리(추정치). */
    val kcal: Int
        get() = CalorieEstimator.kcal(
            exercise = exercise,
            sets = completedSets,
            reps = config.reps,
            seconds = config.seconds,
            speed = config.speed
        )

    /** 실제 움직인 시간(분, 휴식 제외). */
    val workMinutes: Int
        get() = Math.round(
            CalorieEstimator.workMinutes(exercise, completedSets, config.reps, config.seconds, config.speed)
        ).toInt()
}

/** 코스(루틴) 한 판의 결과. */
data class CourseResult(
    val routine: Routine,
    val character: TrainerCharacter,
    val completedSetsByItem: List<Int>,
    val totalSets: Int,
    val totalReps: Int,
    val totalHoldSeconds: Int,
    val elapsedMillis: Long,
    val kcal: Int,
    val isComplete: Boolean
) {
    val completedItems: Int get() = completedSetsByItem.count { it > 0 }

    val elapsedMinutes: Int get() = (elapsedMillis / 60_000L).toInt()
    val elapsedSeconds: Int get() = ((elapsedMillis / 1000L) % 60L).toInt()

    /** 종목 id → 완료 세트(기록 저장용). */
    val setsByExercise: Map<String, Int>
        get() = routine.items.mapIndexedNotNull { index, item ->
            val sets = completedSetsByItem.getOrElse(index) { 0 }
            if (sets > 0) item.exerciseId to sets else null
        }.toMap()

    val workMinutes: Int
        get() = routine.items.mapIndexed { index, item ->
            val sets = completedSetsByItem.getOrElse(index) { 0 }
            val exercise = item.exercise ?: return@mapIndexed 0.0
            CalorieEstimator.workMinutes(exercise, sets, item.reps, item.seconds, item.speed)
        }.sum().let { Math.round(it).toInt() }

    companion object {
        /** 엔진 결과로부터 요약을 만든다. */
        fun from(
            routine: Routine,
            character: TrainerCharacter,
            engine: com.homet.trainer.session.CourseEngine,
            isComplete: Boolean
        ): CourseResult {
            val completed = engine.completedSetsByItem()
            var reps = 0
            var hold = 0
            routine.items.forEachIndexed { index, item ->
                val sets = completed.getOrElse(index) { 0 }
                val exercise = item.exercise ?: return@forEachIndexed
                if (exercise.moveType == MoveType.REPS) reps += sets * item.reps else hold += sets * item.seconds
            }
            return CourseResult(
                routine = routine,
                character = character,
                completedSetsByItem = completed,
                totalSets = completed.sum(),
                totalReps = reps,
                totalHoldSeconds = hold,
                elapsedMillis = engine.totalElapsedMillis,
                kcal = CalorieEstimator.routineKcal(routine, completed),
                isComplete = isComplete
            )
        }
    }
}

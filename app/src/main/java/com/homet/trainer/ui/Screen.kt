package com.homet.trainer.ui

import com.homet.trainer.data.Exercise
import com.homet.trainer.data.MoveType
import com.homet.trainer.data.TrainerCharacter
import com.homet.trainer.session.SessionConfig

/** 화면 이동 상태. */
sealed interface Screen {
    data object Home : Screen
    data class Workout(
        val exercise: Exercise,
        val character: TrainerCharacter,
        val config: SessionConfig
    ) : Screen

    data class Summary(val result: TrainingResult) : Screen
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
}

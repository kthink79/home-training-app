package com.homet.trainer.ui

/**
 * 운동 무대([ExerciseStage])의 영상 재생 여부를 한곳에서 정한다.
 *
 * v0.4.3 — 예전에는 휴식([resting]) 상태를 빼지 않고 `FINISHED` 만 막아서,
 * 휴식 시간에도 MediaPlayer 루프가 계속 돌아 영상이 움직였다.
 * 이제는 준비 카운트다운이 끝나고, 일시정지가 아니고, 휴식이 아니고, 끝나지 않은
 * **운동 중(WORK)** 일 때만 재생한다.
 */
object StagePlayback {

    fun isPlaying(
        prepLeft: Int,
        paused: Boolean,
        resting: Boolean,
        finished: Boolean = false
    ): Boolean = prepLeft <= 0 && !paused && !resting && !finished
}

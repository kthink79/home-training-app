package com.homet.trainer.audio

import com.homet.trainer.data.MoveType

/**
 * 화면을 보지 않고 바닥에 폰을 둔 상태에서도 운동이 이어지도록 만드는 음성 안내 문구.
 *
 * - 휴식이 시작될 때: "30초 쉬어요. 다음 동작은 스쿼트 12회입니다"
 * - 휴식 끝 3·2·1초: "셋" / "둘" / "하나"
 * - 다음 세트 시작: "시작! 다음 동작은 스쿼트 12회입니다"
 *
 * 문구를 한곳에서 만들어 두면 단일 운동과 코스가 같은 방식으로 안내한다.
 */
object VoiceCues {

    fun moveLabel(exerciseName: String, moveType: MoveType, reps: Int, seconds: Int): String {
        val name = exerciseName.ifBlank { "다음 동작" }
        return if (moveType == MoveType.TIME) "$name ${seconds}초 버티기" else "$name ${reps}회"
    }

    fun nextMoveAnnouncement(label: String): String = "다음 동작은 $label 입니다"

    /** 휴식 시작 안내. 다음 동작을 미리 알려 준다. */
    fun restStartAnnouncement(restSeconds: Int, nextLabel: String): String =
        if (nextLabel.isBlank()) "${restSeconds}초 쉬어요" else "${restSeconds}초 쉬어요. 다음 동작은 $nextLabel 입니다"

    /** 휴식 종료 직전 카운트다운(3·2·1초). 그 밖의 초에는 null. */
    fun restCountdownCue(secondsLeft: Int): String? = when (secondsLeft) {
        3 -> "셋"
        2 -> "둘"
        1 -> "하나"
        else -> null
    }

    /** 다음 세트·동작 시작 안내. */
    fun restEndAnnouncement(nextLabel: String): String =
        if (nextLabel.isBlank()) "시작!" else "시작! 다음 동작은 $nextLabel 입니다"

    /** 마지막 남은 횟수 안내(3·2·1회). 그 밖에는 null. */
    fun finalRepCue(remainingReps: Int): String? = when (remainingReps) {
        3 -> "이제 세 번 남았어요"
        2 -> "두 번"
        1 -> "마지막 한 번!"
        else -> null
    }
}

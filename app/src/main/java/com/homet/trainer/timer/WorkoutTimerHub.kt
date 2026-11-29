package com.homet.trainer.timer

/** 알림에 표시할 운동 단계. */
enum class TimerPhase { WORK, REST, FINISHED }

/**
 * 포그라운드 서비스 알림에 그대로 찍히는 문구를 만든다(순수 함수라 단위 테스트 가능).
 *
 * 예)
 * - 제목: `🏋️ 스쿼트 · 2/3세트`
 * - 내용: `4/10회 진행 중 · 화면을 꺼도 계속돼요`
 * - 휴식: `휴식 12초 · 다음은 스쿼트 12회`
 */
data class WorkoutNotificationInfo(
    val moveName: String,
    val setIndex: Int,
    val totalSets: Int,
    val phase: TimerPhase,
    val reps: Int = 0,
    val targetReps: Int = 0,
    val secondsLeft: Int = 0,
    val nextMoveLabel: String = "",
    val paused: Boolean = false,
    val progressPercent: Int = 0
) {
    val title: String
        get() {
            val head = if (paused) "⏸ " else "🏋️ "
            val setPart = when {
                phase == TimerPhase.FINISHED -> "완료"
                totalSets <= 0 -> "운동 중"
                else -> "${setIndex.coerceAtLeast(1)}/${totalSets}세트"
            }
            val name = moveName.ifBlank { "홈트 코치" }
            return "$head$name · $setPart"
        }

    val body: String
        get() = when {
            phase == TimerPhase.FINISHED -> "마지막 세트까지 완료했어요"
            paused -> "일시정지됨 · 알림의 계속 버튼으로 이어서 하세요"
            phase == TimerPhase.REST -> {
                val next = nextMoveLabel.ifBlank { "다음 세트" }
                "휴식 ${secondsLeft}초 · 다음은 $next"
            }
            targetReps > 0 -> "${reps}/${targetReps}회 진행 중"
            secondsLeft > 0 -> "${secondsLeft}초 남음"
            else -> "진행 중"
        }

    val progress: Int get() = progressPercent.coerceIn(0, 100)
}

/** 알림 버튼이 보낼 명령. UI가 받아 엔진을 조작한다. */
enum class WorkoutTimerCommand { TOGGLE_PAUSE, SKIP }

/** 서비스와 화면 사이의 다리. 화면이 알림 내용을 올리고, 알림 버튼이 명령을 내려보낸다. */
object WorkoutTimerHub {

    private val _state = kotlinx.coroutines.flow.MutableStateFlow<WorkoutNotificationInfo?>(null)
    val state: kotlinx.coroutines.flow.StateFlow<WorkoutNotificationInfo?> = _state

    private val _commands = kotlinx.coroutines.flow.MutableSharedFlow<WorkoutTimerCommand>(
        extraBufferCapacity = 8,
        onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
    )
    val commands: kotlinx.coroutines.flow.SharedFlow<WorkoutTimerCommand> = _commands

    fun publish(info: WorkoutNotificationInfo?) {
        _state.value = info
    }

    fun send(command: WorkoutTimerCommand) {
        _commands.tryEmit(command)
    }
}

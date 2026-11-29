package com.homet.trainer.session

import com.homet.trainer.data.MoveType

/**
 * 한 번의 트레이닝 설정.
 *
 * @param speed 동작 속도 배율(0.75x 느리게 / 1.0x 보통 / 1.25x 빠르게)
 */
data class SessionConfig(
    val moveType: MoveType,
    val sets: Int = 3,
    val reps: Int = 10,
    val seconds: Int = 30,
    val speed: Float = 1.0f,
    val restSeconds: Int = 30
) {
    init {
        require(sets in 1..MAX_SETS) { "세트 수는 1~$MAX_SETS" }
        require(reps in MIN_REPS..MAX_REPS) { "횟수는 $MIN_REPS~$MAX_REPS" }
        require(seconds in MIN_SECONDS..MAX_SECONDS) { "시간은 ${MIN_SECONDS}~${MAX_SECONDS}초" }
        require(speed in 0.5f..2.0f) { "속도는 0.5~2.0배" }
        require(restSeconds in 0..MAX_REST) { "휴식은 0~${MAX_REST}초" }
    }

    /** 1회 동작에 걸리는 시간. 1.0x에서 3초, 느리게 4초, 빠르게 2.4초. */
    val repCycleMillis: Long = (BASE_REP_CYCLE_MILLIS / speed).toLong()

    val setDurationMillis: Long =
        if (moveType == MoveType.REPS) reps * repCycleMillis else seconds * 1000L

    val totalWorkMillis: Long = setDurationMillis * sets

    val restMillis: Long = restSeconds * 1000L

    companion object {
        const val BASE_REP_CYCLE_MILLIS = 3_000L
        const val MIN_SETS = 1
        const val MAX_SETS = 10
        const val MIN_REPS = 5
        const val MAX_REPS = 30
        const val MIN_SECONDS = 15
        const val MAX_SECONDS = 90
        const val MIN_REST = 0
        const val MAX_REST = 60

        val SPEED_OPTIONS: List<Float> = listOf(0.75f, 1.0f, 1.25f)
        val SPEED_LABELS: List<String> = listOf("느리게 0.75x", "보통 1.0x", "빠르게 1.25x")

        fun speedLabel(speed: Float): String = when {
            speed < 0.9f -> "느리게 0.75x"
            speed > 1.1f -> "빠르게 1.25x"
            else -> "보통 1.0x"
        }
    }
}

enum class SessionPhase { WORK, REST, FINISHED }

/** 엔진이 내보내는 사건. UI가 이 목록을 읽어 음성·화면을 갱신한다. */
sealed interface SessionEvent {
    /** 횟수형: 한 회 끝남. */
    data class RepCounted(val count: Int, val total: Int) : SessionEvent

    /** 시간형: 남은 시간이 10초 단위를 지날 때. */
    data class TimeMilestone(val remainingSeconds: Int) : SessionEvent

    /** 절반 지점(응원 멘트). */
    data object HalfwayPoint : SessionEvent

    /** 마지막 2회 남음. */
    data object LastTwo : SessionEvent

    data class SetCompleted(val set: Int, val totalSets: Int) : SessionEvent

    data class RestStarted(val seconds: Int) : SessionEvent

    data class RestEnded(val nextSet: Int) : SessionEvent

    data class SessionFinished(val completedSets: Int) : SessionEvent
}

/**
 * 세트·횟수·속도·휴식을 시간으로 굴리는 순수 상태 머신.
 *
 * Android에 의존하지 않으므로 단위 테스트에서 시간을 마음대로 밀어 볼 수 있다.
 * UI는 프레임마다 경과 시간(ms)을 [advance]로 넣고, 돌려받은 사건으로 화면·음성을 갱신한다.
 */
class SessionEngine(val config: SessionConfig) {

    var phase: SessionPhase = SessionPhase.WORK
        private set

    /** 현재 세트(1부터). */
    var currentSet: Int = 1
        private set

    /** 현재 세트에서 끝낸 횟수(횟수형). */
    var repsInSet: Int = 0
        private set

    /** 현재 세트에서 흐른 동작 시간. */
    var elapsedInSetMillis: Long = 0L
        private set

    /** 지금까지 완료한 세트 수. */
    var completedSets: Int = 0
        private set

    var paused: Boolean = false
        private set

    private var restElapsedMillis: Long = 0L

    private var halfwayAnnounced = false
    private var lastTwoAnnounced = false
    private var nextTimeMilestone: Int = 0

    init {
        resetSetAnnouncements()
    }

    val isFinished: Boolean get() = phase == SessionPhase.FINISHED

    val isResting: Boolean get() = phase == SessionPhase.REST

    /** 횟수형에서 표시할 현재 횟수. */
    val displayReps: Int get() = if (config.moveType == MoveType.REPS) repsInSet else 0

    /** 시간형에서 남은 초(올림). */
    val remainingSecondsInSet: Int
        get() {
            if (config.moveType != MoveType.TIME) return 0
            val left = config.setDurationMillis - elapsedInSetMillis
            return if (left <= 0) 0 else ((left + 999) / 1000).toInt()
        }

    val remainingRestSeconds: Int
        get() {
            if (phase != SessionPhase.REST) return 0
            val left = config.restMillis - restElapsedMillis
            return if (left <= 0) 0 else ((left + 999) / 1000).toInt()
        }

    /** 현재 세트 안에서의 진행률 0~1. */
    val setProgress: Float
        get() = when (phase) {
            SessionPhase.WORK -> (elapsedInSetMillis.toFloat() / config.setDurationMillis).coerceIn(0f, 1f)
            SessionPhase.REST -> 1f
            SessionPhase.FINISHED -> 1f
        }

    /** 전체(휴식 제외) 진행률 0~1. */
    val totalProgress: Float
        get() {
            if (config.totalWorkMillis <= 0L) return 0f
            val done = completedSets * config.setDurationMillis +
                if (phase == SessionPhase.WORK) elapsedInSetMillis else 0L
            return (done.toFloat() / config.totalWorkMillis).coerceIn(0f, 1f)
        }

    /** 모션 가이드·영상 속도 동기화에 쓰는 1회 동작 진행률 0~1. */
    val cycleFraction: Float
        get() {
            val cycle = config.repCycleMillis
            if (cycle <= 0) return 0f
            return ((elapsedInSetMillis % cycle).toFloat() / cycle).coerceIn(0f, 1f)
        }

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
    }

    fun togglePause() {
        paused = !paused
    }

    /** 이어하기용으로 지금 상태를 그대로 담는다. */
    fun snapshot(): SessionSnapshot = SessionSnapshot(
        phase = phase.name,
        currentSet = currentSet,
        repsInSet = repsInSet,
        elapsedInSetMillis = elapsedInSetMillis,
        completedSets = completedSets,
        restElapsedMillis = restElapsedMillis
    )

    /**
     * 저장해 둔 상태로 되돌린다.
     * 값은 설정 범위로 다듬고, 사용자가 직접 시작할 수 있도록 일시정지 상태로 둔다.
     */
    fun restoreFrom(snapshot: SessionSnapshot) {
        phase = runCatching { SessionPhase.valueOf(snapshot.phase) }.getOrDefault(SessionPhase.WORK)
        currentSet = snapshot.currentSet.coerceIn(1, config.sets)
        repsInSet = snapshot.repsInSet.coerceIn(0, config.reps)
        completedSets = snapshot.completedSets.coerceIn(0, config.sets)
        elapsedInSetMillis = snapshot.elapsedInSetMillis.coerceIn(0L, config.setDurationMillis)
        restElapsedMillis = snapshot.restElapsedMillis.coerceIn(0L, config.restMillis)
        if (phase == SessionPhase.FINISHED || phase == SessionPhase.REST && config.restSeconds <= 0) {
            phase = if (completedSets >= config.sets) SessionPhase.FINISHED else SessionPhase.WORK
        }
        resetSetAnnouncements()
        syncAnnouncements()
        paused = true
    }

    /** 복원한 지점 이후에 다시 안내하지 않도록 이미 지난 안내 표시를 맞춘다. */
    private fun syncAnnouncements() {
        halfwayAnnounced = config.moveType == MoveType.REPS && repsInSet >= config.reps / 2
        lastTwoAnnounced = config.moveType == MoveType.REPS && repsInSet >= config.reps - 2
        if (config.moveType == MoveType.TIME) {
            val remaining = remainingSecondsInSet
            nextTimeMilestone = if (remaining <= 0) 0 else ((remaining - 1) / 10) * 10
        }
    }

    /**
     * 시간을 밀어 상태를 진행시킨다.
     * @return 이번 구간에서 일어난 사건들(횟수 카운트, 응원 시점, 세트 완료, 휴식 시작/종료, 종료)
     */
    fun advance(deltaMillis: Long): List<SessionEvent> {
        if (paused || phase == SessionPhase.FINISHED || deltaMillis <= 0L) return emptyList()
        val events = mutableListOf<SessionEvent>()
        var remaining = deltaMillis
        var guard = 0
        while (remaining > 0L && phase != SessionPhase.FINISHED && guard++ < 2_000) {
            when (phase) {
                SessionPhase.WORK -> {
                    val duration = config.setDurationMillis
                    val left = (duration - elapsedInSetMillis).coerceAtLeast(0L)
                    val step = minOf(remaining, left)
                    elapsedInSetMillis += step
                    remaining -= step
                    collectWorkEvents(events)
                    if (elapsedInSetMillis >= duration) {
                        completeCurrentSet(events)
                    } else if (step == 0L) {
                        // 방어적 탈출(설정상 도달 불가)
                        remaining = 0L
                    }
                }

                SessionPhase.REST -> {
                    val duration = config.restMillis
                    val left = (duration - restElapsedMillis).coerceAtLeast(0L)
                    val step = minOf(remaining, left)
                    restElapsedMillis += step
                    remaining -= step
                    if (restElapsedMillis >= duration) {
                        startSet(currentSet + 1)
                        events += SessionEvent.RestEnded(currentSet)
                    } else if (step == 0L) {
                        remaining = 0L
                    }
                }

                SessionPhase.FINISHED -> remaining = 0L
            }
        }
        return events
    }

    /** 사용자가 "다음 세트"를 눌렀을 때. 현재 세트를 완료로 보고 넘어간다. */
    fun skipToNextSet(): List<SessionEvent> {
        if (phase == SessionPhase.FINISHED) return emptyList()
        val events = mutableListOf<SessionEvent>()
        if (phase == SessionPhase.REST) {
            startSet(currentSet + 1)
            events += SessionEvent.RestEnded(currentSet)
        } else {
            completeCurrentSet(events)
        }
        return events
    }

    /** 휴식 중 "건너뛰기". */
    fun skipRest(): List<SessionEvent> {
        if (phase != SessionPhase.REST) return emptyList()
        val events = mutableListOf<SessionEvent>()
        startSet(currentSet + 1)
        events += SessionEvent.RestEnded(currentSet)
        return events
    }

    /** 사용자가 종료를 눌렀을 때. 남은 세트는 버리고 지금까지를 확정한다. */
    fun finish(): List<SessionEvent> {
        if (phase == SessionPhase.FINISHED) return emptyList()
        val events = mutableListOf<SessionEvent>()
        phase = SessionPhase.FINISHED
        events += SessionEvent.SessionFinished(completedSets)
        return events
    }

    private fun collectWorkEvents(events: MutableList<SessionEvent>) {
        if (config.moveType == MoveType.REPS) {
            val reached = (elapsedInSetMillis / config.repCycleMillis).toInt()
                .coerceAtMost(config.reps)
            while (repsInSet < reached) {
                repsInSet++
                events += SessionEvent.RepCounted(repsInSet, config.reps)
            }
            if (!halfwayAnnounced && config.reps >= 4 && repsInSet >= config.reps / 2) {
                halfwayAnnounced = true
                events += SessionEvent.HalfwayPoint
            }
            if (!lastTwoAnnounced && config.reps >= 3 && repsInSet >= config.reps - 2) {
                lastTwoAnnounced = true
                events += SessionEvent.LastTwo
            }
        } else {
            val remaining = remainingSecondsInSet
            while (nextTimeMilestone >= 10 && remaining <= nextTimeMilestone) {
                events += SessionEvent.TimeMilestone(nextTimeMilestone)
                nextTimeMilestone -= 10
            }
        }
    }

    private fun completeCurrentSet(events: MutableList<SessionEvent>) {
        completedSets++
        events += SessionEvent.SetCompleted(currentSet, config.sets)
        if (currentSet >= config.sets) {
            phase = SessionPhase.FINISHED
            events += SessionEvent.SessionFinished(completedSets)
        } else if (config.restSeconds <= 0) {
            startSet(currentSet + 1)
            events += SessionEvent.RestEnded(currentSet)
        } else {
            phase = SessionPhase.REST
            restElapsedMillis = 0L
            events += SessionEvent.RestStarted(config.restSeconds)
        }
    }

    private fun startSet(setIndex: Int) {
        currentSet = setIndex
        elapsedInSetMillis = 0L
        repsInSet = 0
        restElapsedMillis = 0L
        phase = SessionPhase.WORK
        resetSetAnnouncements()
    }

    private fun resetSetAnnouncements() {
        halfwayAnnounced = false
        lastTwoAnnounced = false
        nextTimeMilestone = if (config.moveType == MoveType.TIME) {
            ((config.seconds - 1) / 10) * 10
        } else {
            0
        }
    }
}

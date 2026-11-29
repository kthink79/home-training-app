package com.homet.trainer.session

import com.homet.trainer.data.MoveType
import com.homet.trainer.data.Routine
import com.homet.trainer.data.RoutineItem

/** 코스(루틴) 실행 단계. */
enum class CoursePhase { WORK, REST, FINISHED }

/** 코스의 한 항목(운동 1개) 실행 단위. */
data class CourseEntry(
    val item: RoutineItem,
    val config: SessionConfig
) {
    val exerciseId: String get() = item.exerciseId
    val exercise get() = item.exercise
}

/** 코스 엔진이 내보내는 사건. */
sealed interface CourseEvent {
    /** 운동(항목) 시작 — 세트 1 시작 시점. */
    data class ItemStarted(
        val itemIndex: Int,
        val totalItems: Int,
        val exerciseId: String,
        val sets: Int
    ) : CourseEvent

    /** 횟수형: 한 회 끝남. */
    data class RepCounted(val count: Int, val total: Int) : CourseEvent

    /** 시간형: 남은 시간이 10초 단위를 지날 때. */
    data class TimeMilestone(val remainingSeconds: Int) : CourseEvent

    /** 항목의 절반 지점(응원). */
    data class HalfwayPoint(val itemIndex: Int) : CourseEvent

    data class SetCompleted(val itemIndex: Int, val set: Int, val sets: Int) : CourseEvent

    /**
     * 휴식 시작.
     * @param isNewExercise 다음 휴식이 끝나면 다른 운동으로 넘어가는지(전환 안내용)
     */
    data class RestStarted(
        val seconds: Int,
        val nextItemIndex: Int,
        val nextExerciseId: String,
        val isNewExercise: Boolean
    ) : CourseEvent

    data class RestEnded(val itemIndex: Int, val set: Int) : CourseEvent

    data class CourseFinished(val completedSets: List<Int>) : CourseEvent
}

/**
 * 루틴(코스) 순차 실행 상태 머신.
 *
 * `운동 A 1세트 → 휴식 → A 2세트 → … → A 마지막 세트 → (전환 휴식) → 운동 B 1세트 → …`
 * 휴식은 항목의 `restSeconds`를 쓰고, 운동이 바뀌는 전환 휴식은 최소 20초를 보장한다.
 * Android에 의존하지 않아 단위 테스트에서 시간을 마음대로 밀 수 있다.
 */
class CourseEngine(val routine: Routine) {

    val entries: List<CourseEntry> = routine.items.mapNotNull { item ->
        item.exercise?.let { CourseEntry(item, item.toConfig()) }
    }

    var phase: CoursePhase = if (entries.isEmpty()) CoursePhase.FINISHED else CoursePhase.WORK
        private set

    /** 현재 항목 인덱스(0부터). */
    var itemIndex: Int = 0
        private set

    /** 현재 세트(1부터). */
    var setIndex: Int = 1
        private set

    var elapsedInSetMillis: Long = 0L
        private set

    var paused: Boolean = false
        private set

    /** 완료한 세트 수(항목별). */
    private val completed = MutableList(entries.size) { 0 }

    /** 지금까지 흐른 전체 시간(휴식 포함, 일시정지 제외). */
    var totalElapsedMillis: Long = 0L
        private set

    var repsInSet: Int = 0
        private set

    private var restElapsedMillis: Long = 0L
    private var nextItemIndex: Int = 0
    private var nextSet: Int = 1

    private var halfwayAnnounced = false
    private var lastTwoAnnounced = false
    private var nextTimeMilestone: Int = 0

    init {
        resetSetAnnouncements()
    }

    val isFinished: Boolean get() = phase == CoursePhase.FINISHED

    val totalItems: Int get() = entries.size

    val totalSets: Int get() = entries.sumOf { it.config.sets }

    val currentEntry: CourseEntry? get() = entries.getOrNull(itemIndex)

    val currentConfig: SessionConfig? get() = currentEntry?.config

    val currentItem: RoutineItem? get() = currentEntry?.item

    val currentExercise get() = currentEntry?.exercise

    val setsInCurrentItem: Int get() = currentConfig?.sets ?: 0

    val isResting: Boolean get() = phase == CoursePhase.REST

    /** 휴식 후 이어갈 항목의 운동 이름(휴식 화면 안내). */
    val nextExerciseName: String
        get() = entries.getOrNull(nextItemIndex)?.exercise?.name ?: ""

    val isTransitionRest: Boolean
        get() = phase == CoursePhase.REST && nextItemIndex != itemIndex

    /** 휴식 후 시작할 세트 번호. */
    val upcomingSet: Int get() = nextSet

    /** 휴식 후 시작할 항목 인덱스. */
    val upcomingItemIndex: Int get() = nextItemIndex

    val remainingRestSeconds: Int
        get() {
            if (phase != CoursePhase.REST) return 0
            val total = restDurationMillis()
            val left = total - restElapsedMillis
            return if (left <= 0) 0 else ((left + 999) / 1000).toInt()
        }

    val remainingSecondsInSet: Int
        get() {
            val config = currentConfig ?: return 0
            if (config.moveType != MoveType.TIME) return 0
            val left = config.setDurationMillis - elapsedInSetMillis
            return if (left <= 0) 0 else ((left + 999) / 1000).toInt()
        }

    /** 현재 세트 안 진행률 0~1. */
    val setProgress: Float
        get() {
            val config = currentConfig ?: return 0f
            return when (phase) {
                CoursePhase.WORK -> (elapsedInSetMillis.toFloat() / config.setDurationMillis).coerceIn(0f, 1f)
                CoursePhase.REST -> 1f
                CoursePhase.FINISHED -> 1f
            }
        }

    /** 코스 전체 진행률 0~1. */
    val totalProgress: Float
        get() {
            if (totalSets <= 0) return 0f
            val done = completed.sum().toFloat() +
                if (phase == CoursePhase.WORK && currentConfig != null) setProgress else 0f
            return (done / totalSets).coerceIn(0f, 1f)
        }

    /** 모션 가이드 위상 0~1(한 회 동작). */
    val cycleFraction: Float
        get() {
            val config = currentConfig ?: return 0f
            val cycle = config.repCycleMillis
            if (cycle <= 0) return 0f
            return ((elapsedInSetMillis % cycle).toFloat() / cycle).coerceIn(0f, 1f)
        }

    /** 항목별 완료 세트 수(현재 상태 스냅샷). */
    fun completedSetsByItem(): List<Int> = completed.toList()

    val completedSetsTotal: Int get() = completed.sum()

    fun pause() { paused = true }

    fun resume() { paused = false }

    fun togglePause() { paused = !paused }

    /** 이어하기용으로 지금 상태를 그대로 담는다. */
    fun snapshot(): CourseSnapshot = CourseSnapshot(
        phase = phase.name,
        itemIndex = itemIndex,
        setIndex = setIndex,
        elapsedInSetMillis = elapsedInSetMillis,
        repsInSet = repsInSet,
        completedSetsByItem = completed.toList(),
        restElapsedMillis = restElapsedMillis,
        totalElapsedMillis = totalElapsedMillis,
        nextItemIndex = nextItemIndex,
        nextSet = nextSet
    )

    /**
     * 저장해 둔 상태로 되돌린다.
     * 값은 항목·세트 범위로 다듬고, 사용자가 직접 시작할 수 있도록 일시정지 상태로 둔다.
     */
    fun restoreFrom(snapshot: CourseSnapshot) {
        if (entries.isEmpty()) {
            phase = CoursePhase.FINISHED
            return
        }
        var restoredPhase = runCatching { CoursePhase.valueOf(snapshot.phase) }.getOrDefault(CoursePhase.WORK)
        itemIndex = snapshot.itemIndex.coerceIn(0, entries.size - 1)
        val config = currentConfig ?: entries[itemIndex].config
        setIndex = snapshot.setIndex.coerceIn(1, config.sets)
        repsInSet = snapshot.repsInSet.coerceIn(0, config.reps)
        elapsedInSetMillis = snapshot.elapsedInSetMillis.coerceIn(0L, config.setDurationMillis)
        restElapsedMillis = snapshot.restElapsedMillis.coerceAtLeast(0L)
        totalElapsedMillis = snapshot.totalElapsedMillis.coerceAtLeast(0L)
        snapshot.completedSetsByItem.forEachIndexed { index, value ->
            if (index < completed.size) completed[index] = value.coerceIn(0, entries[index].config.sets)
        }
        nextItemIndex = snapshot.nextItemIndex.coerceIn(0, entries.size - 1)
        nextSet = snapshot.nextSet.coerceIn(1, entries[nextItemIndex].config.sets)
        if (restoredPhase == CoursePhase.REST && config.restSeconds <= 0 && nextItemIndex == itemIndex) {
            restoredPhase = CoursePhase.WORK
        }
        if (restoredPhase == CoursePhase.FINISHED && completed.sum() < totalSets) {
            restoredPhase = CoursePhase.WORK
        }
        phase = restoredPhase
        resetSetAnnouncements()
        syncAnnouncements()
        paused = true
    }

    /** 복원한 지점 이후에 다시 안내하지 않도록 이미 지난 안내 표시를 맞춘다. */
    private fun syncAnnouncements() {
        val config = currentConfig
        halfwayAnnounced = config?.moveType == MoveType.REPS && repsInSet >= (config?.reps ?: 0) / 2
        lastTwoAnnounced = config?.moveType == MoveType.REPS && repsInSet >= (config?.reps ?: 0) - 2
        if (config?.moveType == MoveType.TIME) {
            val remaining = remainingSecondsInSet
            nextTimeMilestone = if (remaining <= 0) 0 else ((remaining - 1) / 10) * 10
        }
    }

    fun advance(deltaMillis: Long): List<CourseEvent> {
        if (paused || phase == CoursePhase.FINISHED || deltaMillis <= 0L) return emptyList()
        val events = mutableListOf<CourseEvent>()
        var remaining = deltaMillis
        var guard = 0
        while (remaining > 0L && phase != CoursePhase.FINISHED && guard++ < 4_000) {
            when (phase) {
                CoursePhase.WORK -> {
                    val config = currentConfig ?: run { finishAll(events); return events }
                    val left = (config.setDurationMillis - elapsedInSetMillis).coerceAtLeast(0L)
                    val step = minOf(remaining, left)
                    elapsedInSetMillis += step
                    totalElapsedMillis += step
                    remaining -= step
                    collectWorkEvents(events, config)
                    if (elapsedInSetMillis >= config.setDurationMillis) {
                        completeCurrentSet(events)
                    } else if (step == 0L) {
                        remaining = 0L
                    }
                }

                CoursePhase.REST -> {
                    val duration = restDurationMillis()
                    val left = (duration - restElapsedMillis).coerceAtLeast(0L)
                    val step = minOf(remaining, left)
                    restElapsedMillis += step
                    totalElapsedMillis += step
                    remaining -= step
                    if (restElapsedMillis >= duration) {
                        startSet(nextItemIndex, nextSet, events, announceItem = nextItemIndex != itemIndex)
                    } else if (step == 0L) {
                        remaining = 0L
                    }
                }

                CoursePhase.FINISHED -> remaining = 0L
            }
        }
        return events
    }

    /** 사용자가 '다음'을 눌렀을 때. 현재 세트를 완료로 보고 넘어간다. */
    fun skipToNextSet(): List<CourseEvent> {
        if (phase == CoursePhase.FINISHED) return emptyList()
        val events = mutableListOf<CourseEvent>()
        if (phase == CoursePhase.REST) {
            startSet(nextItemIndex, nextSet, events, announceItem = nextItemIndex != itemIndex)
        } else {
            completeCurrentSet(events)
        }
        return events
    }

    /** 휴식 건너뛰기. */
    fun skipRest(): List<CourseEvent> {
        if (phase != CoursePhase.REST) return emptyList()
        val events = mutableListOf<CourseEvent>()
        startSet(nextItemIndex, nextSet, events, announceItem = nextItemIndex != itemIndex)
        return events
    }

    /** 종료. 지금까지 완료한 세트를 확정한다. */
    fun finish(): List<CourseEvent> {
        val events = mutableListOf<CourseEvent>()
        finishAll(events)
        return events
    }

    private fun restDurationMillis(): Long = restSecondsForTransition() * 1000L

    private fun restSecondsForTransition(): Int {
        val config = currentConfig
        val base = config?.restSeconds ?: 0
        return if (nextItemIndex != itemIndex) maxOf(base, MIN_TRANSITION_SECONDS) else base
    }

    private fun collectWorkEvents(events: MutableList<CourseEvent>, config: SessionConfig) {
        if (config.moveType == MoveType.REPS) {
            val reached = (elapsedInSetMillis / config.repCycleMillis).toInt()
                .coerceAtMost(config.reps)
            while (repsInSet < reached) {
                repsInSet++
                events += CourseEvent.RepCounted(repsInSet, config.reps)
            }
            if (!halfwayAnnounced && config.reps >= 4 && repsInSet >= config.reps / 2) {
                halfwayAnnounced = true
                events += CourseEvent.HalfwayPoint(itemIndex)
            }
            if (!lastTwoAnnounced && config.reps >= 3 && repsInSet >= config.reps - 2) {
                lastTwoAnnounced = true
            }
        } else {
            val left = remainingSecondsInSet
            while (nextTimeMilestone >= 10 && left <= nextTimeMilestone) {
                events += CourseEvent.TimeMilestone(nextTimeMilestone)
                nextTimeMilestone -= 10
            }
        }
    }

    private fun completeCurrentSet(events: MutableList<CourseEvent>) {
        val config = currentConfig ?: return
        completed[itemIndex] = (completed[itemIndex] + 1).coerceAtMost(config.sets)
        events += CourseEvent.SetCompleted(itemIndex, setIndex, config.sets)

        val lastSetOfItem = setIndex >= config.sets
        val nextIndex = if (lastSetOfItem) itemIndex + 1 else itemIndex
        if (nextIndex >= entries.size) {
            finishAll(events)
            return
        }
        val nextSetNumber = if (lastSetOfItem) 1 else setIndex + 1
        nextItemIndex = nextIndex
        nextSet = nextSetNumber
        val restSeconds = if (nextIndex != itemIndex) {
            maxOf(config.restSeconds, MIN_TRANSITION_SECONDS)
        } else {
            config.restSeconds
        }
        if (restSeconds <= 0) {
            startSet(nextIndex, nextSetNumber, events, announceItem = nextIndex != itemIndex)
        } else {
            phase = CoursePhase.REST
            restElapsedMillis = 0L
            events += CourseEvent.RestStarted(
                seconds = restSeconds,
                nextItemIndex = nextIndex,
                nextExerciseId = entries[nextIndex].exerciseId,
                isNewExercise = nextIndex != itemIndex
            )
        }
    }

    private fun startSet(
        newItemIndex: Int,
        newSet: Int,
        events: MutableList<CourseEvent>,
        announceItem: Boolean
    ) {
        itemIndex = newItemIndex
        setIndex = newSet
        elapsedInSetMillis = 0L
        repsInSet = 0
        restElapsedMillis = 0L
        nextItemIndex = newItemIndex
        nextSet = newSet
        phase = CoursePhase.WORK
        resetSetAnnouncements()
        if (announceItem || (newItemIndex == 0 && newSet == 1 && events.isEmpty())) {
            events += CourseEvent.ItemStarted(
                itemIndex = itemIndex,
                totalItems = entries.size,
                exerciseId = entries[itemIndex].exerciseId,
                sets = entries[itemIndex].config.sets
            )
        }
        events += CourseEvent.RestEnded(itemIndex, newSet)
    }

    private fun finishAll(events: MutableList<CourseEvent>) {
        val alreadyFinished = phase == CoursePhase.FINISHED
        phase = CoursePhase.FINISHED
        if (!alreadyFinished) events += CourseEvent.CourseFinished(completed.toList())
    }

    private fun resetSetAnnouncements() {
        halfwayAnnounced = false
        lastTwoAnnounced = false
        val config = currentConfig
        nextTimeMilestone = if (config != null && config.moveType == MoveType.TIME) {
            ((config.seconds - 1) / 10) * 10
        } else {
            0
        }
    }

    companion object {
        /** 운동이 바뀌는 전환 휴식 최소 시간(초). */
        const val MIN_TRANSITION_SECONDS = 20
    }
}

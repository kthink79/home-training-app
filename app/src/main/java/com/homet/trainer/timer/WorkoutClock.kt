package com.homet.trainer.timer

/**
 * 벽시계(`SystemClock.elapsedRealtime`) 기준 경과 계산기.
 *
 * 프레임 콜백(`withFrameNanos`)은 화면이 꺼지거나 다른 앱으로 가면 오지 않고,
 * 프레임이 밀리면 실제 시간보다 느리게 흐른다. 그래서 타이머는 매 틱마다
 * 실제 시계의 차이를 그대로 더한다.
 *
 * - 화면 꺼짐·앱 전환: 포그라운드 서비스가 프로세스를 살려 두므로 틱이 계속 온다.
 * - 프로세스가 잠깐 얼었을 때(긴 공백): 한 번에 운동이 끝나 버리지 않도록
 *   [maxGapMillis]까지만 진행하고 `starved` 로 알린다.
 */
class WorkoutClock(private val maxGapMillis: Long = DEFAULT_MAX_GAP_MILLIS) {

    private var lastMarkMillis: Long = NOT_STARTED
    private var started: Boolean = false

    /** 기준 시각을 지금으로 맞춘다(일시정지 해제·시작 직후). */
    fun mark(nowMillis: Long) {
        lastMarkMillis = nowMillis
        started = true
    }

    fun reset() {
        lastMarkMillis = NOT_STARTED
        started = false
    }

    /**
     * @param running 일시정지·준비 카운트다운 중이면 false(경과를 더하지 않고 기준만 옮긴다)
     */
    fun tick(nowMillis: Long, running: Boolean): ClockTick {
        if (!started) {
            mark(nowMillis)
            return ClockTick(0L, false)
        }
        val raw = nowMillis - lastMarkMillis
        lastMarkMillis = nowMillis
        if (!running) return ClockTick(0L, false)
        if (raw <= 0L) return ClockTick(0L, false)
        if (raw > maxGapMillis) return ClockTick(maxGapMillis, true)
        return ClockTick(raw, false)
    }

    companion object {
        const val DEFAULT_MAX_GAP_MILLIS = 3_000L
        private const val NOT_STARTED = Long.MIN_VALUE
    }
}

/** 한 틱의 결과. `starved` 는 실제 시계와 큰 간격이 있었다는 뜻이다. */
data class ClockTick(val deltaMillis: Long, val starved: Boolean)

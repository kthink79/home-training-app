package com.homet.trainer.audio

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * 박자·호흡 신호음(메트로놈).
 *
 * - 횟수형: 한 회 끝날 때마다 짧은 비프
 * - 시간형: 1초마다 비프, 10초 단위는 조금 긴 소리
 *
 * ToneGenerator는 기기·무음 모드에 따라 실패할 수 있으므로 모든 호출을 예외 처리한다.
 * (소리가 나지 않아도 운동 진행에는 영향이 없다.)
 */
class Metronome {

    private var tone: ToneGenerator? = null

    @Synchronized
    private fun generator(): ToneGenerator? {
        tone?.let { return it }
        return runCatching {
            ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME).also { tone = it }
        }.getOrNull()
    }

    /** 짧은 비프. [emphasis]면 조금 길고 높은 소리(구간 전환 안내). */
    fun beep(emphasis: Boolean = false) {
        val generator = generator() ?: return
        runCatching {
            generator.startTone(
                if (emphasis) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP,
                if (emphasis) 90 else 45
            )
        }
    }

    @Synchronized
    fun release() {
        runCatching { tone?.release() }
        tone = null
    }

    companion object {
        private const val VOLUME = 55
    }
}

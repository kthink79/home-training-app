package com.homet.trainer.data

import android.content.Context

/**
 * 트레이닝 기본 설정(SharedPreferences).
 * - 시작 전 준비 카운트다운: 끄기 / 3초 / 5초(기본) / 10초
 * - 박자·호흡 신호음(메트로놈) 기본 켜짐 여부
 * - 칼로리 추정에 쓰는 체중
 */
class TrainingSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 0(끄기) 또는 3·5·10초. */
    var prepCountdownSeconds: Int
        get() = prefs.getInt(KEY_COUNTDOWN, DEFAULT_COUNTDOWN).let { if (it in COUNTDOWN_OPTIONS) it else DEFAULT_COUNTDOWN }
        set(value) {
            val safe = if (value in COUNTDOWN_OPTIONS) value else DEFAULT_COUNTDOWN
            prefs.edit().putInt(KEY_COUNTDOWN, safe).apply()
        }

    /** 새 트레이닝을 시작할 때 메트로놈을 켜 둘지. */
    var metronomeEnabled: Boolean
        get() = prefs.getBoolean(KEY_METRONOME, false)
        set(value) {
            prefs.edit().putBoolean(KEY_METRONOME, value).apply()
        }

    /** 칼로리 추정용 체중(kg). */
    var bodyWeightKg: Int
        get() = prefs.getInt(KEY_WEIGHT, DEFAULT_WEIGHT).coerceIn(MIN_WEIGHT, MAX_WEIGHT)
        set(value) {
            prefs.edit().putInt(KEY_WEIGHT, value.coerceIn(MIN_WEIGHT, MAX_WEIGHT)).apply()
        }

    companion object {
        private const val PREFS_NAME = "training_settings"
        private const val KEY_COUNTDOWN = "prep_countdown"
        private const val KEY_METRONOME = "metronome"
        private const val KEY_WEIGHT = "body_weight"

        const val DEFAULT_COUNTDOWN = 5
        const val DEFAULT_WEIGHT = 65
        const val MIN_WEIGHT = 35
        const val MAX_WEIGHT = 150

        val COUNTDOWN_OPTIONS: List<Int> = listOf(0, 3, 5, 10)

        fun countdownLabel(seconds: Int): String = if (seconds <= 0) "끄기" else "${seconds}초"
    }
}

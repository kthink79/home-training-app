package com.homet.trainer.audio

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Android 한국어 TTS로 횟수와 응원 멘트를 읽어 준다.
 * - 카운트는 바로바로 들리도록 기존 발화를 끊고(flush) 읽는다.
 * - 응원 멘트는 큐에 쌓아 자연스럽게 이어 읽는다.
 * - 음소거 상태에서도 문구 생성은 그대로 하고 소리만 내지 않는다.
 */
class VoiceCoach(context: Context) {

    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = null
    private var initialized = false
    private val pending = ArrayDeque<Pair<String, Boolean>>()

    @Volatile
    var muted: Boolean = false

    fun init() {
        if (engine != null) return
        val tts = TextToSpeech(appContext) { status ->
            initialized = status == TextToSpeech.SUCCESS
            if (initialized) {
                val result = engine?.setLanguage(Locale.KOREAN)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale.getDefault())
                }
                engine?.setSpeechRate(1.02f)
                engine?.setPitch(1.03f)
                engine?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                while (pending.isNotEmpty()) {
                    val (text, flush) = pending.removeFirst()
                    speakNow(text, flush)
                }
            }
        }
        engine = tts
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) = Unit
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = Unit
        })
    }

    fun speak(text: String, flush: Boolean = false) {
        if (text.isBlank()) return
        if (muted) return
        if (!initialized) {
            pending.addLast(text to flush)
            if (pending.size > 8) pending.removeFirst()
            return
        }
        speakNow(text, flush)
    }

    private fun speakNow(text: String, flush: Boolean) {
        val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        engine?.speak(text, mode, null, "homet-${System.nanoTime()}")
    }

    fun stop() {
        engine?.stop()
    }

    fun release() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        initialized = false
    }

    companion object {
        private val NATIVE_ONES = listOf(
            "하나", "둘", "셋", "넷", "다섯", "여섯", "일곱", "여덟", "아홉", "열"
        )

        /** 1~99를 한국어 고유수사로 읽는다(1~10은 고유수사, 그 이상은 자연스러운 조합). */
        fun koreanCount(n: Int): String {
            if (n <= 0) return "영"
            if (n <= 10) return NATIVE_ONES[n - 1]
            val tens = n / 10
            val ones = n % 10
            val tensWord = when (tens) {
                1 -> "열"
                2 -> "스물"
                3 -> "서른"
                4 -> "마흔"
                5 -> "쉰"
                6 -> "예순"
                7 -> "일흔"
                8 -> "여든"
                else -> "아흔"
            }
            return if (ones == 0) tensWord else tensWord + NATIVE_ONES[ones - 1]
        }
    }
}

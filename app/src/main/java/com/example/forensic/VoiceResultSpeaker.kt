package com.example.forensic

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.core.NetworkMonitor
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * High-clarity multilingual Text-to-Speech speaker.
 * Supports English, Swahili, French, Spanish, Arabic, Hindi, Chinese, Portuguese,
 * Hausa, Amharic, Sheng, Simple English, and ANY other language installed on the device.
 *
 * Uses USAGE_MEDIA / CONTENT_TYPE_SPEECH at full clear volume (1.0f), picks the
 * highest-quality voice available for the requested or device locale, and queues
 * speech cleanly if invoked while TTS is finishing initialization.
 */
class VoiceResultSpeaker(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeak: Pair<String, AppLanguage>? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                val engine = tts
                engine?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                engine?.setPitch(1.0f)
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })
                pendingSpeak?.let { (queuedText, queuedLang) ->
                    pendingSpeak = null
                    speakInternal(engine, queuedText, queuedLang)
                }
            } else {
                Log.w("VoiceSpeaker", "TTS init failed with status=$status")
            }
        }
    }

    fun speak(text: String, language: AppLanguage) {
        val cleanText = cleanSpeechText(text)
        if (cleanText.isBlank()) return
        val engine = tts ?: return
        if (!isReady) {
            pendingSpeak = cleanText to language
            Log.i("VoiceSpeaker", "TTS warming up; queued speech for ${language.code}")
            return
        }
        speakInternal(engine, cleanText, language)
    }

    private fun speakInternal(engine: TextToSpeech?, text: String, language: AppLanguage) {
        if (engine == null) return

        val targetLocale = language.resolvedTtsLocale()
        val chosenLocale = resolveBestSupportedLocale(engine, targetLocale, language)
        engine.setLanguage(chosenLocale)

        pickHighestQualityVoice(engine, chosenLocale)?.let { bestVoice ->
            runCatching { engine.voice = bestVoice }
        }

        // Slightly measured pacing so every word is crisp and easy to understand in every language
        val speechRate = when (language) {
            AppLanguage.SIMPLE -> 0.86f
            AppLanguage.SW, AppLanguage.SHENG, AppLanguage.HA, AppLanguage.AM,
            AppLanguage.AR, AppLanguage.HI, AppLanguage.ZH -> 0.92f
            AppLanguage.EN, AppLanguage.FR, AppLanguage.ES, AppLanguage.PT, AppLanguage.OTHER -> 0.95f
        }
        engine.setSpeechRate(speechRate)
        engine.setPitch(1.0f)

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "charlyzon_verdict")
    }

    private fun resolveBestSupportedLocale(
        engine: TextToSpeech,
        targetLocale: Locale,
        language: AppLanguage
    ): Locale {
        // 1. Exact requested locale (e.g., sw-KE, fr-FR, es-ES, ar, hi-IN, zh-CN, or phone default)
        if (isLocaleUsable(engine, targetLocale)) {
            return targetLocale
        }

        // 2. Language-only fallback (e.g., sw, fr, es, ar, hi, zh, pt)
        val langOnly = Locale(targetLocale.language)
        if (isLocaleUsable(engine, langOnly)) {
            return langOnly
        }

        // 3. Any installed voice matching the same language tag
        val installedMatch = runCatching {
            engine.voices?.firstOrNull {
                it.locale.language.equals(targetLocale.language, ignoreCase = true)
            }?.locale
        }.getOrNull()
        if (installedMatch != null && isLocaleUsable(engine, installedMatch)) {
            return installedMatch
        }

        // 4. For Sheng fall back to Swahili; otherwise try the user's phone locale
        if (language == AppLanguage.SHENG) {
            val sw = Locale("sw")
            if (isLocaleUsable(engine, sw)) return sw
        }
        val deviceLocale = Locale.getDefault()
        if (isLocaleUsable(engine, deviceLocale)) {
            return deviceLocale
        }

        // 5. Ultimate clear fallback
        return Locale.US
    }

    private fun isLocaleUsable(engine: TextToSpeech, locale: Locale): Boolean {
        val status = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        return status >= TextToSpeech.LANG_AVAILABLE
    }

    private fun pickHighestQualityVoice(engine: TextToSpeech, locale: Locale): Voice? {
        val online = runCatching { NetworkMonitor.isOnline(appContext) }.getOrDefault(false)
        val candidates = runCatching {
            engine.voices?.filter { voice ->
                voice.locale.language.equals(locale.language, ignoreCase = true) &&
                    voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
            }
        }.getOrNull().orEmpty()

        if (candidates.isEmpty()) return null

        return candidates.sortedWith(
            compareByDescending<Voice> { it.locale.country.equals(locale.country, ignoreCase = true) }
                .thenByDescending { online || !it.isNetworkConnectionRequired }
                .thenByDescending { it.quality }
                .thenBy { it.latency }
        ).firstOrNull()
    }

    private fun cleanSpeechText(raw: String): String {
        return raw
            .replace(Regex("[*_#`~]+"), "")
            .replace("•", ". ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun stop() {
        pendingSpeak = null
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        pendingSpeak = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        _isSpeaking.value = false
    }
}

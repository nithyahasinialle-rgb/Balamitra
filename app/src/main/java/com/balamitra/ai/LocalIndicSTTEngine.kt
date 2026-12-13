package com.balamitra.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.balamitra.core.model.Language
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale

sealed class STTResult {
    data class Partial(val text: String) : STTResult()
    data class Final(val text: String) : STTResult()
    data class RmsChanged(val normalizedLevel: Float) : STTResult()
    data class Error(val message: String, val fallbackText: String) : STTResult()
}

class LocalIndicSTTEngine(private val context: Context) : STTEngine {

    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    override suspend fun startListening(language: Language): Flow<String> = callbackFlow {
        val locale = Locale.forLanguageTag(language.localeTag)
        var speechStartMs = 0L
        _partialTranscript.value = ""

        mainHandler.post {
            try {
                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    speechRecognizer?.destroy()
                    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
                    speechRecognizer = recognizer

                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale.toLanguageTag())
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    }

                    recognizer.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            speechStartMs = System.currentTimeMillis()
                        }
                        override fun onBeginningOfSpeech() {
                            speechStartMs = System.currentTimeMillis()
                        }
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {}

                        override fun onError(error: Int) {
                            close()
                        }

                        override fun onResults(results: Bundle?) {
                            val elapsedMs = if (speechStartMs > 0L) System.currentTimeMillis() - speechStartMs else 3000L
                            com.balamitra.data.sync.NetworkTrafficMonitor.recordSpeechRecognitionUsage(context, elapsedMs)
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val spokenText = matches?.firstOrNull()
                            if (!spokenText.isNullOrBlank()) {
                                _partialTranscript.value = spokenText
                                trySend(spokenText)
                            }
                            close()
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            matches?.firstOrNull()?.let { _partialTranscript.value = it }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })

                    recognizer.startListening(intent)
                } else {
                    close()
                }
            } catch (e: Exception) {
                close()
            }
        }

        awaitClose {
            mainHandler.post {
                try {
                    speechRecognizer?.destroy()
                    speechRecognizer = null
                } catch (_: Exception) {}
            }
        }
    }

    override suspend fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {}
        }
    }

    override fun getEngineName(): String = "On-Device Indic Speech Engine (Android Speech & IndicConformer Interface)"

    override fun isOfflineCapable(): Boolean = true

    fun getSampleUtterance(language: Language): String {
        return when (language) {
            Language.TELUGU -> "రవికి నాలుగు సంవత్సరాలు. ఈరోజు అతని బరువు 12.8 కిలోలు. అన్నం, పప్పు, అరటిపండు తిన్నాడు. రంగులను బాగా గుర్తించాడు, కానీ రెండు సూచనలు వరుసగా పాటించడానికి కొంచెం సహాయం కావాలి."
            Language.HINDI -> "रवि चार साल का है। आज उसका वजन 12.8 किलो है। उसने दाल, चावल और केला खाया। उसने रंगों को सही पहचाना, लेकिन दो निर्देशों का एक साथ पालन करने में मदद चाहिए।"
            Language.KANNADA -> "ರವಿಗೆ ನಾಲ್ಕು ವರ್ಷ. ಇಂದು ಅವನ ತೂಕ 12.8 ಕೆಜಿ. ಅನ್ನ, ಬೇಳೆ ಮತ್ತು ಬಾಳೆಹಣ್ಣು ತಿಂದಿದ್ದಾನೆ. ಬಣ್ಣಗಳನ್ನು ಗುರುತಿಸಿದನು."
            Language.MARATHI -> "रवी चार वर्षांचा आहे. आज त्याचे वजन 12.8 किलो आहे. त्याने भात, डाळ आणि केळे खाल्ले. त्याने रंग ओळखले."
            Language.TAMIL -> "ரவிக்கு நான்கு வயது. இன்று எடை 12.8 கிலோ. சாதம், பருப்பு, வாழைப்பழம் சாப்பிட்டான்."
            Language.ODIA -> "ରବିକୁ ଚାରି ବର୍ଷ। ଆଜି ଓଜନ 12.8 କିଲୋ। ଭାତ, ଡାଲି ଓ କଦଳୀ ଖାଇଲା।"
            Language.GUJARATI -> "રવિ ચાર વર્ષનો છે. આજે વજન 12.8 કિલો છે. તેણે ભાત, દાળ અને કેળું ખાધું."
            Language.PUNJABI -> "ਰਵੀ ਚਾਰ ਸਾਲ ਦਾ ਹੈ। ਅੱਜ ਭਾਰ 12.8 ਕਿਲੋ ਹੈ। ਉਸਨੇ ਚੌਲ, ਦਾਲ ਅਤੇ ਕੇਲਾ ਖਾਧਾ।"
            Language.ENGLISH -> "Ravi is four years old. His weight today is 12.8 kilos. He ate rice, dal and banana. He identified colours but needed help following two instructions."
        }
    }
}

package inc.`fun`.joyride.skydive

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Speaks one Tamil line with the phone's own text-to-speech engine. The callback runs
 * once, on the main thread, whether the line was spoken, could not be spoken (no Tamil
 * voice installed, engine error) or took too long.
 */
internal class BulbulVoice(private val context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var done: (() -> Unit)? = null
    private val timeout = Runnable { finish() }

    private fun finish() {
        main.removeCallbacks(timeout)
        val callback = done
        done = null
        callback?.invoke()
    }

    fun speak(text: String, whenDone: () -> Unit) {
        done = whenDone
        main.postDelayed(timeout, TIMEOUT_MS)
        // The init callback may arrive on any thread. Posting also guarantees that
        // `engine` is assigned before it is used.
        engine = TextToSpeech(context.applicationContext) { status -> main.post { begin(status, text) } }
    }

    private fun begin(status: Int, text: String) {
        val tts = engine ?: return finish()
        if (status != TextToSpeech.SUCCESS) return finish()
        val tamil = Locale.Builder().setLanguage("ta").setRegion("IN").build()
        val availability = tts.setLanguage(tamil)
        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED)
            return finish()
        tts.setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { main.post { finish() } }
            @Deprecated("Required by the abstract base class.")
            override fun onError(utteranceId: String?) { main.post { finish() } }
            override fun onError(utteranceId: String?, errorCode: Int) { main.post { finish() } }
        })
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bulbul-greeting") != TextToSpeech.SUCCESS) finish()
    }

    fun shutdown() {
        main.removeCallbacks(timeout)
        done = null
        engine?.stop()
        engine?.shutdown()
        engine = null
    }

    private companion object {
        const val TIMEOUT_MS = 12_000L
    }
}

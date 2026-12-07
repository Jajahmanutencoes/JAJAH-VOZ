package br.com.jajahvoz

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var speech: TextToSpeech
    private lateinit var result: TextView
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speech = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        layout.addView(TextView(this).apply {
            text = "JAJAH VOZ"
            textSize = 30f
            gravity = Gravity.CENTER
        })

        result = TextView(this).apply {
            text = "Toque no botão e fale comigo."
            textSize = 18f
            setPadding(0, 36, 0, 36)
        }
        layout.addView(result)

        layout.addView(Button(this).apply {
            text = "🎙 FALAR COM JAJAH"
            setOnClickListener { startListening() }
        })

        setContentView(layout)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Compatibilidade Android")
    override fun onActivityResult(
        requestCode: Int, resultCode: Int, data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull()

            if (!spoken.isNullOrBlank()) {
                result.text = "Você falou:\n$spoken"
                if (ttsReady) speech.speak(
                    "Entendi. Você disse: $spoken",
                    TextToSpeech.QUEUE_FLUSH, null, "jajah"
                )
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val r = speech.setLanguage(Locale.forLanguageTag("pt-BR"))
            ttsReady = r >= TextToSpeech.LANG_AVAILABLE
        }
    }

    override fun onDestroy() {
        if (::speech.isInitialized) speech.shutdown()
        super.onDestroy()
    }
}

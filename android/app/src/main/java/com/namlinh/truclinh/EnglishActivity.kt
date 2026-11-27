package com.namlinh.truclinh

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Locale

class EnglishActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var grid: LinearLayout

    /** Category name to list of (emoji, English word). */
    private val categories = linkedMapOf(
        "Animals" to listOf(
            "🐱" to "Cat", "🐶" to "Dog", "🐟" to "Fish",
            "🐦" to "Bird", "🐮" to "Cow", "🦆" to "Duck"
        ),
        "Fruits" to listOf(
            "🍎" to "Apple", "🍌" to "Banana", "🍊" to "Orange",
            "🍇" to "Grapes", "🍉" to "Watermelon", "🍓" to "Strawberry"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#EAFBF4"))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(backButton { finish() })

        grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val scroll = ScrollView(this).apply { addView(grid) }

        root.addView(topBar)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        showCategory(intent.getStringExtra("category") ?: "Animals")
    }

    /** Shows the words of one category in rows of three. Tapping a tile says the word. */
    private fun showCategory(name: String) {
        grid.removeAllViews()
        categories[name].orEmpty().chunked(3).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            chunk.forEach { (emoji, word) ->
                val tile = wordTile(emoji, word, 36f, 26f) { speak(word) }
                tile.layoutParams = LinearLayout.LayoutParams(0, dp(110), 1f).apply {
                    setMargins(dp(6), dp(6), dp(6), dp(6))
                }
                row.addView(tile)
            }
            grid.addView(row)
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "english")
        } else {
            noVoiceToast("tiếng Anh")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = tts.setLanguage(Locale.US) >= TextToSpeech.LANG_AVAILABLE
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

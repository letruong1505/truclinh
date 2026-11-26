package com.namlinh.truclinh

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.LinearLayout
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
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(pill("←") { finish() })
        categories.keys.forEach { name ->
            topBar.addView(pill(name) { showCategory(name) })
        }

        grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(topBar)
        root.addView(grid, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        showCategory(categories.keys.first())
    }

    /** Shows the words of one category in rows of three. Tapping a tile says the word. */
    private fun showCategory(name: String) {
        grid.removeAllViews()
        categories[name].orEmpty().chunked(3).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            chunk.forEach { (emoji, word) ->
                val tile = tile("$emoji\n$word", "#FFFFFF", 40f) { speak(word) }
                tile.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                    setMargins(dp(8), dp(8), dp(8), dp(8))
                }
                row.addView(tile)
            }
            grid.addView(row, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "english")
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

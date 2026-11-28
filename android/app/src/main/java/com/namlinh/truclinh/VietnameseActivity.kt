package com.namlinh.truclinh

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Locale

/** Tiếng Việt topics. Tapping a tile says it aloud. Content lives in [Lessons]. */
class VietnameseActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var grid: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FDEFF4"))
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
        showCategory(intent.getStringExtra("category") ?: "Bảng chữ cái")
    }

    /** Alphabet uses six small tiles per row; the vocabulary lists use three larger ones. */
    private fun showCategory(name: String) {
        grid.removeAllViews()
        val items = Lessons.vietnamese[name].orEmpty()
        val isAlphabet = name == "Bảng chữ cái"
        val columns = if (isAlphabet) 6 else 3
        val tileHeight = if (isAlphabet) 90 else 110

        items.chunked(columns).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            chunk.forEach { item ->
                val tile = if (isAlphabet) {
                    wordTile(item.first, item.second, 24f, 18f) { speak(item.say) }
                } else {
                    wordTile(item.first, item.second, 36f, 26f) { speak(item.say) }
                }
                tile.layoutParams = LinearLayout.LayoutParams(0, dp(tileHeight), 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                row.addView(tile)
            }
            grid.addView(row)
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "vietnamese")
        } else {
            noVoiceToast("tiếng Việt")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.forLanguageTag("vi-VN"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

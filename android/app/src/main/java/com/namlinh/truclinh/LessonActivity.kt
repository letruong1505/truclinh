package com.namlinh.truclinh

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

/**
 * A topic screen shown as a 3x3 grid. Vietnamese or English, chosen by the "subject" extra,
 * and the topic by the "category" extra. Longer topics (the alphabet) turn into pages.
 */
class LessonActivity : Activity(), TextToSpeech.OnInitListener {

    companion object {
        private const val PAGE_SIZE = 9
    }

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private var isVietnamese = true

    private var pages: List<List<LessonItem>> = emptyList()
    private var pageIndex = 0

    private lateinit var grid: LinearLayout
    private lateinit var pageLabel: TextView
    private lateinit var prevButton: Button
    private lateinit var nextButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isVietnamese = intent.getStringExtra("subject") != "english"
        tts = TextToSpeech(this, this)

        val category = intent.getStringExtra("category").orEmpty()
        val source = if (isVietnamese) Lessons.vietnamese else Lessons.english
        pages = source[category].orEmpty().chunked(PAGE_SIZE)

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(backButton { finish() })
        topBar.addView(TextView(this).apply {
            text = category
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        prevButton = choiceButton("◀") { changePage(-1) }
        pageLabel = TextView(this).apply {
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
        }
        nextButton = choiceButton("▶") { changePage(1) }
        topBar.addView(prevButton)
        topBar.addView(pageLabel)
        topBar.addView(nextButton)

        grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(if (isVietnamese) "#FDEFF4" else "#EAFBF4"))
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        root.addView(topBar)
        root.addView(grid, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        render()
    }

    /** Draws the current page as three rows of three tiles. Empty slots stay blank. */
    private fun render() {
        grid.removeAllViews()
        val page = pages.getOrElse(pageIndex) { emptyList() }

        repeat(3) { row ->
            val rowView = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            repeat(3) { col ->
                val item = page.getOrNull(row * 3 + col)
                val cell: View = if (item == null) {
                    View(this)
                } else {
                    wordTile(item.first, item.second, 32f, 20f) { speak(item.say) }
                }
                cell.layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                ).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                rowView.addView(cell)
            }
            grid.addView(rowView, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        }

        // Page controls only appear when the topic has more than one page.
        val visibility = if (pages.size > 1) View.VISIBLE else View.GONE
        prevButton.visibility = visibility
        pageLabel.visibility = visibility
        nextButton.visibility = visibility
        prevButton.isEnabled = pageIndex > 0
        nextButton.isEnabled = pageIndex < pages.size - 1
        pageLabel.text = "${pageIndex + 1}/${pages.size}"
    }

    private fun changePage(delta: Int) {
        if (pages.isEmpty()) return
        pageIndex = (pageIndex + delta).coerceIn(0, pages.size - 1)
        render()
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lesson")
        } else {
            noVoiceToast(if (isVietnamese) "tiếng Việt" else "tiếng Anh")
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val locale = if (isVietnamese) Locale.forLanguageTag("vi-VN") else Locale.US
        val result = tts.setLanguage(locale)
        ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

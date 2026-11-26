package com.namlinh.truclinh

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import kotlin.random.Random

class MathActivity : Activity(), TextToSpeech.OnInitListener {

    private enum class Mode { COUNT, ADD }

    private lateinit var tts: TextToSpeech
    private var ttsReady = false

    private lateinit var prompt: TextView
    private lateinit var objectsBox: LinearLayout
    private lateinit var choicesRow: LinearLayout
    private lateinit var feedback: TextView

    private var mode = Mode.COUNT
    private var answer = 0
    private var locked = false

    private val viNumbers = arrayOf(
        "không", "một", "hai", "ba", "bốn", "năm",
        "sáu", "bảy", "tám", "chín", "mười"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#E8F7FF"))
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(pill("←") { finish() })
        topBar.addView(pill("Đếm số") { mode = Mode.COUNT; newRound() })
        topBar.addView(pill("Phép cộng") { mode = Mode.ADD; newRound() })

        prompt = TextView(this).apply {
            textSize = 36f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
            setPadding(0, dp(16), 0, dp(16))
        }

        objectsBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        feedback = TextView(this).apply {
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#118AB2"))
        }

        choicesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        root.addView(topBar)
        root.addView(prompt)
        root.addView(objectsBox, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(feedback)
        root.addView(choicesRow)

        setContentView(root)
        newRound()
    }

    private fun newRound() {
        locked = false
        feedback.text = ""
        objectsBox.removeAllViews()
        choicesRow.removeAllViews()

        val options: List<Int> = when (mode) {
            Mode.COUNT -> {
                answer = Random.nextInt(1, 11)
                prompt.text = "Đếm xem có mấy con cá?"
                drawObjects(List(answer) { "🐟" })
                makeOptions(answer)
            }
            Mode.ADD -> {
                val a = Random.nextInt(1, 4)
                val b = Random.nextInt(1, 6 - a)
                answer = a + b
                prompt.text = "$a + $b = ?"
                drawObjects(List(a + b) { "🍎" })
                makeOptions(answer)
            }
        }

        options.forEach { n ->
            choicesRow.addView(pill(n.toString()) { checkAnswer(n) })
        }
    }

    /** Lays out objects in rows of up to 5. Tapping one speaks its number. */
    private fun drawObjects(items: List<String>) {
        items.chunked(5).forEachIndexed { rowIndex, chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            chunk.forEachIndexed { i, emoji ->
                val index = rowIndex * 5 + i + 1
                val tile = tile(emoji, "#FFFFFF", 56f) {
                    speak(viNumbers.getOrElse(index) { index.toString() })
                }
                tile.layoutParams = LinearLayout.LayoutParams(dp(110), dp(110)).apply {
                    setMargins(dp(6), dp(6), dp(6), dp(6))
                }
                row.addView(tile)
            }
            objectsBox.addView(row)
        }
    }

    /** The correct answer plus two distinct wrong numbers, shuffled. */
    private fun makeOptions(correct: Int): List<Int> {
        val set = mutableSetOf(correct)
        while (set.size < 3) {
            set.add(Random.nextInt(1, 11))
        }
        return set.shuffled()
    }

    private fun checkAnswer(n: Int) {
        if (locked) return
        if (n == answer) {
            locked = true
            feedback.text = "Giỏi quá!"
            speak("Đúng rồi! ${viNumbers.getOrElse(n) { n.toString() }}")
            choicesRow.postDelayed({ newRound() }, 1800)
        } else {
            feedback.text = "Thử lại nhé!"
            speak("Thử lại nhé")
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "math")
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

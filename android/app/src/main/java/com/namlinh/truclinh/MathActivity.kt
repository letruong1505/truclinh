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

    private enum class Mode { COUNT, FRUIT, ADD, MATCH }

    private val fruits = listOf("🍎", "🍌", "🍊", "🍇", "🍓", "🍉")

    private lateinit var tts: TextToSpeech
    private var ttsReady = false

    private lateinit var prompt: TextView
    private lateinit var objectsBox: LinearLayout
    private lateinit var choicesRow: LinearLayout
    private lateinit var feedback: TextView

    private var mode = Mode.COUNT
    private var answer = 0
    private var locked = false

    // State for the MATCH ("nối số") mode
    private val groupViews = mutableListOf<TextView>()
    private val matchButtons = mutableMapOf<Int, Button>()
    private var matchCounts: List<Int> = emptyList()
    private val matchedGroups = mutableSetOf<Int>()
    private var selectedGroup: Int? = null

    private val viNumbers = arrayOf(
        "không", "một", "hai", "ba", "bốn", "năm",
        "sáu", "bảy", "tám", "chín", "mười"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        mode = when (intent.getStringExtra("mode")) {
            "fruit" -> Mode.FRUIT
            "add" -> Mode.ADD
            "match" -> Mode.MATCH
            else -> Mode.COUNT
        }

        // Landscape split: question and back button on the left, objects and answers on the right.
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#E8F7FF"))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }

        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        left.addView(backButton { finish() })

        prompt = TextView(this).apply {
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
            setPadding(0, dp(12), 0, dp(12))
        }
        feedback = TextView(this).apply {
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#118AB2"))
        }
        left.addView(prompt)
        left.addView(feedback)

        objectsBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        choicesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        right.addView(objectsBox, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        right.addView(choicesRow, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        root.addView(left, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        root.addView(right, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 2f))

        setContentView(root)
        newRound()
    }

    private fun newRound() {
        locked = false
        feedback.text = ""
        objectsBox.removeAllViews()
        choicesRow.removeAllViews()
        groupViews.clear()
        matchButtons.clear()
        matchedGroups.clear()
        selectedGroup = null

        when (mode) {
            Mode.COUNT -> {
                answer = Random.nextInt(1, 11)
                prompt.text = "Đếm xem có mấy con cá?"
                drawObjects(List(answer) { "🐟" })
                showNumberChoices(makeOptions(answer))
            }
            Mode.FRUIT -> {
                answer = Random.nextInt(1, 11)
                val fruit = fruits.random()
                prompt.text = "Đếm xem có mấy quả?"
                drawObjects(List(answer) { fruit })
                showNumberChoices(makeOptions(answer))
            }
            Mode.ADD -> {
                val a = Random.nextInt(1, 4)
                val b = Random.nextInt(1, 6 - a)
                answer = a + b
                prompt.text = "$a + $b = ?"
                drawObjects(List(answer) { "🍎" })
                showNumberChoices(makeOptions(answer))
            }
            Mode.MATCH -> startMatchRound()
        }
    }

    private fun showNumberChoices(options: List<Int>) {
        options.forEach { n ->
            choicesRow.addView(choiceButton(n.toString()) { checkAnswer(n) })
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
                val tile = tile(emoji, "#FFFFFF", 36f) {
                    speak(viNumbers.getOrElse(index) { index.toString() })
                }
                tile.layoutParams = LinearLayout.LayoutParams(dp(72), dp(72)).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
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
            feedback.text = "Trúc Linh ơi, giỏi quá!"
            speak("Trúc Linh ơi, đúng rồi! ${viNumbers.getOrElse(n) { n.toString() }}")
            choicesRow.postDelayed({ newRound() }, 1800)
        } else {
            feedback.text = "Trúc Linh ơi, thử lại con nhé!"
            speak("Trúc Linh ơi, thử lại con nhé")
        }
    }

    // ---- MATCH ("nối số"): tap a group, then tap the number that matches it ----

    private fun startMatchRound() {
        prompt.text = "Chạm nhóm, rồi chạm số đúng"
        val counts = (1..6).shuffled().take(3)
        matchCounts = counts
        val fruit = fruits.random()

        counts.forEachIndexed { index, count ->
            val group = TextView(this).apply {
                text = fruit.repeat(count)
                textSize = 36f
                gravity = Gravity.CENTER_VERTICAL
                background = roundedBg("#FFFFFF", 24)
                setPadding(dp(16), dp(4), dp(16), dp(4))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                ).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                setOnClickListener { onGroupTap(index) }
            }
            groupViews.add(group)
            objectsBox.addView(group)
        }

        counts.shuffled().forEach { n ->
            val button = choiceButton(n.toString()) { onNumberTap(n) }
            matchButtons[n] = button
            choicesRow.addView(button)
        }
    }

    private fun onGroupTap(index: Int) {
        if (locked || index in matchedGroups) return
        selectedGroup = index
        groupViews.forEachIndexed { i, view ->
            if (i !in matchedGroups) {
                view.background = roundedBg(if (i == index) "#FFD166" else "#FFFFFF", 24)
            }
        }
    }

    private fun onNumberTap(n: Int) {
        if (locked) return
        val index = selectedGroup
        if (index == null) {
            feedback.text = "Chạm nhóm trước nhé!"
            speak("Chạm nhóm trước nhé")
            return
        }
        if (matchCounts[index] == n) {
            matchedGroups.add(index)
            groupViews[index].background = roundedBg("#06D6A0", 24)
            matchButtons[n]?.apply {
                isEnabled = false
                alpha = 0.3f
            }
            selectedGroup = null
            feedback.text = "Trúc Linh ơi, đúng rồi!"
            speak("Trúc Linh ơi, đúng rồi! ${viNumbers.getOrElse(n) { n.toString() }}")

            if (matchedGroups.size == matchCounts.size) {
                locked = true
                feedback.text = "Trúc Linh ơi, giỏi quá!"
                choicesRow.postDelayed({ newRound() }, 1800)
            }
        } else {
            feedback.text = "Trúc Linh ơi, thử lại con nhé!"
            speak("Trúc Linh ơi, thử lại con nhé")
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "math")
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

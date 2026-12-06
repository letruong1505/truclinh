package com.namlinh.truclinh

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import kotlin.random.Random

class MathActivity : Activity(), TextToSpeech.OnInitListener {

    private enum class Mode { COUNT, FRUIT, MATCH }

    // Number of rows in the matching game. Each row is one group and one number.
    private val MATCH_ROWS = 5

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

    private val viNumbers = arrayOf(
        "không", "một", "hai", "ba", "bốn", "năm",
        "sáu", "bảy", "tám", "chín", "mười"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        mode = when (intent.getStringExtra("mode")) {
            "fruit" -> Mode.FRUIT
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

    // ---- MATCH ("nối số"): drag from a group of fruit to the number that matches it ----

    private fun startMatchRound() {
        prompt.text = "Kéo từ nhóm sang số đúng nhé"
        val counts = (1..6).shuffled().take(MATCH_ROWS)
        val board = MatchBoard(this, counts, fruits.random())
        objectsBox.addView(board, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT
        ))
    }

    /**
     * Left: groups of fruit. Right: numbers. Drag from a group to a number to connect them.
     * A right connection leaves a green line; a wrong one is refused.
     */
    private inner class MatchBoard(
        context: Context,
        private val counts: List<Int>,
        fruit: String
    ) : FrameLayout(context) {

        private val leftCol = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        private val rightCol = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        private val groupViews = mutableListOf<LinearLayout>()
        private val numberViews = mutableMapOf<Int, TextView>()
        private val connected = mutableSetOf<Int>()           // group indexes already joined
        private val connectedNumbers = mutableSetOf<Int>()    // numbers already used
        private val lines = mutableListOf<Pair<Int, Int>>()   // (group index, number) joined
        private var dragGroup: Int? = null
        private var dragX = 0f
        private var dragY = 0f

        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(8).toFloat()
            strokeCap = Paint.Cap.ROUND
        }

        init {
            counts.forEachIndexed { index, count ->
                val card = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(16), 0, dp(16), 0)
                    background = roundedBg("#FFFFFF", 24)
                    addView(TextView(context).apply {
                        text = fruit.repeat(count)
                        textSize = 20f
                    })
                    layoutParams = LinearLayout.LayoutParams(dp(300), dp(54)).apply {
                        bottomMargin = dp(4)
                    }
                }
                groupViews.add(card)
                leftCol.addView(card)
            }

            // Numbers appear in a shuffled order, so they never line up with the groups.
            counts.shuffled().forEach { n ->
                val circle = TextView(context).apply {
                    text = n.toString()
                    textSize = 24f
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor("#2B2D42"))
                    background = circleBg("#FFFFFF", "#118AB2")
                    layoutParams = LinearLayout.LayoutParams(dp(56), dp(56)).apply {
                        bottomMargin = dp(4)
                    }
                }
                numberViews[n] = circle
                rightCol.addView(circle)
            }

            addView(leftCol, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.START or Gravity.CENTER_VERTICAL
            ).apply { marginStart = dp(8) })
            addView(rightCol, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.END or Gravity.CENTER_VERTICAL
            ).apply { marginEnd = dp(40) })
        }

        /** Position of a view's top-left corner inside this board. */
        private fun originOf(v: View): Pair<Float, Float> {
            var x = 0f
            var y = 0f
            var cur: View = v
            while (cur !== this) {
                x += cur.left
                y += cur.top
                cur = cur.parent as View
            }
            return x to y
        }

        private fun hit(v: View, x: Float, y: Float, pad: Float): Boolean {
            val (ox, oy) = originOf(v)
            return x >= ox - pad && x <= ox + v.width + pad &&
                y >= oy - pad && y <= oy + v.height + pad
        }

        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (locked) return true
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val index = groupViews.indexOfFirst { hit(it, e.x, e.y, 0f) }
                    if (index < 0 || index in connected) return false
                    dragGroup = index
                    dragX = e.x
                    dragY = e.y
                    invalidate()
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (dragGroup != null) {
                        dragX = e.x
                        dragY = e.y
                        invalidate()
                    }
                }
                MotionEvent.ACTION_UP -> {
                    val group = dragGroup
                    dragGroup = null
                    if (group != null) {
                        val target = numberViews.entries.firstOrNull { hit(it.value, e.x, e.y, dp(20).toFloat()) }
                        if (target != null) tryConnect(group, target.key)
                    }
                    invalidate()
                    return true
                }
                MotionEvent.ACTION_CANCEL -> {
                    dragGroup = null
                    invalidate()
                }
            }
            return true
        }

        private fun tryConnect(group: Int, number: Int) {
            if (number in connectedNumbers) return
            if (counts[group] == number) {
                connected.add(group)
                connectedNumbers.add(number)
                lines.add(group to number)
                groupViews[group].background = roundedBg("#06D6A0", 24)
                numberViews[number]?.background = circleBg("#06D6A0", "#06D6A0")
                numberViews[number]?.setTextColor(Color.WHITE)
                feedback.text = "Trúc Linh ơi, đúng rồi!"
                speak("Trúc Linh ơi, đúng rồi! ${viNumbers.getOrElse(number) { number.toString() }}")

                if (connected.size == counts.size) {
                    locked = true
                    feedback.text = "Trúc Linh ơi, giỏi quá!"
                    feedback.postDelayed({ newRound() }, 1800)
                }
            } else {
                feedback.text = "Trúc Linh ơi, thử lại con nhé!"
                speak("Trúc Linh ơi, thử lại con nhé")
            }
        }

        override fun dispatchDraw(canvas: Canvas) {
            // Lines sit under the cards and numbers, so draw them first.
            lines.forEach { (group, number) ->
                val (gx, gy) = originOf(groupViews[group])
                val (nx, ny) = originOf(numberViews.getValue(number))
                linePaint.color = Color.parseColor("#06D6A0")
                canvas.drawLine(
                    gx + groupViews[group].width, gy + groupViews[group].height / 2f,
                    nx + numberViews.getValue(number).width / 2f,
                    ny + numberViews.getValue(number).height / 2f,
                    linePaint
                )
            }
            dragGroup?.let { group ->
                val (gx, gy) = originOf(groupViews[group])
                linePaint.color = Color.parseColor("#FFD166")
                canvas.drawLine(
                    gx + groupViews[group].width, gy + groupViews[group].height / 2f,
                    dragX, dragY, linePaint
                )
            }
            super.dispatchDraw(canvas)
        }
    }

    private fun circleBg(fill: String, stroke: String) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.parseColor(fill))
        setStroke(dp(4), Color.parseColor(stroke))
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

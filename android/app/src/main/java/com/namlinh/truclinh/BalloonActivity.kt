package com.namlinh.truclinh

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import kotlin.random.Random

/**
 * "Bắn bóng bay": balloons float up with numbers or sums on them.
 * Tap the one that matches the target. Wrong balloons that float away are replaced.
 */
class BalloonActivity : Activity(), TextToSpeech.OnInitListener {

    private class Balloon(val view: TextView, val value: Int, val correct: Boolean) {
        var animator: ObjectAnimator? = null
        var popped = false
    }

    private val handler = Handler(Looper.getMainLooper())
    private val balloonColors = listOf("#FF6B6B", "#FFD166", "#06D6A0", "#118AB2", "#EF476F", "#9B5DE5")
    private val balloons = mutableListOf<Balloon>()

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var sky: FrameLayout
    private lateinit var prompt: TextView
    private lateinit var feedback: TextView
    private lateinit var scoreText: TextView

    private var target = 0
    private var isSum = false
    private var score = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        topBar.addView(backButton { finish() })

        prompt = TextView(this).apply {
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
        }
        topBar.addView(prompt, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        scoreText = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.parseColor("#2B2D42"))
            text = "⭐ 0"
        }
        topBar.addView(scoreText)

        sky = FrameLayout(this)

        feedback = TextView(this).apply {
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#118AB2"))
            setPadding(0, dp(4), 0, dp(4))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CFEFFF"))
        }
        root.addView(topBar)
        root.addView(sky, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(feedback)
        setContentView(root)

        // The sky needs a measured size before balloons can be placed.
        sky.post { startRound() }
    }

    private fun startRound() {
        balloons.toList().forEach { removeBalloon(it) }
        feedback.text = ""
        isSum = Random.nextBoolean()
        target = Random.nextInt(1, 11)
        prompt.text = if (isSum) "Bắn bóng có phép tính = $target" else "Bắn bóng có số $target"
        speak(prompt.text.toString())

        spawnBalloon(correct = true)
        repeat(2) { spawnBalloon(correct = false) }
    }

    private fun spawnBalloon(correct: Boolean) {
        val (label, value) = makeLabel(correct)
        val view = TextView(this).apply {
            text = label
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(balloonColors.random()))
            }
        }
        val balloon = Balloon(view, value, correct)
        view.setOnClickListener { onBalloonTap(balloon) }
        sky.addView(view, FrameLayout.LayoutParams(dp(120), dp(120)))
        balloons.add(balloon)

        val maxX = (sky.width - dp(120)).coerceAtLeast(1)
        view.x = Random.nextInt(0, maxX).toFloat()

        val fly = ObjectAnimator.ofFloat(
            view, "translationY", sky.height.toFloat(), -dp(110).toFloat()
        ).apply {
            duration = Random.nextLong(9000, 12000)
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    // Floated off the top without being popped: replace it.
                    if (!balloon.popped) {
                        removeBalloon(balloon)
                        spawnBalloon(balloon.correct)
                    }
                }
            })
        }
        balloon.animator = fly
        fly.start()
    }

    /** Returns the label on the balloon and the number it stands for. */
    private fun makeLabel(correct: Boolean): Pair<String, Int> {
        if (!isSum) {
            var n = target
            if (!correct) {
                do {
                    n = Random.nextInt(1, 11)
                } while (n == target)
            }
            return n.toString() to n
        }
        if (correct) {
            val a = Random.nextInt(0, target + 1)
            return "$a+${target - a}" to target
        }
        var a = 0
        var b = 0
        do {
            a = Random.nextInt(0, 6)
            b = Random.nextInt(0, 6)
        } while (a + b == target)
        return "$a+$b" to a + b
    }

    private fun onBalloonTap(balloon: Balloon) {
        if (balloon.popped) return
        if (balloon.value == target) {
            balloon.popped = true
            score++
            scoreText.text = "⭐ $score"
            feedback.text = "Trúc Linh ơi, giỏi quá!"
            speak("Trúc Linh ơi, đúng rồi!")
            removeBalloon(balloon)
            handler.postDelayed({ startRound() }, 1200)
        } else {
            feedback.text = "Trúc Linh ơi, thử lại con nhé!"
            speak("Trúc Linh ơi, thử lại con nhé")
        }
    }

    private fun removeBalloon(balloon: Balloon) {
        balloon.animator?.cancel()
        sky.removeView(balloon.view)
        balloons.remove(balloon)
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "balloon")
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
        handler.removeCallbacksAndMessages(null)
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

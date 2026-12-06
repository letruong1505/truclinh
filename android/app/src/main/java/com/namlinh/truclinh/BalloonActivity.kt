package com.namlinh.truclinh

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import kotlin.random.Random

/**
 * "Bắn bóng bay": balloons float up with numbers on them.
 * Tap the sky to shoot a ball up from the bottom. Hit the balloon with the target number.
 * Balloons that float away or are hit are replaced.
 */
class BalloonActivity : Activity(), TextToSpeech.OnInitListener {

    private class Balloon(val view: TextView, val value: Int, val correct: Boolean) {
        var animator: ObjectAnimator? = null
        var popped = false
    }

    companion object {
        // Total balloons on screen: one correct, the rest wrong. Kept low so they are easy to see.
        private const val BALLOON_COUNT = 10
    }

    private val handler = Handler(Looper.getMainLooper())
    private val balloonColors = listOf("#FF6B6B", "#FFD166", "#06D6A0", "#118AB2", "#EF476F", "#9B5DE5")
    private val balloons = mutableListOf<Balloon>()

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private var pendingSpeech: String? = null
    private var shotInFlight = false
    private lateinit var sky: FrameLayout
    private lateinit var prompt: TextView
    private lateinit var feedback: TextView
    private lateinit var scoreText: TextView

    private var target = 0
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
        sky.setOnTouchListener { _, e ->
            // One ball in the air at a time, so extra taps do not make the screen chaotic.
            if (e.actionMasked == MotionEvent.ACTION_DOWN && !shotInFlight) fire(e.x)
            true
        }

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
        target = Random.nextInt(1, 11)
        prompt.text = "Bắn bóng có số $target"
        speak(prompt.text.toString())

        spawnBalloon(correct = true)
        repeat(BALLOON_COUNT - 1) { spawnBalloon(correct = false) }
    }

    private fun spawnBalloon(correct: Boolean) {
        val value = if (correct) target else wrongNumber()
        val view = TextView(this).apply {
            text = value.toString()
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

    /** A number from 1 to 10 that is not the target. */
    private fun wrongNumber(): Int {
        var n: Int
        do {
            n = Random.nextInt(1, 11)
        } while (n == target)
        return n
    }

    /** Shoots a small ball up from the bottom of the sky, at the x position of the touch. */
    private fun fire(x: Float) {
        val shot = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#FFD166"))
                setStroke(dp(3), Color.WHITE)
            }
        }
        sky.addView(shot, FrameLayout.LayoutParams(dp(20), dp(20)))
        shot.x = x - dp(10)
        shot.y = sky.height - dp(20).toFloat()
        shotInFlight = true

        val shotRect = Rect()
        val balloonRect = Rect()
        val slack = dp(8)
        var hit = false
        ObjectAnimator.ofFloat(shot, "translationY", 0f, -sky.height.toFloat()).apply {
            duration = 900
            addUpdateListener {
                if (hit) return@addUpdateListener
                shot.getHitRect(shotRect)
                val balloon = balloons.firstOrNull { b ->
                    b.view.getHitRect(balloonRect)
                    balloonRect.inset(-slack, -slack)
                    Rect.intersects(shotRect, balloonRect)
                }
                if (balloon != null) {
                    hit = true
                    cancel()
                    sky.removeView(shot)
                    shotInFlight = false
                    onShotHit(balloon)
                }
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    sky.removeView(shot)
                    shotInFlight = false
                }
            })
            start()
        }
    }

    /** The target number pops and scores. A wrong number also pops, and a new wrong one takes its place. */
    private fun onShotHit(balloon: Balloon) {
        if (balloon.popped) return
        balloon.popped = true
        if (balloon.value == target) {
            score++
            scoreText.text = "⭐ $score"
            feedback.text = "Trúc Linh ơi, giỏi quá!"
            speak("Trúc Linh ơi, đúng rồi!")
            removeBalloon(balloon)
            handler.postDelayed({ startRound() }, 1200)
        } else {
            removeBalloon(balloon)
            spawnBalloon(correct = false)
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
            // The first prompt is often requested before the voice engine has started.
            // Keep it and read it as soon as the engine is ready.
            pendingSpeech = text
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.forLanguageTag("vi-VN"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
        val text = pendingSpeech
        pendingSpeech = null
        if (ttsReady) {
            if (text != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "balloon")
        } else {
            noVoiceToast("tiếng Việt")
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}

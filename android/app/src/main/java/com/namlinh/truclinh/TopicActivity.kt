package com.namlinh.truclinh

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout

/** Second screen: shows the two topics of the chosen subject as square cards. */
class TopicActivity : Activity() {

    private data class Card(
        val emoji: String,
        val title: String,
        val color: String,
        val onClick: () -> Unit
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isMath = intent.getStringExtra(EXTRA_SUBJECT) != "english"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(if (isMath) "#E8F7FF" else "#EAFBF4"))
            setPadding(dp(24), dp(16), dp(24), dp(16))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(pill("←") { finish() })
        root.addView(topBar)

        val cards = if (isMath) {
            listOf(
                Card("🐟", "Đếm số", "#FFD166") { open(MathActivity::class.java, "mode", "count") },
                Card("🍎", "Phép cộng", "#FFD166") { open(MathActivity::class.java, "mode", "add") }
            )
        } else {
            listOf(
                Card("🐱", "Animals", "#06D6A0") { open(EnglishActivity::class.java, "category", "Animals") },
                Card("🍓", "Fruits", "#06D6A0") { open(EnglishActivity::class.java, "category", "Fruits") }
            )
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        cards.forEach { card ->
            row.addView(squareCard(card.emoji, card.title, card.color, card.onClick)
                .also { it.layoutParams = squareParams() })
        }
        root.addView(row, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
    }

    private fun open(target: Class<*>, key: String, value: String) {
        startActivity(Intent(this, target).putExtra(key, value))
    }

    companion object {
        const val EXTRA_SUBJECT = "subject"
    }
}

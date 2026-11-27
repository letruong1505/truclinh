package com.namlinh.truclinh

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#FFF8EC"))
            setPadding(dp(24), dp(16), dp(24), dp(16))
        }

        root.addView(TextView(this).apply {
            text = "Xin chào, Bé! Chọn môn học nhé"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
        })

        // Three subjects side by side, so the squares are a bit smaller than before.
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        row.addView(squareCard("🔢", "Toán", "#FFD166") {
            openTopics("math")
        }.also { it.layoutParams = squareParams(sizeDp = 170, marginDp = 12) })
        row.addView(squareCard("📖", "Tiếng Việt", "#FFB3C7") {
            openTopics("vietnamese")
        }.also { it.layoutParams = squareParams(sizeDp = 170, marginDp = 12) })
        row.addView(squareCard("🔤", "English", "#06D6A0") {
            openTopics("english")
        }.also { it.layoutParams = squareParams(sizeDp = 170, marginDp = 12) })

        root.addView(row, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
    }

    private fun openTopics(subject: String) {
        startActivity(
            Intent(this, TopicActivity::class.java)
                .putExtra(TopicActivity.EXTRA_SUBJECT, subject)
        )
    }
}

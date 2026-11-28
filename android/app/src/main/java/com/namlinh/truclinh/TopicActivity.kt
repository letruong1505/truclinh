package com.namlinh.truclinh

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView

/** Second screen: shows the topics of the chosen subject as square cards. */
class TopicActivity : Activity() {

    private data class Card(
        val emoji: String,
        val title: String,
        val color: String,
        val onClick: () -> Unit
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val (background, cards) = when (intent.getStringExtra(EXTRA_SUBJECT)) {
            "english" -> Pair("#EAFBF4", listOf(
                topic("🐱", "Animals", "#06D6A0", EnglishActivity::class.java, "category", "Animals"),
                topic("🍓", "Fruits", "#06D6A0", EnglishActivity::class.java, "category", "Fruits"),
                topic("🌈", "Colors", "#06D6A0", EnglishActivity::class.java, "category", "Colors"),
                topic("👪", "Family", "#06D6A0", EnglishActivity::class.java, "category", "Family"),
                topic("🏠", "Daily Things", "#06D6A0", EnglishActivity::class.java, "category", "Daily Things")
            ))
            "vietnamese" -> Pair("#FDEFF4", listOf(
                topic("📖", "Bảng chữ cái", "#FFB3C7", VietnameseActivity::class.java, "category", "Bảng chữ cái"),
                topic("🐱", "Con vật", "#FFB3C7", VietnameseActivity::class.java, "category", "Con vật"),
                topic("🍎", "Hoa quả", "#FFB3C7", VietnameseActivity::class.java, "category", "Hoa quả"),
                topic("🎨", "Màu sắc", "#FFB3C7", VietnameseActivity::class.java, "category", "Màu sắc"),
                topic("👪", "Gia đình", "#FFB3C7", VietnameseActivity::class.java, "category", "Gia đình"),
                topic("🏠", "Đồ vật", "#FFB3C7", VietnameseActivity::class.java, "category", "Đồ vật")
            ))
            else -> Pair("#E8F7FF", listOf(
                topic("🐟", "Đếm cá", "#FFD166", MathActivity::class.java, "mode", "count"),
                topic("🍎", "Đếm quả", "#FFD166", MathActivity::class.java, "mode", "fruit"),
                topic("➕", "Phép cộng", "#FFD166", MathActivity::class.java, "mode", "add"),
                topic("🔗", "Nối số", "#FFD166", MathActivity::class.java, "mode", "match"),
                Card("🎈", "Bắn bóng", "#FFD166") {
                    startActivity(Intent(this, BalloonActivity::class.java))
                }
            ))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(background))
            setPadding(dp(24), dp(12), dp(24), dp(12))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(backButton { finish() })
        root.addView(topBar)

        // Three cards per row; the list scrolls when a subject has more topics than fit.
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        cards.chunked(3).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            chunk.forEach { card ->
                row.addView(squareCard(
                    card.emoji, card.title, card.color,
                    emojiSize = 44f, titleSize = 20f, onClick = card.onClick
                ).also { it.layoutParams = squareParams(sizeDp = 130, marginDp = 8) })
            }
            list.addView(row)
        }
        val scroll = ScrollView(this).apply { addView(list) }
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
    }

    private fun topic(
        emoji: String,
        title: String,
        color: String,
        target: Class<*>,
        key: String,
        value: String
    ) = Card(emoji, title, color) {
        startActivity(Intent(this, target).putExtra(key, value))
    }

    companion object {
        const val EXTRA_SUBJECT = "subject"
    }
}

package com.namlinh.truclinh

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView

/** Second screen: shows the topics of the chosen subject as square cards, five per row. */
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
                lesson("🐱", "Animals", "#06D6A0", "english", "Animals"),
                lesson("🍓", "Fruits", "#06D6A0", "english", "Fruits"),
                lesson("🌈", "Colors", "#06D6A0", "english", "Colors"),
                lesson("👪", "Family", "#06D6A0", "english", "Family"),
                lesson("🏠", "Daily Things", "#06D6A0", "english", "Daily Things"),
                lesson("👀", "Body", "#06D6A0", "english", "Body"),
                lesson("🚌", "Transport", "#06D6A0", "english", "Transport"),
                lesson("🍰", "Food", "#06D6A0", "english", "Food"),
                lesson("⚽", "Sports", "#06D6A0", "english", "Sports"),
                lesson("🎒", "School", "#06D6A0", "english", "School"),
                lesson("☀️", "Weather", "#06D6A0", "english", "Weather"),
                lesson("👕", "Clothes", "#06D6A0", "english", "Clothes"),
                lesson("🥕", "Vegetables", "#06D6A0", "english", "Vegetables")
            ))
            "vietnamese" -> Pair("#FDEFF4", listOf(
                lesson("📖", "Bảng chữ cái", "#FFB3C7", "vietnamese", "Bảng chữ cái"),
                lesson("🐱", "Con vật", "#FFB3C7", "vietnamese", "Con vật"),
                lesson("🍎", "Hoa quả", "#FFB3C7", "vietnamese", "Hoa quả"),
                lesson("🎨", "Màu sắc", "#FFB3C7", "vietnamese", "Màu sắc"),
                lesson("👪", "Gia đình", "#FFB3C7", "vietnamese", "Gia đình"),
                lesson("🏠", "Đồ vật", "#FFB3C7", "vietnamese", "Đồ vật"),
                lesson("👀", "Cơ thể", "#FFB3C7", "vietnamese", "Cơ thể"),
                lesson("🚗", "Phương tiện", "#FFB3C7", "vietnamese", "Phương tiện"),
                lesson("🍚", "Đồ ăn", "#FFB3C7", "vietnamese", "Đồ ăn")
            ))
            else -> Pair("#E8F7FF", listOf(
                game("🐟", "Đếm cá", MathActivity::class.java, "mode", "count"),
                game("🍎", "Đếm quả", MathActivity::class.java, "mode", "fruit"),
                game("🔗", "Nối số", MathActivity::class.java, "mode", "match"),
                Card("🎈", "Bắn bóng", "#FFD166") {
                    startActivity(Intent(this, BalloonActivity::class.java))
                }
            ))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(background))
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(backButton { finish() })
        root.addView(topBar)

        // Five cards per row; the list scrolls if a subject has more rows than fit.
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        cards.chunked(5).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            chunk.forEach { card ->
                row.addView(squareCard(
                    card.emoji, card.title, card.color,
                    emojiSize = 40f, titleSize = 18f, onClick = card.onClick
                ).also { it.layoutParams = squareParams(sizeDp = 120, marginDp = 6) })
            }
            list.addView(row)
        }
        val scroll = ScrollView(this).apply { addView(list) }
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
    }

    private fun lesson(emoji: String, title: String, color: String, subject: String, category: String) =
        Card(emoji, title, color) {
            startActivity(
                Intent(this, LessonActivity::class.java)
                    .putExtra("subject", subject)
                    .putExtra("category", category)
            )
        }

    private fun game(emoji: String, title: String, target: Class<*>, key: String, value: String) =
        Card(emoji, title, "#FFD166") {
            startActivity(Intent(this, target).putExtra(key, value))
        }

    companion object {
        const val EXTRA_SUBJECT = "subject"
    }
}

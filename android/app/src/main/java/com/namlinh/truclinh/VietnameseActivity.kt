package com.namlinh.truclinh

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Locale

/** Tiếng Việt: bảng chữ cái and vocabulary. Tapping a tile says it aloud. */
class VietnameseActivity : Activity(), TextToSpeech.OnInitListener {

    /** [label] is the first line, [sub] the second line, [say] is read aloud. */
    private data class Item(val label: String, val sub: String, val say: String)

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var grid: LinearLayout

    // Bảng chữ cái: letter, picture (may be empty), word that starts with the letter.
    private val alphabetData = listOf(
        Triple("a", "", "anh"), Triple("ă", "", "ăn"), Triple("â", "", "ấm"),
        Triple("b", "🐮", "bò"), Triple("c", "🐟", "cá"), Triple("d", "🥥", "dừa"),
        Triple("đ", "💡", "đèn"), Triple("e", "👶", "em bé"), Triple("ê", "🐸", "ếch"),
        Triple("g", "🐔", "gà"), Triple("h", "🌸", "hoa"), Triple("i", "", "in"),
        Triple("k", "🍦", "kem"), Triple("l", "🐷", "lợn"), Triple("m", "🐱", "mèo"),
        Triple("n", "🍄", "nấm"), Triple("o", "🐝", "ong"), Triple("ô", "🐌", "ốc"),
        Triple("ơ", "🌶️", "ớt"), Triple("p", "🔋", "pin"), Triple("q", "🍎", "quả"),
        Triple("r", "🐢", "rùa"), Triple("s", "📚", "sách"), Triple("t", "🦐", "tôm"),
        Triple("u", "🥤", "uống"), Triple("ư", "", "ướt"), Triple("v", "🦆", "vịt"),
        Triple("x", "🚗", "xe"), Triple("y", "❤️", "yêu")
    )

    private val categories: Map<String, List<Item>> by lazy {
        linkedMapOf(
            "Bảng chữ cái" to alphabetData.map { (letter, emoji, word) ->
                Item(
                    label = "${letter.uppercase(Locale.forLanguageTag("vi-VN"))} $letter",
                    sub = if (emoji.isEmpty()) word else "$emoji $word",
                    say = "$letter, $word"
                )
            },
            "Con vật" to listOf(
                Item("🐱", "mèo", "mèo"), Item("🐶", "chó", "chó"), Item("🐟", "cá", "cá"),
                Item("🐔", "gà", "gà"), Item("🐮", "bò", "bò"), Item("🦆", "vịt", "vịt")
            ),
            "Hoa quả" to listOf(
                Item("🍎", "táo", "táo"), Item("🍌", "chuối", "chuối"), Item("🍊", "cam", "cam"),
                Item("🍇", "nho", "nho"), Item("🍉", "dưa hấu", "dưa hấu"), Item("🍓", "dâu", "dâu")
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FDEFF4"))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topBar.addView(backButton { finish() })

        grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val scroll = ScrollView(this).apply { addView(grid) }

        root.addView(topBar)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        showCategory(intent.getStringExtra("category") ?: "Bảng chữ cái")
    }

    /** Alphabet uses six small tiles per row; the vocabulary lists use three larger ones. */
    private fun showCategory(name: String) {
        grid.removeAllViews()
        val items = categories[name].orEmpty()
        val isAlphabet = name == "Bảng chữ cái"
        val columns = if (isAlphabet) 6 else 3
        val tileHeight = if (isAlphabet) 90 else 110

        items.chunked(columns).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            chunk.forEach { item ->
                val tile = if (isAlphabet) {
                    wordTile(item.label, item.sub, 24f, 18f) { speak(item.say) }
                } else {
                    wordTile(item.label, item.sub, 36f, 26f) { speak(item.say) }
                }
                tile.layoutParams = LinearLayout.LayoutParams(0, dp(tileHeight), 1f).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                row.addView(tile)
            }
            grid.addView(row)
        }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "vietnamese")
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

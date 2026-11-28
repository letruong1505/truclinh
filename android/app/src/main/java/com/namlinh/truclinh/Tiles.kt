package com.namlinh.truclinh

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/** Big square card: an emoji on top and a title below. Tapping it runs onClick. */
fun Context.squareCard(
    emoji: String,
    title: String,
    color: String,
    emojiSize: Float = 72f,
    titleSize: Float = 30f,
    onClick: () -> Unit
): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        background = roundedBg(color, 40)
        elevation = dp(6).toFloat()
        setPadding(dp(12), dp(12), dp(12), dp(12))

        addView(TextView(this@squareCard).apply {
            text = emoji
            textSize = emojiSize
            gravity = Gravity.CENTER
        })
        addView(TextView(this@squareCard).apply {
            text = title
            textSize = titleSize
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(8), 0, 0)
        })
        setOnClickListener { onClick() }
    }

/** Layout params that give a square card a fixed size with a little space around it. */
fun Context.squareParams(sizeDp: Int = 220, marginDp: Int = 16): LinearLayout.LayoutParams =
    LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)).apply {
        setMargins(dp(marginDp), dp(marginDp), dp(marginDp), dp(marginDp))
    }

/** Compact back button for the top-left corner. */
fun Context.backButton(onClick: () -> Unit): Button =
    Button(this).apply {
        text = "←"
        textSize = 24f
        setTextColor(Color.parseColor("#2B2D42"))
        background = roundedBg("#FFFFFF", 20)
        minWidth = dp(72)
        minHeight = dp(52)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, dp(8), 0) }
        setOnClickListener { onClick() }
    }

/** Compact answer button, used for number choices. */
fun Context.choiceButton(label: String, onClick: () -> Unit): Button =
    Button(this).apply {
        text = label
        textSize = 28f
        setTextColor(Color.parseColor("#2B2D42"))
        background = roundedBg("#FFFFFF", 24)
        minWidth = dp(110)
        minHeight = dp(64)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(dp(6), dp(6), dp(6), dp(6)) }
        setOnClickListener { onClick() }
    }

/** Tile with two short lines: a first line (letter or emoji) and a second line (word). */
fun Context.wordTile(
    firstLine: String,
    secondLine: String,
    firstSize: Float,
    secondSize: Float,
    onClick: () -> Unit
): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        background = roundedBg("#FFFFFF", 24)
        setPadding(dp(4), dp(4), dp(4), dp(4))
        addView(TextView(this@wordTile).apply {
            text = firstLine
            textSize = firstSize
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
            maxLines = 1
        })
        addView(TextView(this@wordTile).apply {
            text = secondLine
            textSize = secondSize
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
            maxLines = 1
        })
        setOnClickListener { onClick() }
    }

/** Explains the silence when the phone has no voice for the language. */
fun Context.noVoiceToast(language: String) {
    Toast.makeText(
        this,
        "Máy chưa có giọng đọc $language. Vào Cài đặt > Chuyển văn bản thành giọng nói để tải.",
        Toast.LENGTH_LONG
    ).show()
}

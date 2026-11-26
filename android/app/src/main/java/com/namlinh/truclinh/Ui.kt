package com.namlinh.truclinh

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun Context.roundedBg(color: String, radiusDp: Int = 32): GradientDrawable =
    GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = dp(radiusDp).toFloat()
    }

/** Big colored button used on the home screen. */
fun Context.bigButton(label: String, color: String, onClick: () -> Unit): Button =
    Button(this).apply {
        text = label
        textSize = 28f
        setTextColor(Color.parseColor("#2B2D42"))
        background = roundedBg(color)
        minHeight = dp(120)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(24) }
        setOnClickListener { onClick() }
    }

/** Small round-ish button used in top bars and answer choices. */
fun Context.pill(label: String, onClick: () -> Unit): Button =
    Button(this).apply {
        text = label
        textSize = 24f
        setTextColor(Color.parseColor("#2B2D42"))
        background = roundedBg("#FFFFFF", 28)
        minWidth = dp(120)
        minHeight = dp(96)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(dp(8), dp(8), dp(8), dp(8)) }
        setOnClickListener { onClick() }
    }

/** Tappable content tile (emoji, word, or number). Caller sets its layoutParams. */
fun Context.tile(
    label: String,
    color: String,
    size: Float = 48f,
    onClick: () -> Unit = {}
): TextView =
    TextView(this).apply {
        text = label
        textSize = size
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor("#2B2D42"))
        background = roundedBg(color, 24)
        setPadding(dp(8), dp(8), dp(8), dp(8))
        setOnClickListener { onClick() }
    }

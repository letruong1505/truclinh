package com.namlinh.truclinh

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Big square card: an emoji on top and a title below. Tapping it runs onClick. */
fun Context.squareCard(
    emoji: String,
    title: String,
    color: String,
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
            textSize = 72f
            gravity = Gravity.CENTER
        })
        addView(TextView(this@squareCard).apply {
            text = title
            textSize = 30f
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

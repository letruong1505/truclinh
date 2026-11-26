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
            setPadding(dp(64), dp(32), dp(64), dp(32))
        }

        root.addView(TextView(this).apply {
            text = "Xin chào, Bé!"
            textSize = 44f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#2B2D42"))
        })

        root.addView(bigButton("Toán: Đếm số & Phép cộng", "#FFD166") {
            startActivity(Intent(this, MathActivity::class.java))
        })

        root.addView(bigButton("English: Animals & Fruits", "#06D6A0") {
            startActivity(Intent(this, EnglishActivity::class.java))
        })

        setContentView(root)
    }
}

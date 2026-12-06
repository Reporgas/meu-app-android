package com.meuapp

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val titulo = TextView(this).apply {
            text = "Meu App Funcionando!"
            textSize = 24f
            setTextColor(Color.WHITE)
        }

        layout.addView(titulo)
        setContentView(layout)
    }
}

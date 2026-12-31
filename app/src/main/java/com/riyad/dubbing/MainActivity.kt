package com.riyad.dubbing

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 48, 48, 48)

        val text = TextView(this)
        text.text = "বাংলা ডাবিং অ্যাপ"
        text.textSize = 22f

        val button = Button(this)
        button.text = "শুরু"
        button.setOnClickListener { text.text = "চালু হয়েছে" }

        layout.addView(text)
        layout.addView(button)
        setContentView(layout)
    }
}

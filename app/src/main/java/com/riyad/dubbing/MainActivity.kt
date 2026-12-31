package com.riyad.dubbing

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var text: TextView
    private lateinit var button: Button

    private val projectionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (result.resultCode == RESULT_OK && data != null) {
                val i = Intent(this, CaptureService::class.java)
                i.putExtra("code", result.resultCode)
                i.putExtra("data", data)
                startForegroundService(i)
                button.text = "বন্ধ"
                text.text = "শব্দ ধরা চলছে"
            } else {
                text.text = "অনুমতি দেওয়া হয়নি"
            }
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { _ ->
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                val mpm = getSystemService(MediaProjectionManager::class.java)
                projectionLauncher.launch(mpm.createScreenCaptureIntent())
            } else {
                text.text = "মাইক্রোফোনের অনুমতি লাগবে"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 48, 48, 48)

        text = TextView(this)
        text.text = "বাংলা ডাবিং অ্যাপ"
        text.textSize = 22f

        button = Button(this)
        button.text = "শুরু"
        button.setOnClickListener {
            if (CaptureService.running) {
                stopService(Intent(this, CaptureService::class.java))
                button.text = "শুরু"
                text.text = "বন্ধ করা হয়েছে"
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                )
            }
        }

        CaptureService.onLevel = { level ->
            runOnUiThread {
                if (CaptureService.running) text.text = "শব্দের মাত্রা: $level"
            }
        }

        layout.addView(text)
        layout.addView(button)
        setContentView(layout)
    }

    override fun onDestroy() {
        CaptureService.onLevel = null
        super.onDestroy()
    }
}

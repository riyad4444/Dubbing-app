package com.riyad.dubbing

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import kotlin.math.abs

class CaptureService : Service() {
    companion object {
        var onLevel: ((Int) -> Unit)? = null
        @Volatile var running = false
    }

    private var projection: MediaProjection? = null
    private var record: AudioRecord? = null

    override fun onBind(intent: Intent?): IBinder? = null

    @Suppress("DEPRECATION")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channelId = "capture"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Capture", NotificationManager.IMPORTANCE_LOW)
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Bangla Dubbing")
            .setContentText("শব্দ ধরা চলছে")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
        startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)

        val code = intent?.getIntExtra("code", 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>("data")
        if (data == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val mpm = getSystemService(MediaProjectionManager::class.java)
        val mp = mpm.getMediaProjection(code, data)
        mp.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                stopSelf()
            }
        }, null)
        projection = mp

        val config = AudioPlaybackCaptureConfiguration.Builder(mp)
            .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(16000)
            .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
            .build()
        val rec = AudioRecord.Builder()
            .setAudioFormat(format)
            .setAudioPlaybackCaptureConfig(config)
            .setBufferSizeInBytes(32000)
            .build()
        record = rec
        rec.startRecording()
        running = true

        Thread {
            val buf = ShortArray(1600)
            while (running) {
                val n = rec.read(buf, 0, buf.size)
                if (n > 0) {
                    var max = 0
                    for (i in 0 until n) {
                        val v = abs(buf[i].toInt())
                        if (v > max) max = v
                    }
                    onLevel?.invoke(max)
                }
            }
        }.start()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = false
        try {
            record?.stop()
            record?.release()
        } catch (e: Exception) {
        }
        projection?.stop()
        super.onDestroy()
    }
}

package com.mrdon.fpstouch

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class FpsMonitorService : Service() {

    private var wm: WindowManager? = null
    private var overlay: TextView? = null
    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTI_ID, buildNotification())
        if (overlay == null) showOverlay()
        startTicker()
        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val ch = "fps_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(ch) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(ch, "FPS Overlay", NotificationManager.IMPORTANCE_LOW)
                )
            }
        }
        return NotificationCompat.Builder(this, ch)
            .setContentTitle("FPS & Touch Optimizer")
            .setContentText("Đang đo FPS…")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setOngoing(true)
            .build()
    }

    private fun showOverlay() {
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val tv = TextView(this).apply {
            setTextColor(0xFF7FE3A1.toInt())
            textSize = 13f
            setPadding(16, 8, 16, 8)
            setBackgroundColor(0xCC000000.toInt())
            text = "FPS: …"
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24; y = 120
        }
        wm?.addView(tv, lp)
        overlay = tv
    }

    private fun startTicker() {
        job?.cancel()
        job = scope.launch {
            var frames = 0
            var last = System.nanoTime()
            while (isActive) {
                // ChFrameMetrics không public; dùng ước lượng qua Choreographer callback.
                ChoreographerCounter.count = 0
                withContext(Dispatchers.Main) {
                    ChoreographerCounter.attachOnce()
                }
                delay(1000)
                val now = System.nanoTime()
                val fps = ChoreographerCounter.count.toFloat() * 1e9f / (now - last)
                last = now
                frames += ChoreographerCounter.count
                overlay?.post {
                    overlay?.text = "FPS: %.0f".format(fps)
                }
            }
        }
    }

    override fun onDestroy() {
        job?.cancel(); scope.cancel()
        overlay?.let { wm?.removeView(it) }
        overlay = null
        super.onDestroy()
    }

    companion object {
        private const val NOTI_ID = 1001
    }
}

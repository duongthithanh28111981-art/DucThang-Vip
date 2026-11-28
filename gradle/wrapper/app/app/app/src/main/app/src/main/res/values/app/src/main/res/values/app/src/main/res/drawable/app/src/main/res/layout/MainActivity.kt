package com.mrdon.fpstouch

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvInfo: TextView
    private lateinit var tvFps: TextView
    private lateinit var seekSens: SeekBar
    private lateinit var seekDebounce: SeekBar
    private lateinit var seekSmooth: SeekBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)
        setContentView(R.layout.activity_main)

        tvInfo = findViewById(R.id.tvDisplayInfo)
        tvFps = findViewById(R.id.tvLiveFps)
        seekSens = findViewById(R.id.seekSens)
        seekDebounce = findViewById(R.id.seekDebounce)
        seekSmooth = findViewById(R.id.seekSmooth)

        seekSens.progress = Prefs.sensitivity
        seekDebounce.progress = Prefs.debounceMs
        seekSmooth.progress = Prefs.smoothing

        findViewById<Button>(R.id.btnRefresh).setOnClickListener {
            applyDisplayAndTouch()
        }
        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            if (!canOverlay()) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
                return@setOnClickListener
            }
            if (!Prefs.overlayOn) {
                startForegroundService(Intent(this, FpsMonitorService::class.java))
                Prefs.overlayOn = true
            } else {
                stopService(Intent(this, FpsMonitorService::class.java))
                Prefs.overlayOn = false
            }
        }

        seekSens.setOnSeekBarChangeListener(Persist { Prefs.sensitivity = it })
        seekDebounce.setOnSeekBarChangeListener(Persist { Prefs.debounceMs = it })
        seekSmooth.setOnSeekBarChangeListener(Persist { Prefs.smoothing = it })

        renderInfo()
    }

    private fun canOverlay(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true

    private fun applyDisplayAndTouch() {
        val ok = DisplayOptimizer.requestMaxRefresh(this)
        val info = DisplayOptimizer.currentInfo(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Áp dụng mode qua Activity nếu có thể
            if (PendingMode.modeId != 0) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = PendingMode.modeId
                }
            }
        }
        tvInfo.text = buildString {
            appendLine("Độ phân giải: ${info.width}×${info.height} @ ${info.densityDpi}dpi")
            appendLine("Refresh hiện tại: %.2f Hz".format(info.currentRefresh))
            appendLine("Refresh tối đa khả dụng: %.2f Hz".format(info.maxRefresh))
            appendLine("Đề xuất mode cao nhất: ${if (ok) "OK" else "không hỗ trợ"}")
            appendLine("Touch: sens×${Prefs.sensitivity / 1000f}, debounce=${Prefs.debounceMs}ms, smooth=${Prefs.smoothing}")
        }
        // Áp dụng cho overlay & view tương tác của app
        TouchTuner(Prefs.sensitivity, Prefs.debounceMs, Prefs.smoothing)
            .attach(window.decorView)
    }

    private fun renderInfo() {
        val i = DisplayOptimizer.currentInfo(this)
        tvInfo.text = "Màn hình ${i.width}×${i.height} • ${"%.1f".format(i.currentRefresh)} Hz (max ${"%.1f".format(i.maxRefresh)} Hz)"
        tvFps.text = "FPS: —"
    }

    private inline fun SeekBar.setOnSeekBarChangeListener(crossinline onChanged: (Int) -> Unit) {
        addOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) onChanged(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private class Persist(val apply: (Int) -> Unit) : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
            if (fromUser) apply(progress)
        }
        override fun onStartTrackingTouch(sb: SeekBar?) {}
        override fun onStopTrackingTouch(sb: SeekBar?) {}
    }
}

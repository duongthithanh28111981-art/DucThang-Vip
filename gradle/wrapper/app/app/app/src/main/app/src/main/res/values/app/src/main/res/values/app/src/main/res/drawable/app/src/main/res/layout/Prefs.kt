package com.mrdon.fpstouch

import android.content.Context

object Prefs {
    private const val FILE = "fps_touch_prefs"
    private const val K_SENS = "sens"
    private const val K_DEBOUNCE = "debounce"
    private const val K_SMOOTH = "smooth"
    private const val K_OVERLAY = "overlay"

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var sensitivity: Int
        get() = sp(app()).getInt(K_SENS, 1000)
        set(v) { sp(app()).edit().putInt(K_SENS, v).apply() }

    var debounceMs: Int
        get() = sp(app()).getInt(K_DEBOUNCE, 8)
        set(v) { sp(app()).edit().putInt(K_DEBOUNCE, v).apply() }

    var smoothing: Int
        get() = sp(app()).getInt(K_SMOOTH, 30)
        set(v) { sp(app()).edit().putInt(K_SMOOTH, v).apply() }

    var overlayOn: Boolean
        get() = sp(app()).getBoolean(K_OVERLAY, false)
        set(v) { sp(app()).edit().putBoolean(K_OVERLAY, v).apply() }

    private var appCtx: Context? = null
    fun init(c: Context) { appCtx = c.applicationContext }
    private fun app(): Context = appCtx ?: throw IllegalStateException("Prefs.init not called")
}

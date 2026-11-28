package com.mrdon.fpstouch

import android.view.MotionEvent
import android.view.View

/**
 * Mức tinh chỉnh cảm ứng – CHỈ áp dụng cho touch bên trong app/overlay của chúng ta.
 * Không thể can thiệp touch của app khác khi không root/Shizuku – điều đó vi phạm sandbox.
 *
 * Các tham số:
 *  - sensitivity ×1000 (500..3000): scale chuyển động tương đối
 *  - debounceMs (0..80): bỏ qua sự kiện trùng trong khoảng ngắn
 *  - smoothing (0..100): EMA để giảm rung
 */
class TouchTuner(
    var sensitivity: Int = 1000,
    var debounceMs: Int = 8,
    var smoothing: Int = 30
) {
    private var lastDown = 0L
    private var lastX = 0f
    private var lastY = 0f
    private var emaX = 0f
    private var emaY = 0f
    private var emaInit = false

    fun attach(view: View) {
        view.setOnTouchListener { _, ev -> onTouch(ev) }
    }

    private fun onTouch(ev: MotionEvent): Boolean {
        val now = System.currentTimeMillis()
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (now - lastDown < debounceMs) return true
                lastDown = now
                lastX = ev.x; lastY = ev.y
                emaX = ev.x; emaY = ev.y; emaInit = true
                ev.action = MotionEvent.ACTION_DOWN
            }
            MotionEvent.ACTION_MOVE -> {
                if (!emaInit) { emaX = ev.x; emaY = ev.y; emaInit = true }
                val a = (100 - smoothing.coerceIn(0, 95)) / 100f
                emaX = a * ev.x + (1 - a) * emaX
                emaY = a * ev.y + (1 - a) * emaY
                val k = sensitivity / 1000f
                ev.setLocation(lastX + (emaX - lastX) * k, lastY + (emaY - lastY) * k)
                lastX = ev.x; lastY = ev.y
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> emaInit = false
        }
        return true
    }
}

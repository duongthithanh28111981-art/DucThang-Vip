package com.mrdon.fpstouch

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import kotlin.math.abs

/**
 * Tối ưu màn hình trong phạm vi không root:
 * - Yêu cầu refresh rate cao nhất mà display hỗ trợ (API 23+).
 * - Bật chế độ hiệu năng cao (nếu hãng cho phép) qua preferredDisplayModeId.
 * - Không đụng /sys, không đụng SurfaceFlinger, không Shizuku.
 */
object DisplayOptimizer {

    data class Info(
        val currentRefresh: Float,
        val maxRefresh: Float,
        val width: Int,
        val height: Int,
        val densityDpi: Int,
        val preferredModeId: Int
    )

    fun currentInfo(ctx: Context): Info {
        val dm = ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display: Display = dm.getDisplay(Display.DEFAULT_DISPLAY)
        val modes = display.supportedModes
        val maxRefresh = modes.maxOfOrNull { it.refreshRate } ?: display.refreshRate
        val bestMode = modes.maxByOrNull { it.refreshRate }
        return Info(
            currentRefresh = display.refreshRate,
            maxRefresh = maxRefresh,
            width = display.mode.physicalWidth,
            height = display.mode.physicalHeight,
            densityDpi = ctx.resources.displayMetrics.densityDpi,
            preferredModeId = bestMode?.modeId ?: 0
        )
    }

    /**
     * Trả về true nếu đã yêu cầu được refresh rate cao nhất (API 23+).
     * Lưu ý: Android chỉ *đề xuất*; hệ thống/hãng có thể giữ mode hiện tại.
     */
    fun requestMaxRefresh(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return false
        val dm = ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display = dm.getDisplay(Display.DEFAULT_DISPLAY)
        val max = display.supportedModes.maxOfOrNull { it.refreshRate } ?: return false
        // Ưu tiên refresh cao nhất, cùng độ phân giải gần nhất với hiện tại
        val cur = display.mode
        val best = display.supportedModes
            .filter { abs(it.refreshRate - max) < 0.5f }
            .minByOrNull { abs(it.physicalWidth - cur.physicalWidth) + abs(it.physicalHeight - cur.physicalHeight) }
            ?: return false
        if (best.modeId == cur.modeId) return true
        // API chuẩn: chỉ set được qua Activity; ở đây ta lưu ý định để Activity áp dụng.
        PendingMode.modeId = best.modeId
        return true
    }
}

object PendingMode { var modeId: Int = 0 }

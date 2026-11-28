package com.mrdon.fpstouch

import android.view.Choreographer

object ChoreographerCounter {
    @Volatile var count: Int = 0
    private var attached = false

    fun attachOnce() {
        if (attached) return
        attached = true
        Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                count++
                Choreographer.getInstance().postFrameCallback(this)
            }
        })
    }
}

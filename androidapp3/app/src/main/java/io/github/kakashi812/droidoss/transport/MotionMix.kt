package io.github.kakashi812.droidoss.transport

import io.github.kakashi812.droidoss.protocol.PadState
import kotlin.math.*

internal fun axis(value: Float, span: Float, dead: Float): Short {
    if (!value.isFinite() || abs(value) <= dead) return 0
    return (sign(value) * ((abs(value)-dead)/(span-dead)).coerceIn(0f,1f) * 32767).roundToInt().toShort()
}

// Signed rotation around the screen normal from the initial pose.
internal fun wheel(base: FloatArray, now: FloatArray): Float {
    var x = 0f
    var y = 0f
    for (i in 0..6 step 3) {
        x += base[i] * now[i]
        y += base[i+1] * now[i]
    }
    return -atan2(y,x)
}

internal class MotionMix {
    private var steer = false
    private var x: Short = 0
    private var y: Short = 0
    private var stamp = 0L

    fun set(left: Boolean, horizontal: Short, vertical: Short, time: Long) {
        steer = left
        x = horizontal
        y = vertical
        stamp = time
    }

    inline fun write(p: PadState, time: Long, encode: () -> Int): Int {
        if (time - stamp !in 0L..180_000_000L) return encode()
        val lx = p.thumbLX
        val rx = p.thumbRX
        val ry = p.thumbRY
        run {
            if (steer) p.thumbLX = add(lx,x)
            else {
                p.thumbRX = add(rx,x)
                p.thumbRY = add(ry,y)
            }
        }
        return try { encode() } finally {
            p.thumbLX = lx
            p.thumbRX = rx
            p.thumbRY = ry
        }
    }

    private fun add(a: Short,b: Short) = (a.toInt()+b).coerceIn(-32768,32767).toShort()
}

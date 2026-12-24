package io.github.kakashi812.droidoss.transport

import io.github.kakashi812.droidoss.protocol.PadState
import kotlin.math.*

internal class ControllerMix {
    val pad = PadState()
    private val output = PadState()
    var hat = 0
    var digitalL = false
    var digitalR = false
    fun reset() {
        pad.reset()
        hat = 0
        digitalL = false
        digitalR = false
    }
    private fun strongest(a: Short,b: Short) = if (abs(a.toInt()) > abs(b.toInt())) a else b
    fun combine(touch: PadState): PadState = output.apply {
        buttons = touch.buttons or pad.buttons or hat
        leftTrigger = if (digitalL) 255 else max(touch.leftTrigger,pad.leftTrigger)
        rightTrigger = if (digitalR) 255 else max(touch.rightTrigger,pad.rightTrigger)
        thumbLX = strongest(touch.thumbLX,pad.thumbLX)
        thumbLY = strongest(touch.thumbLY,pad.thumbLY)
        thumbRX = strongest(touch.thumbRX,pad.thumbRX)
        thumbRY = strongest(touch.thumbRY,pad.thumbRY)
    }
}

internal fun hatBits(x: Float,y: Float) =
    (if (x < -.5f) 4 else if (x > .5f) 8 else 0) or
    (if (y < -.5f) 1 else if (y > .5f) 2 else 0)

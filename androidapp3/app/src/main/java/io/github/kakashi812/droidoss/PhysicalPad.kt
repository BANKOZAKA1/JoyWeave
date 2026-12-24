package io.github.kakashi812.droidoss

import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.KeyEvent
import android.view.KeyEvent.*
import android.view.MotionEvent
import android.view.MotionEvent.*
import io.github.kakashi812.droidoss.transport.*
import kotlin.math.roundToInt

internal class PhysicalPad(val manager: InputManager) : InputManager.InputDeviceListener {
    private var active = -1
    private var link: UdpTransport? = null
    fun clear() {
        link?.controller { reset() }
        link = null
        active = -1
    }
    override fun onInputDeviceRemoved(id: Int) { if (active == id) clear() }
    override fun onInputDeviceChanged(id: Int) = onInputDeviceRemoved(id)
    override fun onInputDeviceAdded(id: Int) {}
    private fun claim(id: Int, target: UdpTransport): Boolean {
        if (link !== target) clear()
        if (active != -1 && active != id) return false
        active = id
        link = target
        return true
    }
    fun key(e: KeyEvent, target: UdpTransport): Boolean {
        val device = e.device ?: return false
        if (!device.supportsSource(InputDevice.SOURCE_GAMEPAD) &&
            !device.supportsSource(InputDevice.SOURCE_JOYSTICK)) return false
        val mask = when(e.keyCode) {
            KEYCODE_DPAD_UP -> 1
            KEYCODE_DPAD_DOWN -> 2
            KEYCODE_DPAD_LEFT -> 4
            KEYCODE_DPAD_RIGHT -> 8
            KEYCODE_BUTTON_START -> 16
            KEYCODE_BUTTON_SELECT -> 32
            KEYCODE_BUTTON_THUMBL -> 64
            KEYCODE_BUTTON_THUMBR -> 128
            KEYCODE_BUTTON_L1 -> 256
            KEYCODE_BUTTON_R1 -> 512
            KEYCODE_BUTTON_A -> 4096
            KEYCODE_BUTTON_B -> 8192
            KEYCODE_BUTTON_X -> 16384
            KEYCODE_BUTTON_Y -> 32768
            KEYCODE_BUTTON_L2, KEYCODE_BUTTON_R2 -> 0
            else -> return false
        }
        if (!claim(e.deviceId,target)) return false
        if (e.keyCode == KEYCODE_BUTTON_A && e.action == KeyEvent.ACTION_DOWN && e.repeatCount == 0) target.probe.button(e.eventTime)
        val pressed = e.action == KeyEvent.ACTION_DOWN && !e.isCanceled
        target.controller {
            when(e.keyCode) {
                KEYCODE_BUTTON_L2 -> digitalL = pressed
                KEYCODE_BUTTON_R2 -> digitalR = pressed
                else -> pad.setButton(mask,pressed)
            }
        }
        return true
    }
    fun move(e: MotionEvent, target: UdpTransport): Boolean {
        if (!e.isFromSource(InputDevice.SOURCE_JOYSTICK) || e.actionMasked != MotionEvent.ACTION_MOVE) return false
        val device = e.device ?: return false
        if (!claim(e.deviceId,target)) return false
        fun range(id: Int) = device.getMotionRange(id,e.source) ?: device.getMotionRange(id)
        fun stick(id: Int, invert: Boolean = false): Short {
            val value = e.getAxisValue(id) * (if(invert) -1 else 1)
            return axis(value,1f,(range(id)?.flat ?: 0f).coerceIn(.06f,.35f))
        }
        fun trigger(id: Int): Int {
            val r = range(id) ?: return 0
            if (r.range <= 0f) return 0
            return (((e.getAxisValue(id)-r.min)/r.range).coerceIn(0f,1f)*255).roundToInt()
        }
        val zPair = range(AXIS_Z) != null && range(AXIS_RZ) != null
        target.controller {
            pad.thumbLX = stick(AXIS_X)
            pad.thumbLY = stick(AXIS_Y,true)
            pad.thumbRX = stick(if(zPair) AXIS_Z else AXIS_RX)
            pad.thumbRY = stick(if(zPair) AXIS_RZ else AXIS_RY,true)
            pad.leftTrigger = maxOf(trigger(AXIS_LTRIGGER),trigger(AXIS_BRAKE))
            pad.rightTrigger = maxOf(trigger(AXIS_RTRIGGER),trigger(AXIS_GAS))
            hat = hatBits(e.getAxisValue(AXIS_HAT_X),e.getAxisValue(AXIS_HAT_Y))
        }
        return true
    }
}


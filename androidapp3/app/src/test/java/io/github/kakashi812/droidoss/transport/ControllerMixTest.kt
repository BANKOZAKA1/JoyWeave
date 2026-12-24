package io.github.kakashi812.droidoss.transport
import org.junit.Test
import org.junit.Assert.*
import io.github.kakashi812.droidoss.protocol.PadState

class ControllerMixTest {
    @Test fun simultaneous() {
        val c = ControllerMix()
        val t = PadState()
        t.buttons = 4096
        c.pad.buttons = 4096 or 8192
        c.hat = hatBits(-1f,-1f)
        assertEquals(12293,c.combine(t).buttons)
        t.reset()
        assertEquals(12293,c.combine(t).buttons)
        c.pad.buttons = 0
        assertEquals(5,c.combine(t).buttons)
        assertEquals(10,hatBits(1f,1f))
        assertEquals(0,hatBits(0f,0f))
    }
    @Test fun unplug() {
        val c = ControllerMix()
        val t = PadState().apply { rightTrigger=70; buttons=16 }
        c.pad.thumbLY = 32767
        c.pad.rightTrigger = 180
        c.digitalL = true
        assertEquals(255,c.combine(t).leftTrigger)
        assertEquals(180,c.combine(t).rightTrigger)
        c.reset()
        assertEquals(0,c.combine(t).thumbLY.toInt())
        assertEquals(0,c.combine(t).leftTrigger)
        assertEquals(70,c.combine(t).rightTrigger)
        assertEquals(16,c.combine(t).buttons)
    }
    @Test fun aimAndStick() {
        val c = ControllerMix()
        c.pad.thumbRX = 31000
        val p = c.combine(PadState())
        val m = MotionMix()
        m.set(false,4000,-500,100)
        m.write(p,101) {
            assertEquals(32767,p.thumbRX.toInt())
            assertEquals(-500,p.thumbRY.toInt())
            20
        }
        assertEquals(31000,p.thumbRX.toInt())
    }
}

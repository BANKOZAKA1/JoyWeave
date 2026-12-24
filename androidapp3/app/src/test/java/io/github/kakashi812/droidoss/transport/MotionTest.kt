package io.github.kakashi812.droidoss.transport

import io.github.kakashi812.droidoss.protocol.PadState
import org.junit.Test
import org.junit.Assert.*

class MotionTest {
    @Test fun centerAndTurn() {
        val flat = floatArrayOf(1f,0f,0f,0f,1f,0f,0f,0f,1f)
        val right = floatArrayOf(0f,1f,0f,-1f,0f,0f,0f,0f,1f)
        assertEquals(0f,wheel(right,right),0.001f)
        assertTrue(wheel(flat,right)>1.5f)
        assertTrue(wheel(right,flat)<-1.5f)
    }
    @Test fun limits() {
        assertEquals(0,axis(.01f,1f,.02f).toInt())
        assertEquals(-32767,axis(-2f,1f,.02f).toInt())
        assertEquals(32767,axis(2f,1f,.02f).toInt())
    }
    @Test fun touchRestoredAndTimeout() {
        val p=PadState().apply { thumbLX=200; thumbRX=400; buttons=42 }
        val mix=MotionMix()
        mix.set(true,32767,0,10)
        mix.write(p,20) { assertEquals(32767,p.thumbLX.toInt()); 20 }
        assertEquals(200,p.thumbLX.toInt())
        mix.set(false,50,-200,30)
        mix.write(p,40) {
            assertEquals(450,p.thumbRX.toInt())
            assertEquals(-200,p.thumbRY.toInt())
            assertEquals(42,p.buttons)
            20
        }
        mix.write(p,200000000) { assertEquals(400,p.thumbRX.toInt()); 20 }
    }
}

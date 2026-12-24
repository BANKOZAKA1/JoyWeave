package io.github.kakashi812.droidoss.ui

import android.hardware.*
import android.view.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kakashi812.droidoss.transport.*

@Composable
internal fun GyroBar(link: UdpTransport, modifier: Modifier) {
    val view = LocalView.current
    val manager = remember { view.context.getSystemService(SensorManager::class.java) } ?: return
    val gyro = remember { manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }
    val pose = remember { manager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        ?: manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    var mode by remember(link) { mutableIntStateOf(0) }
    var gain by remember { mutableIntStateOf(2) }
    var zero by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    val sensor = when(mode) { 1 -> pose; 2 -> gyro; else -> null }
    DisposableEffect(link, sensor, zero) {
        var ready = false
        val base = FloatArray(9)
        val matrix = FloatArray(9)
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            override fun onSensorChanged(e: SensorEvent) {
                val scale = gain / 2f
                if (e.sensor.type != Sensor.TYPE_GYROSCOPE) {
                    SensorManager.getRotationMatrixFromVector(matrix,e.values)
                    if (!ready) { matrix.copyInto(base); ready = true }
                    link.gyro(true,axis(wheel(base,matrix),0.7854f/scale,0.035f),0)
                } else {
                    val a = e.values[0]
                    val b = e.values[1]
                    val rotation = view.display?.rotation
                    val pitch = when(rotation) {
                        Surface.ROTATION_90 -> b
                        Surface.ROTATION_180 -> -a
                        Surface.ROTATION_270 -> -b
                        else -> a
                    }
                    val yaw = when(rotation) {
                        Surface.ROTATION_90 -> -a
                        Surface.ROTATION_180 -> -b
                        Surface.ROTATION_270 -> a
                        else -> b
                    }
                    val gx = axis(-yaw,2f/scale,0.025f)
                    val gy = axis(pitch,2f/scale,0.025f)
                    link.gyro(false,gx,gy)
                    link.probe.sample(gx,gy,e.timestamp)
                }
            }
        }
        failed = sensor != null && !manager.registerListener(listener,sensor,10000)
        onDispose {
            manager.unregisterListener(listener)
            link.gyro(false,0,0)
        }
    }
    Row(modifier.background(Color(0xEE192637))) {
        val title = when {
            failed -> "Sensor error"
            pose == null && gyro == null -> "No sensor"
            mode == 1 -> "Steer"
            mode == 2 -> "Aim"
            else -> "Gyro Off"
        }
        Text(title, color=Color(0xFF6FFFE1), fontSize=14.sp, modifier=Modifier.clickable {
            mode = when {
                mode == 0 && pose != null -> 1
                mode != 2 && gyro != null -> 2
                else -> 0
            }
        }.padding(10.dp))
        if (mode != 0) {
            Text("${gain/2f}×", color=Color.White, fontSize=14.sp,
                modifier=Modifier.clickable { gain = gain%4+1 }.padding(10.dp))
            if (mode == 1) Text("Center", color=Color.White, fontSize=14.sp,
                modifier=Modifier.clickable { zero++ }.padding(10.dp))
        }
    }
}


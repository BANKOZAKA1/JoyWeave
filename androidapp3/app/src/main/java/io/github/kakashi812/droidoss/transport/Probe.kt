package io.github.kakashi812.droidoss.transport
import android.os.SystemClock
import java.net.*
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

internal class Probe(val server: InetAddress) {
    private val events = LinkedBlockingQueue<String>(128)
    @Volatile private var live = true
    private var armed = true
    fun button(time: Long) {
        val t = SystemClock.elapsedRealtimeNanos() - (SystemClock.uptimeMillis()-time)*1000000L
        events.offer("A $t")
    }
    fun sample(x: Short,y: Short,t: Long) {
        val size = maxOf(kotlin.math.abs(x.toInt()),kotlin.math.abs(y.toInt()))
        if (size < 1500) armed = true
        if (armed && size >= 9000) {
            armed=false
            events.offer("G $t")
        }
    }
    fun close(){ live=false }
    fun start() {
        kotlin.concurrent.thread(isDaemon=true,name="latency-probe") {
            try {
                DatagramSocket().use { sock ->
                    sock.connect(server,48739)
                    sock.soTimeout=65
                    fun send(s:String) {
                        val b=s.toByteArray()
                        sock.send(DatagramPacket(b,b.size,server,48739))
                    }
                    val reply=DatagramPacket(ByteArray(128),128)
                    var next=0L
                    while(live) {
                        try {
                            if (SystemClock.elapsedRealtimeNanos()>=next) {
                                val a=SystemClock.elapsedRealtimeNanos()
                                next=a+200000000L
                                send("P $a")
                                reply.length=128
                                sock.receive(reply)
                                val d=SystemClock.elapsedRealtimeNanos()
                                val msg=String(reply.data,0,reply.length)
                                if(msg.startsWith("R $a "))send("S "+msg.substring(2)+" $d")
                            }
                            events.poll(15,TimeUnit.MILLISECONDS)?.let {send(it)}
                        } catch (_:java.io.IOException) {Thread.sleep(30)}
                    }
                }
            } catch (_:java.io.IOException) {}
        }
    }
}

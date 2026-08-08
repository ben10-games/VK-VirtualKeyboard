package com.vk.keyboard

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.LinkedBlockingQueue

/**
 * VKConnectionManager
 *
 * Singleton that owns the network connection to the Windows PC companion.
 * Both MainActivity (connect/disconnect button) and VKInputMethodService
 * (sending key events while typing) talk to this same object.
 *
 * Key events are placed on a queue and sent by a single dedicated
 * background thread, strictly in order -- this guarantees keystrokes
 * arrive on the PC in the same order they were typed, even under fast
 * typing, since Android's UI thread never blocks waiting on the network.
 *
 * Protocol matches network_server.py on the Windows side exactly:
 * newline-delimited JSON, e.g. {"type":"key","code":"a","shift":false}
 */
object VKConnectionManager {

    @Volatile
    var isConnected: Boolean = false
        private set

    private var socket: Socket? = null
    private var writer: BufferedWriter? = null
    private var senderThread: Thread? = null
    private var connectThread: Thread? = null

    private val sendQueue = LinkedBlockingQueue<String>()
    private val mainHandler = Handler(Looper.getMainLooper())

    // status values: "connecting", "connected", "disconnected", "error"
    private var statusListener: ((status: String, detail: String?) -> Unit)? = null

    fun setStatusListener(listener: (status: String, detail: String?) -> Unit) {
        statusListener = listener
    }

    fun connect(ip: String, port: Int) {
        disconnect()

        connectThread = Thread {
            try {
                notifyStatus("connecting", null)
                val s = Socket()
                s.connect(InetSocketAddress(ip, port), 5000)
                s.tcpNoDelay = true

                socket = s
                writer = BufferedWriter(OutputStreamWriter(s.getOutputStream(), "UTF-8"))
                isConnected = true
                notifyStatus("connected", ip)

                startSenderThread()
            } catch (e: Exception) {
                isConnected = false
                notifyStatus("error", e.message ?: "Connection failed")
            }
        }
        connectThread?.start()
    }

    fun disconnect() {
        isConnected = false
        sendQueue.clear()
        senderThread?.interrupt()
        senderThread = null

        try { writer?.close() } catch (e: Exception) { }
        try { socket?.close() } catch (e: Exception) { }
        writer = null
        socket = null

        notifyStatus("disconnected", null)
    }

    fun sendKeyEvent(code: String, shift: Boolean = false) {
        if (!isConnected) return
        val json = JSONObject()
        json.put("type", "key")
        json.put("code", code)
        json.put("shift", shift)
        sendQueue.offer(json.toString())
    }

    private fun startSenderThread() {
        senderThread = Thread {
            try {
                while (isConnected) {
                    val line = sendQueue.take()
                    writer?.let {
                        it.write(line)
                        it.write("\n")
                        it.flush()
                    }
                }
            } catch (e: InterruptedException) {
                // Normal shutdown path via disconnect()
            } catch (e: Exception) {
                isConnected = false
                notifyStatus("error", e.message ?: "Connection lost")
            }
        }
        senderThread?.start()
    }

    private fun notifyStatus(status: String, detail: String?) {
        mainHandler.post {
            statusListener?.invoke(status, detail)
        }
    }
}

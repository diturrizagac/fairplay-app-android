package com.iturrizaga.fairplay

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.ServerSocket
import java.net.URL
import kotlin.concurrent.thread

/** HttpTransport sends PATCH through HttpURLConnection, which only Android's version accepts. */
@RunWith(AndroidJUnit4::class)
class HttpPatchTest {
    @Test
    fun patchReachesTheServerWithItsBody() {
        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { server ->
            var received = ""
            val worker = thread {
                server.accept().use { socket ->
                    val reader = socket.getInputStream().bufferedReader()
                    received = reader.readLine()
                    var length = 0
                    while (true) {
                        val line = reader.readLine()
                        if (line.isEmpty()) break
                        if (line.startsWith("Content-Length", ignoreCase = true)) length = line.substringAfter(":").trim().toInt()
                    }
                    received += " " + CharArray(length).also { reader.read(it) }.concatToString()
                    socket.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 2\r\nConnection: close\r\n\r\n{}".toByteArray())
                }
            }
            val connection = URL("http://127.0.0.1:${server.localPort}/teams").openConnection() as HttpURLConnection
            connection.requestMethod = "PATCH"
            connection.doOutput = true
            connection.outputStream.use { it.write("{\"a\":1}".toByteArray()) }
            assertEquals(200, connection.responseCode)
            worker.join(5_000)
            assertEquals("PATCH /teams HTTP/1.1 {\"a\":1}", received)
        }
    }
}

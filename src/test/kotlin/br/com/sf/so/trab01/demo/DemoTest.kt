package br.com.sf.so.trab01.demo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URI
import kotlin.random.Random

class DemoTest {

    @Test(timeout = 20_000)
    fun traceWithLockKeepsEveryNumberAndSortsThem() {
        val trace = trace(perFile = 3, threads = 4, useLock = true, random = Random(42))

        assertEquals(30, trace.list.size)
        assertEquals(30, trace.read.count { it.value != null })
        val last = trace.sort.last()
        assertEquals(0, last.offset)
        assertEquals(trace.list.sorted(), last.values)
    }

    @Test(timeout = 20_000)
    fun traceWithoutLockLosesNumbers() {
        val trace = trace(perFile = 3, threads = 4, useLock = false, random = Random(42))

        // Ten threads read the same head in each of the three rounds, so one number per round survives
        assertEquals(3, trace.list.size)
        assertEquals(trace.list.sorted(), trace.sort.last().values)
    }

    @Test(timeout = 20_000)
    fun serverAnswersThePageAndTheTrace() {
        val server = startDemoServer(0)
        try {
            val base = "http://localhost:${server.address.port}"

            assertTrue(get("$base/").contains("<title>"))
            assertTrue(get("$base/api/trace?perFile=2&threads=2").startsWith("""{"expected":20,"""))
        } finally {
            server.stop(0)
        }
    }

    private fun get(url: String): String {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 10_000
        return connection.inputStream.bufferedReader().use { it.readText() }
    }
}

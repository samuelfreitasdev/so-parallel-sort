package br.com.sf.so.trab01.data

import br.com.sf.so.trab01.collection.LinkedList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException
import java.util.concurrent.locks.ReentrantLock

class DataReaderTest {

    private val list = LinkedList()
    private val lock = ReentrantLock()

    @Test(timeout = 5_000)
    fun addsOneNumberPerLine() {
        "5\n-1\n5\n".reader().buffered().readInto(list, lock)

        assertEquals(listOf(5, -1, 5), list.values().toList())
    }

    @Test(timeout = 5_000)
    fun skipsBlankLinesAndSpaces() {
        "1\n\n  2 \n\n".reader().buffered().readInto(list, lock)

        assertEquals(listOf(2, 1), list.values().toList())
    }

    @Test(timeout = 5_000)
    fun closesTheReader() {
        val reader = "1\n".reader().buffered()

        reader.readInto(list, lock)

        assertThrows(IOException::class.java) { reader.readLine() }
    }

    @Test(timeout = 5_000)
    fun failsOnAnInvalidLineKeepingWhatWasRead() {
        assertThrows(NumberFormatException::class.java) {
            "1\nabc\n2\n".reader().buffered().readInto(list, lock)
        }

        assertEquals(listOf(1), list.values().toList())
    }
}

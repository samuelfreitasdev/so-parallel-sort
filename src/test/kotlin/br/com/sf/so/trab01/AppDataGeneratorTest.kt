package br.com.sf.so.trab01

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AppDataGeneratorTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test(timeout = 10_000)
    fun writesTheAskedAmountInEveryFile() {
        generateData(100, folder.root)

        assertEquals(FILES_NUMBER, folder.root.list()!!.size)
        repeat(FILES_NUMBER) { index ->
            val numbers = inputFile(index, folder.root).readLines().map { it.toInt() }
            assertEquals(100, numbers.size)
            assertTrue(numbers.all { it in 0 until 1_000_000 })
        }
    }
}

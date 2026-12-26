package br.com.sf.so.trab01.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ReadStrategyTest {

    private val sources = List(10) { thread -> List(5_000) { thread * 5_000 + it } }

    @Test(timeout = 30_000)
    fun everyStrategyKeepsEveryNumber() {
        for (strategy in ReadStrategy.entries) {
            repeat(5) {
                val list = strategy.read(sources)

                assertEquals(strategy.name, 50_000, list.size)
                assertArrayEquals(strategy.name, IntArray(50_000) { it }, list.values().sorted().toList().toIntArray())
            }
        }
    }

    @Test(timeout = 5_000)
    fun emptySourcesGiveAnEmptyList() {
        for (strategy in ReadStrategy.entries) {
            val list = strategy.read(List(3) { emptyList() })

            assertEquals(strategy.name, 0, list.values().count())
        }
    }

    @Test(timeout = 5_000)
    fun aFailingSourceReachesTheCaller() {
        val failing = Iterable<Int> { throw IllegalStateException("broken") }

        for (strategy in ReadStrategy.entries) {
            assertThrows(strategy.name, IllegalStateException::class.java) { strategy.read(listOf(failing, listOf(1))) }
        }
    }
}

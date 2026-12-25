package br.com.sf.so.trab01

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import kotlin.random.Random


internal class ParallelMergeSortTest {

    @Test(timeout = 30_000)
    fun sortsWithEveryThreadCount() {
        for (threads in 0..20) {
            assertSorts(randomValues(10_000), threads)
        }
    }

    @Test(timeout = 30_000)
    fun sortsLargeListWithoutStackOverflow() {
        for (threads in listOf(1, 8)) {
            assertSorts(randomValues(1_000_000), threads)
        }
    }

    @Test(timeout = 30_000)
    fun sortsSmallAndRepeatedValues() {
        for (threads in listOf(1, 8)) {
            assertSorts(intArrayOf(), threads)
            assertSorts(intArrayOf(7), threads)
            assertSorts(intArrayOf(2, 1), threads)
            assertSorts(IntArray(5_000) { it % 3 }, threads)
        }
    }

    private fun randomValues(size: Int): IntArray {
        val random = Random(42)
        return IntArray(size) { random.nextInt(0, 1_000_000) }
    }

    private fun assertSorts(values: IntArray, threads: Int) {
        val list = LinkedList()
        values.forEach { list.push(it) }

        ParallelMergeSort.sort(list, threads)

        val result = generateSequence(list.head) { it.next }.map { it.value }.toList().toIntArray()
        assertArrayEquals("threads=$threads", values.sortedArray(), result)
    }
}

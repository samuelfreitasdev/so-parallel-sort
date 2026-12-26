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

    /** Large enough for the parallel merge, with shapes that make its cuts uneven or empty. */
    @Test(timeout = 30_000)
    fun parallelMergeHandlesUnevenPieces() {
        val size = 200_000
        val random = Random(7)
        val shapes = listOf(
            IntArray(size) { it },
            IntArray(size) { size - it },
            IntArray(size) { 5 },
            IntArray(size) { it % 2 },
            IntArray(size) { if (it < size / 2) random.nextInt(0, 10) else random.nextInt(1_000, 2_000) },
            IntArray(size) { if (random.nextInt(100) == 0) random.nextInt() else 42 }
        )
        for (values in shapes) {
            for (threads in listOf(2, 7, 16)) {
                assertSorts(values, threads)
            }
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

        val result = list.values().toList().toIntArray()
        assertArrayEquals("threads=$threads", values.sortedArray(), result)
    }
}

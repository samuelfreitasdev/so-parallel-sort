package br.com.sf.so.trab01.demo

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import kotlin.random.Random
import kotlin.time.DurationUnit
import kotlin.time.measureTime

private val THREADS = listOf(1) + (2..20 step 2)

/** Median sorting time, in milliseconds, for each thread count, after a warm-up. */
fun benchmark(size: Int, runs: Int = 5): List<Pair<Int, Double>> {
    fun time(threads: Int): Double {
        val random = Random(42)
        val list = LinkedList()
        repeat(size) { list.push(random.nextInt()) }
        return measureTime { ParallelMergeSort.sort(list, threads) }.toDouble(DurationUnit.MILLISECONDS)
    }

    repeat(runs) {
        time(1)
        time(4)
    }

    return THREADS.map { threads -> threads to List(runs) { time(threads) }.sorted()[runs / 2] }
}

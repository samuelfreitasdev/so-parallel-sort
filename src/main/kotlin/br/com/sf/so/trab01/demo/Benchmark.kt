package br.com.sf.so.trab01.demo

import br.com.sf.so.trab01.FILES_NUMBER
import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import br.com.sf.so.trab01.data.ReadStrategy
import java.io.File
import java.util.Arrays
import java.util.concurrent.ForkJoinPool
import kotlin.random.Random
import kotlin.time.DurationUnit
import kotlin.time.measureTime

private val THREADS = listOf(1) + (2..20 step 2)
internal val BENCHMARK_SIZES = listOf(10_000, 100_000, 1_000_000)

/** Median milliseconds to sort the linked list, and to sort the same numbers through an array. */
data class Row(val threads: Int, val millis: Double, val arrayMillis: Double)

/** Median milliseconds for ten threads to fill one list. */
data class StrategyRow(val strategy: ReadStrategy, val millis: Double)

/** Median times of every [ReadStrategy], with numbers already in memory, so that no file reading is measured. */
fun strategyBenchmark(perThread: Int = 100_000, runs: Int = 5): List<StrategyRow> {
    val random = Random(42)
    val sources = List(FILES_NUMBER) { List(perThread) { random.nextInt() } }
    fun time(strategy: ReadStrategy) =
        measureTime { check(strategy.read(sources).size == perThread * FILES_NUMBER) }.toDouble(DurationUnit.MILLISECONDS)

    repeat(runs) { ReadStrategy.entries.forEach(::time) }
    return ReadStrategy.entries.map { strategy -> StrategyRow(strategy, median(runs) { time(strategy) }) }
}

@JvmName("strategiesToJson")
internal fun List<StrategyRow>.toJson() = joinToString(",", "[", "]") {
    """{"strategy":"${it.strategy}","millis":${it.millis}}"""
}

/** Median times for each thread count, after a warm-up. */
fun benchmark(size: Int, runs: Int = 5): List<Row> {
    repeat(runs) {
        listTime(size, 1)
        listTime(size, 4)
        arrayTime(size, 4)
    }

    return THREADS.map { threads ->
        Row(threads, median(runs) { listTime(size, threads) }, median(runs) { arrayTime(size, threads) })
    }
}

private fun median(runs: Int, measure: () -> Double) = List(runs) { measure() }.sorted()[runs / 2]

private fun randomList(size: Int): LinkedList {
    val random = Random(42)
    val list = LinkedList()
    repeat(size) { list.push(random.nextInt()) }
    return list
}

private fun listTime(size: Int, threads: Int): Double {
    val list = randomList(size)
    return measureTime { ParallelMergeSort.sort(list, threads) }.toDouble(DurationUnit.MILLISECONDS)
}

/** The comparison: copy the list to an array, sort it with the JDK and build a list again. */
private fun arrayTime(size: Int, threads: Int): Double {
    val list = randomList(size)
    return measureTime {
        val array = IntArray(list.size)
        list.values().forEachIndexed { index, value -> array[index] = value }

        val pool = ForkJoinPool(threads)
        try {
            pool.submit { Arrays.parallelSort(array) }.join()
        } finally {
            pool.shutdown()
        }

        val sorted = LinkedList()
        for (index in array.indices.reversed()) sorted.push(array[index])
        check(sorted.size == size)
    }.toDouble(DurationUnit.MILLISECONDS)
}

internal fun List<Row>.toJson() = joinToString(",", "[", "]") {
    """{"threads":${it.threads},"millis":${it.millis},"arrayMillis":${it.arrayMillis}}"""
}

/** Measures every size and records the results, which the static site shows. */
fun main(args: Array<String>) {
    val cores = Runtime.getRuntime().availableProcessors()
    val sizes = BENCHMARK_SIZES.joinToString(",") { size ->
        val rows = benchmark(size, runs = 11)
        println("$size numbers")
        rows.forEach { println("%4d threads | list %8.2f ms | array %8.2f ms".format(it.threads, it.millis, it.arrayMillis)) }
        """"$size":${rows.toJson()}"""
    }
    val strategies = strategyBenchmark(runs = 11)
    strategies.forEach { println("%-18s %8.2f ms".format(it.strategy, it.millis)) }
    val json = """{"cores":$cores,"java":"${System.getProperty("java.version")}","sizes":{$sizes},"strategies":${strategies.toJson()}}"""
    args.firstOrNull()?.let { File(it).writeText(json + "\n") }
}

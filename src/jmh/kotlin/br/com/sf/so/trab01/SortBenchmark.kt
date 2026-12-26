package br.com.sf.so.trab01

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import br.com.sf.so.trab01.data.ReadStrategy
import org.openjdk.jmh.annotations.Benchmark
import org.openjdk.jmh.annotations.BenchmarkMode
import org.openjdk.jmh.annotations.Level
import org.openjdk.jmh.annotations.Mode
import org.openjdk.jmh.annotations.OutputTimeUnit
import org.openjdk.jmh.annotations.Param
import org.openjdk.jmh.annotations.Scope
import org.openjdk.jmh.annotations.Setup
import org.openjdk.jmh.annotations.State
import java.util.concurrent.TimeUnit
import kotlin.random.Random

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
open class SortBenchmark {

    @Param("10000", "1000000")
    var size = 0

    @Param("1", "8")
    var threads = 0

    private lateinit var numbers: List<Int>
    private lateinit var list: LinkedList

    // Sorting changes the list, so each invocation gets a new one. Invocations take long enough for this level.
    @Setup(Level.Invocation)
    fun newList() {
        if (!::numbers.isInitialized) {
            val random = Random(42)
            numbers = List(size) { random.nextInt() }
        }
        list = ReadStrategy.LIST_PER_THREAD.read(listOf(numbers))
    }

    @Benchmark
    fun sort(): LinkedList {
        ParallelMergeSort.sort(list, threads)
        return list
    }
}

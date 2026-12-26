package br.com.sf.so.trab01

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.data.ReadStrategy
import org.openjdk.jmh.annotations.Benchmark
import org.openjdk.jmh.annotations.BenchmarkMode
import org.openjdk.jmh.annotations.Mode
import org.openjdk.jmh.annotations.OutputTimeUnit
import org.openjdk.jmh.annotations.Param
import org.openjdk.jmh.annotations.Scope
import org.openjdk.jmh.annotations.State
import java.util.concurrent.TimeUnit

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
open class ReadBenchmark {

    @Param("LOCK_PER_NUMBER", "LIST_PER_THREAD", "COMPARE_AND_SET", "PRODUCER_CONSUMER")
    lateinit var strategy: ReadStrategy

    private val sources = List(FILES_NUMBER) { file -> List(100_000) { file + it } }

    @Benchmark
    fun read(): LinkedList = strategy.read(sources)
}

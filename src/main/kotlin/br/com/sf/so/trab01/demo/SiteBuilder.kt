package br.com.sf.so.trab01.demo

import java.io.File
import kotlin.random.Random

private val PER_FILE = listOf(2, 3, 4, 6)
private val TRACE_THREADS = listOf(1, 2, 4, 8)

/**
 * Builds the static version of the demo, which replays recorded runs, for hosting without a server.
 * Arguments: the output folder and the folder with the figures.
 */
fun main(args: Array<String>) {
    val output = File(args[0])
    val figures = File(args[1])
    output.deleteRecursively()
    val data = File(output, "data").apply { mkdirs() }

    fun resource(name: String) = object {}.javaClass.getResource("/demo/$name")!!.readText()

    val page = resource("index.html").replace("""content="server"""", """content="static"""")
    File(output, "index.html").writeText(page)
    File(data, "benchmark.json").writeText(resource("benchmark.json"))

    for (perFile in PER_FILE) for (threads in TRACE_THREADS) for (lock in listOf(true, false)) {
        val trace = trace(perFile, threads, lock, Random(perFile * 100 + threads))
        File(data, "trace-$perFile-$threads-$lock.json").writeText(trace.toJson())
    }

    figures.copyRecursively(File(output, "images"))
    println("Site in $output")
}

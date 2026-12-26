package br.com.sf.so.trab01

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import br.com.sf.so.trab01.data.inParallel
import br.com.sf.so.trab01.data.readInto
import br.com.sf.so.trab01.data.writeTo
import java.io.File
import java.util.concurrent.locks.ReentrantLock
import kotlin.time.DurationUnit
import kotlin.time.measureTime

const val FILES_NUMBER = 10

/** 1, 2, 4 ... 20, as the assignment asks. */
private val THREAD_COUNTS = listOf(1) + (2..20 step 2)

/** Sorts per thread count: the reported time is their median. */
private const val RUNS = 5

/**
 * The assignment places the input files in the program's directory. They are read from there when present, and
 * otherwise from input/, where `make data` writes them.
 */
internal fun inputDirectory(programDirectory: File = File(".")): File =
    if (File(programDirectory, "arquivo0.txt").isFile) programDirectory else File(programDirectory, "input")

val INPUT_DIR = inputDirectory()

fun inputFile(index: Int, directory: File = INPUT_DIR) = File(directory, "arquivo$index.txt")

fun main() {
    println("Starting...")

    // The first sorts would include the time the JVM takes to compile the code
    val warmUp = readFiles()
    repeat(RUNS * 2) { ParallelMergeSort.sort(warmUp.copy(), 4) }

    val report = THREAD_COUNTS.associateWith { run(it) }

    println("REPORT\n")
    println("%10s | %s ".format("Threads", "Median of $RUNS sorts"))
    report.forEach { (threads, millis) -> println("%10d | %8.2f ms ".format(threads, millis)) }
}

/** Reads, sorts and writes the numbers, returning the sorting time in milliseconds. */
internal fun run(threads: Int, inputDir: File = INPUT_DIR, output: File = File("output.txt")): Double {
    println("================================")
    println("Using $threads on sort thread pool")
    println()

    println("Reading files.")
    val list = readFiles(inputDir)
    println("Read ${list.size} numbers")

    println("Starting list sort")
    val millis = timedSort(list, threads)
    println("The sorting takes %.2f Milliseconds.".format(millis))

    println("Writing sorted numbers in a file")
    list.writeTo(output)

    println("================================")
    println()

    return millis
}

/** Sorts [list] and returns the median time, in milliseconds, of [runs] sorts of the same numbers. */
internal fun timedSort(list: LinkedList, threads: Int, runs: Int = RUNS): Double {
    fun time(numbers: LinkedList) =
        measureTime { ParallelMergeSort.sort(numbers, threads) }.toDouble(DurationUnit.MILLISECONDS)

    // Every run but the last sorts a copy, so [list] is sorted only once, from the order it was read
    val times = List(runs - 1) { time(list.copy()) } + time(list)
    return times.sorted()[runs / 2]
}

/** Reads every input file into the same list, one thread per file. */
internal fun readFiles(directory: File = INPUT_DIR): LinkedList {
    val list = LinkedList()
    val lock = ReentrantLock()

    // Opened before the threads start, so a missing file stops the program
    val readers = List(FILES_NUMBER) { inputFile(it, directory).bufferedReader() }
    inParallel(FILES_NUMBER) {
        try {
            readers[it].readInto(list, lock)
        } catch (e: NumberFormatException) {
            throw NumberFormatException("${inputFile(it, directory).name}, ${e.message}")
        }
    }

    return list
}

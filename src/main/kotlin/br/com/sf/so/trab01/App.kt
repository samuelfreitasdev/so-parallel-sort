package br.com.sf.so.trab01

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import br.com.sf.so.trab01.data.readInto
import br.com.sf.so.trab01.data.writeTo
import java.io.File
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.time.measureTime

const val FILES_NUMBER = 10

/** 1, 2, 4 ... 20, as the assignment asks. */
private val THREAD_COUNTS = listOf(1) + (2..20 step 2)

val INPUT_DIR = File("input")

fun inputFile(index: Int, directory: File = INPUT_DIR) = File(directory, "arquivo$index.txt")

fun main() {
    println("Starting...")

    val report = THREAD_COUNTS.associateWith { run(it) }

    println("REPORT\n")
    println("%10s | %s ".format("Threads", "Duration"))
    report.forEach { (threads, millis) -> println("%10d | %5d ms ".format(threads, millis)) }
}

/** Reads, sorts and writes the numbers, returning the sorting time in milliseconds. */
internal fun run(threads: Int, inputDir: File = INPUT_DIR, output: File = File("output.txt")): Long {
    println("================================")
    println("Using $threads on sort thread pool")
    println()

    println("Reading files.")
    val list = readFiles(inputDir)
    println("Read ${list.size} numbers")

    println("Starting list sort")
    val millis = measureTime { ParallelMergeSort.sort(list, threads) }.inWholeMilliseconds
    println("The sorting takes $millis Milliseconds.")

    println("Writing sorted numbers in a file")
    list.writeTo(output)

    println("================================")
    println()

    return millis
}

/** Reads every input file into the same list, one thread per file. */
internal fun readFiles(directory: File = INPUT_DIR): LinkedList {
    val list = LinkedList()
    val lock = ReentrantLock()

    // Opened before the threads start, so a missing file stops the program
    val readers = List(FILES_NUMBER) { inputFile(it, directory).bufferedReader() }
    readers.map { thread { it.readInto(list, lock) } }.forEach { it.join() }

    return list
}

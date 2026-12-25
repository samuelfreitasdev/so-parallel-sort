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

fun inputFile(index: Int) = File("input/arquivo$index.txt")

fun main() {
    println("Starting...")

    val report = THREAD_COUNTS.associateWith(::run)

    println("REPORT\n")
    println("%10s | %s ".format("Threads", "Duration"))
    report.forEach { (threads, millis) -> println("%10d | %5d ms ".format(threads, millis)) }
}

/** Reads, sorts and writes the numbers, returning the sorting time in milliseconds. */
private fun run(threads: Int): Long {
    println("================================")
    println("Using $threads on sort thread pool")
    println()

    println("Reading files.")
    val list = readFiles()
    println("Read ${list.size} numbers")

    println("Starting list sort")
    val millis = measureTime { ParallelMergeSort.sort(list, threads) }.inWholeMilliseconds
    println("The sorting takes $millis Milliseconds.")

    println("Writing sorted numbers in a file")
    list.writeTo(File("output.txt"))

    println("================================")
    println()

    return millis
}

/** Reads every input file into the same list, one thread per file. */
private fun readFiles(): LinkedList {
    val list = LinkedList()
    val lock = ReentrantLock()

    // Opened before the threads start, so a missing file stops the program
    val readers = List(FILES_NUMBER) { inputFile(it).bufferedReader() }
    readers.map { thread { it.readInto(list, lock) } }.forEach { it.join() }

    return list
}

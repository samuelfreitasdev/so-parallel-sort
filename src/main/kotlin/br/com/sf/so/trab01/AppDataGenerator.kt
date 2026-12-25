package br.com.sf.so.trab01

import kotlin.random.Random

private const val ENTRIES_PER_FILE = 1_000

/** Writes the input files with [entries] random numbers each. */
fun generateData(entries: Int) {
    println("Generating data...")

    repeat(FILES_NUMBER) { index ->
        val file = inputFile(index)
        println("Build file '$file'.")

        file.bufferedWriter().use { writer ->
            repeat(entries) {
                writer.write(Random.nextInt(0, 1_000_000).toString())
                writer.newLine()
            }
        }
    }

    println("Finished.")
}

fun main() = generateData(ENTRIES_PER_FILE)

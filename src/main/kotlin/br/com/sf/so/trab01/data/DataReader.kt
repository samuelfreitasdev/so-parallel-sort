package br.com.sf.so.trab01.data

import br.com.sf.so.trab01.collection.LinkedList
import java.io.BufferedReader
import java.util.concurrent.locks.Lock
import kotlin.concurrent.withLock

/**
 * Adds one number per line to [list], which other threads share under [lock]. Blank lines are skipped and any other
 * line that is not an integer fails with its number. Closes the reader.
 */
fun BufferedReader.readInto(list: LinkedList, lock: Lock) {
    useLines { lines ->
        lines.forEachIndexed { index, line ->
            val text = line.trim()
            if (text.isNotEmpty()) {
                val number = text.toIntOrNull()
                    ?: throw NumberFormatException("line ${index + 1}: \"$line\" is not an integer")
                lock.withLock { list.push(number) }
            }
        }
    }
}

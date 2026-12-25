package br.com.sf.so.trab01.data

import br.com.sf.so.trab01.collection.LinkedList
import java.io.BufferedReader
import java.util.concurrent.locks.Lock
import kotlin.concurrent.withLock

/** Adds one number per line to [list], which other threads share under [lock]. Closes the reader. */
fun BufferedReader.readInto(list: LinkedList, lock: Lock) {
    useLines { lines ->
        lines.forEach { line ->
            val number = line.toInt()
            lock.withLock { list.push(number) }
        }
    }
}

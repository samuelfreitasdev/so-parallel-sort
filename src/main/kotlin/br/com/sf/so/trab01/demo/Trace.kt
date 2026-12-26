package br.com.sf.so.trab01.demo

import br.com.sf.so.trab01.FILES_NUMBER
import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import br.com.sf.so.trab01.data.readInto
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.ForkJoinWorkerThread
import java.util.concurrent.locks.Lock
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.random.Random

/** A thread waited for the lock, or added [value] to the list. */
data class ReadEvent(val thread: Int, val value: Int?)

data class SortEvent(val thread: Int, val merged: Boolean, val offset: Int, val values: List<Int>)

data class Trace(val expected: Int, val read: List<ReadEvent>, val list: List<Int>, val sort: List<SortEvent>)

/** Runs a small read and sort, recording what each thread did. Pauses are added so the threads overlap. */
fun trace(perFile: Int, threads: Int, useLock: Boolean, random: Random = Random.Default): Trace {
    val files = List(FILES_NUMBER) { List(perFile) { random.nextInt(0, 100) } }
    val events = ConcurrentLinkedQueue<ReadEvent>()
    val list = if (useLock) readWithLock(files, events) else readWithoutLock(files, events)
    val read = list.values().toList()

    return Trace(FILES_NUMBER * perFile, events.toList(), read, traceSort(list, threads))
}

private fun readWithLock(files: List<List<Int>>, events: MutableCollection<ReadEvent>): LinkedList {
    val list = LinkedList()
    val lock = ReentrantLock()

    files.mapIndexed { index, numbers ->
        // The same readInto the program uses, with a lock that records who holds it
        val recording = object : Lock by lock {
            override fun lock() {
                if (!lock.tryLock()) {
                    events.add(ReadEvent(index, null))
                    lock.lock()
                }
                Thread.sleep(1)
            }

            override fun unlock() {
                events.add(ReadEvent(index, list.head!!.value))
                lock.unlock()
            }
        }
        thread { numbers.joinToString("\n").reader().buffered().readInto(list, recording) }
    }.forEach { it.join() }

    return list
}

/**
 * Demo only: inserts without a lock. The barrier forces the bad interleaving, where every thread reads the same head
 * before any of them writes it, so the race condition shows up in every run.
 */
private fun readWithoutLock(files: List<List<Int>>, events: MutableCollection<ReadEvent>): LinkedList {
    val list = LinkedList()
    val allReadTheHead = CyclicBarrier(files.size)
    val allWroteTheHead = CyclicBarrier(files.size)

    files.mapIndexed { index, numbers ->
        thread {
            numbers.forEach { number ->
                val head = list.head
                allReadTheHead.await()
                list.head = LinkedList.Node(number, head)
                events.add(ReadEvent(index, number))
                allWroteTheHead.await()
            }
        }
    }.forEach { it.join() }

    return list
}

private fun traceSort(list: LinkedList, threads: Int): List<SortEvent> {
    // size is only updated by push, which the unsafe read does not use
    val copy = LinkedList()
    list.values().toList().asReversed().forEach { copy.push(it) }

    val events = ConcurrentLinkedQueue<SortEvent>()
    ParallelMergeSort.sort(copy, threads, ForkJoinPool.defaultForkJoinWorkerThreadFactory, minPiece = 2) { merged, offset, values ->
        val worker = (Thread.currentThread() as? ForkJoinWorkerThread)?.poolIndex ?: 0
        events.add(SortEvent(worker, merged, offset, values))
        Thread.sleep(5)
    }

    return events.toList()
}

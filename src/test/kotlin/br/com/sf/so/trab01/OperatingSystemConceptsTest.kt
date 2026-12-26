package br.com.sf.so.trab01

import br.com.sf.so.trab01.collection.LinkedList
import br.com.sf.so.trab01.collection.sort.ParallelMergeSort
import br.com.sf.so.trab01.data.readInto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.concurrent.withLock
import kotlin.random.Random

class OperatingSystemConceptsTest {

    /** Mutual exclusion: while one thread holds the lock, a reader cannot touch the list. */
    @Test(timeout = 10_000)
    fun readerWaitsForTheLock() {
        val list = LinkedList()
        val lock = ReentrantLock()
        lateinit var reader: Thread

        lock.withLock {
            reader = thread { "1\n".reader().buffered().readInto(list, lock) }
            while (!lock.hasQueuedThread(reader)) Thread.onSpinWait()

            assertEquals(0, list.size)
        }
        reader.join()

        assertEquals(1, list.size)
    }

    /**
     * Race condition: push reads the head and then replaces it. Without the lock, two threads can read the same head
     * and one number is lost. With the lock, nothing is lost. join makes the result visible to this thread.
     */
    @Test(timeout = 30_000)
    fun concurrentPushesWithTheLockLoseNothing() {
        val list = LinkedList()
        val lock = ReentrantLock()
        val start = CyclicBarrier(8)

        List(8) {
            thread {
                start.await()
                repeat(20_000) { number -> lock.withLock { list.push(number) } }
            }
        }.forEach { it.join() }

        assertEquals(160_000, list.size)
        assertEquals(160_000, list.values().count())
    }

    /** Thread pool: tasks are many more than threads, and the pool never goes past the number asked for. */
    @Test(timeout = 30_000)
    fun sortNeverCreatesMoreThreadsThanAsked() {
        for (threads in listOf(2, 4, 8)) {
            val created = AtomicInteger()
            val list = LinkedList()
            val random = Random(42)
            repeat(200_000) { list.push(random.nextInt()) }

            ParallelMergeSort.sort(list, threads, { pool ->
                created.incrementAndGet()
                ForkJoinPool.defaultForkJoinWorkerThreadFactory.newThread(pool)
            })

            assertTrue("threads=$threads created=${created.get()}", created.get() in 1..threads)
        }
    }
}

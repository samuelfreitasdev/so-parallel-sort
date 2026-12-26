package br.com.sf.so.trab01.data

import br.com.sf.so.trab01.collection.LinkedList
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.concurrent.withLock

private const val QUEUE_CAPACITY = 1024

// Outside the range of Int, so it cannot be mistaken for a number
private const val END = Long.MIN_VALUE

/** Ways for one thread per source to fill a single list. The order of the numbers is not defined. */
enum class ReadStrategy {
    /** What the program does: every number is inserted holding the lock. */
    LOCK_PER_NUMBER {
        override fun read(sources: List<Iterable<Int>>): LinkedList {
            val list = LinkedList()
            val lock = ReentrantLock()
            inParallel(sources.size) { index -> sources[index].forEach { lock.withLock { list.push(it) } } }
            return list
        }
    },

    /** Each thread builds its own chain and takes the lock only once, to attach it. */
    LIST_PER_THREAD {
        override fun read(sources: List<Iterable<Int>>): LinkedList {
            val list = LinkedList()
            val lock = ReentrantLock()
            inParallel(sources.size) { index ->
                var first: LinkedList.Node? = null
                var last: LinkedList.Node? = null
                var count = 0
                for (number in sources[index]) {
                    first = LinkedList.Node(number, first)
                    if (last == null) last = first
                    count++
                }
                if (first != null) lock.withLock { list.prepend(first, last!!, count) }
            }
            return list
        }
    },

    /** No lock: the new head is installed with compare-and-set, and tried again if another thread got there first. */
    COMPARE_AND_SET {
        override fun read(sources: List<Iterable<Int>>): LinkedList {
            val head = AtomicReference<LinkedList.Node?>()
            val last = AtomicReference<LinkedList.Node?>()
            val count = AtomicInteger()
            inParallel(sources.size) { index ->
                // Counted apart, so that the head is the only thing the threads compete for
                var added = 0
                for (number in sources[index]) {
                    val node = LinkedList.Node(number)
                    do {
                        node.next = head.get()
                    } while (!head.compareAndSet(node.next, node))
                    if (node.next == null) last.set(node)
                    added++
                }
                count.addAndGet(added)
            }
            val list = LinkedList()
            head.get()?.let { list.prepend(it, last.get()!!, count.get()) }
            return list
        }
    },

    /** The readers only produce numbers into a bounded queue; a single consumer builds the list. */
    PRODUCER_CONSUMER {
        override fun read(sources: List<Iterable<Int>>): LinkedList {
            val list = LinkedList()
            val queue = ArrayBlockingQueue<Long>(QUEUE_CAPACITY)
            val consumer = thread {
                generateSequence { queue.take().takeIf { it != END } }.forEach { list.push(it.toInt()) }
            }
            try {
                inParallel(sources.size) { index -> sources[index].forEach { queue.put(it.toLong()) } }
            } finally {
                queue.put(END)
                consumer.join()
            }
            return list
        }
    };

    /** Reads every source on its own thread into one list. */
    abstract fun read(sources: List<Iterable<Int>>): LinkedList
}

package br.com.sf.so.trab01.collection.sort

import br.com.sf.so.trab01.collection.LinkedList
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.ForkJoinPool.ForkJoinWorkerThreadFactory
import java.util.concurrent.RecursiveTask
import java.util.concurrent.TimeUnit

/** Told about each piece sorted or merged, by the thread that did it. Used by the demo; the timed runs have none. */
internal fun interface SortObserver {
    fun onStep(merged: Boolean, offset: Int, values: List<Int>)
}

class ParallelMergeSort private constructor(
    private val head: LinkedList.Node?,
    private val length: Int,
    private val sequentialThreshold: Int,
    private val offset: Int,
    private val observer: SortObserver?
) : RecursiveTask<LinkedList.Node?>() {

    override fun compute(): LinkedList.Node? {
        if (length <= sequentialThreshold) {
            return sortSequentially(head, length).also { notify(merged = false, it) }
        }

        val half = length / 2
        val secondHalf = splitAfter(head!!, half)

        val left = ParallelMergeSort(head, half, sequentialThreshold, offset, observer)
        left.fork()
        val right =
            ParallelMergeSort(secondHalf, length - half, sequentialThreshold, offset + half, observer).compute()

        return merge(left.join(), right).also { notify(merged = true, it) }
    }

    private fun notify(merged: Boolean, sorted: LinkedList.Node?) {
        observer?.onStep(merged, offset, generateSequence(sorted) { it.next }.map { it.value }.toList())
    }

    companion object {
        /** Below this size, creating more tasks costs more than it saves. */
        private const val MIN_PIECE = 1024

        /** More pieces than threads, so an idle thread can take work from a busy one. */
        private const val PIECES_PER_THREAD = 4

        /** Sorts [list] using at most [threads] threads. Values below 1 are treated as 1. */
        fun sort(list: LinkedList, threads: Int) =
            sort(list, threads, ForkJoinPool.defaultForkJoinWorkerThreadFactory)

        internal fun sort(
            list: LinkedList,
            threads: Int,
            factory: ForkJoinWorkerThreadFactory,
            minPiece: Int = MIN_PIECE,
            observer: SortObserver? = null
        ) {
            if (threads <= 1) {
                list.head = sortSequentially(list.head, list.size)
                observer?.onStep(false, 0, list.values().toList())
                return
            }

            val threshold = maxOf(list.size / (threads * PIECES_PER_THREAD), minPiece)
            val pool = newPool(threads, factory)
            try {
                list.head = pool.invoke(ParallelMergeSort(list.head, list.size, threshold, 0, observer))
            } finally {
                pool.shutdown()
            }
        }

        // The maximum size makes [threads] a hard limit: the pool never adds spare threads while tasks wait in join
        private fun newPool(threads: Int, factory: ForkJoinWorkerThreadFactory) = ForkJoinPool(
            threads, factory, null, false, threads, threads, 1, { true }, 60, TimeUnit.SECONDS
        )

        // Recursion depth is log2(length), so it does not overflow the stack
        private fun sortSequentially(head: LinkedList.Node?, length: Int): LinkedList.Node? {
            if (length <= 1) {
                return head
            }

            val half = length / 2
            val secondHalf = splitAfter(head!!, half)

            return merge(sortSequentially(head, half), sortSequentially(secondHalf, length - half))
        }

        /** Cuts the list after [count] nodes and returns the head of the rest. */
        private fun splitAfter(head: LinkedList.Node, count: Int): LinkedList.Node? {
            var last = head
            repeat(count - 1) { last = last.next!! }
            val rest = last.next
            last.next = null
            return rest
        }

        private fun merge(left: LinkedList.Node?, right: LinkedList.Node?): LinkedList.Node? {
            val start = LinkedList.Node(0)
            var tail = start
            var a = left
            var b = right

            while (a != null && b != null) {
                if (a.value <= b.value) {
                    tail.next = a
                    tail = a
                    a = a.next
                } else {
                    tail.next = b
                    tail = b
                    b = b.next
                }
            }
            tail.next = a ?: b

            return start.next
        }
    }
}

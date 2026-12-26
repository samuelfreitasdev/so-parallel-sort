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
    private val settings: Settings,
    private val offset: Int
) {

    private class Settings(val sequentialThreshold: Int, val threads: Int, val observer: SortObserver?)

    private inner class Task : RecursiveTask<SortedRun>() {

        override fun compute(): SortedRun {
            if (length <= settings.sequentialThreshold) {
                return SortedRun.of(sortSequentially(head, length)).also { notify(merged = false, it.head) }
            }

            val half = length / 2
            val secondHalf = splitAfter(head!!, half)

            val left = ParallelMergeSort(head, half, settings, offset).Task()
            left.fork()
            val right = ParallelMergeSort(secondHalf, length - half, settings, offset + half).Task().compute()

            return mergeRuns(left.join(), right).also { notify(merged = true, it.head) }
        }
    }

    private fun mergeRuns(left: SortedRun, right: SortedRun) =
        if (length >= PARALLEL_MERGE_SIZE) parallelMerge(left, right, settings.threads)
        else merge(left.head, right.head)

    private fun notify(merged: Boolean, sorted: LinkedList.Node?) {
        settings.observer?.onStep(merged, offset, generateSequence(sorted) { it.next }.map { it.value }.toList())
    }

    companion object {
        /** Below this size, creating more tasks costs more than it saves. */
        private const val MIN_PIECE = 1024

        /** Merges smaller than this are not worth splitting. */
        private const val PARALLEL_MERGE_SIZE = 32_768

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
                val settings = Settings(threshold, threads, observer)
                list.head = pool.invoke(ParallelMergeSort(list.head, list.size, settings, 0).Task()).head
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

            return mergeNodes(sortSequentially(head, half), sortSequentially(secondHalf, length - half))
        }

        /** Cuts the list after [count] nodes and returns the head of the rest. */
        private fun splitAfter(head: LinkedList.Node, count: Int): LinkedList.Node? {
            var last = head
            repeat(count - 1) { last = last.next!! }
            val rest = last.next
            last.next = null
            return rest
        }
    }
}

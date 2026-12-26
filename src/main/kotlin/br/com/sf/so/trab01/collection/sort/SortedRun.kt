package br.com.sf.so.trab01.collection.sort

import br.com.sf.so.trab01.collection.LinkedList.Node
import java.util.concurrent.RecursiveTask

/** At most this many nodes between two samples (a power of two), so finding a position never walks further. */
internal const val SAMPLE_STRIDE = 512

/**
 * A sorted piece of a linked list. A list has no random access, so it also keeps every few nodes in [samples], in
 * order and starting at the head. They let a merge find where to cut the list without walking all of it.
 */
internal class SortedRun(val head: Node?, val tail: Node?, val size: Int, val samples: List<Node>) {

    companion object {
        /** Walks [head] once to build the run. */
        fun of(head: Node?): SortedRun {
            val samples = ArrayList<Node>()
            var tail: Node? = null
            var size = 0
            var node = head
            while (node != null) {
                if (size % SAMPLE_STRIDE == 0) samples.add(node)
                size++
                tail = node
                node = node.next
            }
            return SortedRun(head, tail, size, samples)
        }
    }
}

/** Merges two sorted lists, taking from [left] on a tie. Collects no samples: used by the sequential sort. */
internal fun mergeNodes(left: Node?, right: Node?): Node? {
    val start = Node(0)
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

/** Like [mergeNodes], but also returns the run with its samples, tail and size. */
internal fun merge(left: Node?, right: Node?): SortedRun {
    val start = Node(0)
    var tail = start
    var a = left
    var b = right
    var size = 0
    val samples = ArrayList<Node>()

    // Also walks what is left of one list after the other ends, to reach its samples and tail
    while (a != null || b != null) {
        val node: Node
        if (b == null || (a != null && a.value <= b.value)) {
            node = a!!
            a = node.next
        } else {
            node = b
            b = node.next
        }
        if (size and (SAMPLE_STRIDE - 1) == 0) samples.add(node)
        size++
        tail.next = node
        tail = node
    }

    return SortedRun(start.next, if (size == 0) null else tail, size, samples)
}

/**
 * Merges two runs using several threads. The values are divided into [pieces] ranges; each list is cut at the same
 * values, the pairs of pieces are merged in parallel and the results are linked one after the other.
 */
internal fun parallelMerge(left: SortedRun, right: SortedRun, pieces: Int): SortedRun {
    val pivots = (1 until pieces).map { left.samples[it * left.samples.size / pieces].value }.distinct()

    // Every cut point is found before any link is broken
    val leftCuts = pivots.map { cutBefore(left, it) }
    val rightCuts = pivots.map { cutBefore(right, it) }
    val leftHeads = split(left.head, leftCuts)
    val rightHeads = split(right.head, rightCuts)

    val tasks = leftHeads.indices.map { MergeTask(leftHeads[it], rightHeads[it]) }
    tasks.drop(1).forEach { it.fork() }
    val runs = listOf(tasks.first().invoke()) + tasks.drop(1).map { it.join() }

    return concatenate(runs)
}

private class MergeTask(private val left: Node?, private val right: Node?) : RecursiveTask<SortedRun>() {
    override fun compute() = merge(left, right)
}

/** Where to cut: [first] is the first node with a value of at least the pivot, [before] the node ahead of it. */
private class Cut(val before: Node?, val first: Node?)

private fun cutBefore(run: SortedRun, pivot: Int): Cut {
    // Last sample with a smaller value, found by binary search
    var low = 0
    var high = run.samples.size
    while (low < high) {
        val middle = (low + high) / 2
        if (run.samples[middle].value < pivot) low = middle + 1 else high = middle
    }
    if (low == 0) return Cut(null, run.head)

    var before = run.samples[low - 1]
    var node = before.next
    while (node != null && node.value < pivot) {
        before = node
        node = node.next
    }
    return Cut(before, node)
}

private fun split(head: Node?, cuts: List<Cut>): List<Node?> {
    val heads = ArrayList<Node?>(cuts.size + 1)
    var start = head
    for (cut in cuts) {
        if (cut.first === start) {
            heads.add(null)
        } else {
            heads.add(start)
            cut.before!!.next = null
            start = cut.first
        }
    }
    heads.add(start)
    return heads
}

private fun concatenate(runs: List<SortedRun>): SortedRun {
    val filled = runs.filter { it.size > 0 }
    filled.zipWithNext { first, second -> first.tail!!.next = second.head }

    return SortedRun(
        filled.firstOrNull()?.head,
        filled.lastOrNull()?.tail,
        filled.sumOf { it.size },
        filled.flatMap { it.samples }
    )
}

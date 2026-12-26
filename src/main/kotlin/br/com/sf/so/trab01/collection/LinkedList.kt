package br.com.sf.so.trab01.collection

/** Singly linked list. Not thread safe: the caller controls concurrent access. */
class LinkedList {

    class Node(val value: Int, var next: Node? = null)

    internal var head: Node? = null

    var size = 0
        private set

    /** Inserts [value] at the front. */
    internal fun push(value: Int) {
        head = Node(value, head)
        size++
    }

    /** Puts the chain of [count] nodes from [first] to [last] at the front, without walking it. */
    internal fun prepend(first: Node, last: Node, count: Int) {
        last.next = head
        head = first
        size += count
    }

    internal fun copy(): LinkedList {
        val copy = LinkedList()
        values().toList().asReversed().forEach(copy::push)
        return copy
    }

    fun values(): Sequence<Int> = generateSequence(head) { it.next }.map { it.value }

    override fun toString() = values().joinToString(" ")
}

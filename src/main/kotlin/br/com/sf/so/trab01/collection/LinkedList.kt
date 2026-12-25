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

    fun values(): Sequence<Int> = generateSequence(head) { it.next }.map { it.value }

    override fun toString() = values().joinToString(" ")
}

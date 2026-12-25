package br.com.sf.so.trab01.collection

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkedListTest {

    @Test(timeout = 5_000)
    fun startsEmpty() {
        val list = LinkedList()

        assertEquals(0, list.size)
        assertEquals(emptyList<Int>(), list.values().toList())
        assertEquals("", list.toString())
    }

    @Test(timeout = 5_000)
    fun pushInsertsAtTheFront() {
        val list = LinkedList()

        listOf(1, 2, 3).forEach { list.push(it) }

        assertEquals(3, list.size)
        assertEquals(listOf(3, 2, 1), list.values().toList())
        assertEquals("3 2 1", list.toString())
    }
}

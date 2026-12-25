package br.com.sf.so.trab01.data

import br.com.sf.so.trab01.collection.LinkedList
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataWriterTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test(timeout = 5_000)
    fun writesOneNumberPerLineReplacingTheFile() {
        val file = folder.newFile().apply { writeText("old content\n".repeat(10)) }
        val list = LinkedList()
        listOf(2, 1).forEach { list.push(it) }

        list.writeTo(file)

        assertEquals(listOf("1", "2"), file.readLines())
    }
}

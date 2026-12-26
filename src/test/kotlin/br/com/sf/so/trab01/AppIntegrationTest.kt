package br.com.sf.so.trab01

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileNotFoundException

/** The whole flow, with real files: generate, read, sort and write. */
class AppIntegrationTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test(timeout = 30_000)
    fun outputHasEveryInputNumberInOrder() {
        val input = folder.newFolder("input")
        generateData(5_000, input)
        val expected = List(FILES_NUMBER) { numbersIn(inputFile(it, input)) }.flatten().sorted()

        for (threads in listOf(1, 4, 20)) {
            val output = File(folder.root, "output-$threads.txt")

            run(threads, input, output)

            assertArrayEquals("threads=$threads", expected.toIntArray(), numbersIn(output).toIntArray())
        }
    }

    @Test(timeout = 10_000)
    fun missingInputFileStopsBeforeWritingTheOutput() {
        val input = folder.newFolder("input")
        generateData(10, input)
        inputFile(3, input).delete()
        val output = File(folder.root, "output.txt")

        assertThrows(FileNotFoundException::class.java) { run(1, input, output) }

        assertFalse(output.exists())
    }

    @Test(timeout = 10_000)
    fun invalidLineStopsTheProgramNamingTheFile() {
        val input = folder.newFolder("input")
        generateData(100, input)
        inputFile(3, input).writeText("1\nabc\n")
        val output = File(folder.root, "output.txt")

        val error = assertThrows(NumberFormatException::class.java) { run(1, input, output) }

        assertEquals("arquivo3.txt, line 2: \"abc\" is not an integer", error.message)
        assertFalse(output.exists())
    }

    @Test(timeout = 5_000)
    fun inputFilesInTheProgramDirectoryComeBeforeTheInputFolder() {
        assertEquals(File(folder.root, "input"), inputDirectory(folder.root))

        folder.newFile("arquivo0.txt")

        assertEquals(folder.root, inputDirectory(folder.root))
    }

    private fun numbersIn(file: File) = file.readLines().map { it.toInt() }
}

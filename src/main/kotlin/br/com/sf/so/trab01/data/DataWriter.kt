package br.com.sf.so.trab01.data

import br.com.sf.so.trab01.collection.LinkedList
import java.io.File

/** Writes one number per line, replacing [file]. */
fun LinkedList.writeTo(file: File) {
    file.bufferedWriter().use { writer ->
        values().forEach {
            writer.write(it.toString())
            writer.newLine()
        }
    }
}

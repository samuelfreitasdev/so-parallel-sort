package br.com.sf.so.trab01.data

import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

/**
 * Runs [work] on [count] threads and waits for all of them. An exception in a thread would only end that thread, so
 * the first one is kept and thrown here, to the caller.
 */
internal fun inParallel(count: Int, work: (Int) -> Unit) {
    val failure = AtomicReference<Throwable>()
    val threads = List(count) { index ->
        thread { runCatching { work(index) }.onFailure { failure.compareAndSet(null, it) } }
    }
    threads.forEach { it.join() }
    failure.get()?.let { throw it }
}

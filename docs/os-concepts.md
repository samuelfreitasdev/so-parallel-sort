**English** | [Português](os-concepts.pt-BR.md)

# Operating system concepts

The concepts this project applies, and where to see each one.

| Concept | What it means | In this project | See it |
|---|---|---|---|
| **Process and threads** | a process is a running program; its threads share its memory | one JVM process, with 10 reader threads and up to 20 sorting threads | [`App.kt:73-88`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L73-L88), [`ParallelMergeSort.kt:87-89`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L87-L89) |
| **Concurrency and parallelism** | concurrency is tasks in progress at the same time; parallelism is running them at the same instant on several cores | the readers compete for one list; the sort splits work between cores | demo, steps 1 and 2, [`App.kt:79`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L79), [`ParallelMergeSort.kt:33-37`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L33-L37) |
| **Shared memory** | threads communicate by reading and writing the same data | every reader inserts into the same linked list | [`App.kt:74-79`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L74-L79) |
| **Race condition** | the result depends on the order in which threads happen to run | two threads read the same head of the list and one number is lost | demo without the lock, [`LinkedList.kt:14-17`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/LinkedList.kt#L14-L17), [`Trace.kt:71-73`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/demo/Trace.kt#L71-L73) |
| **Critical section and mutual exclusion** | a stretch of code only one thread may run at a time, guarded by a lock | `list.push` runs under a `ReentrantLock` | [`DataReader.kt:19`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/DataReader.kt#L19) |
| **Blocking** | a waiting thread is suspended instead of spending processor time | readers wait for the lock; `ReentrantLock` parks them | demo, dashed border, [`App.kt:75`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L75), [`DataReader.kt:19`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/DataReader.kt#L19) |
| **Synchronization with join** | a thread waits for others to finish and then sees what they wrote | the sort starts only after every reader ends; each task joins its other half | [`InParallel.kt:10-17`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/InParallel.kt#L10-L17), [`ParallelMergeSort.kt:34-37`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L34-L37) |
| **Thread pool and work stealing** | a fixed set of threads runs many tasks; an idle thread takes work from a busy one | `ForkJoinPool` with N threads and 4 pieces per thread | [`ParallelMergeSort.kt:76-89`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L76-L89) |
| **Cost of parallelism** | creating threads, scheduling and switching between them takes time | with 10,000 numbers, more threads bring no gain | demo, step 3, [`ParallelMergeSort.kt:50-57`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L50-L57), [`ParallelMergeSort.kt:76`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L76) |
| **Amdahl's law** | the part that stays serial limits the total speedup | splitting and joining stay serial, so 8 threads give about 5 times, not 8 | [measurements](optimizations.md), [`SortedRun.kt:88-102`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/SortedRun.kt#L88-L102) |
| **Call stack** | each thread has a limited stack for its pending calls | the old recursive merge overflowed it; now it is a loop | [`SortedRun.kt:34-54`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/SortedRun.kt#L34-L54) |
| **Atomic operation** | a processor instruction, such as compare-and-set, that no other thread can interrupt halfway | one reading strategy inserts without a lock, trying again when another thread gets there first | demo, step 4, [`ReadStrategy.kt:49-70`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/ReadStrategy.kt#L49-L70) |
| **Producer and consumer** | threads that produce and threads that consume, linked by a bounded queue that blocks whoever is early | the readers produce numbers and one thread builds the list | demo, step 4, [`ReadStrategy.kt:74-88`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/ReadStrategy.kt#L74-L88) |

The code links are permalinks: they point to the lines as they were in commit `ed2912e`.

## Threads and shared memory

Every thread of the process sees the same list, so access to it must be controlled.

![Threads sharing a list](images/shared-memory.svg)

## The race condition, step by step

![Race condition](images/race-condition.svg)

`push` does two things: it reads the head of the list and then replaces it.

| Step | Thread A | Thread B | List |
|---|---|---|---|
| 1 | reads the head `[7]` | | `7` |
| 2 | | reads the head `[7]` | `7` |
| 3 | writes `1 → 7` | | `1 7` |
| 4 | | writes `2 → 7` | `2 7` |

The number 1 is gone. With the lock, B can only read the head after A has written it.

## Fork and join

The list is split until the pieces are small, the pieces are sorted by different threads and the results are merged.
A large merge is divided too: both lists are cut at the same values, and each range is merged by one thread.

![Fork and join](images/fork-join.svg)

## Speedup

Time falls until the number of threads reaches the number of processor cores. The array is faster because its numbers
are next to each other in memory, which the processor cache rewards; a list makes the processor follow pointers.
See [Optimizations](optimizations.md) for the numbers.

![Time by thread count](images/speedup.svg)

## Ways of filling the list

Ten threads insert 100,000 numbers each, already in memory, into one list. Median of 11 runs on an 8-core Mac.

| Strategy | How it synchronizes | Time |
|---|---|---|
| One list per thread | the lock is taken once per thread, to attach its chain | 0.89 ms |
| One lock per number (the program) | every insertion takes the lock | 20 ms |
| Producer and consumer | every number goes through a bounded queue | 74 ms |
| Compare-and-set, no lock | every insertion retries until it replaces the head | 336 ms |

Sharing less is what helps most. Removing the lock did not: with ten threads writing to the same spot, compare-and-set
keeps failing and trying again. In a separate measurement it failed about 3.9 times per number with 10 threads, and
inserting a million numbers went from 9.9 ms with one thread to 368 ms. Part of the cost is likely the head of the list
moving between the caches of the cores.

![Times of the four ways of filling the list](images/strategies.svg)

![Producer and consumer](images/producer-consumer.svg)

## Why there is no deadlock

A deadlock needs threads holding one resource while waiting for another. Here there is a single lock and no thread
asks for a second one.

## Tests

`OperatingSystemConceptsTest` checks mutual exclusion, insertions under the lock and the thread limit of the pool.

## References

The books and articles behind each concept are in [References and bibliography](references.md).

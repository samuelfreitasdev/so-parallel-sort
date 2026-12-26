**English** | [Português](os-concepts.pt-BR.md)

# Operating system concepts

The concepts this project applies, and where to see each one.

| Concept | What it means | In this project | See it |
|---|---|---|---|
| **Process and threads** | a process is a running program; its threads share its memory | one JVM process, with 10 reader threads and up to 20 sorting threads | `App.kt` |
| **Concurrency and parallelism** | concurrency is tasks in progress at the same time; parallelism is running them at the same instant on several cores | the readers compete for one list; the sort splits work between cores | demo, steps 1 and 2 |
| **Shared memory** | threads communicate by reading and writing the same data | every reader inserts into the same linked list | `readFiles` |
| **Race condition** | the result depends on the order in which threads happen to run | two threads read the same head of the list and one number is lost | demo without the lock |
| **Critical section and mutual exclusion** | a stretch of code only one thread may run at a time, guarded by a lock | `list.push` runs under a `ReentrantLock` | `DataReader.kt` |
| **Blocking** | a waiting thread is suspended instead of spending processor time | readers wait for the lock; `ReentrantLock` parks them | demo, dashed border |
| **Synchronization with join** | a thread waits for others to finish and then sees what they wrote | the sort starts only after every reader ends; each task joins its other half | `readFiles`, `compute` |
| **Thread pool and work stealing** | a fixed set of threads runs many tasks; an idle thread takes work from a busy one | `ForkJoinPool` with N threads and 4 pieces per thread | `ParallelMergeSort.kt` |
| **Cost of parallelism** | creating threads, scheduling and switching between them takes time | with 10,000 numbers, more threads bring no gain | demo, step 3 |
| **Amdahl's law** | the part that stays serial limits the total speedup | splitting and joining stay serial, so 8 threads give about 5 times, not 8 | [measurements](optimizations.md) |
| **Call stack** | each thread has a limited stack for its pending calls | the old recursive merge overflowed it; now it is a loop | `ParallelMergeSort.kt` |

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

## Why there is no deadlock

A deadlock needs threads holding one resource while waiting for another. Here there is a single lock and no thread
asks for a second one.

## Tests

`OperatingSystemConceptsTest` checks mutual exclusion, insertions under the lock and the thread limit of the pool.

## References

The books and articles behind each concept are in [References and bibliography](references.md).

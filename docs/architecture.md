**English** | [Português](architecture.pt-BR.md)

# Architecture

## Words used in this document

| Word | What it means |
|---|---|
| **Thread** | a line of execution; several can run at the same time on a processor with several cores |
| **Lock** | lets only one thread at a time use something |
| **Fork/Join** | a Java mechanism that splits a task into smaller ones and joins the results |
| **Merge sort** | split the list in half, sort each half, merge them |

## Flow

![From the ten files to the sorted output](images/flow.svg)

`main`, in `App.kt`, runs the steps below for 1, 2, 4 ... 20 threads, and then prints a table of times.

1. **Read.** Ten threads, one per file from `input/arquivo0.txt` to `arquivo9.txt`, run at the same time and push
   every number to the front of the same list, holding a lock. The program waits for all of them.
2. **Sort.** `ParallelMergeSort.sort` replaces the head of the list with the sorted one. Only this step is timed.
3. **Write.** `writeTo` writes one number per line to `output.txt`.

## The sort

`ParallelMergeSort` is a `RecursiveTask` that runs in its own `ForkJoinPool` with exactly the number of threads asked
for. Each task cuts the list at half of its length, forks the first half and computes the second.

A piece is sorted sequentially when it has at most `size / (threads × 4)` numbers, and never less than 1,024. With one
thread (or 0) the whole list is sorted without a pool.

Merging is a loop, so the stack only grows with the depth of the split (about 20 levels for a million numbers).

A merge of 32,768 numbers or more is also parallel (`SortedRun.kt`). A list has no random access, so each sorted piece
keeps a sample of one node in every 512. The samples give the values that divide the work and let each cut be found by
binary search plus a short walk. The pairs of ranges are merged by different threads and linked in order.

![Fork and join](images/fork-join.svg)

![Parallel merge by ranges of values](images/parallel-merge.svg)

## Reading strategies

`data/ReadStrategy.kt` has four ways for many threads to fill one list, used by the demo and the benchmarks. The
program itself keeps one lock per number, as the assignment describes. A blank line is skipped; any other invalid line
stops the program, naming the file and the line.

![The producer and consumer strategy](images/producer-consumer.svg)

## Demo

`./gradlew demo` starts `DemoServer`, built on the JDK's `HttpServer`, listening only on this computer. The page is
`resources/demo/index.html`.

- `/api/trace` runs a small read and sort and returns what each thread did. It uses the program's `readInto` and sort,
  adding pauses so the threads overlap. The "without lock" mode is separate code that forces the race condition.
- `/api/benchmark` times the sort without recording anything, and the same numbers through an array for comparison.
- `/api/strategies` times the four reading strategies.

`./gradlew site` writes the static version to `build/site`, with recorded runs and the results of
`./gradlew benchmark`. The `Site` workflow publishes it with GitHub Pages.

## Data

`LinkedList` is a singly linked list with `push` (insert at the front) and `size`. It is not thread safe: the caller
must control concurrent access.

## Data generator

`AppDataGenerator` has its own `main` and writes 10 files with 1,000 numbers each, from 0 to 999,999. The `input/`
folder must already exist.

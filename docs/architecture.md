**English** | [Português](architecture.pt-BR.md)

# Architecture

## Words used in this document

| Word | What it means |
|---|---|
| **Thread** | a line of execution; several can run at the same time on a processor with several cores |
| **Semaphore** | a counter that limits how many threads use something at once |
| **Fork/Join** | a Java mechanism that splits a task into smaller ones and joins the results |
| **Merge sort** | split the list in half, sort each half, merge them |

## Flow

`App.main` runs the steps below for 1, 2, 4 ... 20 threads, and then prints a table of times.

1. **Read.** Ten `DataReader` threads, one per file from `input/arquivo0.txt` to `arquivo9.txt`, run at the same time
   and push every number to the front of the same list, holding a one-permit semaphore. The program waits for all of
   them.
2. **Sort.** `ParallelMergeSort.sort` replaces the head of the list with the sorted one. Only this step is timed.
3. **Write.** `DataWriter` writes one number per line to `output.txt`.

## The sort

`ParallelMergeSort` is a `RecursiveTask` that runs in its own `ForkJoinPool` with exactly the number of threads asked
for. Each task cuts the list at half of its length, forks the first half and computes the second.

A piece is sorted sequentially when it has at most `size / (threads × 4)` numbers, and never less than 1,024. With one
thread (or 0) the whole list is sorted without a pool.

Merging is a loop, so the stack only grows with the depth of the split (about 20 levels for a million numbers).

## Data

`LinkedList` is a singly linked list with `push` (insert at the front) and `size`. It is not thread safe: the caller
must control concurrent access.

## Data generator

`AppDataGenerator` has its own `main` and writes 10 files with 1,000 numbers each, from 0 to 999,999. The `input/`
folder must already exist.

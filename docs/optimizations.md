**English** | [Português](optimizations.pt-BR.md)

# Optimizations

The build (Gradle 9.9.4, Kotlin 2.5.0, JDK 21), the sort and the differences from the assignment are already done. The
other items are still pending.

## Sorting: done

The sort uses an iterative merge, a pool with the number of threads asked for, a minimum piece size, the list length to
find the middle and a parallel merge for large pieces.

Median of 11 runs after warm-up, 8-core Mac, JDK 21, Kotlin 2.5.0. Values differ on other machines.

| Threads | 10,000 | 110,011 | 1,000,000 |
|---|---|---|---|
| 1 | 0.76 ms | 13.2 ms | 204 ms |
| 2 | 0.69 ms | 7.7 ms | 105 ms |
| 4 | 0.60 ms | 5.0 ms | 58 ms |
| 8 | 0.70 ms | 4.1 ms | 41 ms |
| 20 | 0.78 ms | 4.7 ms | 42 ms |

The first version took 186.7 ms for 110,011 numbers with 20 threads and overflowed the stack with 1,000,000. Before the
parallel merge, 8 threads took 74 to 87 ms for 1,000,000.

## Linked list against array

`./gradlew benchmark` also copies the numbers to an array, sorts it with `Arrays.parallelSort` and builds a list again.
With 1,000,000 numbers that takes 62 ms with 1 thread and 17 ms with 8, against 200 ms and 41 ms for the list. The
assignment asks for a linked list, so it stays; the comparison shows what it costs.

## Differences from the assignment: done

The program now reads 10 files with 10 threads at the same time, sorts with 1, 2, 4 ... 20 threads and writes
`output.txt`. The generator writes 10 files with exactly the number of values asked.

One difference remains: the assignment places the files in the program's directory, and the code reads them from
`input/`.

## Reading and writing

- An invalid or empty line ends the reader thread with an exception, and the program goes on with partial data.
- The lock is taken once per number. Reading each file into its own list and joining them once reduces contention, if
  the assignment's "shared list" rule still allows it.

## Measuring

- One run per value, without warm-up: the first runs include the time of the Java compiler (JIT). Use warm-up and the
  median of several runs.
- Use `System.nanoTime()`; today short sorts show as 0 or 1 ms.

## Tests

- Cover concurrent reading under load with larger files.

## Build and repository

- Remove the junk files `.idea/$CACHE_FILE$` and
  `.idea/$PRODUCT_WORKSPACE_FILE$`.

## Suggested order

Measuring first, then reading errors.

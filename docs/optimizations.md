**English** | [Português](optimizations.pt-BR.md)

# Optimizations

The build (Gradle 9.9.4, Kotlin 2.5.0, JDK 21), the sort and the differences from the assignment are already done. The
other items are still pending.

## Sorting: done

The sort now uses an iterative merge, a pool with the number of threads asked for, a minimum piece size and the list
length to find the middle.

Median of 11 runs after warm-up, 8-core Mac, JDK 21, Kotlin 2.5.0, using a temporary benchmark outside the repository.
Values will differ on other machines. "Before" is the previous code, where the value was the split depth.

| Threads | 10,000 before | 10,000 now | 110,011 before | 110,011 now | 1,000,000 now |
|---|---|---|---|---|---|
| 1 | 0.99 ms | 0.82 ms | 16.7 ms | 13.3 ms | 223 ms |
| 2 | 1.02 ms | 0.88 ms | 17.2 ms | 8.3 ms | 112 ms |
| 4 | 1.03 ms | 0.79 ms | 17.7 ms | 7.0 ms | 77 ms |
| 8 | 1.54 ms | 1.50 ms | 17.3 ms | 5.6 ms | 87 ms |
| 20 | 8.75 ms | 1.48 ms | 186.7 ms | 6.9 ms | 79 ms |

With 10,000 numbers, threads bring no gain: the list is too small to pay for starting them. Before, 1,000,000 numbers
ended in `StackOverflowError`.

## Differences from the assignment: done

The program now reads 10 files with 10 threads at the same time, sorts with 1, 2, 4 ... 20 threads and writes
`output.txt`. The generator writes 10 files with exactly the number of values asked.

One difference remains: the assignment places the files in the program's directory, and the code reads them from
`input/`.

## Reading and writing

- `DataReader` never closes its file.
- An invalid or empty line ends the reader thread with an exception, and the program goes on with partial data.
- The semaphore is taken once per number. Reading each file into its own list and joining them once reduces
  contention, if the assignment's "shared list" rule still allows it.
- `semaphore.acquire()` is inside `try`, so an interrupted acquire would release a permit it never got.

## Measuring

- One run per value, without warm-up: the first runs include the time of the Java compiler (JIT). Use warm-up and the
  median of several runs.
- Use `System.nanoTime()`; today short sorts show as 0 or 1 ms.

## Tests

- Cover reading and writing files.

## Build and repository

- Add CI to build and test.
- Ignore `output.tx` / `output.txt` in Git and remove the junk files `.idea/$CACHE_FILE$` and
  `.idea/$PRODUCT_WORKSPACE_FILE$`.

## Suggested order

Measuring first, then reading errors.

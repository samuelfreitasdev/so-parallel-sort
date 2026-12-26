**English** | [Português](README.pt-BR.md)

# Parallel sort of a linked list

[![CI](https://github.com/samuelfreitasdev/so-parallel-sort/actions/workflows/ci.yml/badge.svg)](https://github.com/samuelfreitasdev/so-parallel-sort/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

Operating Systems course assignment: read integers from several files into a linked list, sort it in parallel, measure
the sorting time for different thread counts and write the result to a file. Written in Kotlin.

## Demo

A local page that shows the reading with the lock (and the race condition without it), the parallel sort thread by
thread and the time per thread count.

```bash
./gradlew demo
```

Then open http://localhost:8765.

## Documentation

- [Operating system concepts](docs/os-concepts.md): what is applied and where
- [Architecture](docs/architecture.md): how the program works
- [Development](docs/development.md): requirements, commands and tests
- [Optimizations](docs/optimizations.md): what was fixed and what is still pending, with measurements

## Quick start

Requires JDK 21. See [Development](docs/development.md).

```bash
mkdir -p input && for i in $(seq 0 9); do jot -r 1000 0 999999 > input/arquivo$i.txt; done
```

```bash
./gradlew run
```

`jot` comes with macOS. The sorted numbers are written to `output.txt`.

## The assignment

### Problem

Read integers from several files, add them to a linked list in memory, sort it and write the list to a file. Use
parallelism wherever possible to reduce the execution time.

### Input

10 files with randomly generated integers, each with at least 1,000 of them; then repeat with 5,000 and 10,000. All
files have the same amount of numbers. They are named `arquivo0.txt` ... `arquivo9.txt` and must be in the program's
directory.

### Step 1: reading

Create 10 threads, one per file. Each reads its file and adds the numbers to the same linked list, so access to the
list must be controlled. The numbers are generated unsorted, and the insertion must not sort them.

### Step 2: sorting

The program receives the number of threads to use and sorts the linked list in parallel, with any algorithm. The best
serial algorithm is not always the best parallel one. At the end the list is sorted in memory.

### Step 3: performance analysis

Sort the whole list with one thread, then with two, then keep adding two threads at a time, up to 20.

### Output

Write the sorted list to `output.txt`; its size should be the sum of the input sizes. Report the total sorting time of
every run, ignoring the time spent reading and writing files.

## Contributing

Contributions are welcome: see [CONTRIBUTING.md](CONTRIBUTING.md), the [Code of Conduct](CODE_OF_CONDUCT.md) and the
[Security Policy](SECURITY.md). Changes are listed in [CHANGELOG.md](CHANGELOG.md).

## License

Released under the [MIT License](LICENSE).

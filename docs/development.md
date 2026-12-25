**English** | [Português](development.pt-BR.md)

# Development

## Requirements

| Tool | Version |
|---|---|
| JDK | 21 |
| Gradle | 9.9.4, downloaded by `./gradlew` |

## Commands

| Command | What it does |
|---|---|
| `./gradlew build` | compiles and tests |
| `./gradlew test` | runs the tests |
| `./gradlew run` | sorts the files in `input/` |

## Input files

One integer per line, in `input/arquivo0.txt` to `input/arquivo9.txt` (10 files). `input/` is not versioned. A missing
file stops the program with `FileNotFoundException`.

## Tests

`ParallelMergeSortTest` checks that the result has the same numbers as the input, in order: every value from 0 to 20
threads, a list of 1,000,000 numbers, and empty, tiny and repeated-value lists. The random data uses a fixed seed.

Two limits stop a hung run:

| Limit | Value | Where |
|---|---|---|
| Per test | 30 seconds | `@Test(timeout = 30_000)` |
| Whole `test` task | 2 minutes | `build.gradle.kts` |

## Continuous integration

`.github/workflows/ci.yml` runs `./gradlew build` on JDK 21 for every pull request and every push to `master`. The job
is stopped after 10 minutes. When it fails, the test reports are attached to the run.

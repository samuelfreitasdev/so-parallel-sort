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
| `./gradlew demo` | serves the demo on http://localhost:8765 |
| `./gradlew benchmark` | measures the sort and records the results shown on the site |
| `./gradlew site` | builds the static demo in `build/site` |
| `python3 tools/figures.py` | redraws the figures of `docs/images` |

`./gradlew jmh` (or `make jmh`) runs the JMH benchmarks of `src/jmh/kotlin`, for sorting and for the reading
strategies. It takes a few minutes.

## Docker and Make

`make up` serves this page:

![The demo page](images/demo.png)

| Command | What it does | Needs |
|---|---|---|
| `make help` | lists every target | |
| `make up` / `make down` | starts and stops the demo on http://localhost:8765 | Docker |
| `make docker-sort` | sorts `input/` in a container, into `build/docker/output.txt` | Docker, JDK 21 for `make data` |
| `make data` / `make run` | generates the input files and sorts them | JDK 21 |
| `make build` / `make demo` / `make site` | compiles and tests, serves the demo, builds the static site | JDK 21 |

The demo port is published only to this computer. Another port: `DEMO_PORT=9000 make up`.

## Input files

One integer per line, in `input/arquivo0.txt` to `input/arquivo9.txt` (10 files). `input/` is not versioned. As the assignment describes, files placed in the project folder itself
(`arquivo0.txt` and the others next to `build.gradle.kts`) are used instead. A missing
file stops the program with `FileNotFoundException`.

## Tests

| Test | Kind | What it checks |
|---|---|---|
| `LinkedListTest` | unit | insertion, size and iteration |
| `ParallelMergeSortTest` | unit | same numbers, in order, from 0 to 20 threads, including 1,000,000 numbers |
| `DataReaderTest`, `DataWriterTest` | unit | reading, writing and invalid lines |
| `AppDataGeneratorTest` | unit | files and amount of numbers generated |
| `AppIntegrationTest` | integration | generated files to sorted output, and a missing input file |
| `DemoTest` | demo | recorded events and server answers |
| `OperatingSystemConceptsTest` | concepts | mutual exclusion, race condition avoided by the lock, `join` and the thread pool limit |

The tests write only to temporary folders.

Two limits stop a hung run:

| Limit | Value | Where |
|---|---|---|
| Per test | 5 to 30 seconds | `@Test(timeout = ...)` |
| Whole `test` task | 2 minutes | `build.gradle.kts` |

## Continuous integration

`.github/workflows/ci.yml` runs `./gradlew build` on JDK 21 for every pull request and every push to `master`. The job
is stopped after 10 minutes. When it fails, the test reports are attached to the run.

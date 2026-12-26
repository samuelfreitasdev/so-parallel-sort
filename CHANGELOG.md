**English** | [Português](CHANGELOG.pt-BR.md)

# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Changed

- Input files in the project folder are used when present, as the assignment describes; otherwise `input/`.
- Unused IDE files removed.

## [1.1.0] - 2026-12-25

### Added

- Comparison of four ways of filling the list, in the demo and in the docs.
- JMH benchmarks (`./gradlew jmh`).
- Figures in the README and in the docs.

### Changed

- The program warms up and reports the median of 5 sorts, with decimals.

### Fixed

- An invalid line stops the program instead of leaving the data incomplete. Blank lines are skipped.

## [1.0.0] - 2026-12-25

### Added

- Dockerfile, Compose and Makefile.
- Parallel merge, comparison with an array, static demo on GitHub Pages, figures and references.
- Documentation in English and Portuguese, instructions for AI agents and community files.
- CI on GitHub Actions and test timeouts.
- Unit, integration and operating system concept tests.
- Web demo (`./gradlew demo`).
- Operating system concepts explained in the docs and in the demo.

### Changed

- Idiomatic Kotlin code and build scripts in the Kotlin DSL.
- Gradle 9.9.4, Kotlin 2.5.0, JDK 21 and JUnit 4.13.2.
- The sort uses the requested number of threads.
- 10 input files read in parallel, runs with 1, 2, 4 ... 20 threads, output in `output.txt`.

### Fixed

- `StackOverflowError` when sorting large lists.

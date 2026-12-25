**English** | [Português](CONTRIBUTING.pt-BR.md)

# Contributing

Bug reports, ideas, docs and code are all welcome, in English or Portuguese.

## Ground rules

- Be kind: this project follows the [Code of Conduct](CODE_OF_CONDUCT.md).
- Open an issue before a large change, so the approach can be discussed first.
- Security problems go through [SECURITY.md](SECURITY.md), never a public issue.
- This is a course assignment: the linked list and the other rules in the [README](README.md) are part of it.

## Setting up

Requirement: JDK 21.

```shell
./gradlew build   # compile and test
```

See [docs/development.md](docs/development.md) to run the program.

## Making a change

1. Fork the repository and create a branch from `master` (`feature/...`, `fix/...`, `docs/...`).
2. Keep the change focused.
3. Add or update tests. Every test has a timeout.
4. Run `./gradlew build`.
5. Docs: update English **and** Portuguese, and [CHANGELOG.md](CHANGELOG.md) for visible changes.
6. Open a pull request using the template. CI must be green.

By contributing you agree that your work is released under the [MIT License](LICENSE).

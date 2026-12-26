# CLAUDE.md

Guia para agentes de IA neste repositório. Leia também a [arquitetura](docs/architecture.pt-BR.md), o
[guia de desenvolvimento](docs/development.pt-BR.md) e as [otimizações pendentes](docs/optimizations.pt-BR.md).
Regras por assunto ficam em `.claude/rules/`.

## Site e figuras

`./gradlew site` gera a demonstração estática; o workflow `pages.yml` publica. `./gradlew benchmark` atualiza
`src/main/resources/demo/benchmark.json`; depois rode `python3 tools/figures.py`.

## Documentação dos conceitos

Os conceitos de SO estão em `docs/os-concepts*.md` e repetidos em `CONCEPTS` na página da demonstração. Mude os dois.

## O que é

**so-parallel-sort**: trabalho da disciplina de Sistemas Operacionais. Lê inteiros de vários arquivos para uma lista
encadeada, ordena em paralelo (merge sort), mede o tempo da ordenação por quantidade de threads e grava o resultado.
O enunciado completo está no [README.pt-BR.md](README.pt-BR.md) e é a referência do que o programa deve fazer.

## Stack

Kotlin 2.5.0 · JDK 21 · Gradle 9.9.4 (Kotlin DSL) · JUnit 4.

## Pastas

| Caminho (em `src/main/kotlin/br/com/sf/so/trab01/`) | Papel |
|---|---|
| `App.kt` | Entrada: lê, ordena, grava e imprime o relatório |
| `AppDataGenerator.kt` | Gera os arquivos de `input/` |
| `collection/LinkedList.kt` | Lista encadeada própria |
| `collection/sort/ParallelMergeSort.kt` | Merge sort com `RecursiveTask` |
| `demo/` | Servidor e gravação de eventos da demonstração (`./gradlew demo`) |
| `data/` | Extensões de leitura (`readInto`) e escrita (`writeTo`) |

## Comandos

`make help` lista os alvos (build, demonstração, Docker). Ao mudar um comando, mude o Makefile.

```shell
./gradlew build   # compila e testa
./gradlew test
./gradlew run     # lê input/arquivo0.txt ... arquivo9.txt
```

O CI (`.github/workflows/ci.yml`) roda `./gradlew build` em pull requests e na `master`.

## Cuidados

- Melhorias pendentes estão em [docs/optimizations.pt-BR.md](docs/optimizations.pt-BR.md). Não corrija fora do que foi
  pedido.
- A lista encadeada é requisito do enunciado: não a troque por array ou coleção da JDK sem o usuário pedir.
- Toda execução de teste ou do programa deve ter limite de tempo. O teste usa `@Test(timeout = ...)` e a task `test`
  tem `timeout` no `build.gradle.kts`; mantenha os dois.
- Documentação em par: `x.md` (inglês) e `x.pt-BR.md`, com as mesmas seções. Mude as duas.
- Commits curtos, sem citar ferramentas de IA.

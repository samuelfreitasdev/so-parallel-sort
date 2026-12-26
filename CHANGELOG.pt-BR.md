[English](CHANGELOG.md) | **Português**

# Histórico de mudanças

As mudanças relevantes do projeto ficam aqui. O formato segue o
[Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/).

## [Não lançado]

### Alterado

- Arquivos de entrada na pasta do projeto são usados quando existem, como no enunciado; senão, `input/`.
- Arquivos soltos do IDE removidos.

## [1.1.0] - 2026-12-25

### Adicionado

- Comparação de quatro formas de preencher a lista, na demonstração e nos docs.
- Benchmarks JMH (`./gradlew jmh`).
- Figuras no README e na documentação.

### Alterado

- O programa faz aquecimento e informa a mediana de 5 ordenações, com casas decimais.

### Corrigido

- Uma linha inválida para o programa, em vez de deixar os dados incompletos. Linhas em branco são ignoradas.

## [1.0.0] - 2026-12-25

### Adicionado

- Dockerfile, Compose e Makefile.
- Intercalação paralela, comparação com array, demonstração estática no GitHub Pages, figuras e referências.
- Documentação em inglês e português, instruções para agentes de IA e arquivos da comunidade.
- CI no GitHub Actions e timeouts nos testes.
- Testes unitários, de integração e de conceitos de sistemas operacionais.
- Demonstração web (`./gradlew demo`).
- Conceitos de sistemas operacionais explicados nos docs e na demonstração.

### Alterado

- Código em estilo Kotlin atual e scripts de build em Kotlin DSL.
- Gradle 9.9.4, Kotlin 2.5.0, JDK 21 e JUnit 4.13.2.
- A ordenação usa a quantidade de threads pedida.
- 10 arquivos de entrada lidos em paralelo, execuções com 1, 2, 4 ... 20 threads, saída em `output.txt`.

### Corrigido

- `StackOverflowError` ao ordenar listas grandes.

[English](development.md) | **Português**

# Desenvolvimento

## Requisitos

| Ferramenta | Versão |
|---|---|
| JDK | 21 |
| Gradle | 9.9.4, baixado pelo `./gradlew` |

## Comandos

| Comando | O que faz |
|---|---|
| `./gradlew build` | compila e testa |
| `./gradlew test` | roda os testes |
| `./gradlew run` | ordena os arquivos de `input/` |

## Arquivos de entrada

Um inteiro por linha, de `input/arquivo0.txt` a `input/arquivo9.txt` (10 arquivos). `input/` não é versionada. Um
arquivo ausente encerra o programa com `FileNotFoundException`.

## Testes

`ParallelMergeSortTest` confere se o resultado tem os mesmos números da entrada, em ordem: todos os valores de 0 a 20
threads, uma lista de 1.000.000 de números e listas vazia, pequenas e com valores repetidos. Os dados aleatórios usam
semente fixa.

Dois limites interrompem uma execução travada:

| Limite | Valor | Onde |
|---|---|---|
| Por teste | 30 segundos | `@Test(timeout = 30_000)` |
| Task `test` inteira | 2 minutos | `build.gradle` |

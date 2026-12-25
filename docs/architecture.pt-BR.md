[English](architecture.md) | **Português**

# Arquitetura

## Palavras usadas neste documento

| Palavra | O que significa |
|---|---|
| **Thread** | uma linha de execução; várias rodam ao mesmo tempo em um processador com vários núcleos |
| **Semáforo** | um contador que limita quantas threads usam algo ao mesmo tempo |
| **Fork/Join** | mecanismo do Java que divide uma tarefa em menores e junta os resultados |
| **Merge sort** | dividir a lista ao meio, ordenar cada metade e intercalar |

## Fluxo

`App.main` executa os passos abaixo com 1, 2, 4 ... 20 threads e depois imprime uma tabela de tempos.

1. **Leitura.** Dez threads `DataReader`, uma por arquivo de `input/arquivo0.txt` a `arquivo9.txt`, rodam ao mesmo
   tempo e inserem cada número no início da mesma lista, segurando um semáforo de uma permissão. O programa espera
   todas.
2. **Ordenação.** `ParallelMergeSort.sort` troca o início da lista pelo da lista ordenada. Só este passo é cronometrado.
3. **Escrita.** `DataWriter` grava um número por linha em `output.txt`.

## A ordenação

`ParallelMergeSort` é uma `RecursiveTask` que roda em um `ForkJoinPool` próprio, com exatamente a quantidade de
threads pedida. Cada tarefa corta a lista na metade do tamanho, faz `fork` da primeira metade e calcula a segunda.

Um pedaço é ordenado em sequência quando tem no máximo `tamanho / (threads × 4)` números, e nunca menos de 1.024. Com
uma thread (ou 0), a lista toda é ordenada sem pool.

A intercalação é um laço, então a pilha só cresce com a profundidade da divisão (cerca de 20 níveis para um milhão de
números).

## Dados

`LinkedList` é uma lista simplesmente encadeada com `push` (insere no início) e `size`. Não é segura para threads: quem
chama deve controlar o acesso concorrente.

## Gerador de dados

`AppDataGenerator` tem o próprio `main` e grava 10 arquivos com 1.000 números cada, de 0 a 999.999. A pasta `input/`
precisa existir.

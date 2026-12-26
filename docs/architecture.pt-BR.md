[English](architecture.md) | **Português**

# Arquitetura

## Palavras usadas neste documento

| Palavra | O que significa |
|---|---|
| **Thread** | uma linha de execução; várias rodam ao mesmo tempo em um processador com vários núcleos |
| **Lock** | deixa só uma thread por vez usar algo |
| **Fork/Join** | mecanismo do Java que divide uma tarefa em menores e junta os resultados |
| **Merge sort** | dividir a lista ao meio, ordenar cada metade e intercalar |

## Fluxo

![Dos dez arquivos à saída ordenada](images/flow.pt-BR.svg)

O `main`, em `App.kt`, executa os passos abaixo com 1, 2, 4 ... 20 threads e depois imprime uma tabela de tempos.

1. **Leitura.** Dez threads, uma por arquivo de `input/arquivo0.txt` a `arquivo9.txt`, rodam ao mesmo tempo e inserem
   cada número no início da mesma lista, segurando um lock. O programa espera todas.
2. **Ordenação.** `ParallelMergeSort.sort` troca o início da lista pelo da lista ordenada. Só este passo é cronometrado.
3. **Escrita.** `writeTo` grava um número por linha em `output.txt`.

## A ordenação

`ParallelMergeSort` é uma `RecursiveTask` que roda em um `ForkJoinPool` próprio, com exatamente a quantidade de
threads pedida. Cada tarefa corta a lista na metade do tamanho, faz `fork` da primeira metade e calcula a segunda.

Um pedaço é ordenado em sequência quando tem no máximo `tamanho / (threads × 4)` números, e nunca menos de 1.024. Com
uma thread (ou 0), a lista toda é ordenada sem pool.

A intercalação é um laço, então a pilha só cresce com a profundidade da divisão (cerca de 20 níveis para um milhão de
números).

Uma intercalação de 32.768 números ou mais também é paralela (`SortedRun.kt`). Uma lista não tem acesso aleatório,
então cada pedaço ordenado guarda uma amostra de um nó a cada 512. As amostras dão os valores que dividem o trabalho e
permitem achar cada corte com busca binária mais uma caminhada curta. Os pares de faixas são intercalados por threads
diferentes e ligados em ordem.

![Fork e join](images/fork-join.pt-BR.svg)

![Intercalação paralela por faixas de valores](images/parallel-merge.pt-BR.svg)

## Estratégias de leitura

`data/ReadStrategy.kt` tem quatro formas de várias threads preencherem uma lista, usadas pela demonstração e pelos
benchmarks. O programa mantém um lock por número, como o enunciado descreve. Uma linha em branco é ignorada; qualquer
outra linha inválida para o programa, indicando o arquivo e a linha.

![A estratégia de produtor e consumidor](images/producer-consumer.pt-BR.svg)

## Demonstração

`./gradlew demo` inicia o `DemoServer`, feito com o `HttpServer` do JDK e acessível apenas neste computador. A página é
`resources/demo/index.html`.

- `/api/trace` faz uma leitura e ordenação pequenas e devolve o que cada thread fez. Usa o `readInto` e a ordenação do
  programa, com pausas para as threads se sobreporem. O modo "sem lock" é um código à parte que força a condição de
  corrida.
- `/api/benchmark` cronometra a ordenação sem gravar eventos, e os mesmos números em um array para comparar.
- `/api/strategies` cronometra as quatro estratégias de leitura.

`./gradlew site` grava a versão estática em `build/site`, com execuções gravadas e os resultados do
`./gradlew benchmark`. O workflow `Site` a publica no GitHub Pages.

## Dados

`LinkedList` é uma lista simplesmente encadeada com `push` (insere no início) e `size`. Não é segura para threads: quem
chama deve controlar o acesso concorrente.

## Gerador de dados

`AppDataGenerator` tem o próprio `main` e grava 10 arquivos com 1.000 números cada, de 0 a 999.999. A pasta `input/`
precisa existir.

[English](os-concepts.md) | **Português**

# Conceitos de sistemas operacionais

Os conceitos aplicados neste projeto e onde ver cada um.

| Conceito | O que significa | Neste projeto | Onde ver |
|---|---|---|---|
| **Processo e threads** | um processo é um programa em execução; suas threads compartilham a memória dele | um processo da JVM, com 10 threads de leitura e até 20 de ordenação | [`App.kt:73-88`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L73-L88), [`ParallelMergeSort.kt:87-89`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L87-L89) |
| **Concorrência e paralelismo** | concorrência são tarefas em andamento ao mesmo tempo; paralelismo é executá-las no mesmo instante em vários núcleos | os leitores disputam uma lista; a ordenação divide o trabalho entre os núcleos | demonstração, etapas 1 e 2, [`App.kt:79`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L79), [`ParallelMergeSort.kt:33-37`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L33-L37) |
| **Memória compartilhada** | as threads se comunicam lendo e escrevendo os mesmos dados | todos os leitores inserem na mesma lista encadeada | [`App.kt:74-79`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L74-L79) |
| **Condição de corrida** | o resultado depende da ordem em que as threads acabam executando | duas threads leem o mesmo início da lista e um número se perde | demonstração sem lock, [`LinkedList.kt:14-17`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/LinkedList.kt#L14-L17), [`Trace.kt:71-73`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/demo/Trace.kt#L71-L73) |
| **Seção crítica e exclusão mútua** | um trecho que só uma thread por vez pode executar, protegido por um lock | `list.push` roda sob um `ReentrantLock` | [`DataReader.kt:19`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/DataReader.kt#L19) |
| **Bloqueio** | a thread que espera é suspensa em vez de gastar processador | os leitores esperam o lock; o `ReentrantLock` os suspende | demonstração, borda tracejada, [`App.kt:75`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/App.kt#L75), [`DataReader.kt:19`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/DataReader.kt#L19) |
| **Sincronização com join** | uma thread espera outras terminarem e então enxerga o que escreveram | a ordenação só começa quando todos os leitores terminam; cada tarefa faz join da outra metade | [`InParallel.kt:10-17`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/InParallel.kt#L10-L17), [`ParallelMergeSort.kt:34-37`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L34-L37) |
| **Pool de threads e roubo de tarefas** | um conjunto fixo de threads executa muitas tarefas; uma thread ociosa pega trabalho de outra ocupada | `ForkJoinPool` com N threads e 4 pedaços por thread | [`ParallelMergeSort.kt:76-89`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L76-L89) |
| **Custo do paralelismo** | criar threads, escaloná-las e alternar entre elas leva tempo | com 10.000 números, mais threads não trazem ganho | demonstração, etapa 3, [`ParallelMergeSort.kt:50-57`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L50-L57), [`ParallelMergeSort.kt:76`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/ParallelMergeSort.kt#L76) |
| **Lei de Amdahl** | a parte que continua serial limita o ganho total | dividir e juntar continuam seriais, então 8 threads dão cerca de 5 vezes, não 8 | [medições](optimizations.pt-BR.md), [`SortedRun.kt:88-102`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/SortedRun.kt#L88-L102) |
| **Pilha de chamadas** | cada thread tem uma pilha limitada para as chamadas pendentes | a antiga intercalação recursiva a estourava; agora é um laço | [`SortedRun.kt:34-54`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/collection/sort/SortedRun.kt#L34-L54) |
| **Operação atômica** | uma instrução do processador, como o compare-and-set, que nenhuma outra thread interrompe pela metade | uma estratégia de leitura insere sem lock, repetindo quando outra thread chega antes | demonstração, etapa 4, [`ReadStrategy.kt:49-70`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/ReadStrategy.kt#L49-L70) |
| **Produtor e consumidor** | threads que produzem e threads que consomem, ligadas por uma fila limitada que bloqueia quem chega cedo | os leitores produzem números e uma thread monta a lista | demonstração, etapa 4, [`ReadStrategy.kt:74-88`](https://github.com/samuelfreitasdev/so-parallel-sort/blob/ed2912e5c0c209fd9dd2fcbf60db4fb48fc05fa9/src/main/kotlin/br/com/sf/so/trab01/data/ReadStrategy.kt#L74-L88) |

Os links de código são permalinks: apontam para as linhas como estavam no commit `ed2912e`.

## Threads e memória compartilhada

Todas as threads do processo enxergam a mesma lista, então o acesso a ela precisa ser controlado.

![Threads compartilhando uma lista](images/shared-memory.pt-BR.svg)

## A condição de corrida, passo a passo

![Condição de corrida](images/race-condition.pt-BR.svg)

O `push` faz duas coisas: lê o início da lista e depois o substitui.

| Passo | Thread A | Thread B | Lista |
|---|---|---|---|
| 1 | lê o início `[7]` | | `7` |
| 2 | | lê o início `[7]` | `7` |
| 3 | grava `1 → 7` | | `1 7` |
| 4 | | grava `2 → 7` | `2 7` |

O número 1 sumiu. Com o lock, B só consegue ler o início depois que A o gravou.

## Fork e join

A lista é dividida até os pedaços ficarem pequenos, os pedaços são ordenados por threads diferentes e os resultados
são intercalados. Uma intercalação grande também é dividida: as duas listas são cortadas nos mesmos valores, e cada
faixa é intercalada por uma thread.

![Fork e join](images/fork-join.pt-BR.svg)

## Ganho de desempenho

O tempo cai até o número de threads chegar ao número de núcleos do processador. O array é mais rápido porque seus
números ficam lado a lado na memória, o que o cache do processador aproveita; na lista, o processador precisa seguir
ponteiros. Veja os números em [Otimizações](optimizations.pt-BR.md).

![Tempo por número de threads](images/speedup.pt-BR.svg)

## Formas de preencher a lista

Dez threads inserem 100.000 números cada, já na memória, em uma única lista. Mediana de 11 execuções em um Mac de 8
núcleos.

| Estratégia | Como sincroniza | Tempo |
|---|---|---|
| Uma lista por thread | o lock é usado uma vez por thread, para anexar a cadeia | 0,89 ms |
| Um lock por número (o programa) | cada inserção usa o lock | 20 ms |
| Produtor e consumidor | cada número passa por uma fila limitada | 74 ms |
| Compare-and-set, sem lock | cada inserção repete até conseguir trocar o início | 336 ms |

O que mais ajuda é compartilhar menos. Tirar o lock não ajudou: com dez threads escrevendo no mesmo ponto, o
compare-and-set falha e repete o tempo todo. Em uma medição à parte, falhou cerca de 3,9 vezes por número com 10
threads, e inserir um milhão de números foi de 9,9 ms com uma thread para 368 ms. Parte do custo provavelmente é o
início da lista passando entre os caches dos núcleos.

![Tempos das quatro formas de preencher a lista](images/strategies.pt-BR.svg)

![Produtor e consumidor](images/producer-consumer.pt-BR.svg)

## Por que não há deadlock

Um deadlock exige threads segurando um recurso enquanto esperam outro. Aqui há um único lock e nenhuma thread pede um
segundo.

## Testes

`OperatingSystemConceptsTest` confere a exclusão mútua, as inserções sob o lock e o limite de threads do pool.

## Referências

Os livros e artigos por trás de cada conceito estão em [Referências e bibliografia](references.pt-BR.md).

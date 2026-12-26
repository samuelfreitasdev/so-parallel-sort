[English](os-concepts.md) | **Português**

# Conceitos de sistemas operacionais

Os conceitos aplicados neste projeto e onde ver cada um.

| Conceito | O que significa | Neste projeto | Onde ver |
|---|---|---|---|
| **Processo e threads** | um processo é um programa em execução; suas threads compartilham a memória dele | um processo da JVM, com 10 threads de leitura e até 20 de ordenação | `App.kt` |
| **Concorrência e paralelismo** | concorrência são tarefas em andamento ao mesmo tempo; paralelismo é executá-las no mesmo instante em vários núcleos | os leitores disputam uma lista; a ordenação divide o trabalho entre os núcleos | demonstração, etapas 1 e 2 |
| **Memória compartilhada** | as threads se comunicam lendo e escrevendo os mesmos dados | todos os leitores inserem na mesma lista encadeada | `readFiles` |
| **Condição de corrida** | o resultado depende da ordem em que as threads acabam executando | duas threads leem o mesmo início da lista e um número se perde | demonstração sem lock |
| **Seção crítica e exclusão mútua** | um trecho que só uma thread por vez pode executar, protegido por um lock | `list.push` roda sob um `ReentrantLock` | `DataReader.kt` |
| **Bloqueio** | a thread que espera é suspensa em vez de gastar processador | os leitores esperam o lock; o `ReentrantLock` os suspende | demonstração, borda tracejada |
| **Sincronização com join** | uma thread espera outras terminarem e então enxerga o que escreveram | a ordenação só começa quando todos os leitores terminam; cada tarefa faz join da outra metade | `readFiles`, `compute` |
| **Pool de threads e roubo de tarefas** | um conjunto fixo de threads executa muitas tarefas; uma thread ociosa pega trabalho de outra ocupada | `ForkJoinPool` com N threads e 4 pedaços por thread | `ParallelMergeSort.kt` |
| **Custo do paralelismo** | criar threads, escaloná-las e alternar entre elas leva tempo | com 10.000 números, mais threads não trazem ganho | demonstração, etapa 3 |
| **Lei de Amdahl** | a parte que continua serial limita o ganho total | a última intercalação é feita por uma única thread | [medições](optimizations.pt-BR.md) |
| **Pilha de chamadas** | cada thread tem uma pilha limitada para as chamadas pendentes | a antiga intercalação recursiva a estourava; agora é um laço | `ParallelMergeSort.kt` |

## A condição de corrida, passo a passo

O `push` faz duas coisas: lê o início da lista e depois o substitui.

| Passo | Thread A | Thread B | Lista |
|---|---|---|---|
| 1 | lê o início `[7]` | | `7` |
| 2 | | lê o início `[7]` | `7` |
| 3 | grava `1 → 7` | | `1 7` |
| 4 | | grava `2 → 7` | `2 7` |

O número 1 sumiu. Com o lock, B só consegue ler o início depois que A o gravou.

## Por que não há deadlock

Um deadlock exige threads segurando um recurso enquanto esperam outro. Aqui há um único lock e nenhuma thread pede um
segundo.

## Testes

`OperatingSystemConceptsTest` confere a exclusão mútua, as inserções sob o lock e o limite de threads do pool.
